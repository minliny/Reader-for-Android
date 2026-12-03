package io.reader.rebuild.features.settings

import io.reader.rebuild.core.CoreRejected
import org.json.JSONObject

internal fun m4FailureWithContext(error: Exception): Exception =
    if (error is CoreRejected) IllegalStateException(m4CoreFailureContext(error), error) else error

internal fun m4CoreFailureContext(error: CoreRejected): String {
    val details = runCatching {
        JSONObject(error.rawEvent ?: "").getJSONObject("error").optJSONObject("details")
    }.getOrNull()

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

private fun String.oneLine(): String =
    trim().replace('\n', ' ').replace('\r', ' ').take(256)
