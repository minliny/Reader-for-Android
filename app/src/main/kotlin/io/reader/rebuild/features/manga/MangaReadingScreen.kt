package io.reader.rebuild.features.manga

import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.reader.core.protocol.M3MangaChapterWindow
import com.reader.core.protocol.M3MangaManifestPage
import com.reader.core.theme.ReaderDesignMetrics as Metrics
import com.reader.core.theme.ReaderIconRegistry
import io.reader.rebuild.core.readerResult
import io.reader.rebuild.design.LocalReaderColors
import io.reader.rebuild.design.ReaderIcon
import io.reader.rebuild.features.library.BookReference
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
internal fun MangaReadingScreen(
    book: BookReference,
    reader: MangaReadingCoordinator,
    onBack: () -> Unit,
    feedback: (String, String) -> Unit = { _, _ -> },
) {
    val colors = LocalReaderColors.current
    val scope = rememberCoroutineScope()
    var chapter by remember(book.key) { mutableStateOf<M3MangaChapterWindow?>(null) }
    var page by remember(book.key) { mutableStateOf<M3MangaManifestPage?>(null) }
    var frame by remember(book.key) { mutableStateOf<MangaPageFrame?>(null) }
    var failure by remember(book.key) { mutableStateOf<String?>(null) }
    var ordinal by remember(book.key) { mutableLongStateOf(0L) }
    var horizontal by remember(book.key) { mutableStateOf(false) }
    var controls by remember(book.key) { mutableStateOf(true) }
    var restoreScroll by remember(book.key) { mutableStateOf<Float?>(null) }
    var saveConfirmed by remember(book.key) { mutableStateOf(false) }
    var loadGeneration by remember(book.key) { mutableLongStateOf(0L) }
    val scroll = rememberScrollState()

    fun load(target: Long? = null) {
        val request = loadGeneration + 1
        loadGeneration = request
        if (target != null) ordinal = target
        frame?.close()
        frame = null
        scope.launch {
            failure = null
            saveConfirmed = false
            restoreScroll = null
            scroll.scrollTo(0)
            var decoded: MangaPageFrame? = null
            readerResult {
                val prepared = if (chapter == null) reader.open(book.sourceId, book.bookId) else null
                if (request != loadGeneration) return@readerResult null
                val wanted = target ?: prepared?.targetOrdinal ?: ordinal
                val window = reader.readWindow(wanted, 1)
                val selected = window.manifest.pages.single()
                val loaded = reader.page(window, selected, 720)
                decoded = loaded
                if (request != loadGeneration) {
                    loaded.close()
                    decoded = null
                    return@readerResult null
                }
                MangaLoadedPage(
                    frame = loaded,
                    window = window,
                    page = selected,
                    restoreScroll = prepared?.progress?.location
                    ?.takeIf { it.pageId == selected.pageId && it.pageOrdinalFallback == selected.ordinal }
                        ?.y?.toFloat(),
                )
            }.onSuccess { loaded ->
                if (loaded == null || request != loadGeneration) {
                    loaded?.frame?.close()
                    return@onSuccess
                }
                decoded = null
                frame = loaded.frame
                restoreScroll = loaded.restoreScroll
                chapter = loaded.window
                page = loaded.page
                ordinal = loaded.page.ordinal
            }.onFailure {
                decoded?.close()
                decoded = null
                if (request == loadGeneration) {
                    failure = it.localizedMessage ?: "漫画页面加载失败"
                    feedback("manga-load", failure ?: "漫画页面加载失败")
                }
            }
        }
    }

    LaunchedEffect(book.key) { load() }
    LaunchedEffect(restoreScroll, scroll.maxValue, page?.pageId) {
        val target = restoreScroll ?: return@LaunchedEffect
        if (scroll.maxValue <= 0) return@LaunchedEffect
        scroll.scrollTo((target.coerceIn(0f, 1f) * scroll.maxValue).roundToInt())
        restoreScroll = null
    }
    DisposableEffect(reader) { onDispose { frame?.close() } }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val topChrome = topInset + Metrics.mangaToolbarMinHeight.dp + Metrics.mangaToolbarTopInset.dp
    val bottomChrome = bottomInset + if (controls) {
        Metrics.mangaDockFooterMinHeight.dp + Metrics.spaceLarge.dp + Metrics.spaceSmall.dp
    } else {
        Metrics.mangaToolbarTopInset.dp + Metrics.spaceSmall.dp
    }
    val current = frame
    val scrollFraction = if (scroll.maxValue > 0) {
        (scroll.value.toFloat() / scroll.maxValue).coerceIn(0f, 1f)
    } else {
        0f
    }
    val pageState = when {
        current?.content is MangaPageFrame.Content.Image ->
            "漫画第 ${ordinal + 1} 页已显示，滚动 ${(scrollFraction * 100).roundToInt()}%" +
                if (saveConfirmed) "，位置已保存" else ""
        current?.content is MangaPageFrame.Content.Unavailable -> "漫画第 ${ordinal + 1} 页加载失败，原位重试"
        failure != null -> "漫画第 ${ordinal + 1} 页加载失败，原位重试"
        else -> "漫画页面正在加载"
    }

    Box(Modifier.fillMaxSize().background(colors.background).testTag("manga.page")
        .semantics { contentDescription = pageState }) {
        if (failure != null && current == null) {
            MangaUnavailable(ordinal, failure.orEmpty(), onRetry = { load(ordinal) })
        } else if (current?.content is MangaPageFrame.Content.Image) {
            val image = current.content as MangaPageFrame.Content.Image
            val ratio = image.tiles.aspectRatio.toFloat().coerceAtLeast(.05f)
            if (horizontal) {
                Canvas(Modifier.fillMaxSize().padding(top = topChrome, bottom = bottomChrome)
                    .testTag("manga.page.image")) {
                    val width = size.width
                    val height = size.height
                    val h = (width / ratio).coerceAtMost(height)
                    image.tiles.draw(drawContext.canvas.nativeCanvas,
                        RectF(0f, (height - h) / 2f, width, (height + h) / 2f))
                }
            } else BoxWithConstraints(Modifier.fillMaxSize().padding(top = topChrome, bottom = bottomChrome)) {
                val pageHeight = (maxWidth / ratio).coerceAtLeast(maxHeight)
                Box(Modifier.fillMaxSize().verticalScroll(scroll)) {
                    Canvas(Modifier.fillMaxWidth().height(pageHeight).testTag("manga.page.image")) {
                        image.tiles.draw(drawContext.canvas.nativeCanvas, RectF(0f, 0f, size.width, size.height))
                    }
                }
            }
        } else if (current?.content is MangaPageFrame.Content.Unavailable) {
            MangaUnavailable(ordinal, onRetry = { load(ordinal) })
        }
        MangaReaderTopBar(book, "第 ${ordinal + 1} 页", onBack)
        if (controls) Box(Modifier.align(Alignment.BottomCenter)) {
            MangaReaderBottomBar(page = ordinal, total = chapter?.totalPages ?: 0,
                horizontal = horizontal, onPrevious = { if (ordinal > 0) load(ordinal - 1) },
                onNext = { load(ordinal + 1) }, onToggleMode = { horizontal = !horizontal }, onSave = {
                    val window = chapter ?: return@MangaReaderBottomBar
                    val selected = page ?: return@MangaReaderBottomBar
                    val y = if (scroll.maxValue > 0) scroll.value.toDouble() / scroll.maxValue else 0.0
                    scope.launch { readerResult { reader.save(window, selected, .5, y.coerceIn(0.0, 1.0)) }
                        .onSuccess {
                            saveConfirmed = true
                            feedback("manga-save", "漫画位置已保存")
                        }
                        .onFailure { feedback("manga-save", "漫画位置保存失败") } }
                }, onCollapse = { controls = false })
        }
        else {
            Button(
                modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(12.dp)
                    .testTag("manga.controls.expand")
                    .semantics { contentDescription = "展开漫画控制" },
                onClick = { controls = true },
            ) { Text("控制") }
        }
    }
}

private data class MangaLoadedPage(
    val frame: MangaPageFrame,
    val window: M3MangaChapterWindow,
    val page: M3MangaManifestPage,
    val restoreScroll: Float?,
)

@Composable
private fun MangaUnavailable(page: Long, message: String = "", onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize().testTag("manga.page.unavailable")
        .semantics { contentDescription = "漫画第 ${page + 1} 页加载失败，原位重试" },
        contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (message.isNotEmpty()) Text(message)
            Button(onClick = onRetry, modifier = Modifier.testTag("manga.page.retry")
                .semantics { contentDescription = "漫画第 ${page + 1} 页加载失败，原位重试" }) {
                Text("原位重试")
            }
        }
    }
}
