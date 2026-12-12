package io.reader.rebuild.features.settings

import android.database.sqlite.SQLiteDatabase
import com.reader.core.NativeCoreBridge
import com.reader.core.ReaderStorageProbe
import java.io.File
import java.nio.ByteBuffer
import java.security.MessageDigest
import org.json.JSONObject

internal const val READER_M4_ROLLBACK_AUTHORIZATION_REQUIRED = "RESTORE_ROLLBACK_AUTHORIZATION_REQUIRED"
internal const val READER_M4_LEGACY_ROLLBACK_BLOCKED = "RESTORE_LEGACY_ROLLBACK_BLOCKED"
internal const val READER_M4_ROLLBACK_LIVE_DB_CHANGED = "RESTORE_ROLLBACK_LIVE_DB_CHANGED"

internal data class ReaderM4LiveDatabaseProof(
    val databaseIdentity: String,
    val libraryId: String,
    val writerInstanceId: String,
    val writeGeneration: String,
) {
    init {
        if (!READER_M4_HASH.matches(databaseIdentity)) {
            throw ReaderM4ValidationException("LIVE_DB_PROOF_DATABASE_IDENTITY")
        }
        if (!READER_M4_BACKUP_ID.matches(libraryId)) {
            throw ReaderM4ValidationException("LIVE_DB_PROOF_LIBRARY_ID")
        }
        if (!READER_M4_HASH.matches(writerInstanceId)) {
            throw ReaderM4ValidationException("LIVE_DB_PROOF_WRITER_ID")
        }
        if (!WRITE_GENERATION_PATTERN.matches(writeGeneration)) {
            throw ReaderM4ValidationException("LIVE_DB_PROOF_WRITE_GENERATION")
        }
    }

    fun toJson(): JSONObject = JSONObject()
        .put("schemaVersion", 1)
        .put("databaseIdentity", databaseIdentity)
        .put("libraryId", libraryId)
        .put("writerInstanceId", writerInstanceId)
        .put("writeGeneration", writeGeneration)

    companion object {
        private val WRITE_GENERATION_PATTERN = Regex("[0-9]{1,20}:[0-9a-f]{64}")

        fun parse(value: JSONObject): ReaderM4LiveDatabaseProof {
            ReaderM4Json.requireOnly(
                value,
                setOf("schemaVersion", "databaseIdentity", "libraryId", "writerInstanceId", "writeGeneration"),
            )
            if (ReaderM4Json.requireInt(value, "schemaVersion") != 1) {
                throw ReaderM4ValidationException("LIVE_DB_PROOF_SCHEMA")
            }
            return ReaderM4LiveDatabaseProof(
                databaseIdentity = ReaderM4Json.requireHash(value, "databaseIdentity"),
                libraryId = ReaderM4Json.requireString(value, "libraryId", 32, 32).also {
                    if (!READER_M4_BACKUP_ID.matches(it)) {
                        throw ReaderM4ValidationException("LIVE_DB_PROOF_LIBRARY_ID")
                    }
                },
                writerInstanceId = ReaderM4Json.requireHash(value, "writerInstanceId"),
                writeGeneration = ReaderM4Json.requireString(value, "writeGeneration", 66, 86).also {
                    if (!WRITE_GENERATION_PATTERN.matches(it)) {
                        throw ReaderM4ValidationException("LIVE_DB_PROOF_WRITE_GENERATION")
                    }
                },
            )
        }
    }
}

internal fun interface ReaderM4LiveDbObserver {
    fun observe(dataDirectory: File): ReaderM4LiveDatabaseProof
}

internal object AndroidReaderM4LiveDbObserver : ReaderM4LiveDbObserver {
    private const val SNAPSHOT_SQL = """
        SELECT 'clock' AS kind, '' AS k, CAST(epoch AS TEXT) AS v
          FROM library_sync_clock WHERE id = 1
        UNION ALL
        SELECT 'meta_restore', '', COUNT(*) || ':' || COALESCE(MAX(rowid), 0)
          FROM library_metadata_restore_receipts
        UNION ALL
        SELECT 'download_q', '', COUNT(*) || ':' || COALESCE(MAX(rowid), 0) || ':' || COALESCE(MAX(updated_at), 0)
          FROM chapter_download_queue
        UNION ALL
        SELECT 'cache_totals', '', COALESCE(MAX(entry_count), 0) || ':' || COALESCE(MAX(content_bytes), 0)
          FROM chapter_cache_totals
        UNION ALL
        SELECT 'doc_clock', '', COALESCE(MAX(generation), 0)
          FROM reader_document_clock WHERE id = 1
        UNION ALL
        SELECT 'id_auth', '', restore_nonce || ':' || COALESCE(legacy_host_fingerprint, '') || ':' || COALESCE(legacy_host_imported_library, '')
          FROM library_identity_authority WHERE id = 1
        UNION ALL
        SELECT 'adoption', kind || ':' || source_id || ':' || book_id || ':' || item, owned || ':' || resource_basis
          FROM library_resource_adoptions
        UNION ALL
        SELECT 'cache', key,
               CASE WHEN LENGTH(payload) <= 65536
                    THEN CAST(LENGTH(payload) AS TEXT) || ':' || payload
                    ELSE CAST(LENGTH(payload) AS TEXT) || ':' || SUBSTR(payload, 1, 1024) || ':' || SUBSTR(payload, LENGTH(payload) - 1023)
               END
          FROM cache
        ORDER BY 1, 2
    """

    override fun observe(dataDirectory: File): ReaderM4LiveDatabaseProof {
        val directory = dataDirectory.canonicalFile
        val dbFile = File(directory, "reader-core.sqlite3")
        if (!dbFile.isFile) throw ReaderM4ValidationException("LIVE_DB_MISSING")

        val probe = ReaderStorageProbe.read(directory.absolutePath)
        val databaseIdentity = probe.observation.layout?.databaseIdentity
            ?: throw ReaderM4ValidationException("LIVE_DB_IDENTITY_MISSING")

        val identity = ReaderM4Json.parseIdentity(NativeCoreBridge.libraryBackupIdentity(directory.absolutePath))
        val libraryId = identity.libraryId ?: throw ReaderM4ValidationException("LIVE_DB_LIBRARY_ID_MISSING")
        val writerInstanceId = identity.writerInstanceId ?: throw ReaderM4ValidationException("LIVE_DB_WRITER_ID_MISSING")

        val db = SQLiteDatabase.openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        try {
            db.rawQuery("PRAGMA query_only = ON", null).close()
            db.rawQuery("PRAGMA query_only", null).use { cursor ->
                if (!cursor.moveToFirst() || cursor.getInt(0) != 1) {
                    throw ReaderM4ValidationException("LIVE_DB_QUERY_ONLY_REQUIRED")
                }
            }
            var syncClockEpoch: Long? = null
            val digest = MessageDigest.getInstance("SHA-256")
            db.rawQuery(SNAPSHOT_SQL, null).use { cursor ->
                while (cursor.moveToNext()) {
                    val kind = cursor.getString(0)
                    val key = cursor.getString(1)
                    val value = cursor.getString(2)
                    if (kind == "clock") {
                        syncClockEpoch = value.toLongOrNull()
                            ?: throw ReaderM4ValidationException("LIVE_DB_CLOCK_INVALID")
                    } else {
                        updateLengthPrefixed(digest, kind)
                        updateLengthPrefixed(digest, key)
                        updateLengthPrefixed(digest, value)
                    }
                }
            }
            val epoch = syncClockEpoch ?: throw ReaderM4ValidationException("LIVE_DB_CLOCK_MISSING")
            if (epoch < 0L) throw ReaderM4ValidationException("LIVE_DB_CLOCK_INVALID")
            val auxHex = digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
            return ReaderM4LiveDatabaseProof(
                databaseIdentity = databaseIdentity,
                libraryId = libraryId,
                writerInstanceId = writerInstanceId,
                writeGeneration = "$epoch:$auxHex",
            )
        } finally {
            db.close()
        }
    }

    private fun updateLengthPrefixed(digest: MessageDigest, value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        digest.update(ByteBuffer.allocate(4).putInt(bytes.size).array())
        digest.update(bytes)
    }
}
