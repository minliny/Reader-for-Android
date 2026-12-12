package io.reader.rebuild.features.settings

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.core.content.FileProvider

internal const val READER_M4_MAX_SHARE_CLIPBOARD_BYTES = 256 * 1024
internal const val READER_M4_SHARE_CLIPBOARD_SUMMARY =
    "系统分享不可用：备份包超过剪贴板安全上限，仅复制安全摘要，未包含完整备份。"

internal enum class ReaderShareOutcome {
    SHARED,
    COPIED,
    COPIED_SUMMARY,
    COPY_FAILED,
}

internal object ReaderShareLauncher {
    fun intent(context: Context, copy: ReaderM4ShareCopy): Intent {
        val providerContext = context.applicationContext ?: context
        val uri = FileProvider.getUriForFile(
            providerContext,
            "${providerContext.packageName}.fileprovider",
            copy.file,
        )
        val send = Intent(Intent.ACTION_SEND).apply {
            type = copy.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(copy.file.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(send, "分享").apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun share(context: Context, copy: ReaderM4ShareCopy) {
        context.startActivity(intent(context, copy))
    }

    fun shareOrCleanup(
        context: Context,
        copy: ReaderM4ShareCopy,
        schedule: (Long, () -> Unit) -> Unit = { delayMillis, task ->
            Handler(Looper.getMainLooper()).postDelayed(task, delayMillis)
        },
        cleanup: () -> Unit,
        launch: () -> Unit = { share(context, copy) },
        clipboard: (String) -> Unit = { copyToClipboard(context, it) },
    ): ReaderShareOutcome {
        var cleaned = false

        fun cleanupOnce() {
            if (cleaned) return
            cleaned = true
            cleanup()
        }

        try {
            launch()
        } catch (_: Exception) {
            val packageText = verifiedPackageText(copy)
            if (packageText == null) {
                cleanupOnce()
                return ReaderShareOutcome.COPY_FAILED
            }
            val summaryOnly = packageText.byteLength > READER_M4_MAX_SHARE_CLIPBOARD_BYTES
            return try {
                clipboard(if (summaryOnly) READER_M4_SHARE_CLIPBOARD_SUMMARY else packageText.text)
                cleanupOnce()
                if (summaryOnly) ReaderShareOutcome.COPIED_SUMMARY else ReaderShareOutcome.COPIED
            } catch (_: Exception) {
                cleanupOnce()
                ReaderShareOutcome.COPY_FAILED
            }
        }
        schedule(READER_M4_SHARE_RETENTION_MILLIS) { cleanupOnce() }
        return ReaderShareOutcome.SHARED
    }

    private fun verifiedPackageText(copy: ReaderM4ShareCopy): PackageText? {
        if (!copy.file.isFile ||
            !copy.file.extension.equals("json", ignoreCase = true) ||
            copy.mimeType != "application/json") {
            return null
        }
        val byteLength = copy.file.length()
        if (byteLength !in 1..READER_M4_MAX_PACKAGE_BYTES.toLong()) return null
        return try {
            val content = ReaderM4Json.decodeUtf8(
                ReaderM4Files.readBounded(copy.file, READER_M4_MAX_PACKAGE_BYTES),
            )
            ReaderM4Json.validateV2(content)
            PackageText(content, byteLength)
        } catch (_: Exception) {
            null
        }
    }

    private fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: throw IllegalStateException("CLIPBOARD_UNAVAILABLE")
        clipboard.setPrimaryClip(ClipData.newPlainText("Reader 备份包", text))
    }

    private data class PackageText(val text: String, val byteLength: Long)
}
