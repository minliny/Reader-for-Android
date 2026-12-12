package io.reader.rebuild

import com.reader.core.protocol.BookshelfGetParams
import com.reader.core.protocol.PatchField
import com.reader.core.protocol.ReaderProtocolJson
import io.reader.rebuild.features.bookshelf.BookshelfMetadataPatch
import io.reader.rebuild.features.bookshelf.ImportPhaseProbe
import io.reader.rebuild.features.bookshelf.Journal
import io.reader.rebuild.features.bookshelf.LocalImportCoordinator
import io.reader.rebuild.features.bookshelf.Phase
import io.reader.rebuild.features.bookshelf.ShelfLibrary
import io.reader.rebuild.features.bookshelf.metadataPatchField
import io.reader.rebuild.host.storage.AuthorizedDocument
import io.reader.rebuild.host.storage.FileAndAssetHost
import io.reader.rebuild.host.storage.LibraryRuntime
import io.reader.rebuild.host.storage.StagedDocument
import io.reader.rebuild.host.system.SystemSurfaceHost
import java.io.File
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

private val m1HostFixtures get() = File(requireNotNull(System.getProperty("reader.hostFixtures")))
private val m1TxtFixture get() = File(m1HostFixtures, "local-reading.txt")
private fun m1Source(file: File) = AuthorizedDocument(file.name, file::inputStream)

private class ImportInterrupted : RuntimeException("simulated process interruption")

class M1RecoveryTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun importJournalConvergesFromEveryInterruptedPhaseAcrossColdOpen() = runBlocking {
        for (phase in listOf(
            Phase.STAGED,
            Phase.PERSISTING,
            Phase.RETAINING,
            Phase.SHELVING,
            Phase.FINALIZING,
            Phase.CLEANING,
        )) {
            val home = temp.newFolder("import-${phase.name.lowercase()}")
            val files = FileAndAssetHost(home)
            val sha = FileAndAssetHost.sha256(m1TxtFixture)
            var interruptedId: String? = null
            val first = openLibrary(home)
            try {
                val probe = ImportPhaseProbe { reached, transactionId ->
                    if (reached == phase) {
                        interruptedId = transactionId
                        throw ImportInterrupted()
                    }
                }
                check(runCatching {
                    LocalImportCoordinator(first.core, files, probe).import(m1Source(m1TxtFixture))
                }.isFailure)
                check(interruptedId != null)
                check(LocalImportCoordinator(first.core, files).pending() == listOf(interruptedId))
            } finally {
                first.close()
            }

            val second = openLibrary(home)
            try {
                val report = LocalImportCoordinator(second.core, files).recoverAll()
                check(report.unresolved.isEmpty()) { report.toString() }
                check(report.recovered == listOf(interruptedId))
                check(files.journals.listFiles().orEmpty().isEmpty())
                val key = BookshelfGetParams("local", "local:$sha")
                if (phase == Phase.STAGED) {
                    check(ShelfLibrary(second.core).get(key) == null)
                    check(runCatching { files.authorize(sha) }.isFailure)
                } else {
                    check(ShelfLibrary(second.core).get(key)?.bookId == "local:$sha")
                    check(files.authorize(sha).file.isFile)
                }
            } finally {
                second.close()
            }
        }
    }

    @Test fun importJournalRollingBackUsesTheDurableCoreRollbackToken() = runBlocking {
        val home = temp.newFolder("rolling-back")
        val files = FileAndAssetHost(home)
        val sha = FileAndAssetHost.sha256(m1TxtFixture)
        var id: String? = null
        val first = openLibrary(home)
        try {
            val probe = ImportPhaseProbe { phase, transactionId ->
                if (phase == Phase.RETAINING) {
                    id = transactionId
                    throw ImportInterrupted()
                }
            }
            check(runCatching {
                LocalImportCoordinator(first.core, files, probe).import(m1Source(m1TxtFixture))
            }.isFailure)
        } finally {
            first.close()
        }
        val transactionId = requireNotNull(id)
        val journalFile = File(files.journals, "$transactionId.json")
        val journal = ReaderProtocolJson.decodeFromString<Journal>(journalFile.readText())
        check(journal.rollbackToken != null)
        files.writeJournal(
            UUID.fromString(transactionId),
            ReaderProtocolJson.encodeToString(journal.copy(phase = Phase.ROLLING_BACK)),
        )

        val second = openLibrary(home)
        try {
            val report = LocalImportCoordinator(second.core, files).recoverAll()
            check(report.recovered == listOf(transactionId) && report.unresolved.isEmpty()) {
                report.toString()
            }
            check(ShelfLibrary(second.core).get(BookshelfGetParams("local", "local:$sha")) == null)
            check(runCatching { files.authorize(sha) }.isFailure)
            check(files.journals.listFiles().orEmpty().isEmpty())
        } finally {
            second.close()
        }
    }

    @Test fun importRetainingConvergesAfterTheStagedFileHasAlreadyMoved() = runBlocking {
        val home = temp.newFolder("retaining-after-move")
        val files = FileAndAssetHost(home)
        val sha = FileAndAssetHost.sha256(m1TxtFixture)
        var transactionId: String? = null
        val first = openLibrary(home)
        try {
            val probe = ImportPhaseProbe { phase, id ->
                if (phase == Phase.RETAINING) {
                    transactionId = id
                    throw ImportInterrupted()
                }
            }
            check(runCatching {
                LocalImportCoordinator(first.core, files, probe).import(m1Source(m1TxtFixture))
            }.isFailure)
        } finally {
            first.close()
        }

        val id = requireNotNull(transactionId)
        val journalFile = File(files.journals, "$id.json")
        val journal = ReaderProtocolJson.decodeFromString<Journal>(journalFile.readText())
        check(journal.phase == Phase.RETAINING && journal.rollbackToken != null)
        val staged = StagedDocument(
            UUID.fromString(id),
            File(journal.stagedPath),
            journal.sourceSha256,
        )
        check(files.retain(staged).file.isFile)
        check(!staged.file.exists())
        check(journalFile.isFile)

        val second = openLibrary(home)
        try {
            val report = LocalImportCoordinator(second.core, files).recoverAll()
            check(report.recovered == listOf(id) && report.unresolved.isEmpty()) { report.toString() }
            check(ShelfLibrary(second.core).get(BookshelfGetParams("local", "local:$sha"))?.bookId == "local:$sha")
            check(files.authorize(sha).file.isFile)
            check(files.journals.listFiles().orEmpty().isEmpty())
        } finally {
            second.close()
        }
    }

    @Test fun importPersistCommitWithoutTokenStaysExplicitlyUnresolved() = runBlocking {
        val home = temp.newFolder("persist-token-loss")
        val files = FileAndAssetHost(home)
        var id: String? = null
        val first = openLibrary(home)
        try {
            val probe = ImportPhaseProbe { phase, transactionId ->
                if (phase == Phase.RETAINING) {
                    id = transactionId
                    throw ImportInterrupted()
                }
            }
            check(runCatching {
                LocalImportCoordinator(first.core, files, probe).import(m1Source(m1TxtFixture))
            }.isFailure)
        } finally {
            first.close()
        }
        val transactionId = requireNotNull(id)
        val journalFile = File(files.journals, "$transactionId.json")
        val journal = ReaderProtocolJson.decodeFromString<Journal>(journalFile.readText())
        files.writeJournal(
            UUID.fromString(transactionId),
            ReaderProtocolJson.encodeToString(journal.copy(phase = Phase.PERSISTING, rollbackToken = null)),
        )

        val second = openLibrary(home)
        try {
            val report = LocalImportCoordinator(second.core, files).recoverAll()
            check(report.unresolved == listOf(transactionId)) { report.toString() }
            check(files.journals.listFiles().orEmpty().map { it.nameWithoutExtension } == listOf(transactionId))
        } finally {
            second.close()
        }
    }

    @Test fun metadataPatchDistinguishesOmittedNullAndValue() = runBlocking {
        val home = temp.newFolder("metadata")
        val files = FileAndAssetHost(home)
        val library = openLibrary(home)
        try {
            val imported = LocalImportCoordinator(library.core, files).import(m1Source(m1TxtFixture))
            val shelf = ShelfLibrary(library.core)
            val key = BookshelfGetParams("local", imported.bookId)
            val original = requireNotNull(shelf.get(key))

            val omitted = shelf.updateMetadata(key, BookshelfMetadataPatch())
            check(omitted.author == original.author)
            check(omitted.coverUrl == original.coverUrl)
            check(omitted.intro == original.intro)

            val valued = shelf.updateMetadata(key, BookshelfMetadataPatch(
                author = PatchField.Value("测试作者"),
                coverUrl = PatchField.Value("https://example.invalid/cover.png"),
                intro = PatchField.Value("测试简介"),
            ))
            check(valued.author == "测试作者")
            check(valued.coverUrl == "https://example.invalid/cover.png")
            check(valued.intro == "测试简介")

            val cleared = shelf.updateMetadata(key, BookshelfMetadataPatch(
                author = PatchField.Null,
                coverUrl = PatchField.Null,
                intro = PatchField.Null,
            ))
            check(cleared.author.isEmpty())
            check(cleared.coverUrl == null)
            check(cleared.intro == null)
        } finally {
            library.close()
        }
    }

    @Test fun metadataEditorMapsUnchangedBlankAndEditedFields() {
        check(metadataPatchField("作者", " 作者 ") is PatchField.Absent)
        check(metadataPatchField(null, "   ") is PatchField.Absent)
        check(metadataPatchField("作者", "  ") is PatchField.Null)
        check(metadataPatchField(null, "新作者") == PatchField.Value("新作者"))
    }

    private suspend fun openLibrary(home: File): LibraryRuntime =
        LibraryRuntime.open(File(home, "library"), SystemSurfaceHost()) { throw it }
}
