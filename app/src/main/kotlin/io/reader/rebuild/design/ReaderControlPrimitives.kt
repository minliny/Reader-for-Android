package io.reader.rebuild.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reader.core.theme.ReaderDesignMetrics
import com.reader.core.theme.ReaderIconMapping

internal enum class ReaderButtonKind { FILLED, QUIET, DESTRUCTIVE }

@Composable
internal fun ReaderButton(
    title: String,
    modifier: Modifier = Modifier,
    systemImage: ReaderIconMapping? = null,
    kind: ReaderButtonKind = ReaderButtonKind.FILLED,
    fillsWidth: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = LocalReaderColors.current
    val targetModifier = modifier
        .then(if (fillsWidth) Modifier.fillMaxWidth() else Modifier)
        .defaultMinSize(
            minWidth = ReaderDesignMetrics.minimumActionTarget.dp,
            minHeight = ReaderDesignMetrics.minimumActionTarget.dp,
        )
    val iconTint = when (kind) {
        ReaderButtonKind.FILLED -> colors.onAccent
        ReaderButtonKind.DESTRUCTIVE -> colors.danger
        ReaderButtonKind.QUIET -> colors.primaryText
    }
    val content: @Composable () -> Unit = {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            systemImage?.let { ReaderIcon(it, null, size = 18.dp, tint = iconTint) }
            Text(
                text = title,
                style = readerTextStyle(ReaderDesignMetrics.rowLabel),
                textAlign = TextAlign.Center,
            )
        }
    }
    // UI_POLISH_SLOT: button-press-decoration
    // Material ripple carries the current press state until the shared press decoration lands.
    // Recreate the platform semantics node when a caller changes the visible label.
    key(title, kind) {
        when (kind) {
            ReaderButtonKind.FILLED -> Button(
                onClick = onClick,
                modifier = targetModifier,
                enabled = enabled,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentFill,
                    contentColor = colors.onAccent,
                    disabledContainerColor = colors.mutedFill,
                    disabledContentColor = colors.secondaryText,
                ),
                contentPadding = PaddingValues(horizontal = ReaderDesignMetrics.controlInlineSpacing.dp),
            ) { content() }

            ReaderButtonKind.QUIET,
            ReaderButtonKind.DESTRUCTIVE -> OutlinedButton(
                onClick = onClick,
                modifier = targetModifier,
                enabled = enabled,
                shape = CircleShape,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (kind == ReaderButtonKind.DESTRUCTIVE) colors.danger else colors.outline,
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (kind == ReaderButtonKind.DESTRUCTIVE) colors.danger else colors.primaryText,
                    disabledContentColor = colors.secondaryText,
                ),
                contentPadding = PaddingValues(horizontal = ReaderDesignMetrics.controlInlineSpacing.dp),
            ) { content() }
        }
    }
}

@Composable
internal fun ReaderCard(
    modifier: Modifier = Modifier,
    padding: Dp = ReaderDesignMetrics.cardPadding.dp,
    content: @Composable () -> Unit,
) {
    val colors = LocalReaderColors.current
    androidx.compose.material3.Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ReaderDesignMetrics.cardRadius.dp),
        color = colors.surface,
        contentColor = colors.primaryText,
        border = BorderStroke(1.dp, colors.outline),
    ) {
        Column(Modifier.padding(padding)) { content() }
    }
}

@Composable
internal fun ReaderToggleRow(
    title: String,
    detail: String? = null,
    isOn: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalReaderColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = ReaderDesignMetrics.minimumActionTarget.dp)
            .toggleable(value = isOn, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = ReaderDesignMetrics.rowBlockSpacing.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ReaderDesignMetrics.spaceSmall.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = readerTextStyle(ReaderDesignMetrics.rowLabel), color = colors.primaryText)
            detail?.let {
                Text(it, style = readerTextStyle(ReaderDesignMetrics.rowDetail), color = colors.secondaryText)
            }
        }
        Switch(checked = isOn, onCheckedChange = null)
    }
}

@Composable
internal fun <T> ReaderSegmentedControl(
    options: List<T>,
    selected: T,
    title: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalReaderColors.current
    val trackShape = RoundedCornerShape(ReaderDesignMetrics.segmentedTrackRadius.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(trackShape)
            .background(colors.segmentTrack)
            .background(Brush.verticalGradient(0f to colors.segmentTrackTopShade, 0.38f to Color.Transparent))
            .border(0.75.dp, colors.segmentTrackBorder, trackShape)
            .padding(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEach { option ->
                val active = option == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(ReaderDesignMetrics.minimumActionTarget.dp)
                        .clip(CircleShape)
                        .background(if (active) colors.accentFill else Color.Transparent)
                        .selectable(selected = active, role = Role.Tab, onClick = { onSelect(option) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = title(option),
                        style = readerTextStyle(ReaderDesignMetrics.rowLabel),
                        color = if (active) colors.onAccent else colors.primaryText,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ReaderChoiceRow(
    title: String,
    detail: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalReaderColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = ReaderDesignMetrics.minimumActionTarget.dp)
            .clip(RoundedCornerShape(ReaderDesignMetrics.inputRadius.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ReaderDesignMetrics.spaceSmall.dp),
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = colors.accent,
                unselectedColor = colors.outline,
            ),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = readerTextStyle(ReaderDesignMetrics.rowLabel),
                color = if (selected) colors.accent else colors.primaryText,
            )
            detail?.let {
                Text(it, style = readerTextStyle(ReaderDesignMetrics.rowDetail), color = colors.secondaryText)
            }
        }
    }
}
