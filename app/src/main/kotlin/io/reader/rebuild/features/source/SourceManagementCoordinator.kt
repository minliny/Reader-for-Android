package io.reader.rebuild.features.source

import com.reader.core.protocol.EmptyParams
import com.reader.core.protocol.M2EmptyParams
import com.reader.core.protocol.M2HostErrorCode
import com.reader.core.protocol.M2ReadingOperationBinding
import com.reader.core.protocol.M2RuleSubData
import com.reader.core.protocol.M2RuleSubKeyParams
import com.reader.core.protocol.M2RuleSubPutParams
import com.reader.core.protocol.M2RuleSubUpdateApplyParams
import com.reader.core.protocol.M2RuleSubUpdateChangeKind
import com.reader.core.protocol.M2RuleSubUpdatePreviewData
import com.reader.core.protocol.M2RuleSubUpdatePreviewExpected
import com.reader.core.protocol.M2RuleSubUpdatePreviewParams
import com.reader.core.protocol.M2RulesMutation
import com.reader.core.protocol.M2RulesMutationApplyParams
import com.reader.core.protocol.M2RulesMutationQueryParams
import com.reader.core.protocol.M2RulesMutationReceipt
import com.reader.core.protocol.M2RulesMutationReceiptSourceImport
import com.reader.core.protocol.M2RulesMutationReceiptSourceDelete
import com.reader.core.protocol.M2RulesMutationReceiptSourceUpdate
import com.reader.core.protocol.M2RulesMutationRuleSubDelete
import com.reader.core.protocol.M2RulesMutationRuleSubPut
import com.reader.core.protocol.M2RulesMutationRuleSubUpdateApplyV1
import com.reader.core.protocol.M2RulesMutationSourceDelete
import com.reader.core.protocol.M2RulesMutationSourceImport
import com.reader.core.protocol.M2RulesMutationSourceUpdate
import com.reader.core.protocol.M2SourceCheckReportClearParams
import com.reader.core.protocol.M2SourceCheckRunParams
import com.reader.core.protocol.M2SourceCheckRunParamsLevelsItem
import com.reader.core.protocol.M2SourceCheckRunParamsMode
import com.reader.core.protocol.M2SourceCheckRunParamsReportVersion
import com.reader.core.protocol.M2SourceDeleteParams
import com.reader.core.protocol.M2SourceGroupCatalogParams
import com.reader.core.protocol.M2SourceGroupMutateParamsAction
import com.reader.core.protocol.M2SourceImportParams
import com.reader.core.protocol.M2SourceListEntry
import com.reader.core.protocol.M2SourceListParams
import com.reader.core.protocol.M2SourceListParamsCheckReportVersion
import com.reader.core.protocol.M2SourceUpdateParams
import com.reader.core.protocol.ReaderM1
import com.reader.core.protocol.ReaderM2
import com.reader.core.protocol.ReaderProtocolJson
import io.reader.rebuild.core.CoreRuntimeActor
import io.reader.rebuild.host.network.NetworkAndWebHost
import io.reader.rebuild.host.network.NetworkHostFailure
import io.reader.rebuild.host.network.SourceLoginSession
import java.net.URI
import java.util.UUID
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

internal data class SourceImportPreview(val input: M2SourceImportParams, val existing: M2SourceListEntry?)
internal data class SourceImportRejection(
    val index: Long, val sourceId: String?, val name: String?, val reason: String,
)
internal data class SourceImportPreflight(
    val accepted: List<SourceImportPreview>, val rejected: List<SourceImportRejection>,
)
internal data class PendingSourceOperation(val operationId: String, val generation: Long)
internal class SourceOperationUnresolved(val original: M2RulesMutationApplyParams, cause: Throwable) :
    IllegalStateException("The original source operation requires verification", cause)

internal data class SourceGroupMutationOutcome(
    val action: M2SourceGroupMutateParamsAction,
    val groupId: String,
    val affectedSourceIds: List<String>,
    val receipts: List<M2RulesMutationReceipt>,
)

internal class SourceManagementCoordinator(
    private val core: CoreRuntimeActor,
    private val network: NetworkAndWebHost,
) {
    private val writes = Mutex()
    private var pending: M2RulesMutationApplyParams? = null
    private val unresolved = MutableStateFlow<PendingSourceOperation?>(null)
    val unresolvedOperation = unresolved.asStateFlow()

    private val tasks = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val imports = MutableStateFlow(SourceImportBatch())
    val importBatch = imports.asStateFlow()
    private val checks = MutableStateFlow(SourceCheckBatch())
    val checkBatch = checks.asStateFlow()

    fun close() = tasks.cancel()

    suspend fun list(params: M2SourceListParams = M2SourceListParams()) = core.call(ReaderM2.sourceList, params)
    suspend fun groups() = core.call(ReaderM2.sourceGroupCatalog, M2SourceGroupCatalogParams())
    suspend fun groupMembers(groupId: String, enabledOnly: Boolean = false): List<M2SourceListEntry> {
        val members = groups().memberships.filter { it.groupId == groupId }.map { it.sourceId }.toSet()
        return list(M2SourceListParams(enabledOnly = enabledOnly)).sources.filter { it.sourceId in members }
    }

    suspend fun previewImportUrl(url: String, timeoutMs: Long = 15_000): List<SourceImportPreview> =
        preflightImportUrl(url, timeoutMs).accepted

    suspend fun preflightImportUrl(url: String, timeoutMs: Long = 15_000): SourceImportPreflight =
        preflightImport(network.fetchDocumentText(url, timeoutMs = timeoutMs))

    suspend fun previewImport(document: String): List<SourceImportPreview> {
        val preflight = preflightImport(document)
        require(preflight.rejected.isEmpty()) {
            "Rejected ${preflight.rejected.size} source rule(s): ${preflight.rejected.first().reason}"
        }
        return preflight.accepted
    }

    suspend fun preflightImport(document: String): SourceImportPreflight = withContext(Dispatchers.Default) {
        require(document.length <= 8 * 1024 * 1024)
        val parsed = ReaderProtocolJson.parseToJsonElement(document)
        val records: List<kotlinx.serialization.json.JsonElement> = when (parsed) {
            is JsonObject -> listOf(parsed)
            is JsonArray -> parsed
            else -> error("A source document must contain one or more rule objects")
        }
        require(records.size in 1..10_000)
        val current = list().sources.associateBy { it.sourceId }
        val accepted = mutableListOf<SourceImportPreview>()
        val rejected = mutableListOf<SourceImportRejection>()
        val seen = mutableSetOf<String>()
        records.forEachIndexed { index, element ->
            val input = element as? JsonObject
            if (input == null) {
                rejected += SourceImportRejection(index.toLong(), null, null, "规则项不是 JSON 对象")
                return@forEachIndexed
            }
            val url = input.sourceText("bookSourceUrl")?.trim().orEmpty()
            val name = input.sourceText("bookSourceName")?.trim().orEmpty()
            val reason = when {
                url.isEmpty() -> "缺少 bookSourceUrl"
                name.isEmpty() -> "缺少 bookSourceName"
                !validImportUrl(url) -> "bookSourceUrl 必须是 http/https 地址"
                !seen.add(url) -> "bookSourceUrl 重复"
                else -> null
            }
            if (reason != null) {
                rejected += SourceImportRejection(index.toLong(), url.takeIf(String::isNotEmpty),
                    name.takeIf(String::isNotEmpty), reason)
            } else {
                val params = M2SourceImportParams(sourceId = url, name = name, bookSource = input)
                accepted += SourceImportPreview(params, current[url])
            }
        }
        SourceImportPreflight(accepted, rejected)
    }

    private fun validImportUrl(value: String): Boolean = runCatching {
        val base = value.substringBefore('#').trim()
        val uri = URI(base)
        uri.scheme?.lowercase() in setOf("http", "https") && !uri.host.isNullOrBlank() &&
            uri.userInfo == null && base.none(Char::isWhitespace)
    }.getOrDefault(false)

    fun beginImport(previews: List<SourceImportPreview>): Long? {
        require(previews.isNotEmpty() && previews.all { it.existing == null })
        val previous = imports.value
        if (previous.running || previous.pendingOperationId != null || unresolved.value != null) return null
        val id = previous.id + 1
        if (!imports.compareAndSet(previous, SourceImportBatch(id = id, total = previews.size, running = true))) return null
        tasks.launch {
            try {
                for (preview in previews) {
                    val applied = try {
                        importSource(preview) is M2RulesMutationReceiptSourceImport
                    } catch (failure: SourceOperationUnresolved) {
                        imports.update { it.copy(pendingOperationId = failure.original.operationId) }
                        break
                    } catch (failure: CancellationException) {
                        throw failure
                    } catch (_: Exception) {
                        false
                    }
                    recordImport(applied)
                }
            } finally {
                imports.update { it.copy(running = false) }
            }
        }
        return id
    }

    private fun recordImport(applied: Boolean) {
        imports.update {
            it.copy(
                completed = it.completed + if (applied) 1 else 0,
                failed = it.failed + if (applied) 0 else 1,
                pendingOperationId = null,
            )
        }
    }

    suspend fun importSource(preview: SourceImportPreview): M2RulesMutationReceipt {
        require(preview.existing == null && preview.input.expectedVersion == null)
        val source = requireNotNull(preview.input.sourceId)
        return apply(M2RulesMutationSourceImport(params = preview.input)) {
            check(list(M2SourceListParams(sourceId = source)).sources.isEmpty()) { "Import preview is stale" }
        }
    }

    suspend fun edit(input: M2SourceImportParams, expectedVersion: String): M2RulesMutationReceipt {
        require(!input.sourceId.isNullOrBlank() && expectedVersion.matches(Regex("[a-f0-9]{64}")))
        require(input.expectedVersion == null || input.expectedVersion == expectedVersion)
        check("source.import.conditional.v1" in core.call(ReaderM1.coreInfo, EmptyParams()).capabilities)
        return apply(M2RulesMutationSourceImport(params = input.copy(expectedVersion = expectedVersion)))
    }

    suspend fun setEnabled(sourceId: String, enabled: Boolean): M2RulesMutationReceipt {
        return apply(M2RulesMutationSourceUpdate(params = M2SourceUpdateParams(sourceId, enabled)))
    }

    suspend fun delete(sourceIds: List<String>): M2RulesMutationReceipt {
        require(sourceIds.isNotEmpty() && sourceIds.distinct().size == sourceIds.size)
        return apply(M2RulesMutationSourceDelete(params = M2SourceDeleteParams(sourceIds)))
    }

    suspend fun bulkSetEnabled(sourceIds: List<String>, enabled: Boolean): List<M2RulesMutationReceipt> {
        require(sourceIds.isNotEmpty() && sourceIds.distinct().size == sourceIds.size)
        return sourceIds.map { setEnabled(it, enabled) }
    }

    suspend fun createGroup(
        name: String,
        sourceIds: List<String>,
    ): SourceGroupMutationOutcome {
        require(sourceIds.isNotEmpty() && sourceIds.distinct().size == sourceIds.size) {
            "A derived source group requires at least one selected source"
        }
        val normalized = requireNotNull(normalizeGroupName(name))
        val catalog = groups()
        require(catalog.groups.none { it.name == normalized }) { "A source group with this name already exists" }
        val receipts = moveToGroupName(sourceIds, normalized)
        val groupId = requireNotNull(groups().groups.singleOrNull { it.name == normalized }?.groupId)
        return SourceGroupMutationOutcome(
            M2SourceGroupMutateParamsAction.CREATE, groupId, sourceIds, receipts,
        )
    }

    suspend fun renameGroup(groupId: String, name: String): SourceGroupMutationOutcome {
        val catalog = groups()
        val group = requireNotNull(catalog.groups.singleOrNull { it.groupId == groupId }) {
            "Source group no longer exists"
        }
        val normalized = requireNotNull(normalizeGroupName(name))
        require(catalog.groups.none { it.groupId != groupId && it.name == normalized }) {
            "A source group with this name already exists"
        }
        val sourceIds = catalog.memberships.filter { it.groupId == groupId }.map { it.sourceId }
        require(sourceIds.isNotEmpty()) { "Derived source groups require at least one member" }
        val receipts = moveToGroupName(sourceIds, normalized)
        val updatedGroupId = requireNotNull(groups().groups.singleOrNull { it.name == normalized }?.groupId)
        return SourceGroupMutationOutcome(
            M2SourceGroupMutateParamsAction.RENAME,
            updatedGroupId,
            sourceIds,
            receipts,
        )
    }

    suspend fun deleteGroup(groupId: String, targetGroupId: String = ""): SourceGroupMutationOutcome {
        val catalog = groups()
        require(catalog.groups.any { it.groupId == groupId }) { "Source group no longer exists" }
        val targetName = if (targetGroupId.isEmpty()) "" else requireNotNull(
            catalog.groups.singleOrNull { it.groupId == targetGroupId },
        ) { "Target source group no longer exists" }.name
        val sourceIds = catalog.memberships.filter { it.groupId == groupId }.map { it.sourceId }
        require(sourceIds.isNotEmpty()) { "Derived source groups require at least one member" }
        return SourceGroupMutationOutcome(
            M2SourceGroupMutateParamsAction.DELETE,
            groupId,
            sourceIds,
            moveToGroupName(sourceIds, targetName),
        )
    }

    suspend fun moveSources(sourceIds: List<String>, targetGroupId: String): SourceGroupMutationOutcome {
        require(sourceIds.isNotEmpty() && sourceIds.distinct().size == sourceIds.size)
        require(targetGroupId == targetGroupId.trim())
        val catalog = groups()
        val targetName = if (targetGroupId.isEmpty()) "" else requireNotNull(
            catalog.groups.singleOrNull { it.groupId == targetGroupId },
        ) { "Target source group no longer exists" }.name
        return SourceGroupMutationOutcome(
            M2SourceGroupMutateParamsAction.ASSIGN,
            targetGroupId,
            sourceIds,
            moveToGroupName(sourceIds, targetName),
        )
    }

    private fun normalizeGroupName(name: String): String? {
        val value = name.trim()
        require(value.isEmpty() || value.length <= 32) { "Source group name is too long" }
        require(value !in setOf("全部分组", "未分组")) { "Source group name is reserved" }
        return value.takeIf(String::isNotEmpty)
    }

    private suspend fun moveToGroupName(
        sourceIds: List<String>,
        groupName: String,
    ): List<M2RulesMutationReceipt> {
        val byId = list().sources.associateBy { it.sourceId }
        val ordered = sourceIds.map { sourceId ->
            requireNotNull(byId[sourceId]) { "Source $sourceId no longer exists" }
        }
        return ordered.map { source ->
            val raw = requireNotNull(source.bookSource) { "Source ${source.sourceId} has no editable rule document" }
            val version = requireNotNull(source.sourceVersion) { "Source ${source.sourceId} has no version" }
            val updated = if (groupName.isEmpty()) {
                JsonObject(raw - "bookSourceGroup")
            } else {
                buildJsonObject {
                    raw.forEach { (key, value) -> put(key, value) }
                    put("bookSourceGroup", JsonPrimitive(groupName))
                }
            }
            apply(M2RulesMutationSourceImport(params = M2SourceImportParams(
                sourceId = source.sourceId,
                name = source.name,
                bookSource = updated,
                expectedVersion = version,
            )))
        }
    }

    suspend fun check(params: M2SourceCheckRunParams) = core.call(ReaderM2.sourceCheckRun, params)

    fun beginCheck(
        entries: List<M2SourceListEntry>,
        levels: List<M2SourceCheckRunParamsLevelsItem>,
        keyword: String?,
        mode: M2SourceCheckRunParamsMode = M2SourceCheckRunParamsMode.SEARCH,
    ): Boolean {
        require(entries.isNotEmpty() && levels.isNotEmpty())
        val requestKeyword = keyword?.trim()?.takeIf(String::isNotEmpty)
            ?.takeIf { mode == M2SourceCheckRunParamsMode.SEARCH }
        val previous = checks.value
        if (previous.working || !checks.compareAndSet(previous, SourceCheckBatch(
                entries.map { SourceReportRow(it.sourceId, it.name, null) }, working = true,
            ))) return false
        tasks.launch {
            try {
                for (entry in entries) {
                    if (checks.value.rows.none { it.sourceId == entry.sourceId }) continue
                    updateCheck(entry.sourceId) { it.copy(running = true) }
                    val report = try {
                        check(M2SourceCheckRunParams(
                            sourceIds = listOf(entry.sourceId),
                            reportVersion = M2SourceCheckRunParamsReportVersion.V2,
                            mode = mode,
                            keyword = requestKeyword, keywordOverride = requestKeyword?.let { true },
                            timeoutMs = 15_000, levels = levels,
                        )).results.single { it.sourceId == entry.sourceId }.report
                    } catch (failure: CancellationException) {
                        throw failure
                    } catch (_: Exception) {
                        null
                    }
                    updateCheck(entry.sourceId) { it.copy(report = report, running = false, error = report == null) }
                }
            } finally {
                checks.update { batch -> batch.copy(working = false, rows = batch.rows.map { it.copy(running = false) }) }
            }
        }
        return true
    }

    private fun updateCheck(sourceId: String, update: (SourceReportRow) -> SourceReportRow) {
        checks.update { batch -> batch.copy(rows = batch.rows.map { if (it.sourceId == sourceId) update(it) else it }) }
    }

    private fun forgetReports(sourceId: String) {
        checks.update { batch -> batch.copy(rows = batch.rows.filterNot { it.sourceId == sourceId }) }
    }

    suspend fun reports(sourceId: String) = list(M2SourceListParams(
        includeCheckReports = true, checkReportVersion = M2SourceListParamsCheckReportVersion.V2, sourceId = sourceId,
    )).sources.singleOrNull()?.checkReports.orEmpty()

    suspend fun beginLogin(sourceId: String): SourceLoginSession {
        val entry = requireNotNull(list(M2SourceListParams(sourceId = sourceId)).sources.singleOrNull())
        require(entry.sourceId == sourceId && entry.enabled)
        val login = requireNotNull(entry.bookSource?.sourceText("loginUrl"))
        return network.beginLogin(sourceId, java.net.URI(entry.baseUrl).resolve(login).toASCIIString())
    }

    suspend fun finishLogin(session: SourceLoginSession) = network.finishLogin(session)

    suspend fun dismissLogin(session: SourceLoginSession) = network.revokeLogin(session)

    suspend fun clearLogin(sourceId: String) = withContext(NonCancellable) {
        val cookieFailure = runCatching { network.clearLogin(sourceId) }.exceptionOrNull()
        try {
            val reports = core.call(ReaderM2.sourceCheckReportClear, M2SourceCheckReportClearParams(listOf(sourceId)))
            check(reports.sourceIds.all { it == sourceId })
            forgetReports(sourceId)
            if (cookieFailure != null) throw cookieFailure
            reports
        } catch (error: Throwable) {
            if (cookieFailure != null && cookieFailure !== error) error.addSuppressed(cookieFailure)
            throw error
        }
    }

    suspend fun subscriptions() = core.call(ReaderM2.ruleSubList, M2EmptyParams())
    suspend fun saveSubscription(params: M2RuleSubPutParams): M2RulesMutationReceipt {
        require(params.type == BOOK_SOURCE_SUBSCRIPTION_TYPE || params.type == LEGACY_BOOK_SOURCE_SUBSCRIPTION_TYPE)
        val normalized = if (params.type == LEGACY_BOOK_SOURCE_SUBSCRIPTION_TYPE) {
            params.copy(type = BOOK_SOURCE_SUBSCRIPTION_TYPE)
        } else {
            params
        }
        return apply(M2RulesMutationRuleSubPut(params = normalized))
    }
    suspend fun saveSubscription(name: String, url: String, existing: M2RuleSubData?): M2RulesMutationReceipt {
        require(existing == null || existing.isBookSourceSubscription())
        val id = existing?.id ?: Random.nextLong(1L, Long.MAX_VALUE / 1024)
        val params = M2RuleSubPutParams(
            id, name, url, BOOK_SOURCE_SUBSCRIPTION_TYPE,
            existing?.customOrder, existing?.autoUpdate, existing?.update,
        )
        return apply(M2RulesMutationRuleSubPut(params = params)) {
            check(core.call(ReaderM2.ruleSubGet, M2RuleSubKeyParams(id)).sub == existing) {
                "The subscription changed after editing began"
            }
        }
    }

    suspend fun deleteSubscription(id: Long) = apply(M2RulesMutationRuleSubDelete(params = M2RuleSubKeyParams(id)))
    suspend fun previewSubscription(id: Long, remoteDocument: String) =
        core.call(ReaderM2.ruleSubUpdatePreviewV1, M2RuleSubUpdatePreviewParams(id, remoteDocument))
    suspend fun fetchSubscriptionPreview(id: Long, url: String, timeoutMs: Long = 15_000) =
        previewSubscription(id, network.fetchDocumentText(url, timeoutMs = timeoutMs))

    suspend fun fetchSubscriptionPreview(sub: M2RuleSubData, timeoutMs: Long = 30_000): M2RuleSubUpdatePreviewData {
        require(sub.isBookSourceSubscription())
        val subscriptionUrl = requireNotNull(sub.url) { "Subscription URL is required" }
        val head = core.call(ReaderM2.rulesMutationQuery, M2RulesMutationQueryParams()).head
        val document = network.fetchDocumentText(subscriptionUrl, timeoutMs = timeoutMs)
        val expected = M2RuleSubUpdatePreviewExpected(
            M2RuleSubPutParams(sub.id, sub.name, sub.url, sub.type, sub.customOrder, sub.autoUpdate, sub.update),
            head?.let { M2ReadingOperationBinding(it.operationId, it.sequence, it.payloadFingerprint) },
        )
        return core.call(ReaderM2.ruleSubUpdatePreviewV1,
            M2RuleSubUpdatePreviewParams(subscriptionId = sub.id, remoteJson = document, expected = expected))
    }

    suspend fun confirmSubscription(preview: M2RuleSubUpdatePreviewData, sourceIds: List<String>): M2RulesMutationReceipt {
        val selectable = preview.changes.filter {
            it.kind in setOf(M2RuleSubUpdateChangeKind.ADDED, M2RuleSubUpdateChangeKind.UPDATE)
        }.map { it.sourceId }.toSet()
        require(sourceIds.isNotEmpty() && sourceIds.distinct().size == sourceIds.size && selectable.containsAll(sourceIds))
        return apply(M2RulesMutationRuleSubUpdateApplyV1(params = M2RuleSubUpdateApplyParams(preview.planId, sourceIds)))
    }

    suspend fun query(original: M2RulesMutationApplyParams) = core.call(ReaderM2.rulesMutationQuery,
        M2RulesMutationQueryParams(operationId = original.operationId, expected = original))

    suspend fun verifyPending(expectedOperationId: String): M2RulesMutationReceipt? = writes.withLock {
        val original = pending?.takeIf { it.operationId == expectedOperationId } ?: return@withLock null
        val receipt = query(original).receipt ?: return@withLock null
        withContext(NonCancellable) {
            pending = null
            unresolved.value = null
            if (imports.value.pendingOperationId == expectedOperationId) {
                recordImport(receipt is M2RulesMutationReceiptSourceImport)
            }
            settleSourceChange(original.mutation, receipt)
        }
        receipt
    }

    private suspend fun apply(mutation: M2RulesMutation, admit: suspend () -> Unit = {}): M2RulesMutationReceipt =
        writes.withLock {
            check(pending == null) { "Verify the previous source operation first" }
            val head = core.call(ReaderM2.rulesMutationQuery, M2RulesMutationQueryParams()).head
            admit()
            val sequence = (head?.sequence ?: 0L) + 1L
            val original = M2RulesMutationApplyParams("${UUID.randomUUID()}/$sequence", sequence, mutation)
            withContext(NonCancellable) {
                pending = original
                val result = try {
                    core.call(ReaderM2.rulesMutationApply, original)
                } catch (failure: Exception) {
                    runCatching { query(original).receipt }.getOrNull() ?: run {
                        unresolved.value = PendingSourceOperation(original.operationId, original.sequence)
                        throw SourceOperationUnresolved(original, failure)
                    }
                }
                pending = null
                settleSourceChange(mutation, result)
                result
            }
        }

    private suspend fun settleSourceChange(mutation: M2RulesMutation, result: M2RulesMutationReceipt) {
        when {
            result is M2RulesMutationReceiptSourceUpdate && !result.data.source.enabled -> {
                val source = result.data.source
                network.revokeLogin(source.sourceId)
                if (!source.bookSource?.sourceText("loginUrl").isNullOrBlank()) clearLogin(source.sourceId)
            }
            result is M2RulesMutationReceiptSourceDelete && mutation is M2RulesMutationSourceDelete -> {
                for (sourceId in mutation.params.sourceIds) {
                    network.revokeLogin(sourceId)
                    forgetReports(sourceId)
                }
            }
        }
    }

}

internal const val BOOK_SOURCE_SUBSCRIPTION_TYPE = 0L
internal const val LEGACY_BOOK_SOURCE_SUBSCRIPTION_TYPE = 3L

internal fun M2RuleSubData.isBookSourceSubscription(): Boolean =
    type == BOOK_SOURCE_SUBSCRIPTION_TYPE || type == LEGACY_BOOK_SOURCE_SUBSCRIPTION_TYPE

internal fun Throwable.isHostTimeout(): Boolean =
    this is TimeoutCancellationException ||
        (this is NetworkHostFailure && code == M2HostErrorCode.TIMEOUT)

internal suspend inline fun runSourceHostAction(
    ignoreUnresolved: Boolean = false,
    onFailure: (Throwable) -> Unit,
    block: () -> Unit,
) {
    try {
        block()
    } catch (failure: TimeoutCancellationException) {
        currentCoroutineContext().ensureActive()
        onFailure(failure)
    } catch (failure: CancellationException) {
        throw failure
    } catch (failure: SourceOperationUnresolved) {
        if (!ignoreUnresolved) onFailure(failure)
    } catch (failure: Exception) {
        onFailure(failure)
    }
}
