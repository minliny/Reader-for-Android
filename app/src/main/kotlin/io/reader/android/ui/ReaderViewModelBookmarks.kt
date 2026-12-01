package io.reader.android.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.reader.android.runtime.ChapterItem
import io.reader.android.runtime.LibraryBook
import io.reader.android.runtime.ReaderRemoteShelfBook
import io.reader.android.runtime.ReaderOnlineChapter
import io.reader.android.runtime.ReaderOnlineNeighbor
import io.reader.android.runtime.ReaderOnlineReadingWindowSnapshot
import io.reader.android.runtime.ReaderOnlineWindowSchedule
import io.reader.android.runtime.ReaderOnlineOriginalObservation
import io.reader.android.runtime.ReaderOnlineOriginalPending
import io.reader.android.runtime.ReaderOnlineDirectoryNode
import io.reader.android.runtime.ReaderTextPresentationKind
import io.reader.android.runtime.ShelfBookKey
import io.reader.android.runtime.ReaderChapter
import io.reader.android.runtime.ReaderLibrary
import io.reader.android.runtime.ReaderLocalBookFormat
import io.reader.android.runtime.ReaderTtsPlaybackCommands
import io.reader.android.runtime.ReaderTtsPlaybackCoordinator
import io.reader.android.runtime.ReaderTtsPlaybackState
import io.reader.android.runtime.ReaderTtsPlaybackStatus
import io.reader.android.runtime.ReaderTtsChapterRef
import io.reader.android.runtime.ReaderTtsFailurePolicy
import io.reader.android.runtime.ReaderTtsQueueCallbackResult
import io.reader.android.runtime.ReaderTtsQueueSetRateResult
import io.reader.android.runtime.ReaderTtsQueueSnapshot
import io.reader.android.runtime.ReaderTtsSliceStatus
import io.reader.android.runtime.ReaderTtsSlicingStrategy
import io.reader.android.runtime.AndroidTextToSpeechEngine
import io.reader.android.runtime.ReaderEbookViewLease
import io.reader.android.runtime.ReaderEbookViewPreparation
import io.reader.android.ui.ebookdraft.ReaderEbookReady
import io.reader.android.ui.ebookdraft.ReaderEbookVisibleAnchor
import io.reader.android.ui.ebookdraft.ReaderEbookRenderFailure
import io.reader.android.ui.ebookdraft.ReaderEbookBodyTap
import io.reader.android.ui.ebookdraft.ReaderEbookSelectionState
import io.reader.android.runtime.PendingImport
import io.reader.android.runtime.PendingPosition
import io.reader.android.runtime.ReaderNewPositionIntent
import io.reader.android.runtime.ReaderPositionSaveResult
import io.reader.android.runtime.PendingOperationException
import io.reader.android.runtime.coreProtocolPending
import io.reader.android.runtime.CoreProtocolReference
import io.reader.android.ReaderApplication
import io.reader.android.runtime.CoreCommandException
import io.reader.android.runtime.CoreReadTimeoutException
import io.reader.android.runtime.LibrarySort
import io.reader.android.runtime.LibrarySortDirection
import io.reader.android.runtime.ReaderBookmark
import io.reader.android.runtime.PendingBookmark
import io.reader.android.runtime.ReaderContentSearchSession
import io.reader.android.runtime.ReaderContentSearchCloseObservation
import io.reader.android.runtime.ReaderSearchCloseScope
import io.reader.android.runtime.ReaderSearchCloseConfirmation
import io.reader.android.runtime.ReaderSearchClosePublicationPolicy
import io.reader.android.runtime.ReaderContentSearchHit
import io.reader.android.runtime.BookmarkTargetStaleException
import io.reader.android.runtime.ContentSearchPendingException
import io.reader.android.runtime.ReaderMangaChapterRequest
import io.reader.android.runtime.ReaderMangaDirectoryNode
import io.reader.android.runtime.ReaderMangaDirectoryPage
import io.reader.android.runtime.ReaderMangaDirectoryUnavailable
import java.io.FileNotFoundException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.runBlocking
import java.util.concurrent.Executor


/** ReaderViewModel bookmarks responsibilities kept in the same package. */

fun ReaderViewModel.showBookmarks() {
    if (state.value.busy || state.value.reading == null) return
    retireSearch()
    mutableState.update { it.copy(readerPanel = ReaderPanel.Bookmarks, controlsVisible = true, bookmarkError = null) }
    loadBookmarks()
}

fun ReaderViewModel.loadBookmarks() {
    val reading = state.value.reading ?: return
    if (state.value.busy) return
    perform(bookmarkOwner = true) { request ->
        val bookmarks = library.bookmarks(reading.book.id)
        val pending = library.pendingBookmarks()
        if (request == generation && state.value.reading?.identity == reading.identity) mutableState.update {
            it.copy(bookmarks = bookmarks, bookmarksReady = true, bookmarkError = null, pendingBookmarks = pending)
        }
    }
}

fun ReaderViewModel.createVisibleBookmark(owner: Long) {
    val reading = state.value.reading ?: return
    if (reading.identity != owner || state.value.readerPanel != ReaderPanel.Bookmarks || state.value.busy ||
        state.value.pendingBookmarks.isNotEmpty() || state.value.pendingPosition != null) return
    val offset = reading.visibleScalarOffset
    val start = io.reader.android.runtime.ReaderTextCoordinates.utf16Offset(reading.chapter.text, offset)
    val end = io.reader.android.runtime.ReaderTextCoordinates.utf16Offset(reading.chapter.text,
        (offset + 80).coerceAtMost(reading.chapter.scalarCount))
    perform(bookmarkOwner = true) { request ->
        val created = library.createBookmark(reading.book.id, reading.chapter.index, offset, reading.chapter.sessionToken,
            excerpt = reading.chapter.text.substring(start, end))
        if (request == generation && state.value.reading?.identity == reading.identity) mutableState.update {
            it.copy(bookmarks = listOf(created) + it.bookmarks.filterNot { old -> old.id == created.id },
                bookmarkRevision = it.bookmarkRevision + 1, lastCreatedBookmark = created,
                bookmarksReady = true, bookmarkError = null, error = "已添加书签")
        }
    }
}

fun ReaderViewModel.requestDeleteBookmark(bookmark: ReaderBookmark, owner: Long) {
    val reading = state.value.reading ?: return
    if (reading.identity != owner || state.value.readerPanel != ReaderPanel.Bookmarks || state.value.busy ||
        bookmark.bookId != reading.book.id || state.value.pendingBookmarks.isNotEmpty()) return
    deletionOwner = reading.identity
    mutableState.update { it.copy(bookmarkDeletion = bookmark) }
}

fun ReaderViewModel.dismissBookmarkDeletion(identity: String) {
    if (state.value.bookmarkDeletion?.id != identity) return
    deletionOwner = null
    mutableState.update { it.copy(bookmarkDeletion = null) }
}

fun ReaderViewModel.confirmBookmarkDeletion(identity: String) {
    val bookmark = state.value.bookmarkDeletion ?: return
    val reading = state.value.reading ?: return
    if (bookmark.id != identity || deletionOwner != reading.identity || bookmark.bookId != reading.book.id ||
        state.value.busy || state.value.pendingBookmarks.isNotEmpty()) return
    dismissBookmarkDeletion(identity)
    perform(bookmarkOwner = true) { request ->
        val deletion = library.deleteBookmark(bookmark.bookId, bookmark.time, reading.chapter.sessionToken)
        if (request == generation && state.value.reading?.identity == reading.identity) mutableState.update {
            it.copy(bookmarks = if (deletion.deleted) it.bookmarks.filterNot { old -> old.time == deletion.time } else it.bookmarks,
                bookmarkRevision = it.bookmarkRevision + 1, bookmarkError = null,
                error = if (deletion.deleted) "已删除书签" else "书签未发生删除")
        }
        // A following projection failure does not erase the write's original receipt.
        val bookmarks = try { library.bookmarks(reading.book.id) }
        catch (cancelled: CancellationException) { throw cancelled }
        catch (error: Exception) {
            if (request == generation) mutableState.update { it.copy(bookmarkError = "删除已核对，书签列表暂时无法刷新。") }
            return@perform
        }
        if (request == generation && state.value.reading?.identity == reading.identity) mutableState.update {
            it.copy(bookmarks = bookmarks, bookmarksReady = true, bookmarkError = null)
        }
    }
}

fun ReaderViewModel.reconcileBookmark(pending: PendingBookmark) {
    if (state.value.busy || state.value.pendingBookmarks.none { it.id == pending.id && it.bookId == pending.bookId }) return
    perform(bookmarkOwner = true) { request ->
        var rejected: CoreCommandException? = null
        val result = try { library.reconcilePendingBookmark(pending.bookId, pending.id) }
        catch (original: CoreCommandException) { rejected = original; null }
        val stillPending = library.pendingBookmarks()
        if (request == generation) mutableState.update {
            it.copy(pendingBookmarks = stillPending, bookmarkError = rejected?.userMessage(),
                bookmarkRevision = if (result != null) it.bookmarkRevision + 1 else it.bookmarkRevision,
                lastCreatedBookmark = result?.bookmark ?: it.lastCreatedBookmark)
        }
        if (state.value.reading?.book?.id == pending.bookId) {
            val bookmarks = try { library.bookmarks(pending.bookId) }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) {
                if (request == generation) mutableState.update { it.copy(bookmarkError = "原书签操作已核对，列表暂时无法刷新。") }
                return@perform
            }
            if (request == generation) mutableState.update { it.copy(bookmarks = bookmarks, bookmarksReady = true) }
        }
    }
}

fun ReaderViewModel.openBookmark(bookmark: ReaderBookmark, owner: Long) {
    val reading = state.value.reading ?: return
    if (reading.identity != owner || state.value.readerPanel != ReaderPanel.Bookmarks || state.value.busy ||
        state.value.pendingPosition != null || bookmark.bookId != reading.book.id || state.value.bookmarks.none { it == bookmark }) return
    retireTts()
    perform(bookmarkOwner = true) { request ->
        persist(reading)
        val chapter = library.openBookmark(bookmark)
        if (request == generation && state.value.reading?.identity == reading.identity) mutableState.update {
            it.copy(reading = ReadingSession(request, reading.book, chapter, bookmark.scalarOffset, reading.format),
                readerPanel = null, controlsVisible = false, bookmarkError = null, lastPositionSaveAttempt = null)
        }
    }
}

fun ReaderViewModel.showContentSearch() {
    if (state.value.busy || state.value.reading == null) return
    mutableState.update { it.copy(readerPanel = ReaderPanel.Search, controlsVisible = true, bookmarkDeletion = null) }
}

fun ReaderViewModel.setContentSearchQuery(query: String) {
    if (state.value.busy) return
    retireSearch()
    mutableState.update { it.copy(searchQuery = query) }
}

fun ReaderViewModel.searchContent() {
    val reading = state.value.reading ?: return
    val query = state.value.searchQuery.trim()
    if (query.isEmpty() || state.value.searchBusy || state.value.busy || state.value.pendingSearchClose != null) return
    retireSearch()
    val request = ++searchGeneration
    mutableState.update { it.copy(searchBusy = true, searchError = null) }
    viewModelScope.launch {
        try {
            val page = library.startContentSearch(reading.book.id, query, 20)
            if (request != searchGeneration || state.value.reading?.identity != reading.identity ||
                state.value.readerPanel != ReaderPanel.Search) {
                library.closeContentSearch(page.session)
                return@launch
            }
            mutableState.update { it.copy(searchSession = page.session, searchResults = page.results,
                searchCursor = page.nextCursor, searchHasMore = page.hasMore, searchReady = true) }
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (pending: ContentSearchPendingException) {
            retainProtocolPending(pending)
            mutableState.update { it.copy(pendingSearchClose = pending.session) }
        }
        catch (error: Exception) { if (request == searchGeneration && !retainProtocolPending(error)) mutableState.update {
            it.copy(searchError = error.userMessage(), searchHasMore = false, searchCursor = null, searchSession = null)
        } }
        finally { if (request == searchGeneration) mutableState.update { it.copy(searchBusy = false) } }
    }
}

fun ReaderViewModel.nextContentSearch() {
    val captured = state.value
    val session = captured.searchSession ?: return
    val cursor = captured.searchCursor ?: return
    if (captured.searchBusy || !captured.searchHasMore) return
    val request = searchGeneration
    mutableState.update { it.copy(searchBusy = true, searchError = null) }
    viewModelScope.launch {
        try {
            val page = library.nextContentSearch(session, cursor)
            if (request == searchGeneration && state.value.searchSession?.id == session.id &&
                state.value.readerPanel == ReaderPanel.Search) mutableState.update {
                it.copy(searchResults = it.searchResults + page.results, searchCursor = page.nextCursor,
                    searchHasMore = page.hasMore, searchReady = true)
            }
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (pending: ContentSearchPendingException) {
            retainProtocolPending(pending)
            mutableState.update { it.copy(pendingSearchClose = pending.session) }
            if (request == searchGeneration) mutableState.update {
                it.copy(searchSession = null, searchCursor = null, searchHasMore = false)
            }
        }
        catch (error: Exception) { if (request == searchGeneration && !retainProtocolPending(error)) mutableState.update {
            it.copy(searchError = error.userMessage(), searchHasMore = false, searchCursor = null, searchSession = null)
        } }
        finally { if (request == searchGeneration) mutableState.update { it.copy(searchBusy = false) } }
    }
}

fun ReaderViewModel.openContentSearchHit(hit: ReaderContentSearchHit, owner: Long) {
    val captured = state.value
    val reading = captured.reading ?: return
    val session = captured.searchSession ?: return
    if (reading.identity != owner || captured.readerPanel != ReaderPanel.Search || captured.busy || captured.searchBusy || captured.pendingPosition != null ||
        hit.bookId != reading.book.id || captured.searchResults.none { it.id == hit.id }) return
    retireTts()
    perform { request ->
        persist(reading)
        val chapter = library.openContentSearchHit(session, hit)
        if (request == generation && state.value.searchSession?.id == session.id) {
            retireSearch()
            mutableState.update { it.copy(reading = ReadingSession(request, reading.book, chapter, hit.chapterOffset, reading.format),
                readerPanel = null, controlsVisible = false, lastPositionSaveAttempt = null) }
        }
    }
}

internal fun ReaderViewModel.publishSearchClose(scope: ReaderSearchCloseScope?, observation: ReaderContentSearchCloseObservation?) {
    if (scope == null) return
    mutableState.update { current ->
        if (current.searchCloseInFlight != scope) current else {
            val confirmation = ReaderSearchClosePublicationPolicy.confirmed(scope, current.reading?.identity,
                searchGeneration, current.searchCloseInFlight, observation)
            current.copy(searchCloseInFlight = null, lastSearchCloseConfirmation = confirmation)
        }
    }
}

internal fun ReaderViewModel.clearSearchCloseInFlight(scope: ReaderSearchCloseScope?) {
    if (scope != null) mutableState.update { if (it.searchCloseInFlight == scope) it.copy(searchCloseInFlight = null) else it }
}

internal fun ReaderViewModel.retireSearch() {
    val request = ++searchGeneration
    val captured = state.value
    val session = captured.searchSession
    val scope = session?.let { original -> captured.reading?.identity?.let { ReaderSearchCloseScope(it, request, original) } }
    if (session != null) lastRetiredSearchScope = scope
    mutableState.update { it.copy(searchSession = null, searchResults = emptyList(), searchCursor = null,
        searchHasMore = false, searchBusy = false, searchReady = false, searchError = null,
        searchCloseInFlight = scope, lastSearchCloseConfirmation = null) }
    if (session != null) viewModelScope.launch {
        try {
            val observation = library.closeContentSearch(session)
            publishSearchClose(scope, observation)
            mutableState.update { if (it.pendingSearchClose == session) it.copy(pendingSearchClose = null) else it }
        }
        catch (cancelled: CancellationException) { throw cancelled }
        catch (pending: ContentSearchPendingException) {
            retainProtocolPending(pending)
            mutableState.update { it.copy(pendingSearchClose = pending.session) }
        }
        catch (error: Exception) {
            retainProtocolPending(error)
            Log.w("ReaderUI", "Original search cursor close failed", error)
            mutableState.update { it.copy(pendingSearchClose = session) }
        }
        finally { clearSearchCloseInFlight(scope) }
    }
}

fun ReaderViewModel.reconcileSearchClose(session: ReaderContentSearchSession, expectedRoute: ReaderRoute, expectedReadingOwner: Long?) {
    val current = state.value
    if (current.pendingSearchClose != session || current.route != expectedRoute ||
        current.reading?.identity != expectedReadingOwner || current.searchBusy) return
    val generation = searchGeneration
    val scope = lastRetiredSearchScope?.takeIf { it.session == session && it.searchGeneration == generation &&
        it.readingOwner == state.value.reading?.identity }
    mutableState.update { if (scope == null) it.copy(searchBusy = true) else
        it.copy(searchBusy = true, searchCloseInFlight = scope, lastSearchCloseConfirmation = null) }
    viewModelScope.launch {
        try {
            val observation = library.closeContentSearch(session)
            publishSearchClose(scope, observation)
            mutableState.update { if (it.pendingSearchClose == session) it.copy(pendingSearchClose = null) else it }
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (pending: ContentSearchPendingException) {
            retainProtocolPending(pending)
            mutableState.update { it.copy(pendingSearchClose = pending.session) }
        }
        catch (error: Exception) {
            retainProtocolPending(error)
            Log.w("ReaderUI", "Original search close remains unconfirmed", error)
        }
        finally {
            clearSearchCloseInFlight(scope)
            if (generation == searchGeneration) mutableState.update { it.copy(searchBusy = false) }
        }
    }
}

fun ReaderViewModel.closeReaderPanel() {
    retireSearch()
    deletionOwner = null
    mutableState.update { it.copy(readerPanel = null, bookmarkDeletion = null, controlsVisible = true) }
}
