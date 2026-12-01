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


/** ReaderViewModel online responsibilities kept in the same package. */

fun ReaderViewModel.showOnlineSources() {
    if (state.value.busy || state.value.route != ReaderRoute.Bookshelf || !state.value.ready) return
    ++generation; shelfRead?.cancel(); delayedSave?.cancel()
    mutableState.update { it.copy(route = ReaderRoute.Online, error = null) }
    onlineSources.open()
}

internal fun ReaderViewModel.sameOnline(original: ReaderOnlineReadingUi): Boolean = state.value.onlineReading?.let {
    it.identity == original.identity && it.opened === original.opened && it.book.key == original.book.key
} == true

internal fun ReaderViewModel.onlineBlocked(key: ShelfBookKey) = state.value.onlineOriginal != null || state.value.pendingPositions.any { it.key == key }

internal fun ReaderViewModel.onlineHost(readingId: String?, directoryId: String?): Boolean = when (state.value.route) {
    ReaderRoute.OnlineReading -> readingId != null && state.value.onlineReading?.identity == readingId
    ReaderRoute.OnlineDirectory -> directoryId != null && state.value.onlineDirectoryIdentity == directoryId
    else -> false
}

internal fun ReaderViewModel.onlineAction(original: ReaderOnlineReadingUi? = state.value.onlineReading,
    failureMessage: String = "正文或阅读位置暂时不可用，原操作事实会继续保留。", block: suspend (Long) -> Unit) = perform { request ->
    mutableState.update { it.copy(onlineError = null) }
    try { block(request) }
    catch (cancelled: CancellationException) { throw cancelled }
    catch (error: Exception) {
        if (request != generation || retainProtocolPending(error)) return@perform
        val key = original?.book?.key ?: state.value.onlineDirectory?.book?.key ?: state.value.onlineSelectedBook?.key
        if (error is PendingOperationException && error.stage == "reading.progress.update" && key != null) {
            val pending = PendingPosition(error.operationId, key.bookId, error.stage, key.sourceId)
            mutableState.update { it.copy(pendingPositions = it.pendingPositions.filterNot { old -> old.id == pending.id } + pending, error = null) }
        } else if (error is ReaderOnlineOriginalPending) mutableState.update { it.copy(onlineOriginal = error.original, error = null) }
        else mutableState.update { it.copy(onlineError = failureMessage) }
    }
}

fun ReaderViewModel.openRemoteBook(book: ReaderRemoteShelfBook) {
    if (state.value.busy || state.value.route != ReaderRoute.Bookshelf || state.value.remoteBooks.none { it === book } || state.value.onlineOriginal != null) return
    val identity = java.util.UUID.randomUUID().toString()
    mutableState.update { it.copy(route = ReaderRoute.OnlineDirectory, onlineSelectedBook = book,
        onlineDirectoryIdentity = identity, onlineDirectory = null, onlineReading = null, onlineError = null) }
    onlineAction(null) { request ->
        if (state.value.route != ReaderRoute.OnlineDirectory || state.value.onlineDirectoryIdentity != identity || state.value.onlineSelectedBook !== book) return@onlineAction
        val page = library.onlineDirectory(book.key)
        if (request == generation) mutableState.update { it.copy(onlineDirectory = ReaderOnlineDirectoryUi(identity, book, page)) }
    }
}

fun ReaderViewModel.nextOnlineDirectory(identity: String) {
    val directory = state.value.onlineDirectory ?: return
    val offset = directory.page.nextOffset ?: return
    if (state.value.busy || state.value.route != ReaderRoute.OnlineDirectory || directory.identity != identity || onlineBlocked(directory.book.key)) return
    onlineAction { request ->
        if (state.value.onlineDirectory?.identity != identity || state.value.route != ReaderRoute.OnlineDirectory) return@onlineAction
        val page = library.nextOnlineDirectory(directory.page.directory, offset)
        if (request == generation) mutableState.update { it.copy(onlineDirectory = directory.copy(page = page, nodes = directory.nodes + page.nodes)) }
    }
}

fun ReaderViewModel.refreshOnlineDirectory(identity: String) {
    val directory = state.value.onlineDirectory ?: return
    if (state.value.busy || state.value.route != ReaderRoute.OnlineDirectory || directory.identity != identity ||
        onlineBlocked(directory.book.key) || coreProtocolRecoveries.value.items.isNotEmpty()) return
    onlineAction(failureMessage = "目录更新未完成，仍显示原目录。") { request ->
        if (state.value.onlineDirectory !== directory || state.value.route != ReaderRoute.OnlineDirectory || onlineBlocked(directory.book.key)) return@onlineAction
        val page = library.refreshOnlineDirectory(directory.page.directory)
        if (request == generation) {
            val refreshed = ReaderOnlineDirectoryUi(java.util.UUID.randomUUID().toString(), directory.book, page)
            mutableState.update { it.copy(onlineDirectory = refreshed, onlineDirectoryIdentity = refreshed.identity) }
        }
    }
}

fun ReaderViewModel.openOnlineDirectoryNode(identity: String, node: ReaderOnlineDirectoryNode) {
    val directory = state.value.onlineDirectory ?: return
    if (state.value.busy || state.value.route != ReaderRoute.OnlineDirectory || directory.identity != identity ||
        onlineBlocked(directory.book.key) || directory.nodes.none { it === node } || node.kind != "target") return
    onlineAction { request ->
        if (state.value.onlineDirectory?.identity != identity || state.value.route != ReaderRoute.OnlineDirectory || onlineBlocked(directory.book.key)) return@onlineAction
        val target = library.resolveOnlineDirectory(node)
        val opened = library.openOnlineChapter(directory.book.key, target)
        if (request == generation) publishOnlineReading(directory.book, opened, request)
    }
}

fun ReaderViewModel.continueOnlineReading(identity: String) {
    val directory = state.value.onlineDirectory
    val book = directory?.book ?: state.value.onlineSelectedBook ?: return
    if (state.value.busy || state.value.route != ReaderRoute.OnlineDirectory || state.value.onlineDirectoryIdentity != identity ||
        (directory != null && directory.identity != identity) || onlineBlocked(book.key)) return
    onlineAction { request ->
        if (state.value.onlineDirectoryIdentity != identity || state.value.route != ReaderRoute.OnlineDirectory ||
            state.value.onlineSelectedBook !== book || onlineBlocked(book.key)) return@onlineAction
        val opened = library.openOnlineChapter(book.key) // Core cached entry only; missing never refetches or upgrades.
        if (request == generation) publishOnlineReading(book, opened, request)
    }
}

internal fun ReaderViewModel.publishOnlineReading(book: ReaderRemoteShelfBook, opened: ReaderOnlineChapter, nativeOwner: Long, controls: Boolean = false) {
    stopOnlineWindow(retire = true)
    check(opened.chapter.key == book.key && opened.chapter.presentationKind == ReaderTextPresentationKind.ONLINE_TEXT)
    mutableState.update { it.copy(route = ReaderRoute.OnlineReading, onlineReading = ReaderOnlineReadingUi(
        java.util.UUID.randomUUID().toString(), nativeOwner, book, opened, controls = controls), onlineOriginal = null, error = null) }
}

fun ReaderViewModel.onlineNativeReady(identity: String, opened: ReaderOnlineChapter) {
    val reading = state.value.onlineReading ?: return
    if (state.value.route != ReaderRoute.OnlineReading || reading.identity != identity || reading.opened !== opened || reading.nativePresented) return
    mutableState.update { it.copy(onlineReading = reading.copy(nativePresented = true)) }
}

internal fun ReaderViewModel.onlineWindowBlocked(reading: ReaderOnlineReadingUi) = onlineBlocked(reading.book.key) ||
    coreProtocolRecoveries.value.items.isNotEmpty()

internal fun ReaderViewModel.stopOnlineWindow(retire: Boolean) {
    if (retire) { onlineWindowSchedule?.stop(); state.value.onlineReading?.window?.window?.retire() }
    onlineWindowJob?.cancel(); onlineWindowJob = null
    // No Core cancel/pause, no join claim, and no clearing of an original/unknown.
}

fun ReaderViewModel.prepareOnlineReadingWindow(identity: String) {
    val reading = state.value.onlineReading ?: return
    if (state.value.route != ReaderRoute.OnlineReading || state.value.busy || reading.identity != identity ||
        !reading.nativePresented || reading.windowRequested || reading.opened.resumeOnly || onlineWindowBlocked(reading)) return
    mutableState.update { it.copy(onlineReading = reading.copy(windowRequested = true, windowLoading = true, windowError = null)) }
    val schedule = ReaderOnlineWindowSchedule(); onlineWindowSchedule = schedule
    onlineWindowScheduleReadingIdentity = reading.identity
    onlineWindowJob = viewModelScope.launch {
        try {
            val snapshot = gate.withLock {
                val actual = state.value.onlineReading
                if (!sameOnline(reading) || state.value.route != ReaderRoute.OnlineReading || onlineWindowBlocked(reading)) return@withLock null
                if (state.value.busy) {
                    mutableState.update { it.copy(onlineReading = actual?.copy(windowRequested = false, windowLoading = false)) }
                    return@withLock null // No window request was dispatched; the same Ready host can schedule later.
                }
                library.onlineReadingWindow(reading.opened, schedule)
            } ?: return@launch
            if (onlineWindowSchedule !== schedule || !sameOnline(reading) || state.value.route != ReaderRoute.OnlineReading) { snapshot.window.retire(); return@launch }
            mutableState.update { it.copy(onlineReading = it.onlineReading?.copy(window = snapshot)) }
            // An App/VM turn per chapter leaves saves/user actions eligible between targets. All
            // read bodies and network work remain in the original App owner; cancellation stops only future slots.
            for (offset in listOf(1, 2, -1, -2)) {
                val neighbor = snapshot.window.neighbors.singleOrNull { it.offset == offset } ?: continue
                val keepGoing = gate.withLock {
                    val actual = state.value.onlineReading
                    if (!sameOnline(reading) || state.value.route != ReaderRoute.OnlineReading || state.value.busy ||
                        onlineWindowBlocked(reading) || actual?.window?.window !== snapshot.window || snapshot.window.isRetired) return@withLock false
                    val prepared = library.prepareOnlineNeighbor(snapshot.window, neighbor)
                    if (sameOnline(reading) && state.value.route == ReaderRoute.OnlineReading && !snapshot.window.isRetired) mutableState.update { current ->
                        val currentReading = current.onlineReading ?: return@update current
                        val currentWindow = currentReading.window ?: return@update current
                        if (currentWindow.window !== snapshot.window) current else current.copy(onlineReading = currentReading.copy(
                            window = ReaderOnlineReadingWindowSnapshot(snapshot.window, currentWindow.states.map {
                                if (it.neighbor === neighbor) prepared else it
                            })))
                    }
                    true
                }
                if (!keepGoing) break
                yield()
            }
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (error: Exception) { if (onlineWindowSchedule === schedule) retainOnlineWindowFailure(reading, error) }
        finally {
            if (onlineWindowSchedule === schedule && sameOnline(reading)) mutableState.update { it.copy(onlineReading = it.onlineReading?.copy(windowLoading = false)) }
        }
    }
}

internal fun ReaderViewModel.retainOnlineWindowFailure(reading: ReaderOnlineReadingUi, error: Exception) {
    if (!sameOnline(reading) || state.value.route != ReaderRoute.OnlineReading || retainProtocolPending(error)) return
    if (error is ReaderOnlineOriginalPending) mutableState.update { it.copy(onlineOriginal = error.original, error = null) }
    else mutableState.update { it.copy(onlineReading = it.onlineReading?.copy(
        windowError = "本章仍可阅读；邻章准备未完成，请稍后明确重试。")) }
}

fun ReaderViewModel.retryOnlineReadingWindow(identity: String) {
    val reading = state.value.onlineReading ?: return
    if (state.value.busy || state.value.route != ReaderRoute.OnlineReading || reading.identity != identity || onlineWindowBlocked(reading)) return
    stopOnlineWindow(retire = true)
    mutableState.update { it.copy(onlineReading = reading.copy(window = null, windowRequested = false, windowLoading = false, windowError = null)) }
    prepareOnlineReadingWindow(identity)
}

fun ReaderViewModel.resumeOnlineWindow(identity: String) {
    val reading = state.value.onlineReading ?: return
    val ownedRetiredSchedule = onlineWindowScheduleReadingIdentity == reading.identity && onlineWindowSchedule?.isOpen == false
    val retired = ownedRetiredSchedule && (reading.window?.window?.isRetired == true || (reading.window == null && reading.windowRequested))
    if (state.value.route != ReaderRoute.OnlineReading || reading.identity != identity || !retired ||
        reading.windowError != null || onlineWindowBlocked(reading)) return
    // Foreground restores scheduling eligibility only. No original is cleared or retried here.
    mutableState.update { it.copy(onlineReading = reading.copy(window = null, windowRequested = false, windowLoading = false)) }
}

fun ReaderViewModel.moveOnlineNeighbor(identity: String, neighbor: ReaderOnlineNeighbor) {
    val reading = state.value.onlineReading ?: return
    val window = reading.window?.window ?: return
    if (state.value.busy || state.value.route != ReaderRoute.OnlineReading || reading.identity != identity ||
        onlineWindowBlocked(reading) || window.isRetired || window.neighbors.none { it === neighbor }) return
    stopOnlineWindow(retire = false) // Keep this issued ticket valid for the explicit move, not for more background dispatch.
    onlineAction(reading) { request ->
        if (!sameOnline(reading) || state.value.route != ReaderRoute.OnlineReading || onlineWindowBlocked(reading) || window.isRetired) return@onlineAction
        val confirmed = persistOnline(reading) // Exact original ACK before any neighbor becomes current.
        val opened = library.openOnlineNeighbor(window, neighbor, confirmed)
        if (request == generation) publishOnlineReading(reading.book, opened, request)
    }
}

fun ReaderViewModel.visibleOnlineAnchor(identity: String, opened: ReaderOnlineChapter, scalar: Int): Boolean {
    val reading = state.value.onlineReading ?: return false
    if (state.value.route != ReaderRoute.OnlineReading || state.value.busy || reading.identity != identity || reading.opened !== opened ||
        onlineBlocked(reading.book.key) || scalar !in 0..opened.chapter.scalarCount) return false
    if (reading.visibleScalar == scalar) return true
    val accepted = reading.copy(visibleScalar = scalar)
    mutableState.update { it.copy(onlineReading = accepted) }
    delayedSave?.cancel()
    delayedSave = viewModelScope.launch {
        delay(450)
        gate.withLock {
            if (state.value.route != ReaderRoute.OnlineReading || state.value.busy || !sameOnline(accepted) ||
                state.value.onlineReading?.visibleScalar != scalar || onlineBlocked(accepted.book.key)) return@withLock
            try { persistOnline(accepted) }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) { retainOnlineSaveFailure(accepted, error) }
        }
    }
    return true // Display admission only, never an original save ACK.
}

internal fun ReaderViewModel.retainOnlineSaveFailure(reading: ReaderOnlineReadingUi, error: Exception) {
    if (retainProtocolPending(error) || !sameOnline(reading)) return
    if (error is ReaderOnlineOriginalPending) {
        mutableState.update { it.copy(onlineOriginal = error.original, error = null) }; return
    }
    if (error is PendingOperationException) {
        val pending = PendingPosition(error.operationId, reading.book.key.bookId, error.stage, reading.book.key.sourceId)
        mutableState.update { it.copy(pendingPositions = it.pendingPositions.filterNot { old -> old.id == pending.id } + pending) }
    } else mutableState.update { it.copy(onlineError = "阅读位置尚未保存，原操作事实会继续保留。") }
}

internal suspend fun ReaderViewModel.persistOnline(reading: ReaderOnlineReadingUi): ReaderPositionSaveResult.ConfirmedNewOriginal {
    check(sameOnline(reading) && !onlineBlocked(reading.book.key)) { "ONLINE_READING_RETIRED_OR_PENDING" }
    val chapter = reading.opened.chapter
    val result = library.savePosition(chapter.key, chapter.index, reading.visibleScalar, chapter.sessionToken)
    check(result is ReaderPositionSaveResult.ConfirmedNewOriginal && result.sourceId == chapter.sourceId && result.bookId == chapter.bookId &&
        result.chapterIndex == chapter.index && result.scalarOffset == reading.visibleScalar && result.bodyVersion == chapter.bodyVersion &&
        result.processingVersion == chapter.processingVersion && result.requestId > 0 && result.progressRevision.isNotBlank()) { "ONLINE_SAVE_ORIGINAL_SCOPE" }
    mutableState.update { it.copy(lastOnlineSave = ReaderOnlineSaveProjection(reading.identity, chapter.sessionToken, result)) }
    return result
}

fun ReaderViewModel.toggleOnlineControls(identity: String) {
    val reading = state.value.onlineReading ?: return
    if (state.value.route == ReaderRoute.OnlineReading && !state.value.busy && reading.identity == identity)
        mutableState.update { it.copy(onlineReading = reading.copy(controls = !reading.controls)) }
}

fun ReaderViewModel.refreshOnlineChapter(identity: String) {
    val reading = state.value.onlineReading ?: return
    if (state.value.busy || state.value.route != ReaderRoute.OnlineReading || reading.identity != identity ||
        !reading.nativePresented || reading.opened.resumeOnly || onlineWindowBlocked(reading)) return
    stopOnlineWindow(retire = true)
    mutableState.update { it.copy(onlineReading = reading.copy(window = null, windowRequested = false, windowLoading = false, windowError = null)) }
    onlineAction(reading, failureMessage = "本章更新未完成，正文与当前位置已保留。") { request ->
        if (!sameOnline(reading) || state.value.route != ReaderRoute.OnlineReading || onlineWindowBlocked(reading)) return@onlineAction
        val confirmed = persistOnline(reading)
        val opened = library.refreshOnlineChapter(reading.opened, confirmed)
        if (request == generation) publishOnlineReading(reading.book, opened, request, controls = reading.controls)
    }
}

fun ReaderViewModel.showOnlineDirectory() {
    val reading = state.value.onlineReading ?: return
    if (state.value.busy || state.value.route != ReaderRoute.OnlineReading || onlineBlocked(reading.book.key)) return
    stopOnlineWindow(retire = true)
    onlineAction(reading) { request ->
        if (!sameOnline(reading) || state.value.route != ReaderRoute.OnlineReading) return@onlineAction
        persistOnline(reading)
        state.value.onlineDirectory?.let { library.closeOnlineDirectory(it.page.directory) }
        val page = library.onlineDirectory(reading.book.key)
        if (request == generation) mutableState.update { it.copy(route = ReaderRoute.OnlineDirectory,
            onlineDirectory = ReaderOnlineDirectoryUi(java.util.UUID.randomUUID().toString(), reading.book, page)).let { next ->
                next.copy(onlineDirectoryIdentity = next.onlineDirectory?.identity, onlineSelectedBook = reading.book) } }
    }
}

fun ReaderViewModel.exitOnlineReading() {
    val reading = state.value.onlineReading ?: return
    if (state.value.busy || state.value.route !in setOf(ReaderRoute.OnlineReading, ReaderRoute.OnlineDirectory) || onlineBlocked(reading.book.key)) return
    stopOnlineWindow(retire = true)
    onlineAction(reading) { request ->
        if (!sameOnline(reading)) return@onlineAction
        persistOnline(reading) // Unknown/failure leaves the actual reading and original pending on this host.
        if (request != generation) return@onlineAction
        val directory = state.value.onlineDirectory
        // The original save is confirmed before navigation; projection failure cannot repeat that save.
        mutableState.update { it.copy(route = ReaderRoute.Bookshelf, onlineReading = null, onlineDirectory = null, onlineSelectedBook = null, onlineDirectoryIdentity = null, onlineError = null) }
        library.closeOnlineChapter(reading.opened)
        directory?.let { library.closeOnlineDirectory(it.page.directory) }
        val books = readShelf(); val captured = state.value
        val remote = library.remoteShelfMetadata(captured.shelfQuery.ifBlank { null }, captured.shelfSort, captured.shelfDirection)
        if (request == generation) mutableState.update { it.copy(books = books, remoteBooks = remote, ready = true) }
    }
}

internal fun ReaderViewModel.backOnlineDirectory() {
    if (state.value.busy) return
    val reading = state.value.onlineReading
    if (reading != null) {
        val retired = onlineWindowScheduleReadingIdentity == reading.identity && onlineWindowSchedule?.isOpen == false
        mutableState.update { current -> current.copy(route = ReaderRoute.OnlineReading,
            onlineReading = if (retired || reading.window?.window?.isRetired == true)
                reading.copy(window = null, windowRequested = false, windowLoading = false, windowError = null)
            else reading) }
        if (retired || reading.window?.window?.isRetired == true) prepareOnlineReadingWindow(reading.identity)
    } else {
        val directory = state.value.onlineDirectory
        if (directory == null) { mutableState.update { it.copy(route = ReaderRoute.Bookshelf, onlineSelectedBook = null, onlineDirectoryIdentity = null, onlineError = null) }; return }
        onlineAction(null) { request ->
            if (state.value.onlineDirectory?.identity != directory.identity || state.value.route != ReaderRoute.OnlineDirectory) return@onlineAction
            library.closeOnlineDirectory(directory.page.directory)
            if (request == generation) mutableState.update { it.copy(route = ReaderRoute.Bookshelf, onlineDirectory = null, onlineSelectedBook = null, onlineDirectoryIdentity = null, onlineError = null) }
        }
    }
}

fun ReaderViewModel.reconcileOnlinePosition(pending: PendingPosition, readingId: String?, directoryId: String?) {
    if (state.value.busy || !onlineHost(readingId, directoryId) || state.value.pendingPositions.none { it.id == pending.id && it.key == pending.key }) return
    onlineAction { request ->
        if (!onlineHost(readingId, directoryId) || state.value.pendingPositions.none { it.id == pending.id && it.key == pending.key }) return@onlineAction
        var rejected: CoreCommandException? = null
        try { library.reconcilePendingPosition(pending.key, pending.id) } // Only exact original wire.
        catch (error: CoreCommandException) { rejected = error } // Backend archived this original definite rejection first.
        val positions = library.pendingPositions()
        if (request != generation) return@onlineAction
        mutableState.update { it.copy(pendingPositions = positions,
            onlineFeedback = if (rejected != null) "原保存已确认未应用。" else it.onlineFeedback,
            onlineFeedbackId = if (rejected != null) java.util.UUID.randomUUID().toString() else it.onlineFeedbackId) }
        if (positions.any { it.key == pending.key }) return@onlineAction
        val reading = state.value.onlineReading
        if (reading != null && reading.book.key == pending.key) {
            val opened = library.openOnlineChapter(pending.key) // A separate canonical/CAS observation after original confirmation.
            if (request == generation) publishOnlineReading(reading.book, opened, request)
        } else state.value.onlineDirectory?.let { old ->
            val page = library.onlineDirectory(old.book.key)
            if (request == generation) mutableState.update { it.copy(onlineDirectory = ReaderOnlineDirectoryUi(
                java.util.UUID.randomUUID().toString(), old.book, page)).let { next -> next.copy(onlineDirectoryIdentity = next.onlineDirectory?.identity) } }
        }
    }
}

fun ReaderViewModel.observeOnlineReadingOriginal(id: String, readingId: String?, directoryId: String?) {
    if (state.value.busy || !onlineHost(readingId, directoryId) || state.value.onlineOriginal?.id != id) return
    onlineAction { request ->
        if (!onlineHost(readingId, directoryId) || state.value.onlineOriginal?.id != id) return@onlineAction
        val observed = library.observeOnlineOriginal(id)
        if (request == generation) mutableState.update { it.copy(onlineOriginal = observed) } // Observation alone never clears the original barrier.
    }
}

fun ReaderViewModel.reconcileOnlineShelfPosition(pending: PendingPosition, host: String) {
    if (state.value.busy || state.value.route != ReaderRoute.Bookshelf || host != protocolHostIdentity() || pending.sourceId == "local" ||
        state.value.pendingPositions.none { it.id == pending.id && it.key == pending.key }) return
    onlineAction(null) { request ->
        if (state.value.route != ReaderRoute.Bookshelf || state.value.pendingPositions.none { it.id == pending.id && it.key == pending.key }) return@onlineAction
        var rejected = false
        try { library.reconcilePendingPosition(pending.key, pending.id) }
        catch (_: CoreCommandException) { rejected = true }
        val positions = library.pendingPositions()
        if (request == generation) mutableState.update { it.copy(pendingPositions = positions,
            onlineFeedback = if (rejected) "原保存已确认未应用。" else it.onlineFeedback,
            onlineFeedbackId = if (rejected) java.util.UUID.randomUUID().toString() else it.onlineFeedbackId) }
    }
}

fun ReaderViewModel.retireOnlineFeedback(id: String) { mutableState.update { if (it.onlineFeedbackId == id) it.copy(onlineFeedback = null) else it } }

internal fun ReaderViewModel.backgroundOnline() {
    val reading = state.value.onlineReading ?: return
    stopOnlineWindow(retire = true)
    delayedSave?.cancel()
    viewModelScope.launch { gate.withLock {
        if (state.value.route != ReaderRoute.OnlineReading || !sameOnline(reading) || onlineBlocked(reading.book.key)) return@withLock
        try { persistOnline(reading) } catch (cancelled: CancellationException) { throw cancelled }
        catch (error: Exception) { retainOnlineSaveFailure(reading, error) }
    } }
}
