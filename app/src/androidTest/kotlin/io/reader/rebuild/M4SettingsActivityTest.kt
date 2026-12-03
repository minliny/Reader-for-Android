package io.reader.rebuild

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.system.Os
import android.system.OsConstants
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import io.reader.rebuild.features.settings.ReaderShareLauncher
import io.reader.rebuild.features.settings.ReaderShareOutcome
import io.reader.rebuild.features.settings.ReaderShareService
import io.reader.rebuild.features.shell.ReaderActivity
import java.io.File
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class M4SettingsActivityTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val context = runner.targetContext
    private val app = context.applicationContext as Application
    private val device = UiDevice.getInstance(runner)

    @Test(timeout = 300_000)
    fun exportBackupThenOpenAndCloseSystemShareChooser(): Unit = runBlocking {
        assertEquals("io.reader.minliny.rebuild.android.dev", context.packageName)
        assertEquals(16_384L, Os.sysconf(OsConstants._SC_PAGESIZE))

        val ui = M3ActivityUi(runner)
        val backupDirectory = File(context.cacheDir, "reader-m4/backup")
        val shareDirectory = File(context.cacheDir, "reader-m4/share")
        val backupBefore = filesWithSuffix(backupDirectory, ".reader.library.package")
            .mapTo(mutableSetOf()) { it.absolutePath }
        val shareBefore = sharedJsonFiles(shareDirectory)
            .mapTo(mutableSetOf()) { it.absolutePath }
        var step = "launch"
        var completed = false
        var chooser: ChooserObservation? = null
        var activity: ReaderActivity? = null

        try {
            activity = runner.startActivitySync(
                Intent(app, ReaderActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            ) as ReaderActivity
            ui.waitForText("设置", 60_000)
            step = "open-settings"
            ui.clickText("设置")
            ui.waitForText("本地备份与恢复", 30_000)

            step = "enter-password"
            val password = "M4-${UUID.randomUUID()}"
            ui.clickText("备份口令（仅本次操作使用）")
            ui.setText(password)
            ui.pressBack()
            ui.swipeUp()
            delay(1_500)

            step = "export"
            ui.waitForText("导出备份", 20_000)
            ui.clickText("导出备份")
            ui.waitForText("最近导出", 120_000)
            ui.waitForText("分享备份文件", 20_000)

            step = "verify-export"
            val packageFile = awaitNewestFile(
                directory = backupDirectory,
                suffix = ".reader.library.package",
                before = backupBefore,
                timeoutMillis = 20_000,
            )
            assertTrue("Export package is missing: $packageFile", packageFile.isFile)
            assertTrue("Export package is empty: $packageFile", packageFile.length() > 0)
            assertTrue(
                "Unexpected export package name: ${packageFile.name}",
                packageFile.name.matches(Regex("[0-9a-f]{64}\\.reader\\.library\\.package")),
            )
            verifyPackageJson(packageFile)

            step = "open-chooser"
            ui.clickText("分享备份文件")
            val observed = awaitChooser(60_000)
            chooser = observed
            println(
                "M4_ACTIVITY_CHOOSER package=${observed.packageName}" +
                    " activity=${observed.activityName.ifBlank { "unknown" }}" +
                    " resolver=${observed.resolverType}",
            )

            step = "close-chooser"
            ui.pressBack()
            awaitCondition("ReaderActivity did not resume after closing the chooser", 15_000) {
                device.currentPackageName == context.packageName
            }

            step = "verify-share-copy"
            val shareCopy = awaitNewestShareCopy(shareDirectory, shareBefore, 20_000)
            val shareFiles = filesUnder(shareCopy.parentFile ?: error("Share copy has no parent"))
            assertEquals("Share directory must contain one dedicated copy", 1, shareFiles.size)
            assertTrue("Share copy is empty: $shareCopy", shareCopy.isFile && shareCopy.length() > 0)
            assertEquals("json", shareCopy.extension.lowercase())
            assertTrue(
                "Unexpected share copy name: ${shareCopy.name}",
                shareCopy.name.matches(Regex("Reader-[0-9a-f]{12}\\.json")),
            )
            assertTrue(
                "Unexpected share directory: ${shareCopy.parentFile}",
                shareCopy.parentFile?.name?.startsWith("share-") == true,
            )
            val sensitiveFiles = shareFiles.filter { SENSITIVE_SHARE_FILE.matches(it.name) }
            assertTrue(
                "Sensitive sidecars were exposed for sharing: $sensitiveFiles",
                sensitiveFiles.isEmpty(),
            )

            completed = true
            println(
                "M4_ACTIVITY_EXPORT_SHARE exportBytes=${packageFile.length()}" +
                    " shareCopy=true chooser=${observed.packageName}" +
                    " sensitiveFiles=${sensitiveFiles.size}",
            )
        } finally {
            if (!completed) {
                val hierarchy = runCatching { ui.dump() }
                    .getOrElse { "<hierarchy unavailable: ${it.message}>" }
                println("M4_SETTINGS_ACTIVITY_FAIL step=$step\n$hierarchy")
                runCatching {
                    val screenshot = runner.uiAutomation.takeScreenshot()
                    File(context.cacheDir, "m4-settings-activity-failure.png").outputStream().use {
                        check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
                    }
                }.onFailure { println("M4_SETTINGS_ACTIVITY_SCREENSHOT_FAILED $it") }
            }
            if (chooser != null && device.currentPackageName != context.packageName) {
                runCatching { device.pressBack() }
                delay(500)
            }
            activity?.let { current ->
                runCatching { runner.runOnMainSync { current.finish() } }
                    .onFailure { println("M4_SETTINGS_ACTIVITY_FINISH_FAILED $it") }
            }
        }
    }

    @Test(timeout = 120_000)
    fun chooserFailureCopiesVerifiedPackageToRealClipboardAndDeletesCopy() {
        assertEquals("io.reader.minliny.rebuild.android.dev", context.packageName)
        assertEquals(16_384L, Os.sysconf(OsConstants._SC_PAGESIZE))

        val service = ReaderShareService(context.cacheDir)
        val packageText = validPackage()
        val copy = service.copyText(packageText, "Reader-backup.json", "json")
        var activity: ReaderActivity? = null
        try {
            activity = runner.startActivitySync(
                Intent(app, ReaderActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            ) as ReaderActivity
            var cleanups = 0
            val outcome = ReaderShareLauncher.shareOrCleanup(
                context = context,
                copy = copy,
                schedule = { _, _ -> error("Fallback must not retain a copy") },
                cleanup = {
                    cleanups++
                    service.delete(copy)
                },
                launch = { throw ActivityNotFoundException("forced missing chooser") },
            )

            assertEquals(ReaderShareOutcome.COPIED, outcome)
            assertEquals(1, cleanups)
            assertTrue(!copy.directory.exists())
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val copied = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
            assertEquals(packageText, copied)
            println(
                "M4_ACTIVITY_SHARE_FALLBACK outcome=${outcome.name}" +
                    " bytes=${packageText.toByteArray(Charsets.UTF_8).size}" +
                    " cleanup=${cleanups} clipboardExact=true",
            )
        } finally {
            if (copy.directory.exists()) service.delete(copy)
            activity?.let { current ->
                runCatching { runner.runOnMainSync { current.finish() } }
            }
        }
    }

    private fun validPackage(): String = """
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
    """.trimIndent()

    private fun verifyPackageJson(packageFile: File) {
        val content = packageFile.readText(Charsets.UTF_8)
        assertTrue("Export package has no content: $packageFile", content.isNotEmpty())
        val value = JSONObject(content)
        assertEquals("reader.library.package", value.optString("format"))
        assertEquals(2, value.optInt("formatVersion"))
        val header = value.optJSONObject("header") ?: error("Export package has no header")
        assertEquals(1, header.optInt("version"))
        assertTrue("Export package has no sealed block", value.has("sealed"))
    }

    private suspend fun awaitChooser(timeoutMillis: Long): ChooserObservation =
        withTimeout(timeoutMillis) {
            while (true) {
                val packageSeen = RESOLVER_PACKAGES.any { candidate ->
                    device.hasObject(By.pkg(candidate))
                }
                val titleSeen = device.hasObject(By.text("分享"))
                if (packageSeen || titleSeen) {
                    val packageName = device.currentPackageName.orEmpty().ifBlank { "unknown" }
                    val activityName = device.currentActivityName.orEmpty()
                    return@withTimeout ChooserObservation(
                        packageName = packageName,
                        activityName = activityName,
                        resolverType = resolverType(packageName, activityName, titleSeen),
                    )
                }
                delay(100)
            }
            error("Unreachable")
        }

    private suspend fun awaitNewestFile(
        directory: File,
        suffix: String,
        before: Set<String>,
        timeoutMillis: Long,
    ): File = withTimeout(timeoutMillis) {
        while (true) {
            val files = filesWithSuffix(directory, suffix)
            val fresh = files.filterNot { it.absolutePath in before }
            val newest = (fresh.ifEmpty { files }).maxByOrNull { it.lastModified() }
            if (newest != null) return@withTimeout newest
            delay(100)
        }
        error("Unreachable")
    }

    private suspend fun awaitNewestShareCopy(
        directory: File,
        before: Set<String>,
        timeoutMillis: Long,
    ): File = withTimeout(timeoutMillis) {
        while (true) {
            val files = sharedJsonFiles(directory)
            val fresh = files.filterNot { it.absolutePath in before }
            val newest = (fresh.ifEmpty { files }).maxByOrNull { it.lastModified() }
            if (newest != null) return@withTimeout newest
            delay(100)
        }
        error("Unreachable")
    }

    private suspend fun awaitCondition(
        message: String,
        timeoutMillis: Long,
        condition: () -> Boolean,
    ) {
        val satisfied = runCatching {
            withTimeout(timeoutMillis) {
                while (!condition()) delay(100)
            }
        }.isSuccess
        check(satisfied) { message }
    }

    private fun filesWithSuffix(directory: File, suffix: String): List<File> =
        directory.listFiles().orEmpty()
            .filter { it.isFile && it.name.endsWith(suffix) }

    private fun sharedJsonFiles(root: File): List<File> =
        filesUnder(root).filter {
            it.extension.equals("json", ignoreCase = true) &&
                it.parentFile?.name?.startsWith("share-") == true
        }

    private fun filesUnder(root: File): List<File> =
        if (root.isDirectory) root.walkTopDown().filter { it.isFile }.toList() else emptyList()

    private fun resolverType(packageName: String, activityName: String, titleMatched: Boolean): String =
        when {
            activityName.contains("ChooserActivity") -> "ChooserActivity"
            activityName.contains("ResolverActivity") -> "ResolverActivity"
            packageName == "com.android.intentresolver" -> "AndroidIntentResolver"
            packageName == "com.google.android.intentresolver" -> "GoogleIntentResolver"
            packageName == "com.android.internal.app" -> "InternalResolver"
            titleMatched -> "TitleMatchedChooser"
            else -> "UnknownResolver"
        }

    private data class ChooserObservation(
        val packageName: String,
        val activityName: String,
        val resolverType: String,
    )

    private companion object {
        val RESOLVER_PACKAGES = listOf(
            "com.android.intentresolver",
            "com.google.android.intentresolver",
            "com.android.internal.app",
        )
        val SENSITIVE_SHARE_FILE = Regex(
            "(?i).*(\\.sqlite3?|\\.db|\\.db-wal|\\.db-shm|-wal|-shm|\\.journal)$",
        )
    }
}
