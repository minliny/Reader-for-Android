package io.reader.rebuild.features.manga

import com.reader.core.protocol.BookshelfAddData
import com.reader.core.protocol.BookshelfAddParams
import com.reader.core.protocol.M2BookDetailData
import com.reader.core.protocol.M2BookTocParams
import com.reader.core.protocol.M2ReadingPreparationParams
import com.reader.core.protocol.M2ReadingPreparationParamsAction
import com.reader.core.protocol.M2ReadingPreparationParamsReason
import com.reader.core.protocol.MangaChapterIdentity
import com.reader.core.protocol.MangaFirstImageReceipt
import com.reader.core.protocol.ReaderM1
import com.reader.core.protocol.ReaderM2
import io.reader.rebuild.core.CoreRuntimeActor
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Manga is only admitted after the exact first image has been fetched and
 * decoded. Core binds that proof to an active add intent and the installed TOC.
 */
internal class MangaShelfAdmission(
    private val core: CoreRuntimeActor,
    private val reader: MangaReadingCoordinator,
) {
    suspend fun add(detail: M2BookDetailData): BookshelfAddData {
        val pendingAdd = buildJsonObject {
            put("sourceId", detail.sourceId)
            put("bookId", detail.book.bookId)
            put("title", detail.book.title)
            put("author", detail.book.author)
            detail.book.coverUrl?.let { put("coverUrl", it) }
            detail.book.intro?.let { put("intro", it) }
            detail.book.kind?.let { put("kind", it) }
            detail.book.lastChapter?.let { put("lastChapter", it) }
        }
        val begun = core.call(ReaderM2.readingPreparation, M2ReadingPreparationParams(
            action = M2ReadingPreparationParamsAction.BEGIN,
            sourceId = detail.sourceId,
            bookId = detail.book.bookId,
            reason = M2ReadingPreparationParamsReason.ADD,
            pendingAdd = pendingAdd,
        )).intents.singleOrNull()
            ?: error("Core did not establish one manga add intent")
        check(begun.sourceId == detail.sourceId && begun.bookId == detail.book.bookId &&
            begun.reason == "add" && begun.state == "active")
        var admitted = false
        try {
            core.call(ReaderM2.bookToc, M2BookTocParams(
                preparationRevision = begun.revision,
                sourceId = detail.sourceId,
                bookId = detail.book.bookId,
                tocUrl = detail.tocUrl,
                variables = detail.variables,
            ))
            val prepared = reader.open(
                sourceId = detail.sourceId,
                bookId = detail.book.bookId,
                chapterIndex = 0,
                preparationRevision = begun.revision,
            )
            check(prepared.chapter.chapterIndex == 0L)
            val window = reader.readWindow(0, 1)
            check(window.manifest.pages.firstOrNull()?.ordinal == 0L)
            val page = requireNotNull(window.manifest.pages.firstOrNull())
            val receipt = reader.page(window, page, 720).use { frame ->
                val image = frame.content as? MangaPageFrame.Content.Image
                    ?: error("First manga image is not readable: " +
                        (frame.content as MangaPageFrame.Content.Unavailable).cause.localizedMessage)
                MangaFirstImageReceipt(
                    chapter = MangaChapterIdentity(
                        detail.sourceId, detail.book.bookId, window.manifest.chapter.chapterId,
                    ),
                    chapterIndex = window.chapterIndex,
                    width = image.tiles.encodedWidth.toLong(),
                    height = image.tiles.encodedHeight.toLong(),
                    manifestVersion = window.manifest.manifestVersion,
                    sourceRuleVersion = window.manifest.sourceRuleVersion,
                    decodeRevision = window.manifest.decodeRevision,
                    pageId = page.pageId,
                    resourceRef = page.resourceRef,
                    imageRevision = "sha256:${image.sha256}",
                )
            }
            val added = core.call(ReaderM1.bookshelfAdd, BookshelfAddParams(
                sourceId = detail.sourceId,
                bookId = detail.book.bookId,
                title = detail.book.title,
                author = detail.book.author,
                coverUrl = detail.book.coverUrl,
                intro = detail.book.intro,
                kind = detail.book.kind,
                lastChapter = detail.book.lastChapter,
                mangaFirstImage = receipt,
                preparationRevision = begun.revision,
                requireReadable = true,
            ))
            check(added.sourceId == detail.sourceId && added.bookId == detail.book.bookId)
            admitted = true
            return added
        } catch (failure: Throwable) {
            if (!admitted) runCatching {
                core.call(ReaderM2.readingPreparation, M2ReadingPreparationParams(
                    action = M2ReadingPreparationParamsAction.CANCEL,
                    sourceId = detail.sourceId,
                    bookId = detail.book.bookId,
                    revision = begun.revision,
                ))
            }.onFailure(failure::addSuppressed)
            throw failure
        } finally {
            reader.retire()
        }
    }
}
