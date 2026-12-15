package io.reader.rebuild

import com.reader.core.ReaderCoreRuntime
import com.reader.core.protocol.HostErrorCode
import com.reader.core.protocol.M2HostErrorCode
import com.reader.core.protocol.M2HostErrorPhase
import com.reader.core.protocol.M2ProtocolErrorDetails
import com.reader.core.protocol.M2HostHttpRequest
import com.reader.core.protocol.M2HostHttpRetryPolicy
import com.reader.core.protocol.M2HostHttpSession
import com.reader.core.protocol.M2HostMediaDownloadRequest
import com.reader.core.protocol.M2HttpExecuteSmokeParams
import com.reader.core.protocol.M2MediaDownloadSmokeParams
import com.reader.core.protocol.M3HostHttpRequest
import com.reader.core.protocol.M3MangaResourceTransferHostRequest
import com.reader.core.protocol.M3MangaTransferInput
import com.reader.core.protocol.M3MangaTransferInputMaxBytes
import com.reader.core.protocol.ReaderErrorCode
import com.reader.core.protocol.ReaderFreshStorageFormat
import com.reader.core.protocol.ReaderHostCapability
import com.reader.core.protocol.ReaderM2
import com.reader.core.protocol.ReaderProtocolJson
import com.reader.core.protocol.ReaderRuntimeConfig
import io.reader.rebuild.core.CoreHostReply
import io.reader.rebuild.core.CoreMangaAssets
import io.reader.rebuild.core.CoreRuntimeActor
import io.reader.rebuild.core.HostCapabilityRouter
import io.reader.rebuild.core.RawHttpCompletion
import io.reader.rebuild.core.RequestIdentity
import io.reader.rebuild.core.StructuredHostCapabilities
import io.reader.rebuild.features.reading.OnlineReadingCoordinator
import io.reader.rebuild.features.source.SourceManagementCoordinator
import io.reader.rebuild.host.network.HTTP_BYTES
import io.reader.rebuild.host.network.HttpRawResponse
import io.reader.rebuild.host.network.HttpRequestBody
import io.reader.rebuild.host.network.NetworkAndWebHost
import io.reader.rebuild.host.network.NetworkHostFailure
import io.reader.rebuild.host.system.SystemSurfaceHost
import java.io.File
import java.util.Base64
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test

class Wave3AHttpClientTest {
    @Test fun n01StatusBodiesAndBinaryRejectionContracts() = runBlocking {
        val home = m2Temp()
        M2Loopback().use { fixture ->
            val (library, network) = openM2(home)
            try {
                val core = library.core
                val notFound = core.http(M2HostHttpRequest(url = fixture.origin + "/host/status/404"))
                check(notFound.status == 404L && notFound.body == "missing resource")

                val unavailable = core.http(M2HostHttpRequest(url = fixture.origin + "/host/503"))
                check(unavailable.status == 503L && unavailable.body == "controlled unavailable")

                checkFetchRejected(network, fixture.origin + "/host/status/404", 404, responseAsset = true)
                checkFetchRejected(network, fixture.origin + "/host/503", 503)

                val emptyAsset = HttpRawResponse(
                    status = 200L,
                    headers = JsonObject(emptyMap()),
                    finalUrl = fixture.origin + "/host/binary-png",
                    requestCharset = null,
                    contentType = "image/png",
                    bodyBytes = ByteArray(0),
                    responseAsset = true,
                    session = null,
                    redirects = emptyList(),
                    cookies = emptyList(),
                ).toBinaryHttpResponse()
                check(emptyAsset.body == "" && emptyAsset.bodyBase64 == null)

                val oversized503 = expectCoreFailure {
                    core.http(M2HostHttpRequest(url = fixture.origin + "/host/503-oversized"))
                }
                check(oversized503.detail.details?.host?.diagnostics?.code == HostErrorCode.INVALID_RESPONSE)

                val sources = SourceManagementCoordinator(core, network)
                val alpha = fixture.source("alpha")
                sources.importFixture(alpha)
                val online = OnlineReadingCoordinator(core)
                online.detail(alpha.detail())
                val toc = online.refreshDirectory(alpha.directory())
                fixture.status(alpha.path + "/chapter/1", 503)
                val source503 = expectCoreFailure { online.open(toc, 0) }
                val sourceDetails = ReaderProtocolJson.decodeFromJsonElement(
                    M2ProtocolErrorDetails.serializer(),
                    ReaderProtocolJson.parseToJsonElement(requireNotNull(source503.rawEvent))
                        .jsonObject["error"]!!.jsonObject["details"]!!,
                )
                check(sourceDetails.category == "SOURCE_HTTP_FAILED") { sourceDetails.toString() }
                check(sourceDetails.httpStatus == 503L) { sourceDetails.toString() }

                val media503 = expectCoreFailure {
                    core.call(
                        ReaderM2.runtimeHostSmokeMediaDownload,
                        M2MediaDownloadSmokeParams(params = M2HostMediaDownloadRequest(url = fixture.origin + "/host/503")),
                    )
                }
                check(media503.detail.details?.host?.diagnostics?.code == HostErrorCode.HTTP_ERROR)
                check(media503.detail.details?.host?.diagnostics?.details?.get("status") == JsonPrimitive(503))

                ReaderCoreRuntime(ReaderProtocolJson.encodeToString(ReaderRuntimeConfig(
                    dataDirectory = File(home, "manga-check").apply { mkdirs() }.canonicalPath,
                    freshStorageFormat = ReaderFreshStorageFormat.LIBRARY50,
                ))).use { rawRuntime ->
                    val mangaWire = ReaderProtocolJson.encodeToString(
                        M3MangaResourceTransferHostRequest.serializer(),
                        M3MangaResourceTransferHostRequest(
                            protocolVersion = 1L,
                            requestId = 99L,
                            operationId = 101L,
                            params = M3MangaTransferInput(
                                inspectGraphics = false,
                                transferId = "tx-503",
                                resourceRef = "page-1",
                                request = M3HostHttpRequest(url = fixture.origin + "/host/503"),
                                maxBytes = M3MangaTransferInputMaxBytes.V8388608,
                            ),
                        ),
                    )
                    val assets = CoreMangaAssets(rawRuntime, RequestIdentity(UUID.randomUUID(), 99L), 101L)
                    val reply = network.replyWithAssets(ReaderHostCapability.MANGA_RESOURCE_TRANSFER, mangaWire, 102L, assets)
                    val envelope = ReaderProtocolJson.parseToJsonElement(reply).jsonObject
                    check(envelope["method"]?.jsonPrimitive?.content == "host.error") { reply }
                    val diagnostics = envelope["params"]!!.jsonObject["diagnostics"]!!.jsonObject
                    check(diagnostics["code"]?.jsonPrimitive?.content == "HTTP_ERROR")
                    check(diagnostics["details"]!!.jsonObject["status"]?.jsonPrimitive?.content == "503")
                }
            } finally {
                closeM2(library, network)
                home.deleteRecursively()
            }
        }
    }

    @Test fun n02RawCompletionMetadataAndBinaryBypass() = runBlocking {
        val home = m2Temp()
        M2Loopback().use { fixture ->
            val network = NetworkAndWebHost(File(home, "network"), FixtureWebEvaluator)
            val oversizedPath = "/host/oversized-meta-trigger"
            val captured = CopyOnWriteArrayList<RawHttpCompletion>()
            val hostRouter = HostCapabilityRouter(SystemSurfaceHost(), network)
            val wrappedHost = object : StructuredHostCapabilities by hostRouter {
                override suspend fun replyStructured(
                    capability: ReaderHostCapability,
                    request: String,
                    replyId: Long,
                ): CoreHostReply {
                    val reply = hostRouter.replyStructured(capability, request, replyId)
                    if (capability == ReaderHostCapability.HTTP_EXECUTE && reply is CoreHostReply.RawHttp) {
                        val finalReply = if (request.contains(oversizedPath)) {
                            val hugeMetadata = buildJsonObject {
                                put("status", JsonPrimitive(200))
                                put("headers", JsonObject(emptyMap()))
                                put("finalUrl", JsonPrimitive(fixture.origin + oversizedPath))
                                put("extra", JsonPrimitive("x".repeat(16 * 1024 * 1024 + 128)))
                            }.toString()
                            CoreHostReply.RawHttp(
                                reply.completion.copy(metadataJson = hugeMetadata, bodyBytes = ByteArray(0)),
                            )
                        } else {
                            reply
                        }
                        captured.add(finalReply.completion)
                        return finalReply
                    }
                    return reply
                }
            }
            val dbDir = File(home, "library").apply { mkdirs() }
            val core = CoreRuntimeActor.open(
                ReaderRuntimeConfig(dataDirectory = dbDir.canonicalPath, freshStorageFormat = ReaderFreshStorageFormat.LIBRARY50),
                wrappedHost,
            ) { throw it }
            try {
                val gbkBytes = byteArrayOf(0xD6.toByte(), 0xD0.toByte(), 0xCE.toByte(), 0xC4.toByte())
                fixture.enqueue("/host/gbk-raw", 200, gbkBytes, "text/plain")
                val gbkReply = core.http(
                    M2HostHttpRequest(
                        url = fixture.origin + "/host/gbk-raw",
                        charset = "GBK",
                        session = M2HostHttpSession("session-gbk"),
                    ),
                )
                check(gbkReply.body == "中文" && gbkReply.charsetHint.equals("GBK", ignoreCase = true))
                check(captured.size == 1)
                val rawGbk = captured.single()
                check(rawGbk.bodyBytes.contentEquals(gbkBytes))
                val meta = ReaderProtocolJson.parseToJsonElement(rawGbk.metadataJson).jsonObject
                check("body" !in meta && "bodyBase64" !in meta && "bodyAsset" !in meta)
                check(meta["status"]?.jsonPrimitive?.content == "200")
                check(meta["charsetHint"]?.jsonPrimitive?.content == "GBK")
                check(meta["finalUrl"]?.jsonPrimitive?.content == fixture.origin + "/host/gbk-raw")
                check(meta["session"]?.jsonObject?.get("id")?.jsonPrimitive?.content == "session-gbk")
                check("headers" in meta && "redirects" in meta && "cookies" in meta)

                fixture.enqueue("/host/gbk-header", 200, gbkBytes, "text/html; charset=\"GBK\"")
                val headerReply = core.http(
                    M2HostHttpRequest(url = fixture.origin + "/host/gbk-header", charset = "utf-8"),
                )
                check(headerReply.body == "中文" && headerReply.charsetHint.equals("GBK", ignoreCase = true))

                val gb18030Reply = core.http(M2HostHttpRequest(url = fixture.origin + "/host/gb18030-meta"))
                check(gb18030Reply.body == "<meta charset='GB18030'>𠀀") { gb18030Reply.body.orEmpty() }
                check(gb18030Reply.charsetHint.equals("gb18030", ignoreCase = true))

                val big5Reply = core.http(M2HostHttpRequest(url = fixture.origin + "/host/big5-meta"))
                check(big5Reply.body == "<meta charset=big5>中文") { big5Reply.body.orEmpty() }
                check(big5Reply.charsetHint.equals("big5", ignoreCase = true))

                val bomReply = core.http(M2HostHttpRequest(url = fixture.origin + "/host/bom-utf8"))
                check(bomReply.body == "中文BOM") { bomReply.body.orEmpty() }
                check(bomReply.charsetHint.equals("utf-8", ignoreCase = true))

                val utf8Reply = core.http(M2HostHttpRequest(url = fixture.origin + "/host/small"))
                check(utf8Reply.body == "ready" && utf8Reply.charsetHint.equals("utf-8", ignoreCase = true))

                fixture.enqueue("/host/empty-text", 200, ByteArray(0), "text/plain; charset=utf-8")
                val emptyTextReply = core.http(M2HostHttpRequest(url = fixture.origin + "/host/empty-text"))
                check(emptyTextReply.body == "" && emptyTextReply.bodyBase64 == null)
                val rawCountBeforeBypass = captured.size
                check(rawCountBeforeBypass == 7)

                val oversizedRejected = expectCoreFailure {
                    core.http(M2HostHttpRequest(url = fixture.origin + oversizedPath))
                }
                val hostDiag = oversizedRejected.detail.details?.host?.diagnostics
                check(hostDiag?.code == HostErrorCode.INVALID_RESPONSE) { oversizedRejected.detail.toString() }
                check(hostDiag?.details?.get("category")?.jsonPrimitive?.content ==
                    "HOST_HTTP_RESPONSE_INVALID") { oversizedRejected.detail.toString() }
                check(core.http(M2HostHttpRequest(url = fixture.origin + "/host/small")).body == "ready")
                val rawCountAfterRecovery = captured.size
                check(rawCountAfterRecovery == rawCountBeforeBypass + 2)

                val heldCancel = fixture.hold("/host/small")
                try {
                    val inFlight = core.submit(
                        ReaderM2.runtimeHostSmokeHttpExecute,
                        M2HttpExecuteSmokeParams(params = M2HostHttpRequest(url = fixture.origin + "/host/small")),
                    )
                    heldCancel.waitForRequest()
                    core.cancelRead(inFlight.identity)
                    val cancelled = expectCoreFailure { withTimeout(4_000) { inFlight.await() } }
                    check(cancelled.detail.code == ReaderErrorCode.CANCELLED)
                } finally {
                    fixture.release("/host/small")
                }

                val pngReply = core.http(M2HostHttpRequest(url = fixture.origin + "/host/binary-png"))
                check(pngReply.body == "" && pngReply.bodyBase64 != null)
                val expectedPng = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3, 4)
                check(Base64.getDecoder().decode(pngReply.bodyBase64).contentEquals(expectedPng))
                check(captured.size == rawCountAfterRecovery)

                val assetReply = core.http(M2HostHttpRequest(url = fixture.origin + "/host/small", responseAsset = true))
                check(assetReply.body == "" && Base64.getDecoder().decode(assetReply.bodyBase64).decodeToString() == "ready")
                check(captured.size == rawCountAfterRecovery)

                val empty200Asset = core.http(
                    M2HostHttpRequest(url = fixture.origin + "/host/binary-empty-200", responseAsset = true),
                )
                check(empty200Asset.status == 200L && empty200Asset.body == "" && empty200Asset.bodyBase64 == null)
                check(captured.size == rawCountAfterRecovery)

                val empty204Asset = core.http(
                    M2HostHttpRequest(url = fixture.origin + "/host/binary-empty-204", responseAsset = true),
                )
                check(empty204Asset.status == 204L && empty204Asset.body == "" && empty204Asset.bodyBase64 == null)
                check(captured.size == rawCountAfterRecovery)
            } finally {
                try { core.close() } finally { network.close(); home.deleteRecursively() }
            }
        }
    }

    @Test fun n03FormMultipartEncodingAndValidation() = runBlocking {
        val home = m2Temp()
        M2Loopback().use { fixture ->
            val (library, network) = openM2(home)
            try {
                val core = library.core
                val formBody = buildJsonObject {
                    put("fields", buildJsonArray {
                        add(buildJsonArray { add(JsonPrimitive("q")); add(JsonPrimitive("中文")) })
                        add(buildJsonArray { add(JsonPrimitive("space")); add(JsonPrimitive("a b*._-!")) })
                    })
                }
                val formInspected = core.inspect(fixture.origin + "/host/inspect", formBody, "GBK")
                check(formInspected["contentType"]?.jsonPrimitive?.content == "application/x-www-form-urlencoded; charset=GBK")
                check(formInspected["bodyUtf8"]?.jsonPrimitive?.content == "q=%D6%D0%CE%C4&space=a+b*._-%21")

                val utf8FormBody = buildJsonObject {
                    put("fields", buildJsonArray {
                        add(buildJsonArray { add(JsonPrimitive("k")); add(JsonPrimitive("中文 1")) })
                    })
                }
                val utf8FormInspected = core.inspect(fixture.origin + "/host/inspect", utf8FormBody)
                check(utf8FormInspected["contentType"]?.jsonPrimitive?.content == "application/x-www-form-urlencoded; charset=UTF-8")
                check(utf8FormInspected["bodyUtf8"]?.jsonPrimitive?.content == "k=%E4%B8%AD%E6%96%87+1")

                val multipartBody = buildJsonObject {
                    put("fields", buildJsonArray {
                        add(buildJsonArray { add(JsonPrimitive("title")); add(JsonPrimitive("中文")) })
                    })
                    put("files", buildJsonArray {
                        add(buildJsonObject {
                            put("fieldName", JsonPrimitive("upload"))
                            put("filename", JsonPrimitive("sample.bin"))
                            put("contentType", JsonPrimitive("application/octet-stream"))
                            put("data", buildJsonArray {
                                add(JsonPrimitive(0)); add(JsonPrimitive(1)); add(JsonPrimitive(255))
                            })
                        })
                    })
                }
                val multipartInspected = core.inspect(fixture.origin + "/host/inspect", multipartBody, "GBK")
                val contentType = multipartInspected["contentType"]?.jsonPrimitive?.content.orEmpty()
                check(contentType.startsWith("multipart/form-data; boundary=ReaderBoundary-")) { contentType }
                val boundary = contentType.substringAfter("boundary=")
                val wireHex = multipartInspected["bodyHex"]?.jsonPrimitive?.content.orEmpty()
                val expectedBytes = (
                    "--$boundary\r\nContent-Disposition: form-data; name=\"title\"\r\n\r\n".toByteArray(Charsets.UTF_8) +
                        byteArrayOf(0xD6.toByte(), 0xD0.toByte(), 0xCE.toByte(), 0xC4.toByte()) +
                        "\r\n--$boundary\r\nContent-Disposition: form-data; name=\"upload\"; filename=\"sample.bin\"\r\nContent-Type: application/octet-stream\r\n\r\n".toByteArray(Charsets.UTF_8) +
                        byteArrayOf(0, 1, 255.toByte()) +
                        "\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8)
                    ).joinToString("") { "%02x".format(it) }
                check(wireHex == expectedBytes)

                val filePathRejected = expectCoreFailure {
                    core.http(
                        M2HostHttpRequest(
                            url = fixture.origin + "/host/inspect",
                            method = "POST",
                            body = buildJsonObject {
                                put("files", buildJsonArray {
                                    add(buildJsonObject {
                                        put("fieldName", JsonPrimitive("upload"))
                                        put("filename", JsonPrimitive("secret.txt"))
                                        put("contentType", JsonPrimitive("text/plain"))
                                        put("filePath", JsonPrimitive("/etc/passwd"))
                                    })
                                })
                            },
                        ),
                    )
                }
                check(filePathRejected.detail.details?.host?.diagnostics?.code == HostErrorCode.PERMISSION_DENIED)

                checkInvalidBody(JsonObject(emptyMap()))
                checkInvalidBody(buildJsonObject { put("unknown", JsonPrimitive(1)) })
                checkInvalidBody(JsonPrimitive(42))
                checkInvalidBody(JsonArray(listOf(JsonPrimitive("x"))))
                checkInvalidBody(multipartWith("bad\rname", "a.txt", "text/plain", listOf(1)))
                checkInvalidBody(multipartWith("field", "bad\"name.txt", "text/plain", listOf(1)))
                checkInvalidBody(multipartWith("field", "bad\nname.txt", "text/plain", listOf(1)))
                checkInvalidBody(multipartWith("field", "a.txt", "text/plain\r\nX-Injected: 1", listOf(1)))
                checkInvalidBody(multipartWith("field", "a.txt", "text/plain", listOf(-1)))
                checkInvalidBody(multipartWith("field", "a.txt", "text/plain", listOf(256)))

                val badTypeData = buildJsonObject {
                    put("files", buildJsonArray {
                        add(buildJsonObject {
                            put("fieldName", JsonPrimitive("f"))
                            put("filename", JsonPrimitive("a.bin"))
                            put("contentType", JsonPrimitive("application/octet-stream"))
                            put("data", buildJsonArray { add(JsonPrimitive("12")) })
                        })
                    })
                }
                checkInvalidBody(badTypeData)

                check(HttpRequestBody.encode(null, "UTF-8") == null)
                check(HttpRequestBody.encode(JsonNull, "UTF-8") == null)

                val unencodedBang = "!".repeat(3_000_000)
                val expandedForm = buildJsonObject {
                    put("fields", buildJsonArray {
                        add(buildJsonArray { add(JsonPrimitive("k")); add(JsonPrimitive(unencodedBang)) })
                    })
                }
                checkInvalidBody(expandedForm)

                val zeroByte = JsonPrimitive(0)
                val oversizedMultipart = buildJsonObject {
                    put("fields", buildJsonArray {
                        add(buildJsonArray { add(JsonPrimitive("pad")); add(JsonPrimitive("a".repeat(256))) })
                    })
                    put("files", buildJsonArray {
                        add(buildJsonObject {
                            put("fieldName", JsonPrimitive("blob"))
                            put("filename", JsonPrimitive("blob.bin"))
                            put("contentType", JsonPrimitive("application/octet-stream"))
                            put("data", JsonArray(List(HTTP_BYTES.toInt()) { zeroByte }))
                        })
                    })
                }
                checkInvalidBody(oversizedMultipart)

                val tightFormOverflow = buildJsonObject {
                    put("fields", buildJsonArray {
                        add(buildJsonArray { add(JsonPrimitive("a")); add(JsonPrimitive("1234")) })
                        add(buildJsonArray { add(JsonPrimitive("b")); add(JsonPrimitive("123456")) })
                    })
                }
                checkInvalidBody(tightFormOverflow, limit = 12L)

                val zeroRemainingForm = buildJsonObject {
                    put("fields", buildJsonArray {
                        add(buildJsonArray { add(JsonPrimitive("a")); add(JsonPrimitive("123")) })
                        add(buildJsonArray { add(JsonPrimitive("b")); add(JsonPrimitive("x")) })
                    })
                }
                checkInvalidBody(zeroRemainingForm, limit = 6L)

                val trailingEmptyForm = HttpRequestBody.encode(
                    buildJsonObject {
                        put("fields", buildJsonArray {
                            add(buildJsonArray { add(JsonPrimitive("ab")); add(JsonPrimitive("")) })
                        })
                    },
                    "UTF-8",
                    limit = 3L,
                )
                check(requireNotNull(trailingEmptyForm).bytes.decodeToString() == "ab=")

                val tightMultipart = buildJsonObject {
                    put("fields", buildJsonArray {
                        add(buildJsonArray { add(JsonPrimitive("k")); add(JsonPrimitive("12345")) })
                    })
                    put("files", JsonArray(emptyList()))
                }
                val multipartFieldHeaderBytes =
                    "--ReaderBoundary-12345678-1234-1234-1234-123456789012\r\nContent-Disposition: form-data; name=\"k\"\r\n\r\n"
                        .toByteArray(Charsets.UTF_8).size.toLong()
                checkInvalidBody(tightMultipart, limit = multipartFieldHeaderBytes)
                checkInvalidBody(tightMultipart, limit = multipartFieldHeaderBytes + 2L)

                val multiFileBody = buildJsonObject {
                    put("files", buildJsonArray {
                        add(buildJsonObject {
                            put("fieldName", JsonPrimitive("f1"))
                            put("filename", JsonPrimitive("a.bin"))
                            put("contentType", JsonPrimitive("application/octet-stream"))
                            put("data", JsonArray(List(500) { zeroByte }))
                        })
                        add(buildJsonObject {
                            put("fieldName", JsonPrimitive("f2"))
                            put("filename", JsonPrimitive("b.bin"))
                            put("contentType", JsonPrimitive("application/octet-stream"))
                            put("data", JsonArray(List(500) { zeroByte }))
                        })
                    })
                }
                checkInvalidBody(multiFileBody, limit = 1000L)
                val multiExact = requireNotNull(HttpRequestBody.encode(multiFileBody, "UTF-8", limit = 2000L))
                val exactSize = multiExact.bytes.size.toLong()
                check(HttpRequestBody.encode(multiFileBody, "UTF-8", limit = exactSize)?.bytes?.size?.toLong() == exactSize)
                checkInvalidBody(multiFileBody, limit = exactSize - 1L)
            } finally {
                closeM2(library, network)
                home.deleteRecursively()
            }
        }
    }

    @Test fun cancellationTimeoutAndRetryOn503() = runBlocking {
        val home = m2Temp()
        M2Loopback().use { fixture ->
            val (library, network) = openM2(home)
            try {
                val core = library.core
                val held = fixture.hold("/host/small")
                try {
                    val pending = core.submit(
                        ReaderM2.runtimeHostSmokeHttpExecute,
                        M2HttpExecuteSmokeParams(params = M2HostHttpRequest(url = fixture.origin + "/host/small")),
                    )
                    held.waitForRequest()
                    core.cancelRead(pending.identity)
                    val cancelled = expectCoreFailure { withTimeout(4_000) { pending.await() } }
                    check(cancelled.detail.code == ReaderErrorCode.CANCELLED)
                } finally {
                    fixture.release("/host/small")
                }

                val timeoutHold = fixture.hold("/host/small")
                try {
                    val timedOut = expectCoreFailure {
                        core.http(M2HostHttpRequest(url = fixture.origin + "/host/small", timeoutMs = 150))
                    }
                    check(timedOut.detail.code == ReaderErrorCode.TIMEOUT)
                } finally {
                    fixture.release("/host/small")
                }

                fixture.enqueue("/host/retry-recover", 503, "first")
                fixture.enqueue("/host/retry-recover", 503, "second")
                fixture.enqueue("/host/retry-recover", 200, "recovered")
                val recovered = core.http(
                    M2HostHttpRequest(
                        url = fixture.origin + "/host/retry-recover",
                        retry = M2HostHttpRetryPolicy(maxAttempts = 3, backoffMillis = 10),
                    ),
                )
                check(recovered.status == 200L && recovered.body == "recovered")
                check(fixture.count("/host/retry-recover") == 3)

                fixture.enqueue("/host/retry-exhaust", 503, "first")
                fixture.enqueue("/host/retry-exhaust", 503, "final-503")
                val exhausted = core.http(
                    M2HostHttpRequest(
                        url = fixture.origin + "/host/retry-exhaust",
                        retry = M2HostHttpRetryPolicy(maxAttempts = 2, backoffMillis = 10),
                    ),
                )
                check(exhausted.status == 503L && exhausted.body == "final-503")
                check(fixture.count("/host/retry-exhaust") == 2)

                val noRetry404 = core.http(
                    M2HostHttpRequest(
                        url = fixture.origin + "/host/status/404",
                        retry = M2HostHttpRetryPolicy(maxAttempts = 3, backoffMillis = 10),
                    ),
                )
                check(noRetry404.status == 404L && fixture.count("/host/status/404") == 1)
            } finally {
                closeM2(library, network)
                home.deleteRecursively()
            }
        }
    }

    private fun checkInvalidBody(body: kotlinx.serialization.json.JsonElement, limit: Long = HTTP_BYTES) {
        val failure = runCatching { HttpRequestBody.encode(body, "UTF-8", limit) }.exceptionOrNull()
        check(failure is NetworkHostFailure && failure.code == M2HostErrorCode.INVALID_RESPONSE &&
            failure.phase == M2HostErrorPhase.REQUEST) { "Unexpected failure: $failure" }
    }

    private suspend fun checkFetchRejected(
        network: NetworkAndWebHost,
        url: String,
        expectedStatus: Int,
        responseAsset: Boolean = false,
    ) {
        val failure = runCatching {
            network.fetch(M2HostHttpRequest(url = url, responseAsset = responseAsset))
        }.exceptionOrNull()
        check(failure is NetworkHostFailure && failure.code == M2HostErrorCode.HTTP_ERROR &&
            failure.status == expectedStatus) { "Expected HTTP $expectedStatus rejection, got: $failure" }
    }

    private fun multipartWith(fieldName: String, filename: String, contentType: String, data: List<Int>): JsonObject =
        buildJsonObject {
            put("files", buildJsonArray {
                add(buildJsonObject {
                    put("fieldName", JsonPrimitive(fieldName))
                    put("filename", JsonPrimitive(filename))
                    put("contentType", JsonPrimitive(contentType))
                    put("data", buildJsonArray { data.forEach { add(JsonPrimitive(it)) } })
                })
            })
        }

    private suspend fun CoreRuntimeActor.http(params: M2HostHttpRequest) =
        call(ReaderM2.runtimeHostSmokeHttpExecute, M2HttpExecuteSmokeParams(params = params))

    private suspend fun CoreRuntimeActor.inspect(
        url: String,
        body: kotlinx.serialization.json.JsonElement,
        charset: String? = null,
    ): JsonObject = ReaderProtocolJson.parseToJsonElement(
        requireNotNull(http(M2HostHttpRequest(url = url, method = "POST", body = body, charset = charset)).body),
    ).jsonObject
}
