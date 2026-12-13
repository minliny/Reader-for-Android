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
import io.reader.rebuild.features.settings.AndroidReaderM4LiveDbObserver
import io.reader.rebuild.features.settings.READER_M4_LEGACY_ROLLBACK_BLOCKED
import io.reader.rebuild.features.settings.READER_M4_ROLLBACK_AUTHORIZATION_REQUIRED
import io.reader.rebuild.features.settings.READER_M4_ROLLBACK_LIVE_DB_CHANGED
import io.reader.rebuild.features.settings.ReaderM4Json
import io.reader.rebuild.features.settings.ReaderM4LiveDatabaseProof
import io.reader.rebuild.features.settings.ReaderM4LiveDbObserver
import io.reader.rebuild.features.settings.ReaderM4NativeBridge
import io.reader.rebuild.features.settings.ReaderM4ParentStatus
import io.reader.rebuild.features.settings.ReaderM4ResourceParseData
import io.reader.rebuild.features.settings.ReaderM4ResourceParseParams
import io.reader.rebuild.features.settings.ReaderM4ResourcePersistParams
import io.reader.rebuild.features.settings.ReaderM4RestoreJournal
import io.reader.rebuild.features.settings.ReaderM4RestoreJournalStore
import io.reader.rebuild.features.settings.ReaderM4RestorePhase
import io.reader.rebuild.features.settings.ReaderM4RestoreService
import io.reader.rebuild.features.settings.ReaderM4RollbackKind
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
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ReaderM4RollbackAuthorizationTest {
    @get:Rule
    val temporary = TemporaryFolder()

    @Test
    fun missingApplyFailureNeverAutoRollsBackAndExplicitRollbackRequiresMatchingLiveDbProof(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("auth-journal")
        val initialProof = proof(epoch = 5, writer = "3")
        var observedProof = initialProof
        var backupRestoreCalls = 0
        val transport = AuthFakeTransport().apply {
            restoreApplyHandler = { throw IOException("apply failed") }
            backupRestoreHandler = { params ->
                backupRestoreCalls++
                M4RuntimeStorageBackupRestoreData(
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
        val service = createService(journalDirectory, transport) { observedProof }

        val prepared = service.prepare(packageBytes(), "password")
        assertEquals(ReaderM4RestorePhase.FAILED, prepared.phase)
        assertEquals("IO_ERROR", prepared.failureCode)
        assertEquals(0, backupRestoreCalls)
        assertEquals(initialProof, ReaderM4RestoreJournalStore(journalDirectory).read()?.rollbackLiveDb)

        val mismatchedExpected = assertThrows(ReaderM4ValidationException::class.java) {
            runBlocking { service.rollbackExplicit(proof(epoch = 6, writer = "3"), "password") }
        }
        assertEquals(READER_M4_ROLLBACK_LIVE_DB_CHANGED, mismatchedExpected.message)
        assertEquals(0, backupRestoreCalls)

        observedProof = proof(epoch = 6, writer = "3")
        val writeGenerationChanged = assertThrows(ReaderM4ValidationException::class.java) {
            runBlocking { service.rollbackExplicit(initialProof, "password") }
        }
        assertEquals(READER_M4_ROLLBACK_LIVE_DB_CHANGED, writeGenerationChanged.message)
        assertEquals(0, backupRestoreCalls)

        observedProof = proof(epoch = 5, writer = "9")
        val writerChanged = assertThrows(ReaderM4ValidationException::class.java) {
            runBlocking { service.rollbackExplicit(initialProof, "password") }
        }
        assertEquals(READER_M4_ROLLBACK_LIVE_DB_CHANGED, writerChanged.message)
        assertEquals(0, backupRestoreCalls)

        observedProof = initialProof
        val rolledBack = service.rollbackExplicit(initialProof, "password")
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, rolledBack.phase)
        assertEquals(1, backupRestoreCalls)
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, ReaderM4RestoreJournalStore(journalDirectory).read()?.phase)
    }

    @Test
    fun legacyJournalWithoutLiveDbProofCannotExplicitlyRollbackOrAutoRollbackOnResume(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("legacy-physical-journal")
        val transport = AuthFakeTransport()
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

        val explicitFailure = assertThrows(ReaderM4ValidationException::class.java) {
            runBlocking { service.rollbackExplicit(proof(epoch = 1, writer = "3"), "password") }
        }
        assertEquals(READER_M4_ROLLBACK_AUTHORIZATION_REQUIRED, explicitFailure.message)
        assertEquals(0, transport.backupRestoreCalls)

        val resumed = service.resume("password")
        assertEquals(ReaderM4RestorePhase.FAILED, resumed.phase)
        assertEquals(READER_M4_LEGACY_ROLLBACK_BLOCKED, resumed.failureCode)
        assertEquals(0, transport.backupRestoreCalls)
        assertEquals(0, transport.restoreApplyCalls)
        assertFalse(store.read()?.rollbackRequested ?: true)
        assertTrue(service.clearTerminalJournal())
    }

    @Test
    fun legacyRollbackRequestedWithCommittedParentReconcilesReadOnlyWithoutClobber(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("legacy-committed-journal")
        val transport = AuthFakeTransport().apply {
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
        val transport = AuthFakeTransport().apply {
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
    fun legacyJournalWriteGenerationMismatchWithCoreLiveProofRejectsRollback(): Unit = runBlocking {
        val dbDir = temporary.newFolder("real-live-proof-library")
        val journalDirectory = temporary.newFolder("legacy-gen-journal")
        val runtime = LibraryRuntime.open(dbDir, SystemSurfaceHost()) { throw it }
        try {
            val coreProof = AndroidReaderM4LiveDbObserver.observe(dbDir)
            val legacyStyleJournalProof = coreProof.copy(
                writeGeneration = "0:${"0".repeat(64)}",
            )
            val transport = AuthFakeTransport()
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
                    rollbackLiveDb = legacyStyleJournalProof,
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

            val failure = assertThrows(ReaderM4ValidationException::class.java) {
                runBlocking { service.rollbackExplicit(legacyStyleJournalProof, "password") }
            }
            assertEquals(READER_M4_ROLLBACK_LIVE_DB_CHANGED, failure.message)
            assertEquals(0, transport.backupRestoreCalls)
            assertEquals(ReaderM4RestorePhase.FAILED, store.read()?.phase)
            assertEquals(coreProof, service.observeLiveDatabase())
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

private class AuthFakeTransport : ReaderM4Transport {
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
    )
    override suspend fun backupRestore(params: M4RuntimeStorageBackupRestoreParams): M4RuntimeStorageBackupRestoreData {
        backupRestoreCalls++
        return backupRestoreHandler(params)
    }
}
