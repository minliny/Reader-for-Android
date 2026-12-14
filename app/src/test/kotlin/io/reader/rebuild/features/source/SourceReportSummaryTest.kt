package io.reader.rebuild.features.source

import com.reader.core.protocol.M2SourceCheckReport
import com.reader.core.protocol.M2SourceCheckReportContentKind
import com.reader.core.protocol.M2SourceCheckReportMode
import com.reader.core.protocol.M2SourceCheckReportStepsItem
import com.reader.core.protocol.M2SourceCheckReportStepsItemLevel
import com.reader.core.protocol.M2SourceCheckReportStepsItemStatus
import com.reader.core.protocol.M2SourceCheckReportVersion
import org.junit.Assert.assertEquals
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
}
