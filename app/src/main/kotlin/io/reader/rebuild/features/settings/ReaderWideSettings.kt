package io.reader.rebuild.features.settings

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.reader.core.theme.ReaderDesignMetrics as Metrics
import com.reader.core.theme.ReaderPaperThemes
import io.reader.rebuild.design.LocalReaderColors
import io.reader.rebuild.design.ReaderAdaptiveShell
import io.reader.rebuild.design.ReaderButton
import io.reader.rebuild.design.ReaderButtonKind
import io.reader.rebuild.design.ReaderCard
import io.reader.rebuild.design.ReaderChoiceRow
import io.reader.rebuild.design.ReaderSegmentedControl
import io.reader.rebuild.design.ReaderToggleRow
import io.reader.rebuild.design.readerTextStyle
import io.reader.rebuild.features.reading.ReadingAppearance
import kotlinx.coroutines.launch

internal enum class ReaderSettingsSection(val title: String, val tag: String) {
    APPEARANCE("外观", "appearance"),
    GENERAL("通用", "general"),
    BACKUP("本地备份与恢复", "backup"),
    SHELF("书架", "shelf"),
    PAPER("默认阅读纸底", "paper"),
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ReaderAdaptiveSettings(
    appearance: @Composable () -> Unit,
    general: @Composable () -> Unit,
    backup: @Composable () -> Unit,
    shelf: @Composable () -> Unit,
    paper: @Composable () -> Unit,
) {
    val anchors = remember {
        ReaderSettingsSection.entries.associateWith { BringIntoViewRequester() }
    }
    val scope = rememberCoroutineScope()
    var selected by rememberSaveable { mutableStateOf(ReaderSettingsSection.APPEARANCE) }

    ReaderAdaptiveShell(
        modifier = Modifier.fillMaxSize(),
        sidebarWidth = 240.dp,
        sidebar = {
            ReaderSettingsSectionNavigation(
                selected = selected,
                onSelect = { section ->
                    selected = section
                    scope.launch { anchors.getValue(section).bringIntoView() }
                },
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Metrics.screenInset.dp),
            verticalArrangement = Arrangement.spacedBy(Metrics.spaceMedium.dp),
        ) {
            ReaderSettingsSectionAnchor(anchors.getValue(ReaderSettingsSection.APPEARANCE), appearance)
            ReaderSettingsSectionAnchor(anchors.getValue(ReaderSettingsSection.GENERAL), general)
            ReaderSettingsSectionAnchor(anchors.getValue(ReaderSettingsSection.BACKUP), backup)
            ReaderSettingsSectionAnchor(anchors.getValue(ReaderSettingsSection.SHELF), shelf)
            ReaderSettingsSectionAnchor(anchors.getValue(ReaderSettingsSection.PAPER), paper)
        }
    }
}

@Composable
private fun ReaderSettingsSectionNavigation(
    selected: ReaderSettingsSection,
    onSelect: (ReaderSettingsSection) -> Unit,
) {
    val colors = LocalReaderColors.current
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(
                start = Metrics.screenInset.dp,
                top = Metrics.screenInset.dp,
                end = Metrics.spaceSmall.dp,
                bottom = Metrics.screenInset.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp),
    ) {
        Text(
            text = "设置",
            modifier = Modifier.padding(
                start = Metrics.spaceSmall.dp,
                bottom = Metrics.spaceSmall.dp,
            ),
            style = readerTextStyle(Metrics.pageTitle),
            color = colors.primaryText,
        )
        ReaderSettingsSection.entries.forEach { section ->
            val active = section == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = Metrics.minimumActionTarget.dp)
                    .clip(RoundedCornerShape(Metrics.inputRadius.dp))
                    .background(if (active) colors.accentTint else Color.Transparent)
                    .selectable(
                        selected = active,
                        role = Role.Tab,
                        onClick = { onSelect(section) },
                    )
                    .testTag("settings.section.${section.tag}")
                    .padding(
                        horizontal = Metrics.spaceSmall.dp,
                        vertical = Metrics.spaceExtraSmall.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = section.title,
                    style = readerTextStyle(Metrics.rowLabel),
                    color = if (active) colors.accent else colors.primaryText,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReaderSettingsSectionAnchor(
    requester: BringIntoViewRequester,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requester),
    ) {
        content()
    }
}

@Composable
internal fun ReaderSettingsAppearanceSection(
    theme: AppAppearance,
    onTheme: (AppAppearance) -> Unit,
) {
    ReaderCard {
        Column(verticalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp)) {
            Text("外观", style = readerTextStyle(Metrics.sectionHeading))
            ReaderSegmentedControl(
                options = AppAppearance.entries,
                selected = theme,
                title = AppAppearance::title,
                onSelect = onTheme,
            )
        }
    }
}

@Composable
internal fun ReaderSettingsGeneralSection(
    reading: ReadingAppearance,
    keepAwake: Boolean,
    onReading: (ReadingAppearance) -> Unit,
    onKeepAwake: (Boolean) -> Unit,
) {
    ReaderCard {
        Column(verticalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp)) {
            Text("通用", style = readerTextStyle(Metrics.sectionHeading))
            ReaderToggleRow("阅读时保持屏幕常亮", isOn = keepAwake, onChange = onKeepAwake)
            Text("阅读模式", style = readerTextStyle(Metrics.rowDetail))
            ReaderSegmentedControl(
                options = listOf(false, true),
                selected = reading.scrolling,
                title = { if (it) "滚动" else "分页" },
                onSelect = { onReading(reading.copy(scrolling = it)) },
            )
        }
    }
}

@Composable
internal fun ReaderSettingsShelfSection(
    shelfSort: ShelfSort,
    onSort: (ShelfSort) -> Unit,
) {
    ReaderCard {
        Column(verticalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp)) {
            Text("书架", style = readerTextStyle(Metrics.sectionHeading))
            ShelfSort.entries.forEach { sort ->
                ReaderChoiceRow(sort.title, selected = shelfSort == sort, onClick = { onSort(sort) })
            }
        }
    }
}

@Composable
internal fun ReaderSettingsPaperSection(
    reading: ReadingAppearance,
    onReading: (ReadingAppearance) -> Unit,
) {
    ReaderCard {
        Column(verticalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp)) {
            Text("默认阅读纸底", style = readerTextStyle(Metrics.sectionHeading))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp),
                verticalArrangement = Arrangement.spacedBy(Metrics.spaceExtraSmall.dp),
            ) {
                ReaderPaperThemes.all.forEach { paper ->
                    val selected = reading.paper.id == paper.id
                    ReaderButton(
                        title = paper.displayName,
                        kind = if (selected) ReaderButtonKind.FILLED else ReaderButtonKind.QUIET,
                        onClick = { onReading(reading.copy(paperId = paper.id)) },
                    )
                }
            }
        }
    }
}
