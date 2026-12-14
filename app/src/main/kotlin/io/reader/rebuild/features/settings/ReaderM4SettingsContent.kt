package io.reader.rebuild.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.reader.core.theme.ReaderDesignMetrics as Metrics
import io.reader.rebuild.design.LocalReaderColors
import io.reader.rebuild.design.ReaderButton
import io.reader.rebuild.design.ReaderButtonKind
import io.reader.rebuild.design.ReaderCard
import io.reader.rebuild.design.ReaderDialog
import io.reader.rebuild.design.ReaderTaskProgress
import io.reader.rebuild.design.ReaderTaskProgressState
import io.reader.rebuild.design.ReaderTextField
import io.reader.rebuild.design.readerTextStyle
import io.reader.rebuild.host.storage.AuthorizedDocument
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal object ReaderM4SettingsTags {
    const val CARD = "settings.m4"
    const val PASSWORD = "settings.m4.password"
    const val EXPORT = "settings.m4.export"
    const val SHARE = "settings.m4.share"
    const val INSPECT = "settings.m4.inspect"
    const val RESTORE = "settings.m4.restore"
    const val PREVIEW = "settings.m4.preview"
    const val JOURNAL = "settings.m4.journal"
    const val RESUME = "settings.m4.resume"
    const val CLEAR = "settings.m4.clear"
    const val PROGRESS = "settings.m4.progress"
    const val ERROR = "settings.m4.error"
    const val RETRY_ROLLBACK = "settings.m4.retryRollback"
    const val KEEP_LIBRARY = "settings.m4.keepLibrary"
}

@Composable
internal fun ReaderM4SettingsContent(
    coordinator: ReaderM4Coordinator,
    onPickDocument: ((AuthorizedDocument) -> Unit) -> Unit,
    onFeedback: (String, String) -> Unit,
    onShelfChanged: () -> Unit,
) {
    val colors = LocalReaderColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var password by remember { mutableStateOf("") }
    var running by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf<ReaderTaskProgressState?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedDocument by remember { mutableStateOf<AuthorizedDocument?>(null) }
    var selectedName by remember { mutableStateOf<String?>(null) }
    var inspection by remember { mutableStateOf<ReaderM4InspectionReceipt?>(null) }
    var exported by remember { mutableStateOf<ReaderM4ExportReceipt?>(null) }
    var journal by remember { mutableStateOf<ReaderM4RestoreJournal?>(null) }
    var confirmRestore by remember { mutableStateOf(false) }
    var pendingRollbackDecision by remember { mutableStateOf<ReaderM4PhysicalRollbackStatus?>(null) }
    var confirmRollbackLiveDb by remember { mutableStateOf<ReaderM4LiveDatabaseProof?>(null) }
    var confirmRollbackPrompt by remember { mutableStateOf<String?>(null) }

    suspend fun refreshJournal() {
        try {
            val loaded = withContext(Dispatchers.IO) { coordinator.currentJournal() }
            journal = loaded
            if (loaded?.let {
                    it.rollbackKind == ReaderM4RollbackKind.PHYSICAL &&
                        it.phase == ReaderM4RestorePhase.PREPARED &&
                        it.rollbackRequested
                } != true) {
                pendingRollbackDecision = null
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            error = failure.m4SettingsMessage()
        }
    }

    fun fail(failure: Throwable) {
        val message = failure.m4SettingsMessage()
        error = message
        onFeedback("m4-error", message)
    }

    suspend fun reportRestore(
        completion: ReaderM4RestoreCompletion,
        resumed: Boolean,
        currentPassword: String,
    ) {
        val feedback = if (resumed) "m4-resume" else "m4-restore"
        when (val outcome = completion.restoreOutcome(resumed = resumed)) {
            is ReaderM4RestoreOutcome.Failure -> fail(IllegalStateException(outcome.text))
            is ReaderM4RestoreOutcome.Notice -> {
                inspection = null
                onFeedback(feedback, outcome.text)
            }
            is ReaderM4RestoreOutcome.Restored -> {
                if (outcome.showPreview) inspection = coordinator.inspectCachedPackage(currentPassword)
                onFeedback(feedback, outcome.text)
            }
        }
    }

    fun start(title: String, block: suspend () -> Unit) {
        if (running != null) return
        running = title
        progress = ReaderTaskProgressState(title, 0, 0, 1, 0)
        error = null
        scope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                fail(failure)
            } finally {
                refreshJournal()
                progress = null
                running = null
            }
        }
    }

    fun requirePassword(): String? {
        val current = password
        if (current.isBlank()) {
            error = "请输入备份口令"
            onFeedback("m4-password", error.orEmpty())
            return null
        }
        return current
    }

    fun inspectSelected() {
        val currentPassword = requirePassword() ?: return
        onPickDocument { document ->
            if (running != null) return@onPickDocument
            selectedDocument = document
            selectedName = document.name
            inspection = null
            start("正在检查备份包") {
                val receipt = coordinator.inspect(document, currentPassword)
                inspection = receipt
                onFeedback("m4-inspect", "备份包校验通过")
            }
        }
    }

    fun restoreSelected() {
        val document = selectedDocument ?: return
        val previewed = inspection ?: return
        val currentPassword = requirePassword() ?: return
        start("正在恢复书架与本地原书") {
            val completion = try {
                coordinator.prepareAndRecover(document, currentPassword, previewed.packageSha256)
            } catch (withdrawn: ReaderM4ValidationException) {
                // The stale preview can no longer authorise a restore; preview again.
                if (withdrawn.message in READER_M4_PREVIEW_WITHDRAWN) inspection = null
                throw withdrawn
            }
            if (completion.receipt.phase != ReaderM4RestorePhase.FAILED) onShelfChanged()
            reportRestore(completion, resumed = false, currentPassword)
        }
    }

    fun resumeJournal() {
        val currentPassword = requirePassword() ?: return
        start("正在续办恢复记录") {
            val completion = coordinator.resumeAndRecover(currentPassword)
            pendingRollbackDecision = completion.receipt.rollbackStatus?.takeIf {
                it == ReaderM4PhysicalRollbackStatus.NOT_COMMITTED ||
                    it == ReaderM4PhysicalRollbackStatus.UNKNOWN
            }
            if (completion.receipt.phase != ReaderM4RestorePhase.FAILED) onShelfChanged()
            reportRestore(completion, resumed = true, currentPassword)
        }
    }

    fun requestPhysicalRollbackConfirmation() {
        requirePassword() ?: return
        start("正在核对当前书库状态") {
            val observed = withContext(Dispatchers.IO) { coordinator.observeLiveDatabase() }
            confirmRollbackLiveDb = observed
            confirmRollbackPrompt = "将书库回滚到备份前状态，备份之后的更改将被丢弃。请确认是否继续回滚？"
        }
    }

    fun executePhysicalRollback(expectedLiveDb: ReaderM4LiveDatabaseProof) {
        val currentPassword = requirePassword() ?: return
        start("正在回滚书库") {
            try {
                val receipt = coordinator.rollbackExplicit(expectedLiveDb, currentPassword)
                pendingRollbackDecision = null
                onShelfChanged()
                reportRestore(ReaderM4RestoreCompletion(receipt, null), resumed = false, currentPassword)
            } catch (stale: ReaderM4RollbackLiveProofStaleException) {
                confirmRollbackLiveDb = stale.currentLiveDb
                confirmRollbackPrompt = "书库在确认后又有新写入，继续回滚时备份之后的更改将被丢弃。请重新确认是否回滚？"
                onFeedback("m4-rollback-stale", "书库状态已变化，请重新确认是否丢弃备份之后的更改")
            }
        }
    }

    fun keepCurrentLibrary() {
        start("正在保留当前书库") {
            coordinator.keepCurrentLibrary()
            pendingRollbackDecision = null
            onFeedback("m4-keep-library", "已保留当前书库并结束恢复记录")
        }
    }

    LaunchedEffect(coordinator) { refreshJournal() }

    ReaderCard(Modifier.testTag(ReaderM4SettingsTags.CARD)) {
        Column(verticalArrangement = Arrangement.spacedBy(Metrics.spaceSmall.dp)) {
            Text("本地备份与恢复", style = readerTextStyle(Metrics.sectionHeading))
            Text(
                "导出的备份只包含书架元数据与原书引用。恢复前会创建回滚点；本地原书按四阶段校验后恢复，缺失的原书保持仅元数据状态。",
                style = readerTextStyle(Metrics.rowDetail),
                color = colors.secondaryText,
            )
            ReaderTextField(
                value = password,
                onValueChange = { password = it },
                prompt = "备份口令（仅本次操作使用）",
                modifier = Modifier.testTag(ReaderM4SettingsTags.PASSWORD),
                enabled = running == null,
                secure = true,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp),
                verticalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp),
            ) {
                ReaderButton(
                    title = "导出备份",
                    modifier = Modifier.testTag(ReaderM4SettingsTags.EXPORT),
                    enabled = running == null,
                    onClick = {
                        val currentPassword = requirePassword() ?: return@ReaderButton
                        start("正在导出备份") {
                            exported = coordinator.export(currentPassword)
                            onFeedback("m4-export", "备份已生成")
                        }
                    },
                )
                ReaderButton(
                    title = "选择并预览备份",
                    modifier = Modifier.testTag(ReaderM4SettingsTags.INSPECT),
                    kind = ReaderButtonKind.QUIET,
                    enabled = running == null,
                    onClick = ::inspectSelected,
                )
                if (selectedDocument != null && inspection != null) {
                    ReaderButton(
                        title = "恢复已预览备份",
                        modifier = Modifier.testTag(ReaderM4SettingsTags.RESTORE),
                        kind = ReaderButtonKind.DESTRUCTIVE,
                        enabled = running == null,
                        onClick = { confirmRestore = true },
                    )
                }
                if (journal != null) {
                    ReaderButton(
                        title = "续办恢复记录",
                        modifier = Modifier.testTag(ReaderM4SettingsTags.RESUME),
                        kind = ReaderButtonKind.QUIET,
                        enabled = running == null,
                        onClick = ::resumeJournal,
                    )
                }
                val showRollbackExits = pendingRollbackDecision != null || (
                    journal?.phase == ReaderM4RestorePhase.FAILED &&
                        journal?.rollbackKind == ReaderM4RollbackKind.PHYSICAL
                    )
                if (showRollbackExits) {
                    ReaderButton(
                        title = if (journal?.phase == ReaderM4RestorePhase.FAILED) "回滚到备份前" else "重新回滚",
                        modifier = Modifier.testTag(ReaderM4SettingsTags.RETRY_ROLLBACK),
                        kind = ReaderButtonKind.DESTRUCTIVE,
                        enabled = running == null,
                        onClick = ::requestPhysicalRollbackConfirmation,
                    )
                    ReaderButton(
                        title = "保留当前书库",
                        modifier = Modifier.testTag(ReaderM4SettingsTags.KEEP_LIBRARY),
                        kind = ReaderButtonKind.QUIET,
                        enabled = running == null,
                        onClick = ::keepCurrentLibrary,
                    )
                }
                if (journal?.let { it.phase != ReaderM4RestorePhase.PREPARED &&
                        it.resourceRecoveryState != ReaderM4ResourceRecoveryState.PENDING } == true) {
                    ReaderButton(
                        title = "清理已完成记录",
                        modifier = Modifier.testTag(ReaderM4SettingsTags.CLEAR),
                        kind = ReaderButtonKind.QUIET,
                        enabled = running == null,
                        onClick = {
                            start("正在清理恢复记录") {
                                coordinator.clearTerminalJournal()
                                onFeedback("m4-clear", "恢复记录已清理")
                            }
                        },
                    )
                }
            }
            exported?.let { receipt ->
                Column(verticalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp)) {
                    Text("最近导出", style = readerTextStyle(Metrics.rowLabel))
                    Text(
                        "SHA-256 ${receipt.packageSha256.take(16)}… · ${receipt.localBooks} 本" +
                            " · 原书可用 ${receipt.originalsPresent}" +
                            " · 缺失 ${receipt.originalsMissing}" +
                            " · 不一致 ${receipt.originalsMismatched}",
                        style = readerTextStyle(Metrics.rowDetail),
                        color = colors.secondaryText,
                    )
                    ReaderButton(
                        title = "分享备份文件",
                        modifier = Modifier.testTag(ReaderM4SettingsTags.SHARE),
                        kind = ReaderButtonKind.QUIET,
                        enabled = running == null,
                        onClick = {
                            start("正在准备分享文件") {
                                val copy = coordinator.shareBackup(receipt)
                                val outcome = ReaderShareLauncher.shareOrCleanup(
                                    context = context,
                                    copy = copy,
                                    cleanup = {
                                        scope.launch {
                                            try {
                                                coordinator.deleteShare(copy)
                                            } catch (_: Exception) {
                                                // Stale share copies are pruned by ReaderShareService.
                                            }
                                        }
                                    },
                                )
                                when (outcome) {
                                    ReaderShareOutcome.SHARED ->
                                        onFeedback("m4-share", "已打开分享面板")
                                    ReaderShareOutcome.COPIED ->
                                        onFeedback(
                                            "m4-share-copied",
                                            "系统分享不可用，已将完整备份包复制到剪贴板",
                                        )
                                    ReaderShareOutcome.COPIED_SUMMARY ->
                                        onFeedback(
                                            "m4-share-summary",
                                            "系统分享不可用且备份包过大，仅复制安全摘要，未复制完整备份",
                                        )
                                    ReaderShareOutcome.COPY_FAILED ->
                                        throw IllegalStateException(
                                            "系统分享不可用，且备份包无法安全复制到剪贴板",
                                        )
                                }
                            }
                        },
                    )
                }
            }
            inspection?.let { receipt ->
                Column(
                    modifier = Modifier.testTag(ReaderM4SettingsTags.PREVIEW),
                    verticalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp),
                ) {
                    Text("备份包预览${selectedName?.let { " · $it" }.orEmpty()}", style = readerTextStyle(Metrics.rowLabel))
                    Text(
                        "书籍 ${receipt.counts.books} · 书架项 ${receipt.counts.shelfEntries}" +
                            " · 进度 ${receipt.counts.progressEntries}" +
                            " · 书签 ${receipt.counts.bookmarks}" +
                            " · 书源 ${receipt.counts.sources}\n" +
                            "本地原书：可用 ${receipt.originalsPresent} · 缺失 ${receipt.originalsMissing}" +
                            " · 不一致 ${receipt.originalsMismatched}",
                        style = readerTextStyle(Metrics.rowDetail),
                        color = colors.secondaryText,
                    )
                }
            }
            journal?.let { active ->
                Column(
                    modifier = Modifier.testTag(ReaderM4SettingsTags.JOURNAL),
                    verticalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp),
                ) {
                    Text("恢复记录", style = readerTextStyle(Metrics.rowLabel))
                    Text(active.summary(), style = readerTextStyle(Metrics.rowDetail), color = colors.secondaryText)
                }
            }
            progress?.let {
                ReaderTaskProgress(it, Modifier.testTag(ReaderM4SettingsTags.PROGRESS))
            }
            error?.let {
                Text(
                    it,
                    modifier = Modifier.testTag(ReaderM4SettingsTags.ERROR),
                    style = readerTextStyle(Metrics.rowDetail),
                    color = colors.danger,
                )
            }
        }
    }

    if (confirmRestore) {
        ReaderDialog(
            title = "恢复本地备份",
            message = "将用所选备份替换当前书架与阅读状态。原书资源仅在本机已有且校验通过时恢复。",
            confirmTitle = "开始恢复",
            dismissEnabled = running == null,
            onDismiss = { confirmRestore = false },
            onConfirm = {
                confirmRestore = false
                restoreSelected()
            },
        ) {
            selectedName?.let {
                Text("备份包：$it", style = readerTextStyle(Metrics.rowDetail), color = colors.secondaryText)
            }
        }
    }
    confirmRollbackLiveDb?.let { liveProof ->
        ReaderDialog(
            title = "确认回滚书库",
            message = confirmRollbackPrompt ?: "备份之后的更改将被丢弃，是否确认回滚？",
            confirmTitle = "确认回滚",
            dismissEnabled = running == null,
            onDismiss = {
                confirmRollbackLiveDb = null
                confirmRollbackPrompt = null
            },
            onConfirm = {
                confirmRollbackLiveDb = null
                confirmRollbackPrompt = null
                executePhysicalRollback(liveProof)
            },
        )
    }
}

/** Restore rejections that withdraw the preview shown for the selected document. */
internal val READER_M4_PREVIEW_WITHDRAWN = setOf(READER_M4_PREVIEW_MISMATCH, READER_M4_PREVIEW_REQUIRED)

/** What the settings screen does with a restore or resume receipt. */
internal sealed interface ReaderM4RestoreOutcome {
    /** Reported as feedback; this attempt leaves nothing for the user to retry. */
    data class Notice(val text: String) : ReaderM4RestoreOutcome

    /**
     * The library now holds the restored package. `showPreview` is true only where the
     * screen always re-read the cached package preview; a completed resume never did.
     */
    data class Restored(val text: String, val showPreview: Boolean) : ReaderM4RestoreOutcome

    data class Failure(val text: String) : ReaderM4RestoreOutcome
}

/** User-visible result of a restore attempt; `resumed` selects the journal-resume wording. */
internal fun ReaderM4RestoreCompletion.restoreOutcome(resumed: Boolean): ReaderM4RestoreOutcome = when {
    receipt.phase == ReaderM4RestorePhase.FAILED &&
        receipt.failureCode == READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED ->
        ReaderM4RestoreOutcome.Notice(
            if (resumed) {
                "恢复记录已终止：备份包内含 Library47 无法表示的空书源分组；未改动现有书架与原书"
            } else {
                "备份包内含当前 Library47 无法表示的空书源分组；未改动现有书架与原书"
            },
        )
    receipt.phase == ReaderM4RestorePhase.FAILED ->
        ReaderM4RestoreOutcome.Failure("恢复已终止：${receipt.failureCode}")
    receipt.phase == ReaderM4RestorePhase.ROLLBACK_SUPERSEDED ->
        ReaderM4RestoreOutcome.Notice(
            "回滚提交已被之后的操作取代，未按回滚点恢复原书；请以当前书架为准并核对后再操作。",
        )
    receipt.phase == ReaderM4RestorePhase.ROLLED_BACK &&
        receipt.resourceRecoveryState == ReaderM4ResourceRecoveryState.VALIDATED ->
        ReaderM4RestoreOutcome.Notice(
            if (resumed) {
                "恢复记录已续办；资源证据只读导出校验通过，可清理记录"
            } else {
                "恢复失败，已回滚；资源证据只读导出校验通过，可清理记录"
            },
        )
    receipt.phase == ReaderM4RestorePhase.ROLLED_BACK &&
        receipt.rollbackKind == ReaderM4RollbackKind.PORTABLE &&
        receipt.resourceRecoveryState == ReaderM4ResourceRecoveryState.SUPERSEDED ->
        ReaderM4RestoreOutcome.Notice(
            "恢复失败，已回滚；部分原书所属的回滚已被之后的操作取代，这些原书未按回滚点恢复。",
        )
    receipt.phase == ReaderM4RestorePhase.ROLLED_BACK &&
        receipt.rollbackKind == ReaderM4RollbackKind.PHYSICAL &&
        receipt.rollbackStatus == ReaderM4PhysicalRollbackStatus.HISTORICAL ->
        ReaderM4RestoreOutcome.Notice(
            "上次回滚已提交，但书库已被之后的恢复操作替换；可清理记录。",
        )
    receipt.phase == ReaderM4RestorePhase.ROLLED_BACK &&
        receipt.rollbackKind == ReaderM4RollbackKind.PHYSICAL &&
        receipt.rollbackStatus == ReaderM4PhysicalRollbackStatus.CURRENT &&
        receipt.resourceRecoveryState == ReaderM4ResourceRecoveryState.NOT_REQUIRED ->
        ReaderM4RestoreOutcome.Notice(
            "上次回滚已确认完成；可清理记录。",
        )
    receipt.phase == ReaderM4RestorePhase.ROLLED_BACK ->
        ReaderM4RestoreOutcome.Failure(receipt.rollbackMessage())
    receipt.phase == ReaderM4RestorePhase.PREPARED &&
        receipt.rollbackKind == ReaderM4RollbackKind.PHYSICAL &&
        receipt.rollbackStatus == ReaderM4PhysicalRollbackStatus.NOT_COMMITTED ->
        ReaderM4RestoreOutcome.Notice(
            "上次回滚未提交，当前书库仍是派发前的状态；请选择重新回滚或保留当前书库。",
        )
    receipt.phase == ReaderM4RestorePhase.PREPARED &&
        receipt.rollbackKind == ReaderM4RollbackKind.PHYSICAL &&
        receipt.rollbackStatus == ReaderM4PhysicalRollbackStatus.UNKNOWN ->
        ReaderM4RestoreOutcome.Notice(
            "无法确认上次回滚是否完成；请选择重新回滚或保留当前书库。",
        )
    receipt.phase == ReaderM4RestorePhase.COMMITTED &&
        receipt.commitStatus == ReaderM4ParentStatus.COMMITTED_HISTORICAL ->
        ReaderM4RestoreOutcome.Notice(
            "此恢复提交已被之后的恢复取代：当前书架与阅读状态不是这份备份的内容，其本地原书未恢复。",
        )
    receipt.phase == ReaderM4RestorePhase.COMMITTED &&
        receipt.resourceRecoveryState == ReaderM4ResourceRecoveryState.SUPERSEDED ->
        ReaderM4RestoreOutcome.Notice(
            "书架已恢复，${receipt.resourceRecoverySuperseded} 本原书所属的恢复已被取代，这些原书未恢复。",
        )
    receipt.failureCode != null ->
        ReaderM4RestoreOutcome.Failure(
            if (resumed) {
                "恢复记录续办异常：${receipt.failureCode}"
            } else {
                "恢复状态异常：${receipt.failureCode}"
            },
        )
    receipt.phase != ReaderM4RestorePhase.COMMITTED ->
        ReaderM4RestoreOutcome.Failure("恢复未完成：当前阶段 ${receipt.phase.wire}")
    receipt.commitStatus != ReaderM4ParentStatus.COMMITTED_CURRENT ->
        ReaderM4RestoreOutcome.Failure(
            "恢复未确认当前提交状态：${receipt.commitStatus?.wire ?: "missing"}",
        )
    resources != null && resources.failures.isNotEmpty() ->
        ReaderM4RestoreOutcome.Failure(
            if (resumed) {
                "恢复已续办，${resources.failures.size} 本原书待处理"
            } else {
                "书架已恢复，${resources.failures.size} 本原书待处理"
            },
        )
    receipt.resourceRecoveryState == ReaderM4ResourceRecoveryState.PENDING ->
        ReaderM4RestoreOutcome.Failure(
            if (resumed) {
                "恢复已续办，原书资源仍待处理"
            } else {
                "书架已恢复，原书资源仍待处理"
            },
        )
    receipt.resourceRecoveryState == ReaderM4ResourceRecoveryState.METADATA_ONLY ->
        ReaderM4RestoreOutcome.Restored(
            if (resumed) "恢复记录已续办，部分原书仅保留元数据" else "书架已恢复，部分原书仅保留元数据",
            showPreview = !resumed,
        )
    receipt.resourceRecoveryState == ReaderM4ResourceRecoveryState.COMPLETE ||
        receipt.resourceRecoveryState == ReaderM4ResourceRecoveryState.NOT_REQUIRED ->
        ReaderM4RestoreOutcome.Restored(
            if (resumed) "恢复记录已续办" else "书架与本地原书恢复完成",
            showPreview = !resumed,
        )
    else -> ReaderM4RestoreOutcome.Failure(
        "恢复状态未就绪：${receipt.resourceRecoveryState.wire}",
    )
}

private fun ReaderM4RestoreJournal.summary(): String = buildString {
    append("阶段：${phase.wire}")
    commitStatus?.let { append(" · 父库状态：${it.wire}") }
    failureCode?.let { append(" · 终止原因：$it") }
    val evidence = rollbackResourceEvidence
    if (evidence != null) {
        val evidenceState = when (resourceRecoveryState) {
            ReaderM4ResourceRecoveryState.PENDING -> "待核验"
            ReaderM4ResourceRecoveryState.VALIDATED -> "只读导出通过"
            ReaderM4ResourceRecoveryState.COMPLETE -> "已核验"
            else -> resourceRecoveryState.wire
        }
        append("\n回滚资源证据：$evidenceState")
        append(" · 撤销授权 ${evidence.revokedResourceGrants}")
        append(" · 证据 ${evidence.evidenceRequiringValidation}")
    } else if (rollbackKind == ReaderM4RollbackKind.PHYSICAL &&
        resourceRecoveryState == ReaderM4ResourceRecoveryState.PENDING) {
        append("\n回滚资源证据：待核验")
    } else if (rollbackKind == ReaderM4RollbackKind.PHYSICAL &&
        resourceRecoveryState == ReaderM4ResourceRecoveryState.VALIDATED) {
        append("\n回滚资源证据：只读导出通过")
    } else if (resourceRecoveryTotal > 0 ||
        resourceRecoveryState != ReaderM4ResourceRecoveryState.NOT_REQUIRED) {
        append("\n原书资源：${resourceRecoveryState.wire}")
        append(" · 已恢复 $resourceRecoveryFinalized")
        append(" · 仅元数据 $resourceRecoveryMetadataOnly")
        append(" · 历史 $resourceRecoverySuperseded")
        append(" / 共 $resourceRecoveryTotal")
    }
}

private fun ReaderM4RestoreReceipt.rollbackMessage(): String {
    val reason = failureCode ?: "RESTORE_ROLLED_BACK"
    return when (rollbackKind) {
        ReaderM4RollbackKind.PHYSICAL -> when (resourceRecoveryState) {
            ReaderM4ResourceRecoveryState.PENDING ->
                if (failureCode == READER_M4_RESOURCE_EVIDENCE_VALIDATION_FAILED) {
                    "恢复失败，已回滚；资源证据只读导出校验失败，记录保留待重试（$reason）"
                } else {
                    "恢复失败，已回滚；资源证据待核验（$reason）"
                }
            else -> "恢复失败，已回滚：$reason"
        }
        ReaderM4RollbackKind.PORTABLE -> when (resourceRecoveryState) {
            ReaderM4ResourceRecoveryState.PENDING ->
                "恢复失败，已按便携回滚点回滚书架；原书资源待续办（$reason）"
            ReaderM4ResourceRecoveryState.METADATA_ONLY ->
                "恢复失败，已按便携回滚点回滚书架；部分原书仅保留元数据（$reason）"
            ReaderM4ResourceRecoveryState.COMPLETE ->
                "恢复失败，已按便携回滚点完整回滚书架与原书（$reason）"
            else -> "恢复失败，已按便携回滚点回滚（$reason）"
        }
    }
}

private fun Throwable.m4SettingsMessage(): String {
    val detail = localizedMessage?.takeIf { it.isNotBlank() } ?: javaClass.simpleName
    return when (this) {
        is ReaderM4PendingException -> "恢复待续办：$detail"
        is ReaderM4ValidationException -> when (message) {
            READER_M4_PREVIEW_MISMATCH -> "所选备份包在预览后已变化，未恢复任何内容；请重新选择并预览。"
            READER_M4_PREVIEW_REQUIRED -> "尚未预览所选备份包，未恢复任何内容；请先预览。"
            else -> "校验失败：$detail"
        }
        is ReaderM4JournalConflictException -> "恢复记录占用：$detail"
        else -> "操作失败：$detail"
    }
}
