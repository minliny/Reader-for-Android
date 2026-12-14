package io.reader.rebuild

import com.reader.core.protocol.CoreBuildIdentity
import com.reader.core.protocol.CoreInfoData
import com.reader.core.protocol.CoreStorageCapabilities
import com.reader.core.protocol.CoreStorageFormatInfo
import com.reader.core.protocol.CoreStorageFormatInfoFormat
import com.reader.core.protocol.ImportLocalBookFinalizeData
import com.reader.core.protocol.M4ImportLocalBookRollbackToken
import com.reader.core.protocol.M4LibraryPackageInspectCounts
import com.reader.core.protocol.M4LibraryPackageInspectData
import com.reader.core.protocol.M4LibraryPackageInspectParams
import com.reader.core.protocol.M4LibraryPackageRestoreApplyData
import com.reader.core.protocol.M4LibraryPackageRestoreApplyParams
import com.reader.core.protocol.M4LibraryPackageRestoreStatusData
import com.reader.core.protocol.M4LibraryPackageRestoreStatusDataStatus
import com.reader.core.protocol.M4LibraryPackageRestoreStatusParams
import com.reader.core.protocol.M4LibraryResourceRestoreData
import com.reader.core.protocol.M4LibraryResourceRestoreStatusParams
import com.reader.core.protocol.M4RuntimeStorageBackupCreateData
import com.reader.core.protocol.M4RuntimeStorageBackupCreateDataFormat
import com.reader.core.protocol.M4RuntimeStorageBackupCreateDataSchemaUserVersion
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreData
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreDataFormat
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreDataSchemaUserVersion
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreParams
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreReceipt
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreReceiptFormat
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreReceiptSchemaUserVersion
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusData
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusDataStatus
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusParams
import com.reader.core.protocol.M4RuntimeStorageLiveDatabaseProof
import com.reader.core.protocol.ReaderErrorCode
import com.reader.core.protocol.ReaderM1Error
import com.reader.core.protocol.ReaderM1ErrorDetails
import io.reader.rebuild.core.CoreRejected
import io.reader.rebuild.features.settings.AndroidReaderM4LiveDbObserver
import io.reader.rebuild.features.settings.READER_M4_ROLLBACK_HISTORICAL
import io.reader.rebuild.features.settings.READER_M4_ROLLBACK_NOT_COMMITTED
import io.reader.rebuild.features.settings.READER_M4_ROLLBACK_UNKNOWN
import io.reader.rebuild.features.settings.ReaderM4Json
import io.reader.rebuild.features.settings.ReaderM4LiveDatabaseProof
import io.reader.rebuild.features.settings.ReaderM4LiveDbObserver
import io.reader.rebuild.features.settings.ReaderM4NativeBridge
import io.reader.rebuild.features.settings.ReaderM4ParentStatus
import io.reader.rebuild.features.settings.ReaderM4PendingException
import io.reader.rebuild.features.settings.ReaderM4PhysicalRollbackStatus
import io.reader.rebuild.features.settings.ReaderM4ResourceParseData
import io.reader.rebuild.features.settings.ReaderM4ResourceParseParams
import io.reader.rebuild.features.settings.ReaderM4ResourcePersistParams
import io.reader.rebuild.features.settings.ReaderM4ResourceRecoveryState
import io.reader.rebuild.features.settings.ReaderM4RestoreJournal
import io.reader.rebuild.features.settings.ReaderM4RestoreJournalStore
import io.reader.rebuild.features.settings.ReaderM4RestorePhase
import io.reader.rebuild.features.settings.ReaderM4RestoreService
import io.reader.rebuild.features.settings.ReaderM4RollbackKind
import io.reader.rebuild.features.settings.ReaderM4RollbackLiveProofStaleException
import io.reader.rebuild.features.settings.ReaderM4Transport
import io.reader.rebuild.features.settings.ReaderM4ValidationException
import io.reader.rebuild.host.storage.LibraryRuntime
import io.reader.rebuild.host.system.SystemSurfaceHost
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ReaderM4RollbackAuthorizationTest {
    @get:Rule
    val temporary = TemporaryFolder()

    @Test
    fun backupCreateLiveProofIsUsedWithoutSecondObservationAndStaleProofTriggersReconfirm(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("auth-journal")
        val initialProof = proof(epoch = 5, writer = "3")
        var observedProof = initialProof
        var observeCalls = 0
        var backupRestoreCalls = 0
        val store = ReaderM4RestoreJournalStore(journalDirectory)
        val transport = AuthFakeTransport(initialProof.toProtocol()).apply {
            restoreApplyHandler = { throw IOException("apply failed") }
            backupRestoreHandler = { params ->
                backupRestoreCalls++
                val persisted = checkNotNull(store.read())
                assertEquals(params.operationId, persisted.rollbackOperationId)
                assertEquals(params.expectedLiveProof, persisted.rollbackDispatchLiveDb?.toProtocol())
                assertTrue(persisted.rollbackRequested)
                if (params.expectedLiveProof != observedProof.toProtocol()) {
                    throw staleLiveProofRejection()
                }
                M4RuntimeStorageBackupRestoreData(
                    operationId = params.operationId,
                    backupId = params.backupId,
                    sha256 = params.expectedSha256,
                    format = M4RuntimeStorageBackupRestoreDataFormat.LIBRARY50,
                    schemaUserVersion = M4RuntimeStorageBackupRestoreDataSchemaUserVersion.V50,
                    restored = true,
                    revokedResourceGrants = 0,
                    resourceEvidenceRequiringValidation = 0,
                )
            }
        }
        val service = createService(journalDirectory, transport) {
            observeCalls++
            observedProof
        }

        val prepared = service.prepare(packageBytes(), "password")
        assertEquals(ReaderM4RestorePhase.FAILED, prepared.phase)
        assertEquals("IO_ERROR", prepared.failureCode)
        assertEquals(0, backupRestoreCalls)
        assertEquals("S-01: backup.create must provide liveProof without secondary observe", 0, observeCalls)
        assertEquals(initialProof, store.read()?.rollbackLiveDb)

        observedProof = proof(epoch = 6, writer = "3")
        val staleEpoch = assertThrows(ReaderM4RollbackLiveProofStaleException::class.java) {
            runBlocking { service.rollbackExplicit(initialProof, "password") }
        }
        assertEquals(1, backupRestoreCalls)
        assertEquals(1, observeCalls)
        assertEquals(observedProof, staleEpoch.currentLiveDb)
        assertEquals(ReaderM4RestorePhase.FAILED, store.read()?.phase)
        assertFalse(store.read()?.rollbackRequested ?: true)

        observedProof = proof(epoch = 6, writer = "9")
        val staleWriter = assertThrows(ReaderM4RollbackLiveProofStaleException::class.java) {
            runBlocking { service.rollbackExplicit(staleEpoch.currentLiveDb, "password") }
        }
        assertEquals(2, backupRestoreCalls)
        assertEquals(2, observeCalls)
        assertEquals(observedProof, staleWriter.currentLiveDb)
        assertEquals(ReaderM4RestorePhase.FAILED, store.read()?.phase)
        assertFalse(store.read()?.rollbackRequested ?: true)

        val rolledBack = service.rollbackExplicit(staleWriter.currentLiveDb, "password")
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, rolledBack.phase)
        assertEquals(3, backupRestoreCalls)
        val terminal = checkNotNull(store.read())
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, terminal.phase)
        assertEquals(observedProof, terminal.rollbackDispatchLiveDb)
        assertTrue(terminal.rollbackOperationId?.startsWith("rollback-v1-") == true)
    }

    @Test
    fun legacyJournalWithoutLiveDbProofQueriesRestoreStatusWithoutExpectedProof(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("legacy-physical-journal")
        var observedStatusParams: M4RuntimeStorageBackupRestoreStatusParams? = null
        val transport = AuthFakeTransport(proof(epoch = 1, writer = "3").toProtocol()).apply {
            backupRestoreStatusHandler = { params ->
                observedStatusParams = params
                M4RuntimeStorageBackupRestoreStatusData(
                    operationId = params.operationId,
                    status = M4RuntimeStorageBackupRestoreStatusDataStatus.UNKNOWN,
                )
            }
        }
        val store = ReaderM4RestoreJournalStore(journalDirectory)
        val opId = "quarantined-v1-${UUID.randomUUID()}"
        store.write(
            ReaderM4RestoreJournal(
                operationId = opId,
                packageSha256 = "a".repeat(64),
                rollbackBackupId = "b".repeat(32),
                rollbackBackupSha256 = "c".repeat(64),
                phase = ReaderM4RestorePhase.PREPARED,
                createdAtUnixMillis = 1,
                rollbackRequested = true,
                rollbackKind = ReaderM4RollbackKind.PHYSICAL,
                rollbackLiveDb = null,
            ),
        )
        val service = createService(journalDirectory, transport) { proof(epoch = 1, writer = "3") }

        val resumed = service.resume("password")
        assertEquals(ReaderM4RestorePhase.PREPARED, resumed.phase)
        assertEquals(ReaderM4PhysicalRollbackStatus.UNKNOWN, resumed.rollbackStatus)
        assertEquals(READER_M4_ROLLBACK_UNKNOWN, resumed.failureCode)
        assertNull(observedStatusParams?.expectedLiveProof)
        assertEquals(0, transport.backupRestoreCalls)
        assertEquals(0, transport.restoreApplyCalls)
        val persisted = checkNotNull(store.read())
        assertEquals(ReaderM4RestorePhase.PREPARED, persisted.phase)
        assertTrue(persisted.rollbackRequested)

        assertTrue(service.keepCurrentLibrary())
        assertNull(store.read())

        // Also verify explicit retry path from a legacy journal without initial rollbackLiveDb.
        store.write(
            ReaderM4RestoreJournal(
                operationId = opId,
                packageSha256 = "a".repeat(64),
                rollbackBackupId = "b".repeat(32),
                rollbackBackupSha256 = "c".repeat(64),
                phase = ReaderM4RestorePhase.PREPARED,
                createdAtUnixMillis = 1,
                rollbackRequested = true,
                rollbackKind = ReaderM4RollbackKind.PHYSICAL,
                rollbackLiveDb = null,
            ),
        )
        val retryTransport = AuthFakeTransport(proof(epoch = 1, writer = "3").toProtocol()).apply {
            backupRestoreStatusHandler = { params ->
                M4RuntimeStorageBackupRestoreStatusData(
                    operationId = params.operationId,
                    status = M4RuntimeStorageBackupRestoreStatusDataStatus.UNKNOWN,
                )
            }
            backupRestoreHandler = { params ->
                M4RuntimeStorageBackupRestoreData(
                    operationId = params.operationId,
                    backupId = params.backupId,
                    sha256 = params.expectedSha256,
                    format = M4RuntimeStorageBackupRestoreDataFormat.LIBRARY50,
                    schemaUserVersion = M4RuntimeStorageBackupRestoreDataSchemaUserVersion.V50,
                    restored = true,
                    revokedResourceGrants = 0,
                    resourceEvidenceRequiringValidation = 0,
                )
            }
        }
        val retryService = createService(journalDirectory, retryTransport) { proof(epoch = 1, writer = "3") }
        val retried = retryService.rollbackExplicit(proof(epoch = 1, writer = "3"), "password")
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, retried.phase)
        assertEquals(1, retryTransport.backupRestoreCalls)
    }

    @Test
    fun reconcilePhysicalRollbackCurrentAndHistoricalConvergeToRolledBackWithoutClobberingFailed(): Unit = runBlocking {
        val currentDir = temporary.newFolder("reconcile-current")
        val dispatchProof = proof(epoch = 2, writer = "3")
        val rollbackOpId = "rollback-v1-${UUID.randomUUID()}"
        var queryProof: M4RuntimeStorageLiveDatabaseProof? = null
        val currentTransport = AuthFakeTransport(dispatchProof.toProtocol()).apply {
            backupRestoreStatusHandler = { params ->
                queryProof = params.expectedLiveProof
                M4RuntimeStorageBackupRestoreStatusData(
                    operationId = params.operationId,
                    status = M4RuntimeStorageBackupRestoreStatusDataStatus.CURRENT,
                    liveProof = dispatchProof.toProtocol(),
                    receipt = restoreReceipt(),
                )
            }
        }
        val currentStore = ReaderM4RestoreJournalStore(currentDir)
        currentStore.write(pendingPhysicalRollbackJournal(rollbackOpId, dispatchProof))
        val currentService = createService(currentDir, currentTransport) { dispatchProof }

        val currentReceipt = currentService.resume("password")
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, currentReceipt.phase)
        assertEquals(ReaderM4PhysicalRollbackStatus.CURRENT, currentReceipt.rollbackStatus)
        assertTrue(currentReceipt.reconciledAfterLostTerminal)
        assertEquals(dispatchProof.toProtocol(), queryProof)
        assertEquals(0, currentTransport.backupRestoreCalls)
        val currentPersisted = checkNotNull(currentStore.read())
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, currentPersisted.phase)
        assertFalse(currentPersisted.rollbackRequested)
        assertTrue(currentService.clearTerminalJournal())

        val historicalDir = temporary.newFolder("reconcile-historical")
        val historicalTransport = AuthFakeTransport(dispatchProof.toProtocol()).apply {
            backupRestoreStatusHandler = { params ->
                M4RuntimeStorageBackupRestoreStatusData(
                    operationId = params.operationId,
                    status = M4RuntimeStorageBackupRestoreStatusDataStatus.HISTORICAL,
                    liveProof = proof(epoch = 9, writer = "9").toProtocol(),
                    receipt = restoreReceipt(),
                )
            }
        }
        val historicalStore = ReaderM4RestoreJournalStore(historicalDir)
        historicalStore.write(pendingPhysicalRollbackJournal(rollbackOpId, dispatchProof))
        val historicalService = createService(historicalDir, historicalTransport) { dispatchProof }

        val historicalReceipt = historicalService.resume("password")
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, historicalReceipt.phase)
        assertEquals(ReaderM4PhysicalRollbackStatus.HISTORICAL, historicalReceipt.rollbackStatus)
        assertEquals(READER_M4_ROLLBACK_HISTORICAL, historicalReceipt.failureCode)
        assertEquals(0, historicalTransport.backupRestoreCalls)
        val historicalPersisted = checkNotNull(historicalStore.read())
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, historicalPersisted.phase)
        assertFalse(historicalPersisted.rollbackRequested)
        assertTrue(historicalService.clearTerminalJournal())
    }

    @Test
    fun reconcileCurrentWithResourceEvidenceValidatesWithoutClobberingFailed(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("reconcile-evidence-current")
        val dispatchProof = proof(epoch = 2, writer = "3")
        val rollbackOpId = "rollback-v1-${UUID.randomUUID()}"
        val transport = AuthFakeTransport(dispatchProof.toProtocol()).apply {
            backupRestoreStatusHandler = { params ->
                M4RuntimeStorageBackupRestoreStatusData(
                    operationId = params.operationId,
                    status = M4RuntimeStorageBackupRestoreStatusDataStatus.CURRENT,
                    liveProof = dispatchProof.toProtocol(),
                    receipt = restoreReceipt(revoked = 2L, validation = 3L),
                )
            }
        }
        val store = ReaderM4RestoreJournalStore(journalDirectory)
        store.write(pendingPhysicalRollbackJournal(rollbackOpId, dispatchProof))
        var exportCalls = 0
        val service = ReaderM4RestoreService(
            dataDirectory = temporary.newFolder(),
            appCacheDirectory = temporary.newFolder(),
            journalDirectory = journalDirectory,
            originalsDirectory = temporary.newFolder(),
            bridge = object : ReaderM4NativeBridge {
                override fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray {
                    exportCalls++
                    return org.json.JSONObject()
                        .put("schemaVersion", 1)
                        .put("scope", "coreLibraryMetadata")
                        .put("content", packageBytes().toString(Charsets.UTF_8))
                        .put("packageSha256", ReaderM4Json.sha256(packageBytes()))
                        .put("localOriginals", org.json.JSONArray())
                        .toString()
                        .toByteArray(Charsets.UTF_8)
                }

                override fun libraryBackupIdentity(dataDirectory: String): String = error("not used")
            },
            transport = transport,
            liveDbObserver = ReaderM4LiveDbObserver { dispatchProof },
        )

        val receipt = service.resume("password")
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, receipt.phase)
        assertEquals(ReaderM4ResourceRecoveryState.VALIDATED, receipt.resourceRecoveryState)
        assertEquals(ReaderM4PhysicalRollbackStatus.CURRENT, receipt.rollbackStatus)
        assertEquals(1, exportCalls)
        assertTrue(service.clearTerminalJournal())
    }

    @Test
    fun reconcilePhysicalRollbackNotCommittedAndRpcFailurePreserveRecoverableStateAndAllowExits(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("reconcile-not-committed")
        val initialProof = proof(epoch = 2, writer = "3")
        val postWriteProof = proof(epoch = 7, writer = "3")
        val rollbackOpId = "rollback-v1-${UUID.randomUUID()}"
        var failStatus = true
        val transport = AuthFakeTransport(initialProof.toProtocol()).apply {
            backupRestoreStatusHandler = { params ->
                if (failStatus) throw IOException("temporary rpc failure")
                M4RuntimeStorageBackupRestoreStatusData(
                    operationId = params.operationId,
                    status = M4RuntimeStorageBackupRestoreStatusDataStatus.NOT_COMMITTED,
                    liveProof = initialProof.toProtocol(),
                )
            }
            backupRestoreHandler = { params ->
                M4RuntimeStorageBackupRestoreData(
                    operationId = params.operationId,
                    backupId = params.backupId,
                    sha256 = params.expectedSha256,
                    format = M4RuntimeStorageBackupRestoreDataFormat.LIBRARY50,
                    schemaUserVersion = M4RuntimeStorageBackupRestoreDataSchemaUserVersion.V50,
                    restored = true,
                    revokedResourceGrants = 0,
                    resourceEvidenceRequiringValidation = 0,
                )
            }
        }
        val store = ReaderM4RestoreJournalStore(journalDirectory)
        store.write(pendingPhysicalRollbackJournal(rollbackOpId, initialProof))
        val service = createService(journalDirectory, transport) { postWriteProof }

        assertThrows(ReaderM4PendingException::class.java) {
            runBlocking { service.resume("password") }
        }
        assertEquals(ReaderM4RestorePhase.PREPARED, store.read()?.phase)
        assertTrue(store.read()?.rollbackRequested == true)
        assertEquals(0, transport.backupRestoreCalls)

        failStatus = false
        val notCommitted = service.resume("password")
        assertEquals(ReaderM4RestorePhase.PREPARED, notCommitted.phase)
        assertEquals(ReaderM4PhysicalRollbackStatus.NOT_COMMITTED, notCommitted.rollbackStatus)
        assertEquals(READER_M4_ROLLBACK_NOT_COMMITTED, notCommitted.failureCode)
        assertEquals(0, transport.backupRestoreCalls)
        assertEquals(ReaderM4RestorePhase.PREPARED, store.read()?.phase)
        assertTrue(store.read()?.rollbackRequested == true)

        val retried = service.rollbackExplicit(postWriteProof, "password")
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, retried.phase)
        assertEquals(1, transport.backupRestoreCalls)
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, store.read()?.phase)
    }

    @Test
    fun legacyJournalWithoutNewFieldsParsesAndReconciles(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("legacy-json-compat")
        val opId = "quarantined-v1-${UUID.randomUUID()}"
        val raw = """
            {
              "schemaVersion": 1,
              "operationId": "$opId",
              "packageSha256": "${"a".repeat(64)}",
              "rollbackBackupId": "${"b".repeat(32)}",
              "rollbackBackupSha256": "${"c".repeat(64)}",
              "phase": "prepared",
              "createdAtUnixMillis": 1,
              "rollbackRequested": true,
              "rollbackKind": "physical",
              "rollbackLiveDb": {
                "schemaVersion": 1,
                "databaseIdentity": "${"1".repeat(64)}",
                "libraryId": "${"2".repeat(32)}",
                "writerInstanceId": "${"3".repeat(64)}",
                "writeGeneration": "4:${"4".repeat(64)}"
              }
            }
        """.trimIndent()
        File(journalDirectory, "restore-journal.json").writeText(raw)
        var capturedParams: M4RuntimeStorageBackupRestoreStatusParams? = null
        val transport = AuthFakeTransport(proof(epoch = 4, writer = "3").toProtocol()).apply {
            backupRestoreStatusHandler = { params ->
                capturedParams = params
                M4RuntimeStorageBackupRestoreStatusData(
                    operationId = params.operationId,
                    status = M4RuntimeStorageBackupRestoreStatusDataStatus.CURRENT,
                    liveProof = params.expectedLiveProof,
                    receipt = restoreReceipt(),
                )
            }
        }
        val service = createService(journalDirectory, transport) { proof(epoch = 4, writer = "3") }
        val receipt = service.resume("password")
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, receipt.phase)
        assertEquals("rollback-v1-${opId.removePrefix("quarantined-v1-")}", capturedParams?.operationId)
        assertEquals(proof(epoch = 4, writer = "3").toProtocol(), capturedParams?.expectedLiveProof)
    }

    @Test
    fun legacyRollbackRequestedWithCommittedParentReconcilesReadOnlyWithoutClobber(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("legacy-committed-journal")
        val transport = AuthFakeTransport(proof(epoch = 1, writer = "3").toProtocol()).apply {
            restoreStatusHandler = {
                M4LibraryPackageRestoreStatusData(
                    operationId = it.operationId,
                    packageSha256 = it.packageSha256,
                    status = M4LibraryPackageRestoreStatusDataStatus.COMMITTED_CURRENT,
                )
            }
        }
        val store = ReaderM4RestoreJournalStore(journalDirectory)
        store.write(
            ReaderM4RestoreJournal(
                operationId = "quarantined-v1-${UUID.randomUUID()}",
                packageSha256 = "a".repeat(64),
                rollbackBackupId = "b".repeat(32),
                rollbackBackupSha256 = "c".repeat(64),
                phase = ReaderM4RestorePhase.PREPARED,
                createdAtUnixMillis = 1,
                rollbackRequested = true,
                rollbackKind = ReaderM4RollbackKind.PHYSICAL,
                rollbackLiveDb = null,
            ),
        )
        val service = createService(journalDirectory, transport) { proof(epoch = 1, writer = "3") }

        val receipt = service.resume("password")

        assertEquals(ReaderM4RestorePhase.COMMITTED, receipt.phase)
        assertEquals(ReaderM4ParentStatus.COMMITTED_CURRENT, receipt.commitStatus)
        assertTrue(receipt.reconciledAfterLostTerminal)
        assertEquals(0, transport.backupRestoreCalls)
        assertEquals(0, transport.restoreApplyCalls)
    }

    @Test
    fun explicitRollbackRefusesAlreadyCommittedParent(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("already-committed-journal")
        val initialProof = proof(epoch = 1, writer = "3")
        val transport = AuthFakeTransport(initialProof.toProtocol()).apply {
            restoreStatusHandler = {
                M4LibraryPackageRestoreStatusData(
                    operationId = it.operationId,
                    packageSha256 = it.packageSha256,
                    status = M4LibraryPackageRestoreStatusDataStatus.COMMITTED_CURRENT,
                )
            }
        }
        val store = ReaderM4RestoreJournalStore(journalDirectory)
        store.write(
            ReaderM4RestoreJournal(
                operationId = "quarantined-v1-${UUID.randomUUID()}",
                packageSha256 = "a".repeat(64),
                rollbackBackupId = "b".repeat(32),
                rollbackBackupSha256 = "c".repeat(64),
                phase = ReaderM4RestorePhase.PREPARED,
                createdAtUnixMillis = 1,
                rollbackKind = ReaderM4RollbackKind.PHYSICAL,
                rollbackLiveDb = initialProof,
            ),
        )
        val service = createService(journalDirectory, transport) { initialProof }

        val failure = assertThrows(ReaderM4ValidationException::class.java) {
            runBlocking { service.rollbackExplicit(initialProof, "password") }
        }
        assertEquals("RESTORE_ALREADY_COMMITTED", failure.message)
        assertEquals(0, transport.backupRestoreCalls)
    }

    @Test
    fun coreLiveProofStaleFromCoreTriggersReobserveAndAllowsRetryWithObservedProof(): Unit = runBlocking {
        val dbDir = temporary.newFolder("real-live-proof-library")
        val journalDirectory = temporary.newFolder("legacy-gen-journal")
        val runtime = LibraryRuntime.open(dbDir, SystemSurfaceHost()) { throw it }
        try {
            val coreProof = AndroidReaderM4LiveDbObserver.observe(dbDir)
            val staleJournalProof = coreProof.copy(
                writeGeneration = "0:${"0".repeat(64)}",
            )
            val transport = AuthFakeTransport(coreProof.toProtocol()).apply {
                backupRestoreHandler = { params ->
                    if (params.expectedLiveProof != coreProof.toProtocol()) {
                        throw staleLiveProofRejection()
                    }
                    M4RuntimeStorageBackupRestoreData(
                        operationId = params.operationId,
                        backupId = params.backupId,
                        sha256 = params.expectedSha256,
                        format = M4RuntimeStorageBackupRestoreDataFormat.LIBRARY50,
                        schemaUserVersion = M4RuntimeStorageBackupRestoreDataSchemaUserVersion.V50,
                        restored = true,
                        revokedResourceGrants = 0,
                        resourceEvidenceRequiringValidation = 0,
                    )
                }
            }
            val store = ReaderM4RestoreJournalStore(journalDirectory)
            store.write(
                ReaderM4RestoreJournal(
                    operationId = "quarantined-v1-${UUID.randomUUID()}",
                    packageSha256 = "a".repeat(64),
                    rollbackBackupId = "b".repeat(32),
                    rollbackBackupSha256 = "c".repeat(64),
                    phase = ReaderM4RestorePhase.FAILED,
                    createdAtUnixMillis = 1,
                    rollbackKind = ReaderM4RollbackKind.PHYSICAL,
                    rollbackLiveDb = staleJournalProof,
                    failureCode = "IO_ERROR",
                ),
            )
            val service = ReaderM4RestoreService(
                dataDirectory = dbDir,
                appCacheDirectory = temporary.newFolder(),
                journalDirectory = journalDirectory,
                originalsDirectory = temporary.newFolder(),
                bridge = object : ReaderM4NativeBridge {
                    override fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray =
                        error("not used")

                    override fun libraryBackupIdentity(dataDirectory: String): String =
                        error("not used")
                },
                transport = transport,
            )

            val stale = assertThrows(ReaderM4RollbackLiveProofStaleException::class.java) {
                runBlocking { service.rollbackExplicit(staleJournalProof, "password") }
            }
            assertEquals(1, transport.backupRestoreCalls)
            assertEquals(coreProof, stale.currentLiveDb)
            assertEquals(ReaderM4RestorePhase.FAILED, store.read()?.phase)

            val rolledBack = service.rollbackExplicit(stale.currentLiveDb, "password")
            assertEquals(ReaderM4RestorePhase.ROLLED_BACK, rolledBack.phase)
            assertEquals(2, transport.backupRestoreCalls)
        } finally {
            runtime.close()
        }
    }

    @Test
    fun backupFormatAndSchemaVersionMustAlignAcrossSupportedVersions() {
        assertTrue(ReaderM4Json.isSupportedBackupStorage("library47", 47L))
        assertTrue(ReaderM4Json.isSupportedBackupStorage("library48", 48L))
        assertTrue(ReaderM4Json.isSupportedBackupStorage("library49", 49L))
        assertTrue(ReaderM4Json.isSupportedBackupStorage("library50", 50L))
        assertFalse(ReaderM4Json.isSupportedBackupStorage("library47", 50L))
        assertFalse(ReaderM4Json.isSupportedBackupStorage("library50", 47L))
        assertFalse(ReaderM4Json.isSupportedBackupStorage("legacy", 50L))
    }

    private fun createService(
        journalDirectory: File,
        transport: ReaderM4Transport,
        observer: ReaderM4LiveDbObserver,
    ) = ReaderM4RestoreService(
        dataDirectory = temporary.newFolder(),
        appCacheDirectory = temporary.newFolder(),
        journalDirectory = journalDirectory,
        originalsDirectory = temporary.newFolder(),
        bridge = object : ReaderM4NativeBridge {
            override fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray =
                error("not used")

            override fun libraryBackupIdentity(dataDirectory: String): String =
                error("not used")
        },
        transport = transport,
        liveDbObserver = observer,
    )

    private fun pendingPhysicalRollbackJournal(
        rollbackOpId: String,
        dispatchProof: ReaderM4LiveDatabaseProof,
    ) = ReaderM4RestoreJournal(
        operationId = "quarantined-v1-${UUID.randomUUID()}",
        packageSha256 = "a".repeat(64),
        rollbackBackupId = "b".repeat(32),
        rollbackBackupSha256 = "c".repeat(64),
        phase = ReaderM4RestorePhase.PREPARED,
        createdAtUnixMillis = 1,
        rollbackRequested = true,
        rollbackKind = ReaderM4RollbackKind.PHYSICAL,
        rollbackLiveDb = dispatchProof,
        rollbackOperationId = rollbackOpId,
        rollbackDispatchLiveDb = dispatchProof,
    )

    private fun restoreReceipt(revoked: Long = 0L, validation: Long = 0L) = M4RuntimeStorageBackupRestoreReceipt(
        backupId = "b".repeat(32),
        sha256 = "c".repeat(64),
        format = M4RuntimeStorageBackupRestoreReceiptFormat.LIBRARY50,
        schemaUserVersion = M4RuntimeStorageBackupRestoreReceiptSchemaUserVersion.V50,
        revokedResourceGrants = revoked,
        resourceEvidenceRequiringValidation = validation,
        committedLibraryId = "2".repeat(32),
        committedWriterInstanceId = "3".repeat(64),
        committedAt = 1_700_000_000L,
    )

    private fun staleLiveProofRejection(): CoreRejected = CoreRejected(
        detail = ReaderM1Error(
            code = ReaderErrorCode.INVALID_PARAMS,
            message = "live database changed since physical restore authorization",
            retryable = false,
            details = ReaderM1ErrorDetails(reason = "physicalRestoreLiveProofStale"),
        ),
        rawEvent = """{"type":"error","protocolVersion":1,"requestId":1,"error":{"code":"INVALID_PARAMS","message":"live database changed since physical restore authorization","retryable":false,"details":{"reason":"physicalRestoreLiveProofStale","recoverable":true}}}""",
    )

    private fun proof(epoch: Long, writer: String) = ReaderM4LiveDatabaseProof(
        databaseIdentity = "1".repeat(64),
        libraryId = "2".repeat(32),
        writerInstanceId = writer.repeat(64),
        writeGeneration = "$epoch:${"4".repeat(64)}",
    )

    private fun packageBytes(): ByteArray = """
        {
          "format": "reader.library.package",
          "formatVersion": 2,
          "header": {
            "version": 1,
            "scope": "coreLibraryMetadata",
            "projectionVersion": 1,
            "createdAtUnixMillis": 1,
            "producer": {"coreBuildVersion": "test", "coreBuildId": "${"a".repeat(64)}"},
            "metadataSchemaVersion": 1,
            "configSchemaVersion": 2,
            "hostCapture": "notSelected",
            "hostSchemaVersion": null,
            "resources": "notIncluded"
          },
          "sealed": {
            "kdf": "pbkdf2-hmac-sha256",
            "iterations": 600000,
            "aead": "aes-256-gcm",
            "saltBase64": "${"A".repeat(24)}",
            "nonceBase64": "${"B".repeat(16)}",
            "ciphertextBase64": "${"C".repeat(24)}"
          }
        }
    """.trimIndent().toByteArray()
}

private class AuthFakeTransport(
    private val createLiveProof: M4RuntimeStorageLiveDatabaseProof,
) : ReaderM4Transport {
    var backupRestoreCalls = 0
    var restoreApplyCalls = 0
    var restoreApplyHandler: suspend (M4LibraryPackageRestoreApplyParams) -> M4LibraryPackageRestoreApplyData = {
        error("unexpected apply")
    }
    var restoreStatusHandler: suspend (M4LibraryPackageRestoreStatusParams) -> M4LibraryPackageRestoreStatusData = {
        M4LibraryPackageRestoreStatusData(it.operationId, it.packageSha256, M4LibraryPackageRestoreStatusDataStatus.MISSING)
    }
    var backupRestoreHandler: suspend (M4RuntimeStorageBackupRestoreParams) -> M4RuntimeStorageBackupRestoreData = {
        error("unexpected backupRestore")
    }
    var backupRestoreStatusHandler: suspend (M4RuntimeStorageBackupRestoreStatusParams) -> M4RuntimeStorageBackupRestoreStatusData = {
        error("unexpected backupRestoreStatus")
    }

    override suspend fun inspect(params: M4LibraryPackageInspectParams) = M4LibraryPackageInspectData(
        format = "reader.library.package",
        version = 2,
        packageSha256 = ReaderM4Json.sha256(params.content.toByteArray()),
        byteLength = params.content.toByteArray().size.toLong(),
        createdAtUnixMillis = 1,
        scope = "coreLibraryMetadata",
        resourcesIncluded = false,
        counts = M4LibraryPackageInspectCounts(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
        localOriginals = emptyList(),
        sourceLibraryId = null,
    )

    override suspend fun restoreApply(params: M4LibraryPackageRestoreApplyParams): M4LibraryPackageRestoreApplyData {
        restoreApplyCalls++
        return restoreApplyHandler(params)
    }

    override suspend fun restoreStatus(params: M4LibraryPackageRestoreStatusParams) = restoreStatusHandler(params)
    override suspend fun resourceStatus(params: M4LibraryResourceRestoreStatusParams): M4LibraryResourceRestoreData =
        error("unexpected")
    override suspend fun resourcePersist(params: ReaderM4ResourcePersistParams): M4LibraryResourceRestoreData =
        error("unexpected")
    override suspend fun importParse(params: ReaderM4ResourceParseParams): ReaderM4ResourceParseData = error("unexpected")
    override suspend fun importFinalize(token: M4ImportLocalBookRollbackToken): ImportLocalBookFinalizeData =
        error("unexpected")
    override suspend fun coreInfo() = CoreInfoData(
        abiVersion = 1,
        protocolVersion = 1,
        buildVersion = "test",
        buildIdentity = CoreBuildIdentity(1, "a".repeat(64), "test", false, "b".repeat(64), "c".repeat(64), "release"),
        capabilities = emptyList(),
        storageFormat = CoreStorageFormatInfo(
            format = CoreStorageFormatInfoFormat.LIBRARY50,
            portableSnapshotSupported = true,
            capabilities = CoreStorageCapabilities(
                logicalExport = true,
                logicalRestore = true,
                legacyHostImport = true,
                physicalBackup = true,
                physicalRestore = true,
                webdavConfigRestore = false,
                activeLibrarySync = false,
                logicalExportRequiresDataPreflight = false,
                logicalRestoreRequiresCompleteCoverage = false,
                resourceEvidenceOnly = false,
                externalFilesIncluded = false,
            ),
        ),
    )
    override suspend fun backupCreate() = M4RuntimeStorageBackupCreateData(
        backupId = "b".repeat(32),
        sha256 = "c".repeat(64),
        format = M4RuntimeStorageBackupCreateDataFormat.LIBRARY50,
        schemaUserVersion = M4RuntimeStorageBackupCreateDataSchemaUserVersion.V50,
        bytes = 1,
        liveProof = createLiveProof,
    )
    override suspend fun backupRestore(params: M4RuntimeStorageBackupRestoreParams): M4RuntimeStorageBackupRestoreData {
        backupRestoreCalls++
        return backupRestoreHandler(params)
    }
    override suspend fun backupRestoreStatus(
        params: M4RuntimeStorageBackupRestoreStatusParams,
    ): M4RuntimeStorageBackupRestoreStatusData = backupRestoreStatusHandler(params)
}
