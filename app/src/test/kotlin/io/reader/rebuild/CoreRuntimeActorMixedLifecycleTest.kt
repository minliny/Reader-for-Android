package io.reader.rebuild

import com.reader.core.ReaderCoreException
import com.reader.core.protocol.ReaderErrorCode
import io.reader.rebuild.core.CoreRuntimeActor
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Test

class CoreRuntimeActorMixedLifecycleTest {
    @Test fun n19MixedAsyncControlErrorAndSyncStatus4RejectionsNeverOverflowRetiredCapacity() = runBlocking {
        val lateRejectionCount = CoreRuntimeActor.MAX_RETIRED_CANCELLED_CONTROLS + 1
        val controlAsyncId = AtomicLong(0L)
        val controlAsyncSent = CountDownLatch(1)
        val controlAsyncDeferred = CountDownLatch(1)
        val releaseControlAsync = AtomicBoolean(false)
        val controlAsyncAccepted = CountDownLatch(1)
        val acceptedEvents = CopyOnWriteArrayList<String>()

        val lateDispatchActive = AtomicBoolean(false)
        val dispatchEntered = AtomicReference<CountDownLatch?>()
        val settledAfterConsume = AtomicReference<CountDownLatch?>()
        val observedStatus4Count = AtomicInteger(0)

        withActorFixture(
            wrapHost = malformedHostErrorWrapHost(maxInjections = 1),
            hooks = CoreRuntimeHooks(
                hostCommandSender = { command, send ->
                    if (command.contains("\"host.error\"")) {
                        controlAsyncId.set(parseCommandRequestId(command))
                        send()
                        controlAsyncSent.countDown()
                    } else {
                        send()
                    }
                },
                rawHttpDispatcher = { _, _, _, _, send ->
                    if (lateDispatchActive.get()) {
                        dispatchEntered.get()!!.countDown()
                        check(settledAfterConsume.get()!!.await(5, TimeUnit.SECONDS))
                        try {
                            send()
                            error("Expected status 4 after CANCELLED was already consumed")
                        } catch (failure: ReaderCoreException) {
                            check(failure.status() == 4) { "Expected status 4, got ${failure.status()}" }
                            observedStatus4Count.incrementAndGet()
                            throw failure
                        }
                    } else {
                        send()
                    }
                },
                shouldDeferEvent = { wire ->
                    val asyncId = controlAsyncId.get()
                    val error = if (asyncId > 0L) parseErrorEvent(wire) else null
                    val defer = error != null && error.second == asyncId && !releaseControlAsync.get()
                    if (defer) controlAsyncDeferred.countDown()
                    defer
                },
                onBeforeAccept = { wire ->
                    parseErrorEvent(wire)?.let { (code, requestId) ->
                        acceptedEvents.add("${code.wireValue}:$requestId")
                        if (requestId == controlAsyncId.get()) {
                            controlAsyncAccepted.countDown()
                        }
                    }
                },
            ),
        ) { fixture, actor, errors ->
            val asyncPending = actor.submitHttp(fixture.origin + "/host/small")
            val asyncOriginalId = asyncPending.identity.requestId
            check(controlAsyncSent.await(5, TimeUnit.SECONDS))
            check(controlAsyncDeferred.await(5, TimeUnit.SECONDS))
            actor.cancelRead(asyncPending.identity)
            val asyncCancelled = expectCoreFailure { withTimeout(4_000) { asyncPending.await() } }
            check(asyncCancelled.detail.code == ReaderErrorCode.CANCELLED) { asyncCancelled.detail }
            val asyncDeadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(4)
            while (actor.inFlightCounts().hostRepliesCount > 0 && System.nanoTime() < asyncDeadline) {
                Thread.sleep(10)
            }
            check(actor.inFlightCounts().hostRepliesCount == 0) { actor.inFlightCounts() }

            lateDispatchActive.set(true)
            repeat(lateRejectionCount) { iteration ->
                val entered = CountDownLatch(1)
                val settled = CountDownLatch(1)
                dispatchEntered.set(entered)
                settledAfterConsume.set(settled)
                val latePending = actor.submitHttp(fixture.origin + "/host/small")
                check(entered.await(5, TimeUnit.SECONDS)) { "Timed out waiting for dispatch on iteration $iteration" }
                actor.cancelRead(latePending.identity)
                val lateCancelled = expectCoreFailure { withTimeout(4_000) { latePending.await() } }
                check(lateCancelled.detail.code == ReaderErrorCode.CANCELLED) { lateCancelled.detail }
                settled.countDown()
                val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(4)
                while ((observedStatus4Count.get() < iteration + 1 || actor.inFlightCounts().hostRepliesCount > 0) &&
                    System.nanoTime() < deadline
                ) {
                    Thread.sleep(10)
                }
                check(observedStatus4Count.get() == iteration + 1) {
                    "Expected status 4 rejection on iteration $iteration, observed=${observedStatus4Count.get()}"
                }
                check(actor.inFlightCounts().hostRepliesCount == 0) { actor.inFlightCounts() }
            }
            lateDispatchActive.set(false)

            releaseControlAsync.set(true)
            check(controlAsyncAccepted.await(5, TimeUnit.SECONDS)) { "Expected late async control error event" }
            assertActorAndCoreClean(fixture, actor)

            val asyncCancelledIndex = acceptedEvents.indexOf("CANCELLED:$asyncOriginalId")
            val asyncErrorIndex = acceptedEvents.indexOf("INVALID_PARAMS:${controlAsyncId.get()}")
            check(asyncCancelledIndex >= 0 && asyncErrorIndex > asyncCancelledIndex) {
                "Expected CANCELLED before INVALID_PARAMS for async control: $acceptedEvents"
            }
            check(acceptedEvents.count { it.startsWith("CANCELLED:") } == 1 + lateRejectionCount) {
                "Unexpected accepted events: $acceptedEvents"
            }
            check(errors.isEmpty()) {
                "Expected zero errors (no RetiredControlTrackingOverflowException), got $errors"
            }
        }
    }
}
