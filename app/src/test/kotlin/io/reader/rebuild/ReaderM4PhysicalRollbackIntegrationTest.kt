package io.reader.rebuild

import com.reader.core.protocol.BookmarkCreateParams
import com.reader.core.protocol.BookmarkListParams
import com.reader.core.protocol.M4LibraryPackageRestoreApplyParams
import com.reader.core.protocol.M4RuntimeStorageBackupCreateData
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreData
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreParams
import com.reader.core.protocol.ReaderM1
import com.reader.core.protocol.TextReadingProgressGetParams
import io.reader.rebuild.features.bookshelf.LocalImportCoordinator
import io.reader.rebuild.features.bookshelf.ShelfLibrary
import io.reader.rebuild.features.reading.ReadingSessionCoordinator
import io.reader.rebuild.features.settings.AndroidReaderM4LiveDbObserver
import io.reader.rebuild.features.settings.CoreReaderM4Transport
import io.reader.rebuild.features.settings.ReaderM4Coordinator
import io.reader.rebuild.features.settings.ReaderM4Files
import io.reader.rebuild.features.settings.ReaderM4LiveDbObserver
import io.reader.rebuild.features.settings.ReaderM4PendingException
import io.reader.rebuild.features.settings.ReaderM4PhysicalRollbackStatus
import io.reader.rebuild.features.settings.ReaderM4RestorePhase
import io.reader.rebuild.features.settings.ReaderM4RollbackKind
import io.reader.rebuild.features.settings.ReaderM4RollbackLiveProofStaleException
import io.reader.rebuild.features.settings.ReaderM4Transport
import io.reader.rebuild.features.settings.toModel
import io.reader.rebuild.host.storage.AuthorizedDocument
import io.reader.rebuild.host.storage.FileAndAssetHost
import io.reader.rebuild.host.storage.LibraryRuntime
import io.reader.rebuild.host.system.SystemSurfaceHost
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentLinkedQueue
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Real Core + JNI integration tests for S-01, S-02, S-03, and data preservation. */
class ReaderM4PhysicalRollbackIntegrationTest {
    @get:Rule
    val temporary = TemporaryFolder()

    @Test
    fun staleLiveProofReconfirmationAndDataPreservationAgainstRealCore(): Unit = runBlocking {
        val env = openIntegrationFixture("real-physical-rollback")
        try {
            val password = "real-rollback-password"
            val files = FileAndAssetHost(env.docsDir)
            val bookFile = File(env.home, "book.txt").apply {
                writeText("第一章 物理回滚测试\n\n" + "这是用于验证物理回滚与保数据的真实文本。\n".repeat(16))
            }
            val imported = LocalImportCoordinator(env.library.core, files).import(
                AuthorizedDocument(bookFile.name) { bookFile.inputStream() },
            )
            val originalSha = FileAndAssetHost.sha256(bookFile)
            val session = ReadingSessionCoordinator(env.library.core, files)
            val chapter = session.text(imported.bookId, 0)
            val initialScalar = minOf(12L, chapter.scalarCount - 1)
            assertTrue(session.save(chapter, initialScalar).await().stored)
            env.library.core.call(
                ReaderM1.bookmarkCreate,
                BookmarkCreateParams(bookName = "before-backup", content = "pre-backup-bookmark"),
            )

            val exportedPackage = env.newCoordinator(env.backingTransport).backup.export(password).packageFile.readBytes()

            var observeCalls = 0
            val failingTransport = FaultInjectingTransport(env.backingTransport, failFirstApply = true)
            val coordinator = env.newCoordinator(
                transport = failingTransport,
                liveDbObserver = ReaderM4LiveDbObserver {
                    observeCalls++
                    AndroidReaderM4LiveDbObserver.observe(it)
                },
            )

            val prepared = coordinator.prepare(exportedPackage, password)
            assertEquals(ReaderM4RestorePhase.FAILED, prepared.phase)
            assertEquals("IO_ERROR", prepared.failureCode)
            assertEquals("S-01: backup.create must supply liveProof directly", 0, observeCalls)
            val initialProof = checkNotNull(coordinator.currentJournal()?.rollbackLiveDb)
            assertEquals(failingTransport.lastBackupCreate?.liveProof?.toModel(), initialProof)

            // Post-backup writes advance live DB writeGeneration.
            val refreshedChapter = session.text(imported.bookId, 0)
            assertTrue(session.save(refreshedChapter, initialScalar + 3).await().stored)
            env.library.core.call(
                ReaderM1.bookmarkCreate,
                BookmarkCreateParams(bookName = "after-backup", content = "post-backup-bookmark"),
            )
            assertEquals(2, env.library.core.call(ReaderM1.bookmarkList, BookmarkListParams()).bookmarks.size)

            val stale = assertThrows(ReaderM4RollbackLiveProofStaleException::class.java) {
                runBlocking { coordinator.rollbackExplicit(initialProof, password) }
            }
            assertEquals(1, failingTransport.backupRestoreCalls)
            assertEquals(1, observeCalls)
            assertNotEquals(initialProof, stale.currentLiveDb)
            assertEquals(ReaderM4RestorePhase.FAILED, coordinator.currentJournal()?.phase)

            val rolledBack = coordinator.rollbackExplicit(stale.currentLiveDb, password)
            assertEquals(ReaderM4RestorePhase.ROLLED_BACK, rolledBack.phase)
            assertEquals(ReaderM4RollbackKind.PHYSICAL, rolledBack.rollbackKind)
            assertEquals(2, failingTransport.backupRestoreCalls)

            // Data preservation: shelf, original, pre-backup bookmark & progress match backup moment;
            // post-backup progress and post-backup bookmark are discarded.
            val shelf = ShelfLibrary(env.library.core).list()
            assertEquals(listOf(imported.bookId), shelf.map { it.bookId })
            assertEquals(originalSha, ReaderM4Files.sha256File(files.authorize(originalSha).file))
            val progress = env.library.core.call(
                ReaderM1.readingProgressGet,
                TextReadingProgressGetParams(imported.bookId, "local"),
            ).progress
            assertEquals(initialScalar, progress?.chapterOffset)
            val bookmarks = env.library.core.call(ReaderM1.bookmarkList, BookmarkListParams()).bookmarks
            assertEquals(listOf("before-backup"), bookmarks.map { it.bookName })
            assertTrue(coordinator.clearTerminalJournal())
            assertTrue("Core errors: ${env.errors}", env.errors.isEmpty())
        } finally {
            env.library.close()
        }
    }

    @Test
    fun lostAckAfterRealCorePhysicalRollbackReconcilesViaRestoreStatusWithoutReplaying(): Unit = runBlocking {
        val env = openIntegrationFixture("real-lost-ack-rollback")
        try {
            val password = "real-ack-loss-password"
            val exportedPackage = env.newCoordinator(env.backingTransport).backup.export(password).packageFile.readBytes()

            val ackLossTransport = FaultInjectingTransport(
                env.backingTransport,
                failFirstApply = true,
                loseBackupRestoreAck = true,
            )
            val coordinator = env.newCoordinator(ackLossTransport)
            assertEquals(ReaderM4RestorePhase.FAILED, coordinator.prepare(exportedPackage, password).phase)
            val liveProof = coordinator.observeLiveDatabase()
            assertThrows(ReaderM4PendingException::class.java) {
                runBlocking { coordinator.rollbackExplicit(liveProof, password) }
            }
            val pendingJournal = checkNotNull(coordinator.currentJournal())
            assertEquals(ReaderM4RestorePhase.PREPARED, pendingJournal.phase)
            assertTrue(pendingJournal.rollbackRequested)
            assertEquals(1, ackLossTransport.backupRestoreCalls)

            // Cold-style resume with fresh coordinator reconciles via runtime.storage.backup.restore.status.
            val recoveryTransport = FaultInjectingTransport(env.backingTransport)
            val recoveryCoordinator = env.newCoordinator(recoveryTransport)
            val resumed = recoveryCoordinator.resume(password)
            assertEquals(ReaderM4RestorePhase.ROLLED_BACK, resumed.phase)
            assertEquals(ReaderM4PhysicalRollbackStatus.CURRENT, resumed.rollbackStatus)
            assertTrue(resumed.reconciledAfterLostTerminal)
            assertEquals(0, recoveryTransport.backupRestoreCalls)
            assertFalse(checkNotNull(recoveryCoordinator.currentJournal()).rollbackRequested)
            assertTrue(recoveryCoordinator.clearTerminalJournal())
            assertTrue("Core errors: ${env.errors}", env.errors.isEmpty())
        } finally {
            env.library.close()
        }
    }

    private suspend fun openIntegrationFixture(name: String): IntegrationFixture {
        val home = temporary.newFolder(name)
        val libraryDir = File(home, "library")
        val docsDir = File(home, "Documents").apply { mkdirs() }
        val originalsDir = File(docsDir, "originals").apply { mkdirs() }
        val cacheDir = File(home, "cache").apply { mkdirs() }
        val journalDir = File(home, "journal").apply { mkdirs() }
        val errors = ConcurrentLinkedQueue<Throwable>()
        val library = LibraryRuntime.open(libraryDir, SystemSurfaceHost(), errors::add)
        return IntegrationFixture(home, libraryDir, docsDir, originalsDir, cacheDir, journalDir, errors, library)
    }

    private class IntegrationFixture(
        val home: File,
        val libraryDir: File,
        val docsDir: File,
        val originalsDir: File,
        val cacheDir: File,
        val journalDir: File,
        val errors: ConcurrentLinkedQueue<Throwable>,
        val library: LibraryRuntime,
    ) {
        val backingTransport = CoreReaderM4Transport(library.core)

        fun newCoordinator(
            transport: ReaderM4Transport,
            liveDbObserver: ReaderM4LiveDbObserver = AndroidReaderM4LiveDbObserver,
        ) = ReaderM4Coordinator(
            core = library.core,
            dataDirectory = libraryDir,
            originalsDirectory = originalsDir,
            appCacheDirectory = cacheDir,
            journalDirectory = journalDir,
            transport = transport,
            liveDbObserver = liveDbObserver,
        )
    }
}

private class FaultInjectingTransport(
    private val delegate: ReaderM4Transport,
    private val failFirstApply: Boolean = false,
    private val loseBackupRestoreAck: Boolean = false,
) : ReaderM4Transport by delegate {
    var restoreApplyCalls = 0
    var backupRestoreCalls = 0
    var lastBackupCreate: M4RuntimeStorageBackupCreateData? = null

    override suspend fun restoreApply(params: M4LibraryPackageRestoreApplyParams) =
        if (failFirstApply && ++restoreApplyCalls == 1) {
            throw IOException("simulated apply failure")
        } else {
            delegate.restoreApply(params)
        }

    override suspend fun backupCreate(): M4RuntimeStorageBackupCreateData =
        delegate.backupCreate().also { lastBackupCreate = it }

    override suspend fun backupRestore(params: M4RuntimeStorageBackupRestoreParams): M4RuntimeStorageBackupRestoreData {
        backupRestoreCalls++
        val result = delegate.backupRestore(params)
        if (loseBackupRestoreAck) throw IOException("simulated backup restore ack loss")
        return result
    }
}
