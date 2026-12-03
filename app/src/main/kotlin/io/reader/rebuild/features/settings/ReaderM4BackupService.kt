package io.reader.rebuild.features.settings

import com.reader.core.NativeCoreBridge
import com.reader.core.protocol.M4LibraryPackageInspectCounts
import com.reader.core.protocol.M4LibraryPackageInspectData
import com.reader.core.protocol.M4LibraryPackageInspectParams
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal interface ReaderM4NativeBridge {
    fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray
    fun libraryBackupIdentity(dataDirectory: String): String
}

internal object AndroidReaderM4NativeBridge : ReaderM4NativeBridge {
    override fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray =
        NativeCoreBridge.exportLibraryReadOnlyBytes(dataDirectory, password)

    override fun libraryBackupIdentity(dataDirectory: String): String =
        NativeCoreBridge.libraryBackupIdentity(dataDirectory)
}

internal class ReaderM4PackageInspector(private val transport: ReaderM4Transport) {
    suspend fun inspect(packageBytes: ByteArray, password: String): ReaderM4InspectionReceipt {
        validatePassword(password)
        if (packageBytes.isEmpty() || packageBytes.size > READER_M4_MAX_PACKAGE_BYTES) {
            throw ReaderM4ValidationException("INSPECT_PACKAGE_BOUNDS")
        }
        val content = ReaderM4Json.decodeUtf8(packageBytes)
        val header = ReaderM4Json.validateV2(content)
        val sha = ReaderM4Json.sha256(packageBytes)
        val result = transport.inspect(M4LibraryPackageInspectParams(
            includeLocalOriginals = true,
            includeSourceLibraryId = true,
            content = content,
            password = password,
        ))
        return result.toReceipt(sha, packageBytes.size, header)
    }

    private fun M4LibraryPackageInspectData.toReceipt(
        expectedSha256: String,
        expectedBytes: Int,
        header: ReaderM4PackageHeader,
    ): ReaderM4InspectionReceipt {
        if (format != "reader.library.package" || version != 2L ||
            scope != "coreLibraryMetadata" || resourcesIncluded) {
            throw ReaderM4ValidationException("INSPECT_PROFILE")
        }
        if (packageSha256 != expectedSha256) throw ReaderM4ValidationException("INSPECT_PACKAGE_HASH")
        if (byteLength != expectedBytes.toLong()) throw ReaderM4ValidationException("INSPECT_PACKAGE_BYTES")
        if (createdAtUnixMillis != header.createdAtUnixMillis) {
            throw ReaderM4ValidationException("INSPECT_CREATED_AT")
        }
        if (sourceLibraryId != null && !READER_M4_BACKUP_ID.matches(sourceLibraryId)) {
            throw ReaderM4ValidationException("INSPECT_SOURCE_LIBRARY")
        }
        return ReaderM4InspectionReceipt(
            packageSha256 = packageSha256,
            byteLength = byteLength.toInt(),
            createdAtUnixMillis = createdAtUnixMillis,
            counts = counts.toReceipt(),
            localOriginals = ReaderM4Json.parseCoverage(localOriginals),
            sourceLibraryId = sourceLibraryId,
        )
    }

    private fun M4LibraryPackageInspectCounts.toReceipt() = ReaderM4Counts(
        books = books,
        shelfEntries = shelfEntries,
        progressEntries = progressEntries,
        historyEntries = historyEntries,
        bookmarks = bookmarks,
        highlights = highlights,
        groups = groups,
        readRecords = readRecords,
        sources = sources,
        configurationEntries = configurationEntries,
    )

    private fun validatePassword(password: String) {
        val bytes = ReaderM4Json.encodeUtf8(password)
        if (bytes.size !in 1..1024 || password.indexOf('\u0000') >= 0) {
            throw ReaderM4ValidationException("PASSWORD_BOUNDS")
        }
    }
}

internal class ReaderM4BackupService(
    dataDirectory: File,
    originalsDirectory: File,
    appCacheDirectory: File,
    transport: ReaderM4Transport,
    private val bridge: ReaderM4NativeBridge = AndroidReaderM4NativeBridge,
) {
    private val dataDirectory = dataDirectory.canonicalFile
    private val originalsDirectory = originalsDirectory.canonicalFile
    private val inspector = ReaderM4PackageInspector(transport)
    internal val packageCache = ReaderM4PackageCache(appCacheDirectory)

    suspend fun export(password: String): ReaderM4ExportReceipt = withContext(Dispatchers.IO) {
        val passwordBytes = ReaderM4Json.encodeUtf8(password)
        if (passwordBytes.size !in 1..1024 || password.indexOf('\u0000') >= 0) {
            throw ReaderM4ValidationException("PASSWORD_BOUNDS")
        }
        val output = bridge.exportLibraryReadOnlyBytes(dataDirectory.absolutePath, password)
        val identity = ReaderM4Json.parseIdentity(bridge.libraryBackupIdentity(dataDirectory.absolutePath))
        val envelope = ReaderM4Json.parseExportEnvelope(output)
        val cached = packageCache.store(envelope.contentBytes)
        packageCache.verify(cached, envelope.packageSha256)
        val originals = verifyOriginals(envelope.localOriginals)
        ReaderM4ExportReceipt(
            packageSha256 = envelope.packageSha256,
            byteLength = envelope.contentBytes.size,
            createdAtUnixMillis = envelope.header.createdAtUnixMillis,
            identity = identity,
            packageFile = cached,
            localOriginals = envelope.localOriginals,
            localBooks = envelope.localOriginals.size,
            originalsPresent = originals.verified,
            originalsMissing = originals.missing,
            originalsMismatched = originals.mismatched,
        )
    }

    suspend fun inspect(packageBytes: ByteArray, password: String): ReaderM4InspectionReceipt {
        val receipt = inspector.inspect(packageBytes, password)
        return withContext(Dispatchers.IO) {
            val originals = verifyOriginals(receipt.localOriginals)
            receipt.copy(
                originalsPresent = originals.verified,
                originalsMissing = originals.missing,
                originalsMismatched = originals.mismatched,
            )
        }
    }

    private fun verifyOriginals(coverage: List<ReaderM4OriginalCoverage>): OriginalVerification {
        var verified = 0
        var missing = 0
        var mismatched = 0
        coverage.forEach { row ->
            val original = row.original
            if (original == null) {
                missing++
                return@forEach
            }
            when (verifyOriginal(File(originalsDirectory, "${original.sha256}.source"), original)) {
                OriginalState.VERIFIED -> verified++
                OriginalState.MISSING -> missing++
                OriginalState.MISMATCHED -> mismatched++
            }
        }
        return OriginalVerification(verified, missing, mismatched)
    }

    private fun verifyOriginal(file: File, original: ReaderM4OriginalDescriptor): OriginalState =
        try {
            ReaderM4Files.requireInside(file, originalsDirectory)
            when {
                !file.isFile -> OriginalState.MISSING
                file.length() != original.byteLength -> OriginalState.MISMATCHED
                ReaderM4Files.sha256File(file) != original.sha256 -> OriginalState.MISMATCHED
                else -> OriginalState.VERIFIED
            }
        } catch (_: Exception) {
            OriginalState.MISMATCHED
        }

    private data class OriginalVerification(
        val verified: Int,
        val missing: Int,
        val mismatched: Int,
    )

    private enum class OriginalState { VERIFIED, MISSING, MISMATCHED }
}
