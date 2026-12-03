package io.reader.rebuild.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.reader.core.theme.ReaderDesignMetrics
import com.reader.core.theme.ReaderIconRegistry

@Composable
internal fun ReaderNoCover(
    title: String = "无封面",
    modifier: Modifier = Modifier,
) {
    val colors = LocalReaderColors.current
    // UI_POLISH_SLOT: no-cover-spine-decoration
    Box(
        modifier = modifier
            .background(colors.coverPlaceholder)
            .semantics { contentDescription = title },
        contentAlignment = Alignment.Center,
    ) {
        ReaderIcon(ReaderIconRegistry.shelf, null, size = 28.dp, tint = colors.secondaryText)
    }
}

@Composable
internal fun ReaderBookRow(
    title: String,
    author: String? = null,
    progress: Double? = null,
    modifier: Modifier = Modifier,
    cover: @Composable () -> Unit = { ReaderNoCover(modifier = Modifier.fillMaxSize()) },
) {
    val colors = LocalReaderColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = ReaderDesignMetrics.minimumActionTarget.dp),
        horizontalArrangement = Arrangement.spacedBy(ReaderDesignMetrics.spaceSmall.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(ReaderDesignMetrics.shelfCoverWidth.dp)
                .height(ReaderDesignMetrics.shelfCoverHeight.dp)
                .clip(RoundedCornerShape(ReaderUILocalMetrics.bookRowCoverRadius.dp)),
        ) { cover() }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = readerTextStyle(ReaderDesignMetrics.shelfTitle),
                color = colors.primaryText,
                maxLines = ReaderDesignMetrics.shelfTitleMaxLines,
                overflow = TextOverflow.Ellipsis,
            )
            author?.let {
                Text(
                    text = it,
                    style = readerTextStyle(ReaderDesignMetrics.shelfAuthor),
                    color = colors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            progress?.let {
                LinearProgressIndicator(
                    progress = { it.coerceIn(0.0, 1.0).toFloat() },
                    modifier = Modifier.fillMaxWidth().height(ReaderDesignMetrics.shelfProgressStroke.dp),
                    color = colors.accent,
                    trackColor = colors.progressTrack,
                    drawStopIndicator = {},
                )
            }
        }
    }
}
