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


/** ReaderViewModel shelf responsibilities kept in the same package. */

fun ReaderViewModel.showShelfManagement() {
    if (state.value.busy || state.value.route != ReaderRoute.Bookshelf) return
    ++generation; shelfRead?.cancel(); delayedSave?.cancel()
    mutableState.update { it.copy(route = ReaderRoute.Management, error = null) }
    shelfManagement.open()
}

fun ReaderViewModel.setShelfQuery(query: String) {
    if (state.value.busy || state.value.route != ReaderRoute.Bookshelf) return
    mutableState.update { it.copy(shelfQuery = query) }
    shelfRead?.cancel()
    shelfRead = viewModelScope.launch { delay(250); refreshBooks() }
}

fun ReaderViewModel.setShelfOrder(sort: LibrarySort, direction: LibrarySortDirection = state.value.shelfDirection) {
    if (state.value.busy || state.value.route != ReaderRoute.Bookshelf) return
    shelfRead?.cancel()
    preferences.edit().putString("shelfSort", sort.name).putString("shelfDirection", direction.name).apply()
    mutableState.update { it.copy(shelfSort = sort, shelfDirection = direction) }
    refreshBooks()
}

fun ReaderViewModel.importDocument(uri: Uri) {
    if (state.value.busy || !state.value.pendingReady || state.value.pendingImports.isNotEmpty()) return
    perform { request ->
        val imported = library.importDocument(uri)
        if (request == generation) mutableState.update {
            it.copy(importRevision = it.importRevision + 1, lastImportedBookId = imported.id)
        }
        // Import's successful receipt is independent of the following projection read.
        val books = readShelf()
        if (request == generation) mutableState.update {
            it.copy(books = books, ready = true, route = ReaderRoute.Bookshelf)
        }
    }
}

fun ReaderViewModel.reconcilePendingImports() {
    if (state.value.busy) return
    perform { request ->
        library.reconcilePendingImports()
        val pending = library.pendingImports()
        val books = readShelf()
        if (request == generation) mutableState.update {
            it.copy(books = books, ready = true, pendingImports = pending, pendingReady = true)
        }
    }
}

fun ReaderViewModel.reconcilePendingPosition(pending: PendingPosition, expectedRoute: ReaderRoute, expectedReadingOwner: Long?) {
    if (pending.sourceId != "local") return
    if (state.value.busy || state.value.route != expectedRoute || state.value.reading?.identity != expectedReadingOwner ||
        state.value.pendingPositions.none { it.id == pending.id && it.bookId == pending.bookId }) return
    perform { request ->
        if (state.value.route != expectedRoute || state.value.reading?.identity != expectedReadingOwner ||
            state.value.pendingPositions.none { it.id == pending.id && it.bookId == pending.bookId }) return@perform
        var originalRejection: CoreCommandException? = null
        try { library.reconcilePendingPosition(pending.bookId, pending.id) }
        catch (rejected: CoreCommandException) { originalRejection = rejected }
        val positions = library.pendingPositions()
        val books = readShelf()
        if (request == generation) mutableState.update {
            it.copy(pendingPositions = positions, books = books, error = originalRejection?.userMessage())
        }
    }
}

fun ReaderViewModel.beginNewPositionIntent(owner: Long, chapterToken: String, retainedIds: List<String>) {
    val reading = state.value.reading ?: return
    if (state.value.busy || state.value.route != ReaderRoute.Reading || reading.identity != owner ||
        reading.chapter.sessionToken != chapterToken || !reading.ebookPresented ||
        reading.newPositionIntent != null || retainedIds.isEmpty() || retainedIds.distinct().size != retainedIds.size ||
        state.value.pendingPositions.filter { it.sourceId == "local" && it.bookId == reading.book.id }.map { it.id }.toSet() != retainedIds.toSet()) return
    perform { request ->
        val current = state.value.reading
        if (current == null || !sameReadingScope(current, reading) || current.newPositionIntent != null ||
            state.value.route != ReaderRoute.Reading ||
            state.value.pendingPositions.filter { it.sourceId == "local" && it.bookId == reading.book.id }.map { it.id }.toSet() != retainedIds.toSet()) return@perform
        val intent = library.beginNewPositionIntent(reading.book.id, reading.chapter.index, chapterToken, retainedIds.toList())
        check(intent.sourceId == "local" && intent.bookId == reading.book.id && intent.chapterIndex == reading.chapter.index &&
            intent.sessionToken == chapterToken && intent.bodyVersion == reading.chapter.bodyVersion &&
            intent.processingVersion == reading.chapter.processingVersion && intent.retainedUnknownIds.toSet() == retainedIds.toSet())
        if (request != generation) return@perform
        mutableState.update { state ->
            val active = state.reading
            if (active == null || state.route != ReaderRoute.Reading || !sameReadingScope(active, reading)) state
            else state.copy(reading = active.copy(newPositionIntent = intent, newPositionIntentPresented = false), lastPositionSaveAttempt = null)
        }
        // Existing actual Ready may be submitted once; never manufacture a JS/Native probe.
        val mount = ebookMount
        val ready = mount?.ready
        if (mount != null && ready != null && currentEbookMount(mount.view) === mount)
            observeNewPositionReady(mount, ready)
    }
}

fun ReaderViewModel.showSettings() {
    if (state.value.route in setOf(ReaderRoute.OnlineReading, ReaderRoute.OnlineDirectory, ReaderRoute.MangaReading)) return
    if (!state.value.busy) {
        if (state.value.route == ReaderRoute.Reading) retireTts()
        if (state.value.route == ReaderRoute.Management) shelfManagement.retirePresentation()
        if (state.value.route == ReaderRoute.Online) onlineSources.leave()
        mutableState.update { it.copy(route = ReaderRoute.Settings, error = null) }
    }
}

fun ReaderViewModel.showBookshelf() {
    if (state.value.route == ReaderRoute.MangaReading) { closeMangaReading(); return }
    if (state.value.onlineReading != null) { exitOnlineReading(); return }
    if (state.value.route == ReaderRoute.OnlineDirectory) { backOnlineDirectory(); return }
    if (state.value.reading != null) { exitReading(); return }
    if (!state.value.busy) {
        val fromOnline = state.value.route == ReaderRoute.Online
        if (fromOnline) onlineSources.leave()
        val fromManagement = state.value.route == ReaderRoute.Management
        if (fromManagement) shelfManagement.retirePresentation()
        mutableState.update { it.copy(route = ReaderRoute.Bookshelf, error = null) }
        if (fromManagement || fromOnline) refreshBooks()
    }
}
