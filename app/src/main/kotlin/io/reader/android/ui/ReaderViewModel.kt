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

enum class ReaderRoute { Bookshelf, Settings, Directory, Reading, Management, Online, OnlineDirectory, OnlineReading, MangaReading }
enum class ReaderAppTheme { System, Light, Dark }
enum class ReaderPaper { Paper, Warm, Night }
enum class ReaderPanel { Bookmarks, Search }

data class ReadingSession(
    val identity: Long,
    val book: LibraryBook,
    val chapter: ReaderChapter,
    val restoreScalarOffset: Int,
    val format: ReaderLocalBookFormat,
    val visibleScalarOffset: Int = restoreScalarOffset,
    // This reading owner/chapter has actually passed the existing ebook Ready admission.
    // It survives reflow/view failure, and is never an original Core save receipt.
    val ebookPresented: Boolean = false,
    // Actual Library-issued object; UI cannot mint the backend capability.
    val newPositionIntent: ReaderNewPositionIntent? = null,
    // Mirror of a successful backend observation of this reading's actual Ready, not current layout readiness.
    val newPositionIntentPresented: Boolean = false,
) {
    val retainedPositionIds: List<String> get() {
        val intent = newPositionIntent ?: return emptyList()
        return if (newPositionIntentPresented && intent.sourceId == "local" && intent.bookId == book.id &&
            intent.chapterIndex == chapter.index && intent.sessionToken == chapter.sessionToken &&
            intent.bodyVersion == chapter.bodyVersion && intent.processingVersion == chapter.processingVersion)
            intent.retainedUnknownIds else emptyList()
    }
}

data class ReaderPositionSaveProjection(val readingOwner: Long, val sessionToken: String, val result: ReaderPositionSaveResult)

data class ReaderUiState(
    val route: ReaderRoute = ReaderRoute.Bookshelf,
    val books: List<LibraryBook> = emptyList(),
    val remoteBooks: List<ReaderRemoteShelfBook> = emptyList(),
    val ready: Boolean = false,
    val busy: Boolean = false,
    val error: String? = null,
    val selectedBook: LibraryBook? = null,
    val chapters: List<ChapterItem> = emptyList(),
    val reading: ReadingSession? = null,
    val ttsPlayback: ReaderTtsPlaybackState = ReaderTtsPlaybackState(ReaderTtsPlaybackStatus.IDLE),
    val onlineReading: ReaderOnlineReadingUi? = null,
    val onlineSelectedBook: ReaderRemoteShelfBook? = null,
    val onlineDirectoryIdentity: String? = null,
    val onlineError: String? = null,
    val onlineFeedback: String? = null,
    val onlineFeedbackId: String = java.util.UUID.randomUUID().toString(),
    val onlineDirectory: ReaderOnlineDirectoryUi? = null,
    val onlineOriginal: ReaderOnlineOriginalObservation? = null,
    val lastOnlineSave: ReaderOnlineSaveProjection? = null,
    val controlsVisible: Boolean = false,
    val ebookFailureOwner: Long? = null,
    val fontSize: Int = 20,
    val theme: ReaderAppTheme = ReaderAppTheme.System,
    val paper: ReaderPaper = ReaderPaper.Paper,
    val keepScreenOn: Boolean = false,
    val pendingImports: List<PendingImport> = emptyList(),
    val pendingReady: Boolean = false,
    val importRevision: Long = 0,
    val lastImportedBookId: String? = null,
    val pendingPositions: List<PendingPosition> = emptyList(),
    val lastPositionSaveAttempt: ReaderPositionSaveProjection? = null,
    val shelfQuery: String = "",
    val shelfSort: LibrarySort = LibrarySort.LAST_READ,
    val shelfDirection: LibrarySortDirection = LibrarySortDirection.DESCENDING,
    val readerPanel: ReaderPanel? = null,
    val bookmarks: List<ReaderBookmark> = emptyList(),
    val bookmarksReady: Boolean = false,
    val bookmarkError: String? = null,
    val pendingBookmarks: List<PendingBookmark> = emptyList(),
    val bookmarkDeletion: ReaderBookmark? = null,
    val bookmarkRevision: Long = 0,
    val lastCreatedBookmark: ReaderBookmark? = null,
    val searchQuery: String = "",
    val searchSession: ReaderContentSearchSession? = null,
    val searchResults: List<ReaderContentSearchHit> = emptyList(),
    val searchCursor: String? = null,
    val searchHasMore: Boolean = false,
    val searchBusy: Boolean = false,
    val searchReady: Boolean = false,
    val searchError: String? = null,
    val pendingSearchClose: ReaderContentSearchSession? = null,
    val searchCloseInFlight: ReaderSearchCloseScope? = null,
    val lastSearchCloseConfirmation: ReaderSearchCloseConfirmation? = null,
    val protocolRecoveryReference: CoreProtocolReference? = null,
) {
    // Original UNKNOWN facts stay visible/enumerable; this getter continues guarding unrelated navigation/tools.
    val pendingPosition: PendingPosition? get() = pendingPositions.firstOrNull { it.sourceId == "local" && it.bookId == reading?.book?.id }
    val positionSaveBarrier: PendingPosition? get() = pendingPositions.firstOrNull {
        it.sourceId == "local" && it.bookId == reading?.book?.id && it.id !in reading?.retainedPositionIds.orEmpty()
    }
    val historicalPosition: PendingPosition? get() = pendingPositions.firstOrNull {
        it.sourceId == "local" && it.bookId == reading?.book?.id && it.id in reading?.retainedPositionIds.orEmpty()
    }
}

/** Platform display preferences only. Books, chapters and positions belong to Core. */
/**
 * Public TTS entry points remain `fun toggleTts` and `fun stopTts` in the
 * reading extension file. The split keeps AndroidTextToSpeechEngine wiring and
 * the `ttsPlayback` state contract in this ViewModel surface.
 */
class ReaderViewModel(application: Application) : AndroidViewModel(application) {
    // Does not access lazy Library/AppCoreOwner or send a Core request.
    internal val protocolVmId = java.util.UUID.randomUUID().toString()
    internal val protocolFeed = (application as ReaderApplication).coreProtocolRecovery
    internal val coreProtocolRecoveries = protocolFeed.view
    internal val libraryDelegate = lazy { ReaderLibrary(application) }
    internal val library by libraryDelegate
    internal val mangaOwnerDelegate = lazy {
        ReaderMangaReadingOwner(viewModelScope, onFailure = ::retainMangaFailure) { ReaderMangaLibraryAdapter(library) }
    }
    internal val mangaState = MutableStateFlow(ReaderMangaReadingUiState())
    internal val mangaReadingState = mangaState.asStateFlow()
    internal var mangaStateJob: Job? = null
    internal var mangaSaveDelay: Job? = null
    internal val mangaDirectory = MutableStateFlow(ReaderMangaDirectoryUiState())
    internal val mangaDirectoryState = mangaDirectory.asStateFlow()
    internal var mangaDirectoryGeneration = 0L
    internal var mangaNoticeSequence = 0L

    internal fun retainMangaFailure(error: Throwable) {
        retainProtocolPending(error)
        if (error is ReaderMangaDirectoryUnavailable && state.value.route == ReaderRoute.MangaReading &&
            mangaDirectory.value.directory === error.directory) {
            mangaDirectory.update { it.copy(error = "目录暂时不可用，已打开的章节仍可阅读。") }
        }
    }

    internal fun mangaOwner(): ReaderMangaReadingOwner {
        val owner = mangaOwnerDelegate.value
        if (mangaStateJob == null) mangaStateJob = viewModelScope.launch {
            owner.state.collect { mangaState.value = it }
        }
        return owner
    }
    internal val preferences = application.getSharedPreferences("reader.display", 0)
    internal val gate = Mutex()
    internal var generation = 0L
    internal var delayedSave: Job? = null
    internal var onlineWindowJob: Job? = null
    internal var onlineWindowSchedule: ReaderOnlineWindowSchedule? = null
    internal var onlineWindowScheduleReadingIdentity: String? = null
    internal var ebookMount: ReaderEbookUiMount? = null
    internal var ttsCoordinator: ReaderTtsPlaybackCoordinator? = null
    @Volatile internal var ttsUiGeneration = 0L
    internal var ttsRetirement: Job? = null
    internal val ttsMutex = Mutex()
    internal val ttsEventDispatcher = Dispatchers.IO.limitedParallelism(1)
    internal val ttsEventExecutor = Executor { action -> viewModelScope.launch(ttsEventDispatcher) { action.run() } }
    internal var shelfRead: Job? = null
    internal var searchGeneration = 0L
    internal var lastRetiredSearchScope: ReaderSearchCloseScope? = null
    internal var deletionOwner: Long? = null
    internal var directoryReturn = ReaderRoute.Bookshelf
    internal val mutableState = MutableStateFlow(
        ReaderUiState(
            fontSize = preferences.getInt("fontSize", 20).coerceIn(14, 32),
            theme = enumValue(preferences.getString("appTheme", null), ReaderAppTheme.System),
            paper = enumValue(preferences.getString("paper", null), ReaderPaper.Paper),
            keepScreenOn = preferences.getBoolean("keepScreenOn", false),
            shelfSort = enumValue(preferences.getString("shelfSort", null), LibrarySort.LAST_READ),
            shelfDirection = enumValue(preferences.getString("shelfDirection", null), LibrarySortDirection.DESCENDING),
        )
    )
    val state = mutableState.asStateFlow()

    internal var onlineBusyGeneration: Long? = null
    internal val onlineDelegate = lazy {
        ReaderOnlineWorkspace(viewModelScope, { library }, { state.value.route == ReaderRoute.Online },
            onVmLane = { action -> gate.withLock {
                if (onlineBusyGeneration != generation) return@withLock
                withContext(Dispatchers.IO) { library }; action()
            } },
            cleanupLane = { action -> gate.withLock { if (libraryDelegate.isInitialized()) action() } },
            mainBusy = { value ->
                if (value) {
                    onlineBusyGeneration = ++generation; shelfRead?.cancel(); delayedSave?.cancel()
                    mutableState.update { it.copy(busy = true) }
                } else {
                    val original = onlineBusyGeneration; onlineBusyGeneration = null
                    if (original == generation) mutableState.update { it.copy(busy = false) }
                }
            }, retainProtocol = ::retainProtocolPending, reloadShelf = {
                val captured = state.value
                val books = readShelf()
                val remote = library.remoteShelfMetadata(captured.shelfQuery.ifBlank { null }, captured.shelfSort, captured.shelfDirection)
                mutableState.update { it.copy(books = books, remoteBooks = remote, ready = true) }
            })
    }
    internal val onlineSources get() = onlineDelegate.value


    internal var mangaRequest: ReaderMangaChapterRequest? = null
























    internal var managementBusyGeneration: Long? = null
    internal val managementDelegate = lazy {
        ReaderShelfManagement(viewModelScope, { library }, { state.value.route == ReaderRoute.Management },
            onVmLane = { action -> gate.withLock {
                if (managementBusyGeneration != generation) return@withLock
                withContext(Dispatchers.IO) { library }; action()
            } },
            mainBusy = { value ->
                if (value) {
                    managementBusyGeneration = ++generation
                    shelfRead?.cancel(); delayedSave?.cancel()
                    mutableState.update { it.copy(busy = true) }
                } else {
                    val original = managementBusyGeneration
                    managementBusyGeneration = null
                    if (original == generation) mutableState.update { it.copy(busy = false) }
                }
            },
            retainProtocol = ::retainProtocolPending)
    }
    internal val shelfManagement get() = managementDelegate.value // Constructor/status observation never reads Library/Native.

    init {
        viewModelScope.launch {
            coreProtocolRecoveries.collect { view ->
                if (view.initialized && view.admissionOpen) mutableState.update { current ->
                    val original = current.protocolRecoveryReference
                    if (original != null && view.items.none { it.original == original })
                        current.copy(protocolRecoveryReference = null) else current
                }
            }
        }
        refreshBooks() // Existing startup action, not a status-query side effect.
    }

    internal inline fun <reified T : Enum<T>> enumValue(value: String?, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == value } ?: fallback

    internal fun Throwable.isRejectedStaleBookmarkCreate(): Boolean = this is CoreCommandException &&
        method == "bookmark.create" && error.optString("code") == "INVALID_PARAMS" &&
        error.optJSONObject("details")?.optString("reason") == "POSITION_CONTEXT_STALE" &&
        error.optJSONObject("details")?.optBoolean("originalPending") != true

    internal fun Throwable.userMessage(): String {
        Log.w("ReaderUI", "Original operation failed", this)
        if (isRejectedStaleBookmarkCreate()) return "正文版本已变化，本次未添加书签。"
        return when (this) {
            is SecurityException -> "无法访问所选文件，请重新授权文件访问。"
            is FileNotFoundException -> "找不到所选文件，请确认原文件仍可读取。"
            is CoreReadTimeoutException -> "读取超时，请重试读取。"
            is BookmarkTargetStaleException -> "书签对应的正文版本已变化，请重新阅读并创建书签。"
            else -> "本次操作未能完成。"
        }
    }

    internal fun perform(bookmarkOwner: Boolean = false, operation: suspend (Long) -> Unit) {
        val request = ++generation
        shelfRead?.cancel()
        delayedSave?.cancel()
        mutableState.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            gate.withLock {
                if (request != generation) return@withLock
                try {
                    withContext(Dispatchers.IO) { library }
                    operation(request)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    if (request == generation) {
                        val protocolPending = error.coreProtocolPending()
                        if (protocolPending != null) {
                            // Protocol facts never enter the import/bookmark business pending classifier.
                            mutableState.update { it.copy(protocolRecoveryReference = protocolPending.original, error = null) }
                            return@withLock // finally still retires this invocation's busy state.
                        }
                        if (error is PendingOperationException && error.stage == "reading.progress.update") {
                            retainPositionPending(error)
                        } else if (error is PendingOperationException && bookmarkOwner) {
                            val pending = try { library.pendingBookmarks() }
                            catch (cancelled: CancellationException) { throw cancelled }
                            catch (_: Exception) {
                                state.value.reading?.let { listOf(PendingBookmark(error.operationId, it.book.id, error.stage)) }
                                    ?: state.value.pendingBookmarks
                            }
                            mutableState.update { it.copy(pendingBookmarks = pending, bookmarkError = null) }
                        } else if (error is PendingOperationException) {
                            // Read the original journal; never redispatch import to discover its outcome.
                            try {
                                val pending = library.pendingImports()
                                mutableState.update { it.copy(pendingImports = pending, pendingReady = pending.isNotEmpty()) }
                            } catch (cancelled: CancellationException) { throw cancelled }
                            catch (_: Exception) { mutableState.update { it.copy(pendingReady = false) } }
                        }
                        if (bookmarkOwner && error !is PendingOperationException) {
                            if (error.isRejectedStaleBookmarkCreate()) mutableState.update {
                                it.copy(bookmarkError = null, error = error.userMessage())
                            } else mutableState.update { it.copy(bookmarkError = error.userMessage()) }
                        } else if (!bookmarkOwner && (error !is PendingOperationException || error.stage != "reading.progress.update")) {
                            mutableState.update { it.copy(error = if (error is PendingOperationException)
                                "原导入尚未确认，请核对原操作。" else error.userMessage()) }
                        }
                    }
                } finally {
                    if (request == generation) mutableState.update { it.copy(busy = false) }
                }
            }
        }
    }

    internal fun retainProtocolPending(error: Throwable): Boolean {
        val pending = error.coreProtocolPending() ?: return false
        mutableState.update { it.copy(protocolRecoveryReference = pending.original, error = null) }
        return true
    }

    internal fun retainPositionPending(error: PendingOperationException, originalReading: ReadingSession? = state.value.reading) {
        val reading = originalReading ?: return
        val pending = PendingPosition(error.operationId, reading.book.id, error.stage)
        mutableState.update { current -> current.copy(
            pendingPositions = current.pendingPositions.filterNot { old -> old.id == pending.id } + pending,
            error = if (current.reading?.identity == reading.identity) null else current.error) }
        if (state.value.reading?.identity == reading.identity) delayedSave?.cancel()
    }

    fun refreshBooks() = perform { request ->
        val pending = library.pendingImports()
        val positions = library.pendingPositions()
        val bookmarks = library.pendingBookmarks()
        val books = readShelf()
        val captured = state.value
        val remote = library.remoteShelfMetadata(captured.shelfQuery.ifBlank { null }, captured.shelfSort, captured.shelfDirection)
        if (request == generation) mutableState.update {
            it.copy(books = books, remoteBooks = remote, onlineError = null, ready = true, pendingImports = pending, pendingReady = true,
                pendingPositions = positions, pendingBookmarks = bookmarks)
        }
    }

    internal suspend fun readShelf(): List<LibraryBook> {
        val captured = state.value
        return library.books(captured.shelfQuery.ifBlank { null }, captured.shelfSort, captured.shelfDirection)
    }






    /** Explicit user intention; the owner, never this UI, qualifies the exact retained originals. */

    internal fun sameReadingScope(first: ReadingSession, second: ReadingSession): Boolean =
        first.identity == second.identity && first.book.id == second.book.id && first.format == second.format &&
            first.chapter.bookId == second.chapter.bookId && first.chapter.index == second.chapter.index &&
            first.chapter.sessionToken == second.chapter.sessionToken && first.chapter.bodyVersion == second.chapter.bodyVersion &&
            first.chapter.processingVersion == second.chapter.processingVersion






































    /** True means this exact visible observation was admitted, never that Core saved it. */








    /** New-save confirmation remains typed; unchanged/blocked exit never fabricates a receipt. */



    /** Only the existing Native body can report this after raw/visible-line/OnDraw admission. */


    override fun onCleared() {
        this.retireTts()
        this.stopOnlineWindow(retire = true)
        ebookMount?.view?.close(); ebookMount = null
        delayedSave?.cancel()
        shelfRead?.cancel()
        mangaSaveDelay?.cancel()
        if (onlineDelegate.isInitialized()) onlineSources.close()
        if (managementDelegate.isInitialized()) shelfManagement.close()
        if (mangaOwnerDelegate.isInitialized()) mangaOwnerDelegate.value.close()
        mangaStateJob?.cancel()
        if (libraryDelegate.isInitialized()) library.close()
        super.onCleared()
    }
}
