package io.reader.rebuild.features.reading

import com.reader.core.protocol.BookmarkCreateData
import com.reader.core.protocol.BookmarkCreateParams
import com.reader.core.protocol.BookmarkDeleteData
import com.reader.core.protocol.BookmarkDeleteParams
import com.reader.core.protocol.BookmarkOperationExpected
import com.reader.core.protocol.BookmarkOperationExpectedCreate
import com.reader.core.protocol.BookmarkOperationExpectedDelete
import com.reader.core.protocol.BookmarkOperationQueryParams
import com.reader.core.protocol.BookmarkOperationReceipt
import com.reader.core.protocol.BookmarkOperationReceiptPhase
import com.reader.core.protocol.BookmarkOperationResultCreate
import com.reader.core.protocol.BookmarkOperationResultDelete
import com.reader.core.protocol.ReaderM1
import com.reader.core.protocol.ReaderProtocolJson
import io.reader.rebuild.core.CoreRuntimeActor
import java.io.File
import java.io.FileOutputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
internal data class BookmarkOperationIntent(
    val operationId: String,
    val sequence: Long,
    val create: BookmarkCreateParams? = null,
    val delete: BookmarkDeleteParams? = null,
) {
    init {
        require((create == null) != (delete == null))
        require(create?.operationId == operationId || delete?.operationId == operationId)
        require(create?.sequence == sequence || delete?.sequence == sequence)
    }

    val expected: BookmarkOperationExpected
        get() = create?.let { BookmarkOperationExpectedCreate(params = it) }
            ?: BookmarkOperationExpectedDelete(params = requireNotNull(delete))
}

internal interface BookmarkOperationProbe {
    fun afterJournal(intent: BookmarkOperationIntent)
    fun afterCoreCommit(intent: BookmarkOperationIntent) = Unit
    fun beforeSettle(receipt: BookmarkOperationReceipt) = Unit
}

internal class BookmarkOperationJournal(root: File) {
    private val file = File(root, "operations.json")

    @Synchronized fun entries(): List<BookmarkOperationIntent> {
        if (!file.isFile) return emptyList()
        check(file.length() <= MAX_BYTES) { "Bookmark operation journal exceeds its size budget" }
        return ReaderProtocolJson.decodeFromString(file.readText())
    }

    @Synchronized fun remember(intent: BookmarkOperationIntent) {
        val entries = entries()
        check(entries.none { it.operationId == intent.operationId }) { "Bookmark operation already journaled" }
        write(entries + intent)
    }

    @Synchronized fun forget(operationId: String) {
        val entries = entries()
        if (entries.none { it.operationId == operationId }) return
        write(entries.filterNot { it.operationId == operationId })
    }

    private fun write(entries: List<BookmarkOperationIntent>) {
        if (entries.isEmpty()) {
            Files.deleteIfExists(file.toPath())
            return
        }
        val parent = checkNotNull(file.absoluteFile.parentFile).also { it.mkdirs() }
        val staged = File.createTempFile(".bookmark-operation-", ".partial", parent)
        try {
            val bytes = ReaderProtocolJson.encodeToString(entries).toByteArray()
            check(bytes.size <= MAX_BYTES)
            FileOutputStream(staged).use { output ->
                output.write(bytes)
                output.fd.sync()
            }
            try {
                Files.move(staged.toPath(), file.toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(staged.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            staged.delete()
        }
    }

    private companion object {
        const val MAX_BYTES = 1_048_576
    }
}

internal data class BookmarkRecoveryReport(val recovered: List<String>, val unresolved: List<String>)

internal class BookmarkOperationCoordinator(
    private val core: CoreRuntimeActor,
    private val journal: BookmarkOperationJournal,
    private val probe: BookmarkOperationProbe? = null,
) {
    private val operations = Mutex()

    suspend fun create(params: BookmarkCreateParams): BookmarkCreateData = operations.withLock {
        withContext(NonCancellable) {
            drain()
            val intent = newIntent(create = params)
            executeCreate(intent)
        }
    }

    suspend fun delete(params: BookmarkDeleteParams): BookmarkDeleteData = operations.withLock {
        withContext(NonCancellable) {
            drain()
            val intent = newIntent(delete = params)
            executeDelete(intent)
        }
    }

    suspend fun recoverAll(): BookmarkRecoveryReport = operations.withLock {
        withContext(NonCancellable) {
            val recovered = mutableListOf<String>()
            val unresolved = mutableListOf<String>()
            val entries = journal.entries().sortedBy(BookmarkOperationIntent::sequence)
            settleUnknownHead(entries)
            for (intent in entries) {
                val result = runCatching { recover(intent) }
                if (result.isSuccess) recovered += intent.operationId else unresolved += intent.operationId
            }
            BookmarkRecoveryReport(recovered, unresolved)
        }
    }

    private suspend fun drain() {
        drainHead()
        journal.entries().sortedBy(BookmarkOperationIntent::sequence).forEach { recover(it) }
    }

    private suspend fun drainHead() {
        settleUnknownHead(journal.entries())
    }

    private suspend fun settleUnknownHead(entries: List<BookmarkOperationIntent>) {
        val head = core.call(ReaderM1.bookmarkOperationQuery, BookmarkOperationQueryParams()).head ?: return
        val local = entries.firstOrNull {
            it.operationId == head.operationId && it.sequence == head.sequence
        }
        if (local == null) {
            val receipt = core.call(ReaderM1.bookmarkOperationQuery, BookmarkOperationQueryParams(
                operationId = head.operationId,
            )).receipt ?: error("Core bookmark head has no exact receipt")
            settle(receipt)
        }
    }

    private suspend fun newIntent(
        create: BookmarkCreateParams? = null,
        delete: BookmarkDeleteParams? = null,
    ): BookmarkOperationIntent {
        val coreHead = core.call(ReaderM1.bookmarkOperationQuery, BookmarkOperationQueryParams()).head?.sequence ?: 0L
        val localHead = journal.entries().maxOfOrNull(BookmarkOperationIntent::sequence) ?: 0L
        val sequence = maxOf(coreHead, localHead) + 1L
        val operationId = "${UUID.randomUUID()}/$sequence"
        return if (create != null) {
            BookmarkOperationIntent(operationId, sequence, create = create.copy(
                operationId = operationId, sequence = sequence,
            ))
        } else {
            BookmarkOperationIntent(operationId, sequence, delete = requireNotNull(delete).copy(
                operationId = operationId, sequence = sequence,
            ))
        }
    }

    private suspend fun executeCreate(intent: BookmarkOperationIntent): BookmarkCreateData {
        val params = requireNotNull(intent.create)
        journal.remember(intent)
        probe?.afterJournal(intent)
        val result = try {
            core.call(ReaderM1.bookmarkCreate, params)
        } catch (failure: Exception) {
            recoverOrThrow(intent, failure)
        }
        probe?.afterCoreCommit(intent)
        settleCreate(intent, result)
        return result
    }

    private suspend fun executeDelete(intent: BookmarkOperationIntent): BookmarkDeleteData {
        val params = requireNotNull(intent.delete)
        journal.remember(intent)
        probe?.afterJournal(intent)
        val result = try {
            core.call(ReaderM1.bookmarkDelete, params)
        } catch (failure: Exception) {
            recoverOrThrow(intent, failure)
        }
        probe?.afterCoreCommit(intent)
        settleDelete(intent, result)
        return result
    }

    private suspend fun settleCreate(intent: BookmarkOperationIntent, result: BookmarkCreateData): BookmarkCreateData {
        val receipt = query(intent) ?: error("Bookmark create has no exact Core receipt")
        val actual = receipt.outcome as? BookmarkOperationResultCreate
            ?: error("Bookmark receipt action changed")
        check(actual.result == result)
        settle(receipt)
        return result
    }

    private suspend fun settleDelete(intent: BookmarkOperationIntent, result: BookmarkDeleteData): BookmarkDeleteData {
        val receipt = query(intent) ?: error("Bookmark delete has no exact Core receipt")
        val actual = receipt.outcome as? BookmarkOperationResultDelete
            ?: error("Bookmark receipt action changed")
        check(actual.result == result)
        settle(receipt)
        return result
    }

    private suspend fun recover(intent: BookmarkOperationIntent) {
        var receipt = query(intent)
        if (receipt == null) {
            if (intent.create != null) core.call(ReaderM1.bookmarkCreate, intent.create)
            else core.call(ReaderM1.bookmarkDelete, requireNotNull(intent.delete))
            receipt = query(intent) ?: error("Core did not retain the original bookmark operation")
        }
        settle(receipt)
    }

    private suspend fun settle(receipt: BookmarkOperationReceipt) {
        if (receipt.phase == BookmarkOperationReceiptPhase.COMMITTED) {
            probe?.beforeSettle(receipt)
            core.call(ReaderM1.bookmarkOperationSettle, receipt.binding)
        }
        journal.forget(receipt.binding.operationId)
    }

    private suspend fun query(intent: BookmarkOperationIntent): BookmarkOperationReceipt? =
        core.call(ReaderM1.bookmarkOperationQuery, BookmarkOperationQueryParams(
            operationId = intent.operationId,
            expected = intent.expected,
        )).receipt

    private suspend fun <T> recoverOrThrow(intent: BookmarkOperationIntent, failure: Exception): T {
        val receipt = try {
            query(intent)
        } catch (queryFailure: Exception) {
            if (queryFailure !== failure) failure.addSuppressed(queryFailure)
            throw failure
        }
        if (receipt == null) {
            journal.forget(intent.operationId)
            throw failure
        }
        settle(receipt)
        @Suppress("UNCHECKED_CAST")
        return when (val outcome = receipt.outcome) {
            is BookmarkOperationResultCreate -> outcome.result as T
            is BookmarkOperationResultDelete -> outcome.result as T
        }
    }
}
