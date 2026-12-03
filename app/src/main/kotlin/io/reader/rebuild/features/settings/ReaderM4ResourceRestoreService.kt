package io.reader.rebuild.features.settings

import com.reader.core.protocol.ImportLocalBookParseDataKind
import com.reader.core.protocol.M4ImportLocalBookRollbackToken
import com.reader.core.protocol.M4LibraryResourceRestoreBinding
import com.reader.core.protocol.M4LibraryResourceRestoreData
import com.reader.core.protocol.M4LibraryResourceRestoreDataStatus
import com.reader.core.protocol.M4LibraryResourceRestoreStatusParams
import com.reader.core.protocol.M4LocalBookOriginalExpectationData
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class ReaderM4ResourceRestoreService(
    private val transport: ReaderM4Transport,
    stagingDirectory: File,
    journalStore: ReaderM4RestoreJournalStore? = null,
    resourceRecoveryStore: ReaderM4ResourceRecoveryStore? = null,
) {
    private val stagingRoot = stagingDirectory.canonicalFile
    private val activeJournalStore = journalStore ?: stagingRoot.parentFile?.let {
        ReaderM4RestoreJournalStore(File(it, "RestoreJournal"))
    }
    private val activeResourceRecoveryStore = resourceRecoveryStore ?: activeJournalStore?.let {
        ReaderM4ResourceRecoveryStore(it.directory)
    }

    init {
        check(stagingRoot.mkdirs() || stagingRoot.isDirectory) { "RESOURCE_STAGING_DIRECTORY" }
    }

    suspend fun restore(
        journal: ReaderM4RestoreJournal,
        coverage: ReaderM4OriginalCoverage,
        source: File?,
    ): ReaderM4ResourceReceipt = restore(journal, coverage.bookId, coverage.original, source)

    suspend fun restore(
        journal: ReaderM4RestoreJournal,
        bookId: String,
        original: ReaderM4OriginalDescriptor?,
        source: File?,
    ): ReaderM4ResourceReceipt = withContext(Dispatchers.IO) {
        val receipt = try {
            restoreInternal(journal, bookId, original, source)
        } catch (failure: ReaderM4ValidationException) {
            if (failure.message !in PER_BOOK_METADATA_ONLY_FAILURES) throw failure
            ReaderM4ResourceReceipt(null, ReaderM4ResourceOutcome.METADATA_ONLY, null, bookId)
        }
        record(journal, receipt)
        receipt
    }

    private suspend fun restoreInternal(
        journal: ReaderM4RestoreJournal,
        bookId: String,
        original: ReaderM4OriginalDescriptor?,
        source: File?,
    ): ReaderM4ResourceReceipt {
        if (journal.phase != ReaderM4RestorePhase.COMMITTED) {
            throw ReaderM4ValidationException("RESOURCE_PARENT_NOT_COMMITTED")
        }
        if (original == null) {
            return ReaderM4ResourceReceipt(null, ReaderM4ResourceOutcome.METADATA_ONLY, null, bookId)
        }
        val initial = binding(journal, bookId, original, null)
        if (journal.commitStatus == ReaderM4ParentStatus.COMMITTED_HISTORICAL) {
            return ReaderM4ResourceReceipt(initial.toModel(), ReaderM4ResourceOutcome.HISTORICAL, null, bookId)
        }
        if (journal.commitStatus != ReaderM4ParentStatus.COMMITTED_CURRENT) {
            throw ReaderM4ValidationException("RESOURCE_PARENT_STATUS")
        }

        var binding = initial
        var status = resourceStatus(binding)
        if (status.parentStatus == "historical") {
            return ReaderM4ResourceReceipt(binding.toModel(), ReaderM4ResourceOutcome.HISTORICAL,
                status.status.toModel(), bookId)
        }
        if (status.parentStatus != "current") throw ReaderM4ValidationException("RESOURCE_PARENT_STATUS")
        when (status.status) {
            M4LibraryResourceRestoreDataStatus.FINALIZED ->
                return ReaderM4ResourceReceipt(binding.toModel(), ReaderM4ResourceOutcome.FINALIZED,
                    ReaderM4ResourcePhase.FINALIZED, bookId)
            M4LibraryResourceRestoreDataStatus.ROLLED_BACK ->
                throw ReaderM4ValidationException("RESOURCE_ROLLED_BACK")
            M4LibraryResourceRestoreDataStatus.PERSISTED -> {
                val token = status.rollbackToken
                    ?: resourceStatus(binding).also { status = it }.rollbackToken
                    ?: throw ReaderM4ValidationException("RESOURCE_ROLLBACK_TOKEN")
                finalize(binding, token)
                return ReaderM4ResourceReceipt(binding.toModel(), ReaderM4ResourceOutcome.FINALIZED,
                    ReaderM4ResourcePhase.FINALIZED, bookId)
            }
            M4LibraryResourceRestoreDataStatus.MISSING -> Unit
        }

        if (source == null || !source.isFile) {
            return ReaderM4ResourceReceipt(binding.toModel(), ReaderM4ResourceOutcome.METADATA_ONLY,
                status.status.toModel(), bookId)
        }
        val expectation = status.originalExpectation
            ?: throw ReaderM4ValidationException("RESOURCE_EXPECTATION_MISSING")
        if (!matches(expectation, binding)) throw ReaderM4ValidationException("RESOURCE_EXPECTATION_IDENTITY")
        binding = binding.copy(targetBasis = expectation.basis)

        val stagedDirectory = stage(source, binding)
        try {
            val staged = File(stagedDirectory, "book.${binding.sourceFormat}")
            val parsed = transport.importParse(ReaderM4ResourceParseParams(
                input = ReaderM4ResourceParseInput(
                    bookId = binding.bookId,
                    originalExpectation = expectation,
                    resourceRestoreBinding = binding,
                    fileName = staged.name,
                    filePath = staged.absolutePath,
                ),
            ))
            validateParse(parsed, binding, expectation, staged)
            var receipt = transport.resourcePersist(ReaderM4ResourcePersistParams(binding, parsed))
            if (!binding.matches(receipt.binding)) {
                throw ReaderM4ValidationException("RESOURCE_PERSIST_BINDING")
            }
            if (receipt.parentStatus != "current") {
                return ReaderM4ResourceReceipt(binding.toModel(), ReaderM4ResourceOutcome.HISTORICAL,
                    receipt.status.toModel(), bookId)
            }
            if (receipt.status == M4LibraryResourceRestoreDataStatus.FINALIZED) {
                return ReaderM4ResourceReceipt(binding.toModel(), ReaderM4ResourceOutcome.FINALIZED,
                    ReaderM4ResourcePhase.FINALIZED, bookId)
            }
            if (receipt.status != M4LibraryResourceRestoreDataStatus.PERSISTED) {
                throw ReaderM4ValidationException("RESOURCE_PERSIST_PHASE")
            }
            val token = receipt.rollbackToken
                ?: resourceStatus(binding).also { receipt = it }.rollbackToken
                ?: throw ReaderM4ValidationException("RESOURCE_ROLLBACK_TOKEN")
            finalize(binding, token)
            return ReaderM4ResourceReceipt(binding.toModel(), ReaderM4ResourceOutcome.FINALIZED,
                ReaderM4ResourcePhase.FINALIZED, bookId)
        } finally {
            ReaderM4Files.deleteTree(stagedDirectory)
        }
    }

    private suspend fun resourceStatus(binding: M4LibraryResourceRestoreBinding): M4LibraryResourceRestoreData {
        val status = transport.resourceStatus(M4LibraryResourceRestoreStatusParams(binding))
        if (!binding.matches(status.binding)) {
            throw ReaderM4ValidationException("RESOURCE_STATUS_BINDING")
        }
        return status
    }

    private suspend fun finalize(
        binding: M4LibraryResourceRestoreBinding,
        token: M4ImportLocalBookRollbackToken,
    ) {
        val result = transport.importFinalize(token)
        if (result.kind != com.reader.core.protocol.ImportLocalBookFinalizeDataKind.LOCAL_BOOK ||
            result.data.bookId != binding.bookId || !result.data.finalized) {
            throw ReaderM4ValidationException("RESOURCE_FINALIZE_RECEIPT")
        }
    }

    private fun record(journal: ReaderM4RestoreJournal, receipt: ReaderM4ResourceReceipt) {
        val journalStore = activeJournalStore ?: return
        val recoveryStore = activeResourceRecoveryStore ?: return
        val active = journalStore.read() ?: return
        if (active.operationId != journal.operationId || active.packageSha256 != journal.packageSha256) return
        val bookId = receipt.bookId ?: receipt.binding?.bookId ?: return
        val snapshot = recoveryStore.record(active, bookId, receipt.outcome)
        journalStore.write(active.copy(
            resourceRecoveryState = snapshot.state,
            resourceRecoveryTotal = snapshot.total,
            resourceRecoveryFinalized = snapshot.finalized,
            resourceRecoveryMetadataOnly = snapshot.metadataOnly,
            resourceRecoverySuperseded = snapshot.superseded,
        ))
    }

    private fun validateParse(
        parsed: ReaderM4ResourceParseData,
        binding: M4LibraryResourceRestoreBinding,
        expectation: M4LocalBookOriginalExpectationData,
        staged: File,
    ) {
        if (parsed.kind != ImportLocalBookParseDataKind.LOCAL_BOOK || parsed.preview.contentSha256.length != 64 ||
            !READER_M4_HASH.matches(parsed.preview.contentSha256)) {
            throw ReaderM4ValidationException("RESOURCE_PARSE_PROFILE")
        }
        val input = parsed.preview.input
        if (input.bookId != binding.bookId || input.fileName != staged.name ||
            input.filePath != staged.absolutePath || input.resourceRestoreBinding != binding ||
            input.originalExpectation != expectation) {
            throw ReaderM4ValidationException("RESOURCE_PARSE_INPUT")
        }
    }

    private fun stage(source: File, binding: M4LibraryResourceRestoreBinding): File {
        if (!source.isFile || source.length() != binding.originalBytes ||
            binding.originalBytes !in 1..READER_M4_MAX_ORIGINAL_BYTES.toLong()) {
            throw ReaderM4ValidationException("RESOURCE_SOURCE_BOUNDS")
        }
        val directory = File(stagingRoot, "resource-${UUID.randomUUID()}").canonicalFile
        ReaderM4Files.requireInside(directory, stagingRoot)
        check(directory.mkdirs() || directory.isDirectory) { "RESOURCE_STAGING_DIRECTORY" }
        val target = File(directory, "book.${binding.sourceFormat}")
        ReaderM4Files.requireInside(target, directory)
        if (target.absolutePath.toByteArray(Charsets.UTF_8).size > 4096) {
            ReaderM4Files.deleteTree(directory)
            throw ReaderM4ValidationException("RESOURCE_STAGING_PATH")
        }
        val digest = MessageDigest.getInstance("SHA-256")
        var count = 0L
        try {
            FileInputStream(source).use { input ->
                FileOutputStream(target).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        if (read == 0) throw ReaderM4ValidationException("RESOURCE_SOURCE_STALLED")
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        count += read
                    }
                    output.fd.sync()
                }
            }
            val actual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
            if (count != binding.originalBytes || actual != binding.originalSha256) {
                throw ReaderM4ValidationException("RESOURCE_SOURCE_IDENTITY")
            }
            return directory
        } catch (failure: Exception) {
            ReaderM4Files.deleteTree(directory)
            throw failure
        }
    }

    private fun matches(
        expectation: M4LocalBookOriginalExpectationData,
        binding: M4LibraryResourceRestoreBinding,
    ): Boolean = expectation.original.bookId == binding.bookId &&
        expectation.original.sha256 == binding.originalSha256 &&
        expectation.original.byteLength == binding.originalBytes &&
        expectation.original.sourceFormat == binding.sourceFormat

    private fun binding(
        journal: ReaderM4RestoreJournal,
        bookId: String,
        original: ReaderM4OriginalDescriptor,
        targetBasis: String?,
    ): M4LibraryResourceRestoreBinding {
        if (original.bookId != bookId) throw ReaderM4ValidationException("RESOURCE_BOOK_IDENTITY")
        val child = ReaderM4Json.sha256(ReaderM4Json.jsonStringArray(
            listOf(journal.operationId, "local", bookId, original.sha256),
        ).toByteArray(Charsets.UTF_8))
        return M4LibraryResourceRestoreBinding(
            schemaVersion = 1,
            parentOperationId = journal.operationId,
            packageSha256 = journal.packageSha256,
            bundleSha256 = journal.packageSha256,
            childOperationId = "resource-$child",
            bookId = bookId,
            originalSha256 = original.sha256,
            originalBytes = original.byteLength,
            sourceFormat = original.sourceFormat,
            targetBasis = targetBasis,
        )
    }

    private fun M4LibraryResourceRestoreBinding.matches(other: M4LibraryResourceRestoreBinding): Boolean =
        parentOperationId == other.parentOperationId &&
            packageSha256 == other.packageSha256 &&
            bundleSha256 == other.bundleSha256 &&
            childOperationId == other.childOperationId &&
            bookId == other.bookId &&
            originalSha256 == other.originalSha256 &&
            originalBytes == other.originalBytes &&
            sourceFormat == other.sourceFormat &&
            (targetBasis == null || other.targetBasis == null || targetBasis == other.targetBasis)

    private fun M4LibraryResourceRestoreBinding.toModel() = ReaderM4ResourceBinding(
        parentOperationId = parentOperationId,
        packageSha256 = packageSha256,
        bundleSha256 = bundleSha256,
        childOperationId = childOperationId,
        bookId = bookId,
        originalSha256 = originalSha256,
        originalBytes = originalBytes,
        sourceFormat = sourceFormat,
        targetBasis = targetBasis,
    )

    private fun M4LibraryResourceRestoreDataStatus.toModel(): ReaderM4ResourcePhase = when (this) {
        M4LibraryResourceRestoreDataStatus.MISSING -> ReaderM4ResourcePhase.MISSING
        M4LibraryResourceRestoreDataStatus.PERSISTED -> ReaderM4ResourcePhase.PERSISTED
        M4LibraryResourceRestoreDataStatus.FINALIZED -> ReaderM4ResourcePhase.FINALIZED
        M4LibraryResourceRestoreDataStatus.ROLLED_BACK -> ReaderM4ResourcePhase.ROLLED_BACK
    }

    private companion object {
        val PER_BOOK_METADATA_ONLY_FAILURES = setOf(
            "RESOURCE_SOURCE_BOUNDS",
            "RESOURCE_SOURCE_IDENTITY",
            "RESOURCE_SOURCE_STALLED",
            "RESOURCE_ROLLED_BACK",
        )
    }
}
