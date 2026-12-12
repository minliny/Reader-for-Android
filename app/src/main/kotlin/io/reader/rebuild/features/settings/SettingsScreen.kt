package io.reader.rebuild.features.settings

import androidx.compose.runtime.Composable
import io.reader.rebuild.features.reading.ReadingAppearance
import io.reader.rebuild.host.storage.AuthorizedDocument

@Composable
internal fun SettingsScreen(
    theme: AppAppearance,
    reading: ReadingAppearance,
    shelfSort: ShelfSort,
    keepAwake: Boolean,
    onTheme: (AppAppearance) -> Unit,
    onReading: (ReadingAppearance) -> Unit,
    onSort: (ShelfSort) -> Unit,
    onKeepAwake: (Boolean) -> Unit,
    m4: ReaderM4Coordinator,
    onPickDocument: ((AuthorizedDocument) -> Unit) -> Unit,
    onFeedback: (String, String) -> Unit,
    onShelfChanged: () -> Unit,
) {
    ReaderAdaptiveSettings(
        appearance = { ReaderSettingsAppearanceSection(theme, onTheme) },
        general = { ReaderSettingsGeneralSection(reading, keepAwake, onReading, onKeepAwake) },
        backup = { ReaderM4SettingsContent(m4, onPickDocument, onFeedback, onShelfChanged) },
        shelf = { ReaderSettingsShelfSection(shelfSort, onSort) },
        paper = { ReaderSettingsPaperSection(reading, onReading) },
    )
}
