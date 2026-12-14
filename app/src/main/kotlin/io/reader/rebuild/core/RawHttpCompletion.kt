package io.reader.rebuild.core

import com.reader.core.protocol.ReaderHostCapability

internal interface StructuredHostCapabilities : HostCapabilities {
    suspend fun replyStructured(capability: ReaderHostCapability, request: String, replyId: Long): CoreHostReply
}

internal data class RawHttpCompletion(
    val operationId: Long,
    val metadataJson: String,
    val bodyBytes: ByteArray,
    val contentType: String? = null,
    val requestCharset: String? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RawHttpCompletion) return false
        return operationId == other.operationId &&
            metadataJson == other.metadataJson &&
            bodyBytes.contentEquals(other.bodyBytes) &&
            contentType == other.contentType &&
            requestCharset == other.requestCharset
    }

    override fun hashCode(): Int {
        var result = operationId.hashCode()
        result = 31 * result + metadataJson.hashCode()
        result = 31 * result + bodyBytes.contentHashCode()
        result = 31 * result + (contentType?.hashCode() ?: 0)
        result = 31 * result + (requestCharset?.hashCode() ?: 0)
        return result
    }
}

internal sealed interface CoreHostReply {
    data class Json(val command: String) : CoreHostReply
    data class RawHttp(val completion: RawHttpCompletion) : CoreHostReply
}
