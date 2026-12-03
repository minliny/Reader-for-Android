package io.reader.rebuild.features.settings

import io.reader.rebuild.core.CoreRejected
import java.io.IOException
import kotlinx.coroutines.CancellationException

internal data class ReaderM4ResourceBatchResult(
    val receipts: List<ReaderM4ResourceReceipt>,
    val failures: List<ReaderM4ResourceBatchFailure> = emptyList(),
    val failureCode: String? = null,
)

internal data class ReaderM4ResourceBatchFailure(
    val bookId: String,
    val code: String,
)

internal suspend fun collectM4ResourceBatch(
    coverage: List<ReaderM4OriginalCoverage>,
    restore: suspend (ReaderM4OriginalCoverage) -> ReaderM4ResourceReceipt,
): ReaderM4ResourceBatchResult {
    val receipts = ArrayList<ReaderM4ResourceReceipt>(coverage.size)
    val failures = ArrayList<ReaderM4ResourceBatchFailure>(coverage.size)
    var firstFailure: Exception? = null
    for (item in coverage) {
        try {
            receipts += restore(item)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            if (firstFailure == null) firstFailure = failure
            failures += ReaderM4ResourceBatchFailure(item.bookId, m4ResourceFailureCode(failure))
        }
    }
    return ReaderM4ResourceBatchResult(
        receipts,
        failures,
        firstFailure?.let(::m4ResourceFailureCode),
    )
}

internal fun m4ResourceFailureCode(error: Exception): String = when (error) {
    is CoreRejected -> error.detail.code.wireValue
    is ReaderM4ValidationException -> "INVALID_RESPONSE"
    is IOException -> "IO_ERROR"
    else -> error.javaClass.simpleName
}
