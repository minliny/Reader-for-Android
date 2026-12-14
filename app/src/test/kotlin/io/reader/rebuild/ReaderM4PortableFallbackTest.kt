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
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreParams
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusData
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusParams
import com.reader.core.protocol.ReaderErrorCode
import com.reader.core.protocol.ReaderM1Error
import com.reader.core.protocol.ReaderM1ErrorDetails
import io.reader.rebuild.core.CoreRejected
import io.reader.rebuild.features.settings.ReaderM4Files
import io.reader.rebuild.features.settings.READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED
import io.reader.rebuild.features.settings.READER_M4_LEGACY_ROLLBACK_BLOCKED
import io.reader.rebuild.features.settings.ReaderM4Json
import io.reader.rebuild.features.settings.ReaderM4LiveDatabaseProof
import io.reader.rebuild.features.settings.ReaderM4LiveDbObserver
import io.reader.rebuild.features.settings.ReaderM4NativeBridge
import io.reader.rebuild.features.settings.ReaderM4PendingException
import io.reader.rebuild.features.settings.ReaderM4ResourceParseData
import io.reader.rebuild.features.settings.ReaderM4ResourceParseParams
import io.reader.rebuild.features.settings.ReaderM4ResourcePersistParams
import io.reader.rebuild.features.settings.ReaderM4ResourceRecoveryState
import io.reader.rebuild.features.settings.ReaderM4RestoreJournal
import io.reader.rebuild.features.settings.ReaderM4RestoreJournalStore
import io.reader.rebuild.features.settings.ReaderM4RestorePhase
import io.reader.rebuild.features.settings.ReaderM4RestoreService
import io.reader.rebuild.features.settings.ReaderM4RollbackKind
import io.reader.rebuild.features.settings.ReaderM4StorageApplyData
import io.reader.rebuild.features.settings.ReaderM4StorageApplyParams
import io.reader.rebuild.features.settings.ReaderM4StorageExportData
import io.reader.rebuild.features.settings.ReaderM4Transport
import io.reader.rebuild.features.settings.m4ResourceFailureCode
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ReaderM4PortableFallbackTest {
    @get:Rule
    val temporary = TemporaryFolder()

    @Test
    fun physicalBackupInvalidFallsBackToPortableRollback(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("portable-fallback-journal")
        val store = ReaderM4RestoreJournalStore(journalDirectory)
        val originalSha = "a".repeat(64)
        val originalShelf = listOf("local:book")
        var shelf = originalShelf
        var original: String? = originalSha
        var progress: Long? = 17L
        var exportCalls = 0
        var applyCalls = 0
        val transport = FallbackTransport().apply {
            backupCreateHandler = {
                throw coreRejected(ReaderErrorCode.INVALID_PARAMS, "physicalBackupInvalid")
            }
            restoreApplyHandler = { params ->
                applyCalls++
                if (applyCalls == 1) {
                    assertEquals(ReaderM4RollbackKind.PORTABLE, store.read()?.rollbackKind)
                    shelf = emptyList()
                    original = null
                    progress = null
                    throw IOException("restore apply failed after dispatch")
                }
                error("portable snapshot rollback must not apply a library package")
            }
            storageExportHandler = { snapshotExportData() }
            storageApplyHandler = { params ->
                val expected = snapshotExportData()
                assertEquals(expected.manifest, params.manifest)
                assertEquals(expected.payload, params.payload)
                shelf = originalShelf
                original = originalSha
                progress = 17L
                ReaderM4StorageApplyData(
                    applied = true,
                    manifest = params.manifest,
                )
            }
            restoreStatusHandler = { params ->
                M4LibraryPackageRestoreStatusData(
                    operationId = params.operationId,
                    packageSha256 = params.packageSha256,
                    status = M4LibraryPackageRestoreStatusDataStatus.MISSING,
                )
            }
        }
        val bridge = bridge { exportCalls++ }
        val service = service(journalDirectory, transport, bridge)
        val failed = service.prepare(packageBytes(), "password")
        assertEquals(ReaderM4RestorePhase.FAILED, failed.phase)
        assertEquals(0, transport.storageApplyCalls)
        assertEquals(1, applyCalls)

        val receipt = service.rollbackExplicit(testLiveDbProof(), "password")

        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, receipt.phase)
        assertEquals(ReaderM4ResourceRecoveryState.COMPLETE, receipt.resourceRecoveryState)
        val journal = checkNotNull(store.read())
        assertTrue(journal.operationId.startsWith("quarantined-v1-"))
        assertEquals(null, journal.sourceOperationId)
        assertEquals(ReaderM4RollbackKind.PORTABLE, journal.rollbackKind)
        assertEquals("", journal.rollbackBackupId)
        assertEquals(originalShelf, shelf)
        assertEquals(originalSha, original)
        assertEquals(17L, progress)
        assertEquals(1, exportCalls)
        assertEquals(1, transport.storageExportCalls)
        assertEquals(1, transport.storageApplyCalls)
        assertEquals(1, transport.backupCreateCalls)
        assertEquals(0, transport.backupRestoreCalls)
        assertEquals(1, applyCalls)
        assertEquals(0, transport.resourceStatusCalls)
        assertEquals(0, transport.resourcePersistCalls)
        assertEquals(ReaderM4Json.sha256(packageBytes()), journal.rollbackMetadataSha256)
        assertTrue(journal.rollbackBackupSha256.matches(Regex("[0-9a-f]{64}")))
    }

    @Test
    fun snapshotApplyAckLossReconcilesByExportedChecksum(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("snapshot-ack-loss-journal")
        val store = ReaderM4RestoreJournalStore(journalDirectory)
        var exports = 0
        val transport = FallbackTransport().apply {
            backupCreateHandler = {
                throw coreRejected(ReaderErrorCode.INVALID_PARAMS, "physicalBackupInvalid")
            }
            restoreApplyHandler = { throw IOException("restore apply failed") }
            restoreStatusHandler = { missingStatus(it) }
            storageExportHandler = {
                exports++
                snapshotExportData(exportedAt = if (exports == 1) 1L else 2L)
            }
            storageApplyHandler = { params ->
                assertEquals(snapshotExportData().manifest.checksum, params.manifest.checksum)
                throw IOException("snapshot apply committed before ack loss")
            }
        }
        val service = service(journalDirectory, transport, bridge())
        assertEquals(ReaderM4RestorePhase.FAILED, service.prepare(packageBytes(), "password").phase)
        assertEquals(0, transport.storageApplyCalls)
        val receipt = service.rollbackExplicit(testLiveDbProof(), "password")

        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, receipt.phase)
        assertEquals(ReaderM4ResourceRecoveryState.COMPLETE, receipt.resourceRecoveryState)
        assertEquals("IO_ERROR", receipt.failureCode)
        assertEquals(2, exports)
        assertEquals(1, transport.restoreApplyCalls)
        assertEquals(1, transport.storageApplyCalls)
        assertEquals(0, transport.resourceStatusCalls)
        assertEquals(0, transport.resourcePersistCalls)
        val journal = checkNotNull(store.read())
        assertTrue(journal.operationId.startsWith("quarantined-v1-"))
        assertEquals(null, journal.sourceOperationId)
    }

    @Test
    fun snapshotApplyRejectionDetailsRemainInPendingCauseChain(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("snapshot-rejection-journal")
        var exports = 0
        val rawEvent = """
            {"type":"error","protocolVersion":1,"requestId":9,"error":{
              "code":"INTERNAL","message":"storage operation failed","retryable":true,
              "details":{"reason":"snapshotApplyFailed","category":"STORAGE_FAILURE",
                "storageReason":"STORAGE_OPERATION_FAILED","reconcileRequired":true}},
              "deliveryId":9}
        """.trimIndent()
        val transport = FallbackTransport().apply {
            backupCreateHandler = {
                throw coreRejected(ReaderErrorCode.INVALID_PARAMS, "physicalBackupInvalid")
            }
            restoreApplyHandler = { throw IOException("restore apply failed") }
            restoreStatusHandler = { missingStatus(it) }
            storageExportHandler = {
                exports++
                if (exports == 1) {
                    snapshotExportData()
                } else {
                    snapshotExportData("""{"schemaVersion":19,"exportedAt":2}""", 2L)
                }
            }
            storageApplyHandler = {
                throw coreRejected(
                    ReaderErrorCode.INTERNAL,
                    "snapshotApplyFailed",
                    "storage operation failed",
                    rawEvent,
                )
            }
        }
        val service = service(journalDirectory, transport, bridge())
        assertEquals(ReaderM4RestorePhase.FAILED, service.prepare(packageBytes(), "password").phase)
        val failure = runCatching {
            service.rollbackExplicit(testLiveDbProof(), "password")
        }.exceptionOrNull()
        val pending = failure as? ReaderM4PendingException ?: error("Expected pending restore, got $failure")
        val chain = generateSequence<Throwable>(pending) { it.cause }.toList()

        assertTrue(chain.any { it is CoreRejected })
        val context = chain.mapNotNull { it.message }.firstOrNull { it.startsWith("CORE_REJECTED ") }
            ?: error("Core rejection context missing: ${chain.map { it.message }}")
        listOf(
            "code=INTERNAL",
            "message=storage operation failed",
            "reason=snapshotApplyFailed",
            "storageReason=STORAGE_OPERATION_FAILED",
            "category=STORAGE_FAILURE",
            "reconcileRequired=true",
        ).forEach { assertTrue(context, context.contains(it)) }
        assertEquals(
            "INTERNAL",
            m4ResourceFailureCode((chain.first { it is CoreRejected } as CoreRejected)),
        )
    }

    @Test
    fun legacyPackageRollbackMissingParentBlocksWithoutAutoRollback(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("legacy-rollback-blocked")
        val transport = FallbackTransport()
        val service = service(journalDirectory, transport, bridge())
        val backupSha = ReaderM4Files.sha256File(service.packageCache.store(packageBytes()))
        val sourceOperationId = "quarantined-v1-${UUID.randomUUID()}"
        ReaderM4RestoreJournalStore(journalDirectory).write(ReaderM4RestoreJournal(
            operationId = sourceOperationId,
            packageSha256 = "d".repeat(64),
            rollbackBackupId = "",
            rollbackBackupSha256 = backupSha,
            rollbackMetadataSha256 = null,
            phase = ReaderM4RestorePhase.PREPARED,
            createdAtUnixMillis = 1,
            rollbackRequested = true,
            rollbackKind = ReaderM4RollbackKind.PORTABLE,
        ))
        transport.restoreStatusHandler = { missingStatus(it) }

        val receipt = service.resume("password")

        assertEquals(ReaderM4RestorePhase.FAILED, receipt.phase)
        assertEquals(READER_M4_LEGACY_ROLLBACK_BLOCKED, receipt.failureCode)
        assertEquals(0, transport.restoreApplyCalls)
        assertEquals(0, transport.backupRestoreCalls)
        assertEquals(0, transport.storageApplyCalls)
        val journal = checkNotNull(ReaderM4RestoreJournalStore(journalDirectory).read())
        assertEquals(ReaderM4RestorePhase.FAILED, journal.phase)
        assertEquals(false, journal.rollbackRequested)
        assertTrue(service.clearTerminalJournal())
    }

    @Test
    fun legacyPackageRollbackAcceptsCommittedStatusAfterApplyAckLoss(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("legacy-rollback-journal")
        val transport = FallbackTransport()
        val service = service(journalDirectory, transport, bridge())
        val backupSha = ReaderM4Files.sha256File(service.packageCache.store(packageBytes()))
        val sourceOperationId = "quarantined-v1-${UUID.randomUUID()}"
        ReaderM4RestoreJournalStore(journalDirectory).write(ReaderM4RestoreJournal(
            operationId = sourceOperationId,
            packageSha256 = "d".repeat(64),
            rollbackBackupId = "",
            rollbackBackupSha256 = backupSha,
            rollbackMetadataSha256 = null,
            phase = ReaderM4RestorePhase.PREPARED,
            createdAtUnixMillis = 1,
            rollbackRequested = true,
            rollbackKind = ReaderM4RollbackKind.PORTABLE,
        ))
        var statusCalls = 0
        transport.restoreStatusHandler = { params ->
            statusCalls++
            M4LibraryPackageRestoreStatusData(
                operationId = params.operationId,
                packageSha256 = params.packageSha256,
                status = if (statusCalls == 1) {
                    M4LibraryPackageRestoreStatusDataStatus.MISSING
                } else {
                    M4LibraryPackageRestoreStatusDataStatus.COMMITTED_CURRENT
                },
            )
        }
        transport.restoreApplyHandler = {
            error("committed legacy package rollback must not dispatch apply")
        }

        val receipt = service.resume("password")

        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, receipt.phase)
        assertEquals(ReaderM4ResourceRecoveryState.COMPLETE, receipt.resourceRecoveryState)
        assertEquals("RESTORE_ROLLBACK_RESUMED", receipt.failureCode)
        assertEquals(2, statusCalls)
        assertEquals(0, transport.restoreApplyCalls)
        assertEquals(0, transport.storageApplyCalls)
        assertEquals(0, transport.resourceStatusCalls)
        assertEquals(0, transport.resourcePersistCalls)
        val journal = checkNotNull(ReaderM4RestoreJournalStore(journalDirectory).read())
        assertEquals(sourceOperationId, journal.sourceOperationId)
        assertTrue(journal.operationId.startsWith("rollback-v1-"))
    }

    @Test
    fun nonExactPhysicalBackupFailureDoesNotExportOrCreateJournal(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("non-exact-backup-failure")
        var exportCalls = 0
        val transport = FallbackTransport().apply {
            backupCreateHandler = { throw coreRejected(ReaderErrorCode.BUSY, null) }
        }
        val bridge = object : ReaderM4NativeBridge {
            override fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray {
                exportCalls++
                return exportEnvelope(packageBytes())
            }

            override fun libraryBackupIdentity(dataDirectory: String): String =
                error("failed physical backup must not read identity")
        }
        val failure = runCatching {
            service(journalDirectory, transport, bridge).prepare(packageBytes(), "password")
        }.exceptionOrNull()

        assertTrue("Expected Core rejection, got $failure", failure is CoreRejected)
        assertEquals(ReaderErrorCode.BUSY, (failure as CoreRejected).detail.code)
        assertEquals(1, transport.backupCreateCalls)
        assertEquals(0, transport.backupRestoreCalls)
        assertEquals(0, transport.storageExportCalls)
        assertEquals(0, transport.storageApplyCalls)
        assertEquals(0, exportCalls)
        assertEquals(null, ReaderM4RestoreJournalStore(journalDirectory).read())
    }

    @Test
    fun physicalStorageUnsupportedDoesNotFallBackToPortableRollback(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("unsupported-physical-backup")
        var exportCalls = 0
        val transport = FallbackTransport().apply {
            backupCreateHandler = {
                throw coreRejected(ReaderErrorCode.INVALID_PARAMS, "physicalStorageUnsupported")
            }
        }
        val bridge = object : ReaderM4NativeBridge {
            override fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray {
                exportCalls++
                return exportEnvelope(packageBytes())
            }

            override fun libraryBackupIdentity(dataDirectory: String): String =
                error("unsupported physical storage must not read identity")
        }
        val failure = runCatching {
            service(journalDirectory, transport, bridge).prepare(packageBytes(), "password")
        }.exceptionOrNull()

        assertTrue("Expected Core rejection, got $failure", failure is CoreRejected)
        assertEquals(ReaderErrorCode.INVALID_PARAMS, (failure as CoreRejected).detail.code)
        assertEquals("physicalStorageUnsupported", failure.detail.details?.reason)
        assertEquals(1, transport.backupCreateCalls)
        assertEquals(0, transport.backupRestoreCalls)
        assertEquals(0, transport.storageExportCalls)
        assertEquals(0, transport.storageApplyCalls)
        assertEquals(0, exportCalls)
        assertEquals(null, ReaderM4RestoreJournalStore(journalDirectory).read())
    }

    @Test
    fun exact47SourceGroupRejectionIsTerminalWithoutRollbackOrRecovery(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("exact47-terminal")
        val store = ReaderM4RestoreJournalStore(journalDirectory)
        val rawEvent = """
            {"type":"error","protocolVersion":1,"requestId":9,"error":{
              "code":"INTERNAL","message":"storage operation failed","retryable":true,
              "details":{"reason":"libraryApplyFailed","category":"STORAGE_FAILURE",
                "storageReason":"$READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED"}},
              "deliveryId":9}
        """.trimIndent()
        val transport = FallbackTransport().apply {
            backupCreateHandler = {
                M4RuntimeStorageBackupCreateData(
                    backupId = "b".repeat(32),
                    sha256 = "c".repeat(64),
                    format = M4RuntimeStorageBackupCreateDataFormat.LIBRARY47,
                    schemaUserVersion = M4RuntimeStorageBackupCreateDataSchemaUserVersion.V47,
                    bytes = 1,
                    liveProof = testLiveDbProof().toProtocol(),
                )
            }
            restoreApplyHandler = {
                throw coreRejected(
                    ReaderErrorCode.INTERNAL,
                    "libraryApplyFailed",
                    "storage operation failed",
                    rawEvent,
                )
            }
            restoreStatusHandler = { missingStatus(it) }
        }
        val service = service(journalDirectory, transport, bridge())

        val receipt = service.prepare(packageBytes(), "password")

        assertEquals(ReaderM4RestorePhase.FAILED, receipt.phase)
        assertEquals(READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED, receipt.failureCode)
        assertEquals(ReaderM4ResourceRecoveryState.NOT_REQUIRED, receipt.resourceRecoveryState)
        assertEquals(0, receipt.resourceRecoveryTotal)
        assertEquals(1, transport.restoreApplyCalls)
        assertEquals(2, transport.restoreStatusCalls)
        assertEquals(0, transport.backupRestoreCalls)
        assertEquals(0, transport.storageExportCalls)
        assertEquals(0, transport.storageApplyCalls)
        assertEquals(0, transport.resourceStatusCalls)
        assertEquals(0, transport.resourcePersistCalls)
        val failed = checkNotNull(store.read())
        assertEquals(ReaderM4RestorePhase.FAILED, failed.phase)
        assertEquals(READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED, failed.failureCode)
        assertEquals(ReaderM4ResourceRecoveryState.NOT_REQUIRED, failed.resourceRecoveryState)

        val resumed = service.resume("password")
        assertEquals(ReaderM4RestorePhase.FAILED, resumed.phase)
        assertEquals(READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED, resumed.failureCode)
        assertEquals(1, transport.restoreApplyCalls)
        assertEquals(2, transport.restoreStatusCalls)
        assertTrue(service.clearTerminalJournal())
        assertEquals(null, store.read())
    }

    private fun service(
        journalDirectory: File,
        transport: ReaderM4Transport,
        bridge: ReaderM4NativeBridge,
    ) = ReaderM4RestoreService(
        dataDirectory = temporary.newFolder("library"),
        appCacheDirectory = temporary.newFolder("cache"),
        journalDirectory = journalDirectory,
        originalsDirectory = temporary.newFolder("originals"),
        bridge = bridge,
        transport = transport,
        liveDbObserver = ReaderM4LiveDbObserver { testLiveDbProof() },
    )

    private fun testLiveDbProof() = ReaderM4LiveDatabaseProof(
        databaseIdentity = "1".repeat(64),
        libraryId = "2".repeat(32),
        writerInstanceId = "3".repeat(64),
        writeGeneration = "1:${"4".repeat(64)}",
    )

    private fun bridge(onExport: () -> Unit = {}) = object : ReaderM4NativeBridge {
        override fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray {
            onExport()
            return exportEnvelope(packageBytes())
        }

        override fun libraryBackupIdentity(dataDirectory: String): String =
            error("portable rollback must not read identity")
    }

    private fun missingStatus(params: M4LibraryPackageRestoreStatusParams) = M4LibraryPackageRestoreStatusData(
        operationId = params.operationId,
        packageSha256 = params.packageSha256,
        status = M4LibraryPackageRestoreStatusDataStatus.MISSING,
    )

    private fun coreRejected(
        code: ReaderErrorCode,
        reason: String?,
        message: String = "physical backup rejected",
        rawEvent: String? = null,
    ) = CoreRejected(ReaderM1Error(
        code = code,
        message = message,
        retryable = false,
        details = reason?.let { ReaderM1ErrorDetails(reason = it) },
    ), rawEvent)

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

    private fun exportEnvelope(content: ByteArray) = JSONObject()
        .put("schemaVersion", 1)
        .put("scope", "coreLibraryMetadata")
        .put("content", content.toString(Charsets.UTF_8))
        .put("packageSha256", ReaderM4Json.sha256(content))
        .put("localOriginals", JSONArray())
        .toString()
        .toByteArray(Charsets.UTF_8)

    private fun snapshotExportData(
        payload: String = """{"schemaVersion":19,"exportedAt":1}""",
        exportedAt: Long = 1,
    ): ReaderM4StorageExportData {
        val bytes = payload.toByteArray(Charsets.UTF_8)
        return ReaderM4StorageExportData(
            manifest = io.reader.rebuild.features.settings.ReaderM4StorageSnapshotManifest(
                schemaVersion = 19,
                bytes = bytes.size.toLong(),
                checksum = ReaderM4Json.sha256(bytes),
                exportedAt = exportedAt,
            ),
            payload = payload,
        )
    }
}

private class FallbackTransport : ReaderM4Transport {
    var backupCreateCalls = 0
    var backupRestoreCalls = 0
    var restoreApplyCalls = 0
    var restoreStatusCalls = 0
    var storageExportCalls = 0
    var storageApplyCalls = 0
    var resourceStatusCalls = 0
    var resourcePersistCalls = 0
    var backupCreateHandler: suspend () -> M4RuntimeStorageBackupCreateData = { unsupported() }
    var restoreApplyHandler: suspend (M4LibraryPackageRestoreApplyParams) -> M4LibraryPackageRestoreApplyData = {
        unsupported()
    }
    var restoreStatusHandler: suspend (M4LibraryPackageRestoreStatusParams) -> M4LibraryPackageRestoreStatusData = {
        unsupported()
    }
    var storageExportHandler: suspend () -> ReaderM4StorageExportData = { unsupported() }
    var storageApplyHandler: suspend (ReaderM4StorageApplyParams) -> ReaderM4StorageApplyData = {
        unsupported()
    }

    override suspend fun inspect(params: M4LibraryPackageInspectParams) = M4LibraryPackageInspectData(
        format = "reader.library.package",
        version = 2,
        packageSha256 = ReaderM4Json.sha256(params.content.toByteArray()),
        byteLength = params.content.toByteArray().size.toLong(),
        createdAtUnixMillis = 1,
        scope = "coreLibraryMetadata",
        resourcesIncluded = false,
        counts = M4LibraryPackageInspectCounts(
            books = 0, shelfEntries = 0, progressEntries = 0, historyEntries = 0,
            bookmarks = 0, highlights = 0, groups = 0, readRecords = 0,
            sources = 0, configurationEntries = 0,
        ),
        localOriginals = emptyList(),
        sourceLibraryId = null,
    )

    override suspend fun restoreApply(params: M4LibraryPackageRestoreApplyParams): M4LibraryPackageRestoreApplyData {
        restoreApplyCalls++
        return restoreApplyHandler(params)
    }
    override suspend fun restoreStatus(params: M4LibraryPackageRestoreStatusParams): M4LibraryPackageRestoreStatusData {
        restoreStatusCalls++
        return restoreStatusHandler(params)
    }
    override suspend fun resourceStatus(params: M4LibraryResourceRestoreStatusParams): M4LibraryResourceRestoreData {
        resourceStatusCalls++
        return unsupported()
    }
    override suspend fun resourcePersist(params: ReaderM4ResourcePersistParams): M4LibraryResourceRestoreData {
        resourcePersistCalls++
        return unsupported()
    }
    override suspend fun importParse(params: ReaderM4ResourceParseParams): ReaderM4ResourceParseData = unsupported()
    override suspend fun importFinalize(token: M4ImportLocalBookRollbackToken): ImportLocalBookFinalizeData =
        unsupported()
    override suspend fun coreInfo() = coreInfoData()
    override suspend fun storageExport(): ReaderM4StorageExportData {
        storageExportCalls++
        return storageExportHandler()
    }
    override suspend fun storageApply(params: ReaderM4StorageApplyParams): ReaderM4StorageApplyData {
        storageApplyCalls++
        return storageApplyHandler(params)
    }
    override suspend fun backupCreate(): M4RuntimeStorageBackupCreateData {
        backupCreateCalls++
        return backupCreateHandler()
    }

    override suspend fun backupRestore(params: M4RuntimeStorageBackupRestoreParams): M4RuntimeStorageBackupRestoreData {
        backupRestoreCalls++
        return unsupported()
    }

    override suspend fun backupRestoreStatus(
        params: M4RuntimeStorageBackupRestoreStatusParams,
    ): M4RuntimeStorageBackupRestoreStatusData = unsupported()

    private fun coreInfoData() = CoreInfoData(
        abiVersion = 1,
        protocolVersion = 1,
        buildVersion = "test",
        buildIdentity = CoreBuildIdentity(
            schemaVersion = 1,
            buildId = "a".repeat(64),
            gitCommit = "test",
            gitDirty = false,
            cargoLockSha256 = "b".repeat(64),
            protocolSha256 = "c".repeat(64),
            rustProfile = "release",
        ),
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

    private fun unsupported(): Nothing = error("Unexpected M4 transport call")
}
