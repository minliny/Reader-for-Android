package io.reader.rebuild.core

import com.reader.core.ReaderCoreRuntime
import com.reader.core.protocol.M2HostHttpResponse
import com.reader.core.protocol.M2HttpExecuteCompleteParams
import com.reader.core.protocol.ReaderHostCapability
import com.reader.core.protocol.ReaderM2
import com.reader.core.protocol.ReaderProtocolJson
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction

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

internal fun interface RawHttpCompletionAdapter {
    fun send(binding: ReaderCoreRuntime, replyId: Long, completion: RawHttpCompletion)
}

/** Temporary pre-JNI adapter decoding raw HTTP bytes until Core exposes `completeHostRequestBytes`. */
internal object DefaultRawHttpCompletionAdapter : RawHttpCompletionAdapter {
    fun encodeCommand(replyId: Long, completion: RawHttpCompletion): String {
        val (decoded, charsetName) = decodeHttpText(
            completion.bodyBytes,
            completion.contentType,
            completion.requestCharset,
        )
        val metadata = ReaderProtocolJson.decodeFromString<M2HostHttpResponse>(completion.metadataJson)
        val response = metadata.copy(body = decoded, charsetHint = charsetName)
        return ReaderM2.hostCompleteHttpExecute.encode(
            replyId,
            M2HttpExecuteCompleteParams(completion.operationId, response),
        )
    }

    override fun send(binding: ReaderCoreRuntime, replyId: Long, completion: RawHttpCompletion) {
        binding.send(encodeCommand(replyId, completion))
    }
}

internal fun decodeHttpText(
    bytes: ByteArray,
    contentType: String?,
    requestCharset: String?,
): Pair<String, String> {
    val headerCharset = extractHeaderCharset(contentType)
    val hintCharset = charsetForLabel(requestCharset)
    val primary = headerCharset ?: hintCharset ?: Charsets.UTF_8
    if (bytes.isEmpty()) return "" to primary.name()
    bomEncoding(bytes)?.let { (charset, skip) ->
        return decodeWithAction(bytes, skip, charset, CodingErrorAction.REPLACE) to charset.name()
    }
    val candidates = buildList {
        headerCharset?.let(::add)
        hintCharset?.let(::add)
        add(Charsets.UTF_8)
        charsetForLabel("GBK")?.let(::add)
    }.distinct()
    for (candidate in candidates) {
        val strict = runCatching {
            decodeWithAction(bytes, 0, candidate, CodingErrorAction.REPORT)
        }.getOrNull()
        if (strict != null) return strict to candidate.name()
    }
    return decodeWithAction(bytes, 0, primary, CodingErrorAction.REPLACE) to primary.name()
}

private fun bomEncoding(bytes: ByteArray): Pair<Charset, Int>? = when {
    bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte() ->
        Charsets.UTF_8 to 3
    bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte() ->
        Charsets.UTF_16BE to 2
    bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte() ->
        Charsets.UTF_16LE to 2
    else -> null
}

private fun extractHeaderCharset(contentType: String?): Charset? {
    val params = contentType?.substringAfter(';', "")?.takeIf { it.isNotEmpty() } ?: return null
    for (part in params.split(';')) {
        val key = part.substringBefore('=').trim()
        if (key.equals("charset", ignoreCase = true)) {
            val raw = part.substringAfter('=', "").trim().trim('"', '\'')
            return charsetForLabel(raw)
        }
    }
    return null
}

private fun charsetForLabel(label: String?): Charset? {
    val trimmed = label?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val normalized = if (trimmed.equals("gb2312", ignoreCase = true)) "GBK" else trimmed
    return runCatching { Charset.forName(normalized) }.getOrNull()
}

private fun decodeWithAction(
    bytes: ByteArray,
    offset: Int,
    charset: Charset,
    action: CodingErrorAction,
): String {
    val decoder = charset.newDecoder()
        .onMalformedInput(action)
        .onUnmappableCharacter(action)
    return decoder.decode(ByteBuffer.wrap(bytes, offset, bytes.size - offset)).toString()
}
