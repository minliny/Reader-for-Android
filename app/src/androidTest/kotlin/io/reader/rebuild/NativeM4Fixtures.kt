package io.reader.rebuild

import android.database.sqlite.SQLiteDatabase
import android.os.Process
import android.system.Os
import com.reader.core.protocol.*
import io.reader.rebuild.core.CoreRejected
import io.reader.rebuild.core.CoreRuntimeActor
import io.reader.rebuild.features.bookshelf.*
import io.reader.rebuild.features.reading.ReadingSessionCoordinator
import io.reader.rebuild.features.settings.*
import io.reader.rebuild.host.storage.FileAndAssetHost
import io.reader.rebuild.host.storage.LibraryRuntime
import java.io.File
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

internal class RecordingTransport(
    private val delegate: ReaderM4Transport,
    private val failFirstApplyBeforeDelegate: Boolean = false,
    private val loseApplyAck: Boolean = false,
    private val loseStatusAfterApply: Boolean = false,
) : ReaderM4Transport {
    val calls = CopyOnWriteArrayList<String>()
    @Volatile var backupCreateCalls = 0
    @Volatile var backupCreateRejectedCode: String? = null
    @Volatile var backupCreateRejectedReason: String? = null
    @Volatile var lastBackupCreate: M4RuntimeStorageBackupCreateData? = null
    @Volatile var backupRestoreCalls = 0
    @Volatile var backupRestoreStatusCalls = 0
    @Volatile var restoreApplyCalls = 0
    @Volatile var restoreApplyDelegated = 0
    @Volatile var lastRestoreApply: M4LibraryPackageRestoreApplyParams? = null
    @Volatile var lastApplyRejection: CoreRejected? = null
    @Volatile var restoreStatusDelegated = 0
    @Volatile var storageExportCalls = 0
    @Volatile var storageApplyCalls = 0
    @Volatile var appliedCommitted = false

    override suspend fun inspect(params: M4LibraryPackageInspectParams): M4LibraryPackageInspectData {
        calls += "library.package.inspect"
        return delegate.inspect(params)
    }

    override suspend fun restoreApply(
        params: M4LibraryPackageRestoreApplyParams,
    ): M4LibraryPackageRestoreApplyData {
        calls += "library.package.restore.apply"
        restoreApplyCalls++
        lastRestoreApply = params
        if (failFirstApplyBeforeDelegate && restoreApplyCalls == 1) {
            throw IOException("M4_TEST_APPLY_FAILED_BEFORE_CORE")
        }
        val result = try {
            delegate.restoreApply(params)
        } catch (failure: CoreRejected) {
            lastApplyRejection = failure
            println(
                "M4_NATIVE_APPLY_REJECT pid=${Process.myPid()}" +
                    " code=${failure.detail.code.wireValue}" +
                    " reason=${failure.detail.details?.reason ?: "none"}" +
                    " message=${failure.detail.message}" +
                    " event=${failure.rawEvent}",
            )
            throw failure
        }
        restoreApplyDelegated++
        appliedCommitted = true
        if (loseApplyAck) throw IOException("M4_TEST_APPLY_ACK_LOST")
        return result
    }

    override suspend fun restoreStatus(
        params: M4LibraryPackageRestoreStatusParams,
    ): M4LibraryPackageRestoreStatusData {
        calls += "library.package.restore.status"
        if (loseApplyAck && loseStatusAfterApply && appliedCommitted) {
            throw IOException("M4_TEST_STATUS_ACK_LOST")
        }
        return delegate.restoreStatus(params).also { restoreStatusDelegated++ }
    }

    override suspend fun resourceStatus(
        params: M4LibraryResourceRestoreStatusParams,
    ): M4LibraryResourceRestoreData {
        calls += "library.resource.restore.status"
        return delegate.resourceStatus(params)
    }

    override suspend fun resourcePersist(
        params: ReaderM4ResourcePersistParams,
    ): M4LibraryResourceRestoreData {
        calls += "library.resource.restore.persist"
        return delegate.resourcePersist(params)
    }

    override suspend fun importParse(params: ReaderM4ResourceParseParams): ReaderM4ResourceParseData {
        calls += "import.parse"
        return delegate.importParse(params)
    }

    override suspend fun importFinalize(token: M4ImportLocalBookRollbackToken): ImportLocalBookFinalizeData {
        calls += "import.finalize"
        return delegate.importFinalize(token)
    }

    override suspend fun coreInfo(): CoreInfoData {
        calls += "core.info"
        return delegate.coreInfo()
    }

    override suspend fun storageExport(): ReaderM4StorageExportData {
        calls += "runtime.storage.export"
        storageExportCalls++
        return delegate.storageExport()
    }

    override suspend fun storageApply(
        params: ReaderM4StorageApplyParams,
    ): ReaderM4StorageApplyData {
        calls += "runtime.storage.apply"
        storageApplyCalls++
        return delegate.storageApply(params)
    }

    override suspend fun backupCreate(): M4RuntimeStorageBackupCreateData {
        calls += "runtime.storage.backup.create"
        backupCreateCalls++
        return try {
            delegate.backupCreate().also { lastBackupCreate = it }
        } catch (failure: CoreRejected) {
            backupCreateRejectedCode = failure.detail.code.wireValue
            backupCreateRejectedReason = failure.detail.details?.reason
            throw failure
        }
    }

    override suspend fun backupRestore(
        params: M4RuntimeStorageBackupRestoreParams,
    ): M4RuntimeStorageBackupRestoreData {
        calls += "runtime.storage.backup.restore"
        backupRestoreCalls++
        return delegate.backupRestore(params)
    }

    override suspend fun backupRestoreStatus(
        params: M4RuntimeStorageBackupRestoreStatusParams,
    ): M4RuntimeStorageBackupRestoreStatusData {
        calls += "runtime.storage.backup.restore.status"
        backupRestoreStatusCalls++
        return delegate.backupRestoreStatus(params)
    }
}

internal data class ImportedBook(
    val bookId: String,
    val sha256: String,
    val originalFile: File,
    val scalar: Long,
)

internal data class UnsupportedPackage(val file: File, val bookId: String)

internal data class LibraryState(
    val shelf: List<String>,
    val originalSha: String?,
    val originalFileSha: String,
    val chapter: Long?,
    val offset: Long?,
)

internal fun assertPhysicalBackupReceipt(
    runtime: LibraryRuntime,
    backup: M4RuntimeStorageBackupCreateData,
) {
    val directory = File(runtime.directory, "backups")
    val receipt = File(directory, "${backup.backupId}.receipt.json")
    val database = File(directory, "${backup.backupId}.sqlite3")
    assertEquals(0x1c0, mode(directory))
    assertEquals(0x180, mode(receipt))
    assertEquals(0x180, mode(database))
    assertFalse(directory.listFiles { file -> file.name.endsWith(".receipt.pending") }?.isNotEmpty() == true)
    val root = JSONObject(receipt.readText())
    assertEquals(backup.backupId, root.getString("backupId"))
    val payload = root.getJSONObject("receipt")
    assertEquals(backup.sha256, payload.getString("sha256"))
    assertEquals("library50", payload.getString("format"))
    assertEquals(50, payload.getInt("schemaUserVersion"))
    assertEquals(backup.bytes, payload.getLong("bytes"))
    assertEquals(database.canonicalPath, File(payload.getString("backupPath")).canonicalPath)
    assertEquals(backup.sha256, ReaderM4Files.sha256File(database))
}

internal fun hasSourceGroupMetadata(root: File): Boolean {
    val database = SQLiteDatabase.openDatabase(
        File(root, "library/reader-core.sqlite3").path,
        null,
        SQLiteDatabase.OPEN_READONLY,
    )
    try {
        return database.rawQuery(
            "SELECT 1 FROM sqlite_master WHERE type='table' AND name='source_group_metadata'",
            null,
        ).use { it.moveToFirst() }
    } finally {
        database.close()
    }
}

private fun mode(file: File): Int =
    Os.stat(file.absolutePath).st_mode.toLong().toInt() and 0x1ff

internal suspend fun confirmRestoredLocalProgress(
    core: CoreRuntimeActor,
    documents: File,
    bookId: String,
    chapterIndex: Long,
    expectedOffset: Long,
    expectedProgressEntries: Long,
) {
    val pending = core.call(ReaderM1.readingProgressGet, TextReadingProgressGetParams(bookId, "local"))
    assertFalse("Restored progress must not claim current-body verification", pending.found)
    val restore = requireNotNull(pending.pendingRestore)
    assertTrue(restore.currentProgressUnverified)
    assertEquals(expectedProgressEntries, restore.progressEntries)

    val reader = ReadingSessionCoordinator(core, FileAndAssetHost(documents))
    val reopened = reader.text(bookId, chapterIndex)
    assertEquals(0L, reopened.savedScalar)
    val saved = reader.save(reopened, expectedOffset).await()
    assertTrue(saved.stored)
    assertEquals(chapterIndex, saved.chapterIndex)
    assertEquals(expectedOffset, saved.chapterOffset)

    val confirmed = core.call(ReaderM1.readingProgressGet, TextReadingProgressGetParams(bookId, "local"))
    assertTrue(confirmed.found)
    assertEquals(false, confirmed.pendingRestore?.currentProgressUnverified)
    assertEquals(expectedProgressEntries, confirmed.pendingRestore?.progressEntries)
    assertEquals(chapterIndex, confirmed.progress?.chapterIndex)
    assertEquals(expectedOffset, confirmed.progress?.chapterOffset)
    println(
        "M4_NATIVE_PROGRESS_CONFIRM pid=${Process.myPid()} pending=found:false,unverified:true" +
            " archives=$expectedProgressEntries confirmed=found:true,chapter:$chapterIndex,offset:$expectedOffset",
    )
}

internal data class RestoreResult(
    val statusBeforeApply: Boolean,
    val resourceStatusCalls: Int,
    val parseCalls: Int,
    val persistCalls: Int,
    val finalizeCalls: Int,
    val resourceOutcome: ReaderM4ResourceOutcome,
    val finalPhase: ReaderM4ResourcePhase?,
    val recoveryState: ReaderM4ResourceRecoveryState,
)
