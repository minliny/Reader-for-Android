package io.reader.rebuild

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import io.reader.rebuild.features.settings.ReaderM4ValidationException
import io.reader.rebuild.features.settings.READER_M4_MAX_SHARE_CLIPBOARD_BYTES
import io.reader.rebuild.features.settings.READER_M4_SHARE_RETENTION_MILLIS
import io.reader.rebuild.features.settings.READER_M4_SHARE_CLIPBOARD_SUMMARY
import io.reader.rebuild.features.settings.ReaderShareLauncher
import io.reader.rebuild.features.settings.ReaderShareOutcome
import io.reader.rebuild.features.settings.ReaderShareService
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermission

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReaderShareServiceTest {
    @get:Rule
    val temporary = TemporaryFolder()

    private val context: Context
        get() = RuntimeEnvironment.getApplication()

    @Before
    fun clearFileProviderPathCache() {
        val cache = FileProvider::class.java.getDeclaredField("sCache").apply { isAccessible = true }
        (cache.get(null) as MutableMap<*, *>).clear()
    }

    @Test
    fun fileShareCopiesIntoSafeAppPrivateDirectoryWithoutExposingSourcePath() {
        val sourceRoot = temporary.newFolder("originals")
        val source = File(sourceRoot, "book.epub").apply { writeBytes("epub-bytes".toByteArray()) }
        val service = ReaderShareService(context.cacheDir, sourceRoot)

        val copy = service.copyFile(source, "../../escape.epub")

        assertEquals("escape.epub", copy.file.name)
        assertEquals("application/epub+zip", copy.mimeType)
        assertNotEquals(source.canonicalPath, copy.file.canonicalPath)
        assertArrayEquals(source.readBytes(), copy.file.readBytes())
        assertInsideShareRoot(copy.file)
        assertInsideShareRoot(copy.directory)
    }

    @Test
    fun fileShareRejectsDisallowedExtensionsSensitiveSourcesAndOutsideRoots() {
        val sourceRoot = temporary.newFolder("originals")
        val epub = File(sourceRoot, "book.epub").apply { writeBytes("epub".toByteArray()) }
        val database = File(sourceRoot, "reader.sqlite3").apply { writeBytes("db".toByteArray()) }
        val outside = temporary.newFile("outside.epub").apply { writeBytes("outside".toByteArray()) }
        val service = ReaderShareService(context.cacheDir, sourceRoot)

        assertThrows(ReaderM4ValidationException::class.java) {
            service.copyFile(epub, "book.pdf", "pdf")
        }
        assertThrows(ReaderM4ValidationException::class.java) {
            service.copyFile(database, "database.txt", "txt")
        }
        assertThrows(ReaderM4ValidationException::class.java) {
            service.copyFile(outside, "outside.epub")
        }
    }

    @Test
    fun textShareSanitizesTraversalAndUsesOnlyAnAllowedExtension() {
        val service = ReaderShareService(context.cacheDir)

        val copy = service.copyText("shared text", "../../reader.sqlite3", "TXT")

        assertEquals("reader.txt", copy.file.name)
        assertEquals("text/plain", copy.mimeType)
        assertEquals("shared text", copy.file.readText())
        assertInsideShareRoot(copy.file)
        assertInsideShareRoot(checkNotNull(copy.file.parentFile))
    }

    @Test
    fun shareCopyIsReadOnlyAndDeletionReleasesItsPrivateDirectory() {
        val service = ReaderShareService(context.cacheDir)
        val copy = service.copyText("text", "reader.txt", "txt")

        if ("posix" in copy.file.toPath().fileSystem.supportedFileAttributeViews()) {
            val permissions = Files.getPosixFilePermissions(copy.file.toPath())
            assertFalse(permissions.contains(PosixFilePermission.OWNER_WRITE))
            assertFalse(permissions.contains(PosixFilePermission.GROUP_WRITE))
            assertFalse(permissions.contains(PosixFilePermission.OTHERS_WRITE))
        }
        val directory = copy.directory
        service.delete(copy)
        assertFalse(directory.exists())
    }

    @Test
    fun staleShareDirectoriesArePrunedWithoutDeletingRecentHandoffs() {
        val shareRoot = File(context.cacheDir, "reader-m4/share").apply { mkdirs() }
        val stale = File(shareRoot, "share-stale").apply {
            mkdirs()
            File(this, "old.epub").writeBytes("old".toByteArray())
            setLastModified(1_000L)
        }
        val recent = File(shareRoot, "share-recent").apply {
            mkdirs()
            File(this, "recent.epub").writeBytes("recent".toByteArray())
            setLastModified(2_000L)
        }

        ReaderShareService(
            context.cacheDir,
            clock = { 1_000L + READER_M4_SHARE_RETENTION_MILLIS + 1L },
        )

        assertFalse(stale.exists())
        assertTrue(recent.exists())
    }

    @Test
    fun chooserAndSendGrantReadPermissionAndApplicationChooserIsNewTask() {
        val copy = ReaderShareService(context.cacheDir).copyText("shared", "reader.txt")

        val chooser = ReaderShareLauncher.intent(context, copy)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        assertTrue(chooser.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertTrue(chooser.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)

        @Suppress("DEPRECATION")
        val send = checkNotNull(chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT))
        val stream = checkNotNull(send.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
        assertEquals(Intent.ACTION_SEND, send.action)
        assertEquals(copy.mimeType, send.type)
        assertTrue(send.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertEquals("${context.packageName}.fileprovider", stream.authority)
        assertNotNull(send.clipData)
        assertEquals(stream, send.clipData?.getItemAt(0)?.uri)
    }

    @Test
    fun sharePropagatesActivityNotFoundForCallerCleanup() {
        val copy = ReaderShareService(context.cacheDir).copyText("shared", "reader.txt")
        val failing = object : ContextWrapper(context) {
            override fun startActivity(intent: Intent) {
                throw ActivityNotFoundException("missing chooser")
            }
        }

        assertThrows(ActivityNotFoundException::class.java) {
            ReaderShareLauncher.share(failing, copy)
        }
    }

    @Test
    fun failedChooserCopiesVerifiedPackageAndCleansImmediately() {
        val service = ReaderShareService(context.cacheDir)
        val packageText = validPackage()
        val copy = service.copyText(packageText, "Reader-backup.json", "json")
        var clipboardText: String? = null
        var cleanups = 0
        var scheduled = false

        val outcome = ReaderShareLauncher.shareOrCleanup(
            context,
            copy,
            launch = { throw ActivityNotFoundException("missing chooser") },
            clipboard = { clipboardText = it },
            cleanup = {
                cleanups++
                service.delete(copy)
            },
            schedule = { _, _ -> scheduled = true },
        )

        assertEquals(ReaderShareOutcome.COPIED, outcome)
        assertEquals(packageText, clipboardText)
        assertEquals(1, cleanups)
        assertFalse(copy.directory.exists())
        assertFalse(scheduled)
    }

    @Test
    fun oversizedVerifiedPackageCopiesOnlySafeSummaryAndCleansImmediately() {
        val service = ReaderShareService(context.cacheDir)
        val packageText = validPackage(ciphertextLength = 300_000)
        assertTrue(packageText.toByteArray(Charsets.UTF_8).size > READER_M4_MAX_SHARE_CLIPBOARD_BYTES)
        val copy = service.copyText(packageText, "Reader-backup.json", "json")
        var clipboardText: String? = null
        var cleanups = 0

        val outcome = ReaderShareLauncher.shareOrCleanup(
            context,
            copy,
            launch = { throw ActivityNotFoundException("missing chooser") },
            clipboard = { clipboardText = it },
            cleanup = {
                cleanups++
                service.delete(copy)
            },
        )

        assertEquals(ReaderShareOutcome.COPIED_SUMMARY, outcome)
        assertEquals(READER_M4_SHARE_CLIPBOARD_SUMMARY, clipboardText)
        assertFalse(clipboardText.orEmpty().contains(".db", ignoreCase = true))
        assertFalse(clipboardText.orEmpty().contains("sha", ignoreCase = true))
        assertFalse(clipboardText.orEmpty().contains("/"))
        assertEquals(1, cleanups)
        assertFalse(copy.directory.exists())
    }

    @Test
    fun failedChooserNeverCopiesUnverifiedOrNonJsonCopies() {
        val service = ReaderShareService(context.cacheDir)
        var clipboardCalls = 0
        var cleanups = 0

        val invalidJson = service.copyText("not-a-package", "Reader-backup.json", "json")
        assertEquals(
            ReaderShareOutcome.COPY_FAILED,
            ReaderShareLauncher.shareOrCleanup(
                context,
                invalidJson,
                launch = { throw ActivityNotFoundException("missing chooser") },
                clipboard = { clipboardCalls++ },
                cleanup = {
                    cleanups++
                    service.delete(invalidJson)
                },
            ),
        )

        val nonJson = service.copyText(validPackage(), "Reader-backup.txt", "txt")
        assertEquals(
            ReaderShareOutcome.COPY_FAILED,
            ReaderShareLauncher.shareOrCleanup(
                context,
                nonJson,
                launch = { throw ActivityNotFoundException("missing chooser") },
                clipboard = { clipboardCalls++ },
                cleanup = {
                    cleanups++
                    service.delete(nonJson)
                },
            ),
        )

        assertEquals(0, clipboardCalls)
        assertEquals(2, cleanups)
        assertFalse(invalidJson.directory.exists())
        assertFalse(nonJson.directory.exists())
    }

    @Test
    fun clipboardFailureReturnsCopyFailedAndStillCleansImmediately() {
        val service = ReaderShareService(context.cacheDir)
        val copy = service.copyText(validPackage(), "Reader-backup.json", "json")
        var cleanups = 0

        val outcome = ReaderShareLauncher.shareOrCleanup(
            context,
            copy,
            launch = { throw SecurityException("chooser denied") },
            clipboard = { throw SecurityException("clipboard denied") },
            cleanup = {
                cleanups++
                service.delete(copy)
            },
        )

        assertEquals(ReaderShareOutcome.COPY_FAILED, outcome)
        assertEquals(1, cleanups)
        assertFalse(copy.directory.exists())
    }

    @Test
    fun successfulChooserSchedulesRetentionWithoutCopyingOrImmediateCleanup() {
        val service = ReaderShareService(context.cacheDir)
        val copy = service.copyText(validPackage(), "Reader-backup.json", "json")
        var cleanups = 0
        var clipboardCalls = 0
        var scheduledDelay = -1L
        var scheduledCleanup: (() -> Unit)? = null

        val outcome = ReaderShareLauncher.shareOrCleanup(
            context,
            copy,
            launch = {},
            clipboard = { clipboardCalls++ },
            cleanup = {
                cleanups++
                service.delete(copy)
            },
            schedule = { delayMillis, cleanup ->
                scheduledDelay = delayMillis
                scheduledCleanup = cleanup
            },
        )

        assertEquals(ReaderShareOutcome.SHARED, outcome)
        assertEquals(0, clipboardCalls)
        assertEquals(0, cleanups)
        assertTrue(copy.file.isFile)
        assertEquals(READER_M4_SHARE_RETENTION_MILLIS, scheduledDelay)
        checkNotNull(scheduledCleanup).invoke()
        assertEquals(1, cleanups)
        assertFalse(copy.directory.exists())
    }

    private fun validPackage(ciphertextLength: Int = 24): String = """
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
            "ciphertextBase64": "${"C".repeat(ciphertextLength)}"
          }
        }
    """.trimIndent()

    private fun assertInsideShareRoot(file: File) {
        val shareRoot = File(context.cacheDir, "reader-m4/share").canonicalPath + File.separator
        assertTrue(file.canonicalPath.startsWith(shareRoot))
    }
}
