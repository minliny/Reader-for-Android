package io.reader.rebuild.features.source

import com.reader.core.protocol.M2SourceCheckReport
import com.reader.core.protocol.M2SourceCheckReportContentKind
import com.reader.core.protocol.M2SourceCheckReportMode
import com.reader.core.protocol.M2SourceCheckReportStepsItem
import com.reader.core.protocol.M2SourceCheckReportStepsItemLevel
import com.reader.core.protocol.M2SourceCheckReportStepsItemStatus
import com.reader.core.protocol.M2SourceCheckReportVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Core always reports L1..L5. Requested levels after the failing one are never
 * executed and keep the initial `blocked` status without a reason, matching
 * `source_check_report::start` + `source_check_report::record`.
 */
private fun report(
    failing: Triple<M2SourceCheckReportStepsItemLevel, M2SourceCheckReportStepsItemStatus, String?>? = null,
    contentKind: M2SourceCheckReportContentKind? = null,
): M2SourceCheckReport {
    val failIndex = failing?.first?.let { target -> M2SourceCheckReportStepsItemLevel.entries.indexOf(target) }
        ?: M2SourceCheckReportStepsItemLevel.entries.size
    return M2SourceCheckReport(
        version = M2SourceCheckReportVersion.V2,
        mode = M2SourceCheckReportMode.SEARCH,
        traceId = "source-check-run:7:1",
        inputDigest = "b".repeat(64),
        contentKind = contentKind,
        steps = M2SourceCheckReportStepsItemLevel.entries.take(5).mapIndexed { index, level ->
            when {
                index < failIndex -> M2SourceCheckReportStepsItem(level, requested = true, executed = true,
                    status = M2SourceCheckReportStepsItemStatus.PASS, durationMs = (index + 1) * 20L)
                index == failIndex && failing != null -> M2SourceCheckReportStepsItem(level, requested = true, executed = true,
                    status = failing.second, durationMs = 300L, reason = failing.third)
                else -> M2SourceCheckReportStepsItem(level, requested = true, executed = false,
                    status = M2SourceCheckReportStepsItemStatus.BLOCKED, durationMs = 0L)
            }
        },
    )
}

/** Core `source_check_run_failure_kind` vocabulary: the only reasons Core emits. */
private fun failure(level: M2SourceCheckReportStepsItemLevel, reason: String?) = Triple(level, M2SourceCheckReportStepsItemStatus.FAIL, reason)

private fun row(sourceId: String, report: M2SourceCheckReport?) = SourceReportRow(sourceId, sourceId, report)

class SourceReportSummaryTest {
    @Test
    fun unsupportedContentIsNotPassedAndNotFailed() {
        // L1-L4 pass + L5 not_supported: the text reader cannot verify the capability, so the
        // source is neither passed nor a rule failure. Same verdict as HarmonyOS and iOS.
        for (kind in listOf(M2SourceCheckReportContentKind.IMAGE, M2SourceCheckReportContentKind.URL_ONLY)) {
            val result = row("https://comic.example", report(
                Triple(M2SourceCheckReportStepsItemLevel.L5, M2SourceCheckReportStepsItemStatus.NOT_SUPPORTED, "parse"), kind,
            )).result
            assertEquals(kind.wireValue, SourceReportFilter.NOT_EXECUTED, result)
        }
    }

    @Test
    fun failedStepWinsOverBlockedCancelledAndUnsupportedSteps() {
        for (reason in listOf("network", "login", "storage", "request", "parse")) {
            val failed = row("https://$reason.example", report(failure(M2SourceCheckReportStepsItemLevel.L2, reason)))
            assertEquals(reason, SourceReportFilter.FAILED, failed.result)
        }
        // Unknown or future Core reason codes stay a plain failure, never a pass.
        assertEquals(SourceReportFilter.FAILED, row("https://unknown.example",
            report(failure(M2SourceCheckReportStepsItemLevel.L3, "quantum_flux"))).result)
    }

    @Test
    fun cancelledAndBlockedWithoutFailureAreNotExecuted() {
        val cancelled = report(Triple(M2SourceCheckReportStepsItemLevel.L2, M2SourceCheckReportStepsItemStatus.CANCELLED, null))
        assertEquals(SourceReportFilter.NOT_EXECUTED, row("https://cancelled.example", cancelled).result)
        assertEquals(SourceReportFilter.NOT_EXECUTED, row("https://none.example", null).result)
    }

    @Test
    fun allPassingStepsPassAndStaleOrErroredRowsAreNotExecutedOrFailed() {
        assertEquals(SourceReportFilter.PASSED, row("https://pass.example", report()).result)
        assertEquals(SourceReportFilter.NOT_EXECUTED, row("https://stale.example", report()).copy(stale = true).result)
        assertEquals(SourceReportFilter.FAILED, row("https://error.example", null).copy(error = true).result)
    }

    @Test
    fun diagnosticTextCoversCoreReasonsLegacyCodesAndUnsupportedContentKinds() {
        val coreExpected = mapOf(
            "network" to "网络请求或连接失败，请检查网络环境或站点连通性后重试。",
            "login" to "书源需要登录验证，请先登录账号后再重新检测。",
            "storage" to "本地书源数据读取异常，请确认书源已保存后重试。",
            "request" to "请求构造失败，请检查搜索或请求规则配置。",
            "parse" to "规则解析失败，未提取到预期内容，请检查当前层级规则。",
        )
        for ((reason, expected) in coreExpected) {
            assertEquals(reason, expected, sourceDiagnosticText(M2SourceCheckReportStepsItemStatus.FAIL, reason))
        }

        val legacyExpected = mapOf(
            "SOURCE_DISABLED" to "书源已停用",
            "HTTP_ERROR" to "服务响应失败",
            "TIMEOUT" to "请求超时",
            "CAPABILITY_UNAVAILABLE" to "所需平台能力不可用",
            "LOGIN_REQUIRED" to "需要登录后重新检测",
            "no_search_results" to "没有找到匹配结果",
        )
        for ((reason, expected) in legacyExpected) {
            assertEquals(reason, expected, sourceDiagnosticText(M2SourceCheckReportStepsItemStatus.FAIL, reason))
        }

        // Unknown / custom reasons (including golden scene fixtures) use the generic fallback.
        assertEquals(
            "可检查当前层级规则后重新检测。",
            sourceDiagnosticText(M2SourceCheckReportStepsItemStatus.FAIL, "未匹配到正文选择器"),
        )
        assertNull(sourceDiagnosticText(M2SourceCheckReportStepsItemStatus.PASS, null))
        assertNull(sourceDiagnosticText(M2SourceCheckReportStepsItemStatus.FAIL, null))

        // NOT_SUPPORTED overrides reason="parse" and reason=null, dispatching by contentKind.
        val unsupportedExpected = listOf(
            M2SourceCheckReportContentKind.IMAGE to "当前为图片/漫画内容，纯文本阅读器暂不支持正文文本校验。",
            M2SourceCheckReportContentKind.URL_ONLY to "当前仅返回外部链接，纯文本阅读器暂不支持正文文本校验。",
            M2SourceCheckReportContentKind.AUDIO to "当前为有声/音频内容，纯文本阅读器暂不支持正文文本校验。",
            null to "该书源内容类型当前不支持纯文本校验。",
        )
        for ((kind, expected) in unsupportedExpected) {
            for (reason in listOf("parse", null)) {
                assertEquals(
                    "${kind?.wireValue}:$reason",
                    expected,
                    sourceDiagnosticText(M2SourceCheckReportStepsItemStatus.NOT_SUPPORTED, reason, kind),
                )
            }
        }
    }
}
