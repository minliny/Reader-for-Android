package io.reader.rebuild.host.network

import com.reader.core.protocol.M2HostHttpCookie
import com.reader.core.protocol.M2HostHttpRedirect
import com.reader.core.protocol.M2HostHttpRequest
import com.reader.core.protocol.M2HostHttpResponse
import com.reader.core.protocol.M2HostHttpSession
import com.reader.core.protocol.ReaderProtocolJson
import io.reader.rebuild.core.RawHttpCompletion
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.time.Instant
import java.util.Base64
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Cookie
import okhttp3.Headers
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody

internal const val HTTP_BYTES = 8L * 1024 * 1024
private val redirectsWithLocation = setOf(300, 301, 302, 303, 307, 308)
private val credentialHeaders = listOf("Authorization", "Cookie", "Proxy-Authorization")

internal fun isExplicitNonDocumentMediaType(contentType: String?): Boolean {
    if (contentType == null) return false
    val mediaType = contentType.substringBefore(';').trim().lowercase()
    return mediaType.startsWith("image/") ||
        mediaType.startsWith("audio/") ||
        mediaType.startsWith("video/") ||
        mediaType.startsWith("font/") ||
        mediaType == "application/pdf" ||
        mediaType == "application/zip" ||
        mediaType == "application/gzip"
}

internal fun isBinaryContentType(contentType: String?): Boolean =
    isExplicitNonDocumentMediaType(contentType) ||
        contentType?.substringBefore(';')?.trim()?.lowercase() == "application/octet-stream"

internal fun decodeDocumentText(bodyBytes: ByteArray, contentType: String?): String {
    if (isExplicitNonDocumentMediaType(contentType)) {
        throw NetworkHostFailure.invalid("Document response has binary Content-Type")
    }
    if (bodyBytes.isEmpty()) {
        throw NetworkHostFailure.invalid("Document response body is empty")
    }
    val offset = if (
        bodyBytes.size >= 3 &&
        bodyBytes[0] == 0xEF.toByte() &&
        bodyBytes[1] == 0xBB.toByte() &&
        bodyBytes[2] == 0xBF.toByte()
    ) {
        3
    } else {
        0
    }
    if (offset >= bodyBytes.size) {
        throw NetworkHostFailure.invalid("Document response body is empty")
    }
    return try {
        Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bodyBytes, offset, bodyBytes.size - offset))
            .toString()
    } catch (_: CharacterCodingException) {
        throw NetworkHostFailure.invalid("Document response is not valid UTF-8")
    }
}

internal data class HttpRawResponse(
    val status: Long,
    val headers: JsonObject,
    val finalUrl: String,
    val requestCharset: String?,
    val contentType: String?,
    val bodyBytes: ByteArray,
    val responseAsset: Boolean,
    val session: M2HostHttpSession?,
    val redirects: List<M2HostHttpRedirect>,
    val cookies: List<M2HostHttpCookie>,
) {
    fun isBinaryOrAsset(): Boolean = responseAsset || (bodyBytes.isNotEmpty() && isBinaryContentType(contentType))

    /** Serializes Core `http_completion.rs` metadata without `body`, `bodyBase64`, or `bodyAsset`. */
    fun toMetadataJson(): String {
        val metadata = buildJsonObject {
            put("status", JsonPrimitive(status))
            put("headers", headers)
            put("finalUrl", JsonPrimitive(finalUrl))
            requestCharset?.takeIf { it.isNotBlank() }?.let { put("charsetHint", JsonPrimitive(it)) }
            session?.let { put("session", ReaderProtocolJson.encodeToJsonElement(M2HostHttpSession.serializer(), it)) }
            put("redirects", ReaderProtocolJson.encodeToJsonElement(ListSerializer(M2HostHttpRedirect.serializer()), redirects))
            put("cookies", ReaderProtocolJson.encodeToJsonElement(ListSerializer(M2HostHttpCookie.serializer()), cookies))
        }
        return ReaderProtocolJson.encodeToString(JsonObject.serializer(), metadata)
    }

    fun toRawCompletion(operationId: Long): RawHttpCompletion =
        RawHttpCompletion(operationId, toMetadataJson(), bodyBytes, contentType, requestCharset)

    fun toBinaryHttpResponse(): M2HostHttpResponse = M2HostHttpResponse(
        body = "",
        status = status,
        headers = headers,
        finalUrl = finalUrl,
        charsetHint = Charsets.UTF_8.name(),
        bodyBase64 = if (bodyBytes.isEmpty()) null else Base64.getEncoder().encodeToString(bodyBytes),
        session = session,
        redirects = redirects,
        cookies = cookies,
    )

    fun toDocumentHttpResponse(): M2HostHttpResponse = M2HostHttpResponse(
        body = decodeDocumentText(bodyBytes, contentType),
        status = status,
        headers = headers,
        finalUrl = finalUrl,
        charsetHint = Charsets.UTF_8.name(),
        bodyBase64 = null,
        session = session,
        redirects = redirects,
        cookies = cookies,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is HttpRawResponse) return false
        return status == other.status &&
            headers == other.headers &&
            finalUrl == other.finalUrl &&
            requestCharset == other.requestCharset &&
            contentType == other.contentType &&
            bodyBytes.contentEquals(other.bodyBytes) &&
            responseAsset == other.responseAsset &&
            session == other.session &&
            redirects == other.redirects &&
            cookies == other.cookies
    }

    override fun hashCode(): Int {
        var result = status.hashCode()
        result = 31 * result + headers.hashCode()
        result = 31 * result + finalUrl.hashCode()
        result = 31 * result + (requestCharset?.hashCode() ?: 0)
        result = 31 * result + (contentType?.hashCode() ?: 0)
        result = 31 * result + bodyBytes.contentHashCode()
        result = 31 * result + responseAsset.hashCode()
        result = 31 * result + (session?.hashCode() ?: 0)
        result = 31 * result + redirects.hashCode()
        result = 31 * result + cookies.hashCode()
        return result
    }
}

internal class OkHttpNetwork {
    private val client = OkHttpClient.Builder()
        .followRedirects(false).followSslRedirects(false).retryOnConnectionFailure(false).build()

    fun close() {
        client.dispatcher.cancelAll()
        client.dispatcher.executorService.shutdown()
        client.connectionPool.evictAll()
    }
    private data class NextHop<T>(val response: T? = null, val target: HttpUrl? = null, val next: Request? = null,
        val redirect: M2HostHttpRedirect? = null)

    suspend fun fetchRaw(model: M2HostHttpRequest, jar: PersistentCookieJar?): HttpRawResponse =
        executeWithRetry(
            model,
            jar,
            shouldRetryResult = { raw -> NetworkHostFailure.http(raw.status.toInt()).retryable },
        ) { response, redirectTrace, cookies ->
            val data = response.body.readBounded(HTTP_BYTES)
            HttpRawResponse(
                status = response.code.toLong(),
                headers = response.headers.wire(),
                finalUrl = response.request.url.toString(),
                requestCharset = model.charset,
                contentType = response.header("Content-Type"),
                bodyBytes = data,
                responseAsset = model.responseAsset == true,
                session = model.session,
                redirects = redirectTrace,
                cookies = cookies.map(::wireCookie),
            )
        }

    suspend fun <T : Any> capture(model: M2HostHttpRequest, jar: PersistentCookieJar?,
        receive: (Response, List<M2HostHttpRedirect>, List<Cookie>) -> T): T =
        executeWithRetry(model, jar, receive = receive)

    private suspend fun <T : Any> executeWithRetry(
        model: M2HostHttpRequest,
        jar: PersistentCookieJar?,
        shouldRetryResult: (T) -> Boolean = { false },
        receive: (Response, List<M2HostHttpRedirect>, List<Cookie>) -> T,
    ): T {
        val request = request(model)
        val attempts = (model.retry?.maxAttempts ?: 1).coerceIn(1, 8).toInt()
        val backoffMs = (model.retry?.backoffMillis ?: 0).coerceIn(0, 60_000)
        return try {
            withTimeout(timeoutMillis(model.timeoutMs)) {
                var lastFailure: NetworkHostFailure? = null
                repeat(attempts) { attempt ->
                    val isLast = attempt + 1 == attempts
                    try {
                        val result = exchange(request, jar, model.followRedirects ?: true,
                            (model.maxRedirects ?: 10).coerceIn(0, 20).toInt(), model.timeoutMs, map = receive)
                        if (isLast || !shouldRetryResult(result)) return@withTimeout result
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        val failure = NetworkHostFailure.classified(error)
                        if (!failure.retryable || isLast) throw failure
                        lastFailure = failure
                    }
                    delay(backoffMs)
                }
                throw checkNotNull(lastFailure)
            }
        } catch (timeout: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            throw NetworkHostFailure.classified(timeout)
        }
    }

    suspend fun <T : Any> exchange(
        initial: Request,
        jar: PersistentCookieJar?,
        follow: Boolean = true,
        redirectLimit: Int = 10,
        requestedTimeout: Long?,
        discard: (T) -> Unit = {},
        map: (Response, List<M2HostHttpRedirect>, List<Cookie>) -> T,
    ): T {
        var current = initial
        var allowCredentials = true
        val trace = mutableListOf<M2HostHttpRedirect>()
        val observedCookies = mutableListOf<Cookie>()
        while (true) {
            val cookiesAllowed = allowCredentials
            val request = if (cookiesAllowed && jar != null && current.header("Cookie") == null) {
                val header = jar.loadForRequest(current.url).joinToString("; ") { "${it.name}=${it.value}" }
                if (header.isEmpty()) current else current.newBuilder().header("Cookie", header).build()
            } else current
            val call = client.newCall(request)
            call.timeout().timeout(timeoutMillis(requestedTimeout), TimeUnit.MILLISECONDS)
            val outcome = call.runMapped(discard = { hop: NextHop<T> -> hop.response?.let(discard) }) { response ->
                val set = Cookie.parseAll(request.url, response.headers)
                if (cookiesAllowed) {
                    jar?.saveFromResponse(request.url, set)
                    observedCookies.addAll(set)
                }
                val location = response.headers["Location"]
                val target = location?.let(request.url::resolve)
                if (!follow || response.code !in redirectsWithLocation || target == null) {
                    return@runMapped NextHop(response = map(response, trace.toList(), observedCookies.toList()))
                }
                if (trace.size >= redirectLimit) throw NetworkHostFailure.http(response.code)
                if (target.username.isNotEmpty() || target.password.isNotEmpty()) {
                    throw NetworkHostFailure.denied("Redirect destination contains credentials")
                }
                // Continue the original request, not the transport-generated cookie header.
                val next = current.newBuilder().url(target)
                if (!request.url.sameOrigin(target)) credentialHeaders.forEach(next::removeHeader)
                val rewrite = response.code == 303 && current.method != "HEAD" ||
                    response.code in 300..302 && current.method == "POST"
                if (rewrite) next.get().removeHeader("Content-Type").removeHeader("Content-Length")
                NextHop(target = target, next = next.build(), redirect = M2HostHttpRedirect(response.code.toLong(),
                    request.url.toString(), target.toString(), response.headers.wire()))
            }
            outcome.response?.let { return it }
            val target = checkNotNull(outcome.target)
            allowCredentials = allowCredentials && current.url.sameOrigin(target)
            trace.add(checkNotNull(outcome.redirect))
            current = checkNotNull(outcome.next)
        }
    }

    private fun request(model: M2HostHttpRequest): Request {
        val builder = Request.Builder().url(httpUrl(model.url))
        var explicitContentType: String? = null
        model.headers?.forEach { (name, value) ->
            val headerValue = value.headerValue()
            builder.header(name, headerValue)
            if (name.equals("Content-Type", ignoreCase = true)) explicitContentType = headerValue
        }
        val verb = (model.method ?: "GET").uppercase()
        val demandBody = verb in setOf("POST", "PUT", "PATCH", "PROPPATCH", "REPORT")
        val charset = model.charset ?: "UTF-8"
        val encoded = HttpRequestBody.encode(model.body, charset, HTTP_BYTES)
        val bodyBytes = when {
            encoded != null && encoded.contentType != null -> encoded.bytes
            encoded != null && (encoded.bytes.isNotEmpty() || demandBody) -> encoded.bytes
            demandBody -> ByteArray(0)
            else -> null
        }
        val requestBody = bodyBytes?.let { bytes ->
            val media = when {
                encoded?.contentType?.startsWith("multipart/form-data;") == true -> encoded.contentType
                else -> explicitContentType ?: encoded?.contentType ?: "text/plain; charset=$charset"
            }
            builder.header("Content-Type", media)
            bytes.toRequestBody(media.toMediaTypeOrNull())
        }
        return builder.method(verb, requestBody).build()
    }
}

internal fun timeoutMillis(timeout: Long?): Long = (timeout ?: 15_000).coerceIn(1, 120_000)

internal fun ResponseBody.readBounded(limit: Long): ByteArray {
    val bytes = ByteArrayOutputStream()
    forEachSegment(limit) { segment, size -> bytes.write(segment, 0, size) }
    return bytes.toByteArray()
}

internal fun ResponseBody.forEachSegment(limit: Long, consume: (ByteArray, Int) -> Unit): Long {
    if (contentLength() > limit) throw NetworkHostFailure.invalid("Response exceeds byte budget")
    return byteStream().use { source ->
        val segment = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val read = source.read(segment, 0, minOf(segment.size.toLong(), limit - total + 1).toInt())
            if (read < 0) break
            if (read > limit - total) throw NetworkHostFailure.invalid("Response exceeds byte budget")
            consume(segment, read)
            total += read
        }
        total
    }
}

private suspend fun <T> Call.runMapped(discard: (T) -> Unit, transform: (Response) -> T): T =
    suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation { cancel() }
        enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                continuation.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                val result = try {
                    response.use(transform)
                } catch (error: Exception) {
                    continuation.resumeWithException(error)
                    return
                }
                continuation.resume(result) { _, lost, _ -> discard(lost) }
            }
        })
    }

internal fun JsonElement.headerValue(): String = when (this) {
    is JsonPrimitive -> if (isString) content else throw NetworkHostFailure.invalid("Invalid HTTP header value")
    is JsonArray -> joinToString(", ") { it.headerValue() }
    else -> throw NetworkHostFailure.invalid("Invalid HTTP header value")
}

private fun Headers.wire(): JsonObject = JsonObject(toMultimap().mapValues { (_, values) ->
    if (values.size == 1) JsonPrimitive(values.single()) else JsonArray(values.map(::JsonPrimitive))
})

private fun wireCookie(cookie: Cookie) = M2HostHttpCookie(cookie.name, cookie.value, cookie.domain, cookie.path,
    cookie.expiresAt.takeIf { cookie.persistent }?.let { Instant.ofEpochMilli(it).toString() },
    cookie.httpOnly, cookie.secure, cookie.sameSite)
