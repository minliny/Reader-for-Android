package io.reader.android.ui

import android.app.Application
import android.net.Uri
import android.os.Looper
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


/** ReaderViewModel reading responsibilities kept in the same package. */

fun ReaderViewModel.openBook(book: LibraryBook) = openChapter(book, book.progressChapter, book.progressOffset)

/** Local chapter TTS only. The coordinator owns the utterance lifecycle; Core remains the queue owner. */

fun ReaderViewModel.toggleTts() {
    val reading = state.value.reading ?: return
    if (state.value.route != ReaderRoute.Reading || state.value.busy ||
        state.value.pendingPosition != null || reading.format != ReaderLocalBookFormat.TXT ||
        reading.chapter.presentationKind != ReaderTextPresentationKind.LOCAL_DOCUMENT) return
    when (state.value.ttsPlayback.status) {
        ReaderTtsPlaybackStatus.PLAYING, ReaderTtsPlaybackStatus.PREPARING ->
            ttsCoordinator?.let { coordinator -> ttsAction(reading) { coordinator.pause() } }
        ReaderTtsPlaybackStatus.PAUSED ->
            ttsCoordinator?.let { coordinator -> ttsAction(reading) { coordinator.resume() } }
        else -> startTts(reading)
    }
}

fun ReaderViewModel.stopTts() {
    val reading = state.value.reading ?: return
    val coordinator = ttsCoordinator ?: return
    ttsAction(reading) { coordinator.stop() }
}

internal fun ReaderViewModel.startTts(reading: ReadingSession) {
    retireTts()
    val ticket = ttsUiGeneration
    val coordinator = createTtsCoordinator(reading, ticket)
    ttsCoordinator = coordinator
    ttsAction(reading) {
        val chapter = reading.chapter
        val plan = library.ttsSlice(ReaderTtsChapterRef(chapter.sourceId, chapter.bookId, chapter.index, chapter.title),
            chapter.text, ReaderTtsSlicingStrategy.SENTENCE)
        if (isTtsOwner(state.value, reading, ticket))
            coordinator.startAtVisibleScalar(plan, chapter.text, reading.visibleScalarOffset)
    }
}

internal fun ReaderViewModel.isTtsOwner(state: ReaderUiState, reading: ReadingSession, ticket: Long): Boolean =
    ticket == ttsUiGeneration && state.route == ReaderRoute.Reading &&
        state.reading?.let { sameReadingScope(it, reading) } == true


internal fun ReaderViewModel.ttsAction(reading: ReadingSession, action: suspend () -> Unit) {
    val ticket = ttsUiGeneration
    val retirement = ttsRetirement
    viewModelScope.launch {
        retirement?.join()
        ttsMutex.withLock {
            if (!isTtsOwner(state.value, reading, ticket)) return@withLock
            try { withContext(Dispatchers.IO) { action() } }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) { mutableState.update {
                if (isTtsOwner(it, reading, ticket)) it.copy(error = error.userMessage()) else it
            } }
        }
    }
}

private inline fun <T> runTtsCoreCall(crossinline block: suspend () -> T): T {
    check(Looper.myLooper() != Looper.getMainLooper()) { "TTS_CORE_CALL_ON_MAIN" }
    return runBlocking { block() }
}

internal fun ReaderViewModel.createTtsCoordinator(reading: ReadingSession, ticket: Long): ReaderTtsPlaybackCoordinator {
    val playbackOwner = UUID.randomUUID()
    return ReaderTtsPlaybackCoordinator(
        commands = object : ReaderTtsPlaybackCommands {
            override fun queuePlay(plan: io.reader.android.runtime.ReaderTtsSlicePlan, startSliceIndex: Int): ReaderTtsQueueSnapshot =
                runTtsCoreCall { library.ttsQueuePlay(plan, startSliceIndex, playbackOwner) }
            override fun queuePause(chapter: ReaderTtsChapterRef): ReaderTtsQueueSnapshot =
                runTtsCoreCall { library.ttsQueuePause(chapter, playbackOwner) }
            override fun queueResume(chapter: ReaderTtsChapterRef): ReaderTtsQueueSnapshot =
                runTtsCoreCall { library.ttsQueueResume(chapter, playbackOwner) }
            override fun queueStop(chapter: ReaderTtsChapterRef): ReaderTtsQueueSnapshot =
                runTtsCoreCall { library.ttsQueueStop(chapter, playbackOwner) }
            override fun queueSetRate(chapter: ReaderTtsChapterRef, rate: Int): ReaderTtsQueueSetRateResult =
                runTtsCoreCall { library.ttsQueueSetRate(chapter, rate, playbackOwner) }
            override fun queueReportCallback(chapter: ReaderTtsChapterRef, sliceIndex: Int, status: ReaderTtsSliceStatus,
                callbackId: String, failurePolicy: ReaderTtsFailurePolicy, failureLimit: Int): ReaderTtsQueueCallbackResult =
                runTtsCoreCall { library.ttsQueueReportCallback(chapter, sliceIndex, status, callbackId, failurePolicy,
                    failureLimit, playbackOwner) }
        },
        engine = AndroidTextToSpeechEngine(getApplication<Application>().applicationContext),
        eventExecutor = ttsEventExecutor,
        onStateChanged = { playback -> mutableState.update {
            if (isTtsOwner(it, reading, ticket)) it.copy(ttsPlayback = playback) else it
        } },
    )
}

internal fun ReaderViewModel.retireTts() {
    ++ttsUiGeneration
    val obsolete = ttsCoordinator ?: return
    ttsCoordinator = null
    obsolete.retireEngine()
    mutableState.update { it.copy(ttsPlayback = ReaderTtsPlaybackState(ReaderTtsPlaybackStatus.IDLE)) }
    val previous = ttsRetirement
    ttsRetirement = viewModelScope.launch {
        previous?.join()
        ttsMutex.withLock {
            try { withContext(Dispatchers.IO) { obsolete.close() } }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                if (!retainProtocolPending(error)) Log.w("ReaderTts", "Unable to stop retired Core TTS queue", error)
            }
        }
    }
}

internal fun ReaderViewModel.openChapter(book: LibraryBook, index: Int, scalarOffset: Int) {
    if (state.value.busy || state.value.pendingPosition != null) return
    retireTts()
    val previous = state.value.reading
    perform { request ->
        persist(previous)
        val format = library.localBookFormat(book.id) // Retained settled Core format; no extension/text fallback.
        val chapter = library.chapter(book.id, index.coerceIn(0, (book.chapterCount - 1).coerceAtLeast(0)))
        retireSearch()
        if (request == generation) mutableState.update {
            it.copy(
                route = ReaderRoute.Reading,
                selectedBook = book,
                reading = ReadingSession(request, book, chapter,
                    scalarOffset.coerceIn(0, chapter.text.codePointCount(0, chapter.text.length)), format),
                controlsVisible = false,
                readerPanel = null, bookmarks = emptyList(), bookmarksReady = false, bookmarkError = null,
                lastPositionSaveAttempt = null,
                bookmarkDeletion = null,
            )
        }
    }
}

fun ReaderViewModel.showDirectory(book: LibraryBook? = state.value.selectedBook) {
    if (book == null) return
    if (state.value.busy || state.value.pendingPosition != null) return
    retireTts()
    val previous = state.value.reading
    directoryReturn = if (previous != null) ReaderRoute.Reading else ReaderRoute.Bookshelf
    perform { request ->
        persist(previous)
        val chapters = library.toc(book.id)
        retireSearch()
        if (request == generation) mutableState.update {
            it.copy(route = ReaderRoute.Directory, selectedBook = book, chapters = chapters,
                controlsVisible = false, readerPanel = null, bookmarkDeletion = null)
        }
    }
}

fun ReaderViewModel.selectChapter(item: ChapterItem) {
    val book = state.value.selectedBook ?: return
    openChapter(book, item.index, 0)
}

fun ReaderViewModel.changeChapter(delta: Int) {
    val reading = state.value.reading ?: return
    val target = reading.chapter.index + delta
    if (target in 0 until reading.book.chapterCount) openChapter(reading.book, target, 0)
}

internal fun ReaderViewModel.ebookReading(owner: Long, chapterToken: String): ReadingSession? = state.value.reading?.takeIf {
    state.value.route == ReaderRoute.Reading && it.identity == owner && it.chapter.sessionToken == chapterToken &&
        it.format in setOf(ReaderLocalBookFormat.EPUB, ReaderLocalBookFormat.MOBI, ReaderLocalBookFormat.AZW)
}

internal fun ReaderViewModel.currentEbookMount(view: ReaderEbookViewLease): ReaderEbookUiMount? {
    val mount = ebookMount?.takeIf { it.view === view } ?: return null
    val reading = ebookReading(mount.readingOwner, mount.chapter.sessionToken) ?: return null
    return mount.takeIf { reading.chapter.bookId == it.chapter.bookId && reading.chapter.index == it.chapter.index &&
        reading.chapter.bodyVersion == it.chapter.bodyVersion && reading.chapter.processingVersion == it.chapter.processingVersion }
}

internal fun ReaderViewModel.attachEbookView(owner: Long, chapterToken: String): ReaderEbookViewLease {
    val reading = checkNotNull(ebookReading(owner, chapterToken)) { "RETIRED_EBOOK_READING_OWNER" }
    ebookMount?.view?.close()
    ebookMount = null
    mutableState.update { if (it.ebookFailureOwner == owner) it.copy(ebookFailureOwner = null) else it }
    return library.newEbookView().also { ebookMount = ReaderEbookUiMount(owner, reading.chapter, it) }
}

internal suspend fun ReaderViewModel.prepareEbookView(owner: Long, chapterToken: String, view: ReaderEbookViewLease): ReaderEbookViewPreparation =
    gate.withLock {
        val mount = checkNotNull(currentEbookMount(view)) { "RETIRED_EBOOK_VIEW" }
        check(mount.readingOwner == owner && mount.chapter.sessionToken == chapterToken)
        val prepared = library.prepareEbookForView(view, mount.chapter.bookId, mount.chapter.index, chapterToken)
        try {
            prepared.requireCurrent()
            check(currentEbookMount(view) === mount && prepared.view === view &&
                prepared.publication.lease.renderId == view.physicalViewId) { "RETIRED_EBOOK_PREPARATION" }
            mount.preparation = prepared
            prepared // Leave this gate before mounting, resource interception or any draw callback.
        } catch (error: Throwable) { prepared.close(); throw error }
    }


internal fun ReaderViewModel.releaseEbookView(view: ReaderEbookViewLease) {
    view.close()
    if (ebookMount?.view === view) ebookMount = null
}

internal fun ReaderViewModel.readyEbookMount(view: ReaderEbookViewLease, lease: io.reader.android.runtime.ebookdraft.EbookRenderLease,
    epoch: Long, token: String): ReaderEbookUiMount? {
    val mount = currentEbookMount(view) ?: return null
    val prepared = mount.preparation ?: return null
    if (prepared.publication.lease != lease || lease.renderId != view.physicalViewId) return null
    try { prepared.requireCurrent() } catch (_: IllegalStateException) { return null }
    return mount.takeIf { it.ready?.let { ready -> ready.layoutEpoch == epoch && ready.layoutToken == token } == true }
}

internal fun ReaderViewModel.ebookReady(view: ReaderEbookViewLease, event: ReaderEbookReady) {
    val mount = currentEbookMount(view) ?: return
    val prepared = mount.preparation ?: return
    if (prepared.publication.lease != event.lease || event.lease.renderId != view.physicalViewId ||
        event.layoutEpoch <= 0 || event.layoutToken.isEmpty() || event.scalar != state.value.reading?.visibleScalarOffset) return
    try { prepared.requireCurrent() } catch (_: IllegalStateException) { return }
    val prior = mount.ready
    if (prior != null && (event.layoutEpoch < prior.layoutEpoch ||
        (event.layoutEpoch == prior.layoutEpoch && event.layoutToken != prior.layoutToken))) return
    mount.ready = event // Admission only; a restore/reflow never becomes a new business reading position.
    mutableState.update { current ->
        val reading = current.reading
        if (current.route != ReaderRoute.Reading || reading == null ||
            reading.identity != mount.readingOwner || reading.chapter.sessionToken != mount.chapter.sessionToken ||
            reading.book.id != event.lease.bookId || reading.chapter.bookId != event.lease.bookId ||
            reading.chapter.index != event.lease.chapterIndex || reading.chapter.bodyVersion != event.lease.bodyVersion ||
            reading.chapter.processingVersion != event.lease.processingVersion || reading.visibleScalarOffset != event.scalar) current
        else current.copy(reading = reading.copy(ebookPresented = true))
    }
    observeNewPositionReady(mount, event)
}

internal fun ReaderViewModel.observeNewPositionReady(mount: ReaderEbookUiMount, event: ReaderEbookReady) {
    val reading = state.value.reading ?: return
    val intent = reading.newPositionIntent ?: return
    if (currentEbookMount(mount.view) !== mount || mount.ready != event || !reading.ebookPresented ||
        reading.identity != mount.readingOwner || reading.chapter.sessionToken != intent.sessionToken) return
    if (!library.observeNewPositionReady(intent, mount.view, event.lease, event.layoutEpoch, event.layoutToken, event.scalar)) return
    mutableState.update { state ->
        val current = state.reading
        if (current == null || !sameReadingScope(current, reading) || current.newPositionIntent !== intent) state
        else state.copy(reading = current.copy(newPositionIntentPresented = true))
    }
}

internal fun ReaderViewModel.ebookVisibleAnchor(view: ReaderEbookViewLease, event: ReaderEbookVisibleAnchor): Boolean {
    val mount = readyEbookMount(view, event.lease, event.layoutEpoch, event.layoutToken) ?: return false
    if (event.scalar !in 0..mount.chapter.scalarCount) return false
    return acceptVisibleAnchor(mount.readingOwner, event.scalar) {
        val intent = state.value.reading?.newPositionIntent
        intent == null || library.observeNewPositionAnchor(intent, view, event.lease, event.layoutEpoch, event.layoutToken, event.scalar)
    }
}

internal fun ReaderViewModel.ebookBodyTap(view: ReaderEbookViewLease, event: ReaderEbookBodyTap) {
    readyEbookMount(view, event.lease, event.layoutEpoch, event.layoutToken) ?: return
    if (!state.value.busy) toggleControls()
}

internal fun ReaderViewModel.ebookSelectionChanged(view: ReaderEbookViewLease, event: ReaderEbookSelectionState) {
    val mount = readyEbookMount(view, event.lease, event.layoutEpoch, event.layoutToken) ?: return
    mount.selectionActive = event.active // Observation only; the trusted browser owner gates selection/tap/anchor.
}

internal fun ReaderViewModel.ebookPreparationFailed(owner: Long, chapterToken: String, view: ReaderEbookViewLease?, error: Exception) {
    if (ebookReading(owner, chapterToken) == null || (view != null && currentEbookMount(view) == null)) return
    Log.w("ReaderEbook", "stage=prepare renderId=${view?.physicalViewId} epoch=0", error)
    // The existing top exit remains available above the failed PageState; this is not a retry or navigation action.
    mutableState.update { it.copy(ebookFailureOwner = owner) }
    view?.close()
    retainProtocolPending(error)
}

internal fun ReaderViewModel.ebookRenderFailed(view: ReaderEbookViewLease, event: ReaderEbookRenderFailure) {
    val mount = currentEbookMount(view) ?: return
    if (mount.preparation?.publication?.lease != event.lease || event.lease.renderId != view.physicalViewId) return
    val ready = mount.ready
    if (ready != null && (event.layoutEpoch < ready.layoutEpoch ||
        (event.layoutEpoch == ready.layoutEpoch && event.layoutToken != ready.layoutToken))) return
    mount.ready = null
    mutableState.update { it.copy(ebookFailureOwner = mount.readingOwner) }
    view.close()
    retainProtocolPending(event.cause) // Do not misclassify a resource/protocol failure as an import pending operation.
}

fun ReaderViewModel.visibleAnchor(session: Long, scalarOffset: Int) {
    if (state.value.reading?.format != ReaderLocalBookFormat.TXT) return
    acceptVisibleAnchor(session, scalarOffset) // Ebook positions use only their full view/lease/epoch path above.
}

internal fun ReaderViewModel.acceptVisibleAnchor(session: Long, scalarOffset: Int, admitBeforePublish: () -> Boolean = { true }): Boolean {
    val reading = state.value.reading ?: return false
    if (state.value.route != ReaderRoute.Reading || state.value.busy ||
        state.value.positionSaveBarrier != null || reading.identity != session) return false
    val offset = scalarOffset.coerceIn(0, reading.chapter.text.codePointCount(0, reading.chapter.text.length))
    if (reading.visibleScalarOffset == offset) return true
    if (!admitBeforePublish()) return false
    mutableState.update { it.copy(reading = reading.copy(visibleScalarOffset = offset)) }
    delayedSave?.cancel()
    delayedSave = viewModelScope.launch {
        delay(450)
        gate.withLock {
            val current = state.value.reading
            if (current?.identity != session || state.value.busy || state.value.positionSaveBarrier != null) return@withLock
            try { persist(current) }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                if (state.value.reading?.identity == session) {
                    if (retainProtocolPending(error)) Unit
                    else if (error is PendingOperationException) retainPositionPending(error)
                    else mutableState.update { it.copy(error = "阅读位置尚未保存：${error.userMessage()}") }
                }
            }
        }
    }
    return true
}

internal suspend fun ReaderViewModel.persist(reading: ReadingSession?): ReaderPositionSaveResult? {
    if (reading == null) return null
    if (reading.format != ReaderLocalBookFormat.TXT) {
        val current = state.value.reading ?: return null
        if (!current.ebookPresented || !sameReadingScope(current, reading)) return null
    }
    val result = library.savePosition(reading.book.id, reading.chapter.index,
        reading.visibleScalarOffset, reading.chapter.sessionToken)
    when (result) {
        is ReaderPositionSaveResult.SkippedUnchanged -> check(result.bookId == reading.book.id &&
            result.chapterIndex == reading.chapter.index && result.scalarOffset == reading.visibleScalarOffset &&
            reading.newPositionIntent != null && result.scalarOffset == reading.newPositionIntent.baselineScalarOffset &&
            result.retainedUnknownIds.toSet() == reading.newPositionIntent.retainedUnknownIds.toSet())
        is ReaderPositionSaveResult.ConfirmedNewOriginal -> check(result.bookId == reading.book.id &&
            result.chapterIndex == reading.chapter.index && result.scalarOffset == reading.visibleScalarOffset &&
            result.bodyVersion == reading.chapter.bodyVersion && result.processingVersion == reading.chapter.processingVersion &&
            result.originalId !in reading.newPositionIntent?.retainedUnknownIds.orEmpty() && result.requestId > 0 &&
            result.progressRevision.isNotBlank() &&
            (reading.newPositionIntent == null || result.runtimeSession == reading.newPositionIntent.runtimeSession))
    }
    mutableState.update { state ->
        val current = state.reading
        if (current == null || !sameReadingScope(current, reading) || current.visibleScalarOffset != reading.visibleScalarOffset) state
        else state.copy(lastPositionSaveAttempt = ReaderPositionSaveProjection(reading.identity, reading.chapter.sessionToken, result))
    }
    // Skipped is only a no-dispatch observation. No Saved message, ACK counter or pending removal follows it.
    return result
}

fun ReaderViewModel.exitReading() {
    if (state.value.busy) return
    val reading = state.value.reading ?: return
    retireTts()
    val pending = state.value.positionSaveBarrier
    perform { request ->
        if (pending == null) persist(reading)
        val books = readShelf()
        retireSearch()
        if (request == generation) mutableState.update {
            it.copy(route = ReaderRoute.Bookshelf, books = books, reading = null,
                selectedBook = null, controlsVisible = false, readerPanel = null, bookmarkDeletion = null)
        }
    }
}

fun ReaderViewModel.back() {
    if (state.value.readerPanel != null) { closeReaderPanel(); return }
    if (state.value.busy) return
    when (state.value.route) {
        ReaderRoute.Reading -> if (state.value.controlsVisible) toggleControls() else exitReading()
        ReaderRoute.Directory -> mutableState.update { it.copy(route = directoryReturn, error = null) }
        ReaderRoute.OnlineReading -> exitOnlineReading()
        ReaderRoute.OnlineDirectory -> backOnlineDirectory()
        ReaderRoute.MangaReading -> if (mangaDirectory.value.visible) dismissMangaDirectory() else closeMangaReading()
        ReaderRoute.Online -> if (!onlineSources.back()) showBookshelf()
        ReaderRoute.Settings, ReaderRoute.Management -> showBookshelf()
        ReaderRoute.Bookshelf -> Unit
    }
}

fun ReaderViewModel.onBackground() {
    if (state.value.route == ReaderRoute.MangaReading) {
        ++mangaDirectoryGeneration
        mangaSaveDelay?.cancel(); mangaSaveDelay = null
        if (mangaOwnerDelegate.isInitialized()) {
            mangaOwnerDelegate.value.cancelChapterTransition()
            val ownerGeneration = mangaOwnerDelegate.value.state.value.generation
            viewModelScope.launch { flushMangaIfCurrent(ownerGeneration) }
        }
        return
    }
    if (state.value.route == ReaderRoute.OnlineReading) { backgroundOnline(); return }
    retireTts()
    if (state.value.positionSaveBarrier != null) return
    val reading = state.value.reading ?: return
    delayedSave?.cancel()
    viewModelScope.launch {
        gate.withLock {
            if (state.value.reading?.identity != reading.identity || state.value.positionSaveBarrier != null) return@withLock
            try { persist(reading) }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                if (retainProtocolPending(error)) Unit
                else if (error is PendingOperationException) retainPositionPending(error, reading)
                else mutableState.update { it.copy(error = "阅读位置尚未保存：${error.userMessage()}") }
            }
        }
    }
}

fun ReaderViewModel.toggleControls() {
    if (state.value.readerPanel != null) closeReaderPanel()
    else mutableState.update { it.copy(controlsVisible = !it.controlsVisible) }
}

fun ReaderViewModel.recoverCoreProtocol(presentationId: String, expectedHost: String) {
    if (expectedHost != protocolHostIdentity()) return
    if (coreProtocolRecoveries.value.items.none { it.presentationId == presentationId }) return
    protocolFeed.requestAction(presentationId) // App-scope owner; no VM business/Core request.
}

internal fun ReaderViewModel.protocolHostIdentity(): String = "$protocolVmId:$generation:${state.value.route}"

fun ReaderViewModel.protocolRecoveryHost(): String = protocolHostIdentity()
