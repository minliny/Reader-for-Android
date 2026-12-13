package io.reader.rebuild.features.library

import com.reader.core.protocol.BookshelfEntryData
import com.reader.core.protocol.BookshelfEntryDataContentKind
import com.reader.core.protocol.M2BookDetailBookData
import com.reader.core.protocol.M2BookDetailData
import com.reader.core.protocol.M2BookDetailDataContentKind
import com.reader.core.protocol.M2BookSearchBookData
import com.reader.core.protocol.M2BookSearchDataContentKind
import com.reader.core.protocol.M2CacheBookStatusData
import com.reader.core.protocol.M2CacheChapterState
import com.reader.core.protocol.M2CacheChapterStatusData
import com.reader.core.protocol.M2CacheGlobalStatsData
import io.reader.rebuild.features.downloads.DownloadRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookReferenceMediaAndDownloadTest {
    @Test
    fun `BookReference uses authoritative contentKind instead of guessing manga from tags`() {
        val mangaTaggedHotBlood = BookReference(BookshelfEntryData(
            sourceId = "src-1",
            bookId = "b-1",
            title = "热血海贼",
            author = "作者A",
            kind = "热血",
            contentKind = BookshelfEntryDataContentKind.MANGA,
            addedAt = 1L,
            sortIndex = 0,
        ))
        assertTrue(mangaTaggedHotBlood.isManga())

        val detailManga = BookReference("src-1", "b-2", "Adventures").fromDetail(M2BookDetailData(
            sourceId = "src-1",
            sourceVersion = "v1",
            book = M2BookDetailBookData("b-2", "Adventures", "作者B", kind = "冒险"),
            contentKind = M2BookDetailDataContentKind.MANGA,
        ))
        assertTrue(detailManga.isManga())

        val novelTaggedComicWord = BookReference(BookshelfEntryData(
            sourceId = "src-2",
            bookId = "b-3",
            title = "Plain Novel",
            author = "AuthorC",
            kind = "manga",
            contentKind = BookshelfEntryDataContentKind.TEXT,
            addedAt = 2L,
            sortIndex = 1,
        ))
        assertFalse(novelTaggedComicWord.isManga())

        val detailTextOverride = BookReference("src-2", "b-4", "Novel", kind = "manga").fromDetail(M2BookDetailData(
            sourceId = "src-2",
            sourceVersion = "v1",
            book = M2BookDetailBookData("b-4", "Novel", "AuthorD", kind = "manga"),
            contentKind = M2BookDetailDataContentKind.TEXT,
        ))
        assertFalse(detailTextOverride.isManga())

        val searchManga = BookReference(
            "src-1",
            M2BookSearchBookData(bookId = "b-5", title = "Action", author = "AuthorE", kind = "action"),
            sourceName = "Source 1",
            searchContentKind = M2BookSearchDataContentKind.MANGA,
        )
        assertTrue(searchManga.isManga())
        val searchText = BookReference(
            "src-2",
            M2BookSearchBookData(bookId = "b-6", title = "Poem", author = "AuthorF", kind = "comic"),
            sourceName = "Source 2",
            searchContentKind = M2BookSearchDataContentKind.TEXT,
        )
        assertFalse(searchText.isManga())
    }

    @Test
    fun `DownloadRow startRange skips stuck failed chapter to reach later missing chapters`() {
        val globalStats = M2CacheGlobalStatsData(
            entryCount = 1,
            totalContentBytes = 128,
            queueEntryCount = 1,
            queuedCount = 0,
            inProgressCount = 0,
            completedCount = 1,
            failedCount = 1,
            cancelledCount = 0,
        )
        val row = DownloadRow(
            book = BookReference("src-1", "b-1", "Book"),
            status = M2CacheBookStatusData(
                sourceId = "src-1",
                bookId = "b-1",
                chapterCount = 4,
                tocAvailable = true,
                chapters = listOf(
                    M2CacheChapterStatusData(chapterIndex = 0, title = "Ch0", url = "u0", state = M2CacheChapterState.FAILED, cachedBytes = 0L, attempts = 1L, maxAttempts = 3L),
                    M2CacheChapterStatusData(chapterIndex = 1, title = "Ch1", url = "u1", state = M2CacheChapterState.COMPLETED, cachedBytes = 128L, attempts = 1L, maxAttempts = 3L),
                    M2CacheChapterStatusData(chapterIndex = 2, title = "Ch2", url = "u2", state = M2CacheChapterState.MISSING, cachedBytes = 0L, attempts = 0L, maxAttempts = 3L),
                    M2CacheChapterStatusData(chapterIndex = 3, title = "Ch3", url = "u3", state = M2CacheChapterState.MISSING, cachedBytes = 0L, attempts = 0L, maxAttempts = 3L),
                ),
                cachedCount = 1,
                queuedCount = 0,
                inProgressCount = 0,
                completedCount = 1,
                failedCount = 1,
                cancelledCount = 0,
                missingCount = 2,
                globalStats = globalStats,
            ),
        )
        assertEquals(listOf(2L, 4L), row.startRange)

        val onlyFailed = row.copy(
            status = row.status!!.copy(
                chapters = listOf(M2CacheChapterStatusData(chapterIndex = 0, title = "Ch0", url = "u0", state = M2CacheChapterState.FAILED, cachedBytes = 0L, attempts = 1L, maxAttempts = 3L)),
                chapterCount = 1,
                cachedCount = 0,
                completedCount = 0,
                missingCount = 0,
            ),
        )
        assertEquals(listOf(0L, 1L), onlyFailed.startRange)

        val mangaRow = row.copy(
            book = BookReference("src-1", "b-m", "Manga", contentKind = BookReferenceContentKind.MANGA),
        )
        assertNull(mangaRow.startRange)
    }
}
