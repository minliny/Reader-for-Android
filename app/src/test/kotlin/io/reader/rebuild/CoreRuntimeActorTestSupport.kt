package io.reader.rebuild

import io.reader.rebuild.core.CoreRuntimeActor
import io.reader.rebuild.core.CoreRuntimeBinding
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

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
