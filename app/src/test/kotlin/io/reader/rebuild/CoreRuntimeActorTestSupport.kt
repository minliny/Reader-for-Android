package io.reader.rebuild

import com.reader.core.ReaderCoreRuntime
import com.reader.core.protocol.M2HostHttpRequest
import com.reader.core.protocol.M2HttpExecuteSmokeParams
import com.reader.core.protocol.ReaderErrorCode
import com.reader.core.protocol.ReaderFreshStorageFormat
import com.reader.core.protocol.ReaderHostCapability
import com.reader.core.protocol.ReaderM1
import com.reader.core.protocol.ReaderM1ErrorEvent
import com.reader.core.protocol.ReaderM2
import com.reader.core.protocol.ReaderProtocolJson
import com.reader.core.protocol.ReaderRuntimeConfig
import com.reader.core.protocol.RuntimeStatusParams
import io.reader.rebuild.core.CoreHostReply
import io.reader.rebuild.core.CoreRuntimeActor
import io.reader.rebuild.core.CoreRuntimeBinding
import io.reader.rebuild.core.HostCapabilityRouter
import io.reader.rebuild.core.JniCoreRuntimeBinding
import io.reader.rebuild.core.StructuredHostCapabilities
import io.reader.rebuild.host.network.NetworkAndWebHost
import io.reader.rebuild.host.system.SystemSurfaceHost
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal data class InFlightCounts(
    val pendingCount: Int,
    val hostWorkCount: Int,
    val hostRepliesCount: Int,
    val cancelledCount: Int,
)

internal class CoreRuntimeHooks(
    val onBeforeAccept: ((String) -> Unit)? = null,
    val rawHttpDispatcher: ((operationId: Long, metadataJson: String, bodyBytes: ByteArray, requestId: Long, send: () -> Unit) -> Unit)? = null,
    val hostCommandSender: ((command: String, send: () -> Unit) -> Unit)? = null,
    val shouldDeferEvent: ((String) -> Boolean)? = null,
)

internal class InterceptingCoreBinding(
    private val delegate: CoreRuntimeBinding,
    private val hooks: CoreRuntimeHooks,
) : CoreRuntimeBinding by delegate {
    private val deferredEvents = ArrayDeque<ByteArray>()
    private val closed = AtomicBoolean(false)

    override fun send(command: String) {
        hooks.hostCommandSender?.invoke(command) { delegate.send(command) } ?: delegate.send(command)
    }

    override fun completeHostRequestBytes(
        operationId: Long,
        metadataJson: String,
        bodyBytes: ByteArray,
        replyRequestId: Long,
    ) {
        val dispatch = {
            delegate.completeHostRequestBytes(operationId, metadataJson, bodyBytes, replyRequestId)
        }
        hooks.rawHttpDispatcher?.invoke(operationId, metadataJson, bodyBytes, replyRequestId, dispatch) ?: dispatch()
    }

    override fun pollEventBytes(timeout: Long, unit: TimeUnit): ByteArray? {
        val deadlineNanos = System.nanoTime() + unit.toNanos(timeout)
        while (!closed.get()) {
            val pendingDeferred = deferredEvents.size
            repeat(pendingDeferred) {
                if (closed.get()) return null
                val candidate = deferredEvents.removeFirst()
                val wire = candidate.decodeToString()
                if (hooks.shouldDeferEvent?.invoke(wire) == true) {
                    deferredEvents.addLast(candidate)
                } else {
                    hooks.onBeforeAccept?.invoke(wire)
                    return candidate
                }
            }
            val remainingMs = TimeUnit.NANOSECONDS.toMillis(deadlineNanos - System.nanoTime()).coerceAtLeast(1L)
            val pollMs = if (deferredEvents.isEmpty()) remainingMs else minOf(remainingMs, 20L)
            val event = delegate.pollEventBytes(pollMs, TimeUnit.MILLISECONDS)
            if (event != null) {
                val wire = event.decodeToString()
                if (hooks.shouldDeferEvent?.invoke(wire) == true) {
                    deferredEvents.addLast(event)
                } else {
                    hooks.onBeforeAccept?.invoke(wire)
                    return event
                }
            } else if (System.nanoTime() >= deadlineNanos) {
                return null
            }
        }
        return null
    }

    override fun close() {
        closed.set(true)
        delegate.close()
    }
}

internal fun CoreRuntimeActor.inFlightCounts(): InFlightCounts {
    fun field(name: String): Any = CoreRuntimeActor::class.java.getDeclaredField(name).apply {
        isAccessible = true
    }.get(this)!!
    val lock = field("state")
    return synchronized(lock) {
        val pending = field("pending") as Map<*, *>
        val hostWork = field("hostWork") as Map<*, *>
        val hostReplies = field("hostReplies") as Map<*, *>
        val cancelled = field("cancelled") as Set<*>
        InFlightCounts(
            pendingCount = pending.size,
            hostWorkCount = hostWork.values.sumOf { (it as Map<*, *>).size },
            hostRepliesCount = hostReplies.size,
            cancelledCount = cancelled.size,
        )
    }
}

internal fun parseCommandRequestId(command: String): Long =
    ReaderProtocolJson.parseToJsonElement(command).jsonObject["requestId"]!!.jsonPrimitive.content.toLong()

internal fun parseErrorEvent(wire: String): Pair<ReaderErrorCode, Long>? {
    val obj = ReaderProtocolJson.parseToJsonElement(wire).jsonObject
    if (obj["type"]?.jsonPrimitive?.content != "error") return null
    val event = ReaderProtocolJson.decodeFromString<ReaderM1ErrorEvent>(wire)
    return event.error.code to event.requestId
}

internal fun malformedHostErrorWrapHost(maxInjections: Int = 1): (StructuredHostCapabilities) -> StructuredHostCapabilities {
    val remaining = AtomicInteger(maxInjections)
    return { router ->
        object : StructuredHostCapabilities by router {
            override suspend fun replyStructured(
                capability: ReaderHostCapability,
                request: String,
                replyId: Long,
            ): CoreHostReply {
                if (capability == ReaderHostCapability.HTTP_EXECUTE && remaining.getAndDecrement() > 0) {
                    val operationId = ReaderProtocolJson.parseToJsonElement(request)
                        .jsonObject["operationId"]!!.jsonPrimitive.content.toLong()
                    // Accepted synchronously by JNI rc_runtime_send, then rejected asynchronously with INVALID_PARAMS.
                    return CoreHostReply.Json(
                        """{"protocolVersion":1,"requestId":$replyId,"method":"host.error","params":{"operationId":$operationId}}""",
                    )
                }
                return router.replyStructured(capability, request, replyId)
            }
        }
    }
}

internal suspend fun assertActorAndCoreClean(fixture: M2Loopback, actor: CoreRuntimeActor) {
    check(actor.inFlightCounts() == InFlightCounts(0, 0, 0, 0)) { actor.inFlightCounts() }
    val status = actor.call(ReaderM1.runtimeStatus, RuntimeStatusParams(includeCapacity = true))
    check(status.pendingHostOperationCount == 0L) { status }
    check(status.pendingHostOperations.isEmpty()) { status }
    check(status.activeRequestCount == 0L) { status }
    check(status.activeRequestIds.isEmpty()) { status }
    check(actor.http(fixture.origin + "/host/small").body == "ready")
}

internal suspend fun withActorFixture(
    wrapHost: (StructuredHostCapabilities) -> StructuredHostCapabilities = { it },
    hooks: CoreRuntimeHooks? = null,
    onReport: (Throwable) -> Unit = {},
    block: suspend (M2Loopback, CoreRuntimeActor, CopyOnWriteArrayList<Throwable>) -> Unit,
) {
    val home = m2Temp()
    M2Loopback().use { fixture ->
        val network = NetworkAndWebHost(File(home, "network"), FixtureWebEvaluator)
        val host = wrapHost(HostCapabilityRouter(SystemSurfaceHost(), network))
        val errors = CopyOnWriteArrayList<Throwable>()
        val dbDir = File(home, "library").apply { mkdirs() }
        val configJson = ReaderProtocolJson.encodeToString(
            ReaderRuntimeConfig(dataDirectory = dbDir.canonicalPath, freshStorageFormat = ReaderFreshStorageFormat.LIBRARY50),
        )
        val actor = CoreRuntimeActor.openWithBinding(
            bindingFactory = {
                val jni = JniCoreRuntimeBinding(ReaderCoreRuntime(configJson))
                if (hooks == null) jni else InterceptingCoreBinding(jni, hooks)
            },
            host = host,
            report = {
                errors.add(it)
                onReport(it)
            },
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

internal fun CoreRuntimeActor.submitHttp(url: String) = submit(
    ReaderM2.runtimeHostSmokeHttpExecute,
    M2HttpExecuteSmokeParams(params = M2HostHttpRequest(url = url)),
)

internal suspend fun CoreRuntimeActor.http(url: String) = submitHttp(url).await()
