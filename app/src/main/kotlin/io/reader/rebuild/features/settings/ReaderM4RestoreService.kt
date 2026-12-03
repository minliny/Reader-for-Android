package io.reader.rebuild.features.settings

import com.reader.core.protocol.M4LibraryPackageRestoreApplyDataStatus
import com.reader.core.protocol.M4LibraryPackageRestoreApplyParams
import com.reader.core.protocol.M4LibraryPackageRestoreStatusDataStatus
import com.reader.core.protocol.M4LibraryPackageRestoreStatusParams
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreParams
import com.reader.core.protocol.ReaderErrorCode
import io.reader.rebuild.core.CoreRejected
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal class ReaderM4RestoreService(
    private val dataDirectory: File,
    appCacheDirectory: File,
    journalDirectory: File,
    private val clock: () -> Long = System::currentTimeMillis,
    private val operationIdFactory: () -> String = {
        "quarantined-v1-${UUID.randomUUID().toString().lowercase()}"
    },
    private val originalsDirectory: File = defaultM4OriginalsDirectory(journalDirectory),
    private val resourceStagingDirectory: File = File(
        journalDirectory.canonicalFile.parentFile ?: journalDirectory,
        "ResourceStaging",
    ),
    private val resourceRestoreService: ReaderM4ResourceRestoreService? = null,
    private val bridge: ReaderM4NativeBridge = AndroidReaderM4NativeBridge,
    private val transport: ReaderM4Transport,
) {
    private data class RollbackPoint(
        val kind: ReaderM4RollbackKind,
        val backupId: String,
        val sha256: String,
        val metadataSha256: String? = null,
    )

    private val lock = Mutex()
    internal val packageCache = ReaderM4PackageCache(appCacheDirectory)
    private val snapshotCache = ReaderM4StorageSnapshotCache(appCacheDirectory)
    internal val journalStore = ReaderM4RestoreJournalStore(journalDirectory)
    private val resourceRecoveryStore = ReaderM4ResourceRecoveryStore(journalDirectory)
    private val originalsRoot = originalsDirectory.canonicalFile
    private val inspectedRoot = dataDirectory.canonicalFile
    private val inspector = ReaderM4PackageInspector(transport)
    private val resources by lazy {
        resourceRestoreService ?: ReaderM4ResourceRestoreService(
            transport,
            resourceStagingDirectory,
            journalStore,
            resourceRecoveryStore,
        )
    }

    suspend fun prepare(packageBytes: ByteArray, password: String): ReaderM4RestoreReceipt =
        begin(operationIdFactory(), packageBytes, password)

    suspend fun begin(operationId: String, packageBytes: ByteArray, password: String): ReaderM4RestoreReceipt =
        lock.withLock {
            withContext(Dispatchers.IO) {
                validateOperationId(operationId)
                if (journalStore.read() != null) throw ReaderM4JournalConflictException("RESTORE_JOURNAL_ACTIVE")
                val inspection = inspector.inspect(packageBytes, password)
                val cached = packageCache.store(packageBytes)
                if (ReaderM4Json.sha256(packageBytes) != inspection.packageSha256) {
                    throw ReaderM4ValidationException("RESTORE_PACKAGE_IDENTITY")
                }
                packageCache.verify(cached, inspection.packageSha256)
                val rollbackPoint = createRollbackPoint(password)
                val journal = ReaderM4RestoreJournal(
                    operationId = operationId,
                    packageSha256 = inspection.packageSha256,
                    rollbackBackupId = rollbackPoint.backupId,
                    rollbackBackupSha256 = rollbackPoint.sha256,
                    rollbackMetadataSha256 = rollbackPoint.metadataSha256,
                    phase = ReaderM4RestorePhase.PREPARED,
                    createdAtUnixMillis = clock(),
                    rollbackKind = rollbackPoint.kind,
                    resourceRecoveryTotal = inspection.localOriginals.size,
                )
                journalStore.write(journal)
                advance(journal, password, resumed = false)
            }
        }

    suspend fun resume(password: String): ReaderM4RestoreReceipt = lock.withLock {
        withContext(Dispatchers.IO) {
            var journal = journalStore.read()?.let(::reconcileJournalFromRecoveryStore)
                ?: throw NoSuchElementException("RESTORE_JOURNAL_MISSING")
            if (journal.phase == ReaderM4RestorePhase.COMMITTED) {
                val observed = parentStatus(journal)
                if (observed != journal.commitStatus) {
                    if (observed == ReaderM4ParentStatus.COMMITTED_HISTORICAL) {
                        val superseded = journal.copy(
                            commitStatus = observed,
                            resourceRecoveryState = ReaderM4ResourceRecoveryState.SUPERSEDED,
                            resourceRecoveryTotal = 0,
                            resourceRecoveryFinalized = 0,
                            resourceRecoveryMetadataOnly = 0,
                            resourceRecoverySuperseded = 0,
                        )
                        journalStore.write(superseded)
                        return@withContext ReaderM4RestoreReceipt.from(
                            superseded, resumed = true, failureCode = "RESTORE_PARENT_STATUS_CHANGED",
                        )
                    }
                    return@withContext ReaderM4RestoreReceipt.from(
                        journal, resumed = true, failureCode = "RESTORE_PARENT_STATUS_CHANGED",
                    )
                }
                return@withContext ReaderM4RestoreReceipt.from(journal, resumed = false)
            }
            if (journal.phase == ReaderM4RestorePhase.ROLLED_BACK) {
                if (journal.rollbackKind == ReaderM4RollbackKind.PORTABLE &&
                    journal.resourceRecoveryState == ReaderM4ResourceRecoveryState.PENDING) {
                    if (journal.rollbackMetadataSha256 != null) {
                        return@withContext completeSnapshotRollback(journal, resumed = true)
                    }
                    return@withContext restorePortableRollbackResources(
                        journal, password, resumed = true, failureCode = null,
                    )
                }
                if (journal.rollbackKind == ReaderM4RollbackKind.PHYSICAL &&
                    journal.resourceRecoveryState == ReaderM4ResourceRecoveryState.PENDING) {
                    return@withContext validatePhysicalRollbackEvidence(journal, password)
                }
                return@withContext ReaderM4RestoreReceipt.from(journal, resumed = false)
            }
            if (journal.phase == ReaderM4RestorePhase.ROLLBACK_SUPERSEDED) {
                return@withContext ReaderM4RestoreReceipt.from(journal, resumed = false)
            }
            if (journal.rollbackRequested) {
                return@withContext rollback(journal, password, failureCode = "RESTORE_ROLLBACK_RESUMED")
            }
            if (journal.rollbackKind == ReaderM4RollbackKind.PORTABLE) {
                if (journal.rollbackMetadataSha256 == null) {
                    packageCache.readVerified(journal.rollbackBackupSha256)
                } else {
                    snapshotCache.readVerified(journal.rollbackBackupSha256)
                }
            }
            val packageBytes = packageCache.readVerified(journal.packageSha256)
            if (journal.phase == ReaderM4RestorePhase.PREPARED && journal.resourceRecoveryTotal == 0) {
                val inspection = inspector.inspect(packageBytes, password)
                if (inspection.localOriginals.isNotEmpty()) {
                    journal = journal.copy(resourceRecoveryTotal = inspection.localOriginals.size)
                    journalStore.write(journal)
                }
            }
            advance(journal, password, resumed = true)
        }
    }

    fun currentJournal(): ReaderM4RestoreJournal? =
        journalStore.read()?.let(::reconcileJournalFromRecoveryStore)

    suspend fun restoreResources(
        journal: ReaderM4RestoreJournal,
        coverage: List<ReaderM4OriginalCoverage>,
    ): ReaderM4ResourceBatchResult = lock.withLock {
        withContext(Dispatchers.IO) {
            val active = journalStore.read()?.let(::reconcileJournalFromRecoveryStore)
                ?: throw ReaderM4ValidationException("RESTORE_JOURNAL_MISSING")
            if (active.operationId != journal.operationId ||
                active.packageSha256 != journal.packageSha256 ||
                active.phase != ReaderM4RestorePhase.COMMITTED ||
                active.commitStatus != ReaderM4ParentStatus.COMMITTED_CURRENT) {
                throw ReaderM4ValidationException("RESOURCE_PARENT_NOT_COMMITTED")
            }
            val completed = active.resourceRecoveryFinalized + active.resourceRecoveryMetadataOnly +
                active.resourceRecoverySuperseded
            val total = maxOf(active.resourceRecoveryTotal, coverage.size, completed)
            val state = when {
                completed < total -> ReaderM4ResourceRecoveryState.PENDING
                active.resourceRecoverySuperseded > 0 -> ReaderM4ResourceRecoveryState.SUPERSEDED
                active.resourceRecoveryMetadataOnly > 0 -> ReaderM4ResourceRecoveryState.METADATA_ONLY
                else -> ReaderM4ResourceRecoveryState.COMPLETE
            }
            val next = active.copy(resourceRecoveryTotal = total, resourceRecoveryState = state)
            if (next != active) journalStore.write(next)
            val batch = collectM4ResourceBatch(coverage) { item ->
                val source = item.original?.let { File(originalsRoot, "${it.sha256}.source") }
                resources.restore(next, item, source)
            }
            for (failure in batch.failures) {
                recordResourceFailure(journalStore.read() ?: next, failure)
            }
            batch
        }
    }

    suspend fun reconcileResourceRecoveryTotal(expectedTotal: Int): ReaderM4RestoreJournal? = lock.withLock {
        withContext(Dispatchers.IO) {
            if (expectedTotal !in 0..1_000_000) {
                throw ReaderM4ValidationException("RESTORE_RESOURCE_COUNT")
            }
            val journal = journalStore.read()?.let(::reconcileJournalFromRecoveryStore)
                ?: return@withContext null
            if (!requiresResourceRecovery(journal)) return@withContext journal

            val completed = journal.resourceRecoveryFinalized + journal.resourceRecoveryMetadataOnly +
                journal.resourceRecoverySuperseded
            val covered = completed >= expectedTotal && journal.resourceRecoveryTotal >= expectedTotal
            val total = maxOf(expectedTotal, completed)
            val canonicalTotal = journal.resourceRecoveryTotal == total
            val next = when {
                covered && canonicalTotal &&
                    journal.resourceRecoveryState == ReaderM4ResourceRecoveryState.SUPERSEDED -> journal
                journal.resourceRecoveryState == ReaderM4ResourceRecoveryState.COMPLETE &&
                    covered && canonicalTotal -> journal
                journal.resourceRecoveryState == ReaderM4ResourceRecoveryState.METADATA_ONLY &&
                    covered && canonicalTotal -> journal
                else -> {
                    val state = when {
                        completed < expectedTotal -> ReaderM4ResourceRecoveryState.PENDING
                        journal.resourceRecoverySuperseded > 0 -> ReaderM4ResourceRecoveryState.SUPERSEDED
                        journal.resourceRecoveryMetadataOnly > 0 -> ReaderM4ResourceRecoveryState.METADATA_ONLY
                        else -> ReaderM4ResourceRecoveryState.COMPLETE
                    }
                    journal.copy(resourceRecoveryState = state, resourceRecoveryTotal = total)
                }
            }
            if (next != journal) journalStore.write(next)
            next
        }
    }

    suspend fun clearTerminalJournal(): Boolean = lock.withLock {
        withContext(Dispatchers.IO) {
            journalStore.read()?.let(::reconcileJournalFromRecoveryStore)
            journalStore.clearTerminal()
        }
    }

    private suspend fun advance(
        initial: ReaderM4RestoreJournal,
        password: String,
        resumed: Boolean,
    ): ReaderM4RestoreReceipt {
        if (initial.rollbackRequested) {
            return rollback(initial, password, failureCode = "RESTORE_ROLLBACK_RESUMED")
        }
        val packageBytes = packageCache.readVerified(initial.packageSha256)
        val content = ReaderM4Json.decodeUtf8(packageBytes)
        ReaderM4Json.validateV2(content)
        if (ReaderM4Json.sha256(packageBytes) != initial.packageSha256) {
            throw ReaderM4ValidationException("RESTORE_PACKAGE_CACHE_IDENTITY")
        }
        var journal = initial
        val status = parentStatus(journal)
        if (status != ReaderM4ParentStatus.MISSING) {
            journal = committed(journal, status)
            return ReaderM4RestoreReceipt.from(journal, resumed = resumed)
        }
        try {
            val applied = transport.restoreApply(M4LibraryPackageRestoreApplyParams(
                operationId = journal.operationId,
                packageSha256 = journal.packageSha256,
                password = password,
                content = content,
                quarantineRestoredRules = true,
            ))
            val applyStatus = applied.status.toParentStatus(
                applied.operationId, applied.packageSha256, journal.operationId, journal.packageSha256,
            )
            journal = committed(journal, applyStatus)
            return ReaderM4RestoreReceipt.from(journal, resumed = resumed)
        } catch (failure: Exception) {
            val reconciled = try {
                parentStatus(journal)
            } catch (queryFailure: Exception) {
                val pending = ReaderM4PendingException(
                    journal.operationId, journal.phase, m4FailureWithContext(failure),
                )
                pending.addSuppressed(queryFailure)
                throw pending
            }
            if (reconciled != ReaderM4ParentStatus.MISSING) {
                journal = committed(journal, reconciled)
                return ReaderM4RestoreReceipt.from(journal, resumed = resumed, reconciledAfterLostTerminal = true)
            }
            return rollback(journal, password, failureCode = failureCode(failure), cause = failure)
        }
    }

    private suspend fun parentStatus(journal: ReaderM4RestoreJournal): ReaderM4ParentStatus =
        parentStatus(journal.operationId, journal.packageSha256)

    private suspend fun parentStatus(operationId: String, packageSha256: String): ReaderM4ParentStatus {
        val status = transport.restoreStatus(M4LibraryPackageRestoreStatusParams(operationId, packageSha256))
        if (status.operationId != operationId || status.packageSha256 != packageSha256) {
            throw ReaderM4ValidationException("RESTORE_STATUS_IDENTITY")
        }
        return status.status.toParentStatus()
    }

    private fun committed(journal: ReaderM4RestoreJournal, status: ReaderM4ParentStatus): ReaderM4RestoreJournal {
        if (status == ReaderM4ParentStatus.MISSING) throw ReaderM4ValidationException("RESTORE_COMMIT_STATUS")
        val historical = status == ReaderM4ParentStatus.COMMITTED_HISTORICAL
        val next = journal.copy(
            phase = ReaderM4RestorePhase.COMMITTED,
            rollbackRequested = false,
            commitStatus = status,
            resourceRecoveryState = when {
                historical -> ReaderM4ResourceRecoveryState.SUPERSEDED
                journal.resourceRecoveryTotal > 0 -> ReaderM4ResourceRecoveryState.PENDING
                else -> ReaderM4ResourceRecoveryState.COMPLETE
            },
            resourceRecoveryTotal = if (historical) 0 else journal.resourceRecoveryTotal,
            resourceRecoveryFinalized = if (historical) 0 else journal.resourceRecoveryFinalized,
            resourceRecoveryMetadataOnly = if (historical) 0 else journal.resourceRecoveryMetadataOnly,
            resourceRecoverySuperseded = if (historical) 0 else journal.resourceRecoverySuperseded,
        )
        journalStore.write(next)
        return next
    }

    private suspend fun rollback(
        initial: ReaderM4RestoreJournal,
        password: String,
        failureCode: String,
        cause: Exception? = null,
    ): ReaderM4RestoreReceipt {
        var journal = initial
        if (!journal.rollbackRequested) {
            journal = journal.copy(rollbackRequested = true)
            journalStore.write(journal)
        }
        try {
            when (journal.rollbackKind) {
                ReaderM4RollbackKind.PHYSICAL -> {
                    val evidence = restorePhysicalRollback(journal)
                    journal = journal.copy(
                        phase = ReaderM4RestorePhase.ROLLED_BACK,
                        rollbackRequested = false,
                        commitStatus = null,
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
                    journalStore.write(journal)
                    return ReaderM4RestoreReceipt.from(
                        journal, resumed = initial.rollbackRequested, failureCode = failureCode,
                    )
                }
                ReaderM4RollbackKind.PORTABLE -> {
                    val status = restorePortableRollback(journal, password)
                    if (journal.rollbackMetadataSha256 != null) {
                        if (status != ReaderM4ParentStatus.COMMITTED_CURRENT) {
                            throw ReaderM4ValidationException("RESTORE_ROLLBACK_STATUS")
                        }
                        return completeSnapshotRollback(journal, initial.rollbackRequested, failureCode)
                    }
                    if (status == ReaderM4ParentStatus.COMMITTED_HISTORICAL) {
                        journal = journal.copy(
                            phase = ReaderM4RestorePhase.ROLLBACK_SUPERSEDED,
                            rollbackRequested = false,
                            commitStatus = null,
                            resourceRecoveryState = ReaderM4ResourceRecoveryState.NOT_REQUIRED,
                            resourceRecoveryTotal = 0,
                            resourceRecoveryFinalized = 0,
                            resourceRecoveryMetadataOnly = 0,
                            resourceRecoverySuperseded = 0,
                        )
                        journalStore.write(journal)
                        return ReaderM4RestoreReceipt.from(
                            journal, resumed = initial.rollbackRequested,
                            failureCode = "RESTORE_ROLLBACK_HISTORICAL",
                        )
                    }
                    if (status != ReaderM4ParentStatus.COMMITTED_CURRENT) {
                        throw ReaderM4ValidationException("RESTORE_ROLLBACK_STATUS")
                    }
                    journal = portableRollbackJournal(journal)
                    journalStore.write(journal)
                    return restorePortableRollbackResources(
                        journal, password, resumed = initial.rollbackRequested, failureCode = failureCode,
                    )
                }
            }
        } catch (rollbackFailure: Exception) {
            val contextual = m4FailureWithContext(rollbackFailure)
            cause?.let(contextual::addSuppressed)
            throw ReaderM4PendingException(journal.operationId, journal.phase, contextual)
        }
    }

    private suspend fun createRollbackPoint(password: String): RollbackPoint {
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
                if (failure.detail.code != ReaderErrorCode.INVALID_PARAMS ||
                    failure.detail.details?.reason != "physicalBackupInvalid") {
                    throw failure
                }
                null
            }
        } else {
            null
        }
        if (backup != null) {
            if (!READER_M4_BACKUP_ID.matches(backup.backupId) || !READER_M4_HASH.matches(backup.sha256) ||
                backup.format.wireValue != "library47" || backup.schemaUserVersion != 47L || backup.bytes <= 0) {
                throw ReaderM4ValidationException("BACKUP_RECEIPT")
            }
            return RollbackPoint(ReaderM4RollbackKind.PHYSICAL, backup.backupId, backup.sha256)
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
        return RollbackPoint(
            ReaderM4RollbackKind.PORTABLE,
            "",
            snapshotSha256,
            envelope.packageSha256,
        )
    }

    private suspend fun restorePhysicalRollback(
        journal: ReaderM4RestoreJournal,
    ): ReaderM4RollbackResourceEvidence {
        val restored = transport.backupRestore(M4RuntimeStorageBackupRestoreParams(
            backupId = journal.rollbackBackupId,
            expectedSha256 = journal.rollbackBackupSha256,
        ))
        if (!restored.restored || restored.backupId != journal.rollbackBackupId ||
            restored.sha256 != journal.rollbackBackupSha256 || restored.format.wireValue != "library47" ||
            restored.schemaUserVersion != 47L) {
            throw ReaderM4ValidationException("ROLLBACK_RECEIPT")
        }
        return ReaderM4RollbackResourceEvidence(
            restored.revokedResourceGrants,
            restored.resourceEvidenceRequiringValidation,
        )
    }

    private suspend fun validatePhysicalRollbackEvidence(
        journal: ReaderM4RestoreJournal,
        password: String,
    ): ReaderM4RestoreReceipt {
        try {
            // Core's read-only export is the data-dependent validation path:
            // unknown/conflicting local evidence is rejected, and success
            // proves the retained evidence is classifiable without mutating it.
            // Legacy journals may say PENDING without persisting the counts;
            // use the same read-only proof rather than leaving them permanently
            // unclearable.
            val output = bridge.exportLibraryReadOnlyBytes(inspectedRoot.absolutePath, password)
            val envelope = ReaderM4Json.parseExportEnvelope(output)
            val inspection = inspector.inspect(envelope.contentBytes, password)
            if (inspection.packageSha256 != envelope.packageSha256 ||
                inspection.byteLength.toLong() != envelope.contentBytes.size.toLong()) {
                throw ReaderM4ValidationException("RESOURCE_EVIDENCE_VALIDATION_IDENTITY")
            }
            val validated = journal.copy(
                resourceRecoveryState = ReaderM4ResourceRecoveryState.VALIDATED,
            )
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

    private suspend fun restorePortableRollback(
        journal: ReaderM4RestoreJournal,
        password: String,
    ): ReaderM4ParentStatus {
        if (journal.rollbackMetadataSha256 != null) {
            val export = snapshotCache.readVerified(journal.rollbackBackupSha256)
            val failure = try {
                val applied = transport.storageApply(ReaderM4StorageApplyParams(
                    manifest = export.manifest,
                    payload = export.payload,
                ))
                if (!applied.applied || !sameSnapshotManifest(applied.manifest, export.manifest))
                    ReaderM4ValidationException("ROLLBACK_SNAPSHOT_RECEIPT") else null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (caught: Exception) {
                caught
            }
            if (failure != null) {
                reconcileSnapshotRollback(export, failure)
            }
            packageCache.verify(packageCache.fileFor(journal.rollbackMetadataSha256), journal.rollbackMetadataSha256)
            return ReaderM4ParentStatus.COMMITTED_CURRENT
        }
        val bytes = packageCache.readVerified(journal.rollbackBackupSha256)
        val content = ReaderM4Json.decodeUtf8(bytes)
        ReaderM4Json.validateV2(content)
        val operationId = rollbackOperationId(journal)
        var status = parentStatus(operationId, journal.rollbackBackupSha256)
        if (status == ReaderM4ParentStatus.MISSING) {
            status = try {
                val applied = transport.restoreApply(M4LibraryPackageRestoreApplyParams(
                    operationId = operationId,
                    packageSha256 = journal.rollbackBackupSha256,
                    password = password,
                    content = content,
                ))
                applied.status.toParentStatus(
                    applied.operationId, applied.packageSha256, operationId, journal.rollbackBackupSha256,
                )
                parentStatus(operationId, journal.rollbackBackupSha256)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                val reconciled = try {
                    parentStatus(operationId, journal.rollbackBackupSha256)
                } catch (queryFailure: Exception) {
                    failure.addSuppressed(queryFailure)
                    throw failure
                }
                if (reconciled == ReaderM4ParentStatus.MISSING) throw failure
                reconciled
            }
        }
        return status
    }

    private suspend fun reconcileSnapshotRollback(expected: ReaderM4StorageExportData, failure: Exception) {
        val observed = try {
            transport.storageExport()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (queryFailure: Exception) {
            failure.addSuppressed(queryFailure)
            throw failure
        }
        if (!sameSnapshotContent(observed, expected)) throw ReaderM4ValidationException(
            "ROLLBACK_SNAPSHOT_RECONCILIATION",
        ).also { it.initCause(m4FailureWithContext(failure)) }
    }

    private fun sameSnapshotContent(observed: ReaderM4StorageExportData, expected: ReaderM4StorageExportData): Boolean {
        val payload = observed.payload.toByteArray(Charsets.UTF_8)
        return sameSnapshotManifest(observed.manifest, expected.manifest) &&
            payload.size.toLong() == observed.manifest.bytes &&
            ReaderM4Json.sha256(payload) == observed.manifest.checksum
    }

    private fun sameSnapshotManifest(left: ReaderM4StorageSnapshotManifest, right: ReaderM4StorageSnapshotManifest) =
        left.schemaVersion == right.schemaVersion && left.bytes == right.bytes && left.checksum == right.checksum

    private fun completeSnapshotRollback(
        journal: ReaderM4RestoreJournal, resumed: Boolean, failureCode: String? = null,
    ): ReaderM4RestoreReceipt {
        val complete = journal.copy(
            phase = ReaderM4RestorePhase.ROLLED_BACK, rollbackRequested = false, commitStatus = null,
            resourceRecoveryState = ReaderM4ResourceRecoveryState.COMPLETE, resourceRecoveryTotal = 0,
            resourceRecoveryFinalized = 0, resourceRecoveryMetadataOnly = 0, resourceRecoverySuperseded = 0,
        )
        if (complete != journal) journalStore.write(complete)
        return ReaderM4RestoreReceipt.from(complete, resumed = resumed, failureCode = failureCode)
    }

    private fun portableRollbackJournal(journal: ReaderM4RestoreJournal): ReaderM4RestoreJournal =
        journal.copy(
            operationId = rollbackOperationId(journal),
            packageSha256 = journal.rollbackMetadataSha256 ?: journal.rollbackBackupSha256,
            phase = ReaderM4RestorePhase.ROLLED_BACK,
            rollbackRequested = false,
            commitStatus = null,
            sourceOperationId = journal.sourceOperationId ?: journal.operationId,
            sourcePackageSha256 = journal.sourcePackageSha256 ?: journal.packageSha256,
            resourceRecoveryState = ReaderM4ResourceRecoveryState.PENDING,
            resourceRecoveryTotal = 0,
            resourceRecoveryFinalized = 0,
            resourceRecoveryMetadataOnly = 0,
            resourceRecoverySuperseded = 0,
        )

    private fun rollbackOperationId(journal: ReaderM4RestoreJournal): String {
        val source = journal.sourceOperationId ?: journal.operationId
        val identity = source.removePrefix("quarantined-v1-").removePrefix("rollback-v1-")
        return "rollback-v1-$identity".also {
            if (!READER_M4_ROLLBACK_OPERATION.matches(it)) {
                throw ReaderM4ValidationException("RESTORE_ROLLBACK_OPERATION")
            }
        }
    }

    private suspend fun restorePortableRollbackResources(
        initial: ReaderM4RestoreJournal,
        password: String,
        resumed: Boolean,
        failureCode: String?,
    ): ReaderM4RestoreReceipt {
        var journal = (journalStore.read() ?: initial).let(::reconcileJournalFromRecoveryStore)
        val bytes = packageCache.readVerified(journal.packageSha256)
        val inspection = inspector.inspect(bytes, password)
        journal = journal.copy(resourceRecoveryTotal = inspection.localOriginals.size)
        journalStore.write(journal)
        if (inspection.localOriginals.isEmpty()) {
            journal = journal.copy(resourceRecoveryState = ReaderM4ResourceRecoveryState.COMPLETE)
            journalStore.write(journal)
            return ReaderM4RestoreReceipt.from(journal, resumed = resumed, failureCode = failureCode)
        }
        val resourceParent = journal.copy(
            phase = ReaderM4RestorePhase.COMMITTED,
            commitStatus = ReaderM4ParentStatus.COMMITTED_CURRENT,
            rollbackRequested = false,
        )
        val batch = collectM4ResourceBatch(inspection.localOriginals) { coverage ->
            val source = coverage.original?.let { File(originalsRoot, "${it.sha256}.source") }
            resources.restore(resourceParent, coverage, source)
        }
        for (receipt in batch.receipts) {
            val bookId = receipt.bookId ?: receipt.binding?.bookId ?: continue
            journal = recordResource(journal, bookId, receipt.outcome)
        }
        for (failure in batch.failures) {
            journal = recordResourceFailure(journal, failure)
        }
        journal = journalStore.read() ?: journal
        return ReaderM4RestoreReceipt.from(
            journal, resumed = resumed, failureCode = batch.failureCode ?: failureCode,
        )
    }

    private fun recordResource(
        journal: ReaderM4RestoreJournal,
        bookId: String,
        outcome: ReaderM4ResourceOutcome,
    ): ReaderM4RestoreJournal {
        val active = journalStore.read() ?: journal
        val snapshot = resourceRecoveryStore.record(active, bookId, outcome)
        val next = active.copy(
            resourceRecoveryState = snapshot.state,
            resourceRecoveryTotal = snapshot.total,
            resourceRecoveryFinalized = snapshot.finalized,
            resourceRecoveryMetadataOnly = snapshot.metadataOnly,
            resourceRecoverySuperseded = snapshot.superseded,
        )
        journalStore.write(next)
        return next
    }

    private fun recordResourceFailure(
        journal: ReaderM4RestoreJournal,
        failure: ReaderM4ResourceBatchFailure,
    ): ReaderM4RestoreJournal {
        val active = journalStore.read() ?: journal
        val snapshot = resourceRecoveryStore.recordFailure(active, failure.bookId, failure.code)
        val next = active.copy(
            resourceRecoveryState = snapshot.state,
            resourceRecoveryTotal = snapshot.total,
            resourceRecoveryFinalized = snapshot.finalized,
            resourceRecoveryMetadataOnly = snapshot.metadataOnly,
            resourceRecoverySuperseded = snapshot.superseded,
        )
        journalStore.write(next)
        return next
    }

    private fun reconcileJournalFromRecoveryStore(
        journal: ReaderM4RestoreJournal,
    ): ReaderM4RestoreJournal {
        if (!requiresResourceRecovery(journal)) return journal
        val snapshot = resourceRecoveryStore.reconcile(journal) ?: return journal
        val next = journal.copy(
            resourceRecoveryState = snapshot.state,
            resourceRecoveryTotal = snapshot.total,
            resourceRecoveryFinalized = snapshot.finalized,
            resourceRecoveryMetadataOnly = snapshot.metadataOnly,
            resourceRecoverySuperseded = snapshot.superseded,
        )
        if (next != journal) journalStore.write(next)
        return next
    }

    private fun requiresResourceRecovery(journal: ReaderM4RestoreJournal) = when (journal.phase) {
        ReaderM4RestorePhase.COMMITTED -> journal.commitStatus == ReaderM4ParentStatus.COMMITTED_CURRENT
        ReaderM4RestorePhase.ROLLED_BACK -> journal.rollbackKind == ReaderM4RollbackKind.PORTABLE &&
            journal.rollbackMetadataSha256 == null
        else -> false
    }

    private fun failureCode(error: Exception): String = m4ResourceFailureCode(error)

    private fun validateOperationId(operationId: String) {
        if (!READER_M4_QUARANTINED_OPERATION.matches(operationId)) {
            throw ReaderM4ValidationException("RESTORE_OPERATION_ID")
        }
        try {
            UUID.fromString(operationId.removePrefix("quarantined-v1-"))
        } catch (_: IllegalArgumentException) {
            throw ReaderM4ValidationException("RESTORE_OPERATION_ID")
        }
    }
}

internal data class ReaderM4ResourceBatchResult(
    val receipts: List<ReaderM4ResourceReceipt>,
    val failures: List<ReaderM4ResourceBatchFailure> = emptyList(),
    val failureCode: String? = null,
)

internal data class ReaderM4ResourceBatchFailure(
    val bookId: String,
    val code: String,
)

internal suspend fun collectM4ResourceBatch(
    coverage: List<ReaderM4OriginalCoverage>,
    restore: suspend (ReaderM4OriginalCoverage) -> ReaderM4ResourceReceipt,
): ReaderM4ResourceBatchResult {
    val receipts = ArrayList<ReaderM4ResourceReceipt>(coverage.size)
    val failures = ArrayList<ReaderM4ResourceBatchFailure>(coverage.size)
    var firstFailure: Exception? = null
    for (item in coverage) {
        try {
            receipts += restore(item)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            if (firstFailure == null) firstFailure = failure
            failures += ReaderM4ResourceBatchFailure(item.bookId, m4ResourceFailureCode(failure))
        }
    }
    return ReaderM4ResourceBatchResult(
        receipts,
        failures,
        firstFailure?.let(::m4ResourceFailureCode),
    )
}

internal fun m4ResourceFailureCode(error: Exception): String = when (error) {
    is CoreRejected -> error.detail.code.wireValue
    is ReaderM4ValidationException -> "INVALID_RESPONSE"
    is IOException -> "IO_ERROR"
    else -> error.javaClass.simpleName
}

private fun defaultM4OriginalsDirectory(journalDirectory: File): File {
    val parent = journalDirectory.canonicalFile.parentFile
    return if (parent?.name == "M4") {
        File(parent.parentFile ?: parent, "Documents/originals")
    } else {
        File(parent ?: journalDirectory, "Documents/originals")
    }
}

private fun M4LibraryPackageRestoreStatusDataStatus.toParentStatus(): ReaderM4ParentStatus = when (this) {
    M4LibraryPackageRestoreStatusDataStatus.MISSING -> ReaderM4ParentStatus.MISSING
    M4LibraryPackageRestoreStatusDataStatus.COMMITTED_CURRENT -> ReaderM4ParentStatus.COMMITTED_CURRENT
    M4LibraryPackageRestoreStatusDataStatus.COMMITTED_HISTORICAL -> ReaderM4ParentStatus.COMMITTED_HISTORICAL
}

private fun M4LibraryPackageRestoreApplyDataStatus.toParentStatus(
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
