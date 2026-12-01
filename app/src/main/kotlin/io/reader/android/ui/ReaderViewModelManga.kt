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


/** ReaderViewModel manga responsibilities kept in the same package. */

internal fun ReaderViewModel.openManga(detail: io.reader.android.runtime.ReaderOnlineDetailPreview) {
    if (state.value.busy || state.value.route != ReaderRoute.Online || detail.contentKind != io.reader.android.runtime.ReaderOnlineContentKind.MANGA) return
    val requestGeneration = ++generation
    shelfRead?.cancel(); delayedSave?.cancel()
    mutableState.update { it.copy(busy = true, onlineError = null) }
    viewModelScope.launch {
        gate.withLock {
            try {
                val opening = library.prepareMangaOpening(detail)
                if (requestGeneration != generation || state.value.route != ReaderRoute.Online) {
                    library.closeMangaDirectory(opening.directoryPage.directory)
                    return@withLock
                }
                onlineSources.leave() // Retire the issued search/detail session after its TOC original is complete.
                ++mangaDirectoryGeneration
                mangaDirectory.value = ReaderMangaDirectoryUiState(directory = opening.directoryPage.directory,
                    nodes = opening.directoryPage.nodes, nextOffset = opening.directoryPage.nextOffset)
                mangaRequest = opening.request
                mutableState.update { it.copy(route = ReaderRoute.MangaReading, busy = false, error = null, onlineError = null) }
                mangaOwner().open(opening.request)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                retainProtocolPending(error)
                if (requestGeneration == generation) mutableState.update {
                    it.copy(busy = false, onlineError = error.userMessage())
                }
            }
        }
    }
}

internal fun ReaderViewModel.showMangaDirectory() {
    if (state.value.route != ReaderRoute.MangaReading || mangaDirectory.value.directory == null ||
        mangaOwnerDelegate.value.state.value.let { it.chapterTransition != null || it.exitPending }) return
    mangaDirectory.update { it.copy(visible = true, notice = null) }
}

internal fun ReaderViewModel.dismissMangaDirectory() { mangaDirectory.update { it.copy(visible = false) } }


internal fun ReaderViewModel.retireMangaDirectoryNotice(id: Long) {
    mangaDirectory.update { if (it.notice?.id == id) it.copy(notice = null) else it }
}

internal fun ReaderViewModel.mangaDirectoryNotice(message: String) {
    mangaDirectory.update { it.copy(notice = ReaderMangaDirectoryNotice(++mangaNoticeSequence, message)) }
}

internal fun ReaderViewModel.appendMangaDirectoryPage(page: ReaderMangaDirectoryPage) {
    val prior = mangaDirectory.value
    check(page.directory === prior.directory && prior.nodes.size <= 50_000 - page.nodes.size) { "MANGA_DIRECTORY_PAGE_SCOPE" }
    val ids = prior.nodes.mapTo(mutableSetOf()) { it.nodeId }
    check(page.nodes.all { it.directory === prior.directory && ids.add(it.nodeId) }) { "MANGA_DIRECTORY_PAGE_REPEATED" }
    mangaDirectory.value = prior.copy(nodes = prior.nodes + page.nodes, nextOffset = page.nextOffset)
}

internal fun ReaderViewModel.loadMoreMangaDirectory() {
    val snapshot = mangaDirectory.value
    val directory = snapshot.directory ?: return
    val offset = snapshot.nextOffset ?: return
    if (state.value.route != ReaderRoute.MangaReading || snapshot.busy || snapshot.error != null ||
        mangaOwnerDelegate.value.state.value.let { it.chapterTransition != null || it.exitPending }) return
    val identity = mangaDirectoryGeneration
    mangaDirectory.value = snapshot.copy(busy = true, error = null, notice = null)
    viewModelScope.launch {
        gate.withLock {
            try {
                if (!currentMangaDirectory(identity)) return@withLock
                val page = library.nextMangaDirectoryPage(directory, offset)
                // A cancelled navigation does not discard an already returned page from its
                // still-live view, otherwise the native next offset would outrun the UI.
                if (state.value.route == ReaderRoute.MangaReading && mangaDirectory.value.directory === directory)
                    appendMangaDirectoryPage(page)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                retainProtocolPending(error)
                if (state.value.route == ReaderRoute.MangaReading && mangaDirectory.value.directory === directory)
                    mangaDirectory.update { it.copy(error = "目录暂时无法继续加载，请重新读取目录。") }
            } finally {
                if (mangaDirectory.value.directory === directory) mangaDirectory.update { it.copy(busy = false) }
            }
        }
    }
}

internal fun ReaderViewModel.retryMangaDirectory() {
    val snapshot = mangaDirectory.value
    val directory = snapshot.directory ?: return
    val reading = mangaOwnerDelegate.value.state.value
    val chapter = reading.chapter ?: return
    if (state.value.route != ReaderRoute.MangaReading || snapshot.busy || reading.exitPending || reading.chapterTransition != null) return
    ++mangaDirectoryGeneration
    mangaDirectory.value = snapshot.copy(busy = true, visible = true, error = null, notice = null)
    viewModelScope.launch {
        gate.withLock {
            try {
                if (state.value.route != ReaderRoute.MangaReading || mangaDirectory.value.directory !== directory) return@withLock
                val page = library.reopenMangaDirectory(directory, chapter.chapterIndex)
                if (state.value.route == ReaderRoute.MangaReading && mangaDirectory.value.directory === directory) {
                    val visible = mangaDirectory.value.visible
                    mangaDirectory.value = ReaderMangaDirectoryUiState(page.directory, page.nodes, page.nextOffset, visible = visible)
                } else library.closeMangaDirectory(page.directory)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                retainProtocolPending(error)
                if (mangaDirectory.value.directory === directory)
                    mangaDirectory.update { it.copy(error = "目录暂时不可用，已打开的章节仍可阅读。") }
            } finally {
                if (mangaDirectory.value.directory === directory) mangaDirectory.update { it.copy(busy = false) }
            }
        }
    }
}

internal fun ReaderViewModel.currentMangaDirectory(identity: Long): Boolean =
    identity == mangaDirectoryGeneration && state.value.route == ReaderRoute.MangaReading


internal fun ReaderViewModel.selectMangaChapter(node: ReaderMangaDirectoryNode) {
    val directory = mangaDirectory.value
    if (state.value.route != ReaderRoute.MangaReading || directory.busy || directory.error != null || node.directory !== directory.directory ||
        directory.nodes.none { it === node } || node.kind != "target" || node.chapterIndex == null) return
    val owner = mangaOwnerDelegate.value
    if (node.chapterIndex == owner.state.value.chapter?.chapterIndex) { dismissMangaDirectory(); return }
    if (owner.navigateChapter(node, ReaderMangaChapterLanding.FIRST)) {
        mangaSaveDelay?.cancel(); mangaSaveDelay = null
        mangaDirectory.update { it.copy(visible = false, error = null, notice = null) }
    }
}

internal fun ReaderViewModel.navigateAdjacentMangaChapter(forward: Boolean) {
    val directory = mangaDirectory.value
    val view = directory.directory ?: return
    if (state.value.route != ReaderRoute.MangaReading || directory.busy) return
    if (directory.error != null) { mangaDirectory.update { it.copy(visible = true) }; return }
    val owner = mangaOwnerDelegate.value
    val original = owner.state.value
    val chapter = original.chapter ?: return
    if (original.phase != ReaderMangaReadingPhase.READY || original.chapterTransition != null ||
        original.exitPending || original.restoreRequest != null || original.visibleAnchor == null) return
    val identity = mangaDirectoryGeneration
    fun stillCurrent() = currentMangaDirectory(identity) && owner.state.value.generation == original.generation &&
        owner.state.value.chapter === chapter && !owner.state.value.exitPending && owner.state.value.chapterTransition == null
    mangaDirectory.value = directory.copy(busy = true, error = null, notice = null)
    viewModelScope.launch {
        gate.withLock {
            var cursor: Int? = null
            try {
                // Native directory pages are a bounded cached projection. Read each page at most once;
                // sparse source indexes and group rows never become fabricated chapterIndex +/- 1.
                while (stillCurrent()) {
                    val current = mangaDirectory.value
                    if (cursor == null) {
                        val matches = current.nodes.withIndex().filter { it.value.kind == "target" && it.value.chapterIndex == chapter.chapterIndex }
                        check(matches.size <= 1) { "MANGA_DIRECTORY_CURRENT_AMBIGUOUS" }
                        if (matches.isNotEmpty()) {
                            val selected = matches.single()
                            val currentTarget = library.resolveMangaDirectoryTarget(selected.value)
                            if (!stillCurrent()) return@withLock
                            ReaderMangaDirectoryNavigation.requireCurrent(currentTarget, chapter)
                            cursor = selected.index + if (forward) 1 else -1
                        }
                    }
                    val position = cursor
                    if (position != null && position in current.nodes.indices) {
                        val node = current.nodes[position]
                        cursor = position + if (forward) 1 else -1
                        if (node.kind != "target" || node.chapterIndex == null) continue
                        // Resolve is an original read, not acquisition or progress acknowledgement.
                        // Duplicate source URLs may occupy different native directory indexes.
                        val target = library.resolveMangaDirectoryTarget(node)
                        if (!stillCurrent()) return@withLock
                        if (target.directoryTarget?.url == chapter.manifest.chapter.chapterId) continue
                        val landing = if (forward) ReaderMangaChapterLanding.FIRST else ReaderMangaChapterLanding.LAST
                        if (owner.navigateChapter(node, landing, target)) {
                            mangaSaveDelay?.cancel(); mangaSaveDelay = null
                            mangaDirectory.update { it.copy(visible = false) }
                        }
                        return@withLock
                    }
                    if ((position == null || forward) && current.nextOffset != null) {
                        val page = library.nextMangaDirectoryPage(view, current.nextOffset)
                        if (state.value.route == ReaderRoute.MangaReading && mangaDirectory.value.directory === view)
                            appendMangaDirectoryPage(page)
                        if (!stillCurrent()) return@withLock
                        continue
                    }
                    check(position != null) { "MANGA_DIRECTORY_CURRENT_MISSING" }
                    mangaDirectoryNotice(if (forward) "已是最后一章" else "已是第一章")
                    return@withLock
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                retainProtocolPending(error)
                if (state.value.route == ReaderRoute.MangaReading && mangaDirectory.value.directory === view)
                    mangaDirectory.update { it.copy(visible = true, error = "暂时无法定位相邻章节，请重新读取目录。") }
            } finally {
                if (mangaDirectory.value.directory === view) mangaDirectory.update { it.copy(busy = false) }
            }
        }
    }
}

internal fun ReaderViewModel.cancelMangaChapterTransition() {
    if (state.value.route == ReaderRoute.MangaReading && mangaOwnerDelegate.isInitialized())
        mangaOwnerDelegate.value.cancelChapterTransition()
}

internal fun ReaderViewModel.failMangaChapterPresentation(ticket: ReaderMangaLayoutTicket, reason: String) {
    if (state.value.route == ReaderRoute.MangaReading && mangaOwnerDelegate.isInitialized())
        mangaOwnerDelegate.value.failChapterPresentation(ticket, reason)
}

internal fun ReaderViewModel.retryMangaReading() {
    if (state.value.route != ReaderRoute.MangaReading || state.value.busy) return
    mangaRequest?.let { mangaOwner().open(it) }
}

internal fun ReaderViewModel.setMangaZoom(value: Float) {
    if (state.value.route == ReaderRoute.MangaReading && mangaOwnerDelegate.isInitialized()) mangaOwnerDelegate.value.requestZoom(value)
}

internal fun ReaderViewModel.beginMangaLayout(window: ReaderMangaWindowTicket, width: Int, height: Int): ReaderMangaLayoutTicket? {
    if (state.value.route != ReaderRoute.MangaReading || !mangaOwnerDelegate.isInitialized()) return null
    return mangaOwnerDelegate.value.viewportChanged(window, width, height)
}

internal fun ReaderViewModel.observeMangaVisible(measured: ReaderMangaMeasuredAnchor): Boolean {
    if (state.value.route != ReaderRoute.MangaReading || !mangaOwnerDelegate.isInitialized()) return false
    val owner = mangaOwnerDelegate.value
    val transition = owner.state.value.chapterTransition
    val accepted = owner.observeVisible(measured)
    if (accepted && transition != null && owner.state.value.chapterTransition == null) {
        owner.state.value.chapter?.let { chapter ->
            mangaRequest = ReaderMangaChapterRequest(
                io.reader.android.runtime.ReaderMangaChapterRef(chapter.manifest.chapter.sourceId, chapter.manifest.chapter.bookId),
                chapter.chapterIndex, expectedManifestVersion = chapter.manifest.manifestVersion)
        }
    }
    if (accepted && owner.state.value.progressDirty) scheduleMangaSave(owner.state.value.generation)
    return accepted
}

internal fun ReaderViewModel.scheduleMangaSave(ownerGeneration: Long) {
    mangaSaveDelay?.cancel()
    mangaSaveDelay = viewModelScope.launch {
        delay(450)
        // Only the timer may be replaced. An admitted original must finish even if another measurement arrives.
        mangaSaveDelay = null
        flushMangaIfCurrent(ownerGeneration)
    }
}

internal suspend fun ReaderViewModel.flushMangaIfCurrent(ownerGeneration: Long) = gate.withLock {
    if (state.value.route != ReaderRoute.MangaReading || !mangaOwnerDelegate.isInitialized()) return@withLock
    val owner = mangaOwnerDelegate.value
    if (owner.state.value.generation == ownerGeneration) owner.flushVisibleProgress()
}

internal fun ReaderViewModel.loadMangaWindow(start: Int, limit: Int = ReaderMangaReadingOwner.DEFAULT_WINDOW_LIMIT,
    lastVisibleOrdinal: Int? = null) {
    if (state.value.route == ReaderRoute.MangaReading && mangaOwnerDelegate.isInitialized())
        mangaOwnerDelegate.value.loadWindow(start, limit, lastVisibleOrdinal)
}


internal fun ReaderViewModel.jumpToMangaPage(ordinal: Int) {
    if (state.value.route == ReaderRoute.MangaReading && mangaOwnerDelegate.isInitialized())
        mangaOwnerDelegate.value.jumpToPage(ordinal)
}

internal fun ReaderViewModel.retryMangaWindow() {
    if (state.value.route == ReaderRoute.MangaReading && mangaOwnerDelegate.isInitialized()) mangaOwnerDelegate.value.retryWindow()
}

internal fun ReaderViewModel.retryMangaSinglePage() {
    if (state.value.route == ReaderRoute.MangaReading && mangaOwnerDelegate.isInitialized()) mangaOwnerDelegate.value.retryWindowSinglePage()
}

internal fun ReaderViewModel.reconcileMangaProgress(operationId: String) {
    if (state.value.route != ReaderRoute.MangaReading || !mangaOwnerDelegate.isInitialized()) return
    val owner = mangaOwnerDelegate.value
    val ownerGeneration = owner.state.value.generation
    viewModelScope.launch {
        gate.withLock {
            if (state.value.route == ReaderRoute.MangaReading && owner.state.value.generation == ownerGeneration) {
                val confirmed = owner.reconcileProgress(operationId)
                val snapshot = owner.state.value
                if (confirmed && snapshot.generation == ownerGeneration && snapshot.progressDirty &&
                    snapshot.progressPending.isEmpty() && !snapshot.progressBusy && !snapshot.exitPending) {
                    scheduleMangaSave(ownerGeneration)
                }
            }
        }
    }
}

internal fun ReaderViewModel.closeMangaReading() {
    if (state.value.route != ReaderRoute.MangaReading || !mangaOwnerDelegate.isInitialized()) return
    ++mangaDirectoryGeneration // In-flight read results can no longer start a transition.
    mangaDirectory.update { it.copy(visible = false, notice = null) }
    val owner = mangaOwnerDelegate.value
    val ownerGeneration = owner.beginExit() ?: return
    mangaSaveDelay?.cancel(); mangaSaveDelay = null
    viewModelScope.launch {
        gate.withLock {
            if (state.value.route != ReaderRoute.MangaReading || owner.state.value.generation != ownerGeneration) return@withLock
            val result = owner.flushVisibleProgress()
            if (state.value.route != ReaderRoute.MangaReading || owner.state.value.generation != ownerGeneration) return@withLock
            if (result == ReaderMangaFlushResult.BLOCKED) {
                owner.cancelExit(ownerGeneration)
            } else {
                retireMangaReading(owner)
            }
        }
    }
}

internal fun ReaderViewModel.discardRejectedMangaProgress(operationId: String) {
    if (state.value.route != ReaderRoute.MangaReading || !mangaOwnerDelegate.isInitialized()) return
    val owner = mangaOwnerDelegate.value
    if (owner.state.value.knownRejection?.operationId != operationId || owner.state.value.progressPending.isNotEmpty()) return
    ++mangaDirectoryGeneration
    mangaDirectory.update { it.copy(visible = false, notice = null) }
    val ownerGeneration = owner.beginExit() ?: return
    mangaSaveDelay?.cancel(); mangaSaveDelay = null
    viewModelScope.launch {
        gate.withLock {
            if (state.value.route != ReaderRoute.MangaReading || owner.state.value.generation != ownerGeneration) return@withLock
            val discarded = owner.discardRejectedProgress(operationId)
            if (state.value.route != ReaderRoute.MangaReading || owner.state.value.generation != ownerGeneration) return@withLock
            if (discarded) retireMangaReading(owner) else owner.cancelExit(ownerGeneration)
        }
    }
}

internal suspend fun ReaderViewModel.retireMangaReading(owner: ReaderMangaReadingOwner) {
    mangaDirectory.value.directory?.let { library.closeMangaDirectory(it) }
    owner.retire()
    mangaState.value = owner.state.value
    mangaRequest = null
    ++mangaDirectoryGeneration
    mangaDirectory.value = ReaderMangaDirectoryUiState()
    mutableState.update { it.copy(route = ReaderRoute.Bookshelf, error = null) }
}
