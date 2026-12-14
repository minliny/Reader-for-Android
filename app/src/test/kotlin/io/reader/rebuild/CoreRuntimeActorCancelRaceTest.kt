package io.reader.rebuild

import com.reader.core.ReaderCoreException
import com.reader.core.protocol.HostErrorCode
import com.reader.core.protocol.M2HostHttpRequest
import com.reader.core.protocol.M2HttpExecuteSmokeParams
import com.reader.core.protocol.ReaderErrorCode
import com.reader.core.protocol.ReaderFreshStorageFormat
import com.reader.core.protocol.ReaderHostCapability
import com.reader.core.protocol.ReaderM2
import com.reader.core.protocol.ReaderProtocolJson
import com.reader.core.protocol.ReaderRuntimeConfig
import io.reader.rebuild.core.CoreHostReply
import io.reader.rebuild.core.CoreRuntimeActor
import io.reader.rebuild.core.CoreRuntimeHooks
import io.reader.rebuild.core.HostCapabilityRouter
import io.reader.rebuild.core.InFlightCounts
import io.reader.rebuild.core.StructuredHostCapabilities
import io.reader.rebuild.host.network.NetworkAndWebHost
import io.reader.rebuild.host.system.SystemSurfaceHost
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test

class CoreRuntimeActorCancelRaceTest {
    @Test fun n01NormalRawHttpResponseSettlesCleanly() = runBlocking {
        withActorFixture { fixture, actor, errors ->
            val response = actor.http(fixture.origin + "/host/small")
            check(response.status == 200L && response.body == "ready")
            check(errors.isEmpty()) { "Unexpected errors: $errors" }
            check(actor.debugInFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.debugInFlightCounts() }
        }
    }

    @Test fun n02CancelBeforeResponseIsObtained() = runBlocking {
        withActorFixture { fixture, actor, errors ->
            val held = fixture.hold("/host/small")
            try {
                val pending = actor.submitHttp(fixture.origin + "/host/small")
                held.waitForRequest()
                actor.cancelRead(pending.identity)
                val cancelled = expectCoreFailure { withTimeout(4_000) { pending.await() } }
                check(cancelled.detail.code == ReaderErrorCode.CANCELLED) { cancelled.detail }
            } finally {
                fixture.release("/host/small")
            }
            check(errors.isEmpty()) { "Unexpected errors: $errors" }
            check(actor.debugInFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.debugInFlightCounts() }
            check(actor.http(fixture.origin + "/host/small").body == "ready")
        }
    }

    @Test fun n03CancelAfterResponseObtainedBeforeReplyToHostSubmits() = runBlocking {
        val responseObtained = CountDownLatch(1)
        val allowReturn = CountDownLatch(1)
        val rawDispatched = AtomicInteger(0)
        withActorFixture(
            wrapHost = { router ->
                object : StructuredHostCapabilities by router {
                    override suspend fun replyStructured(
                        capability: ReaderHostCapability,
                        request: String,
                        replyId: Long,
                    ): CoreHostReply {
                        val reply = router.replyStructured(capability, request, replyId)
                        if (capability == ReaderHostCapability.HTTP_EXECUTE && reply is CoreHostReply.RawHttp) {
                            responseObtained.countDown()
                            check(allowReturn.await(5, TimeUnit.SECONDS))
                        }
                        return reply
                    }
                }
            },
            hooks = CoreRuntimeHooks(
                rawHttpDispatcher = { _, _, _, _, send ->
                    rawDispatched.incrementAndGet()
                    send()
                },
            ),
        ) { fixture, actor, errors ->
            val pending = actor.submitHttp(fixture.origin + "/host/small")
            check(responseObtained.await(5, TimeUnit.SECONDS))
            actor.cancelRead(pending.identity)
            allowReturn.countDown()
            val cancelled = expectCoreFailure { withTimeout(4_000) { pending.await() } }
            check(cancelled.detail.code == ReaderErrorCode.CANCELLED) { cancelled.detail }
            check(rawDispatched.get() == 0) { "Late response should not be submitted after cancel" }
            check(errors.isEmpty()) { "Unexpected errors: $errors" }
            check(actor.debugInFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.debugInFlightCounts() }
        }
    }

    @Test fun n04CancelSentToCoreWhileCancelledUnconsumedAndLateRawResponseHitsStatus4() = runBlocking {
        val holdConsumeCancelled = AtomicBoolean(false)
        val cancelledArrivedAtConsume = CountDownLatch(1)
        val allowConsumeCancelled = CountDownLatch(1)
        val lateDispatchFinished = CountDownLatch(1)
        val observedStatus4 = AtomicBoolean(false)
        lateinit var actorRef: CoreRuntimeActor
        lateinit var pendingId: io.reader.rebuild.core.RequestIdentity

        withActorFixture(
            hooks = CoreRuntimeHooks(
                onBeforeAccept = { wire ->
                    if (holdConsumeCancelled.get() && wire.contains("\"type\":\"error\"")) {
                        cancelledArrivedAtConsume.countDown()
                        check(allowConsumeCancelled.await(5, TimeUnit.SECONDS))
                    }
                },
                rawHttpDispatcher = { _, _, _, _, send ->
                    holdConsumeCancelled.set(true)
                    actorRef.cancelRead(pendingId)
                    check(cancelledArrivedAtConsume.await(5, TimeUnit.SECONDS))
                    try {
                        send()
                        error("Expected real Core completeHostRequestBytes to reject cancelled operation with status 4")
                    } catch (failure: ReaderCoreException) {
                        check(failure.status() == 4) { "Expected status 4, got ${failure.status()}" }
                        observedStatus4.set(true)
                        throw failure
                    } finally {
                        lateDispatchFinished.countDown()
                    }
                },
            ),
        ) { fixture, actor, errors ->
            actorRef = actor
            val pending = actor.submitHttp(fixture.origin + "/host/small")
            pendingId = pending.identity
            check(lateDispatchFinished.await(5, TimeUnit.SECONDS))
            check(observedStatus4.get())
            // Original must remain pending until Core's CANCELLED event is consumed.
            check(actor.debugInFlightCounts().pendingCount == 1) { actor.debugInFlightCounts() }
            allowConsumeCancelled.countDown()
            val cancelled = expectCoreFailure { withTimeout(4_000) { pending.await() } }
            check(cancelled.detail.code == ReaderErrorCode.CANCELLED) { cancelled.detail }
            check(errors.isEmpty()) { "Unexpected errors: $errors" }
            check(actor.debugInFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.debugInFlightCounts() }
        }
    }

    @Test fun n05LateResponseSubmittedAfterCancelledAlreadyConsumed() = runBlocking {
        val dispatchEntered = CountDownLatch(1)
        val settledAfterConsume = CountDownLatch(1)
        val observedStatus4 = AtomicBoolean(false)
        withActorFixture(
            hooks = CoreRuntimeHooks(
                rawHttpDispatcher = { _, _, _, _, send ->
                    dispatchEntered.countDown()
                    check(settledAfterConsume.await(5, TimeUnit.SECONDS))
                    try {
                        send()
                        error("Expected status 4 after CANCELLED was already consumed")
                    } catch (failure: ReaderCoreException) {
                        check(failure.status() == 4) { "Expected status 4, got ${failure.status()}" }
                        observedStatus4.set(true)
                        throw failure
                    }
                },
            ),
        ) { fixture, actor, errors ->
            val pending = actor.submitHttp(fixture.origin + "/host/small")
            check(dispatchEntered.await(5, TimeUnit.SECONDS))
            actor.cancelRead(pending.identity)
            val cancelled = expectCoreFailure { withTimeout(4_000) { pending.await() } }
            check(cancelled.detail.code == ReaderErrorCode.CANCELLED) { cancelled.detail }
            settledAfterConsume.countDown()
            // Wait briefly for the background replyToHost coroutine to observe status 4 and exit cleanly.
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(4)
            while (!observedStatus4.get() && System.nanoTime() < deadline) {
                Thread.sleep(10)
            }
            check(observedStatus4.get())
            check(errors.isEmpty()) { "Unexpected errors: $errors" }
            check(actor.debugInFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.debugInFlightCounts() }
        }
    }

    @Test fun n06LateHostRequestArrivingAfterCancelReadBeforeCancelledConsumed() = runBlocking {
        val gateHostRequest = AtomicBoolean(true)
        val hostRequestArrived = CountDownLatch(1)
        val allowAcceptHostRequest = CountDownLatch(1)
        val hostWorkInvocations = AtomicInteger(0)
        withActorFixture(
            wrapHost = { router ->
                object : StructuredHostCapabilities by router {
                    override suspend fun replyStructured(
                        capability: ReaderHostCapability,
                        request: String,
                        replyId: Long,
                    ): CoreHostReply {
                        if (capability == ReaderHostCapability.HTTP_EXECUTE) {
                            hostWorkInvocations.incrementAndGet()
                        }
                        return router.replyStructured(capability, request, replyId)
                    }
                }
            },
            hooks = CoreRuntimeHooks(
                onBeforeAccept = { wire ->
                    if (gateHostRequest.get() && wire.contains("\"type\":\"host.request\"") && wire.contains("http.execute")) {
                        gateHostRequest.set(false)
                        hostRequestArrived.countDown()
                        check(allowAcceptHostRequest.await(5, TimeUnit.SECONDS))
                    }
                },
            ),
        ) { fixture, actor, errors ->
            val pending = actor.submitHttp(fixture.origin + "/host/small")
            check(hostRequestArrived.await(5, TimeUnit.SECONDS))
            actor.cancelRead(pending.identity)
            allowAcceptHostRequest.countDown()
            val cancelled = expectCoreFailure { withTimeout(4_000) { pending.await() } }
            check(cancelled.detail.code == ReaderErrorCode.CANCELLED) { cancelled.detail }
            check(hostWorkInvocations.get() == 0) { "Host work must not launch for already-cancelled request" }
            check(errors.isEmpty()) { "Unexpected errors: $errors" }
            check(actor.debugInFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.debugInFlightCounts() }
        }
    }

    @Test fun n07InvalidCommandAndResourceExhaustedSettleViaHostErrorAndStayAlive() = runBlocking {
        val injectMode = AtomicInteger(0)
        withActorFixture(
            hooks = CoreRuntimeHooks(
                rawHttpDispatcher = { _, _, _, _, send ->
                    when (injectMode.get()) {
                        3 -> throw ReaderCoreException("rc_runtime_complete_host_request_bytes", 3, "invalid command", null)
                        6 -> throw ReaderCoreException("rc_runtime_complete_host_request_bytes", 6, "resource exhausted", null)
                        else -> send()
                    }
                },
            ),
        ) { fixture, actor, errors ->
            for (status in listOf(3, 6)) {
                injectMode.set(status)
                val rejected = expectCoreFailure { actor.http(fixture.origin + "/host/small") }
                check(rejected.detail.code == ReaderErrorCode.INTERNAL) { rejected.detail }
                val diag = rejected.detail.details?.host?.diagnostics
                check(diag?.code == HostErrorCode.INVALID_RESPONSE) { rejected.detail }
                check(diag?.details?.get("category")?.jsonPrimitive?.content == "HOST_HTTP_RESPONSE_INVALID") {
                    rejected.detail
                }
            }
            injectMode.set(0)
            check(actor.http(fixture.origin + "/host/small").body == "ready")
            check(errors.isEmpty()) { "Unexpected errors: $errors" }
            check(actor.debugInFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.debugInFlightCounts() }
        }
    }

    @Test fun n08NativeBusySendsRetryableBusyHostErrorAndStaysAlive() = runBlocking {
        val injectBusy = AtomicBoolean(true)
        withActorFixture(
            hooks = CoreRuntimeHooks(
                rawHttpDispatcher = { _, _, _, _, send ->
                    if (injectBusy.compareAndSet(true, false)) {
                        throw ReaderCoreException("rc_runtime_complete_host_request_bytes", 5, "queue busy", null)
                    }
                    send()
                },
            ),
        ) { fixture, actor, errors ->
            val rejected = expectCoreFailure { actor.http(fixture.origin + "/host/small") }
            check(rejected.detail.code == ReaderErrorCode.BUSY) { rejected.detail }
            check(rejected.detail.retryable == true) { rejected.detail }
            val diag = rejected.detail.details?.host?.diagnostics
            check(diag?.code == HostErrorCode.INTERNAL) { rejected.detail }
            check(diag?.details?.get("category")?.jsonPrimitive?.content == "HOST_HTTP_RESPONSE_BUSY") {
                rejected.detail
            }
            check(actor.http(fixture.origin + "/host/small").body == "ready")
            check(errors.isEmpty()) { "Unexpected errors: $errors" }
            check(actor.debugInFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.debugInFlightCounts() }
        }
    }

    @Test fun n09SecondaryHostErrorSendFailureCancelsLiveOperationInsteadOfHanging() = runBlocking {
        val failNextRaw = AtomicBoolean(true)
        val failNextHostErrorSend = AtomicBoolean(true)
        withActorFixture(
            hooks = CoreRuntimeHooks(
                rawHttpDispatcher = { _, _, _, _, send ->
                    if (failNextRaw.compareAndSet(true, false)) {
                        throw ReaderCoreException("rc_runtime_complete_host_request_bytes", 3, "invalid", null)
                    }
                    send()
                },
                hostCommandSender = { command, send ->
                    if (command.contains("\"host.error\"") && failNextHostErrorSend.compareAndSet(true, false)) {
                        throw ReaderCoreException("rc_runtime_send", 5, "secondary send failed", null)
                    }
                    send()
                },
            ),
        ) { fixture, actor, errors ->
            val cancelled = expectCoreFailure { withTimeout(4_000) { actor.http(fixture.origin + "/host/small") } }
            check(cancelled.detail.code == ReaderErrorCode.CANCELLED) { cancelled.detail }
            check(errors.isEmpty()) { "Unexpected errors: $errors" }
            check(actor.debugInFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.debugInFlightCounts() }
            check(actor.http(fixture.origin + "/host/small").body == "ready")
        }
    }

    @Test fun n10TrueProtocolErrorOnLiveNonCancelledRequestReportsAndCancelsCleanly() = runBlocking {
        val injectProtocolError = AtomicBoolean(true)
        withActorFixture(
            hooks = CoreRuntimeHooks(
                rawHttpDispatcher = { _, _, _, _, send ->
                    if (injectProtocolError.compareAndSet(true, false)) {
                        throw ReaderCoreException("rc_runtime_complete_host_request_bytes", 4, "protocol mismatch", null)
                    }
                    send()
                },
            ),
        ) { fixture, actor, errors ->
            val cancelled = expectCoreFailure { withTimeout(4_000) { actor.http(fixture.origin + "/host/small") } }
            check(cancelled.detail.code == ReaderErrorCode.CANCELLED) { cancelled.detail }
            check(errors.size == 1 && errors.single() is ReaderCoreException &&
                (errors.single() as ReaderCoreException).status() == 4) { "Unexpected errors: $errors" }
            check(actor.debugInFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.debugInFlightCounts() }
            check(actor.http(fixture.origin + "/host/small").body == "ready")
        }
    }

    @Test fun n11JsonHostReplySendFailureCancelsLiveOperationAndReportsOnce() = runBlocking {
        val failNextComplete = AtomicBoolean(true)
        withActorFixture(
            hooks = CoreRuntimeHooks(
                hostCommandSender = { command, send ->
                    if (command.contains("\"host.complete\"") && failNextComplete.compareAndSet(true, false)) {
                        throw ReaderCoreException("rc_runtime_send", 4, "json send rejected", null)
                    }
                    send()
                },
            ),
        ) { fixture, actor, errors ->
            val cancelled = expectCoreFailure {
                withTimeout(4_000) { actor.http(fixture.origin + "/host/binary-png") }
            }
            check(cancelled.detail.code == ReaderErrorCode.CANCELLED) { cancelled.detail }
            check(errors.size == 1 && errors.single() is ReaderCoreException &&
                (errors.single() as ReaderCoreException).status() == 4) { "Unexpected errors: $errors" }
            check(actor.debugInFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.debugInFlightCounts() }
            check(actor.http(fixture.origin + "/host/small").body == "ready")
        }
    }

    private suspend fun withActorFixture(
        wrapHost: (StructuredHostCapabilities) -> StructuredHostCapabilities = { it },
        hooks: CoreRuntimeHooks? = null,
        block: suspend (M2Loopback, CoreRuntimeActor, CopyOnWriteArrayList<Throwable>) -> Unit,
    ) {
        val home = m2Temp()
        M2Loopback().use { fixture ->
            val network = NetworkAndWebHost(File(home, "network"), FixtureWebEvaluator)
            val host = wrapHost(HostCapabilityRouter(SystemSurfaceHost(), network))
            val errors = CopyOnWriteArrayList<Throwable>()
            val dbDir = File(home, "library").apply { mkdirs() }
            val actor = CoreRuntimeActor.openWithHooks(
                ReaderRuntimeConfig(dataDirectory = dbDir.canonicalPath, freshStorageFormat = ReaderFreshStorageFormat.LIBRARY50),
                host,
                hooks = hooks,
                report = { errors.add(it) },
            )
            try {
                block(fixture, actor, errors)
            } finally {
                try { actor.close() } finally {
                    network.close()
                    home.deleteRecursively()
                }
            }
        }
    }

    private fun CoreRuntimeActor.submitHttp(url: String) = submit(
        ReaderM2.runtimeHostSmokeHttpExecute,
        M2HttpExecuteSmokeParams(params = M2HostHttpRequest(url = url)),
    )

    private suspend fun CoreRuntimeActor.http(url: String) = submitHttp(url).await()
}
