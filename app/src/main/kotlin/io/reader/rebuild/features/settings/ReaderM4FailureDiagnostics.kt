package io.reader.rebuild.features.settings

import io.reader.rebuild.core.CoreRejected
import org.json.JSONObject

internal const val READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED =
    "SOURCE_GROUPS_UNSUPPORTED_BY_EXACT_LIBRARY47"
internal const val READER_M4_PHYSICAL_BACKUP_INVALID = "physicalBackupInvalid"

internal fun m4FailureWithContext(error: Exception): Exception =
    if (error is CoreRejected) IllegalStateException(m4CoreFailureContext(error), error) else error

internal fun m4CoreFailureContext(error: CoreRejected): String {
    val details = m4CoreDetails(error)

    fun text(key: String, fallback: String? = null): String? =
        details?.optString(key)?.takeIf { it.isNotBlank() } ?: fallback?.takeIf { it.isNotBlank() }

    val context = listOfNotNull(
        "code=${error.detail.code.wireValue}",
        "message=${error.detail.message.oneLine()}",
        text("reason", error.detail.details?.reason)?.let { "reason=${it.oneLine()}" },
        text("storageReason")?.let { "storageReason=${it.oneLine()}" },
        text("category")?.let { "category=${it.oneLine()}" },
        details?.takeIf { it.has("reconcileRequired") }
            ?.let { "reconcileRequired=${it.optBoolean("reconcileRequired")}" },
    )
    return "CORE_REJECTED ${context.joinToString(" ")}"
}

internal fun m4IsExact47SourceGroupRejection(error: Throwable): Boolean =
    generateSequence(error) { it.cause }
        .filterIsInstance<CoreRejected>()
        .any { m4CoreStorageReason(it) == READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED }

internal fun m4PhysicalBackupAllowsPortableFallback(error: CoreRejected): Boolean =
    error.detail.code == com.reader.core.protocol.ReaderErrorCode.INVALID_PARAMS &&
        m4CoreReason(error) == READER_M4_PHYSICAL_BACKUP_INVALID

private fun m4CoreStorageReason(error: CoreRejected): String? =
    m4CoreDetails(error)?.optString("storageReason")?.takeIf { it.isNotBlank() }
        ?: m4CoreReason(error)

private fun m4CoreReason(error: CoreRejected): String? =
    m4CoreDetails(error)?.optString("reason")?.takeIf { it.isNotBlank() }
        ?: error.detail.details?.reason?.takeIf { it.isNotBlank() }

private fun m4CoreDetails(error: CoreRejected): JSONObject? = runCatching {
    JSONObject(error.rawEvent ?: "").getJSONObject("error").optJSONObject("details")
}.getOrNull()

private fun String.oneLine(): String =
    trim().replace('\n', ' ').replace('\r', ' ').take(256)
