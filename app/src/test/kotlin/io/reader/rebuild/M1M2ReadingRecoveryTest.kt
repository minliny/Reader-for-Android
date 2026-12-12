package io.reader.rebuild

import com.reader.core.protocol.BookmarkCreateParams
import com.reader.core.protocol.BookmarkDeleteParams
import com.reader.core.protocol.BookmarkListParams
import com.reader.core.protocol.BookmarkOperationQueryParams
import com.reader.core.protocol.BookmarkOperationReceiptPhase
import com.reader.core.protocol.M2SourceSwitchBookKey
import com.reader.core.protocol.M2SourceSwitchChapterData
import com.reader.core.protocol.M2SourceSwitchCommitParams
import com.reader.core.protocol.M2SourceSwitchTargetBookData
import com.reader.core.protocol.M2SourceSwitchTransactionPhase
import com.reader.core.protocol.ReaderM1
import io.reader.rebuild.features.reading.BookmarkOperationCoordinator
import io.reader.rebuild.features.reading.BookmarkOperationIntent
import io.reader.rebuild.features.reading.BookmarkOperationJournal
import io.reader.rebuild.features.reading.BookmarkOperationProbe
import io.reader.rebuild.features.reading.OnlineCatalog
import io.reader.rebuild.features.reading.OnlineReadingCoordinator
import io.reader.rebuild.features.reading.SourceSwitchCoordinator
import io.reader.rebuild.features.reading.SourceSwitchProbe
import io.reader.rebuild.features.source.SourceManagementCoordinator
import io.reader.rebuild.host.storage.LibraryRuntime
import io.reader.rebuild.host.system.SystemSurfaceHost
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

private class ReadingInterrupted : RuntimeException("simulated process interruption")

class M1M2ReadingRecoveryTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun bookmarkCreateRecoversBeforeCoreAndLostSettleAckAcrossColdOpen() = runBlocking {
        val home = temp.newFolder("bookmark-create")
        val journal = BookmarkOperationJournal(File(home, "bookmark-operations"))
        var beforeCore: BookmarkOperationIntent? = null
        var lostAck: BookmarkOperationIntent? = null
        var lostCore: LibraryRuntime? = null
        try {
            var library = openLibrary(home)
            lostCore = library
            val interrupted = object : BookmarkOperationProbe {
                override fun afterJournal(intent: BookmarkOperationIntent) {
                    beforeCore = intent
                    throw ReadingInterrupted()
                }
            }
            check(runCatching {
                BookmarkOperationCoordinator(library.core, journal, interrupted)
                    .create(bookmark("before-core"))
            }.isFailure)
            library.close()

            library = openLibrary(home)
            val firstRecovery = BookmarkOperationCoordinator(library.core, journal).recoverAll()
            check(firstRecovery.unresolved.isEmpty())
            check(firstRecovery.recovered == listOf(requireNotNull(beforeCore).operationId))
            check(bookmarkListSize(library) == 1)
            check(bookmarkReceipt(library, beforeCore!!).phase == BookmarkOperationReceiptPhase.SETTLED)

            val settleLost = object : BookmarkOperationProbe {
                override fun afterJournal(intent: BookmarkOperationIntent) {
                    lostAck = intent
                }

                override fun beforeSettle(receipt: com.reader.core.protocol.BookmarkOperationReceipt) {
                    throw ReadingInterrupted()
                }
            }
            check(runCatching {
                BookmarkOperationCoordinator(library.core, journal, settleLost)
                    .create(bookmark("lost-settle"))
            }.isFailure)
            check(journal.entries().single().operationId == lostAck?.operationId)
            library.close()

            library = openLibrary(home)
            val secondRecovery = BookmarkOperationCoordinator(library.core, journal).recoverAll()
            check(secondRecovery.unresolved.isEmpty())
            check(secondRecovery.recovered == listOf(requireNotNull(lostAck).operationId))
            check(bookmarkListSize(library) == 2)
            check(bookmarkReceipt(library, lostAck!!).phase == BookmarkOperationReceiptPhase.SETTLED)
            check(journal.entries().isEmpty())

            val next = BookmarkOperationCoordinator(library.core, journal).create(bookmark("next-sequence"))
            check(next.bookmark.bookName == "next-sequence")
            check(journal.entries().isEmpty())
            library.close()
            lostCore = null
        } finally {
            lostCore?.close()
        }
    }

    @Test fun bookmarkDeleteRecoversBeforeCoreAndLostSettleAck() = runBlocking {
        val home = temp.newFolder("bookmark-delete")
        val journal = BookmarkOperationJournal(File(home, "bookmark-operations"))
        var beforeCore: BookmarkOperationIntent? = null
        var lostAck: BookmarkOperationIntent? = null
        val library = openLibrary(home)
        try {
            val first = BookmarkOperationCoordinator(library.core, journal).create(bookmark("delete-before"))
            val second = BookmarkOperationCoordinator(library.core, journal).create(bookmark("delete-lost"))
            val interrupted = object : BookmarkOperationProbe {
                override fun afterJournal(intent: BookmarkOperationIntent) {
                    beforeCore = intent
                    throw ReadingInterrupted()
                }
            }
            check(runCatching {
                BookmarkOperationCoordinator(library.core, journal, interrupted)
                    .delete(BookmarkDeleteParams(first.bookmark.time))
            }.isFailure)
            val firstRecovery = BookmarkOperationCoordinator(library.core, journal).recoverAll()
            check(firstRecovery.unresolved.isEmpty())
            check(bookmarkReceipt(library, beforeCore!!).phase == BookmarkOperationReceiptPhase.SETTLED)
            check(bookmarkListSize(library) == 1)

            val settleLost = object : BookmarkOperationProbe {
                override fun afterJournal(intent: BookmarkOperationIntent) {
                    lostAck = intent
                }

                override fun beforeSettle(receipt: com.reader.core.protocol.BookmarkOperationReceipt) {
                    throw ReadingInterrupted()
                }
            }
            check(runCatching {
                BookmarkOperationCoordinator(library.core, journal, settleLost)
                    .delete(BookmarkDeleteParams(second.bookmark.time))
            }.isFailure)
            val secondRecovery = BookmarkOperationCoordinator(library.core, journal).recoverAll()
            check(secondRecovery.unresolved.isEmpty())
            check(bookmarkReceipt(library, lostAck!!).phase == BookmarkOperationReceiptPhase.SETTLED)
            check(bookmarkListSize(library) == 0)
            check(journal.entries().isEmpty())
        } finally {
            library.close()
        }
    }

    @Test fun sourceSwitchRecoveryRollsBackPendingAndPreservesTerminalFactsAcrossColdOpen() = runBlocking {
        val home = m2Temp()
        M2Loopback().use { fixture ->
            var pendingEvidence: com.reader.core.protocol.M2SourceSwitchTransactionQueryParams? = null
            var finalEvidence: com.reader.core.protocol.M2SourceSwitchTransactionQueryParams? = null
            val firstFixture = fixture.source("alpha")
            val targetFixture = fixture.source("beta")
            var first = openM2(home)
            try {
                val sources = SourceManagementCoordinator(first.first.core, first.second)
                try {
                    sources.importFixture(firstFixture)
                    sources.importFixture(targetFixture)
                    val online = OnlineReadingCoordinator(first.first.core)
                    online.addToShelf(online.detail(firstFixture.detail()))
                    val catalog = online.refreshDirectory(firstFixture.directory())
                    val beforeSave = online.open(catalog, 0)
                    check(online.save(beforeSave, 14).await().stored)
                    val current = online.open(catalog, 0)
                    check(current.scalar == 14L)
                    val target = online.detail(targetFixture.detail())
                    val incoming = online.refreshDirectory(targetFixture.directory())
                    val draft = switchDraft(firstFixture, targetFixture, target, incoming, current)
                    val interrupted = SourceSwitchCoordinator(online, SourceSwitchProbe { evidence ->
                        pendingEvidence = evidence
                        throw ReadingInterrupted()
                    })
                    val interruptedFailure = runCatching { interrupted.switch(current, draft, 14) }.exceptionOrNull()
                    check(interruptedFailure is ReadingInterrupted) {
                        "Source switch failed before the injected post-commit interruption: $interruptedFailure"
                    }
                    val pending = requireNotNull(pendingEvidence) {
                        "Post-commit probe did not receive transaction evidence: $interruptedFailure"
                    }
                    check(interrupted.pending().pending.single().transactionId == pending.operationId)
                } finally {
                    sources.close()
                }
            } finally {
                closeM2(first.first, first.second)
            }

            first = openM2(home)
            try {
                val coldOnline = OnlineReadingCoordinator(first.first.core)
                val recovered = SourceSwitchCoordinator(coldOnline)
                val report = recovered.recover()
                check(report.pendingBefore == listOf(requireNotNull(pendingEvidence).operationId))
                check(report.recovered == report.pendingBefore)
                check(recovered.pending().pending.isEmpty())
                check(recovered.query(pendingEvidence!!).transaction?.phase ==
                    M2SourceSwitchTransactionPhase.ROLLED_BACK)

                val catalog = coldOnline.refreshDirectory(firstFixture.directory())
                val current = coldOnline.open(catalog, 0)
                val target = coldOnline.detail(targetFixture.detail())
                val incoming = coldOnline.refreshDirectory(targetFixture.directory())
                val finalized = SourceSwitchCoordinator(coldOnline, SourceSwitchProbe { evidence ->
                    finalEvidence = evidence
                }).switch(
                    current,
                    switchDraft(firstFixture, targetFixture, target, incoming, current),
                    current.scalar,
                )
                check(finalized.scalar == current.scalar)
                check(recovered.query(finalEvidence!!).transaction?.phase ==
                    M2SourceSwitchTransactionPhase.FINALIZED)
            } finally {
                closeM2(first.first, first.second)
            }

            first = openM2(home)
            try {
                val cold = SourceSwitchCoordinator(OnlineReadingCoordinator(first.first.core))
                val terminalRecovery = cold.recover()
                check(terminalRecovery.pendingBefore.isEmpty() && terminalRecovery.recovered.isEmpty())
                check(cold.query(pendingEvidence!!).transaction?.phase ==
                    M2SourceSwitchTransactionPhase.ROLLED_BACK)
                check(cold.query(finalEvidence!!).transaction?.phase ==
                    M2SourceSwitchTransactionPhase.FINALIZED)
                check(cold.pending().pending.isEmpty())
            } finally {
                closeM2(first.first, first.second)
                home.deleteRecursively()
            }
        }
    }

    private fun bookmark(name: String) = BookmarkCreateParams(
        bookName = name,
        bookAuthor = "测试作者",
        chapterIndex = 0,
        chapterPos = 0,
        chapterName = "第一章",
        bookText = "正文",
        content = "笔记",
    )

    private suspend fun bookmarkReceipt(
        library: LibraryRuntime,
        intent: BookmarkOperationIntent,
    ) = requireNotNull(library.core.call(
        ReaderM1.bookmarkOperationQuery,
        BookmarkOperationQueryParams(
            operationId = intent.operationId,
            expected = intent.expected,
        ),
    ).receipt)

    private suspend fun bookmarkListSize(library: LibraryRuntime) =
        library.core.call(ReaderM1.bookmarkList, BookmarkListParams()).bookmarks.size

    private fun switchDraft(
        from: SourceFixture,
        targetSource: SourceFixture,
        target: com.reader.core.protocol.M2BookDetailData,
        incoming: OnlineCatalog,
        current: io.reader.rebuild.features.reading.OnlineChapter,
    ) = M2SourceSwitchCommitParams(
        from = M2SourceSwitchBookKey(from.id, from.bookId),
        target = M2SourceSwitchTargetBookData(
            targetSource.id,
            targetSource.bookId,
            target.book.title,
            target.book.author,
        ),
        newToc = incoming.entries.map {
            M2SourceSwitchChapterData(it.url, it.title, it.url, it.index)
        },
        currentChapterTitle = current.body.chapterTitle,
        currentChapterIndex = current.entry.index,
        updatedAt = 1_800_000_000_000L,
    )

    private suspend fun openLibrary(home: File): LibraryRuntime =
        LibraryRuntime.open(File(home, "library"), SystemSurfaceHost()) { throw it }
}
