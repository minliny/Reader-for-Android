package io.reader.rebuild.core

import com.reader.core.ReaderCoreException
import com.reader.core.ReaderCoreRuntime
import com.reader.core.protocol.HostErrorParams
import com.reader.core.protocol.M2HostErrorCode
import com.reader.core.protocol.M2HostErrorDiagnostics
import com.reader.core.protocol.M2HostErrorParams
import com.reader.core.protocol.M2HostErrorPhase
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

internal class CoreRuntimeActor private constructor(
    private val binding: ReaderCoreRuntime,
    private val host: HostCapabilities,
    private val onRawHttpCompletion: ((RawHttpCompletion) -> Unit)?,
    private val report: (Throwable) -> Unit,
) {
    val runtimeId: UUID = UUID.randomUUID()
    private val nextId = AtomicLong()
    private val state = Any()
    private val closed = CompletableDeferred<Unit>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pending = ConcurrentHashMap<RequestIdentity, Pending<*>>()
    // Core resumes the original command on accepted host.complete/host.error. Only
    // a rejected control command has a terminal under its own request identifier.
    private val hostReplies = ConcurrentHashMap<RequestIdentity, RequestIdentity>()
    private val hostWork = mutableMapOf<RequestIdentity, MutableMap<Long, Job>>()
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
            binding.cancel(identity.requestId)
            hostWork[identity]?.values?.toList()?.forEach(Job::cancel)
        }
    }

    private fun consume() {
        try {
            while (!stopping) {
                val event = binding.pollEventBytes(2, TimeUnit.SECONDS) ?: continue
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
                    val original = hostReplies.remove(key)
                    val failure = if (event.type == "error") rejected(wire)
                        else IllegalStateException("Unexpected terminal $key")
                    binding.ackEvent(delivery)
                    if (original != null) {
                        cancelHostWork(original)
                        pending.remove(original)?.result?.completeExceptionally(failure)
                    }
                    else report(failure)
                } else {
                    val settle = owner.decode(wire, event.type == "error", key)
                    binding.ackEvent(delivery)
                    pending.remove(key, owner)
                    cancelHostWork(key)
                    try {
                        settle()
                    } finally {
                        hostReplies.entries.removeAll { it.value == key }
                    }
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
            if (pending.containsKey(original)) {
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

    private fun cancelHostWork(original: RequestIdentity) = synchronized(state) {
        hostWork.remove(original)?.values?.toList()?.forEach(Job::cancel)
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
            synchronized(state) {
                if (!stopping) {
                    if (pending.containsKey(original)) {
                        val key = RequestIdentity(runtimeId, id)
                        hostReplies[key] = original
                        try {
                            when (completion) {
                                is CoreHostReply.Json -> binding.send(completion.command)
                                is CoreHostReply.RawHttp -> deliverRawHttp(
                                    original = original,
                                    initialKey = key,
                                    initialId = id,
                                    completion = completion.completion,
                                )
                            }
                            delivered = true
                        } catch (failure: Exception) {
                            hostReplies.remove(key)
                            pending.remove(original)?.result?.completeExceptionally(failure)
                            throw failure
                        }
                    }
                }
            }
        } catch (failure: Exception) {
            report(failure)
        } finally {
            if (!delivered && completion is CoreHostReply.Json) host.discardUnsent(capability, completion.command)
        }
    }

    private fun deliverRawHttp(
        original: RequestIdentity,
        initialKey: RequestIdentity,
        initialId: Long,
        completion: RawHttpCompletion,
    ) {
        onRawHttpCompletion?.invoke(completion)
        try {
            binding.completeHostRequestBytes(
                completion.operationId,
                completion.metadataJson,
                completion.bodyBytes,
                initialId,
            )
        } catch (failure: ReaderCoreException) {
            if ((failure.status() == STATUS_INVALID_COMMAND || failure.status() == STATUS_RESOURCE_EXHAUSTED) &&
                pending.containsKey(original)
            ) {
                hostReplies.remove(initialKey)
                val errorId = nextId.incrementAndGet()
                val errorKey = RequestIdentity(runtimeId, errorId)
                val diagnostic = failure.lastError()?.message()?.takeIf { it.isNotBlank() }
                    ?: failure.message?.takeIf { it.isNotBlank() }
                    ?: "Host HTTP response rejected by Core"
                val details = buildJsonObject {
                    put("category", JsonPrimitive("HOST_HTTP_RESPONSE_INVALID"))
                }
                hostReplies[errorKey] = original
                try {
                    binding.send(
                        ReaderM2.hostError.encode(
                            errorId,
                            M2HostErrorParams(
                                operationId = completion.operationId,
                                error = ReaderCoreError(
                                    code = ReaderErrorCode.INTERNAL,
                                    message = diagnostic,
                                    retryable = false,
                                    details = details,
                                ),
                                diagnostics = M2HostErrorDiagnostics(
                                    code = M2HostErrorCode.INVALID_RESPONSE,
                                    phase = M2HostErrorPhase.RESPONSE,
                                    message = diagnostic,
                                    details = details,
                                ),
                            ),
                        ),
                    )
                } catch (sendFailure: Exception) {
                    hostReplies.remove(errorKey)
                    throw sendFailure
                }
            } else {
                throw failure
            }
        }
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
                pending.clear()
                hostReplies.clear()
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
        private const val STATUS_RESOURCE_EXHAUSTED = 6

        private fun rejected(wire: String) = CoreRejected(
            ReaderProtocolJson.decodeFromString<ReaderM1ErrorEvent>(wire).error,
            wire,
        )

        suspend fun open(config: ReaderRuntimeConfig, host: HostCapabilities, report: (Throwable) -> Unit): CoreRuntimeActor =
            open(config, host, null, report)

        suspend fun open(
            config: ReaderRuntimeConfig,
            host: HostCapabilities,
            onRawHttpCompletion: ((RawHttpCompletion) -> Unit)?,
            report: (Throwable) -> Unit,
        ): CoreRuntimeActor {
            var opened: CoreRuntimeActor? = null
            try {
                return withContext(Dispatchers.IO) {
                    check(ReaderCoreRuntime.abiVersion() == 1)
                    check(ReaderCoreRuntime.deliveryCapabilities() and ReaderCoreRuntime.DELIVERY_JSON_ACK != 0)
                    val binding = ReaderCoreRuntime(ReaderProtocolJson.encodeToString(config))
                    try { binding.enableEventAcknowledgements() } catch (failure: Throwable) {
                        binding.close()
                        throw failure
                    }
                    val runtime = CoreRuntimeActor(binding, host, onRawHttpCompletion, report)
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
