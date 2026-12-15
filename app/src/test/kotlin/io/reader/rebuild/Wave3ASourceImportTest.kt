package io.reader.rebuild

import com.reader.core.protocol.M2BookDetailBookInput
import com.reader.core.protocol.M2BookDetailParams
import com.reader.core.protocol.M2HostErrorCode
import com.reader.core.protocol.M2HostHttpRequest
import com.reader.core.protocol.M2ProtocolErrorDetails
import com.reader.core.protocol.M2RuleSubPutParams
import com.reader.core.protocol.M2RuleSubUpdateChangeKind
import com.reader.core.protocol.M2RulesMutationApplyParams
import com.reader.core.protocol.M2RulesMutationQueryParams
import com.reader.core.protocol.M2RulesMutationReceiptRuleSubPut
import com.reader.core.protocol.M2RulesMutationRuleSubPut
import com.reader.core.protocol.ReaderErrorCode
import com.reader.core.protocol.ReaderM2
import com.reader.core.protocol.ReaderProtocolJson
import io.reader.rebuild.core.CoreRejected
import io.reader.rebuild.features.reading.OnlineReadingCoordinator
import io.reader.rebuild.features.source.SourceManagementCoordinator
import io.reader.rebuild.features.source.mapSourceImportPreviewError
import io.reader.rebuild.features.source.mapSubscriptionListError
import io.reader.rebuild.features.source.mapSubscriptionPreviewError
import io.reader.rebuild.host.network.NetworkHostFailure
import java.net.URLEncoder
import java.util.Base64
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import org.junit.Test

class Wave3ASourceImportTest {
    @Test fun sourceImportAndSubscriptionEntrypointsHandleOctetStreamAndRejectNonDocuments() = runBlocking {
        val home = m2Temp()
        M2Loopback().use { fixture ->
            val (library, network) = openM2(home)
            val sources = SourceManagementCoordinator(library.core, network)
            try {
                for (ct in listOf("application/json; charset=utf-8", "application/octet-stream")) {
                    val encodedCt = URLEncoder.encode(ct, Charsets.UTF_8.name())
                    val preflight = sources.preflightImportUrl("${fixture.origin}/host/import-doc?status=200&ct=$encodedCt&kind=valid")
                    check(preflight.accepted.single().input.sourceId == fixture.source("imported").id) {
                        "Expected accepted source for ct=$ct, got $preflight"
                    }

                    val rejected503 = runCatching {
                        sources.preflightImportUrl("${fixture.origin}/host/import-doc?status=503&ct=$encodedCt&kind=valid")
                    }.exceptionOrNull()
                    check(rejected503 is NetworkHostFailure && rejected503.code == M2HostErrorCode.HTTP_ERROR &&
                        rejected503.status == 503) { "Expected 503 failure for ct=$ct, got $rejected503" }
                }

                val bomPreflight = sources.preflightImportUrl(
                    "${fixture.origin}/host/import-doc?status=200&ct=application%2Fjson&kind=valid&bom=true",
                )
                check(bomPreflight.accepted.single().input.sourceId == fixture.source("imported").id)

                for (url in listOf(
                    "${fixture.origin}/host/import-doc?status=200&ct=application%2Fjson&kind=empty",
                    "${fixture.origin}/host/import-doc?status=200&ct=application%2Foctet-stream&kind=invalid-binary",
                    "${fixture.origin}/host/import-doc?status=200&ct=image%2Fpng&kind=valid",
                )) {
                    val failure = runCatching { sources.preflightImportUrl(url) }.exceptionOrNull()
                    check(failure is NetworkHostFailure && failure.code == M2HostErrorCode.INVALID_RESPONSE) {
                        "Expected INVALID_RESPONSE for $url, got $failure"
                    }
                }

                val subJsonUrl = "${fixture.origin}/host/import-doc?status=200&ct=application%2Fjson&kind=sub"
                val saved = sources.saveSubscription("订阅-JSON", subJsonUrl, null) as M2RulesMutationReceiptRuleSubPut
                val sub = saved.data.sub
                check(sources.fetchSubscriptionPreview(sub).changes.count { it.kind == M2RuleSubUpdateChangeKind.ADDED } == 2)

                val subOctetUrl = "${fixture.origin}/host/import-doc?status=200&ct=application%2Foctet-stream&kind=sub"
                val subOctet = (sources.saveSubscription("订阅-Octet", subOctetUrl, sub) as M2RulesMutationReceiptRuleSubPut).data.sub
                check(sources.fetchSubscriptionPreview(subOctet).changes.count { it.kind == M2RuleSubUpdateChangeKind.ADDED } == 2)
                check(sources.fetchSubscriptionPreview(subOctet.id, subOctetUrl).changes.size == 2)

                for (badSubUrl in listOf(
                    "${fixture.origin}/host/import-doc?status=503&ct=application%2Fjson&kind=sub" to M2HostErrorCode.HTTP_ERROR,
                    "${fixture.origin}/host/import-doc?status=503&ct=application%2Foctet-stream&kind=sub" to M2HostErrorCode.HTTP_ERROR,
                    "${fixture.origin}/host/import-doc?status=200&ct=application%2Foctet-stream&kind=empty" to M2HostErrorCode.INVALID_RESPONSE,
                    "${fixture.origin}/host/import-doc?status=200&ct=application%2Foctet-stream&kind=invalid-binary" to M2HostErrorCode.INVALID_RESPONSE,
                    "${fixture.origin}/host/import-doc?status=200&ct=image%2Fpng&kind=sub" to M2HostErrorCode.INVALID_RESPONSE,
                )) {
                    val (url, expectedCode) = badSubUrl
                    val head = library.core.call(ReaderM2.rulesMutationQuery, M2RulesMutationQueryParams()).head
                    val seq = (head?.sequence ?: 0L) + 1L
                    val currentSub = (library.core.call(
                        ReaderM2.rulesMutationApply,
                        M2RulesMutationApplyParams(
                            operationId = "${UUID.randomUUID()}/$seq",
                            sequence = seq,
                            mutation = M2RulesMutationRuleSubPut(params = M2RuleSubPutParams(subOctet.id, subOctet.name, url, 0L)),
                        ),
                    ) as M2RulesMutationReceiptRuleSubPut).data.sub
                    val failure = runCatching { sources.fetchSubscriptionPreview(currentSub) }.exceptionOrNull()
                    check(failure is NetworkHostFailure && failure.code == expectedCode) {
                        "Expected $expectedCode for $url, got $failure"
                    }
                }

                // Cover / asset fetch behavior matches ReaderSession.cover + SpeechAndMediaHost
                val coverOk = network.fetch(M2HostHttpRequest(url = "${fixture.origin}/host/binary-png", timeoutMs = 5_000, responseAsset = true))
                check(coverOk.status == 200L && Base64.getDecoder().decode(requireNotNull(coverOk.bodyBase64)).size == 12)
                for (code in listOf(401, 403, 503)) {
                    val coverErr = runCatching {
                        network.fetch(M2HostHttpRequest(url = "${fixture.origin}/host/status-error/$code/binary", timeoutMs = 5_000, responseAsset = true))
                    }.exceptionOrNull()
                    check(coverErr is NetworkHostFailure && coverErr.code == M2HostErrorCode.HTTP_ERROR && coverErr.status == code) {
                        "Expected HTTP $code rejection for cover fetch, got $coverErr"
                    }
                }
            } finally {
                sources.close()
                closeM2(library, network)
                home.deleteRecursively()
            }
        }
    }

    @Test fun status401_403_503BinaryAndNonUtf8ThroughHttpExecuteAndSourceFetch() = runBlocking {
        val home = m2Temp()
        M2Loopback().use { fixture ->
            val (library, network) = openM2(home)
            val core = library.core
            val sources = SourceManagementCoordinator(core, network)
            val online = OnlineReadingCoordinator(core)
            try {
                // 1. Direct Core http.execute observations
                for (code in listOf(401L, 403L, 503L)) {
                    val bin = core.call(
                        ReaderM2.runtimeHostSmokeHttpExecute,
                        com.reader.core.protocol.M2HttpExecuteSmokeParams(
                            params = M2HostHttpRequest(url = "${fixture.origin}/host/status-error/$code/binary"),
                        ),
                    )
                    check(bin.status == code && bin.body == "" && bin.bodyBase64 != null)

                    val nonUtf8 = core.call(
                        ReaderM2.runtimeHostSmokeHttpExecute,
                        com.reader.core.protocol.M2HttpExecuteSmokeParams(
                            params = M2HostHttpRequest(url = "${fixture.origin}/host/status-error/$code/nonutf8"),
                        ),
                    )
                    check(nonUtf8.status == code && nonUtf8.body != null && nonUtf8.bodyBase64 == null)
                }

                // 2. Real Core source_fetch (detail + chapter) observations
                val alpha = fixture.source("alpha")
                sources.importFixture(alpha)
                online.detail(alpha.detail())
                val toc = online.refreshDirectory(alpha.directory())

                val statusCases = listOf(401, 403, 503).flatMap { code -> listOf(code to "binary", code to "nonutf8") } +
                    listOf(200 to "binary", 302 to "binary")
                for ((code, kind) in statusCases) {
                    val probeId = "${fixture.origin}/book/probe-$code-$kind"
                    val detailRule = alpha.rule.toMutableMap().apply {
                        put("bookSourceUrl", JsonPrimitive(probeId))
                    }
                    val probeSource = ReaderProtocolJson.encodeToString(JsonObject(detailRule))
                    sources.importSource(sources.previewImport(probeSource).single())
                    val detailRejection = expectCoreFailure {
                        online.detail(
                            M2BookDetailParams(
                                sourceId = probeId,
                                book = M2BookDetailBookInput(
                                    bookId = "${fixture.origin}/host/status-error/$code/$kind",
                                    title = M2_BOOK,
                                    author = "测试作者",
                                ),
                                bookUrl = "${fixture.origin}/host/status-error/$code/$kind",
                            ),
                        )
                    }
                    assertSourceFetchError("DETAIL", code, kind, detailRejection)
                }

                try {
                    for ((code, kind) in statusCases) {
                        val payload = if (kind == "binary") {
                            byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0xFF.toByte(), 0xFE.toByte())
                        } else {
                            byteArrayOf(0x80.toByte(), 0xFF.toByte(), 0xFE.toByte(), 0xC3.toByte(), 0x28)
                        }
                        val contentType = if (kind == "binary") "image/png" else "text/plain"
                        fixture.override("${alpha.path}/chapter/1", code, payload, contentType)
                        val chapterRejection = expectCoreFailure { online.open(toc, 0) }
                        assertSourceFetchError("CHAPTER", code, kind, chapterRejection)
                    }
                } finally {
                    fixture.clearOverride("${alpha.path}/chapter/1")
                }
            } finally {
                sources.close()
                closeM2(library, network)
                home.deleteRecursively()
            }
        }
    }

    private fun assertSourceFetchError(stage: String, code: Int, kind: String, rejection: CoreRejected) {
        val details = parseDetails(rejection)
        println(
            "SOURCE_FETCH_$stage status=$code kind=$kind code=${rejection.detail.code.wireValue} " +
                "retryable=${rejection.detail.retryable} reason=${details.reason} " +
                "category=${details.category} httpStatus=${details.httpStatus}",
        )
        if (code < 400 && kind == "binary") {
            check(rejection.detail.code == ReaderErrorCode.INVALID_PARAMS &&
                details.reason == "SOURCE_HTTP_BINARY_REQUIRED") { details.toString() }
        } else {
            val expectedRetryable = code == 503
            check(rejection.detail.code == ReaderErrorCode.INTERNAL &&
                rejection.detail.retryable == expectedRetryable &&
                details.category == "SOURCE_HTTP_FAILED" &&
                details.httpStatus == code.toLong()) {
                "retryable=${rejection.detail.retryable} details=$details"
            }
        }
    }

    private fun parseDetails(rejection: CoreRejected): M2ProtocolErrorDetails =
        ReaderProtocolJson.decodeFromJsonElement(
            M2ProtocolErrorDetails.serializer(),
            ReaderProtocolJson.parseToJsonElement(requireNotNull(rejection.rawEvent))
                .jsonObject["error"]!!.jsonObject["details"]!!,
        )

    @Test fun preflightImportUrlAndSubscriptionPreviewTimeoutAndOuterCancellation() = runBlocking {
        val home = m2Temp()
        M2Loopback().use { fixture ->
            val (library, network) = openM2(home)
            val sources = SourceManagementCoordinator(library.core, network)
            try {
                val importUrl = "${fixture.origin}/host/import-doc?status=200&ct=application%2Fjson&kind=valid"
                val subUrl = "${fixture.origin}/host/import-doc?status=200&ct=application%2Fjson&kind=sub"
                val savedSub = (sources.saveSubscription("订阅-Timeout", subUrl, null) as M2RulesMutationReceiptRuleSubPut)
                    .data.sub

                // 1. Timeout on preflightImportUrl and fetchSubscriptionPreview throws NetworkHostFailure(TIMEOUT), NOT CancellationException.
                val importTimeoutHold = fixture.hold("/host/import-doc")
                try {
                    val importTimeout = runCatching { sources.preflightImportUrl(importUrl, timeoutMs = 150) }.exceptionOrNull()
                    check(importTimeout is NetworkHostFailure && importTimeout.code == M2HostErrorCode.TIMEOUT) {
                        "Expected NetworkHostFailure(TIMEOUT) for preflightImportUrl, got $importTimeout"
                    }
                    val importTimeoutMessage = mapSourceImportPreviewError(importTimeout)
                    check(importTimeoutMessage != null && importTimeoutMessage.contains("超时") &&
                        !importTimeoutMessage.contains("JSON")) {
                        "Expected explicit timeout copy for preflightImportUrl, got $importTimeoutMessage"
                    }
                    check(mapSubscriptionListError(importTimeout, hasRecords = false) == "读取规则订阅超时")
                    check(mapSubscriptionListError(importTimeout, hasRecords = true) == "刷新订阅超时，已保留原列表")
                } finally {
                    importTimeoutHold.release()
                    fixture.release("/host/import-doc")
                }

                val subTimeoutHold = fixture.hold("/host/import-doc")
                try {
                    val subTimeout = runCatching { sources.fetchSubscriptionPreview(savedSub, timeoutMs = 150) }.exceptionOrNull()
                    check(subTimeout is NetworkHostFailure && subTimeout.code == M2HostErrorCode.TIMEOUT) {
                        "Expected NetworkHostFailure(TIMEOUT) for fetchSubscriptionPreview, got $subTimeout"
                    }
                    val subTimeoutMessage = mapSubscriptionPreviewError(subTimeout)
                    check(subTimeoutMessage != null && subTimeoutMessage.contains("超时") &&
                        !subTimeoutMessage.contains("核对链接")) {
                        "Expected explicit timeout copy for fetchSubscriptionPreview, got $subTimeoutMessage"
                    }
                } finally {
                    subTimeoutHold.release()
                    fixture.release("/host/import-doc")
                }

                // Non-timeout failures still map to fallback JSON/link error copy.
                val invalidDocFailure = NetworkHostFailure.invalid("bad json")
                check(mapSourceImportPreviewError(invalidDocFailure)?.contains("JSON") == true)
                check(mapSubscriptionPreviewError(NetworkHostFailure.http(503))?.contains("核对链接") == true)

                // 2. Outer user coroutine cancellation during held preflightImportUrl and fetchSubscriptionPreview throws CancellationException, NOT NetworkHostFailure.
                val importCancelHold = fixture.hold("/host/import-doc")
                try {
                    val job = async(Dispatchers.IO) { sources.preflightImportUrl(importUrl, timeoutMs = 15_000) }
                    importCancelHold.waitForRequest()
                    job.cancel()
                    val cancelled = runCatching { job.await() }.exceptionOrNull()
                    check(cancelled is CancellationException && cancelled !is NetworkHostFailure) {
                        "Expected CancellationException for cancelled preflightImportUrl, got $cancelled"
                    }
                    check(mapSourceImportPreviewError(cancelled) == null)
                } finally {
                    importCancelHold.release()
                    fixture.release("/host/import-doc")
                }

                val subCancelHold = fixture.hold("/host/import-doc")
                try {
                    val job = async(Dispatchers.IO) { sources.fetchSubscriptionPreview(savedSub, timeoutMs = 15_000) }
                    subCancelHold.waitForRequest()
                    job.cancel()
                    val cancelled = runCatching { job.await() }.exceptionOrNull()
                    check(cancelled is CancellationException && cancelled !is NetworkHostFailure) {
                        "Expected CancellationException for cancelled fetchSubscriptionPreview, got $cancelled"
                    }
                    check(mapSubscriptionPreviewError(cancelled) == null)
                } finally {
                    subCancelHold.release()
                    fixture.release("/host/import-doc")
                }
            } finally {
                sources.close()
                closeM2(library, network)
                home.deleteRecursively()
            }
        }
    }
}
