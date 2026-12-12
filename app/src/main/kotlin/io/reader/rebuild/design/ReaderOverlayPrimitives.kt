package io.reader.rebuild.design

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.reader.core.theme.ReaderDesignMetrics

/**
 * Compose counterpart of ReaderDesign/UI/ReaderPrimitives.swift's ReaderOverlayState.
 * Passive overlays are painted above a page, while foreground occupancy yields entirely.
 */
internal data class ReaderOverlayState(
    val passiveVisible: Boolean = false,
    val foregroundOccupied: Boolean = false,
) {
    val showsPassiveOverlay: Boolean get() = passiveVisible && !foregroundOccupied

    companion object {
        val hidden = ReaderOverlayState()
        val passive = ReaderOverlayState(passiveVisible = true)
        val foreground = ReaderOverlayState(foregroundOccupied = true)

        fun fromPresentation(isPresented: Boolean, suspendsUnderlyingContent: Boolean) =
            ReaderOverlayState(
                passiveVisible = isPresented && !suspendsUnderlyingContent,
                foregroundOccupied = suspendsUnderlyingContent,
            )
    }
}

internal object ReaderMotion {
    fun overlayDurationMillis(reduceMotion: Boolean): Int =
        if (reduceMotion) ReaderDesignMetrics.reducedMotionFadeMillis
        else ReaderDesignMetrics.navigationPopMillis

    fun overlayEnterTransition(reduceMotion: Boolean): EnterTransition = fadeIn(
        animationSpec = tween(
            durationMillis = overlayDurationMillis(reduceMotion),
            easing = if (reduceMotion) LinearEasing else LinearOutSlowInEasing,
        ),
    )

    fun overlayExitTransition(reduceMotion: Boolean): ExitTransition = fadeOut(
        animationSpec = tween(
            durationMillis = overlayDurationMillis(reduceMotion),
            easing = if (reduceMotion) LinearEasing else LinearOutSlowInEasing,
        ),
    )
}
