package io.reader.rebuild.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.reader.core.theme.ReaderDesignMetrics

@Composable
internal fun ReaderFloatingBottomBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = LocalReaderColors.current
    Surface(
        modifier = modifier
            .padding(horizontal = ReaderDesignMetrics.screenInset.dp)
            // UI_POLISH_SLOT: shadow-radius-tokenization
            .shadow(
                elevation = ReaderUILocalMetrics.floatingBarShadowElevation.dp,
                shape = CircleShape,
                ambientColor = colors.shadow,
                spotColor = colors.shadow,
            ),
        shape = CircleShape,
        color = colors.elevated.copy(alpha = 0.96f),
        contentColor = colors.primaryText,
        border = BorderStroke(1.dp, colors.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = ReaderDesignMetrics.minimumActionTarget.dp)
                .padding(horizontal = ReaderDesignMetrics.spaceSmall.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(ReaderDesignMetrics.spaceExtraSmall.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
internal fun ReaderSheetShell(
    title: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalReaderColors.current
    // UI_POLISH_SLOT: sheet-drag-handle-decoration
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(ReaderDesignMetrics.spaceMedium.dp),
        verticalArrangement = Arrangement.spacedBy(ReaderDesignMetrics.spaceMedium.dp),
    ) {
        title?.let {
            Text(it, style = readerTextStyle(ReaderDesignMetrics.pageTitle), color = colors.primaryText)
        }
        content()
    }
}

@Composable
internal fun ReaderDialogShell(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = LocalReaderColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(ReaderDesignMetrics.spaceLarge.dp),
        verticalArrangement = Arrangement.spacedBy(ReaderDesignMetrics.spaceSmall.dp),
    ) {
        Text(title, style = readerTextStyle(ReaderDesignMetrics.pageTitle), color = colors.primaryText)
        message?.let {
            Text(it, style = readerTextStyle(ReaderDesignMetrics.rowLabel), color = colors.secondaryText)
        }
        content()
    }
}

/** Themed modal host for [ReaderDialogShell] with explicit confirm and cancel ownership. */
@Composable
internal fun ReaderDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmTitle: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    message: String? = null,
    dismissTitle: String = "取消",
    dismissEnabled: Boolean = true,
    confirmEnabled: Boolean = true,
    content: @Composable () -> Unit = {},
) {
    val colors = LocalReaderColors.current
    Dialog(
        onDismissRequest = { if (dismissEnabled) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = dismissEnabled,
            dismissOnClickOutside = dismissEnabled,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            modifier = modifier
                .padding(horizontal = ReaderDesignMetrics.screenInset.dp)
                .widthIn(min = 280.dp, max = 560.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(ReaderDesignMetrics.cardRadius.dp),
            color = colors.elevated,
            contentColor = colors.primaryText,
            shadowElevation = 6.dp,
        ) {
            ReaderDialogShell(title = title, message = message) {
                content()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        ReaderDesignMetrics.spaceExtraSmall.dp,
                        Alignment.End,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss, enabled = dismissEnabled) {
                        Text(dismissTitle, style = readerTextStyle(ReaderDesignMetrics.rowLabel))
                    }
                    TextButton(onClick = onConfirm, enabled = confirmEnabled) {
                        Text(confirmTitle, style = readerTextStyle(ReaderDesignMetrics.rowLabel))
                    }
                }
            }
        }
    }
}
