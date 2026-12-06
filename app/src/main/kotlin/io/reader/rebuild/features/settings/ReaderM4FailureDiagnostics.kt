package io.reader.rebuild.features.settings

import com.reader.core.protocol.M4LibraryPackageRestoreApplyDataStatus
import com.reader.core.protocol.M4LibraryPackageRestoreStatusDataStatus
import io.reader.rebuild.core.CoreRejected
import java.io.File
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

internal const val READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED =
    "SOURCE_GROUPS_UNSUPPORTED_BY_EXACT_LIBRARY47"
internal const val READER_M4_PHYSICAL_BACKUP_INVALID = "physicalBackupInvalid"

internal fun m4FailureWithContext(error: Exception): Exception =
    if (error is CoreRejected) IllegalStateException(m4CoreFailureContext(error), error) else error

internal fun m4CoreFailureContext(error: CoreRejected): String {
    val details = m4CoreDetails(error)

    fun text(key: String, fallback: String? = null): String? =
        details?.optString(key)?.takeIf { it.isNotBlank() } ?: fallback?.takeIf { it.isNotBlank() }

    val context = listOfNotNull(
        "code=${error.detail.code.wireValue}",
        "message=${error.detail.message.oneLine()}",
        text("reason", error.detail.details?.reason)?.let { "reason=${it.oneLine()}" },
        text("storageReason")?.let { "storageReason=${it.oneLine()}" },
        text("category")?.let { "category=${it.oneLine()}" },
        details?.takeIf { it.has("reconcileRequired") }
            ?.let { "reconcileRequired=${it.optBoolean("reconcileRequired")}" },
    )
    return "CORE_REJECTED ${context.joinToString(" ")}"
}

internal fun m4IsExact47SourceGroupRejection(error: Throwable): Boolean =
    generateSequence(error) { it.cause }
        .filterIsInstance<CoreRejected>()
        .any { m4CoreStorageReason(it) == READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED }

internal fun m4PhysicalBackupAllowsPortableFallback(error: CoreRejected): Boolean =
    error.detail.code == com.reader.core.protocol.ReaderErrorCode.INVALID_PARAMS &&
        m4CoreReason(error) == READER_M4_PHYSICAL_BACKUP_INVALID

private fun m4CoreStorageReason(error: CoreRejected): String? =
    m4CoreDetails(error)?.optString("storageReason")?.takeIf { it.isNotBlank() }
        ?: m4CoreReason(error)

private fun m4CoreReason(error: CoreRejected): String? =
    m4CoreDetails(error)?.optString("reason")?.takeIf { it.isNotBlank() }
        ?: error.detail.details?.reason?.takeIf { it.isNotBlank() }

private fun m4CoreDetails(error: CoreRejected): JSONObject? = runCatching {
    JSONObject(error.rawEvent ?: "").getJSONObject("error").optJSONObject("details")
}.getOrNull()

private fun String.oneLine(): String =
    trim().replace('\n', ' ').replace('\r', ' ').take(256)

internal fun defaultM4OriginalsDirectory(journalDirectory: File): File {
    val parent = journalDirectory.canonicalFile.parentFile
    return if (parent?.name == "M4") {
        File(parent.parentFile ?: parent, "Documents/originals")
    } else {
        File(parent ?: journalDirectory, "Documents/originals")
    }
}

internal fun M4LibraryPackageRestoreStatusDataStatus.toParentStatus(): ReaderM4ParentStatus = when (this) {
    M4LibraryPackageRestoreStatusDataStatus.MISSING -> ReaderM4ParentStatus.MISSING
    M4LibraryPackageRestoreStatusDataStatus.COMMITTED_CURRENT -> ReaderM4ParentStatus.COMMITTED_CURRENT
    M4LibraryPackageRestoreStatusDataStatus.COMMITTED_HISTORICAL -> ReaderM4ParentStatus.COMMITTED_HISTORICAL
}

internal fun M4LibraryPackageRestoreApplyDataStatus.toParentStatus(
    operationId: String,
    packageSha256: String,
    expectedOperationId: String,
    expectedPackageSha256: String,
): ReaderM4ParentStatus {
    if (operationId != expectedOperationId || packageSha256 != expectedPackageSha256) {
        throw ReaderM4ValidationException("RESTORE_APPLY_IDENTITY")
    }
    return when (this) {
        M4LibraryPackageRestoreApplyDataStatus.COMMITTED_CURRENT -> ReaderM4ParentStatus.COMMITTED_CURRENT
        M4LibraryPackageRestoreApplyDataStatus.COMMITTED_HISTORICAL -> ReaderM4ParentStatus.COMMITTED_HISTORICAL
    }
}

internal suspend fun validateM4PhysicalRollbackEvidence(
    journal: ReaderM4RestoreJournal,
    password: String,
    inspectedRoot: File,
    bridge: ReaderM4NativeBridge,
    inspector: ReaderM4PackageInspector,
    journalStore: ReaderM4RestoreJournalStore,
): ReaderM4RestoreReceipt {
    try {
        // Core's read-only export is the data-dependent validation path:
        // unknown/conflicting local evidence is rejected, and success
        // proves the retained evidence is classifiable without mutating it.
        val output = bridge.exportLibraryReadOnlyBytes(inspectedRoot.absolutePath, password)
        val envelope = ReaderM4Json.parseExportEnvelope(output)
        val inspection = inspector.inspect(envelope.contentBytes, password)
        if (inspection.packageSha256 != envelope.packageSha256 ||
            inspection.byteLength.toLong() != envelope.contentBytes.size.toLong()) {
            throw ReaderM4ValidationException("RESOURCE_EVIDENCE_VALIDATION_IDENTITY")
        }
        val validated = journal.copy(resourceRecoveryState = ReaderM4ResourceRecoveryState.VALIDATED)
        journalStore.write(validated)
        return ReaderM4RestoreReceipt.from(validated, resumed = true)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        return ReaderM4RestoreReceipt.from(
            journal,
            resumed = true,
            failureCode = READER_M4_RESOURCE_EVIDENCE_VALIDATION_FAILED,
        )
    }
}

internal suspend fun reconcileM4SnapshotRollback(
    transport: ReaderM4Transport,
    expected: ReaderM4StorageExportData,
    failure: Exception,
) {
    val observed = try {
        transport.storageExport()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (queryFailure: Exception) {
        failure.addSuppressed(queryFailure)
        throw failure
    }
    if (!sameM4SnapshotContent(observed, expected)) {
        throw ReaderM4ValidationException("ROLLBACK_SNAPSHOT_RECONCILIATION")
            .also { it.initCause(m4FailureWithContext(failure)) }
    }
}

internal fun sameM4SnapshotContent(
    observed: ReaderM4StorageExportData,
    expected: ReaderM4StorageExportData,
): Boolean {
    val payload = observed.payload.toByteArray(Charsets.UTF_8)
    return sameM4SnapshotManifest(observed.manifest, expected.manifest) &&
        payload.size.toLong() == observed.manifest.bytes &&
        ReaderM4Json.sha256(payload) == observed.manifest.checksum
}

internal fun sameM4SnapshotManifest(
    left: ReaderM4StorageSnapshotManifest,
    right: ReaderM4StorageSnapshotManifest,
) = left.schemaVersion == right.schemaVersion && left.bytes == right.bytes && left.checksum == right.checksum
