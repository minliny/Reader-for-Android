package io.reader.rebuild

import android.os.Bundle
import android.os.Process
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.reader.core.NativeCoreBridge
import com.reader.core.protocol.*
import io.reader.rebuild.core.*
import io.reader.rebuild.features.bookshelf.*
import io.reader.rebuild.features.reading.*
import io.reader.rebuild.features.settings.*
import io.reader.rebuild.host.storage.*
import io.reader.rebuild.host.system.*
import java.io.File
import java.util.Base64
import java.util.Properties
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NativeM4JniTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val arguments = InstrumentationRegistry.getArguments()
    private val run = requireNotNull(arguments.getString("readerM4Run")).also {
        require(it.matches(Regex("[A-Za-z0-9][A-Za-z0-9_-]{0,63}"))) {
            "readerM4Run must be 1-64 safe characters"
        }
    }
    private val phase = requireNotNull(arguments.getString("readerM4Phase")).also {
        require(it == PHASE_WRITE || it == PHASE_COLD) { "readerM4Phase must be write or cold" }
    }
    private val targetPackage = arguments.getString("readerTargetPackage")
        ?: "io.reader.minliny.rebuild.android.dev"
    private val home = File(context.filesDir, "instrumentation-m4/$run")

    @Test(timeout = 900_000)
    fun realJniExportInspectRollbackAndFourStageRestore(): Unit = runBlocking {
        assertEquals(PHASE_WRITE, phase)
        assertTrue("Use a new readerM4Run for the M4 write phase", home.mkdirs())
        publishMarker("M4_NATIVE_PHASE pid=${Process.myPid()} run=$run phase=$phase")

        val sourceRoot = File(home, "source")
        val sourceOriginals = File(sourceRoot, "Documents/originals")
        val sourceErrors = ConcurrentLinkedQueue<Throwable>()
        val source = LibraryRuntime.open(File(sourceRoot, "library"), SystemSurfaceHost(), sourceErrors::add)
        try {
            verifyTarget(source)
            val imported = importAndSave(source, sourceRoot)
            val sourceBefore = libraryState(source, imported.bookId, imported.originalFile)
            assertEquals(imported.scalar, sourceBefore.offset)

            val sourceCoordinator = coordinator(
                runtime = source,
                cache = File(sourceRoot, "cache"),
                originals = sourceOriginals,
                journal = File(sourceRoot, "M4/RestoreJournal"),
                transport = CoreReaderM4Transport(source.core),
            )
            val exported = sourceCoordinator.export(PASSWORD)
            val libraryId = requireNotNull(exported.identity.libraryId)
            val writerInstanceId = requireNotNull(exported.identity.writerInstanceId)
            assertTrue(libraryId.matches(BACKUP_ID_32))
            assertTrue(writerInstanceId.matches(HEX_64))
            assertEquals(64, writerInstanceId.length)
            assertTrue(exported.packageFile.isFile)
            assertEquals(exported.packageSha256, ReaderM4Files.sha256File(exported.packageFile))
            assertEquals(1, exported.localBooks)
            assertEquals(1, exported.originalsPresent)
            assertEquals(0, exported.originalsMissing)
            assertEquals(0, exported.originalsMismatched)
            publishMarker(
                "M4_NATIVE_IDENTITY pid=${Process.myPid()} libraryChars=${libraryId.length}" +
                    " writerChars=${writerInstanceId.length} writerLowerHex=true",
            )

            val inspection = sourceCoordinator.inspect(
                AuthorizedDocument("arbitrary-${UUID.randomUUID()}.bin") {
                    exported.packageFile.inputStream()
                },
                PASSWORD,
            )
            assertEquals(exported.packageSha256, inspection.packageSha256)
            assertEquals(exported.byteLength, inspection.byteLength)
            assertEquals(1L, inspection.counts.books)
            assertEquals(1L, inspection.counts.progressEntries)
            assertEquals(1, inspection.localOriginals.size)
            assertEquals(imported.bookId, inspection.localOriginals.single().bookId)
            assertEquals(imported.sha256, inspection.localOriginals.single().original?.sha256)
            assertEquals(1, inspection.originalsPresent)
            publishMarker(
                "M4_NATIVE_EXPORT pid=${Process.myPid()} books=${inspection.counts.books}" +
                    " progress=${inspection.counts.progressEntries} originals=${inspection.localOriginals.size}" +
                    " sha=${exported.packageSha256}",
            )

            expectFailure("inspect with wrong password") {
                sourceCoordinator.inspect(
                    AuthorizedDocument("wrong-password.json") { exported.packageFile.inputStream() },
                    "$PASSWORD-wrong",
                )
            }
            assertEquals(
                "Wrong-password inspect changed the source library",
                sourceBefore,
                libraryState(source, imported.bookId, imported.originalFile),
            )

            val corrupt = File(home, "corrupt-${UUID.randomUUID()}.json")
            corruptPackage(exported.packageFile, corrupt)
            assertNotEquals(exported.packageSha256, ReaderM4Files.sha256File(corrupt))
            expectFailure("inspect authenticated corrupt package") {
                sourceCoordinator.inspect(
                    AuthorizedDocument(corrupt.name) { corrupt.inputStream() },
                    PASSWORD,
                )
            }
            assertEquals(
                "Corrupt-package inspect changed the source library",
                sourceBefore,
                libraryState(source, imported.bookId, imported.originalFile),
            )
            publishMarker(
                "M4_NATIVE_REJECT pid=${Process.myPid()} wrongPassword=REJECTED corruptPackage=REJECTED" +
                    " shelfSame=true originalSame=true progressSame=true",
            )

            val rollbackTransport = RecordingTransport(CoreReaderM4Transport(source.core), failFirstApplyBeforeDelegate = true)
            val rollbackCoordinator = coordinator(source, File(sourceRoot, "rollback-cache"), sourceOriginals,
                File(sourceRoot, "RollbackM4/RestoreJournal"), rollbackTransport)
            val preparedFail = rollbackCoordinator.prepare(exported.packageFile.readBytes(), PASSWORD)
            assertEquals(ReaderM4RestorePhase.FAILED, preparedFail.phase)
            assertEquals(1, rollbackTransport.backupCreateCalls)
            assertEquals(0, rollbackTransport.backupRestoreCalls)
            val liveDbBeforeWrite = requireNotNull(rollbackCoordinator.currentJournal()?.rollbackLiveDb)
            assertEquals(rollbackTransport.lastBackupCreate?.liveProof?.toModel(), liveDbBeforeWrite)
            assertEquals(liveDbBeforeWrite, rollbackCoordinator.observeLiveDatabase())
            val session = ReadingSessionCoordinator(source.core, FileAndAssetHost(File(sourceRoot, "Documents")))
            val chapter = session.text(imported.bookId, 0)
            assertTrue(session.save(chapter, imported.scalar + 1).await().stored)
            val stateAfterWrite = libraryState(source, imported.bookId, imported.originalFile)
            assertEquals(imported.scalar + 1, stateAfterWrite.offset)
            assertNotEquals(liveDbBeforeWrite, rollbackCoordinator.observeLiveDatabase())
            val blocked = expectFailure("explicit rollback after post-backup write") {
                rollbackCoordinator.rollbackExplicit(liveDbBeforeWrite, PASSWORD)
            }
            assertTrue(blocked is ReaderM4RollbackLiveProofStaleException)
            assertEquals(1, rollbackTransport.backupRestoreCalls)
            assertEquals(stateAfterWrite, libraryState(source, imported.bookId, imported.originalFile))
            assertTrue(rollbackCoordinator.clearTerminalJournal())

            val explicitTransport = RecordingTransport(CoreReaderM4Transport(source.core), failFirstApplyBeforeDelegate = true)
            val explicitCoordinator = coordinator(source, File(sourceRoot, "explicit-rollback-cache"), sourceOriginals,
                File(sourceRoot, "ExplicitRollbackM4/RestoreJournal"), explicitTransport)
            assertEquals(ReaderM4RestorePhase.FAILED, explicitCoordinator.prepare(exported.packageFile.readBytes(), PASSWORD).phase)
            assertEquals(0, explicitTransport.backupRestoreCalls)
            val rollback = explicitCoordinator.rollbackExplicit(requireNotNull(explicitCoordinator.currentJournal()?.rollbackLiveDb), PASSWORD)
            assertEquals(ReaderM4RestorePhase.ROLLED_BACK, rollback.phase)
            assertTrue(rollback.commitStatus == null)
            assertEquals(1, explicitTransport.backupCreateCalls)
            val physicalBackup = requireNotNull(explicitTransport.lastBackupCreate)
            assertEquals(null, explicitTransport.backupCreateRejectedCode)
            assertEquals(null, explicitTransport.backupCreateRejectedReason)
            assertEquals(1, explicitTransport.backupRestoreCalls)
            assertEquals(0, explicitTransport.storageExportCalls)
            assertEquals(0, explicitTransport.storageApplyCalls)
            assertEquals(1, explicitTransport.restoreApplyCalls)
            assertEquals(0, explicitTransport.restoreApplyDelegated)
            assertEquals(physicalBackup.backupId, rollback.rollbackBackupId)
            assertTrue(physicalBackup.backupId.matches(BACKUP_ID_32) && physicalBackup.sha256.matches(HEX_64))
            assertEquals(physicalBackup.sha256, rollback.rollbackBackupSha256)
            assertEquals("library50", physicalBackup.format.wireValue)
            assertEquals(50L, physicalBackup.schemaUserVersion.wireValue)
            assertTrue(physicalBackup.bytes > 0)
            assertPhysicalBackupReceipt(source, physicalBackup)
            val rollbackJournal = requireNotNull(explicitCoordinator.currentJournal())
            assertEquals(ReaderM4RestorePhase.ROLLED_BACK, rollbackJournal.phase)
            assertEquals(ReaderM4RollbackKind.PHYSICAL, rollbackJournal.rollbackKind)
            assertEquals(physicalBackup.backupId, rollbackJournal.rollbackBackupId)
            assertEquals(rollback.rollbackBackupSha256, rollbackJournal.rollbackBackupSha256)
            assertEquals(null, rollbackJournal.rollbackMetadataSha256)
            assertEquals(stateAfterWrite, libraryState(source, imported.bookId, imported.originalFile))
            publishMarker(
                "M4_NATIVE_ROLLBACK pid=${Process.myPid()} capability=library50" +
                    " physicalCreate=true physicalBackupId=${physicalBackup.backupId}" +
                    " physicalBackupSha=${physicalBackup.sha256} physicalReceipt=0600 backupDir=0700" +
                    " preparePhase=failed postWriteBlocked=true pending=false" +
                    " backupCreate=${explicitTransport.backupCreateCalls} backupRestore=${explicitTransport.backupRestoreCalls}" +
                    " storageExport=${explicitTransport.storageExportCalls} storageApply=${explicitTransport.storageApplyCalls}" +
                    " restoreApply=${explicitTransport.restoreApplyCalls} restoreApplyDelegated=${explicitTransport.restoreApplyDelegated}" +
                    " phase=${rollback.phase.wire} rollbackKind=${rollback.rollbackKind.wire}" +
                    " recovery=${rollback.resourceRecoveryState.wire} shelfSame=true originalSame=true progressSame=true",
            )

            val restored = restoreInto(
                targetRoot = File(home, "target-resources"),
                packageFile = exported.packageFile,
                imported = imported,
                copyOriginal = true,
            )
            assertEquals(ReaderM4ResourceOutcome.FINALIZED, restored.resourceOutcome)
            assertEquals(ReaderM4ResourcePhase.FINALIZED, restored.finalPhase)
            assertEquals(ReaderM4ResourceRecoveryState.COMPLETE, restored.recoveryState)
            publishMarker(
                "M4_NATIVE_RESTORE pid=${Process.myPid()} target=resources" +
                    " statusBeforeApply=${restored.statusBeforeApply} apply=committedCurrent quarantine=true" +
                    " resourceStatus=${restored.resourceStatusCalls > 0}" +
                    " parse=${restored.parseCalls > 0} persist=${restored.persistCalls > 0}" +
                    " finalize=${restored.finalizeCalls > 0} outcome=${restored.resourceOutcome.wire}" +
                    " recovery=${restored.recoveryState.wire}",
            )
            val metadataOnly = restoreInto(
                targetRoot = File(home, "target-metadata-only"),
                packageFile = exported.packageFile,
                imported = imported,
                copyOriginal = false,
            )
            assertEquals(ReaderM4ResourceOutcome.METADATA_ONLY, metadataOnly.resourceOutcome)
            assertEquals(ReaderM4ResourcePhase.MISSING, metadataOnly.finalPhase)
            assertEquals(ReaderM4ResourceRecoveryState.METADATA_ONLY, metadataOnly.recoveryState)
            assertTrue(metadataOnly.resourceStatusCalls > 0)
            assertEquals(0, metadataOnly.parseCalls)
            assertEquals(0, metadataOnly.persistCalls)
            assertEquals(0, metadataOnly.finalizeCalls)
            publishMarker(
                "M4_NATIVE_RESTORE pid=${Process.myPid()} target=metadata-only" +
                    " statusBeforeApply=${metadataOnly.statusBeforeApply} apply=committedCurrent quarantine=true" +
                    " resourceStatus=${metadataOnly.resourceStatusCalls > 0} metadataOnly=true" +
                    " missingBookState=${metadataOnly.recoveryState.wire}",
            )

            restoreRejectsUnrepresentableSourceGroups(
                targetRoot = File(home, "target-source-groups"),
                pkg = exportUnrepresentableSourceGroups(File(home, "source-groups-origin")),
            )
            seedLostApplyAckColdState(
                targetRoot = File(home, "cold"),
                packageFile = exported.packageFile,
                imported = imported,
            )
            assertTrue("Core event errors: $sourceErrors", sourceErrors.isEmpty())
        } finally {
            source.close()
        }
    }

    @Test(timeout = 600_000)
    fun coldResumeAfterLostApplyAckInIndependentProcess(): Unit = runBlocking {
        assertEquals(PHASE_COLD, phase)
        val checkpoint = Properties().apply {
            File(home, CHECKPOINT).inputStream().use { load(it) }
        }
        assertEquals(run, checkpoint.getProperty("run"))
        val writerPid = requireNotNull(checkpoint.getProperty("writerPid")).toInt()
        assertTrue(writerPid > 0)
        val readerPid = Process.myPid()
        assertNotEquals("Cold test must run in a new instrumentation process", writerPid, readerPid)
        publishMarker("M4_NATIVE_PHASE pid=$readerPid run=$run phase=$phase")

        val targetRoot = File(home, "cold")
        val errors = ConcurrentLinkedQueue<Throwable>()
        var runtime: LibraryRuntime? = null
        try {
            runtime = LibraryRuntime.open(File(targetRoot, "library"), SystemSurfaceHost(), errors::add)
            verifyTarget(runtime)
            val bookId = requireNotNull(checkpoint.getProperty("bookId"))
            val originalSha = requireNotNull(checkpoint.getProperty("originalSha"))
            val chapter = requireNotNull(checkpoint.getProperty("chapter")).toLong()
            val offset = requireNotNull(checkpoint.getProperty("offset")).toLong()
            val originalFile = File(targetRoot, "Documents/originals/$originalSha.source")
            val before = libraryState(runtime, bookId, originalFile)
            assertEquals(listOf("local:$bookId"), before.shelf)
            assertEquals(null, before.originalSha)
            assertEquals(originalSha, before.originalFileSha)
            assertEquals(null, before.chapter)
            assertEquals(null, before.offset)

            val transport = RecordingTransport(CoreReaderM4Transport(runtime.core))
            val coordinator = coordinator(
                runtime = runtime,
                cache = File(targetRoot, "cache"),
                originals = File(targetRoot, "Documents/originals"),
                journal = File(targetRoot, "M4/RestoreJournal"),
                transport = transport,
            )
            val prepared = requireNotNull(coordinator.currentJournal())
            assertEquals(ReaderM4RestorePhase.PREPARED, prepared.phase)
            assertEquals(checkpoint.getProperty("operationId"), prepared.operationId)
            assertEquals(checkpoint.getProperty("packageSha"), prepared.packageSha256)

            val resumed = coordinator.resume(PASSWORD)
            assertEquals(ReaderM4RestorePhase.COMMITTED, resumed.phase)
            assertEquals(ReaderM4ParentStatus.COMMITTED_CURRENT, resumed.commitStatus)
            assertTrue(resumed.resumed)
            assertEquals("Cold resume must not dispatch apply again", 0, transport.restoreApplyCalls)
            assertTrue(transport.restoreStatusDelegated > 0)

            val inspection = coordinator.inspectCachedPackage(PASSWORD)
            assertEquals(1, inspection.localOriginals.size)
            val committed = requireNotNull(coordinator.currentJournal())
            val batch = coordinator.restoreResources(committed, inspection.localOriginals)
            assertTrue(batch.failures.toString(), batch.failures.isEmpty())
            val resource = batch.receipts.single()
            assertEquals(ReaderM4ResourceOutcome.FINALIZED, resource.outcome)
            val complete = requireNotNull(coordinator.currentJournal())
            assertEquals(ReaderM4ResourceRecoveryState.COMPLETE, complete.resourceRecoveryState)
            assertEquals(1, complete.resourceRecoveryFinalized)

            val repeated = coordinator.resume(PASSWORD)
            assertEquals(ReaderM4RestorePhase.COMMITTED, repeated.phase)
            assertEquals(ReaderM4ParentStatus.COMMITTED_CURRENT, repeated.commitStatus)
            assertEquals("Repeated cold resume must remain idempotent", 0, transport.restoreApplyCalls)
            confirmRestoredLocalProgress(
                runtime.core,
                File(targetRoot, "Documents"),
                bookId,
                chapter,
                offset,
                1,
            )
            val after = libraryState(runtime, bookId, originalFile)
            assertEquals(before.shelf, after.shelf)
            assertEquals(originalSha, after.originalSha)
            assertEquals(before.originalFileSha, after.originalFileSha)
            assertEquals(chapter, after.chapter)
            assertEquals(offset, after.offset)
            assertTrue(coordinator.clearTerminalJournal())
            publishMarker(
                "M4_NATIVE_COLD pid=${Process.myPid()} writerPid=$writerPid readerPid=$readerPid" +
                    " resume=committedCurrent" +
                    " applyCalls=0 statusCalls=${transport.restoreStatusDelegated}" +
                    " resources=finalized duplicate=false shelfSame=true originalSame=true progressSame=true",
            )
            assertTrue("Core event errors: $errors", errors.isEmpty())
        } finally {
            try {
                runtime?.close()
            } finally {
                ReaderM4Files.deleteTree(home)
            }
        }
    }

    private suspend fun importAndSave(
        runtime: LibraryRuntime,
        sourceRoot: File,
        text: String = BOOK_TEXT,
    ): ImportedBook =
        importAndSave(runtime.core, sourceRoot, text)

    private suspend fun importAndSave(
        core: CoreRuntimeActor,
        sourceRoot: File,
        text: String = BOOK_TEXT,
    ): ImportedBook {
        val files = FileAndAssetHost(File(sourceRoot, "Documents"))
        val fixture = File(sourceRoot, "fixtures/${UUID.randomUUID()}.txt").apply {
            check(parentFile?.mkdirs() == true || parentFile?.isDirectory == true)
            writeText(text)
        }
        val shelf = LocalImportCoordinator(core, files).import(
            AuthorizedDocument(fixture.name) { fixture.inputStream() },
        )
        val sha = FileAndAssetHost.sha256(fixture)
        assertEquals("local:$sha", shelf.bookId)
        assertTrue(shelf.created)
        val original = files.authorize(sha).file
        assertEquals(sha, FileAndAssetHost.sha256(original))
        val detail = core.call(ReaderM1.bookshelfGet, BookshelfGetParams("local", shelf.bookId))
        assertEquals(shelf.bookId, detail.book?.bookId)
        assertEquals(sha, detail.original?.sha256)

        val reader = ReadingSessionCoordinator(core, files)
        val chapter = reader.text(shelf.bookId, 0)
        assertTrue("Fixture must contain a saveable text chapter", chapter.scalarCount > 32)
        val scalar = minOf(17L, chapter.scalarCount - 1)
        val saved = reader.save(chapter, scalar).await()
        assertTrue(saved.stored)
        assertEquals(scalar, saved.chapterOffset)
        return ImportedBook(shelf.bookId, sha, original, scalar)
    }

    private suspend fun libraryState(
        runtime: LibraryRuntime,
        bookId: String,
        originalFile: File,
    ): LibraryState {
        val shelf = ShelfLibrary(runtime.core).list().map { "${it.sourceId}:${it.bookId}" }.sorted()
        val detail = runtime.core.call(ReaderM1.bookshelfGet, BookshelfGetParams("local", bookId))
        val progress = runtime.core.call(
            ReaderM1.readingProgressGet,
            TextReadingProgressGetParams(bookId, "local"),
        ).progress
        return LibraryState(
            shelf = shelf,
            originalSha = detail.original?.sha256,
            originalFileSha = FileAndAssetHost.sha256(originalFile),
            chapter = progress?.chapterIndex,
            offset = progress?.chapterOffset,
        )
    }

    private suspend fun exportUnrepresentableSourceGroups(root: File): UnsupportedPackage {
        val errors = ConcurrentLinkedQueue<Throwable>()
        val library = File(root, "library")
        val core = CoreRuntimeActor.open(
            ReaderRuntimeConfig(dataDirectory = library.canonicalPath),
            SystemSurfaceHost(),
            errors::add,
        )
        try {
            val imported = importAndSave(core, root)
            val catalog = core.call(ReaderM2.sourceGroupCatalog, M2SourceGroupCatalogParams())
            val receipt = core.call(
                ReaderM2.rulesMutationApply,
                M2RulesMutationApplyParams(
                    operationId = "${UUID.randomUUID()}/1",
                    sequence = 1,
                    mutation = M2RulesMutationSourceGroupMutate(
                        params = M2SourceGroupMutateParams(
                            expectedRevision = catalog.revision,
                            action = M2SourceGroupMutateParamsAction.CREATE,
                            name = EMPTY_SOURCE_GROUP,
                        ),
                    ),
                ),
            )
            val group = receipt as M2RulesMutationReceiptSourceGroupMutate
            assertTrue(group.data.groupId.isNotEmpty())
            val legacyCatalog = core.call(ReaderM2.sourceGroupCatalog, M2SourceGroupCatalogParams())
            assertEquals(listOf(EMPTY_SOURCE_GROUP), legacyCatalog.groups.map { it.name })
            assertEquals(0, legacyCatalog.memberships.size)
            val coordinator = coordinator(
                core = core,
                dataDirectory = library,
                cache = File(root, "cache"),
                originals = File(root, "Documents/originals"),
                journal = File(root, "M4/RestoreJournal"),
                transport = CoreReaderM4Transport(core),
            )
            val exported = coordinator.export(PASSWORD)
            assertEquals(1, exported.localBooks)
            assertTrue("Legacy source Core event errors: $errors", errors.isEmpty())
            return UnsupportedPackage(exported.packageFile, imported.bookId)
        } finally {
            core.close()
        }
    }

    private suspend fun restoreRejectsUnrepresentableSourceGroups(
        targetRoot: File,
                pkg: UnsupportedPackage,
    ) {
        assertTrue(targetRoot.mkdirs())
        val originals = File(targetRoot, "Documents/originals").apply {
            check(mkdirs() || isDirectory)
        }
        val errors = ConcurrentLinkedQueue<Throwable>()
        val runtime = LibraryRuntime.open(File(targetRoot, "library"), SystemSurfaceHost(), errors::add)
        try {
            verifyTarget(runtime)
            val existing = importAndSave(runtime, targetRoot, "$BOOK_TEXT\n[source-group-target-seed]")
            assertNotEquals(pkg.bookId, existing.bookId)
            val before = ShelfLibrary(runtime.core).list()
            val beforeExisting = libraryState(runtime, existing.bookId, existing.originalFile)
            assertEquals(existing.sha256, beforeExisting.originalSha)
            assertEquals(0L to existing.scalar, beforeExisting.chapter to beforeExisting.offset)
            val beforeOriginals = originals.listFiles()?.associate { it.name to ReaderM4Files.sha256File(it) } ?: emptyMap()
            val transport = RecordingTransport(CoreReaderM4Transport(runtime.core))
            val coordinator = coordinator(
                runtime = runtime,
                cache = File(targetRoot, "cache"),
                originals = originals,
                journal = File(targetRoot, "M4/RestoreJournal"),
                transport = transport,
            )
            val rejected = coordinator.prepare(pkg.file.readBytes(), PASSWORD)
            assertEquals(ReaderM4RestorePhase.FAILED, rejected.phase)
            assertEquals(SOURCE_GROUPS_REASON, rejected.failureCode)
            assertEquals(ReaderM4ResourceRecoveryState.NOT_REQUIRED, rejected.resourceRecoveryState)
            assertEquals(1, transport.restoreApplyCalls)
            assertEquals(1, transport.backupCreateCalls)
            assertEquals(0, transport.backupRestoreCalls)
            assertEquals(0, transport.storageExportCalls)
            assertEquals(0, transport.storageApplyCalls)
            val failure = requireNotNull(transport.lastApplyRejection)
            assertEquals("INTERNAL", failure.detail.code.wireValue)
            val details = JSONObject(requireNotNull(failure.rawEvent))
                .getJSONObject("error")
                .getJSONObject("details")
            assertEquals("STORAGE_FAILURE", details.getString("category"))
            assertEquals(SOURCE_GROUPS_REASON, details.getString("storageReason"))
            val after = ShelfLibrary(runtime.core).list()
            val afterExisting = libraryState(runtime, existing.bookId, existing.originalFile)
            val afterOriginals = originals.listFiles()?.associate { it.name to ReaderM4Files.sha256File(it) } ?: emptyMap()
            val incomingBook = runtime.core.call(ReaderM1.bookshelfGet, BookshelfGetParams("local", pkg.bookId)).book
            val shelfSame = after == before && afterExisting.shelf == beforeExisting.shelf
            val originalSame = afterExisting.originalSha == beforeExisting.originalSha &&
                afterExisting.originalFileSha == beforeExisting.originalFileSha &&
                afterOriginals == beforeOriginals
            val progressSame = afterExisting.chapter == beforeExisting.chapter &&
                afterExisting.offset == beforeExisting.offset
            val incomingVisible = incomingBook != null
            assertTrue("Exact47 source-group rejection mutated shelf", shelfSame)
            assertTrue("Exact47 source-group rejection mutated existing original", originalSame)
            assertTrue("Exact47 source-group rejection mutated existing reading progress", progressSame)
            assertFalse("Rejected source-group incoming book became visible", incomingVisible)
            assertTrue("Exact47 source-group rejection errors: $errors", errors.isEmpty())
            publishMarker(
                "M4_NATIVE_SOURCE_GROUPS pid=${Process.myPid()} code=INTERNAL category=STORAGE_FAILURE" +
                    " reason=$SOURCE_GROUPS_REASON phase=${rejected.phase.wire} failure=${rejected.failureCode}" +
                    " backupCreate=${transport.backupCreateCalls} backupRestore=${transport.backupRestoreCalls}" +
                    " shelfSame=$shelfSame originalSame=$originalSame progressSame=$progressSame incomingVisible=$incomingVisible",
            )
        } finally {
            runtime.close()
        }
        assertFalse("Exact47 target gained source_group_metadata", hasSourceGroupMetadata(targetRoot))
    }

    private suspend fun restoreInto(
        targetRoot: File,
        packageFile: File,
        imported: ImportedBook,
        copyOriginal: Boolean,
    ): RestoreResult {
        assertTrue(targetRoot.mkdirs())
        val originals = File(targetRoot, "Documents/originals").apply {
            check(mkdirs() || isDirectory)
        }
        if (copyOriginal) {
            imported.originalFile.copyTo(File(originals, "${imported.sha256}.source"), overwrite = true)
        }
        val errors = ConcurrentLinkedQueue<Throwable>()
        val runtime = LibraryRuntime.open(File(targetRoot, "library"), SystemSurfaceHost(), errors::add)
        try {
            verifyTarget(runtime)
            val transport = RecordingTransport(CoreReaderM4Transport(runtime.core))
            val coordinator = coordinator(
                runtime = runtime,
                cache = File(targetRoot, "cache"),
                originals = originals,
                journal = File(targetRoot, "M4/RestoreJournal"),
                transport = transport,
            )
            val restore = coordinator.prepare(packageFile.readBytes(), PASSWORD)
            assertEquals(
                "restore=$restore calls=${transport.calls} appliedCommitted=${transport.appliedCommitted}",
                ReaderM4RestorePhase.COMMITTED,
                restore.phase,
            )
            assertEquals(ReaderM4ParentStatus.COMMITTED_CURRENT, restore.commitStatus)
            assertEquals(1, transport.restoreApplyDelegated)
            val applyParams = requireNotNull(transport.lastRestoreApply)
            assertEquals(restore.operationId, applyParams.operationId)
            assertTrue(applyParams.operationId.matches(QUARANTINED_OPERATION))
            assertEquals(true, applyParams.quarantineRestoredRules)
            assertEquals(restore.packageSha256, applyParams.packageSha256)
            val statusIndex = transport.calls.indexOf(CALL_STATUS)
            val applyIndex = transport.calls.indexOf(CALL_APPLY)
            assertTrue("restore status must precede apply: ${transport.calls}", statusIndex >= 0)
            assertTrue("restore status must precede apply: ${transport.calls}", statusIndex < applyIndex)

            val inspection = coordinator.inspectCachedPackage(PASSWORD)
            assertEquals(1, inspection.localOriginals.size)
            val journal = requireNotNull(coordinator.currentJournal())
            val batch = coordinator.restoreResources(journal, inspection.localOriginals)
            assertTrue(batch.failures.toString(), batch.failures.isEmpty())
            val resource = batch.receipts.single()
            val statusCalls = transport.calls.count { it == CALL_RESOURCE_STATUS }
            val parseCalls = transport.calls.count { it == "import.parse" }
            val persistCalls = transport.calls.count { it == "library.resource.restore.persist" }
            val finalizeCalls = transport.calls.count { it == "import.finalize" }
            if (copyOriginal) {
                val stageStatus = transport.calls.indexOf(CALL_RESOURCE_STATUS)
                val stageParse = transport.calls.indexOf("import.parse")
                val stagePersist = transport.calls.indexOf("library.resource.restore.persist")
                val stageFinalize = transport.calls.indexOf("import.finalize")
                assertTrue("resource stage order: ${transport.calls}", stageStatus >= 0)
                assertTrue("resource stage order: ${transport.calls}", stageStatus < stageParse)
                assertTrue("resource stage order: ${transport.calls}", stageParse < stagePersist)
                assertTrue("resource stage order: ${transport.calls}", stagePersist < stageFinalize)
            }

            val detail = runtime.core.call(ReaderM1.bookshelfGet, BookshelfGetParams("local", imported.bookId))
            assertEquals(imported.bookId, detail.book?.bookId)
            if (copyOriginal) {
                assertEquals(imported.sha256, detail.original?.sha256)
                confirmRestoredLocalProgress(
                    runtime.core,
                    File(targetRoot, "Documents"),
                    imported.bookId,
                    0,
                    imported.scalar,
                    1,
                )
                val confirmedState = libraryState(
                    runtime,
                    imported.bookId,
                    File(originals, "${imported.sha256}.source"),
                )
                assertEquals(listOf("local:${imported.bookId}"), confirmedState.shelf)
                assertEquals(imported.sha256, confirmedState.originalSha)
                assertEquals(imported.sha256, confirmedState.originalFileSha)
                assertEquals(0L, confirmedState.chapter)
                assertEquals(imported.scalar, confirmedState.offset)
            } else {
                assertEquals(null, detail.original)
                assertFalse(File(originals, "${imported.sha256}.source").exists())
                val pendingProgress = runtime.core.call(
                    ReaderM1.readingProgressGet,
                    TextReadingProgressGetParams(imported.bookId, "local"),
                )
                assertFalse(pendingProgress.found)
                assertTrue(pendingProgress.pendingRestore?.currentProgressUnverified == true)
                assertEquals(1L, pendingProgress.pendingRestore?.progressEntries)
            }
            val completed = requireNotNull(coordinator.currentJournal())
            assertTrue(coordinator.clearTerminalJournal())
            assertTrue("Core event errors: $errors", errors.isEmpty())
            return RestoreResult(
                statusBeforeApply = statusIndex >= 0 && statusIndex < applyIndex,
                resourceStatusCalls = statusCalls,
                parseCalls = parseCalls,
                persistCalls = persistCalls,
                finalizeCalls = finalizeCalls,
                resourceOutcome = resource.outcome,
                finalPhase = resource.finalPhase,
                recoveryState = completed.resourceRecoveryState,
            )
        } finally {
            runtime.close()
        }
    }

    private suspend fun seedLostApplyAckColdState(
        targetRoot: File,
        packageFile: File,
        imported: ImportedBook,
    ) {
        assertTrue(targetRoot.mkdirs())
        val originals = File(targetRoot, "Documents/originals").apply {
            check(mkdirs() || isDirectory)
        }
        imported.originalFile.copyTo(File(originals, "${imported.sha256}.source"), overwrite = true)
        val errors = ConcurrentLinkedQueue<Throwable>()
        val runtime = LibraryRuntime.open(File(targetRoot, "library"), SystemSurfaceHost(), errors::add)
        try {
            verifyTarget(runtime)
            val transport = RecordingTransport(
                delegate = CoreReaderM4Transport(runtime.core),
                loseApplyAck = true,
                loseStatusAfterApply = true,
            )
            val coordinator = coordinator(
                runtime = runtime,
                cache = File(targetRoot, "cache"),
                originals = originals,
                journal = File(targetRoot, "M4/RestoreJournal"),
                transport = transport,
            )
            val failure = expectFailure("lost apply ACK and status failure") {
                coordinator.prepare(packageFile.readBytes(), PASSWORD)
            }
            assertTrue("Expected pending restore, got $failure", failure is ReaderM4PendingException)
            assertEquals(1, transport.restoreApplyCalls)
            assertEquals(1, transport.restoreApplyDelegated)
            assertTrue(transport.appliedCommitted)
            val prepared = requireNotNull(coordinator.currentJournal())
            assertEquals(ReaderM4RestorePhase.PREPARED, prepared.phase)
            val observed = CoreReaderM4Transport(runtime.core).restoreStatus(
                M4LibraryPackageRestoreStatusParams(prepared.operationId, prepared.packageSha256),
            )
            assertEquals(M4LibraryPackageRestoreStatusDataStatus.COMMITTED_CURRENT, observed.status)
            val target = libraryState(runtime, imported.bookId, File(originals, "${imported.sha256}.source"))
            assertEquals(listOf("local:${imported.bookId}"), target.shelf)
            assertEquals(null, target.originalSha)
            assertEquals(imported.sha256, target.originalFileSha)
            assertEquals(null, target.chapter)
            assertEquals(null, target.offset)
            Properties().apply {
                setProperty("writerPid", Process.myPid().toString())
                setProperty("run", run)
                setProperty("bookId", imported.bookId)
                setProperty("originalSha", imported.sha256)
                setProperty("chapter", "0")
                setProperty("offset", imported.scalar.toString())
                setProperty("packageSha", prepared.packageSha256)
                setProperty("operationId", prepared.operationId)
            }.let { values ->
                File(home, CHECKPOINT).outputStream().use { values.store(it, null) }
            }
            publishMarker(
                "M4_NATIVE_LOST_ACK pid=${Process.myPid()} journal=${prepared.phase.wire}" +
                    " core=${observed.status.wireValue} applyCalls=${transport.restoreApplyCalls}" +
                    " statusFaulted=true originalPending=true progressPending=true checkpoint=$CHECKPOINT",
            )
            assertTrue("Core event errors: $errors", errors.isEmpty())
        } finally {
            runtime.close()
        }
    }

    private fun coordinator(
        runtime: LibraryRuntime,
        cache: File,
        originals: File,
        journal: File,
        transport: ReaderM4Transport,
    ): ReaderM4Coordinator = coordinator(runtime.core, runtime.directory, cache, originals, journal, transport)

    private fun coordinator(
        core: CoreRuntimeActor,
        dataDirectory: File,
        cache: File,
        originals: File,
        journal: File,
        transport: ReaderM4Transport,
    ): ReaderM4Coordinator {
        check(cache.mkdirs() || cache.isDirectory)
        check(originals.mkdirs() || originals.isDirectory)
        return ReaderM4Coordinator(core, dataDirectory, originals, cache, journal, transport = transport)
    }

    private fun publishMarker(marker: String) {
        // Status 2 reports progress on this am instrument -r stream.
        InstrumentationRegistry.getInstrumentation().sendStatus(2, Bundle().apply { putString("readerM4Marker", marker) })
    }

    private fun verifyTarget(runtime: LibraryRuntime) {
        assertEquals(targetPackage, context.packageName)
        assertTrue("M4 JNI requires a 64-bit process", Process.is64Bit())
        assertEquals(1, NativeCoreBridge.abiVersion())
        val info = runtime.info
        assertEquals(CORE_COMMIT, info.buildIdentity.gitCommit)
        assertFalse(info.buildIdentity.gitDirty)
        assertEquals(50L, info.sqliteUserVersion)
        val storageFormat = requireNotNull(info.storageFormat)
        assertEquals(CoreStorageFormatInfoFormat.LIBRARY50, storageFormat.format)
        val capabilities = requireNotNull(storageFormat.capabilities)
        assertTrue(capabilities.physicalBackup)
        assertTrue(capabilities.physicalRestore)
        publishMarker(
            "M4_NATIVE_TARGET pid=${Process.myPid()} api=${android.os.Build.VERSION.SDK_INT}" +
                " package=${context.packageName} abi64=true abi=${NativeCoreBridge.abiVersion()}" +
                " core=${info.buildIdentity.gitCommit} dirty=${info.buildIdentity.gitDirty}" +
                " storage=${storageFormat.format.wireValue} physicalBackup=true physicalRestore=true",
        )
    }

    private fun corruptPackage(source: File, target: File) {
        val root = JSONObject(source.readText())
        val sealed = root.getJSONObject("sealed")
        val ciphertext = Base64.getDecoder().decode(sealed.getString("ciphertextBase64"))
        check(ciphertext.isNotEmpty())
        ciphertext[0] = (ciphertext[0].toInt() xor 1).toByte()
        sealed.put("ciphertextBase64", Base64.getEncoder().encodeToString(ciphertext))
        target.writeText(root.toString())
    }

    private suspend fun expectFailure(message: String, block: suspend () -> Unit): Throwable {
        try {
            block()
        } catch (failure: Throwable) {
            return failure
        }
        throw AssertionError("Expected failure: $message")
    }

    private companion object {
        const val PASSWORD = "m4-test-password"
        val CORE_COMMIT: String = BuildConfig.PINNED_CORE_COMMIT
        const val PHASE_WRITE = "write"
        const val PHASE_COLD = "cold"
        const val CHECKPOINT = "m4-cold-checkpoint.properties"
        const val CALL_APPLY = "library.package.restore.apply"
        const val CALL_STATUS = "library.package.restore.status"
        const val CALL_RESOURCE_STATUS = "library.resource.restore.status"
        const val EMPTY_SOURCE_GROUP = "Standalone Empty"
        const val SOURCE_GROUPS_REASON = "SOURCE_GROUPS_UNSUPPORTED_BY_EXACT_LIBRARY47"
        val QUARANTINED_OPERATION =
            Regex("quarantined-v1-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
        val HEX_64 = Regex("[0-9a-f]{64}")
        val BACKUP_ID_32 = Regex("[0-9a-f]{32}")
        val BOOK_TEXT = buildString {
            append("第一章 真实本地书籍\n\n")
            repeat(24) { append("第${it + 1}段：墨纸青松下的真实 UTF-8 文本，用于验证 M4 导出、恢复与物理回滚。\n") }
            append("\n第二章 继续阅读\n\n")
            repeat(24) { append("第${it + 1}段：冷启动续办必须复用真实 Core 状态，不能重复派发 apply。\n") }
        }
    }
}
