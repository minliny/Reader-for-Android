package io.reader.rebuild

import com.reader.core.protocol.M2RulesMutationReceiptSourceImport
import com.reader.core.protocol.M2RulesMutationReceiptSourceDelete
import com.reader.core.protocol.M2RulesMutationReceiptSourceUpdate
import com.reader.core.protocol.M2SourceCheckReportMode
import com.reader.core.protocol.M2SourceCheckRunParams
import com.reader.core.protocol.M2SourceCheckRunParamsLevelsItem
import com.reader.core.protocol.M2SourceCheckRunParamsMode
import com.reader.core.protocol.M2SourceCheckRunParamsReportVersion
import com.reader.core.protocol.M2SourceListParams
import io.reader.rebuild.features.source.SourceManagementCoordinator
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Test

class M2SourceV9Test {
    @Test fun groupCrudMembershipBulkAndSearchExploreModesUseCoreFacts() = runBlocking {
        val home = m2Temp()
        M2Loopback().use { fixture ->
            val (library, network) = openM2(home)
            val sources = SourceManagementCoordinator(library.core, network)
            try {
                val alpha = fixture.source("alpha")
                val beta = fixture.source("beta")
                sources.importFixture(alpha)
                sources.importFixture(beta)

                val initial = sources.groups()
                check(initial.groups.single { it.name == "M2 回环" }.groupId.isNotEmpty())
                val created = sources.createGroup("M2 管理组", listOf(alpha.id))
                var groupId = created.groupId
                check(created.action.wireValue == "create")
                check(created.affectedSourceIds == listOf(alpha.id))

                val renamed = sources.renameGroup(groupId, "M2 管理组·改名")
                check(renamed.affectedSourceIds == listOf(alpha.id))
                val renamedGroup = sources.groups().groups.single { it.name == "M2 管理组·改名" }
                check(renamedGroup.groupId == renamed.groupId)
                groupId = renamed.groupId

                val moved = sources.moveSources(listOf(alpha.id), groupId)
                check(moved.affectedSourceIds == listOf(alpha.id))
                check(sources.groups().memberships.single { it.sourceId == alpha.id }.groupId == groupId)
                check(sources.groupMembers(groupId).map { it.sourceId } == listOf(alpha.id))

                val bulk = sources.bulkSetEnabled(listOf(alpha.id, beta.id), false)
                check(bulk.size == 2 && bulk.all { it is M2RulesMutationReceiptSourceUpdate })
                check(sources.list().sources.none { it.enabled })
                check(sources.bulkSetEnabled(listOf(alpha.id, beta.id), true)
                    .all { it is M2RulesMutationReceiptSourceUpdate })

                val deleted = sources.deleteGroup(groupId)
                check(deleted.affectedSourceIds == listOf(alpha.id))
                check(sources.groups().groups.none { it.groupId == groupId })
                check(sources.groups().memberships.single { it.sourceId == alpha.id }.groupId.isEmpty())

                val bulkDeleted = sources.delete(listOf(alpha.id, beta.id))
                check(bulkDeleted is M2RulesMutationReceiptSourceDelete)
                check(sources.list().sources.isEmpty())

                val checked = fixture.source("check")
                sources.importFixture(checked)
                val search = requireNotNull(sources.check(M2SourceCheckRunParams(
                    reportVersion = M2SourceCheckRunParamsReportVersion.V2,
                    mode = M2SourceCheckRunParamsMode.SEARCH,
                    sourceIds = listOf(checked.id),
                    keyword = M2_BOOK,
                    keywordOverride = true,
                    timeoutMs = 15_000,
                    levels = M2SourceCheckRunParamsLevelsItem.entries,
                )).results.single { it.sourceId == checked.id }.report)
                check(search.mode == M2SourceCheckReportMode.SEARCH)
                check(search.steps.map { it.level.wireValue } == listOf("L1", "L2", "L3", "L4", "L5"))

                val defaultSearch = requireNotNull(sources.check(M2SourceCheckRunParams(
                    reportVersion = M2SourceCheckRunParamsReportVersion.V2,
                    mode = M2SourceCheckRunParamsMode.SEARCH,
                    sourceIds = listOf(checked.id),
                    timeoutMs = 15_000,
                    levels = M2SourceCheckRunParamsLevelsItem.entries,
                )).results.single { it.sourceId == checked.id }.report)
                check(defaultSearch.mode == M2SourceCheckReportMode.SEARCH)

                val discover = requireNotNull(sources.check(M2SourceCheckRunParams(
                    reportVersion = M2SourceCheckRunParamsReportVersion.V2,
                    mode = M2SourceCheckRunParamsMode.EXPLORE,
                    sourceIds = listOf(checked.id),
                    timeoutMs = 15_000,
                    levels = M2SourceCheckRunParamsLevelsItem.entries,
                )).results.single { it.sourceId == checked.id }.report)
                check(discover.mode == M2SourceCheckReportMode.EXPLORE)
                check(discover.steps.map { it.level.wireValue } == listOf("L1", "L2", "L3", "L4", "L5"))
            } finally {
                sources.close()
                closeM2(library, network)
                home.deleteRecursively()
            }
        }
    }

    @Test fun importPreflightReturnsPerRecordRejectionsAndImportsOnlyAcceptedRules() = runBlocking {
        val home = m2Temp()
        M2Loopback().use { fixture ->
            val (library, network) = openM2(home)
            val sources = SourceManagementCoordinator(library.core, network)
            try {
                val alpha = fixture.source("alpha")
                val document = JsonArray(listOf(
                    JsonObject(mapOf("bookSourceName" to JsonPrimitive("缺少地址"))),
                    JsonObject(mapOf(
                        "bookSourceName" to JsonPrimitive("非法协议"),
                        "bookSourceUrl" to JsonPrimitive("ftp://example.invalid/rules"),
                    )),
                    alpha.rule,
                    alpha.rule,
                )).toString()

                val preflight = sources.preflightImport(document)
                check(preflight.accepted.single().input.sourceId == alpha.id)
                check(preflight.rejected.map { it.index } == listOf(0L, 1L, 3L))
                check(preflight.rejected[0].reason.contains("bookSourceUrl"))
                check(preflight.rejected[1].reason.contains("http/https"))
                check(preflight.rejected[2].reason.contains("重复"))
                check(runCatching { sources.previewImport(document) }.isFailure)

                val imported = sources.importSource(preflight.accepted.single())
                check(imported is M2RulesMutationReceiptSourceImport)
                check(sources.list(M2SourceListParams(sourceId = alpha.id)).sources.single().sourceId == alpha.id)
                val second = sources.preflightImport(document)
                check(second.accepted.single().existing?.sourceId == alpha.id)
                check(second.rejected.map { it.index } == listOf(0L, 1L, 3L))
            } finally {
                sources.close()
                closeM2(library, network)
                home.deleteRecursively()
            }
        }
    }
}
