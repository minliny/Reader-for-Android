package io.reader.rebuild

import com.reader.core.protocol.BookmarkCreateParams
import com.reader.core.protocol.ReaderM1
import io.reader.rebuild.features.settings.READER_M4_HASH
import io.reader.rebuild.features.settings.ReaderM4Coordinator
import io.reader.rebuild.features.settings.ReaderM4Files
import io.reader.rebuild.features.settings.ReaderM4RestorePhase
import io.reader.rebuild.features.settings.ReaderM4ValidationException
import io.reader.rebuild.host.storage.AuthorizedDocument
import io.reader.rebuild.host.storage.LibraryRuntime
import io.reader.rebuild.host.system.SystemSurfaceHost
import java.io.File
import java.util.concurrent.ConcurrentLinkedQueue
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * S-04: the package a user confirmed must be byte-identical to the package they previewed.
 * Runs the production coordinator over the real host Core runtime and transport.
 */
class ReaderM4PreviewBindingTest {
    @get:Rule
    val temporary = TemporaryFolder()

    @Test
    fun restoreRefusesPackageReplacedAfterPreviewUntilPreviewedAgain(): Unit = runBlocking {
        val errors = ConcurrentLinkedQueue<Throwable>()
        val home = temporary.newFolder()
        val library = LibraryRuntime.open(File(home, "library"), SystemSurfaceHost(), errors::add)
        try {
            val password = "preview-binding-password"
            val coordinator = ReaderM4Coordinator(
                core = library.core,
                dataDirectory = library.directory,
                originalsDirectory = File(home, "originals").apply { mkdirs() },
                appCacheDirectory = File(home, "cache").apply { mkdirs() },
                journalDirectory = File(home, "journal").apply { mkdirs() },
            )

            // Two valid packages sealed with the same password but different content.
            val packageA = coordinator.backup.export(password).packageFile
            library.core.call(
                ReaderM1.bookmarkCreate,
                BookmarkCreateParams(bookName = "added after A", content = "second package"),
            )
            val packageB = coordinator.backup.export(password).packageFile
            val shaA = ReaderM4Files.sha256File(packageA)
            val shaB = ReaderM4Files.sha256File(packageB)
            assertTrue(shaA.matches(READER_M4_HASH))
            assertNotEquals(shaA, shaB)

            // The picker hands out a document that is re-read on every open.
            val selected = File(home, "selected.json")
            packageA.copyTo(selected, overwrite = true)
            val document = AuthorizedDocument(selected.name) { selected.inputStream() }
            val preview = coordinator.inspect(document, password)
            assertEquals(shaA, preview.packageSha256)

            // Another writer replaces the document content behind the same name.
            packageB.copyTo(selected, overwrite = true)
            val before = coordinator.observeLiveDatabase()

            val rejected = runCatching { coordinator.prepareAndRecover(document, password, preview.packageSha256) }
                .exceptionOrNull()
            assertTrue("expected RESTORE_PREVIEW_MISMATCH, got $rejected", rejected is ReaderM4ValidationException)
            assertEquals("RESTORE_PREVIEW_MISMATCH", rejected?.message)
            assertNull("a rejected package must not leave a restore journal", coordinator.currentJournal())
            assertEquals(
                "a rejected package must not write the library",
                before,
                coordinator.observeLiveDatabase(),
            )

            // Invalid or absent preview fingerprint is rejected before reading or writing.
            val withoutPreview = runCatching { coordinator.prepareAndRecover(document, password, "") }
                .exceptionOrNull()
            assertTrue("expected RESTORE_PREVIEW_REQUIRED, got $withoutPreview", withoutPreview is ReaderM4ValidationException)
            assertEquals("RESTORE_PREVIEW_REQUIRED", withoutPreview?.message)
            assertEquals(before, coordinator.observeLiveDatabase())

            val renewed = coordinator.inspect(document, password)
            assertEquals(shaB, renewed.packageSha256)
            val completion = coordinator.prepareAndRecover(document, password, renewed.packageSha256)
            assertEquals(ReaderM4RestorePhase.COMMITTED, completion.receipt.phase)
            assertEquals(shaB, completion.receipt.packageSha256)
            assertNotEquals(before, coordinator.observeLiveDatabase())

            // A failed inspection yields no fingerprint, and a stale fingerprint from another package mismatches.
            val other = AuthorizedDocument("other.json") { packageA.inputStream() }
            try {
                coordinator.inspect(other, "wrong-password")
                fail("wrong password must be rejected")
            } catch (expected: Exception) {
                // The wrong password is rejected before any preview is bound.
            }
            val withdrawn = runCatching { coordinator.prepareAndRecover(other, password, "") }
                .exceptionOrNull()
            assertTrue("expected RESTORE_PREVIEW_REQUIRED, got $withdrawn", withdrawn is ReaderM4ValidationException)
            assertEquals("RESTORE_PREVIEW_REQUIRED", withdrawn?.message)
            val staleFromPrevious = runCatching { coordinator.prepareAndRecover(other, password, shaB) }
                .exceptionOrNull()
            assertTrue("expected RESTORE_PREVIEW_MISMATCH, got $staleFromPrevious", staleFromPrevious is ReaderM4ValidationException)
            assertEquals("RESTORE_PREVIEW_MISMATCH", staleFromPrevious?.message)

            assertTrue("Core runtime errors: $errors", errors.isEmpty())
        } finally {
            library.close()
        }
    }
}
