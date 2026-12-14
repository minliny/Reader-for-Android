package io.reader.rebuild.features.settings

import com.reader.core.protocol.BookshelfGetParams
import com.reader.core.protocol.ReaderM1
import io.reader.rebuild.core.CoreRuntimeActor
import io.reader.rebuild.host.storage.AuthorizedDocument
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/**
 * The complete M4 backend. UI code should only select/copy bytes and observe receipts;
 * journal ownership, rollback, resource reconciliation and share cleanup stay here.
 */
internal class ReaderM4Coordinator(
    private val core: CoreRuntimeActor,
    dataDirectory: File,
    private val originalsDirectory: File,
    appCacheDirectory: File,
    journalDirectory: File,
    private val shareService: ReaderShareService = ReaderShareService(appCacheDirectory, originalsDirectory),
    private val backupShareService: ReaderShareService = ReaderShareService(appCacheDirectory, appCacheDirectory),
    transport: ReaderM4Transport = CoreReaderM4Transport(core),
    liveDbObserver: ReaderM4LiveDbObserver = AndroidReaderM4LiveDbObserver,
) {
    private val inspector = ReaderM4PackageInspector(transport)
    val backup = ReaderM4BackupService(
        dataDirectory = dataDirectory,
        originalsDirectory = originalsDirectory,
        appCacheDirectory = appCacheDirectory,
        transport = transport,
    )
    val restore = ReaderM4RestoreService(
        dataDirectory = dataDirectory,
        appCacheDirectory = appCacheDirectory,
        journalDirectory = journalDirectory,
        originalsDirectory = originalsDirectory,
        transport = transport,
        liveDbObserver = liveDbObserver,
    )

    suspend fun export(password: String): ReaderM4ExportReceipt = important { backup.export(password) }

    /**
     * SHA-256 of the package the user last saw verified for the selected document.
     * It is withdrawn by a new selection, a failed inspection, or a mismatched restore.
     */
    @Volatile
    private var previewedPackageSha256: String? = null

    suspend fun inspect(document: AuthorizedDocument, password: String): ReaderM4InspectionReceipt {
        previewedPackageSha256 = null
        val bytes = withContext(Dispatchers.IO) { readBounded(document) }
        val receipt = backup.inspect(bytes, password)
        previewedPackageSha256 = receipt.packageSha256
        return receipt
    }

    suspend fun inspectCachedPackage(password: String): ReaderM4InspectionReceipt {
        val journal = restore.currentJournal() ?: throw NoSuchElementException("RESTORE_JOURNAL_MISSING")
        val bytes = withContext(Dispatchers.IO) { restore.packageCache.readVerified(journal.packageSha256) }
        val inspection = backup.inspect(bytes, password)
        restore.reconcileResourceRecoveryTotal(inspection.localOriginals.size)
        return inspection
    }

    suspend fun prepare(packageBytes: ByteArray, password: String): ReaderM4RestoreReceipt =
        important { restore.prepare(packageBytes, password) }

    suspend fun prepareAndRecover(
        document: AuthorizedDocument,
        password: String,
    ): ReaderM4RestoreCompletion {
        // The document is re-read here; only the package the user previewed may be applied.
        val packageBytes = withContext(Dispatchers.IO) { readBounded(document) }
        val previewed = previewedPackageSha256
        if (previewed == null || ReaderM4Json.sha256(packageBytes) != previewed) {
            previewedPackageSha256 = null
            throw ReaderM4ValidationException(
                if (previewed == null) READER_M4_PREVIEW_REQUIRED else READER_M4_PREVIEW_MISMATCH,
            )
        }
        return important {
            recoverCommittedResources(restore.prepare(packageBytes, password), password)
        }
    }

    suspend fun resume(password: String): ReaderM4RestoreReceipt = important { restore.resume(password) }

    suspend fun resumeAndRecover(password: String): ReaderM4RestoreCompletion =
        important { recoverCommittedResources(restore.resume(password), password) }

    fun currentJournal(): ReaderM4RestoreJournal? = restore.currentJournal()

    fun observeLiveDatabase(): ReaderM4LiveDatabaseProof = restore.observeLiveDatabase()

    suspend fun rollbackExplicit(
        expectedLiveDb: ReaderM4LiveDatabaseProof,
        password: String,
    ): ReaderM4RestoreReceipt = important { restore.rollbackExplicit(expectedLiveDb, password) }

    suspend fun reconcileResources(expectedTotal: Int): ReaderM4RestoreJournal? =
        important { restore.reconcileResourceRecoveryTotal(expectedTotal) }

    suspend fun restoreResources(
        journal: ReaderM4RestoreJournal,
        coverage: List<ReaderM4OriginalCoverage>,
    ): ReaderM4ResourceBatchResult = important { restore.restoreResources(journal, coverage) }

    suspend fun clearTerminalJournal(): Boolean = important { restore.clearTerminalJournal() }

    suspend fun share(file: File, displayName: String, extension: String): ReaderM4ShareCopy =
        withContext(Dispatchers.IO) { shareService.copyFile(file, displayName, extension) }

    suspend fun shareBackup(receipt: ReaderM4ExportReceipt): ReaderM4ShareCopy =
        withContext(Dispatchers.IO) {
            backupShareService.copyFile(
                receipt.packageFile,
                "Reader-${receipt.packageSha256.take(12)}.json",
                "json",
            )
        }

    suspend fun shareOriginal(bookId: String, displayName: String): ReaderM4ShareCopy {
        val original = withContext(Dispatchers.IO) {
            core.call(ReaderM1.bookshelfGet, BookshelfGetParams("local", bookId)).original
        } ?: throw NoSuchElementException("M4_ORIGINAL_MISSING")
        val file = File(originalsDirectory, "${original.sha256}.source")
        if (!file.isFile || file.length() != original.byteLength ||
            ReaderM4Files.sha256File(file) != original.sha256) {
            throw ReaderM4ValidationException("M4_ORIGINAL_MISMATCH")
        }
        val extension = original.sourceFormat.takeIf { it in READER_M4_SHARE_EXTENSIONS }
            ?: throw ReaderM4ValidationException("SHARE_EXTENSION")
        val name = original.fileName ?: "$displayName.$extension"
        return share(file, name, extension)
    }

    suspend fun deleteShare(copy: ReaderM4ShareCopy) {
        withContext(Dispatchers.IO) { shareService.delete(copy) }
    }

    private suspend fun <T> important(block: suspend () -> T): T =
        withContext(NonCancellable + Dispatchers.IO) { block() }

    private suspend fun recoverCommittedResources(
        receipt: ReaderM4RestoreReceipt,
        password: String,
    ): ReaderM4RestoreCompletion {
        if (!receipt.resourcesMayProceed) return ReaderM4RestoreCompletion(receipt, null)
        val inspection = inspectCachedPackage(password)
        val journal = restore.currentJournal()
            ?: throw NoSuchElementException("RESTORE_JOURNAL_MISSING")
        val resources = restore.restoreResources(journal, inspection.localOriginals)
        val current = restore.currentJournal() ?: journal
        return ReaderM4RestoreCompletion(
            ReaderM4RestoreReceipt.from(
                current,
                resumed = receipt.resumed,
                reconciledAfterLostTerminal = receipt.reconciledAfterLostTerminal,
                failureCode = resources.failureCode ?: receipt.failureCode,
            ),
            resources,
        )
    }

    private fun readBounded(document: AuthorizedDocument): ByteArray {
        val output = ByteArrayOutputStream()
        document.open().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                if (output.size() + count > READER_M4_MAX_PACKAGE_BYTES) {
                    throw ReaderM4ValidationException("M4_PACKAGE_TOO_LARGE")
                }
                output.write(buffer, 0, count)
            }
        }
        return output.toByteArray()
    }
}

internal data class ReaderM4RestoreCompletion(
    val receipt: ReaderM4RestoreReceipt,
    val resources: ReaderM4ResourceBatchResult?,
)
