package io.reader.rebuild

import android.os.Process
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.reader.core.NativeCoreBridge
import com.reader.core.protocol.BookshelfGetParams
import com.reader.core.protocol.CoreInfoData
import com.reader.core.protocol.CoreStorageFormatInfoFormat
import com.reader.core.protocol.ImportLocalBookFinalizeData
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
import com.reader.core.protocol.M4ImportLocalBookRollbackToken
import com.reader.core.protocol.ReaderM1
import com.reader.core.protocol.TextReadingProgressGetParams
import io.reader.rebuild.core.CoreRejected
import io.reader.rebuild.features.bookshelf.LocalImportCoordinator
import io.reader.rebuild.features.bookshelf.ShelfLibrary
import io.reader.rebuild.features.reading.ReadingSessionCoordinator
import io.reader.rebuild.features.settings.CoreReaderM4Transport
import io.reader.rebuild.features.settings.ReaderM4Coordinator
import io.reader.rebuild.features.settings.ReaderM4Files
import io.reader.rebuild.features.settings.ReaderM4ParentStatus
import io.reader.rebuild.features.settings.ReaderM4PendingException
import io.reader.rebuild.features.settings.ReaderM4ResourceOutcome
import io.reader.rebuild.features.settings.ReaderM4ResourceParseData
import io.reader.rebuild.features.settings.ReaderM4ResourceParseParams
import io.reader.rebuild.features.settings.ReaderM4ResourcePersistParams
import io.reader.rebuild.features.settings.ReaderM4ResourcePhase
import io.reader.rebuild.features.settings.ReaderM4ResourceRecoveryState
import io.reader.rebuild.features.settings.ReaderM4RestorePhase
import io.reader.rebuild.features.settings.ReaderM4RollbackKind
import io.reader.rebuild.features.settings.ReaderM4StorageApplyData
import io.reader.rebuild.features.settings.ReaderM4StorageApplyParams
import io.reader.rebuild.features.settings.ReaderM4StorageExportData
import io.reader.rebuild.features.settings.ReaderM4Transport
import io.reader.rebuild.host.storage.AuthorizedDocument
import io.reader.rebuild.host.storage.FileAndAssetHost
import io.reader.rebuild.host.storage.LibraryRuntime
import io.reader.rebuild.host.system.SystemSurfaceHost
import java.io.File
import java.io.IOException
import java.util.Base64
import java.util.Properties
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CopyOnWriteArrayList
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
    private val home = File(context.filesDir, "instrumentation-m4/$run")

    @Test(timeout = 900_000)
    fun realJniExportInspectRollbackAndFourStageRestore(): Unit = runBlocking {
        assertEquals(PHASE_WRITE, phase)
        assertTrue("Use a new readerM4Run for the M4 write phase", home.mkdirs())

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
            println(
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
            println(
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
            println(
                "M4_NATIVE_REJECT pid=${Process.myPid()} wrongPassword=REJECTED corruptPackage=REJECTED" +
                    " shelfSame=true originalSame=true progressSame=true",
            )

            val rollbackTransport = RecordingTransport(
                delegate = CoreReaderM4Transport(source.core),
                failFirstApplyBeforeDelegate = true,
            )
            val rollbackCoordinator = coordinator(
                runtime = source,
                cache = File(sourceRoot, "rollback-cache"),
                originals = sourceOriginals,
                journal = File(sourceRoot, "RollbackM4/RestoreJournal"),
                transport = rollbackTransport,
            )
            val rollback = rollbackCoordinator.prepare(exported.packageFile.readBytes(), PASSWORD)
            assertEquals(ReaderM4RestorePhase.ROLLED_BACK, rollback.phase)
            assertTrue(rollback.commitStatus == null)
            assertEquals(1, rollbackTransport.backupCreateCalls)
            assertEquals("INVALID_PARAMS", rollbackTransport.backupCreateRejectedCode)
            assertEquals("physicalBackupInvalid", rollbackTransport.backupCreateRejectedReason)
            assertEquals(0, rollbackTransport.backupRestoreCalls)
            assertEquals(1, rollbackTransport.storageExportCalls)
            assertEquals(1, rollbackTransport.storageApplyCalls)
            assertEquals(1, rollbackTransport.restoreApplyCalls)
            assertEquals(0, rollbackTransport.restoreApplyDelegated)
            assertEquals("", rollback.rollbackBackupId)
            assertTrue(rollback.rollbackBackupSha256.matches(HEX_64))
            val rollbackJournal = requireNotNull(rollbackCoordinator.currentJournal())
            assertEquals(ReaderM4RestorePhase.ROLLED_BACK, rollbackJournal.phase)
            assertEquals(ReaderM4RollbackKind.PORTABLE, rollbackJournal.rollbackKind)
            assertEquals("", rollbackJournal.rollbackBackupId)
            assertEquals(rollback.rollbackBackupSha256, rollbackJournal.rollbackBackupSha256)
            assertTrue(requireNotNull(rollbackJournal.rollbackMetadataSha256).matches(HEX_64))
            assertEquals(
                "Portable rollback did not restore the exact shelf/original/progress state",
                sourceBefore,
                libraryState(source, imported.bookId, imported.originalFile),
            )
            println(
                "M4_NATIVE_ROLLBACK pid=${Process.myPid()} capability=library47" +
                    " physicalCreate=rejected code=${rollbackTransport.backupCreateRejectedCode}" +
                    " reason=${rollbackTransport.backupCreateRejectedReason} fallback=portable" +
                    " backupCreate=${rollbackTransport.backupCreateCalls}" +
                    " backupRestore=${rollbackTransport.backupRestoreCalls}" +
                    " storageExport=${rollbackTransport.storageExportCalls}" +
                    " storageApply=${rollbackTransport.storageApplyCalls}" +
                    " restoreApply=${rollbackTransport.restoreApplyCalls}" +
                    " restoreApplyDelegated=${rollbackTransport.restoreApplyDelegated}" +
                    " phase=${rollback.phase.wire} recovery=${rollback.resourceRecoveryState.wire}" +
                    " shelfSame=true originalSame=true progressSame=true",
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
            println(
                "M4_NATIVE_RESTORE pid=${Process.myPid()} target=resources" +
                    " statusBeforeApply=${restored.statusBeforeApply} apply=committedCurrent" +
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
            println(
                "M4_NATIVE_RESTORE pid=${Process.myPid()} target=metadata-only" +
                    " statusBeforeApply=${metadataOnly.statusBeforeApply} apply=committedCurrent" +
                    " resourceStatus=${metadataOnly.resourceStatusCalls > 0} metadataOnly=true" +
                    " missingBookState=${metadataOnly.recoveryState.wire}",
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

        val targetRoot = File(home, "cold")
        val errors = ConcurrentLinkedQueue<Throwable>()
        var runtime: LibraryRuntime? = null
        try {
            runtime = LibraryRuntime.open(File(targetRoot, "library"), SystemSurfaceHost(), errors::add)
            verifyTarget(runtime)
            val bookId = requireNotNull(checkpoint.getProperty("bookId"))
            val originalSha = requireNotNull(checkpoint.getProperty("originalSha"))
            val originalFile = File(targetRoot, "Documents/originals/$originalSha.source")
            val before = libraryState(runtime, bookId, originalFile)
            assertEquals(listOf("local:$bookId"), before.shelf)
            assertEquals(originalSha, before.originalSha)
            assertEquals(originalSha, before.originalFileSha)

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
            val after = libraryState(runtime, bookId, originalFile)
            assertEquals(before.shelf, after.shelf)
            assertEquals(before.originalSha, after.originalSha)
            assertEquals(before.originalFileSha, after.originalFileSha)
            assertTrue(coordinator.clearTerminalJournal())
            println(
                "M4_NATIVE_COLD writerPid=$writerPid readerPid=$readerPid resume=committedCurrent" +
                    " applyCalls=0 statusCalls=${transport.restoreStatusDelegated}" +
                    " resources=finalized duplicate=false shelfSame=true originalSame=true",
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

    private suspend fun importAndSave(runtime: LibraryRuntime, sourceRoot: File): ImportedBook {
        val files = FileAndAssetHost(File(sourceRoot, "Documents"))
        val fixture = File(sourceRoot, "fixtures/${UUID.randomUUID()}.txt").apply {
            check(parentFile?.mkdirs() == true || parentFile?.isDirectory == true)
            writeText(BOOK_TEXT)
        }
        val shelf = LocalImportCoordinator(runtime.core, files).import(
            AuthorizedDocument(fixture.name) { fixture.inputStream() },
        )
        val sha = FileAndAssetHost.sha256(fixture)
        assertEquals("local:$sha", shelf.bookId)
        assertTrue(shelf.created)
        val original = files.authorize(sha).file
        assertEquals(sha, FileAndAssetHost.sha256(original))
        val detail = runtime.core.call(ReaderM1.bookshelfGet, BookshelfGetParams("local", shelf.bookId))
        assertEquals(shelf.bookId, detail.book?.bookId)
        assertEquals(sha, detail.original?.sha256)

        val reader = ReadingSessionCoordinator(runtime.core, files)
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
            assertEquals(imported.sha256, detail.original?.sha256)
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
            assertEquals(imported.sha256, target.originalSha)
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
            println(
                "M4_NATIVE_LOST_ACK pid=${Process.myPid()} journal=${prepared.phase.wire}" +
                    " core=${observed.status.wireValue} applyCalls=${transport.restoreApplyCalls}" +
                    " statusFaulted=true checkpoint=$CHECKPOINT",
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
    ): ReaderM4Coordinator {
        check(cache.mkdirs() || cache.isDirectory)
        check(originals.mkdirs() || originals.isDirectory)
        return ReaderM4Coordinator(
            core = runtime.core,
            dataDirectory = runtime.directory,
            originalsDirectory = originals,
            appCacheDirectory = cache,
            journalDirectory = journal,
            transport = transport,
        )
    }

    private fun verifyTarget(runtime: LibraryRuntime) {
        assertEquals("io.reader.minliny.rebuild.android.dev", context.packageName)
        assertTrue("M4 JNI requires a 64-bit process", Process.is64Bit())
        assertEquals(1, NativeCoreBridge.abiVersion())
        val info = runtime.info
        assertEquals(CORE_COMMIT, info.buildIdentity.gitCommit)
        assertFalse(info.buildIdentity.gitDirty)
        assertEquals(47L, info.sqliteUserVersion)
        val storageFormat = requireNotNull(info.storageFormat)
        assertEquals(CoreStorageFormatInfoFormat.LIBRARY47, storageFormat.format)
        val capabilities = requireNotNull(storageFormat.capabilities)
        assertTrue(capabilities.physicalBackup)
        assertTrue(capabilities.physicalRestore)
        println(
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

    private class RecordingTransport(
        private val delegate: ReaderM4Transport,
        private val failFirstApplyBeforeDelegate: Boolean = false,
        private val loseApplyAck: Boolean = false,
        private val loseStatusAfterApply: Boolean = false,
    ) : ReaderM4Transport {
        val calls = CopyOnWriteArrayList<String>()
        @Volatile var backupCreateCalls = 0
        @Volatile var backupCreateRejectedCode: String? = null
        @Volatile var backupCreateRejectedReason: String? = null
        @Volatile var backupRestoreCalls = 0
        @Volatile var restoreApplyCalls = 0
        @Volatile var restoreApplyDelegated = 0
        @Volatile var restoreStatusDelegated = 0
        @Volatile var storageExportCalls = 0
        @Volatile var storageApplyCalls = 0
        @Volatile var appliedCommitted = false

        override suspend fun inspect(params: M4LibraryPackageInspectParams): M4LibraryPackageInspectData {
            calls += "library.package.inspect"
            return delegate.inspect(params)
        }

        override suspend fun restoreApply(
            params: M4LibraryPackageRestoreApplyParams,
        ): M4LibraryPackageRestoreApplyData {
            calls += CALL_APPLY
            restoreApplyCalls++
            if (failFirstApplyBeforeDelegate && restoreApplyCalls == 1) {
                throw IOException("M4_TEST_APPLY_FAILED_BEFORE_CORE")
            }
            val result = try {
                delegate.restoreApply(params)
            } catch (failure: CoreRejected) {
                println(
                    "M4_NATIVE_APPLY_REJECT pid=${Process.myPid()}" +
                        " code=${failure.detail.code.wireValue}" +
                        " reason=${failure.detail.details?.reason ?: "none"}" +
                        " message=${failure.detail.message}" +
                        " event=${failure.rawEvent}",
                )
                throw failure
            }
            restoreApplyDelegated++
            appliedCommitted = true
            if (loseApplyAck) throw IOException("M4_TEST_APPLY_ACK_LOST")
            return result
        }

        override suspend fun restoreStatus(
            params: M4LibraryPackageRestoreStatusParams,
        ): M4LibraryPackageRestoreStatusData {
            calls += CALL_STATUS
            if (loseApplyAck && loseStatusAfterApply && appliedCommitted) {
                throw IOException("M4_TEST_STATUS_ACK_LOST")
            }
            return delegate.restoreStatus(params).also { restoreStatusDelegated++ }
        }

        override suspend fun resourceStatus(
            params: M4LibraryResourceRestoreStatusParams,
        ): M4LibraryResourceRestoreData {
            calls += CALL_RESOURCE_STATUS
            return delegate.resourceStatus(params)
        }

        override suspend fun resourcePersist(
            params: ReaderM4ResourcePersistParams,
        ): M4LibraryResourceRestoreData {
            calls += "library.resource.restore.persist"
            return delegate.resourcePersist(params)
        }

        override suspend fun importParse(params: ReaderM4ResourceParseParams): ReaderM4ResourceParseData {
            calls += "import.parse"
            return delegate.importParse(params)
        }

        override suspend fun importFinalize(token: M4ImportLocalBookRollbackToken): ImportLocalBookFinalizeData {
            calls += "import.finalize"
            return delegate.importFinalize(token)
        }

        override suspend fun coreInfo(): CoreInfoData {
            calls += "core.info"
            return delegate.coreInfo()
        }

        override suspend fun storageExport(): ReaderM4StorageExportData {
            calls += "runtime.storage.export"
            storageExportCalls++
            return delegate.storageExport()
        }

        override suspend fun storageApply(
            params: ReaderM4StorageApplyParams,
        ): ReaderM4StorageApplyData {
            calls += "runtime.storage.apply"
            storageApplyCalls++
            return delegate.storageApply(params)
        }

        override suspend fun backupCreate(): M4RuntimeStorageBackupCreateData {
            calls += "runtime.storage.backup.create"
            backupCreateCalls++
            return try {
                delegate.backupCreate()
            } catch (failure: CoreRejected) {
                backupCreateRejectedCode = failure.detail.code.wireValue
                backupCreateRejectedReason = failure.detail.details?.reason
                throw failure
            }
        }

        override suspend fun backupRestore(
            params: M4RuntimeStorageBackupRestoreParams,
        ): M4RuntimeStorageBackupRestoreData {
            calls += "runtime.storage.backup.restore"
            backupRestoreCalls++
            return delegate.backupRestore(params)
        }
    }

    private data class ImportedBook(
        val bookId: String,
        val sha256: String,
        val originalFile: File,
        val scalar: Long,
    )

    private data class LibraryState(
        val shelf: List<String>,
        val originalSha: String?,
        val originalFileSha: String,
        val chapter: Long?,
        val offset: Long?,
    )

    private data class RestoreResult(
        val statusBeforeApply: Boolean,
        val resourceStatusCalls: Int,
        val parseCalls: Int,
        val persistCalls: Int,
        val finalizeCalls: Int,
        val resourceOutcome: ReaderM4ResourceOutcome,
        val finalPhase: ReaderM4ResourcePhase?,
        val recoveryState: ReaderM4ResourceRecoveryState,
    )

    private companion object {
        const val PASSWORD = "m4-test-password"
        const val CORE_COMMIT = "44f45c837c3670806444966f8d53dcc136a36203"
        const val PHASE_WRITE = "write"
        const val PHASE_COLD = "cold"
        const val CHECKPOINT = "m4-cold-checkpoint.properties"
        const val CALL_APPLY = "library.package.restore.apply"
        const val CALL_STATUS = "library.package.restore.status"
        const val CALL_RESOURCE_STATUS = "library.resource.restore.status"
        val HEX_64 = Regex("[0-9a-f]{64}")
        val BACKUP_ID_32 = Regex("[0-9a-f]{32}")
        val BOOK_TEXT = buildString {
            append("第一章 真实本地书籍\n\n")
            repeat(24) { index ->
                append("第${index + 1}段：墨纸青松下的真实 UTF-8 文本，用于验证 M4 导出、恢复与物理回滚。\n")
            }
            append("\n第二章 继续阅读\n\n")
            repeat(24) { index ->
                append("第${index + 1}段：冷启动续办必须复用真实 Core 状态，不能重复派发 apply。\n")
            }
        }
    }
}
