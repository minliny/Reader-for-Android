package io.reader.rebuild.features.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.reader.core.theme.ReaderDesignMetrics as Metrics
import com.reader.core.theme.ReaderIconRegistry
import io.reader.rebuild.design.BookCover
import io.reader.rebuild.design.LocalReaderColors
import io.reader.rebuild.design.ReaderButton
import io.reader.rebuild.design.ReaderButtonKind
import io.reader.rebuild.design.ReaderCard
import io.reader.rebuild.design.ReaderFloatingBottomBar
import io.reader.rebuild.design.ReaderIcon
import io.reader.rebuild.design.readerTextStyle
import io.reader.rebuild.features.library.BookReference

@Composable
internal fun BookDetailContent(
    book: BookReference,
    inShelf: Boolean,
    onRead: () -> Unit = {},
    onDirectory: () -> Unit = {},
    onShelf: () -> Unit = {},
    onDownload: (() -> Unit)? = null,
    onSwitch: (() -> Unit)? = null,
) {
    val colors = LocalReaderColors.current
    var introExpanded by remember(book.key) { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(Metrics.screenInset.dp),
            verticalArrangement = Arrangement.spacedBy(Metrics.spaceMedium.dp)) {
            ReaderCard {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    BookCover(book.coverUrl, Modifier.size(Metrics.onlineDetailCoverWidth.dp, Metrics.onlineDetailCoverHeight.dp), Metrics.cardRadius)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(book.title, style = readerTextStyle(Metrics.onlineDetailTitle), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(book.author?.takeIf(String::isNotBlank) ?: "作者未知", color = colors.secondaryText,
                            style = readerTextStyle(Metrics.rowLabel), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (!book.local) book.lastChapter?.takeIf(String::isNotBlank)?.let {
                            Text("最新 · $it", color = colors.secondaryText, style = readerTextStyle(Metrics.rowDetail), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(book.displaySource, color = colors.accent, style = readerTextStyle(Metrics.rowDetail))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(if (book.local) "本地" else "在线", color = colors.secondaryText, style = readerTextStyle(Metrics.rowDetail))
                            if (!book.local && onSwitch != null) TextButton(onClick = onSwitch) {
                                ReaderIcon(ReaderIconRegistry.sourceSwitch, "更换书源", size = 17.dp)
                                Text("更换书源")
                            }
                        }
                    }
                }
            }
            ReaderCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("内容简介", style = readerTextStyle(Metrics.sectionHeading))
                    val intro = book.intro?.takeIf(String::isNotBlank)
                    Text(intro ?: "暂无简介", color = colors.secondaryText,
                        style = readerTextStyle(Metrics.rowLabel), maxLines = if (introExpanded) Int.MAX_VALUE else 5,
                        overflow = if (introExpanded) TextOverflow.Clip else TextOverflow.Ellipsis)
                    if (intro != null && intro.length > 160) {
                        TextButton(onClick = { introExpanded = !introExpanded }) {
                            Text(if (introExpanded) "收起" else "展开")
                        }
                    }
                }
            }
            ReaderCard(padding = 0.dp) {
                Column(Modifier.padding(top = Metrics.cardPadding.dp, bottom = 6.dp)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = Metrics.cardPadding.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("目录预览", style = readerTextStyle(Metrics.sectionHeading))
                        Text(" · ${if (book.local) "4 章" else "在线目录"}", color = colors.secondaryText,
                            style = readerTextStyle(Metrics.rowDetail))
                        Spacer(Modifier.weight(1f))
                        ReaderButton(
                            title = "完整目录",
                            systemImage = ReaderIconRegistry.directory,
                            kind = ReaderButtonKind.QUIET,
                            onClick = onDirectory,
                        )
                    }
                    val preview = listOf("第一章 · 开始", "第二章 · 风起", book.lastChapter ?: "第三章 · 继续阅读", "第四章 · 远方")
                    preview.forEachIndexed { index, title ->
                        val active = title == book.lastChapter
                        Row(Modifier.fillMaxWidth().height(48.dp).clickable(onClick = onDirectory)
                            .background(if (active) colors.accentTint else colors.surface)
                            .padding(horizontal = Metrics.cardPadding.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(title, Modifier.weight(1f), color = if (active) colors.accent else colors.primaryText,
                                style = readerTextStyle(Metrics.rowLabel), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (active) Text("在读", color = colors.accent, style = readerTextStyle(Metrics.shelfProgress), modifier = Modifier.padding(end = 8.dp))
                            ReaderIcon(ReaderIconRegistry.drillIn, "打开章节", size = 20.dp, tint = colors.secondaryText)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Box(Modifier.fillMaxWidth().background(
            Brush.verticalGradient(listOf(colors.background.copy(alpha = 0f), colors.background)),
        ).padding(vertical = 12.dp)) {
            ReaderFloatingBottomBar(Modifier.fillMaxWidth()) {
                ReaderButton(
                    title = if (inShelf) "继续阅读" else "开始阅读",
                    modifier = Modifier.weight(1f),
                    fillsWidth = true,
                    onClick = onRead,
                )
                ReaderButton(
                    title = if (inShelf) "已在书架" else "加入书架",
                    modifier = Modifier.width(110.dp),
                    kind = ReaderButtonKind.QUIET,
                    onClick = onShelf,
                )
            }
        }
    }
}
