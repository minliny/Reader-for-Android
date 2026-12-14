package io.reader.rebuild.features.settings

import com.reader.core.protocol.M4RuntimeStorageBackupRestoreParams
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusDataStatus
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusParams
import io.reader.rebuild.core.CoreRejected
import java.io.File
import kotlinx.coroutines.CancellationException

internal data class ReaderM4RollbackPoint(
    val kind: ReaderM4RollbackKind,
    val backupId: String,
    val sha256: String,
    val metadataSha256: String? = null,
    val liveDb: ReaderM4LiveDatabaseProof? = null,
)

internal suspend fun createM4RollbackPoint(
    password: String,
    inspectedRoot: File,
    transport: ReaderM4Transport,
    bridge: ReaderM4NativeBridge,
    packageCache: ReaderM4PackageCache,
    snapshotCache: ReaderM4StorageSnapshotCache,
    inspector: ReaderM4PackageInspector,
): ReaderM4RollbackPoint {
    val info = transport.coreInfo()
    val format = info.storageFormat ?: throw ReaderM4ValidationException("ROLLBACK_CAPABILITIES_MISSING")
    val capabilities = format.capabilities ?: throw ReaderM4ValidationException("ROLLBACK_CAPABILITIES_MISSING")
    val rollback = ReaderM4RollbackCapabilities(
        physicalBackup = capabilities.physicalBackup,
        physicalRestore = capabilities.physicalRestore,
        logicalExport = capabilities.logicalExport,
        logicalRestore = capabilities.logicalRestore,
    )
    val backup = if (rollback.supportsPhysicalRollback()) {
        try {
            transport.backupCreate()
        } catch (failure: CoreRejected) {
            if (!m4PhysicalBackupAllowsPortableFallback(failure)) {
                throw failure
            }
            null
        }
    } else {
        null
    }
    if (backup != null) {
        if (!READER_M4_BACKUP_ID.matches(backup.backupId) || !READER_M4_HASH.matches(backup.sha256) ||
            !ReaderM4Json.isSupportedBackupStorage(backup.format.wireValue, backup.schemaUserVersion.wireValue) ||
            backup.bytes <= 0) {
            throw ReaderM4ValidationException("BACKUP_RECEIPT")
        }
        return ReaderM4RollbackPoint(
            ReaderM4RollbackKind.PHYSICAL,
            backup.backupId,
            backup.sha256,
            liveDb = backup.liveProof.toModel(),
        )
    }
    if (!format.portableSnapshotSupported || !rollback.supportsPortableRollback()) {
        throw ReaderM4ValidationException("RESTORE_ROLLBACK_CAPABILITY")
    }
    val output = bridge.exportLibraryReadOnlyBytes(inspectedRoot.absolutePath, password)
    val envelope = ReaderM4Json.parseExportEnvelope(output)
    packageCache.store(envelope.contentBytes)
    packageCache.verify(packageCache.fileFor(envelope.packageSha256), envelope.packageSha256)
    inspector.inspect(envelope.contentBytes, password)
    val snapshotSha256 = snapshotCache.store(transport.storageExport())
    return ReaderM4RollbackPoint(
        ReaderM4RollbackKind.PORTABLE,
        "",
        snapshotSha256,
        envelope.packageSha256,
    )
}

internal suspend fun dispatchM4PhysicalRollback(
    initialJournal: ReaderM4RestoreJournal,
    activeJournal: ReaderM4RestoreJournal,
    operationId: String,
    expectedLiveDb: ReaderM4LiveDatabaseProof,
    inspectedRoot: File,
    transport: ReaderM4Transport,
    liveDbObserver: ReaderM4LiveDbObserver,
    journalStore: ReaderM4RestoreJournalStore,
): ReaderM4RollbackResourceEvidence {
    val restored = try {
        transport.backupRestore(M4RuntimeStorageBackupRestoreParams(
            operationId = operationId,
            backupId = activeJournal.rollbackBackupId,
            expectedSha256 = activeJournal.rollbackBackupSha256,
            expectedLiveProof = expectedLiveDb.toProtocol(),
        ))
    } catch (stale: CoreRejected) {
        if (!m4IsPhysicalRestoreLiveProofStale(stale)) throw stale
        journalStore.write(initialJournal)
        val refreshed = liveDbObserver.observe(inspectedRoot)
        throw ReaderM4RollbackLiveProofStaleException(refreshed, stale)
    }
    if (restored.operationId != operationId || !restored.restored ||
        restored.backupId != activeJournal.rollbackBackupId ||
        restored.sha256 != activeJournal.rollbackBackupSha256 ||
        !ReaderM4Json.isSupportedBackupStorage(restored.format.wireValue, restored.schemaUserVersion.wireValue)) {
        throw ReaderM4ValidationException("ROLLBACK_RECEIPT")
    }
    return ReaderM4RollbackResourceEvidence(
        restored.revokedResourceGrants,
        restored.resourceEvidenceRequiringValidation,
    )
}

internal fun applyM4PhysicalRollbackReceipt(
    journal: ReaderM4RestoreJournal,
    rollbackOperationId: String,
    evidence: ReaderM4RollbackResourceEvidence,
    journalStore: ReaderM4RestoreJournalStore,
): ReaderM4RestoreJournal {
    val rolledBack = journal.copy(
        phase = ReaderM4RestorePhase.ROLLED_BACK,
        rollbackRequested = false,
        rollbackOperationId = rollbackOperationId,
        commitStatus = null,
        failureCode = null,
        resourceRecoveryState = if (evidence.requiresValidation) {
            ReaderM4ResourceRecoveryState.PENDING
        } else {
            ReaderM4ResourceRecoveryState.NOT_REQUIRED
        },
        resourceRecoveryTotal = 0,
        resourceRecoveryFinalized = 0,
        resourceRecoveryMetadataOnly = 0,
        resourceRecoverySuperseded = 0,
        rollbackResourceEvidence = evidence.takeIf { it.requiresValidation },
    )
    journalStore.write(rolledBack)
    return rolledBack
}

internal suspend fun validateM4PhysicalRollbackEvidence(
    journal: ReaderM4RestoreJournal,
    password: String,
    inspectedRoot: File,
    bridge: ReaderM4NativeBridge,
    inspector: ReaderM4PackageInspector,
    journalStore: ReaderM4RestoreJournalStore,
    rollbackStatus: ReaderM4PhysicalRollbackStatus? = null,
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
        return ReaderM4RestoreReceipt.from(validated, resumed = true, rollbackStatus = rollbackStatus)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        return ReaderM4RestoreReceipt.from(
            journal,
            resumed = true,
            failureCode = READER_M4_RESOURCE_EVIDENCE_VALIDATION_FAILED,
            rollbackStatus = rollbackStatus,
        )
    }
}

internal suspend fun reconcileM4PhysicalRollbackStatus(
    journal: ReaderM4RestoreJournal,
    rollbackOperationId: String,
    password: String,
    inspectedRoot: File,
    bridge: ReaderM4NativeBridge,
    inspector: ReaderM4PackageInspector,
    journalStore: ReaderM4RestoreJournalStore,
    transport: ReaderM4Transport,
): ReaderM4RestoreReceipt {
    val expectedProof = (journal.rollbackDispatchLiveDb ?: journal.rollbackLiveDb)?.toProtocol()
    val status = try {
        transport.backupRestoreStatus(
            M4RuntimeStorageBackupRestoreStatusParams(
                operationId = rollbackOperationId,
                expectedLiveProof = expectedProof,
            ),
        )
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: Exception) {
        throw ReaderM4PendingException(journal.operationId, journal.phase, m4FailureWithContext(failure))
    }
    if (status.operationId != rollbackOperationId) {
        throw ReaderM4ValidationException("ROLLBACK_STATUS_IDENTITY")
    }
    return when (status.status) {
        M4RuntimeStorageBackupRestoreStatusDataStatus.CURRENT,
        M4RuntimeStorageBackupRestoreStatusDataStatus.HISTORICAL -> {
            val receipt = status.receipt ?: throw ReaderM4ValidationException("ROLLBACK_STATUS_RECEIPT")
            if (receipt.backupId != journal.rollbackBackupId ||
                receipt.sha256 != journal.rollbackBackupSha256 ||
                !ReaderM4Json.isSupportedBackupStorage(
                    receipt.format.wireValue,
                    receipt.schemaUserVersion.wireValue,
                )) {
                throw ReaderM4ValidationException("ROLLBACK_STATUS_RECEIPT")
            }
            val evidence = ReaderM4RollbackResourceEvidence(
                receipt.revokedResourceGrants,
                receipt.resourceEvidenceRequiringValidation,
            )
            val rolledBack = applyM4PhysicalRollbackReceipt(
                journal = journal,
                rollbackOperationId = rollbackOperationId,
                evidence = evidence,
                journalStore = journalStore,
            )
            val modelStatus = status.status.toModel()
            if (evidence.requiresValidation) {
                validateM4PhysicalRollbackEvidence(
                    rolledBack, password, inspectedRoot, bridge, inspector, journalStore, modelStatus,
                )
            } else {
                ReaderM4RestoreReceipt.from(
                    rolledBack,
                    resumed = true,
                    reconciledAfterLostTerminal = true,
                    failureCode = if (modelStatus == ReaderM4PhysicalRollbackStatus.HISTORICAL) {
                        READER_M4_ROLLBACK_HISTORICAL
                    } else {
                        null
                    },
                    rollbackStatus = modelStatus,
                )
            }
        }
        M4RuntimeStorageBackupRestoreStatusDataStatus.NOT_COMMITTED -> ReaderM4RestoreReceipt.from(
            journal,
            resumed = true,
            failureCode = READER_M4_ROLLBACK_NOT_COMMITTED,
            rollbackStatus = ReaderM4PhysicalRollbackStatus.NOT_COMMITTED,
        )
        M4RuntimeStorageBackupRestoreStatusDataStatus.UNKNOWN -> ReaderM4RestoreReceipt.from(
            journal,
            resumed = true,
            failureCode = READER_M4_ROLLBACK_UNKNOWN,
            rollbackStatus = ReaderM4PhysicalRollbackStatus.UNKNOWN,
        )
    }
}
