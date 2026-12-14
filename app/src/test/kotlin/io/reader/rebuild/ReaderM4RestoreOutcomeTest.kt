package io.reader.rebuild

import com.reader.core.protocol.CoreInfoData
import com.reader.core.protocol.ImportLocalBookFinalizeData
import com.reader.core.protocol.M4ImportLocalBookRollbackToken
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
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreData
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreParams
import io.reader.rebuild.features.settings.READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED
import io.reader.rebuild.features.settings.ReaderM4LiveDatabaseProof
import io.reader.rebuild.features.settings.ReaderM4LiveDbObserver
import io.reader.rebuild.features.settings.ReaderM4ParentStatus
import io.reader.rebuild.features.settings.ReaderM4ResourceBatchFailure
import io.reader.rebuild.features.settings.ReaderM4ResourceBatchResult
import io.reader.rebuild.features.settings.ReaderM4ResourceParseData
import io.reader.rebuild.features.settings.ReaderM4ResourceParseParams
import io.reader.rebuild.features.settings.ReaderM4ResourcePersistParams
import io.reader.rebuild.features.settings.ReaderM4ResourceRecoveryState
import io.reader.rebuild.features.settings.ReaderM4RestoreCompletion
import io.reader.rebuild.features.settings.ReaderM4RestoreJournal
import io.reader.rebuild.features.settings.ReaderM4RestoreJournalStore
import io.reader.rebuild.features.settings.ReaderM4RestoreOutcome
import io.reader.rebuild.features.settings.ReaderM4RestorePhase
import io.reader.rebuild.features.settings.ReaderM4RestoreReceipt
import io.reader.rebuild.features.settings.ReaderM4RestoreService
import io.reader.rebuild.features.settings.ReaderM4RollbackKind
import io.reader.rebuild.features.settings.ReaderM4Transport
import io.reader.rebuild.features.settings.restoreOutcome
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** U-08: a receipt superseded by a later restore must never read as a completed restore. */
class ReaderM4RestoreOutcomeTest {
    @get:Rule
    val temporary = TemporaryFolder()

    @Test
    fun historicalCommitObservedByRealResumeIsNotReportedAsCompletedRestore(): Unit = runBlocking {
        val journalDirectory = temporary.newFolder("historical-journal")
        ReaderM4RestoreJournalStore(journalDirectory).write(
            journal(ReaderM4RestorePhase.COMMITTED, ReaderM4ParentStatus.COMMITTED_CURRENT)
                .copy(resourceRecoveryState = ReaderM4ResourceRecoveryState.COMPLETE),
        )
        // Core now reports that a later restore superseded this operation.
        val service = ReaderM4RestoreService(
            dataDirectory = temporary.newFolder("library"),
            appCacheDirectory = temporary.newFolder("cache"),
            journalDirectory = journalDirectory,
            originalsDirectory = temporary.newFolder("originals"),
            transport = HistoricalStatusTransport(),
            liveDbObserver = ReaderM4LiveDbObserver { liveDbProof() },
        )

        val receipt = service.resume("password")

        assertEquals(ReaderM4ParentStatus.COMMITTED_HISTORICAL, receipt.commitStatus)
        assertEquals(
            ReaderM4ResourceRecoveryState.SUPERSEDED,
            receipt.resourceRecoveryState,
        )
        assertSupersededNotice(ReaderM4RestoreCompletion(receipt, null).restoreOutcome(resumed = true))
    }

    @Test
    fun historicalCommitAndSupersededResourcesAreNotReportedAsCompletedRestore() {
        val historical = completion(
            journal(ReaderM4RestorePhase.COMMITTED, ReaderM4ParentStatus.COMMITTED_HISTORICAL)
                .copy(resourceRecoveryState = ReaderM4ResourceRecoveryState.SUPERSEDED),
        )
        assertSupersededNotice(historical.restoreOutcome(resumed = false))
        assertSupersededNotice(historical.restoreOutcome(resumed = true))

        val supersededOriginals = completion(
            journal(ReaderM4RestorePhase.COMMITTED, ReaderM4ParentStatus.COMMITTED_CURRENT).copy(
                resourceRecoveryState = ReaderM4ResourceRecoveryState.SUPERSEDED,
                resourceRecoveryTotal = 2,
                resourceRecoveryFinalized = 1,
                resourceRecoverySuperseded = 1,
            ),
        )
        assertSupersededNotice(supersededOriginals.restoreOutcome(resumed = false))

        // Only a portable rollback can be superseded after it was recorded.
        val supersededRollback = completion(
            journal(ReaderM4RestorePhase.ROLLBACK_SUPERSEDED, null)
                .copy(rollbackKind = ReaderM4RollbackKind.PORTABLE),
        )
        assertSupersededNotice(supersededRollback.restoreOutcome(resumed = false))
        assertSupersededNotice(supersededRollback.restoreOutcome(resumed = true))
    }

    @Test
    fun currentCommitKeepsItsExistingCompletedAndMetadataOnlyMessages() {
        val completed = journal(ReaderM4RestorePhase.COMMITTED, ReaderM4ParentStatus.COMMITTED_CURRENT)
            .copy(resourceRecoveryState = ReaderM4ResourceRecoveryState.COMPLETE)
        assertEquals(
            ReaderM4RestoreOutcome.Restored("书架与本地原书恢复完成"),
            completion(completed).restoreOutcome(resumed = false),
        )
        assertEquals(
            ReaderM4RestoreOutcome.Restored("恢复记录已续办"),
            completion(completed).restoreOutcome(resumed = true),
        )
        val metadataOnly = completed.copy(
            resourceRecoveryState = ReaderM4ResourceRecoveryState.METADATA_ONLY,
        )
        assertEquals(
            ReaderM4RestoreOutcome.Restored("书架已恢复，部分原书仅保留元数据"),
            completion(metadataOnly).restoreOutcome(resumed = false),
        )
        assertEquals(
            ReaderM4RestoreOutcome.Restored("恢复记录已续办，部分原书仅保留元数据"),
            completion(metadataOnly).restoreOutcome(resumed = true),
        )
    }

    @Test
    fun failedAndUnrepresentableReceiptsKeepTheirExistingMessages() {
        val failed = completion(
            journal(ReaderM4RestorePhase.FAILED, null).copy(failureCode = "APPLY_REJECTED"),
        )
        assertEquals(
            ReaderM4RestoreOutcome.Failure("恢复已终止：APPLY_REJECTED"),
            failed.restoreOutcome(resumed = false),
        )

        val unrepresentable = completion(
            journal(ReaderM4RestorePhase.FAILED, null)
                .copy(failureCode = READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED),
        ).restoreOutcome(resumed = false) as ReaderM4RestoreOutcome.Notice
        assertTrue(unrepresentable.text.contains("未改动现有书架与原书"))

        val pendingOriginals = completion(
            journal(ReaderM4RestorePhase.COMMITTED, ReaderM4ParentStatus.COMMITTED_CURRENT).copy(
                resourceRecoveryState = ReaderM4ResourceRecoveryState.PENDING,
                resourceRecoveryTotal = 1,
            ),
            resources = ReaderM4ResourceBatchResult(
                emptyList(),
                failures = listOf(ReaderM4ResourceBatchFailure("book-a", "E")),
            ),
        )
        assertEquals(
            ReaderM4RestoreOutcome.Failure("书架已恢复，1 本原书待处理"),
            pendingOriginals.restoreOutcome(resumed = false),
        )
        assertEquals(
            ReaderM4RestoreOutcome.Failure("恢复已续办，1 本原书待处理"),
            pendingOriginals.restoreOutcome(resumed = true),
        )
    }

    private fun completion(
        journal: ReaderM4RestoreJournal,
        resources: ReaderM4ResourceBatchResult = ReaderM4ResourceBatchResult(emptyList()),
    ) = ReaderM4RestoreCompletion(ReaderM4RestoreReceipt.from(journal, resumed = false), resources)

    private fun assertSupersededNotice(outcome: ReaderM4RestoreOutcome) {
        assertTrue("expected a notice, got $outcome", outcome is ReaderM4RestoreOutcome.Notice)
        val text = (outcome as ReaderM4RestoreOutcome.Notice).text
        assertTrue("notice must name the superseded state: $text", text.contains("取代"))
        assertFalse("superseded receipt reported as completed: $text", text.contains("恢复完成"))
        assertFalse("superseded receipt reported as resumed: $text", text.contains("恢复记录已续办"))
    }

    private fun journal(phase: ReaderM4RestorePhase, status: ReaderM4ParentStatus?) = ReaderM4RestoreJournal(
        operationId = "quarantined-v1-${UUID.randomUUID()}",
        packageSha256 = "a".repeat(64),
        rollbackBackupId = "b".repeat(32),
        rollbackBackupSha256 = "c".repeat(64),
        phase = phase,
        createdAtUnixMillis = 1,
        commitStatus = status,
    )

    private fun liveDbProof() = ReaderM4LiveDatabaseProof(
        databaseIdentity = "1".repeat(64),
        libraryId = "2".repeat(32),
        writerInstanceId = "3".repeat(64),
        writeGeneration = "1:${"4".repeat(64)}",
    )
}

private class HistoricalStatusTransport : ReaderM4Transport {
    override suspend fun restoreStatus(params: M4LibraryPackageRestoreStatusParams) =
        M4LibraryPackageRestoreStatusData(
            operationId = params.operationId,
            packageSha256 = params.packageSha256,
            status = M4LibraryPackageRestoreStatusDataStatus.COMMITTED_HISTORICAL,
        )

    override suspend fun inspect(params: M4LibraryPackageInspectParams): M4LibraryPackageInspectData =
        unsupported()

    override suspend fun restoreApply(params: M4LibraryPackageRestoreApplyParams): M4LibraryPackageRestoreApplyData =
        unsupported()

    override suspend fun resourceStatus(params: M4LibraryResourceRestoreStatusParams): M4LibraryResourceRestoreData =
        unsupported()

    override suspend fun resourcePersist(params: ReaderM4ResourcePersistParams): M4LibraryResourceRestoreData =
        unsupported()

    override suspend fun importParse(params: ReaderM4ResourceParseParams): ReaderM4ResourceParseData = unsupported()

    override suspend fun importFinalize(token: M4ImportLocalBookRollbackToken): ImportLocalBookFinalizeData =
        unsupported()

    override suspend fun coreInfo(): CoreInfoData = unsupported()

    override suspend fun backupCreate(): M4RuntimeStorageBackupCreateData = unsupported()

    override suspend fun backupRestore(params: M4RuntimeStorageBackupRestoreParams): M4RuntimeStorageBackupRestoreData =
        unsupported()

    private fun unsupported(): Nothing = error("Unexpected M4 transport call")
}
