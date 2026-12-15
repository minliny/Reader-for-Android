package io.reader.rebuild.core

import com.reader.core.ReaderCoreException
import com.reader.core.ReaderCoreRuntime
import java.io.Closeable
import com.reader.core.protocol.HostErrorParams
import com.reader.core.protocol.M2HostErrorCode
import com.reader.core.protocol.M2HostErrorDiagnostics
import com.reader.core.protocol.M2HostErrorParams
import com.reader.core.protocol.M2HostErrorPhase
import com.reader.core.protocol.ReaderCommandMethod
import com.reader.core.protocol.ReaderCoreError
import com.reader.core.protocol.ReaderErrorCode
import com.reader.core.protocol.ReaderHostCapability
import com.reader.core.protocol.ReaderM1
import com.reader.core.protocol.ReaderM1Error
import com.reader.core.protocol.ReaderM1ErrorEvent
import com.reader.core.protocol.ReaderM2
import com.reader.core.protocol.ReaderProtocolJson
import com.reader.core.protocol.ReaderRPC
import com.reader.core.protocol.ReaderRuntimeConfig
import com.reader.core.protocol.RuntimeSetHostCapabilitiesParams
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

internal data class RequestIdentity(val runtimeId: UUID, val requestId: Long)

internal interface CoreRuntimeBinding : Closeable {
    fun enableEventAcknowledgements()
    fun send(command: String)
    fun cancel(requestId: Long): Int
    fun pollEventBytes(timeout: Long, unit: TimeUnit): ByteArray?
    fun ackEvent(deliveryId: Long)
    fun completeHostRequestBytes(operationId: Long, metadataJson: String, bodyBytes: ByteArray, replyRequestId: Long)
    fun assetBegin(requestId: Long, operationId: Long, bytes: Long): Long
    fun assetWrite(requestId: Long, operationId: Long, assetId: Long, bytes: ByteArray): Long
    fun assetCommit(requestId: Long, operationId: Long, assetId: Long): Long
    fun assetReadChunk(requestId: Long, assetOperationId: Long, assetId: Long, offset: Long, limit: Int): ByteArray
    fun assetRelease(requestId: Long, assetOperationId: Long, assetId: Long)
}

internal class JniCoreRuntimeBinding(
    private val runtime: ReaderCoreRuntime,
) : CoreRuntimeBinding {
    override fun enableEventAcknowledgements() = runtime.enableEventAcknowledgements()
    override fun send(command: String) = runtime.send(command)
    override fun cancel(requestId: Long): Int = runtime.cancel(requestId)
    override fun pollEventBytes(timeout: Long, unit: TimeUnit): ByteArray? = runtime.pollEventBytes(timeout, unit)
    override fun ackEvent(deliveryId: Long) = runtime.ackEvent(deliveryId)
    override fun completeHostRequestBytes(
        operationId: Long,
        metadataJson: String,
        bodyBytes: ByteArray,
        replyRequestId: Long,
    ) = runtime.completeHostRequestBytes(operationId, metadataJson, bodyBytes, replyRequestId)
    override fun assetBegin(requestId: Long, operationId: Long, bytes: Long): Long =
        runtime.assetBegin(requestId, operationId, bytes)
    override fun assetWrite(requestId: Long, operationId: Long, assetId: Long, bytes: ByteArray): Long =
        runtime.assetWrite(requestId, operationId, assetId, bytes)
    override fun assetCommit(requestId: Long, operationId: Long, assetId: Long): Long =
        runtime.assetCommit(requestId, operationId, assetId)
    override fun assetReadChunk(
        requestId: Long,
        assetOperationId: Long,
        assetId: Long,
        offset: Long,
        limit: Int,
    ): ByteArray = runtime.assetReadChunk(requestId, assetOperationId, assetId, offset, limit)
    override fun assetRelease(requestId: Long, assetOperationId: Long, assetId: Long) =
        runtime.assetRelease(requestId, assetOperationId, assetId)
    override fun close() = runtime.close()
}

internal class RetiredControlTrackingOverflowException(
    val controlRequestId: Long,
    val evictedCount: Long,
    val watermark: Long,
    cause: Throwable,
) : IllegalStateException(
    "Retired cancelled control tracking overflow for controlRequestId=$controlRequestId " +
        "(evictedCount=$evictedCount, watermark=$watermark)",
    cause,
)

internal class CoreRejected(
    val detail: ReaderM1Error,
    val rawEvent: String? = null,
) : Exception(detail.message)

/** A page owns observation only. Its original operation owns settlement for the lifetime of the runtime. */
internal class PageObservation<R>(private val publish: (Result<R>) -> Unit) {
    private var active = true

    @Synchronized fun retire() { active = false }

    @Synchronized internal fun accept(result: Result<R>) {
        if (active) publish(result)
    }
}

internal class CoreOperation<R>(
    val identity: RequestIdentity,
    private val settlement: CompletableDeferred<R>,
) {
    suspend fun await(): R = settlement.await()
}

internal interface HostCapabilities {
    val available: Set<ReaderHostCapability>
    val extensions: List<String> get() = emptyList()
    /** Decode the generated host payload and return the generated completion or failure command. */
    suspend fun reply(capability: ReaderHostCapability, request: String, replyId: Long): String
    suspend fun replyWithAssets(capability: ReaderHostCapability, request: String, replyId: Long,
        assets: CoreMangaAssets): String = reply(capability, request, replyId)
    fun discardUnsent(capability: ReaderHostCapability, reply: String) = Unit
}

internal class HostCapabilityRouter(vararg providers: HostCapabilities) : StructuredHostCapabilities {
    private val routes = buildMap {
        for (provider in providers) {
            for (capability in provider.available) {
                check(put(capability, provider) == null) { "Duplicate Host capability" }
            }
        }
    }

    override val available: Set<ReaderHostCapability> = routes.keys
    override val extensions = providers.flatMap { it.extensions }.distinct().sorted()
    override suspend fun reply(capability: ReaderHostCapability, request: String, replyId: Long): String =
        routes.getValue(capability).reply(capability, request, replyId)
    override suspend fun replyStructured(capability: ReaderHostCapability, request: String, replyId: Long): CoreHostReply =
        when (val provider = routes.getValue(capability)) {
            is StructuredHostCapabilities -> provider.replyStructured(capability, request, replyId)
            else -> CoreHostReply.Json(provider.reply(capability, request, replyId))
        }
    override suspend fun replyWithAssets(capability: ReaderHostCapability, request: String, replyId: Long,
        assets: CoreMangaAssets): String = routes.getValue(capability).replyWithAssets(capability, request, replyId, assets)
    override fun discardUnsent(capability: ReaderHostCapability, reply: String) =
        routes.getValue(capability).discardUnsent(capability, reply)
}

@Serializable
private data class EventHeader(
    val protocolVersion: Int,
    val type: String,
    val requestId: Long,
    val deliveryId: Long? = null,
    val capability: ReaderHostCapability? = null,
    val operationId: Long? = null,
)

@Serializable
private data class CommandMethodHeader(val method: String)

internal class CoreRuntimeActor private constructor(
    private val binding: CoreRuntimeBinding,
    private val host: HostCapabilities,
    private val report: (Throwable) -> Unit,
) {
    val runtimeId: UUID = UUID.randomUUID()
    private val nextId = AtomicLong()
    private val state = Any()
    private val closed = CompletableDeferred<Unit>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pending = ConcurrentHashMap<RequestIdentity, Pending<*>>()
    private class HostReplyEntry(
        val original: RequestIdentity,
        var accepted: Boolean = false,
        var retiredOnCancel: Boolean = false,
    )

    // Core resumes the original command on accepted host.complete/host.error. Only
    // a rejected control command has a terminal under its own request identifier.
    private val hostReplies = ConcurrentHashMap<RequestIdentity, HostReplyEntry>()
    private val hostWork = mutableMapOf<RequestIdentity, MutableMap<Long, Job>>()
    private val cancelled = mutableSetOf<RequestIdentity>()
    private val retiredCancelledControls = ArrayDeque<RequestIdentity>()
    private var evictedRetiredControlCount = 0L
    private var evictedRetiredControlWatermark = 0L
    @Volatile private var closing = false
    @Volatile private var stopping = false
    private val consumer = scope.launch { consume() }

    fun <P, R> submit(rpc: ReaderRPC<P, R>, params: P, page: PageObservation<R>? = null): CoreOperation<R> =
        synchronized(state) {
            check(!closing && !stopping) { "Core runtime is closing" }
            val id = RequestIdentity(runtimeId, nextId.incrementAndGet())
            val owner = Pending(rpc, page)
            pending[id] = owner
            try {
                binding.send(rpc.encode(id.requestId, params))
            } catch (failure: Exception) {
                pending.remove(id, owner)
                throw failure
            }
            CoreOperation(id, owner.result)
        }

    suspend fun <P, R> call(rpc: ReaderRPC<P, R>, params: P): R = submit(rpc, params).await()

    fun cancelRead(identity: RequestIdentity) = synchronized(state) {
        require(identity.runtimeId == runtimeId)
        check(!closing)
        if (pending.containsKey(identity)) {
            cancelled.add(identity)
            binding.cancel(identity.requestId)
            hostWork[identity]?.values?.toList()?.forEach(Job::cancel)
        }
    }

    private fun consume() {
        try {
            while (!stopping) {
                val event = binding.pollEventBytes(2_000L, TimeUnit.MILLISECONDS) ?: continue
                accept(event.decodeToString())
            }
        } catch (failure: Exception) {
            if (!stopping) {
                synchronized(state) {
                    stopping = true
                    pending.values.forEach { it.result.completeExceptionally(failure) }
                }
                report(failure)
            }
        }
    }

    private fun accept(wire: String) {
        val event = ReaderProtocolJson.decodeFromString<EventHeader>(wire)
        check(event.protocolVersion == 1)
        if (event.requestId == 0L) {
            check(event.type == "error")
            val failure = rejected(wire)
            event.deliveryId?.let(binding::ackEvent)
            report(failure)
            return
        }
        val key = RequestIdentity(runtimeId, event.requestId)
        val owner = pending[key]
        val delivery = requireNotNull(event.deliveryId) { "Missing ACK identity in $wire" }
        when (event.type) {
            "result", "error" -> {
                if (owner == null) {
                    val failure = if (event.type == "error") rejected(wire)
                        else IllegalStateException("Unexpected terminal $key")
                    binding.ackEvent(delivery)
                    var deferredFailure: (() -> Unit)? = null
                    var reportedFailure: Throwable? = null
                    synchronized(state) {
                        val original = hostReplies.remove(key)?.original
                        if (original != null) {
                            if (!stopping && pending.containsKey(original) && original !in cancelled) {
                                hostWork.remove(original)?.values?.toList()?.forEach(Job::cancel)
                                // Leave pending[original] alive so Core's CANCELLED terminal settles it
                                // and clears Core's active host operation.
                                deferredFailure = cancelOrFailOriginalLocked(original, failure)
                                reportedFailure = failure
                            }
                        } else if (!retiredCancelledControls.remove(key)) {
                            reportedFailure =
                                if (evictedRetiredControlCount > 0L && key.requestId <= evictedRetiredControlWatermark) {
                                    RetiredControlTrackingOverflowException(
                                        controlRequestId = key.requestId,
                                        evictedCount = evictedRetiredControlCount,
                                        watermark = evictedRetiredControlWatermark,
                                        cause = failure,
                                    )
                                } else {
                                    failure
                                }
                        }
                    }
                    deferredFailure?.invoke()
                    reportedFailure?.let(report)
                } else {
                    val settle = owner.decode(wire, event.type == "error", key)
                    binding.ackEvent(delivery)
                    synchronized(state) {
                        pending.remove(key, owner)
                        val wasCancelled = cancelled.remove(key)
                        hostWork.remove(key)?.values?.toList()?.forEach(Job::cancel)
                        val iterator = hostReplies.entries.iterator()
                        while (iterator.hasNext()) {
                            val entry = iterator.next()
                            if (entry.value.original == key) {
                                if (wasCancelled) {
                                    if (entry.value.accepted) {
                                        recordRetiredCancelledControlLocked(entry.key)
                                        iterator.remove()
                                    } else {
                                        entry.value.retiredOnCancel = true
                                    }
                                } else {
                                    iterator.remove()
                                }
                            }
                        }
                    }
                    settle()
                }
            }
            "host.request" -> {
                val capability = requireNotNull(event.capability)
                val operationId = requireNotNull(event.operationId)
                startHostWork(key, capability, operationId, wire, delivery)
            }
            else -> {
                binding.ackEvent(delivery)
                report(IllegalStateException("Unhandled Core event ${event.type} for $key"))
            }
        }
    }

    private fun startHostWork(original: RequestIdentity, capability: ReaderHostCapability, operationId: Long,
        wire: String, delivery: Long) = synchronized(state) {
        if (!stopping) {
            // ACK releases the event after taking ownership of its copied payload. The
            // original RPC still owns settlement and can retire its physical work.
            binding.ackEvent(delivery)
            if (pending.containsKey(original) && original !in cancelled) {
                val work = hostWork.getOrPut(original) { mutableMapOf() }
                check(operationId !in work) { "Duplicate Host operation" }
                val job = scope.launch(start = CoroutineStart.LAZY) { replyToHost(original, capability, operationId, wire) }
                work[operationId] = job
                job.invokeOnCompletion {
                    synchronized(state) {
                        work.remove(operationId, job)
                        if (work.isEmpty()) hostWork.remove(original, work)
                    }
                }
                job.start()
            }
        }
    }

    /** Caller must hold [state]. */
    private fun recordRetiredCancelledControlLocked(controlKey: RequestIdentity) {
        if (controlKey in retiredCancelledControls) return
        if (retiredCancelledControls.size >= MAX_RETIRED_CANCELLED_CONTROLS) {
            val evicted = retiredCancelledControls.removeFirst()
            evictedRetiredControlCount++
            evictedRetiredControlWatermark = maxOf(evictedRetiredControlWatermark, evicted.requestId)
        }
        retiredCancelledControls.addLast(controlKey)
    }

    private fun onHostReplyAccepted(key: RequestIdentity) = synchronized(state) {
        val entry = hostReplies[key] ?: return@synchronized
        if (entry.retiredOnCancel) {
            hostReplies.remove(key)
            recordRetiredCancelledControlLocked(key)
        } else {
            entry.accepted = true
        }
    }

    /** Caller must hold [state]. Returns a local failure callback only when `binding.cancel` itself throws. */
    private fun cancelOrFailOriginalLocked(
        original: RequestIdentity,
        failure: Throwable,
    ): (() -> Unit)? {
        cancelled.add(original)
        return try {
            binding.cancel(original.requestId)
            null
        } catch (_: Throwable) {
            cancelled.remove(original)
            hostReplies.entries.removeAll { it.value.original == original }
            val removed = pending.remove(original)
            if (removed != null) {
                { removed.result.completeExceptionally(failure) }
            } else {
                null
            }
        }
    }

    private fun handleSendRejection(
        key: RequestIdentity,
        original: RequestIdentity,
        failure: Throwable,
        alwaysReport: Boolean,
    ) {
        var deferredFailure: (() -> Unit)? = null
        var shouldReport = false
        synchronized(state) {
            hostReplies.remove(key)
            if (!stopping && pending.containsKey(original) && original !in cancelled) {
                deferredFailure = cancelOrFailOriginalLocked(original, failure)
                shouldReport = alwaysReport || deferredFailure != null
            }
        }
        deferredFailure?.invoke()
        if (shouldReport) report(failure)
    }

    private fun sendHostErrorCommand(errorKey: RequestIdentity, original: RequestIdentity, hostError: String) {
        try {
            binding.send(hostError)
            onHostReplyAccepted(errorKey)
        } catch (sendFailure: Exception) {
            handleSendRejection(errorKey, original, sendFailure, alwaysReport = false)
        }
    }

    private sealed interface HttpFailureAction {
        data object Drop : HttpFailureAction
        data class ReportAndMaybeFail(val deferredFailure: (() -> Unit)?, val failure: Throwable) : HttpFailureAction
        data class SendHostError(val errorKey: RequestIdentity, val errorId: Long, val status: Int) : HttpFailureAction
    }

    private suspend fun replyToHost(original: RequestIdentity, capability: ReaderHostCapability, operationId: Long,
        wire: String) {
        val id = nextId.incrementAndGet()
        val completion = try {
            if (capability == ReaderHostCapability.MANGA_RESOURCE_TRANSFER) {
                CoreHostReply.Json(host.replyWithAssets(capability, wire, id, CoreMangaAssets(binding, original, operationId)))
            } else if (host is StructuredHostCapabilities) {
                host.replyStructured(capability, wire, id)
            } else {
                CoreHostReply.Json(host.reply(capability, wire, id))
            }
        } catch (_: CancellationException) {
            return
        } catch (failure: Exception) {
            CoreHostReply.Json(ReaderM1.hostError.encode(id, HostErrorParams(operationId,
                ReaderCoreError(ReaderErrorCode.INTERNAL, failure.message ?: "Host request failed", false))))
        }
        var delivered = false
        try {
            val key = RequestIdentity(runtimeId, id)
            val canDispatch = synchronized(state) {
                if (!stopping && pending.containsKey(original) && original !in cancelled) {
                    hostReplies[key] = HostReplyEntry(original)
                    true
                } else {
                    false
                }
            }
            if (canDispatch) {
                when (completion) {
                    is CoreHostReply.Json -> {
                        val isHttpComplete = capability == ReaderHostCapability.HTTP_EXECUTE &&
                            !isHostErrorCommand(completion.command)
                        if (isHttpComplete) {
                            delivered = deliverHttpReply(original, key, operationId) {
                                binding.send(completion.command)
                            }
                        } else {
                            try {
                                binding.send(completion.command)
                                onHostReplyAccepted(key)
                                delivered = true
                            } catch (failure: Exception) {
                                handleSendRejection(
                                    key = key,
                                    original = original,
                                    failure = failure,
                                    alwaysReport = capability != ReaderHostCapability.HTTP_EXECUTE,
                                )
                            }
                        }
                    }
                    is CoreHostReply.RawHttp -> {
                        delivered = deliverHttpReply(original, key, completion.completion.operationId) {
                            binding.completeHostRequestBytes(
                                completion.completion.operationId,
                                completion.completion.metadataJson,
                                completion.completion.bodyBytes,
                                id,
                            )
                        }
                    }
                }
            }
        } finally {
            if (!delivered && completion is CoreHostReply.Json) host.discardUnsent(capability, completion.command)
        }
    }

    private fun deliverHttpReply(
        original: RequestIdentity,
        initialKey: RequestIdentity,
        operationId: Long,
        dispatch: () -> Unit,
    ): Boolean {
        try {
            dispatch()
            onHostReplyAccepted(initialKey)
            return true
        } catch (failure: ReaderCoreException) {
            val action = synchronized(state) {
                hostReplies.remove(initialKey)
                if (stopping || original in cancelled || !pending.containsKey(original)) {
                    HttpFailureAction.Drop
                } else {
                    when (val status = failure.status()) {
                        STATUS_INVALID_COMMAND, STATUS_BUSY, STATUS_RESOURCE_EXHAUSTED -> {
                            val errorId = nextId.incrementAndGet()
                            val errorKey = RequestIdentity(runtimeId, errorId)
                            hostReplies[errorKey] = HostReplyEntry(original)
                            HttpFailureAction.SendHostError(errorKey, errorId, status)
                        }
                        // STATUS_PROTOCOL_ERROR (4) and other terminal send failures cancel the live Core operation and report once.
                        else -> {
                            val deferredFailure = cancelOrFailOriginalLocked(original, failure)
                            HttpFailureAction.ReportAndMaybeFail(deferredFailure, failure)
                        }
                    }
                }
            }
            when (action) {
                HttpFailureAction.Drop -> Unit
                is HttpFailureAction.ReportAndMaybeFail -> {
                    action.deferredFailure?.invoke()
                    report(action.failure)
                }
                is HttpFailureAction.SendHostError -> {
                    val hostError = buildHttpRejectionHostError(
                        operationId = operationId,
                        errorId = action.errorId,
                        status = action.status,
                        failure = failure,
                    )
                    sendHostErrorCommand(action.errorKey, original, hostError)
                }
            }
            return false
        } catch (failure: Exception) {
            handleSendRejection(initialKey, original, failure, alwaysReport = true)
            return false
        }
    }

    private fun buildHttpRejectionHostError(
        operationId: Long,
        errorId: Long,
        status: Int,
        failure: ReaderCoreException,
    ): String {
        val diagnostic = failure.lastError()?.message()?.takeIf { it.isNotBlank() }
            ?: failure.message?.takeIf { it.isNotBlank() }
            ?: "Host HTTP response rejected by Core"
        val isBusy = status == STATUS_BUSY
        val category = if (isBusy) "HOST_HTTP_RESPONSE_BUSY" else "HOST_HTTP_RESPONSE_INVALID"
        val details = buildJsonObject {
            put("category", JsonPrimitive(category))
        }
        return ReaderM2.hostError.encode(
            errorId,
            M2HostErrorParams(
                operationId = operationId,
                error = ReaderCoreError(
                    code = if (isBusy) ReaderErrorCode.BUSY else ReaderErrorCode.INTERNAL,
                    message = diagnostic,
                    retryable = isBusy,
                    details = details,
                ),
                diagnostics = M2HostErrorDiagnostics(
                    code = if (isBusy) M2HostErrorCode.INTERNAL else M2HostErrorCode.INVALID_RESPONSE,
                    phase = if (isBusy) M2HostErrorPhase.RUNTIME else M2HostErrorPhase.RESPONSE,
                    message = diagnostic,
                    details = details,
                ),
            ),
        )
    }

    suspend fun close() = withContext(NonCancellable + Dispatchers.IO) {
        val unsettled = synchronized(state) {
            if (closing) null else {
                closing = true
                pending.values.map { it.result }
            }
        }
        if (unsettled == null) {
            closed.await()
        } else {
            try {
                withTimeoutOrNull(5_000) { unsettled.joinAll() }
                val hostOperations = synchronized(state) {
                    stopping = true
                    hostWork.values.flatMap { it.values }.also { hostWork.clear() }
                }
                hostOperations.forEach(Job::cancel)
                binding.close()
                consumer.join()
                hostOperations.joinAll()
                scope.cancel()
                pending.values.forEach { it.result.completeExceptionally(IllegalStateException("Core runtime closed")) }
                synchronized(state) {
                    pending.clear()
                    hostReplies.clear()
                    cancelled.clear()
                    retiredCancelledControls.clear()
                }
            } finally {
                closed.complete(Unit)
            }
        }
    }

    private class Pending<R>(private val rpc: ReaderRPC<*, R>, private val page: PageObservation<R>?) {
        val result = CompletableDeferred<R>()

        fun decode(wire: String, error: Boolean, key: RequestIdentity): () -> Unit {
            val decoded = runCatching {
                if (error) throw rejected(wire)
                val reply = rpc.decode(wire)
                check(reply.protocolVersion == 1 && reply.requestId == key.requestId && reply.type == "result")
                reply.data
            }
            return {
                decoded.fold(result::complete, result::completeExceptionally)
                runCatching { page?.accept(decoded) }
            }
        }
    }

    companion object {
        private const val STATUS_INVALID_COMMAND = 3
        private const val STATUS_PROTOCOL_ERROR = 4
        private const val STATUS_BUSY = 5
        private const val STATUS_RESOURCE_EXHAUSTED = 6
        internal const val MAX_RETIRED_CANCELLED_CONTROLS = 64

        private fun isHostErrorCommand(command: String): Boolean =
            runCatching {
                ReaderProtocolJson.decodeFromString<CommandMethodHeader>(command).method ==
                    ReaderCommandMethod.HOST_ERROR.wireValue
            }.getOrDefault(false)

        private fun rejected(wire: String) = CoreRejected(
            ReaderProtocolJson.decodeFromString<ReaderM1ErrorEvent>(wire).error,
            wire,
        )

        suspend fun open(config: ReaderRuntimeConfig, host: HostCapabilities, report: (Throwable) -> Unit): CoreRuntimeActor =
            openWithBinding(
                bindingFactory = { JniCoreRuntimeBinding(ReaderCoreRuntime(ReaderProtocolJson.encodeToString(config))) },
                host = host,
                report = report,
            )

        internal suspend fun openWithBinding(
            bindingFactory: () -> CoreRuntimeBinding,
            host: HostCapabilities,
            report: (Throwable) -> Unit,
        ): CoreRuntimeActor {
            var opened: CoreRuntimeActor? = null
            try {
                return withContext(Dispatchers.IO) {
                    check(ReaderCoreRuntime.abiVersion() == 1)
                    check(ReaderCoreRuntime.deliveryCapabilities() and ReaderCoreRuntime.DELIVERY_JSON_ACK != 0)
                    val binding = bindingFactory()
                    try { binding.enableEventAcknowledgements() } catch (failure: Throwable) {
                        binding.close()
                        throw failure
                    }
                    val runtime = CoreRuntimeActor(
                        binding = binding,
                        host = host,
                        report = report,
                    )
                    opened = runtime
                    val manifest = runtime.call(ReaderM1.runtimeSetHostCapabilities, RuntimeSetHostCapabilitiesParams(
                        capabilities = host.available.sortedBy { it.wireValue }, platform = "android",
                        extensions = host.extensions.takeUnless { it.isEmpty() },
                    ))
                    check(manifest.applied && manifest.capabilities == host.available.size.toLong() && manifest.lanes == 0L)
                    runtime
                }
            } catch (failure: Throwable) {
                opened?.close()
                throw failure
            }
        }
    }
}
