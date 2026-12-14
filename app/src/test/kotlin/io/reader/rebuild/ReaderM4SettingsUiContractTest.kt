package io.reader.rebuild

import io.reader.rebuild.features.settings.ReaderM4SettingsTags
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReaderM4SettingsUiContractTest {
    private val expectedTags = mapOf(
        "CARD" to "settings.m4",
        "PASSWORD" to "settings.m4.password",
        "EXPORT" to "settings.m4.export",
        "SHARE" to "settings.m4.share",
        "INSPECT" to "settings.m4.inspect",
        "RESTORE" to "settings.m4.restore",
        "PREVIEW" to "settings.m4.preview",
        "JOURNAL" to "settings.m4.journal",
        "RESUME" to "settings.m4.resume",
        "CLEAR" to "settings.m4.clear",
        "PROGRESS" to "settings.m4.progress",
        "ERROR" to "settings.m4.error",
    )

    @Test
    fun tagsAreStableAndUnique() {
        val actual = mapOf(
            "CARD" to ReaderM4SettingsTags.CARD,
            "PASSWORD" to ReaderM4SettingsTags.PASSWORD,
            "EXPORT" to ReaderM4SettingsTags.EXPORT,
            "SHARE" to ReaderM4SettingsTags.SHARE,
            "INSPECT" to ReaderM4SettingsTags.INSPECT,
            "RESTORE" to ReaderM4SettingsTags.RESTORE,
            "PREVIEW" to ReaderM4SettingsTags.PREVIEW,
            "JOURNAL" to ReaderM4SettingsTags.JOURNAL,
            "RESUME" to ReaderM4SettingsTags.RESUME,
            "CLEAR" to ReaderM4SettingsTags.CLEAR,
            "PROGRESS" to ReaderM4SettingsTags.PROGRESS,
            "ERROR" to ReaderM4SettingsTags.ERROR,
        )

        assertEquals(expectedTags, actual)
        assertEquals(actual.size, actual.values.toSet().size)
        assertTrue(actual.values.all { it.startsWith("settings.m4") })
    }

    @Test
    fun productSettingsWireBackupPreviewResumeProgressAndErrors() {
        val content = source("io/reader/rebuild/features/settings/ReaderM4SettingsContent.kt")
        val settings = source("io/reader/rebuild/features/settings/SettingsScreen.kt")
        val wide = source("io/reader/rebuild/features/settings/ReaderWideSettings.kt")
        val app = source("io/reader/rebuild/features/shell/ReaderApp.kt")

        expectedTags.keys.forEach { name ->
            assertTrue(
                "M4 tag $name must be attached to rendered UI",
                content.contains("testTag(ReaderM4SettingsTags.$name)"),
            )
        }
        listOf(
            "coordinator.export(",
            "coordinator.inspect(",
            "coordinator.prepareAndRecover(",
            "coordinator.resumeAndRecover(",
            "coordinator.clearTerminalJournal(",
            "ReaderShareLauncher.shareOrCleanup(",
            "ReaderDialog(",
            "ReaderTaskProgress(",
        ).forEach { marker ->
            assertTrue("M4 Settings content must contain $marker", content.contains(marker))
        }
        assertTrue(settings.contains("ReaderM4SettingsContent(m4, onPickDocument, onFeedback, onShelfChanged)"))
        assertTrue(settings.contains("ReaderAdaptiveSettings("))
        assertTrue(app.contains("m4 = session.m4"))
        assertTrue(app.contains("onPickDocument = ::pick"))
        assertTrue(app.contains("onShelfChanged = { shelfGeneration++ }"))
        assertTrue(app.contains("onBackup = { navigate(Destination.Settings) }"))
        assertFalse(app.contains("本地备份与恢复暂未开放"))
        assertTrue(
            "Physical rollback evidence must have visible pending/validated states",
            content.contains("ReaderM4ResourceRecoveryState.VALIDATED") &&
                content.contains("回滚资源证据") &&
                content.contains("资源证据待核验") &&
                content.contains("只读导出校验失败"),
        )
        assertTrue(content.contains("ReaderShareOutcome.SHARED"))
        assertTrue(content.contains("ReaderShareOutcome.COPIED"))
        assertTrue(content.contains("ReaderShareOutcome.COPIED_SUMMARY"))
        assertTrue(content.contains("ReaderShareOutcome.COPY_FAILED"))
        assertTrue(content.contains("仅复制安全摘要，未复制完整备份"))
        assertTrue(
            "Deterministic Library47 source-group rejection must be reported without rollback",
            content.contains("READER_M4_EXACT47_SOURCE_GROUPS_UNSUPPORTED") &&
                content.contains("未改动现有书架与原书"),
        )
    }

    @Test
    fun productSettingsOnlyRestoreAPreviewedPackageAndWithdrawAStalePreview() {
        val content = source("io/reader/rebuild/features/settings/ReaderM4SettingsContent.kt")

        assertTrue(
            "Picker callback must ignore completions delivered while an operation is already running",
            content.contains("if (running != null) return@onPickDocument"),
        )
        assertTrue(
            "Restore is offered only for a selected document that has a completed preview",
            content.contains("if (selectedDocument != null && inspection != null)"),
        )
        assertTrue(
            "Restore must bind to the previewed package SHA-256",
            content.contains("coordinator.prepareAndRecover(document, currentPassword, previewed.packageSha256)"),
        )
        assertTrue(
            "A newly picked document must drop the previous preview before it is inspected",
            content.indexOf("selectedDocument = document").let { pick ->
                val reset = content.indexOf("inspection = null", pick)
                val inspect = content.indexOf("coordinator.inspect(", pick)
                pick >= 0 && reset in pick..<inspect
            },
        )
        assertTrue(
            "A restore rejected for an unpreviewed or changed package must withdraw the preview",
            content.contains("if (withdrawn.message in READER_M4_PREVIEW_WITHDRAWN) inspection = null"),
        )
        assertTrue(
            "Notice outcomes must withdraw the stale preview",
            content.indexOf("is ReaderM4RestoreOutcome.Notice ->").let { notice ->
                val reset = content.indexOf("inspection = null", notice)
                val nextBranch = content.indexOf("is ReaderM4RestoreOutcome.Restored ->", notice)
                notice >= 0 && reset in notice..<nextBranch
            },
        )
        assertTrue(content.contains("completion.restoreOutcome(resumed = resumed)"))
    }

    @Test
    fun productSettingsExposePhysicalRollbackRetryKeepLibraryAndStaleReconfirm() {
        val content = source("io/reader/rebuild/features/settings/ReaderM4SettingsContent.kt")

        assertTrue(content.contains("testTag(ReaderM4SettingsTags.RETRY_ROLLBACK)"))
        assertTrue(content.contains("testTag(ReaderM4SettingsTags.KEEP_LIBRARY)"))
        assertTrue(content.contains("coordinator.rollbackExplicit("))
        assertTrue(content.contains("coordinator.keepCurrentLibrary()"))
        assertTrue(content.contains("ReaderM4RollbackLiveProofStaleException"))
        assertTrue(content.contains("备份之后的更改将被丢弃"))
        assertTrue(content.contains("重新回滚"))
        assertTrue(content.contains("保留当前书库"))
    }

    @Test
    fun wideSettingsKeepAllSectionsComposedAndExposeAccessibleTabNavigation() {
        val wide = source("io/reader/rebuild/features/settings/ReaderWideSettings.kt")

        assertTrue(wide.contains("ReaderAdaptiveShell("))
        assertTrue(wide.contains("ReaderSettingsSection.entries"))
        assertTrue(wide.contains("role = Role.Tab"))
        assertTrue(wide.contains("Metrics.minimumActionTarget.dp"))
        assertTrue(wide.contains("bringIntoViewRequester(requester)"))
        assertTrue(
            wide.contains(
                "ReaderSettingsSectionAnchor(anchors.getValue(ReaderSettingsSection.BACKUP), backup)",
            ),
        )
    }

    private fun source(relative: String): String {
        val candidates = listOf(
            File("src/main/kotlin/$relative"),
            File("app/src/main/kotlin/$relative"),
            File(System.getProperty("user.dir"), "src/main/kotlin/$relative"),
            File(System.getProperty("user.dir"), "app/src/main/kotlin/$relative"),
        )
        return candidates.firstOrNull(File::isFile)?.readText()
            ?: error("Cannot locate production source $relative from ${candidates.joinToString()}")
    }
}
