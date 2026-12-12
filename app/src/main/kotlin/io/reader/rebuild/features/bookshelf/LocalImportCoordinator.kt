package io.reader.rebuild.features.bookshelf

import com.reader.core.protocol.BookshelfAddData
import com.reader.core.protocol.BookshelfAddParams
import com.reader.core.protocol.ImportLocalBookFinalizeParams
import com.reader.core.protocol.ImportLocalBookParseParams
import com.reader.core.protocol.ImportLocalBookParseData
import com.reader.core.protocol.ImportLocalBookPersistParams
import com.reader.core.protocol.ImportLocalBookRollbackParams
import com.reader.core.protocol.ImportLocalBookRollbackToken
import com.reader.core.protocol.LocalBookParseParams
import com.reader.core.protocol.ReaderM1
import com.reader.core.protocol.ReaderProtocolJson
import io.reader.rebuild.core.CoreRejected
import io.reader.rebuild.core.CoreRuntimeActor
import io.reader.rebuild.host.storage.AuthorizedDocument
import io.reader.rebuild.host.storage.FileAndAssetHost
import io.reader.rebuild.host.storage.StagedDocument
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
internal enum class Phase { STAGED, PERSISTING, RETAINING, SHELVING, FINALIZING, ROLLING_BACK, CLEANING }

@Serializable
internal data class Journal(
    val transactionId: String, val bookId: String, val sourceSha256: String, val stagedPath: String,
    val phase: Phase, val rollbackToken: ImportLocalBookRollbackToken? = null,
    val title: String? = null, val author: String = "", val kind: String? = null,
)

internal fun interface ImportPhaseProbe {
    fun afterJournal(phase: Phase, transactionId: String)
}

internal data class ImportRecoveryReport(val recovered: List<String>, val unresolved: List<String>)

internal class LocalImportCoordinator(
    private val core: CoreRuntimeActor,
    private val files: FileAndAssetHost,
    private val phaseProbe: ImportPhaseProbe = ImportPhaseProbe { _, _ -> },
) {
    private val imports = Mutex()

    suspend fun import(document: AuthorizedDocument): BookshelfAddData = imports.withLock {
        // Once admitted, this operation settles under its journal independently of its observing UI.
        withContext(NonCancellable + Dispatchers.IO) { perform(files.stage(document.name, document.open)) }
    }

    suspend fun pending(): List<String> = imports.withLock {
        withContext(Dispatchers.IO) {
            files.journals.listFiles().orEmpty().filter { it.extension == "json" }.mapNotNull { file ->
                val id = runCatching { UUID.fromString(file.nameWithoutExtension) }.getOrNull()
                id?.toString()
            }.sorted()
        }
    }

    suspend fun verify(id: String): Boolean = imports.withLock {
        withContext(NonCancellable + Dispatchers.IO) { recoverJournal(id).resolved }
    }

    /**
     * Settle every host journal after a cold start. PERSISTING replays the
     * deterministic Core parse/persist for a transaction that never crossed
     * its commit boundary. RETAINING and later phases use the durable Core
     * rollback token for real finalize/rollback, never a local inference.
     */
    suspend fun recoverAll(): ImportRecoveryReport = imports.withLock {
        withContext(NonCancellable + Dispatchers.IO) {
            val recovered = mutableListOf<String>()
            val unresolved = mutableListOf<String>()
            files.journals.listFiles().orEmpty()
                .filter { it.extension == "json" }
                .sortedBy(File::getName)
                .forEach { file ->
                    val id = runCatching { UUID.fromString(file.nameWithoutExtension).toString() }.getOrNull()
                    if (id == null) {
                        unresolved += file.name
                    } else {
                        val result = runCatching { recoverJournal(id) }
                        if (result.getOrNull()?.resolved == true) recovered += id
                        else unresolved += id
                    }
                }
            ImportRecoveryReport(recovered, unresolved)
        }
    }

    private suspend fun perform(staged: StagedDocument): BookshelfAddData {
        var token: ImportLocalBookRollbackToken? = null
        var title: String? = null
        var author = ""
        var kind: String? = null
        fun writeJournal(phase: Phase) {
            files.writeJournal(staged.transactionId, ReaderProtocolJson.encodeToString(Journal(
                staged.transactionId.toString(), staged.bookId, staged.sha256, staged.file.absolutePath,
                phase, token, title, author, kind,
            )))
            phaseProbe.afterJournal(phase, staged.transactionId.toString())
        }
        fun clean() {
            writeJournal(Phase.CLEANING)
            files.cleanStage(staged)
            files.removeJournal(staged.transactionId)
        }
        writeJournal(Phase.STAGED)
        val parsed = try {
            core.call(ReaderM1.importParse, ImportLocalBookParseParams(input = LocalBookParseParams(
                bookId = staged.bookId, fileName = staged.file.name, filePath = staged.file.absolutePath,
            ))).also {
                check(it.preview.summary.book.variables?.get("localBookSourceSha256") == staged.sha256) { "Core original SHA-256 differs from staged bytes" }
                check(it.preview.summary.integrity?.readability?.wireValue == "complete")
            }
        } catch (failure: Exception) {
            clean()
            throw failure
        }
        title = parsed.preview.summary.book.title
        author = parsed.preview.summary.book.author
        kind = parsed.preview.summary.book.kind
        writeJournal(Phase.PERSISTING)
        val persisted = core.call(ReaderM1.importPersist, ImportLocalBookPersistParams(staged.transactionId.toString(), parsed))
        token = persisted.rollbackToken
        check(token.token.transactionId == staged.transactionId.toString())
        suspend fun rollback(failure: Exception): Nothing {
            writeJournal(Phase.ROLLING_BACK)
            val receipt = core.call(ReaderM1.importRollback, ImportLocalBookRollbackParams(requireNotNull(token)))
            check(receipt.data.restored && receipt.data.bookId == staged.bookId)
            clean()
            throw failure
        }
        val book = persisted.persisted.data.book
        writeJournal(Phase.RETAINING)
        try {
            check(book.bookId == staged.bookId)
            files.retain(staged)
        } catch (failure: Exception) { rollback(failure) }
        writeJournal(Phase.SHELVING)
        val shelf = try {
            core.call(ReaderM1.bookshelfAdd, BookshelfAddParams(
                sourceId = "local", bookId = book.bookId, title = book.title, author = book.author,
                kind = book.kind, requireReadable = true,
            ))
        } catch (failure: CoreRejected) {
            // Reconcile a terminal rejection against the authoritative shelf before compensating.
            val current = core.call(ReaderM1.bookshelfGet, com.reader.core.protocol.BookshelfGetParams("local", book.bookId))
            if (current.book == null) rollback(failure)
            throw failure
        }
        check(shelf.bookId == book.bookId && shelf.sourceId == "local")
        writeJournal(Phase.FINALIZING)
        val final = core.call(ReaderM1.importFinalize, ImportLocalBookFinalizeParams(requireNotNull(token)))
        check(final.data.finalized && final.data.bookId == book.bookId)
        clean()
        return shelf
    }

    private data class RecoveryResult(val resolved: Boolean)

    private suspend fun recoverJournal(id: String): RecoveryResult {
        val identity = requireNotNull(runCatching { UUID.fromString(id) }.getOrNull())
        val journalFile = File(files.journals, "$id.json")
        if (!journalFile.exists()) return RecoveryResult(true)
        check(journalFile.length() <= 2_097_152)
        var journal = ReaderProtocolJson.decodeFromString<Journal>(journalFile.readText())
        check(journal.transactionId == id)
        val stage = StagedDocument(identity, File(journal.stagedPath), journal.sourceSha256)
        check(stage.bookId == journal.bookId)

        suspend fun save(phase: Phase, token: ImportLocalBookRollbackToken? = journal.rollbackToken) {
            journal = journal.copy(phase = phase, rollbackToken = token)
            files.writeJournal(identity, ReaderProtocolJson.encodeToString(journal))
            phaseProbe.afterJournal(phase, id)
        }

        suspend fun finish() {
            files.cleanStage(stage)
            files.removeJournal(identity)
        }

        when (journal.phase) {
            Phase.STAGED, Phase.CLEANING -> {
                finish()
                return RecoveryResult(true)
            }
            Phase.PERSISTING -> {
                if (journal.rollbackToken == null) {
                    val parsed = parseForRecovery(stage)
                    val book = parsed.preview.summary.book
                    journal = journal.copy(title = book.title, author = book.author, kind = book.kind)
                    val persisted = core.call(ReaderM1.importPersist,
                        ImportLocalBookPersistParams(id, parsed))
                    check(persisted.rollbackToken.token.transactionId == id)
                    journal = journal.copy(rollbackToken = persisted.rollbackToken)
                    save(Phase.RETAINING, persisted.rollbackToken)
                } else {
                    save(Phase.RETAINING)
                }
            }
            else -> Unit
        }

        val token = journal.rollbackToken
        if (journal.phase in setOf(Phase.RETAINING, Phase.SHELVING) && token == null) {
            return RecoveryResult(false)
        }
        if (journal.phase == Phase.ROLLING_BACK) {
            if (token == null) return RecoveryResult(false)
            val receipt = core.call(ReaderM1.importRollback, ImportLocalBookRollbackParams(token))
            if (!receipt.data.restored || receipt.data.bookId != journal.bookId) return RecoveryResult(false)
            save(Phase.CLEANING, token)
            finish()
            return RecoveryResult(true)
        }
        if (journal.phase == Phase.RETAINING) {
            if (stage.file.exists()) {
                files.retain(stage)
            } else {
                files.authorize(journal.sourceSha256)
            }
            save(Phase.SHELVING, token)
        }
        if (journal.phase == Phase.SHELVING) {
            val membership = core.call(ReaderM1.bookshelfGet,
                com.reader.core.protocol.BookshelfGetParams("local", journal.bookId))
            if (membership.book?.bookId != journal.bookId) {
                val title = journal.title ?: return RecoveryResult(false)
                try {
                    core.call(ReaderM1.bookshelfAdd, BookshelfAddParams(
                        sourceId = "local", bookId = journal.bookId, title = title, author = journal.author,
                        kind = journal.kind, requireReadable = true,
                    ))
                } catch (_: CoreRejected) {
                    val current = core.call(ReaderM1.bookshelfGet,
                        com.reader.core.protocol.BookshelfGetParams("local", journal.bookId))
                    if (current.book?.bookId != journal.bookId) return RecoveryResult(false)
                }
            }
            if (membership.original?.sha256 != journal.sourceSha256) {
                val current = core.call(ReaderM1.bookshelfGet,
                    com.reader.core.protocol.BookshelfGetParams("local", journal.bookId))
                if (current.original?.sha256 != journal.sourceSha256) return RecoveryResult(false)
            }
            files.authorize(journal.sourceSha256)
            save(Phase.FINALIZING, token)
        }
        if (journal.phase == Phase.FINALIZING) {
            if (token == null) return RecoveryResult(false)
            val result = core.call(ReaderM1.importFinalize, ImportLocalBookFinalizeParams(token))
            if (!result.data.finalized || result.data.bookId != journal.bookId) return RecoveryResult(false)
            save(Phase.CLEANING, token)
            finish()
        }
        return RecoveryResult(true)
    }

    private suspend fun parseForRecovery(stage: StagedDocument): ImportLocalBookParseData {
        val parsed = core.call(ReaderM1.importParse, ImportLocalBookParseParams(input = LocalBookParseParams(
            bookId = stage.bookId, fileName = stage.file.name, filePath = stage.file.absolutePath,
        )))
        check(parsed.preview.summary.book.variables?.get("localBookSourceSha256") == stage.sha256) {
            "Core original SHA-256 differs from staged bytes"
        }
        check(parsed.preview.summary.integrity?.readability?.wireValue == "complete")
        return parsed
    }
}
