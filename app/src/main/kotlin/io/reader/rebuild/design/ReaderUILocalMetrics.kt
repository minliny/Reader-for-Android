package io.reader.rebuild.design

/**
 * Local semantic bridge for Android-only reading-chrome measurements that do not yet have a
 * registry-backed ReaderDesignMetrics entry. Values stay here until they are promoted into the
 * generated design-metrics contract.
 */
internal object ReaderUILocalMetrics {
    // UI_POLISH_SLOT: local-semantic-metrics-promotion
    const val readingControlIslandRadius = 26
    const val readingQuickCardRadius = 16
    const val readingQuickActionRadius = 14
    const val readingPaperSwatchRadius = 10
    const val readingBrightnessRailRadius = 22

    // UI_POLISH_SLOT: local-semantic-metrics-promotion
    const val bookRowCoverRadius = 8
    const val floatingBarShadowElevation = 3
}
