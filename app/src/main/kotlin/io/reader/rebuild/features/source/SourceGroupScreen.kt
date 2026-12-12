package io.reader.rebuild.features.source

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.reader.core.protocol.M2SourceGroupCatalogData
import com.reader.core.protocol.M2SourceGroupRecord
import com.reader.core.theme.ReaderDesignMetrics as Metrics
import io.reader.rebuild.design.LocalReaderColors
import io.reader.rebuild.design.ReaderConfirmation
import io.reader.rebuild.design.ReaderConfirmationState
import io.reader.rebuild.design.ReaderDialog
import io.reader.rebuild.design.readerTextStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun SourceGroupScreen(
    coordinator: SourceManagementCoordinator,
    initial: M2SourceGroupCatalogData?,
    selectedSourceIds: Set<String>,
    onBack: () -> Unit,
    onChanged: () -> Unit,
) {
    val colors = LocalReaderColors.current
    val scope = rememberCoroutineScope()
    var catalog by remember(initial) { mutableStateOf(initial) }
    var newName by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var moveMenu by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<M2SourceGroupRecord?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<M2SourceGroupRecord?>(null) }
    var deleteGeneration by remember { mutableLongStateOf(0L) }

    suspend fun refresh() {
        catalog = coordinator.groups()
        error = null
    }

    fun mutate(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = null
        scope.launch {
            try {
                block()
                refresh()
                onChanged()
            } catch (failure: CancellationException) {
                throw failure
            } catch (_: Exception) {
                error = "分组操作未完成，请核对当前分组后重试。"
                runCatching { refresh() }
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(Unit) {
        runCatching { refresh() }.onFailure { error = "无法读取书源分组。" }
    }

    SourcePage("分组管理", onBack) {
        LazyColumn(
            Modifier.sourcePageWidth().padding(Metrics.screenInset.dp).testTag("source.groups.screen"),
            verticalArrangement = Arrangement.spacedBy(Metrics.spaceSmall.dp),
        ) {
            item {
                SourceCard {
                    Text("新建分组", style = readerTextStyle(Metrics.rowLabel), color = colors.primaryText)
                    OutlinedTextField(
                        newName,
                        { newName = it },
                        Modifier.fillMaxWidth().testTag("source.groups.name"),
                        label = { Text("分组名称", style = readerTextStyle(Metrics.rowDetail)) },
                        singleLine = true,
                        textStyle = readerTextStyle(Metrics.sourceFilterFieldText),
                        enabled = !busy,
                    )
                    SourceTextAction(
                        "创建并移入",
                        {
                            val name = newName.trim()
                            mutate {
                                coordinator.createGroup(name, selectedSourceIds.toList())
                                newName = ""
                            }
                        },
                        enabled = !busy && newName.trim().isNotEmpty() && selectedSourceIds.isNotEmpty(),
                    )
                    Text(
                        "该 Core 布局由书源元数据派生分组，因此新建分组必须同时选择成员。",
                        style = readerTextStyle(Metrics.rowDetail),
                        color = colors.secondaryText,
                    )
                }
            }
            item {
                SourceCard {
                    Text(
                        if (selectedSourceIds.isEmpty()) "未选择书源" else "已选择 ${selectedSourceIds.size} 个书源",
                        style = readerTextStyle(Metrics.rowLabel), color = colors.primaryText,
                    )
                    Text(
                        "先在书源列表进入批量选择，再回到这里移动成员。",
                        style = readerTextStyle(Metrics.rowDetail), color = colors.secondaryText,
                    )
                    Box {
                        SourceTextAction(
                            "移动到分组",
                            { moveMenu = true },
                            enabled = !busy && selectedSourceIds.isNotEmpty(),
                        )
                        DropdownMenu(moveMenu, onDismissRequest = { moveMenu = false }) {
                            SourceGroupMenuItem("未分组") {
                                moveMenu = false
                                mutate {
                                    coordinator.moveSources(selectedSourceIds.toList(), "")
                                }
                            }
                            catalog?.groups.orEmpty().forEach { group ->
                                SourceGroupMenuItem(group.name) {
                                    moveMenu = false
                                    mutate {
                                        coordinator.moveSources(selectedSourceIds.toList(), group.groupId)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            error?.let { message ->
                item {
                    Text(
                        message,
                        style = readerTextStyle(Metrics.rowDetail),
                        color = colors.danger,
                        modifier = Modifier.testTag("source.groups.error"),
                    )
                }
            }
            val groups = catalog?.groups.orEmpty()
            if (groups.isEmpty()) {
                item {
                    Text("还没有自定义分组", style = readerTextStyle(Metrics.rowDetail), color = colors.secondaryText)
                }
            }
            items(groups, key = { it.groupId }) { group ->
                val members = catalog?.memberships.orEmpty().count { it.groupId == group.groupId }
                SourceCard {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                group.name,
                                style = readerTextStyle(Metrics.sourceRowTitle),
                                color = colors.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "$members 个成员",
                                style = readerTextStyle(Metrics.sourceStatusText),
                                color = colors.secondaryText,
                            )
                        }
                        SourceTextAction(
                            "重命名",
                            {
                                renameTarget = group
                                renameText = group.name
                            },
                            enabled = !busy,
                        )
                        SourceTextAction(
                            "删除",
                            {
                                deleteGeneration++
                                deleteTarget = group
                            },
                            enabled = !busy,
                        )
                    }
                }
            }
            item { Text("说明", style = readerTextStyle(Metrics.rowLabel), color = colors.primaryText) }
            item {
                Text(
                    "删除分组不会删除书源；成员会移动到未分组。",
                    style = readerTextStyle(Metrics.rowDetail),
                    color = colors.secondaryText,
                )
            }
        }
    }

    renameTarget?.let { group ->
        ReaderDialog(
            title = "重命名分组",
            onDismiss = { if (!busy) renameTarget = null },
            confirmTitle = "保存",
            onConfirm = {
                val name = renameText.trim()
                renameTarget = null
                mutate {
                    coordinator.renameGroup(group.groupId, name)
                }
            },
            dismissEnabled = !busy,
            confirmEnabled = !busy && renameText.trim().isNotEmpty(),
            modifier = Modifier.testTag("source.groups.rename.dialog"),
        ) {
            OutlinedTextField(
                renameText,
                { renameText = it },
                Modifier.fillMaxWidth(),
                label = { Text("分组名称") },
                singleLine = true,
                enabled = !busy,
            )
        }
    }

    ReaderConfirmation(
        deleteTarget?.let { group ->
            ReaderConfirmationState(
                title = "删除分组？",
                message = "“${group.name}”的成员会移动到未分组，书源本身不会被删除。",
                confirmTitle = "删除",
                generation = deleteGeneration,
            )
        },
        ownerForeground = true,
        onDismiss = { deleteTarget = null },
        onConfirm = {
            val confirmed = deleteTarget
            deleteTarget = null
            if (confirmed != null) {
                mutate {
                    coordinator.deleteGroup(confirmed.groupId)
                }
            }
        },
    )
}

@Composable
private fun SourceGroupMenuItem(label: String, onClick: () -> Unit) {
    androidx.compose.material3.DropdownMenuItem(
        text = { Text(label, style = readerTextStyle(Metrics.rowLabel)) },
        onClick = onClick,
    )
}
