package io.reader.rebuild

import com.reader.core.protocol.CoreInfoData
import com.reader.core.protocol.CoreBuildIdentity
import com.reader.core.protocol.CoreStorageCapabilities
import com.reader.core.protocol.CoreStorageFormatInfo
import com.reader.core.protocol.CoreStorageFormatInfoFormat
import com.reader.core.protocol.ImportLocalBookFinalizeData
import com.reader.core.protocol.ImportLocalBookFinalizeDataData
import com.reader.core.protocol.M4ImportLocalBookRollbackToken
import com.reader.core.protocol.M4BookTocEntryData
import com.reader.core.protocol.M4LibraryPackageInspectData
import com.reader.core.protocol.M4LibraryPackageInspectParams
import com.reader.core.protocol.M4LibraryPackageRestoreApplyData
import com.reader.core.protocol.M4LibraryPackageRestoreApplyDataStatus
import com.reader.core.protocol.M4LibraryPackageRestoreApplyParams
import com.reader.core.protocol.M4LibraryPackageRestoreStatusData
import com.reader.core.protocol.M4LibraryPackageRestoreStatusDataStatus
import com.reader.core.protocol.M4LibraryPackageRestoreStatusParams
import com.reader.core.protocol.M4LibraryResourceRestoreBinding
import com.reader.core.protocol.M4LibraryResourceRestoreData
import com.reader.core.protocol.M4LibraryResourceRestoreDataStatus
import com.reader.core.protocol.M4LibraryResourceRestoreStatusParams
import com.reader.core.protocol.M4LocalBookImportBook
import com.reader.core.protocol.M4LocalBookImportData
import com.reader.core.protocol.M4LocalBookIntegrity
import com.reader.core.protocol.M4LocalBookIntegrityReadability
import com.reader.core.protocol.M4LocalBookOriginalData
import com.reader.core.protocol.M4LocalBookOriginalExpectationData
import com.reader.core.protocol.M4RuntimeStorageBackupCreateData
import com.reader.core.protocol.M4RuntimeStorageBackupCreateDataFormat
import com.reader.core.protocol.M4RuntimeStorageBackupCreateDataSchemaUserVersion
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreData
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreDataFormat
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreDataSchemaUserVersion
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreParams
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusData
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusParams
import com.reader.core.protocol.ReaderProtocolJson
import io.reader.rebuild.features.settings.ReaderM4Files
import io.reader.rebuild.features.settings.ReaderM4Json
import io.reader.rebuild.features.settings.ReaderM4JournalConflictException
import io.reader.rebuild.features.settings.ReaderM4LiveDatabaseProof
import io.reader.rebuild.features.settings.ReaderM4LiveDbObserver
import io.reader.rebuild.features.settings.ReaderM4OriginalCoverage
import io.reader.rebuild.features.settings.ReaderM4OriginalDescriptor
import io.reader.rebuild.features.settings.ReaderM4ParentStatus
import io.reader.rebuild.features.settings.READER_M4_RESOURCE_EVIDENCE_VALIDATION_FAILED
import io.reader.rebuild.features.settings.ReaderM4ResourceOutcome
import io.reader.rebuild.features.settings.ReaderM4ResourceRecoveryState
import io.reader.rebuild.features.settings.ReaderM4ResourceRecoveryStore
import io.reader.rebuild.features.settings.ReaderM4ResourceRestoreService
import io.reader.rebuild.features.settings.ReaderM4ResourceParseData
import io.reader.rebuild.features.settings.ReaderM4ResourceParseParams
import io.reader.rebuild.features.settings.ReaderM4ResourcePersistParams
import io.reader.rebuild.features.settings.ReaderM4ResourcePreview
import io.reader.rebuild.features.settings.ReaderM4ResourceReceipt
import io.reader.rebuild.features.settings.ReaderM4RollbackKind
import io.reader.rebuild.features.settings.ReaderM4RestoreJournal
import io.reader.rebuild.features.settings.ReaderM4RestoreJournalStore
import io.reader.rebuild.features.settings.ReaderM4RestorePhase
import io.reader.rebuild.features.settings.ReaderM4RestoreService
import io.reader.rebuild.features.settings.ReaderM4NativeBridge
import io.reader.rebuild.features.settings.ReaderM4Transport
import io.reader.rebuild.features.settings.collectM4ResourceBatch
import java.io.File
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ReaderM4ContractTest {
    @get:Rule
    val temporary = TemporaryFolder()

    @Test
    fun legacyJournalWithoutRecoveryTotalInfersVerifiedTerminalCounts() {
        val operationId = "quarantined-v1-${UUID.randomUUID()}"
        val raw = """
            {
              "schemaVersion": 1,
              "operationId": "$operationId",
              "packageSha256": "${"a".repeat(64)}",
              "rollbackBackupId": "${"b".repeat(32)}",
              "rollbackBackupSha256": "${"c".repeat(64)}",
              "phase": "committed",
              "createdAtUnixMillis": 1,
              "commitStatus": "committedCurrent",
              "resourceRecoveryState": "complete",
              "resourceRecoveryFinalized": 1,
              "resourceRecoveryMetadataOnly": 1,
              "resourceRecoverySuperseded": 0
            }
        """.trimIndent()
        val journal = ReaderM4RestoreJournal.parse(raw)

        assertEquals(2, journal.resourceRecoveryTotal)
        assertEquals(1, journal.resourceRecoveryFinalized)
        assertEquals(1, journal.resourceRecoveryMetadataOnly)
        assertTrue(journal.resourceRecoverySuperseded == 0)

        val directory = temporary.newFolder("legacy-journal")
        File(directory, "restore-journal.json").writeText(raw)
        val store = ReaderM4RestoreJournalStore(directory)
        assertTrue(store.clearTerminal())
    }

    @Test
    fun legacyPhysicalRollbackWithoutRecoveryStateRemainsBlockedUntilValidated() {
        val operationId = "quarantined-v1-${UUID.randomUUID()}"
        val raw = """
            {
              "schemaVersion": 1,
              "operationId": "$operationId",
              "packageSha256": "${"a".repeat(64)}",
              "rollbackBackupId": "${"b".repeat(32)}",
              "rollbackBackupSha256": "${"c".repeat(64)}",
              "phase": "rolledBack",
              "createdAtUnixMillis": 1,
              "rollbackKind": "physical"
            }
        """.trimIndent()
        val journal = ReaderM4RestoreJournal.parse(raw)
        assertEquals(ReaderM4ResourceRecoveryState.PENDING, journal.resourceRecoveryState)

        val directory = temporary.newFolder("legacy-physical-rollback")
        ReaderM4RestoreJournalStore(directory).write(journal)
        assertThrows(ReaderM4JournalConflictException::class.java) {
            ReaderM4RestoreJournalStore(directory).clearTerminal()
        }
    }

    @Test
    fun resourceBatchCollectsEveryLaterBookAndKeepsFirstFailureCode() = runBlocking {
        val coverage = listOf(
            ReaderM4OriginalCoverage("book-a", null),
            ReaderM4OriginalCoverage("book-b", null),
            ReaderM4OriginalCoverage("book-c", null),
        )
        val visited = mutableListOf<String>()

        val batch = collectM4ResourceBatch(coverage) { item ->
            visited += item.bookId
            when (item.bookId) {
                "book-a" -> throw IllegalStateException("first")
                "book-c" -> throw IllegalArgumentException("later")
                else -> ReaderM4ResourceReceipt(null, ReaderM4ResourceOutcome.FINALIZED, null, item.bookId)
            }
        }

        assertEquals(listOf("book-a", "book-b", "book-c"), visited)
        assertEquals(listOf("book-b"), batch.receipts.mapNotNull { it.bookId })
        assertEquals(listOf("book-a", "book-c"), batch.failures.map { it.bookId })
        assertEquals(
            listOf("IllegalStateException", "IllegalArgumentException"),
            batch.failures.map { it.code },
        )
        assertEquals("IllegalStateException", batch.failureCode)
    }

    @Test
    fun failedResourceBatchEntriesArePersistedPerBookAndBlockTerminalClear(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("failed-batch-journal")
        val journal = committedJournal(total = 2)
        val journalStore = ReaderM4RestoreJournalStore(journalDirectory).also { it.write(journal) }
        val service = ReaderM4RestoreService(
            dataDirectory = temporary.newFolder("failed-library"),
            appCacheDirectory = temporary.newFolder("failed-cache"),
            journalDirectory = journalDirectory,
            originalsDirectory = temporary.newFolder("failed-originals"),
            transport = physicalTransport().apply {
                resourceStatusHandler = { error("per-book failure ${it.binding.bookId}") }
            },
        )
        val coverage = listOf(
            ReaderM4OriginalCoverage("book-a", original("book-a", "a")),
            ReaderM4OriginalCoverage("book-b", original("book-b", "b")),
        )

        val batch = service.restoreResources(journal, coverage)

        assertEquals(listOf("book-a", "book-b"), batch.failures.map { it.bookId })
        assertEquals(
            ReaderM4ResourceRecoveryState.PENDING,
            journalStore.read()?.resourceRecoveryState,
        )
        val snapshot = ReaderM4ResourceRecoveryStore(journalDirectory).reconcile(checkNotNull(journalStore.read()))
        assertEquals(2, snapshot?.failed ?: -1)
        assertThrows(ReaderM4JournalConflictException::class.java) {
            runBlocking { service.clearTerminalJournal() }
        }
    }

    @Test
    fun coldReconcileRepairsJournalFromPerBookRecoveryRecords() = runBlocking {
        val journalDirectory = temporary.newFolder("reconcile-journal")
        val journal = committedJournal(total = 1)
        ReaderM4RestoreJournalStore(journalDirectory).write(journal)
        ReaderM4ResourceRecoveryStore(journalDirectory).record(
            journal,
            "book-a",
            ReaderM4ResourceOutcome.FINALIZED,
        )
        val service = restoreService(journalDirectory, physicalTransport())

        val repaired = service.reconcileResourceRecoveryTotal(1)

        assertEquals(ReaderM4ResourceRecoveryState.COMPLETE, repaired?.resourceRecoveryState)
        assertEquals(1, repaired?.resourceRecoveryFinalized ?: -1)
        assertEquals(
            ReaderM4ResourceRecoveryState.COMPLETE,
            ReaderM4RestoreJournalStore(journalDirectory).read()?.resourceRecoveryState,
        )
    }

    @Test
    fun previewContentShaIsCoreContentIdentityNotTheOriginalFileHash() = runBlocking {
        val source = File(temporary.newFolder("originals"), "book.txt").apply {
            writeText("original bytes")
        }
        val originalSha = ReaderM4Files.sha256File(source)
        val contentSha = "d".repeat(64)
        assertNotEquals(originalSha, contentSha)
        val operationId = "quarantined-v1-${UUID.randomUUID()}"
        val journal = ReaderM4RestoreJournal(
            operationId = operationId,
            packageSha256 = "a".repeat(64),
            rollbackBackupId = "b".repeat(32),
            rollbackBackupSha256 = "c".repeat(64),
            phase = ReaderM4RestorePhase.COMMITTED,
            createdAtUnixMillis = 1,
            commitStatus = ReaderM4ParentStatus.COMMITTED_CURRENT,
            resourceRecoveryState = io.reader.rebuild.features.settings.ReaderM4ResourceRecoveryState.PENDING,
            resourceRecoveryTotal = 1,
        )
        val bookId = "local:$originalSha"
        val original = ReaderM4OriginalDescriptor(
            bookId = bookId,
            sha256 = originalSha,
            byteLength = source.length(),
            sourceFormat = "txt",
            fileName = source.name,
        )
        val expectation = M4LocalBookOriginalExpectationData(
            schemaVersion = 1,
            original = M4LocalBookOriginalData(
                schemaVersion = 1,
                provenance = "rawBytes",
                bookId = bookId,
                sha256 = originalSha,
                byteLength = source.length(),
                sourceFormat = "txt",
                fileName = source.name,
            ),
            basis = "e".repeat(64),
        )
        var persisted: ReaderM4ResourcePersistParams? = null
        var finalized = false
        val fake = FakeTransport().apply {
            resourceStatusHandler = { params ->
                M4LibraryResourceRestoreData(
                    binding = params.binding,
                    status = M4LibraryResourceRestoreDataStatus.MISSING,
                    parentStatus = "current",
                    originalExpectation = expectation,
                )
            }
            importParseHandler = { params ->
                ReaderM4ResourceParseData(preview = ReaderM4ResourcePreview(
                    input = params.input,
                    summary = summary(bookId, originalSha, source.length()),
                    contentSha256 = contentSha,
                ))
            }
            resourcePersistHandler = { params ->
                persisted = params
                M4LibraryResourceRestoreData(
                    binding = params.binding,
                    status = M4LibraryResourceRestoreDataStatus.PERSISTED,
                    parentStatus = "current",
                    rollbackToken = rollbackToken(),
                )
            }
            importFinalizeHandler = { params ->
                finalized = params.token.transactionId.isNotEmpty()
                ImportLocalBookFinalizeData(data = ImportLocalBookFinalizeDataData(bookId, true))
            }
        }
        val journalDirectory = temporary.newFolder("resource-journal")
        val journalStore = ReaderM4RestoreJournalStore(journalDirectory).also { it.write(journal) }
        val service = ReaderM4ResourceRestoreService(
            transport = fake,
            stagingDirectory = temporary.newFolder("resource-staging"),
            journalStore = journalStore,
            resourceRecoveryStore = ReaderM4ResourceRecoveryStore(journalDirectory),
        )

        val receipt = service.restore(journal, ReaderM4OriginalCoverage(bookId, original), source)

        assertEquals(ReaderM4ResourceOutcome.FINALIZED, receipt.outcome)
        assertTrue(finalized)
        assertEquals(contentSha, persisted?.parsed?.preview?.contentSha256)
        assertNotEquals(originalSha, persisted?.parsed?.preview?.contentSha256)
    }

    @Test
    fun sameLengthSourceWithDifferentShaStopsBeforeParsePersistAndFinalize() = runBlocking {
        val source = File(temporary.newFolder("identity-originals"), "book.txt").apply {
            writeText("mismatch")
        }
        val originalSha = "a".repeat(64)
        assertNotEquals(originalSha, ReaderM4Files.sha256File(source))
        val bookId = "local:$originalSha"
        val journal = ReaderM4RestoreJournal(
            operationId = "quarantined-v1-${UUID.randomUUID()}",
            packageSha256 = "b".repeat(64),
            rollbackBackupId = "c".repeat(32),
            rollbackBackupSha256 = "d".repeat(64),
            phase = ReaderM4RestorePhase.COMMITTED,
            createdAtUnixMillis = 1,
            commitStatus = ReaderM4ParentStatus.COMMITTED_CURRENT,
            resourceRecoveryState = ReaderM4ResourceRecoveryState.PENDING,
            resourceRecoveryTotal = 1,
        )
        val original = ReaderM4OriginalDescriptor(
            bookId = bookId,
            sha256 = originalSha,
            byteLength = source.length(),
            sourceFormat = "txt",
            fileName = source.name,
        )
        val expectation = M4LocalBookOriginalExpectationData(
            schemaVersion = 1,
            original = M4LocalBookOriginalData(
                schemaVersion = 1,
                provenance = "rawBytes",
                bookId = bookId,
                sha256 = originalSha,
                byteLength = source.length(),
                sourceFormat = "txt",
                fileName = source.name,
            ),
            basis = "e".repeat(64),
        )
        var statusCalls = 0
        var parseCalls = 0
        var persistCalls = 0
        var finalizeCalls = 0
        val fake = FakeTransport().apply {
            resourceStatusHandler = { params ->
                statusCalls++
                M4LibraryResourceRestoreData(
                    binding = params.binding,
                    status = M4LibraryResourceRestoreDataStatus.MISSING,
                    parentStatus = "current",
                    originalExpectation = expectation,
                )
            }
            importParseHandler = {
                parseCalls++
                error("identity mismatch must stop before parse")
            }
            resourcePersistHandler = {
                persistCalls++
                error("identity mismatch must stop before persist")
            }
            importFinalizeHandler = {
                finalizeCalls++
                error("identity mismatch must stop before finalize")
            }
        }
        val journalDirectory = temporary.newFolder("identity-journal")
        val journalStore = ReaderM4RestoreJournalStore(journalDirectory).also { it.write(journal) }
        val service = ReaderM4ResourceRestoreService(
            transport = fake,
            stagingDirectory = temporary.newFolder("identity-staging"),
            journalStore = journalStore,
            resourceRecoveryStore = ReaderM4ResourceRecoveryStore(journalDirectory),
        )

        val receipt = service.restore(journal, ReaderM4OriginalCoverage(bookId, original), source)

        assertEquals(ReaderM4ResourceOutcome.METADATA_ONLY, receipt.outcome)
        assertEquals(bookId, receipt.bookId)
        assertEquals(1, statusCalls)
        assertEquals(0, parseCalls)
        assertEquals(0, persistCalls)
        assertEquals(0, finalizeCalls)
    }

    @Test
    fun preparedJournalIsWrittenBeforeApplyAndApplyReceiptIsDurable() = runBlocking {
        val packageBytes = packageBytes()
        val journalDirectory = temporary.newFolder("restore-journal")
        val store = ReaderM4RestoreJournalStore(journalDirectory)
        var applySawPrepared = false
        val fake = physicalTransport().apply {
            restoreApplyHandler = { params ->
                applySawPrepared = store.read()?.phase == ReaderM4RestorePhase.PREPARED
                M4LibraryPackageRestoreApplyData(
                    operationId = params.operationId,
                    packageSha256 = params.packageSha256,
                    status = M4LibraryPackageRestoreApplyDataStatus.COMMITTED_CURRENT,
                )
            }
        }
        val service = restoreService(journalDirectory, fake)

        val receipt = service.prepare(packageBytes, "password")

        assertTrue(applySawPrepared)
        assertEquals(ReaderM4RestorePhase.COMMITTED, receipt.phase)
        assertEquals(ReaderM4ParentStatus.COMMITTED_CURRENT, receipt.commitStatus)
        assertEquals(ReaderM4RestorePhase.COMMITTED, store.read()?.phase)
    }

    @Test
    fun definiteApplyFailureDoesNotAutoRollbackAndExplicitRollbackRestores(): Unit = runBlocking {
        val packageBytes = packageBytes()
        val journalDirectory = temporary.newFolder("rollback-journal")
        var rollbackRestored = false
        val fake = physicalTransport().apply {
            restoreApplyHandler = { error("apply failed") }
            backupRestoreHandler = { params ->
                rollbackRestored = true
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
        val service = restoreService(journalDirectory, fake)

        val failed = service.prepare(packageBytes, "password")
        assertEquals(ReaderM4RestorePhase.FAILED, failed.phase)
        assertEquals(false, rollbackRestored)
        assertEquals(ReaderM4RestorePhase.FAILED, store.read()?.phase)

        val receipt = service.rollbackExplicit(testLiveDbProof(), "password")
        assertTrue(rollbackRestored)
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, receipt.phase)
        assertEquals(ReaderM4RestorePhase.ROLLED_BACK, store.read()?.phase)
    }

    @Test
    fun physicalRollbackKeepsResourceValidationEvidenceAndBlocksClear(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("rollback-evidence-journal")
        val fake = physicalTransport().apply {
            restoreApplyHandler = { error("apply failed") }
            backupRestoreHandler = { params ->
                M4RuntimeStorageBackupRestoreData(
                    operationId = params.operationId,
                    backupId = params.backupId,
                    sha256 = params.expectedSha256,
                    format = M4RuntimeStorageBackupRestoreDataFormat.LIBRARY50,
                    schemaUserVersion = M4RuntimeStorageBackupRestoreDataSchemaUserVersion.V50,
                    restored = true,
                    revokedResourceGrants = 2,
                    resourceEvidenceRequiringValidation = 3,
                )
            }
        }
        val service = restoreService(journalDirectory, fake)

        assertEquals(ReaderM4RestorePhase.FAILED, service.prepare(packageBytes(), "password").phase)
        val receipt = service.rollbackExplicit(testLiveDbProof(), "password")
        val journal = checkNotNull(ReaderM4RestoreJournalStore(journalDirectory).read())

        assertEquals(ReaderM4ResourceRecoveryState.PENDING, receipt.resourceRecoveryState)
        assertEquals(2L, journal.rollbackResourceEvidence?.revokedResourceGrants)
        assertEquals(3L, journal.rollbackResourceEvidence?.evidenceRequiringValidation)
        assertThrows(ReaderM4JournalConflictException::class.java) {
            runBlocking { service.clearTerminalJournal() }
        }
    }

    @Test
    fun resumeValidatesPhysicalRollbackEvidenceAndAllowsTerminalClear(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("rollback-validation-journal")
        var exportCalls = 0
        val fake = physicalTransport().apply {
            restoreApplyHandler = { error("apply failed") }
            backupRestoreHandler = { params ->
                M4RuntimeStorageBackupRestoreData(
                    operationId = params.operationId,
                    backupId = params.backupId,
                    sha256 = params.expectedSha256,
                    format = M4RuntimeStorageBackupRestoreDataFormat.LIBRARY50,
                    schemaUserVersion = M4RuntimeStorageBackupRestoreDataSchemaUserVersion.V50,
                    restored = true,
                    revokedResourceGrants = 2,
                    resourceEvidenceRequiringValidation = 3,
                )
            }
        }
        val bridge = object : ReaderM4NativeBridge {
            override fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray {
                exportCalls++
                return exportEnvelope(packageBytes())
            }

            override fun libraryBackupIdentity(dataDirectory: String): String =
                error("rollback evidence validation must not read identity")
        }
        val service = restoreService(journalDirectory, fake, bridge)

        assertEquals(ReaderM4RestorePhase.FAILED, service.prepare(packageBytes(), "password").phase)
        val rolledBack = service.rollbackExplicit(testLiveDbProof(), "password")
        assertEquals(ReaderM4ResourceRecoveryState.PENDING, rolledBack.resourceRecoveryState)

        val resumed = service.resume("resume-password")

        assertEquals(ReaderM4ResourceRecoveryState.VALIDATED, resumed.resourceRecoveryState)
        assertEquals(null, resumed.failureCode)
        assertEquals(1, exportCalls)
        val journal = checkNotNull(ReaderM4RestoreJournalStore(journalDirectory).read())
        assertEquals(ReaderM4ResourceRecoveryState.VALIDATED, journal.resourceRecoveryState)
        assertEquals(2L, journal.rollbackResourceEvidence?.revokedResourceGrants)
        assertEquals(3L, journal.rollbackResourceEvidence?.evidenceRequiringValidation)

        val repeated = service.resume("resume-password")
        assertEquals(ReaderM4ResourceRecoveryState.VALIDATED, repeated.resourceRecoveryState)
        assertEquals(false, repeated.resumed)
        assertEquals("Repeated validation must not export again", 1, exportCalls)
        assertTrue(service.clearTerminalJournal())
        assertEquals(null, ReaderM4RestoreJournalStore(journalDirectory).read())
    }

    @Test
    fun failedPhysicalRollbackEvidenceValidationStaysPendingAndVisible(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("rollback-validation-failure-journal")
        var exportCalls = 0
        val fake = physicalTransport().apply {
            restoreApplyHandler = { error("apply failed") }
            backupRestoreHandler = { params ->
                M4RuntimeStorageBackupRestoreData(
                    operationId = params.operationId,
                    backupId = params.backupId,
                    sha256 = params.expectedSha256,
                    format = M4RuntimeStorageBackupRestoreDataFormat.LIBRARY50,
                    schemaUserVersion = M4RuntimeStorageBackupRestoreDataSchemaUserVersion.V50,
                    restored = true,
                    revokedResourceGrants = 2,
                    resourceEvidenceRequiringValidation = 3,
                )
            }
        }
        val bridge = object : ReaderM4NativeBridge {
            override fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray {
                exportCalls++
                return byteArrayOf()
            }

            override fun libraryBackupIdentity(dataDirectory: String): String =
                error("rollback evidence validation must not read identity")
        }
        val service = restoreService(journalDirectory, fake, bridge)

        assertEquals(ReaderM4RestorePhase.FAILED, service.prepare(packageBytes(), "password").phase)
        service.rollbackExplicit(testLiveDbProof(), "password")
        val resumed = service.resume("resume-password")

        assertEquals(ReaderM4ResourceRecoveryState.PENDING, resumed.resourceRecoveryState)
        assertEquals(READER_M4_RESOURCE_EVIDENCE_VALIDATION_FAILED, resumed.failureCode)
        assertEquals(1, exportCalls)
        assertEquals(
            ReaderM4ResourceRecoveryState.PENDING,
            ReaderM4RestoreJournalStore(journalDirectory).read()?.resourceRecoveryState,
        )
        assertThrows(ReaderM4JournalConflictException::class.java) {
            runBlocking { service.clearTerminalJournal() }
        }
    }

    @Test
    fun legacyPhysicalRollbackPendingWithoutEvidenceUsesReadOnlyValidation(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("legacy-rollback-validation-journal")
        val journal = ReaderM4RestoreJournal(
            operationId = "quarantined-v1-${UUID.randomUUID()}",
            packageSha256 = "d".repeat(64),
            rollbackBackupId = "b".repeat(32),
            rollbackBackupSha256 = "c".repeat(64),
            phase = ReaderM4RestorePhase.ROLLED_BACK,
            createdAtUnixMillis = 1,
            rollbackKind = ReaderM4RollbackKind.PHYSICAL,
            resourceRecoveryState = ReaderM4ResourceRecoveryState.PENDING,
        )
        ReaderM4RestoreJournalStore(journalDirectory).write(journal)
        var exportCalls = 0
        val bridge = object : ReaderM4NativeBridge {
            override fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray {
                exportCalls++
                return exportEnvelope(packageBytes())
            }

            override fun libraryBackupIdentity(dataDirectory: String): String =
                error("legacy rollback validation must not read identity")
        }
        val service = restoreService(journalDirectory, physicalTransport(), bridge)

        val resumed = service.resume("resume-password")

        assertEquals(ReaderM4ResourceRecoveryState.VALIDATED, resumed.resourceRecoveryState)
        assertEquals(null, resumed.failureCode)
        assertEquals(1, exportCalls)
        assertTrue(service.clearTerminalJournal())
    }

    private fun committedJournal(total: Int) = ReaderM4RestoreJournal(
        operationId = "quarantined-v1-${UUID.randomUUID()}",
        packageSha256 = "d".repeat(64),
        rollbackBackupId = "b".repeat(32),
        rollbackBackupSha256 = "c".repeat(64),
        phase = ReaderM4RestorePhase.COMMITTED,
        createdAtUnixMillis = 1,
        commitStatus = ReaderM4ParentStatus.COMMITTED_CURRENT,
        resourceRecoveryState = ReaderM4ResourceRecoveryState.PENDING,
        resourceRecoveryTotal = total,
    )

    private fun original(bookId: String, shaCharacter: String) = ReaderM4OriginalDescriptor(
        bookId = bookId,
        sha256 = shaCharacter.repeat(64),
        byteLength = 1,
        sourceFormat = "txt",
        fileName = "$bookId.txt",
    )

    private fun summary(bookId: String, originalSha: String, bytes: Long) = M4LocalBookImportData(
        integrity = M4LocalBookIntegrity(
            schemaVersion = 1,
            parserVersion = "test",
            readability = M4LocalBookIntegrityReadability.COMPLETE,
            sourceDocumentCount = 1,
            warnings = emptyList(),
        ),
        book = M4LocalBookImportBook(
            bookId = bookId,
            title = "Book",
            author = "Author",
            variables = mapOf("localBookSourceSha256" to originalSha),
        ),
        format = "txt",
        encoding = "utf-8",
        byteLen = bytes,
        charLen = 1,
        chapterCount = 1,
        toc = emptyList<M4BookTocEntryData>(),
    )

    private fun rollbackToken(): M4ImportLocalBookRollbackToken =
        ReaderProtocolJson.decodeFromString<M4ImportLocalBookRollbackToken>(
            """{"kind":"localBook","token":{"transactionId":"child","journal":{}}}""",
        )

    private fun restoreService(
        journalDirectory: File,
        transport: ReaderM4Transport,
        bridge: ReaderM4NativeBridge? = null,
    ) = ReaderM4RestoreService(
        dataDirectory = temporary.newFolder("library"),
        appCacheDirectory = temporary.newFolder("cache"),
        journalDirectory = journalDirectory,
        originalsDirectory = temporary.newFolder("originals"),
        bridge = bridge ?: object : ReaderM4NativeBridge {
            override fun exportLibraryReadOnlyBytes(dataDirectory: String, password: String): ByteArray =
                error("physical rollback must not export")

            override fun libraryBackupIdentity(dataDirectory: String): String =
                error("physical rollback must not read identity")
        },
        transport = transport,
        liveDbObserver = ReaderM4LiveDbObserver { testLiveDbProof() },
    )

    private fun testLiveDbProof() = ReaderM4LiveDatabaseProof(
        databaseIdentity = "1".repeat(64),
        libraryId = "2".repeat(32),
        writerInstanceId = "3".repeat(64),
        writeGeneration = "1:${"4".repeat(64)}",
    )

    private fun physicalTransport() = FakeTransport().apply {
        inspectHandler = { params ->
            M4LibraryPackageInspectData(
                format = "reader.library.package",
                version = 2,
                packageSha256 = ReaderM4Json.sha256(params.content.toByteArray()),
                byteLength = params.content.toByteArray().size.toLong(),
                createdAtUnixMillis = 1,
                scope = "coreLibraryMetadata",
                resourcesIncluded = false,
                counts = com.reader.core.protocol.M4LibraryPackageInspectCounts(
                    books = 0, shelfEntries = 0, progressEntries = 0, historyEntries = 0,
                    bookmarks = 0, highlights = 0, groups = 0, readRecords = 0,
                    sources = 0, configurationEntries = 0,
                ),
                localOriginals = emptyList(),
                sourceLibraryId = null,
            )
        }
        restoreStatusHandler = {
            M4LibraryPackageRestoreStatusData(
                operationId = it.operationId,
                packageSha256 = it.packageSha256,
                status = M4LibraryPackageRestoreStatusDataStatus.MISSING,
            )
        }
        coreInfoHandler = { physicalCoreInfo() }
        backupCreateHandler = {
            M4RuntimeStorageBackupCreateData(
                backupId = "b".repeat(32),
                sha256 = "c".repeat(64),
                format = M4RuntimeStorageBackupCreateDataFormat.LIBRARY50,
                schemaUserVersion = M4RuntimeStorageBackupCreateDataSchemaUserVersion.V50,
                bytes = 1,
                liveProof = testLiveDbProof().toProtocol(),
            )
        }
    }

    private fun physicalCoreInfo() = CoreInfoData(
        abiVersion = 1, protocolVersion = 1, buildVersion = "test",
        buildIdentity = CoreBuildIdentity(1, "a".repeat(64), "test", false, "b".repeat(64), "c".repeat(64), "release"),
        capabilities = emptyList(),
        storageFormat = CoreStorageFormatInfo(
            format = CoreStorageFormatInfoFormat.LIBRARY50, portableSnapshotSupported = true,
            capabilities = CoreStorageCapabilities(
                logicalExport = true, logicalRestore = true, legacyHostImport = true,
                physicalBackup = true, physicalRestore = true, webdavConfigRestore = false,
                activeLibrarySync = false, logicalExportRequiresDataPreflight = false,
                logicalRestoreRequiresCompleteCoverage = false, resourceEvidenceOnly = false,
                externalFilesIncluded = false,
            ),
        ),
    )

    private fun packageBytes(): ByteArray = (
        """{"format":"reader.library.package","formatVersion":2,"header":{"version":1,""" +
            """"scope":"coreLibraryMetadata","projectionVersion":1,"createdAtUnixMillis":1,""" +
            """"producer":{"coreBuildVersion":"test","coreBuildId":"${"a".repeat(64)}"},""" +
            """"metadataSchemaVersion":1,"configSchemaVersion":2,"hostCapture":"notSelected",""" +
            """"hostSchemaVersion":null,"resources":"notIncluded"},"sealed":{"kdf":"pbkdf2-hmac-sha256",""" +
            """"iterations":600000,"aead":"aes-256-gcm","saltBase64":"${"A".repeat(24)}",""" +
            """"nonceBase64":"${"B".repeat(16)}","ciphertextBase64":"${"C".repeat(24)}"}}"""
        ).toByteArray()

    private fun exportEnvelope(content: ByteArray): ByteArray = JSONObject()
        .put("schemaVersion", 1)
        .put("scope", "coreLibraryMetadata")
        .put("content", content.toString(Charsets.UTF_8))
        .put("packageSha256", ReaderM4Json.sha256(content))
        .put("localOriginals", JSONArray())
        .toString()
        .toByteArray(Charsets.UTF_8)
}

private class FakeTransport : ReaderM4Transport {
    var inspectHandler: suspend (M4LibraryPackageInspectParams) -> M4LibraryPackageInspectData = { unsupported() }
    var restoreApplyHandler: suspend (M4LibraryPackageRestoreApplyParams) -> M4LibraryPackageRestoreApplyData = { unsupported() }
    var restoreStatusHandler: suspend (M4LibraryPackageRestoreStatusParams) -> M4LibraryPackageRestoreStatusData = { unsupported() }
    var resourceStatusHandler: suspend (M4LibraryResourceRestoreStatusParams) -> M4LibraryResourceRestoreData = { unsupported() }
    var resourcePersistHandler: suspend (ReaderM4ResourcePersistParams) -> M4LibraryResourceRestoreData = { unsupported() }
    var importParseHandler: suspend (ReaderM4ResourceParseParams) -> ReaderM4ResourceParseData = { unsupported() }
    var importFinalizeHandler: suspend (M4ImportLocalBookRollbackToken) -> ImportLocalBookFinalizeData = { unsupported() }
    var coreInfoHandler: suspend () -> CoreInfoData = { unsupported() }
    var backupCreateHandler: suspend () -> M4RuntimeStorageBackupCreateData = { unsupported() }
    var backupRestoreHandler: suspend (M4RuntimeStorageBackupRestoreParams) -> M4RuntimeStorageBackupRestoreData = { unsupported() }
    var backupRestoreStatusHandler: suspend (M4RuntimeStorageBackupRestoreStatusParams) -> M4RuntimeStorageBackupRestoreStatusData = { unsupported() }

    override suspend fun inspect(params: M4LibraryPackageInspectParams) = inspectHandler(params)
    override suspend fun restoreApply(params: M4LibraryPackageRestoreApplyParams) = restoreApplyHandler(params)
    override suspend fun restoreStatus(params: M4LibraryPackageRestoreStatusParams) = restoreStatusHandler(params)
    override suspend fun resourceStatus(params: M4LibraryResourceRestoreStatusParams) = resourceStatusHandler(params)
    override suspend fun resourcePersist(params: ReaderM4ResourcePersistParams) = resourcePersistHandler(params)
    override suspend fun importParse(params: ReaderM4ResourceParseParams) = importParseHandler(params)
    override suspend fun importFinalize(token: M4ImportLocalBookRollbackToken) = importFinalizeHandler(token)
    override suspend fun coreInfo() = coreInfoHandler()
    override suspend fun backupCreate() = backupCreateHandler()
    override suspend fun backupRestore(params: M4RuntimeStorageBackupRestoreParams) = backupRestoreHandler(params)
    override suspend fun backupRestoreStatus(params: M4RuntimeStorageBackupRestoreStatusParams) = backupRestoreStatusHandler(params)

    private fun unsupported(): Nothing = error("Unexpected M4 transport call")
}
