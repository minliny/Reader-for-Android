package io.reader.rebuild.features.settings

import com.reader.core.NativeCoreBridge
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusDataStatus
import com.reader.core.protocol.M4RuntimeStorageLiveDatabaseProof
import java.io.File
import org.json.JSONObject

internal const val READER_M4_LEGACY_ROLLBACK_BLOCKED = "RESTORE_LEGACY_ROLLBACK_BLOCKED"
internal const val READER_M4_ROLLBACK_NOT_COMMITTED = "RESTORE_ROLLBACK_NOT_COMMITTED"
internal const val READER_M4_ROLLBACK_UNKNOWN = "RESTORE_ROLLBACK_UNKNOWN"
internal const val READER_M4_ROLLBACK_HISTORICAL = "RESTORE_ROLLBACK_HISTORICAL"

internal enum class ReaderM4PhysicalRollbackStatus(val wire: String) {
    CURRENT("current"),
    HISTORICAL("historical"),
    NOT_COMMITTED("notCommitted"),
    UNKNOWN("unknown"),
}

internal fun M4RuntimeStorageBackupRestoreStatusDataStatus.toModel(): ReaderM4PhysicalRollbackStatus = when (this) {
    M4RuntimeStorageBackupRestoreStatusDataStatus.CURRENT -> ReaderM4PhysicalRollbackStatus.CURRENT
    M4RuntimeStorageBackupRestoreStatusDataStatus.HISTORICAL -> ReaderM4PhysicalRollbackStatus.HISTORICAL
    M4RuntimeStorageBackupRestoreStatusDataStatus.NOT_COMMITTED -> ReaderM4PhysicalRollbackStatus.NOT_COMMITTED
    M4RuntimeStorageBackupRestoreStatusDataStatus.UNKNOWN -> ReaderM4PhysicalRollbackStatus.UNKNOWN
}

internal class ReaderM4RollbackLiveProofStaleException(
    val currentLiveDb: ReaderM4LiveDatabaseProof,
    cause: Throwable,
) : IllegalStateException("PHYSICAL_ROLLBACK_LIVE_PROOF_STALE", cause)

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

    fun toProtocol(): M4RuntimeStorageLiveDatabaseProof = M4RuntimeStorageLiveDatabaseProof(
        schemaVersion = 1L,
        databaseIdentity = databaseIdentity,
        libraryId = libraryId,
        writerInstanceId = writerInstanceId,
        writeGeneration = writeGeneration,
    )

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

internal fun M4RuntimeStorageLiveDatabaseProof.toModel(): ReaderM4LiveDatabaseProof {
    if (schemaVersion != 1L) {
        throw ReaderM4ValidationException("LIVE_DB_PROOF_SCHEMA")
    }
    return ReaderM4LiveDatabaseProof(
        databaseIdentity = databaseIdentity,
        libraryId = libraryId,
        writerInstanceId = writerInstanceId,
        writeGeneration = writeGeneration,
    )
}

internal fun interface ReaderM4LiveDbObserver {
    fun observe(dataDirectory: File): ReaderM4LiveDatabaseProof
}

internal object AndroidReaderM4LiveDbObserver : ReaderM4LiveDbObserver {
    override fun observe(dataDirectory: File): ReaderM4LiveDatabaseProof {
        val directory = dataDirectory.canonicalFile
        val raw = NativeCoreBridge.libraryLiveDatabaseProof(directory.absolutePath)
        return ReaderM4LiveDatabaseProof.parse(
            ReaderM4Json.parseObject(raw, "LIVE_DB_PROOF_JSON"),
        )
    }
}
