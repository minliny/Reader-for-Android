package io.reader.rebuild.features.reading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reader.core.protocol.M3TtsChapterRef
import com.reader.core.theme.ReaderIconRegistry
import io.reader.rebuild.core.readerResult
import io.reader.rebuild.design.LocalReaderColors
import io.reader.rebuild.design.ReaderIcon
import io.reader.rebuild.host.media.SpeechAction
import kotlinx.coroutines.launch

@Composable
internal fun SpeechReadingControls(
    chapter: ReaderChapter,
    coordinator: SpeechSessionCoordinator,
    onClose: () -> Unit,
) {
    val colors = LocalReaderColors.current
    val snapshot by coordinator.snapshot.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var expanded by remember(chapter.ownerId) { mutableStateOf(false) }
    var engine by remember(chapter.ownerId) { mutableStateOf<ReaderSpeechEngine>(ReaderSpeechEngine.System()) }
    var httpEngineId by remember(chapter.ownerId) { mutableStateOf<Long?>(null) }
    var engineFailure by remember(chapter.ownerId) { mutableStateOf<String?>(null) }
    var httpEndpoint by remember(chapter.ownerId) { mutableStateOf("") }
    var editingHttp by remember(chapter.ownerId) { mutableStateOf(false) }
    var httpEnabled by remember(chapter.ownerId) { mutableStateOf(true) }
    val bodyVersion = chapter.positionScope.bodyVersion
    val processingVersion = chapter.positionScope.processingVersion
    val identity = M3TtsChapterRef(chapter.book.sourceId, chapter.book.bookId, chapter.index, chapter.title)

    val active = snapshot
    val stateLabel = when (active?.state?.wireValue) {
        "playing" -> "朗读中"
        "paused" -> "已暂停"
        "preparing", "loading" -> "准备中"
        "stopped" -> "已停止"
        "failed" -> "失败"
        else -> "未开始"
    }
    val sliceLabel = active?.currentSliceIndex?.let { "，第 ${it + 1}/${active.totalSlices} 段" }.orEmpty()
    val engineLabel = when (engine) {
        is ReaderSpeechEngine.System -> "系统音色"
        is ReaderSpeechEngine.Http -> "在线朗读"
    }

    LaunchedEffect(coordinator, chapter.ownerId) {
        readerResult { coordinator.httpEngineId() }
            .onSuccess { httpEngineId = it }
            .onFailure { engineFailure = it.localizedMessage ?: "在线朗读引擎不可用" }
    }

    Surface(
        Modifier.fillMaxWidth().padding(12.dp).testTag("speech.panel")
            .semantics { contentDescription = "朗读面板" },
        color = colors.panel,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReaderIcon(ReaderIconRegistry.ttsHeadphones, "朗读", size = 22.dp)
                Text("朗读", color = colors.primaryText, modifier = Modifier.weight(1f))
                Text(
                    "$stateLabel$sliceLabel",
                    modifier = Modifier.testTag("speech.status")
                        .semantics { contentDescription = "朗读状态：$stateLabel$sliceLabel" },
                    color = colors.secondaryText,
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("speech.close")
                        .semantics { contentDescription = "关闭朗读面板" },
                ) { ReaderIcon(ReaderIconRegistry.close, "关闭朗读面板") }
                Button(
                    enabled = active != null || engine !is ReaderSpeechEngine.Http || httpEngineId != null,
                    modifier = Modifier.testTag("speech.playback").semantics {
                        contentDescription = when {
                            active == null -> "开始朗读"
                            active.state.wireValue == "playing" -> "暂停朗读"
                            else -> "继续朗读"
                        }
                    },
                    onClick = {
                        scope.launch {
                            readerResult {
                                if (active == null) {
                                    coordinator.start(
                                        SpeechChapter(identity, chapter.text, bodyVersion, processingVersion),
                                        chapter.title,
                                        chapter.initialScalar,
                                        engine,
                                    )
                                } else {
                                    coordinator.send(
                                        if (active.state.wireValue == "playing") SpeechAction.Pause
                                        else SpeechAction.Play,
                                    )
                                }
                            }.onFailure {
                                engineFailure = it.localizedMessage ?: "朗读操作失败"
                            }
                        }
                    },
                ) {
                    Text(if (active == null) "开始" else if (active.state.wireValue == "playing") "暂停" else "播放")
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { scope.launch { coordinator.send(SpeechAction.Previous) } },
                    modifier = Modifier.testTag("speech.previous")
                        .semantics { contentDescription = "朗读上一段" },
                ) { Text("上一段") }
                OutlinedButton(
                    onClick = { scope.launch { coordinator.send(SpeechAction.Next) } },
                    modifier = Modifier.testTag("speech.next")
                        .semantics { contentDescription = "朗读下一段" },
                ) { Text("下一段") }
                OutlinedButton(
                    onClick = { scope.launch { coordinator.send(SpeechAction.Stop) } },
                    modifier = Modifier.testTag("speech.stop")
                        .semantics { contentDescription = "停止朗读" },
                ) { Text("停止") }
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("speech.settings")
                        .semantics { contentDescription = if (expanded) "收起朗读设置" else "展开朗读设置" },
                ) { Text(if (expanded) "收起" else "设置") }
            }
            if (expanded) {
                Text("音色与引擎", color = colors.secondaryText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { engine = ReaderSpeechEngine.System() },
                        modifier = Modifier.testTag("speech.engine.system")
                            .semantics { contentDescription = "朗读引擎：系统音色" },
                    ) { Text("系统音色") }
                    OutlinedButton(
                        onClick = {
                            httpEngineId?.let {
                                engine = ReaderSpeechEngine.Http(it)
                                engineFailure = null
                            }
                        },
                        enabled = httpEngineId != null,
                        modifier = Modifier.testTag("speech.engine.online").semantics {
                            contentDescription = if (httpEngineId == null) "朗读引擎：在线朗读不可用"
                            else "朗读引擎：在线朗读"
                        },
                    ) { Text(if (httpEngineId == null) "在线朗读不可用" else "在线朗读") }
                }
                Text(
                    "当前引擎 · $engineLabel",
                    Modifier.testTag("speech.engine.current")
                        .semantics { contentDescription = "当前朗读引擎：$engineLabel" },
                    color = colors.accent,
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("在线引擎", Modifier.weight(1f))
                    Switch(httpEnabled, { httpEnabled = it })
                    TextButton({ editingHttp = !editingHttp }) { Text(if (editingHttp) "收起" else "编辑") }
                }
                if (editingHttp) {
                    OutlinedTextField(
                        httpEndpoint,
                        { httpEndpoint = it },
                        Modifier.fillMaxWidth(),
                        label = { Text("在线朗读地址") },
                        placeholder = { Text("https://…") },
                        singleLine = true,
                    )
                    Button(onClick = { editingHttp = false }) { Text("保存引擎") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { scope.launch { coordinator.send(SpeechAction.Rate(80)) } },
                        modifier = Modifier.testTag("speech.rate.80")
                            .semantics { contentDescription = "朗读语速 0.8 倍" },
                    ) { Text("0.8×") }
                    Button(
                        onClick = { scope.launch { coordinator.send(SpeechAction.Rate(100)) } },
                        modifier = Modifier.testTag("speech.rate.100")
                            .semantics { contentDescription = "朗读语速 1.0 倍" },
                    ) { Text("1.0×") }
                    Button(
                        onClick = { scope.launch { coordinator.send(SpeechAction.Rate(125)) } },
                        modifier = Modifier.testTag("speech.rate.125")
                            .semantics { contentDescription = "朗读语速 1.25 倍" },
                    ) { Text("1.25×") }
                }
                engineFailure?.let { Text(it, color = colors.danger) }
            }
        }
    }
}
