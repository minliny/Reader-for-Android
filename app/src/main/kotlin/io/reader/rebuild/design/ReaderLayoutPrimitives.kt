package io.reader.rebuild.design

import android.animation.ValueAnimator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reader.core.theme.ReaderDesignMetrics

@Composable
internal fun ReaderAdaptiveShell(
    modifier: Modifier = Modifier,
    sidebarWidth: Dp = 240.dp,
    sidebar: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        if (maxWidth >= ReaderDesignMetrics.wideBreakpoint.dp) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.width(sidebarWidth).fillMaxHeight()) { sidebar() }
                Box(Modifier.weight(1f).fillMaxHeight()) { content() }
            }
        } else {
            Box(Modifier.fillMaxSize()) { content() }
        }
    }
}

/**
 * Fades a passive page overlay inside the bounds owned by [ReaderPageScaffold].
 * Callers gate [visible] with [ReaderOverlayState.showsPassiveOverlay] so foreground
 * sheets and dialogs always paint above it.
 */
@Composable
internal fun ReaderBoundedOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
    boundedOverlay: @Composable () -> Unit,
) {
    val reduceMotion = !ValueAnimator.areAnimatorsEnabled()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = ReaderMotion.overlayEnterTransition(reduceMotion),
        exit = ReaderMotion.overlayExitTransition(reduceMotion),
    ) {
        Box(Modifier.fillMaxWidth().clipToBounds()) { boundedOverlay() }
    }
}

@Composable
internal fun ReaderPageScaffold(
    title: String,
    modifier: Modifier = Modifier,
    overlayState: ReaderOverlayState = ReaderOverlayState.hidden,
    content: @Composable () -> Unit,
    boundedOverlay: @Composable () -> Unit = {},
) {
    Box(modifier.fillMaxSize().clipToBounds()) {
        Column(Modifier.fillMaxSize()) {
            if (title.isNotEmpty()) ReaderTopBar(
                title,
                leading = { Spacer(Modifier.width(ReaderDesignMetrics.screenInset.dp)) },
            )
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        }
        ReaderBoundedOverlay(
            visible = overlayState.showsPassiveOverlay,
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
            boundedOverlay = boundedOverlay,
        )
    }
}
