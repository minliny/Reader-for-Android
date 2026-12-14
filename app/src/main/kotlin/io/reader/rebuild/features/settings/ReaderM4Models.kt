package io.reader.rebuild.features.settings

import android.system.Os
import android.system.OsConstants
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID

internal const val READER_M4_MAX_PACKAGE_BYTES = 28 * 1024 * 1024
internal const val READER_M4_MAX_JOURNAL_BYTES = 16 * 1024
internal const val READER_M4_MAX_RESOURCE_RECOVERY_BYTES = 1024 * 1024
internal const val READER_M4_MAX_ORIGINAL_BYTES = 64 * 1024 * 1024
internal val READER_M4_HASH = Regex("[0-9a-f]{64}")
internal const val READER_M4_PREVIEW_MISMATCH = "RESTORE_PREVIEW_MISMATCH"
internal const val READER_M4_PREVIEW_REQUIRED = "RESTORE_PREVIEW_REQUIRED"
internal val READER_M4_BACKUP_ID = Regex("[0-9a-f]{32}")
internal const val READER_M4_RESOURCE_EVIDENCE_VALIDATION_FAILED =
    "RESOURCE_EVIDENCE_VALIDATION_FAILED"
internal val READER_M4_QUARANTINED_OPERATION = Regex("quarantined-v1-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
internal val READER_M4_ROLLBACK_OPERATION = Regex("rollback-v1-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
internal val READER_M4_SOURCE_FORMATS = setOf("txt", "html", "epub", "pdf", "mobi", "azw", "umd")
internal val READER_M4_SHARE_EXTENSIONS = setOf("txt", "epub", "mobi", "azw", "html", "md", "json")

internal class ReaderM4ValidationException(message: String) : IllegalArgumentException(message)

internal class ReaderM4JournalConflictException(message: String) : IllegalStateException(message)

internal class ReaderM4PendingException(
    val operationId: String,
    val phase: ReaderM4RestorePhase,
    cause: Throwable,
) : IllegalStateException("RESTORE_PENDING: $operationId/${phase.wire}", cause)

internal data class ReaderM4LibraryIdentity(
    val libraryId: String?,
    val writerInstanceId: String?,
)

internal data class ReaderM4OriginalDescriptor(
    val bookId: String,
    val sha256: String,
    val byteLength: Long,
    val sourceFormat: String,
    val fileName: String?,
)

internal data class ReaderM4OriginalCoverage(
    val bookId: String,
    val original: ReaderM4OriginalDescriptor?,
)

internal data class ReaderM4Counts(
    val books: Long,
    val shelfEntries: Long,
    val progressEntries: Long,
    val historyEntries: Long,
    val bookmarks: Long,
    val highlights: Long,
    val groups: Long,
    val readRecords: Long,
    val sources: Long,
    val configurationEntries: Long,
)

internal data class ReaderM4PackageHeader(
    val createdAtUnixMillis: Long,
    val coreBuildVersion: String,
    val coreBuildId: String,
)

internal data class ReaderM4ExportEnvelope(
    val content: String,
    val contentBytes: ByteArray,
    val packageSha256: String,
    val header: ReaderM4PackageHeader,
    val localOriginals: List<ReaderM4OriginalCoverage>,
)

internal data class ReaderM4PortableSnapshot(
    val content: String,
    val contentBytes: ByteArray,
    val packageSha256: String,
    val byteLength: Int,
)

internal data class ReaderM4RollbackCapabilities(
    val physicalBackup: Boolean,
    val physicalRestore: Boolean,
    val logicalExport: Boolean,
    val logicalRestore: Boolean,
) {
    fun supportsPhysicalRollback(): Boolean = physicalBackup && physicalRestore

    fun supportsPortableRollback(): Boolean = logicalExport && logicalRestore
}

internal data class ReaderM4ExportReceipt(
    val packageSha256: String,
    val byteLength: Int,
    val createdAtUnixMillis: Long,
    val identity: ReaderM4LibraryIdentity,
    val packageFile: File,
    val localOriginals: List<ReaderM4OriginalCoverage>,
    val localBooks: Int,
    val originalsPresent: Int,
    val originalsMissing: Int,
    val originalsMismatched: Int = 0,
)

internal data class ReaderM4InspectionReceipt(
    val packageSha256: String,
    val byteLength: Int,
    val createdAtUnixMillis: Long,
    val counts: ReaderM4Counts,
    val localOriginals: List<ReaderM4OriginalCoverage>,
    val sourceLibraryId: String?,
    val originalsPresent: Int = 0,
    val originalsMissing: Int = 0,
    val originalsMismatched: Int = 0,
)

internal enum class ReaderM4RestorePhase(val wire: String) {
    PREPARED("prepared"),
    COMMITTED("committed"),
    FAILED("failed"),
    ROLLED_BACK("rolledBack"),
    ROLLBACK_SUPERSEDED("rollbackSuperseded");

    companion object {
        fun parse(value: String): ReaderM4RestorePhase =
            entries.firstOrNull { it.wire == value } ?: throw ReaderM4ValidationException("RESTORE_JOURNAL_PHASE")
    }
}

internal enum class ReaderM4ParentStatus(val wire: String) {
    MISSING("missing"),
    COMMITTED_CURRENT("committedCurrent"),
    COMMITTED_HISTORICAL("committedHistorical");

    companion object {
        fun parse(value: String): ReaderM4ParentStatus =
            entries.firstOrNull { it.wire == value } ?: throw ReaderM4ValidationException("RESTORE_PARENT_STATUS")
    }
}

internal enum class ReaderM4ResourceRecoveryState(val wire: String) {
    NOT_REQUIRED("notRequired"),
    PENDING("pending"),
    COMPLETE("complete"),
    VALIDATED("validated"),
    METADATA_ONLY("metadataOnly"),
    SUPERSEDED("superseded");

    companion object {
        fun parse(value: String): ReaderM4ResourceRecoveryState =
            entries.firstOrNull { it.wire == value }
                ?: throw ReaderM4ValidationException("RESTORE_RESOURCE_RECOVERY_STATE")
    }
}

internal enum class ReaderM4RollbackKind(val wire: String) {
    PHYSICAL("physical"),
    PORTABLE("portable");

    companion object {
        fun parse(value: String): ReaderM4RollbackKind =
            entries.firstOrNull { it.wire == value } ?: throw ReaderM4ValidationException("RESTORE_JOURNAL_ROLLBACK_KIND")
    }
}

internal data class ReaderM4RestoreJournal(
    val operationId: String,
    val packageSha256: String,
    val rollbackBackupId: String,
    val rollbackBackupSha256: String,
    val rollbackMetadataSha256: String? = null,
    val phase: ReaderM4RestorePhase,
    val createdAtUnixMillis: Long,
    val rollbackRequested: Boolean = false,
    val commitStatus: ReaderM4ParentStatus? = null,
    val rollbackKind: ReaderM4RollbackKind = ReaderM4RollbackKind.PHYSICAL,
    val sourceOperationId: String? = null,
    val sourcePackageSha256: String? = null,
    val resourceRecoveryState: ReaderM4ResourceRecoveryState = ReaderM4ResourceRecoveryState.NOT_REQUIRED,
    val resourceRecoveryTotal: Int = 0,
    val resourceRecoveryFinalized: Int = 0,
    val resourceRecoveryMetadataOnly: Int = 0,
    val resourceRecoverySuperseded: Int = 0,
    val rollbackResourceEvidence: ReaderM4RollbackResourceEvidence? = null,
    val rollbackLiveDb: ReaderM4LiveDatabaseProof? = null,
    val failureCode: String? = null,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("schemaVersion", 1)
        .put("operationId", operationId)
        .put("packageSha256", packageSha256)
        .put("rollbackBackupSha256", rollbackBackupSha256)
        .apply { rollbackMetadataSha256?.let { put("rollbackMetadataSha256", it) } }
        .put("rollbackKind", rollbackKind.wire)
        .apply {
            if (rollbackKind == ReaderM4RollbackKind.PHYSICAL) {
                put("rollbackBackupId", rollbackBackupId)
            }
        }
        .put("phase", phase.wire)
        .put("createdAtUnixMillis", createdAtUnixMillis)
        .put("rollbackRequested", rollbackRequested)
        .put("resourceRecoveryState", resourceRecoveryState.wire)
        .put("resourceRecoveryTotal", resourceRecoveryTotal)
        .put("resourceRecoveryFinalized", resourceRecoveryFinalized)
        .put("resourceRecoveryMetadataOnly", resourceRecoveryMetadataOnly)
        .put("resourceRecoverySuperseded", resourceRecoverySuperseded)
        .apply { rollbackResourceEvidence?.let { put("rollbackResourceEvidence", it.toJson()) } }
        .apply { rollbackLiveDb?.let { put("rollbackLiveDb", it.toJson()) } }
        .apply {
            sourceOperationId?.let { put("sourceOperationId", it) }
            sourcePackageSha256?.let { put("sourcePackageSha256", it) }
        }
        .apply { commitStatus?.let { put("commitStatus", it.wire) } }
        .apply { failureCode?.let { put("failureCode", it) } }

    companion object {
        fun parse(raw: String): ReaderM4RestoreJournal {
            val value = ReaderM4Json.parseObject(raw, "RESTORE_JOURNAL_JSON")
            ReaderM4Json.requireOnly(value, setOf(
                "schemaVersion", "operationId", "packageSha256",
                "rollbackBackupSha256", "phase", "createdAtUnixMillis",
            ), setOf(
                "rollbackKind", "rollbackBackupId", "rollbackRequested", "commitStatus",
                "rollbackMetadataSha256",
                "sourceOperationId", "sourcePackageSha256", "resourceRecoveryState",
                "resourceRecoveryTotal", "resourceRecoveryFinalized",
                "resourceRecoveryMetadataOnly", "resourceRecoverySuperseded",
                "rollbackResourceEvidence", "rollbackLiveDb", "failureCode",
            ))
            ReaderM4Json.requireInt(value, "schemaVersion").also {
                if (it != 1) throw ReaderM4ValidationException("RESTORE_JOURNAL_SCHEMA")
            }
            val operationId = ReaderM4Json.requireString(value, "operationId", 1, 100)
            if (!READER_M4_QUARANTINED_OPERATION.matches(operationId) &&
                !READER_M4_ROLLBACK_OPERATION.matches(operationId)) {
                throw ReaderM4ValidationException("RESTORE_JOURNAL_OPERATION")
            }
            val packageSha256 = ReaderM4Json.requireHash(value, "packageSha256")
            val rollbackBackupSha256 = ReaderM4Json.requireHash(value, "rollbackBackupSha256")
            val rollbackMetadataSha256 = ReaderM4Json.optionalString(
                value,
                "rollbackMetadataSha256",
                64,
                64,
            )?.also {
                if (!READER_M4_HASH.matches(it)) {
                    throw ReaderM4ValidationException("RESTORE_JOURNAL_METADATA_HASH")
                }
            }
            val rollbackKind = ReaderM4Json.optionalString(value, "rollbackKind", 1, 32)
                ?.let(ReaderM4RollbackKind::parse)
                ?: ReaderM4RollbackKind.PHYSICAL
            if (rollbackMetadataSha256 != null && rollbackKind != ReaderM4RollbackKind.PORTABLE) {
                throw ReaderM4ValidationException("RESTORE_JOURNAL_METADATA_KIND")
            }
            val rollbackBackupId = ReaderM4Json.optionalString(value, "rollbackBackupId", 1, 64)
            when (rollbackKind) {
                ReaderM4RollbackKind.PHYSICAL -> {
                    if (rollbackBackupId == null || !READER_M4_BACKUP_ID.matches(rollbackBackupId)) {
                        throw ReaderM4ValidationException("RESTORE_JOURNAL_BACKUP_ID")
                    }
                }
                ReaderM4RollbackKind.PORTABLE -> {
                    if (rollbackBackupId != null) {
                        throw ReaderM4ValidationException("RESTORE_JOURNAL_PORTABLE_BACKUP_ID")
                    }
                }
            }
            val phase = ReaderM4RestorePhase.parse(ReaderM4Json.requireString(value, "phase", 1, 32))
            val failureCode = ReaderM4Json.optionalString(value, "failureCode", 1, 96)
            val createdAtUnixMillis = ReaderM4Json.requireLong(value, "createdAtUnixMillis", 1, Long.MAX_VALUE)
            val rollbackRequested = ReaderM4Json.optionalBoolean(value, "rollbackRequested") ?: false
            val commitStatus = ReaderM4Json.optionalString(value, "commitStatus", 1, 32)
                ?.let(ReaderM4ParentStatus::parse)
            val sourceOperationId = ReaderM4Json.optionalString(value, "sourceOperationId", 1, 100)
            if (sourceOperationId != null && !READER_M4_QUARANTINED_OPERATION.matches(sourceOperationId)) {
                throw ReaderM4ValidationException("RESTORE_JOURNAL_SOURCE_OPERATION")
            }
            val sourcePackageSha256 = ReaderM4Json.optionalString(value, "sourcePackageSha256", 64, 64)
                ?.also {
                    if (!READER_M4_HASH.matches(it)) {
                        throw ReaderM4ValidationException("RESTORE_JOURNAL_SOURCE_PACKAGE")
                    }
                }
            if ((sourceOperationId == null) != (sourcePackageSha256 == null)) {
                throw ReaderM4ValidationException("RESTORE_JOURNAL_SOURCE_IDENTITY")
            }
            val resourceRecoveryState = ReaderM4Json.optionalString(value, "resourceRecoveryState", 1, 32)
                ?.let(ReaderM4ResourceRecoveryState::parse)
                ?: when {
                    phase == ReaderM4RestorePhase.COMMITTED &&
                        commitStatus == ReaderM4ParentStatus.COMMITTED_CURRENT ->
                        ReaderM4ResourceRecoveryState.PENDING
                    phase == ReaderM4RestorePhase.ROLLED_BACK ->
                        ReaderM4ResourceRecoveryState.PENDING
                    else -> ReaderM4ResourceRecoveryState.NOT_REQUIRED
                }
            fun recoveryCount(field: String): Int {
                if (!value.has(field)) return 0
                val count = ReaderM4Json.requireInt(value, field)
                if (count !in 0..1_000_000) {
                    throw ReaderM4ValidationException("RESTORE_JOURNAL_RESOURCE_COUNT")
                }
                return count
            }
            val resourceRecoveryTotal = recoveryCount("resourceRecoveryTotal")
            val resourceRecoveryFinalized = recoveryCount("resourceRecoveryFinalized")
            val resourceRecoveryMetadataOnly = recoveryCount("resourceRecoveryMetadataOnly")
            val resourceRecoverySuperseded = recoveryCount("resourceRecoverySuperseded")
            val rollbackResourceEvidence = ReaderM4Json.optionalObject(value, "rollbackResourceEvidence")
                ?.let(ReaderM4RollbackResourceEvidence::parse)
            val rollbackLiveDb = ReaderM4Json.optionalObject(value, "rollbackLiveDb")
                ?.let(ReaderM4LiveDatabaseProof::parse)
            if (rollbackResourceEvidence != null &&
                (phase != ReaderM4RestorePhase.ROLLED_BACK || rollbackKind != ReaderM4RollbackKind.PHYSICAL)) {
                throw ReaderM4ValidationException("RESTORE_JOURNAL_ROLLBACK_EVIDENCE")
            }
            val completedRecovery = resourceRecoveryFinalized +
                resourceRecoveryMetadataOnly + resourceRecoverySuperseded
            val effectiveRecoveryTotal = if (value.has("resourceRecoveryTotal")) {
                resourceRecoveryTotal
            } else {
                maxOf(resourceRecoveryTotal, completedRecovery)
            }
            if (completedRecovery > effectiveRecoveryTotal) {
                throw ReaderM4ValidationException("RESTORE_JOURNAL_RESOURCE_COUNT")
            }
            if (phase == ReaderM4RestorePhase.PREPARED) {
                if (commitStatus != null) throw ReaderM4ValidationException("RESTORE_JOURNAL_PREPARED_STATUS")
            } else {
                if (rollbackRequested) throw ReaderM4ValidationException("RESTORE_JOURNAL_TERMINAL_ROLLBACK_INTENT")
                if (phase == ReaderM4RestorePhase.COMMITTED) {
                    if (commitStatus == null || commitStatus == ReaderM4ParentStatus.MISSING) {
                        throw ReaderM4ValidationException("RESTORE_JOURNAL_COMMITTED_STATUS")
                    }
                } else if (commitStatus != null) {
                    throw ReaderM4ValidationException("RESTORE_JOURNAL_ROLLED_BACK_STATUS")
                }
            }
            if (phase == ReaderM4RestorePhase.FAILED) {
                if (failureCode == null) {
                    throw ReaderM4ValidationException("RESTORE_JOURNAL_FAILURE_CODE")
                }
                if (resourceRecoveryState != ReaderM4ResourceRecoveryState.NOT_REQUIRED ||
                    effectiveRecoveryTotal != 0 || resourceRecoveryFinalized != 0 ||
                    resourceRecoveryMetadataOnly != 0 || resourceRecoverySuperseded != 0) {
                    throw ReaderM4ValidationException("RESTORE_JOURNAL_FAILED_RECOVERY")
                }
            } else if (failureCode != null) {
                throw ReaderM4ValidationException("RESTORE_JOURNAL_FAILURE_PHASE")
            }
            return ReaderM4RestoreJournal(
                operationId = operationId,
                packageSha256 = packageSha256,
                rollbackBackupId = rollbackBackupId.orEmpty(),
                rollbackBackupSha256 = rollbackBackupSha256,
                rollbackMetadataSha256 = rollbackMetadataSha256,
                phase = phase,
                createdAtUnixMillis = createdAtUnixMillis,
                rollbackRequested = rollbackRequested,
                commitStatus = commitStatus,
                rollbackKind = rollbackKind,
                sourceOperationId = sourceOperationId,
                sourcePackageSha256 = sourcePackageSha256,
                resourceRecoveryState = resourceRecoveryState,
                resourceRecoveryTotal = effectiveRecoveryTotal,
                resourceRecoveryFinalized = resourceRecoveryFinalized,
                resourceRecoveryMetadataOnly = resourceRecoveryMetadataOnly,
                resourceRecoverySuperseded = resourceRecoverySuperseded,
                rollbackResourceEvidence = rollbackResourceEvidence,
                rollbackLiveDb = rollbackLiveDb,
                failureCode = failureCode,
            )
        }
    }
}

internal data class ReaderM4RestoreReceipt(
    val operationId: String,
    val packageSha256: String,
    val phase: ReaderM4RestorePhase,
    val commitStatus: ReaderM4ParentStatus?,
    val rollbackBackupId: String,
    val rollbackBackupSha256: String,
    val resumed: Boolean,
    val reconciledAfterLostTerminal: Boolean = false,
    val failureCode: String? = null,
    val rollbackKind: ReaderM4RollbackKind = ReaderM4RollbackKind.PHYSICAL,
    val sourceOperationId: String? = null,
    val sourcePackageSha256: String? = null,
    val resourceRecoveryState: ReaderM4ResourceRecoveryState = ReaderM4ResourceRecoveryState.NOT_REQUIRED,
    val resourceRecoveryTotal: Int = 0,
    val resourceRecoveryFinalized: Int = 0,
    val resourceRecoveryMetadataOnly: Int = 0,
    val resourceRecoverySuperseded: Int = 0,
) {
    val resourcesMayProceed: Boolean
        get() = phase == ReaderM4RestorePhase.COMMITTED &&
            commitStatus == ReaderM4ParentStatus.COMMITTED_CURRENT &&
            failureCode == null
    val rollbackResourcesPending: Boolean
        get() = phase == ReaderM4RestorePhase.ROLLED_BACK &&
            rollbackKind == ReaderM4RollbackKind.PORTABLE &&
            resourceRecoveryState == ReaderM4ResourceRecoveryState.PENDING
    val rollbackResourcesIncomplete: Boolean
        get() = phase == ReaderM4RestorePhase.ROLLED_BACK &&
            rollbackKind == ReaderM4RollbackKind.PORTABLE &&
            resourceRecoveryState == ReaderM4ResourceRecoveryState.METADATA_ONLY
    val rollbackResourcesSuperseded: Boolean
        get() = phase == ReaderM4RestorePhase.ROLLED_BACK &&
            rollbackKind == ReaderM4RollbackKind.PORTABLE &&
            resourceRecoveryState == ReaderM4ResourceRecoveryState.SUPERSEDED

    companion object {
        fun from(
            journal: ReaderM4RestoreJournal,
            resumed: Boolean,
            reconciledAfterLostTerminal: Boolean = false,
            failureCode: String? = null,
        ) = ReaderM4RestoreReceipt(
            operationId = journal.operationId,
            packageSha256 = journal.packageSha256,
            phase = journal.phase,
            commitStatus = journal.commitStatus,
            rollbackBackupId = journal.rollbackBackupId,
            rollbackBackupSha256 = journal.rollbackBackupSha256,
            resumed = resumed,
            reconciledAfterLostTerminal = reconciledAfterLostTerminal,
            failureCode = failureCode ?: journal.failureCode,
            rollbackKind = journal.rollbackKind,
            sourceOperationId = journal.sourceOperationId,
            sourcePackageSha256 = journal.sourcePackageSha256,
            resourceRecoveryState = journal.resourceRecoveryState,
            resourceRecoveryTotal = journal.resourceRecoveryTotal,
            resourceRecoveryFinalized = journal.resourceRecoveryFinalized,
            resourceRecoveryMetadataOnly = journal.resourceRecoveryMetadataOnly,
            resourceRecoverySuperseded = journal.resourceRecoverySuperseded,
        )
    }
}

internal data class ReaderM4ResourceBinding(
    val parentOperationId: String,
    val packageSha256: String,
    val bundleSha256: String,
    val childOperationId: String,
    val bookId: String,
    val originalSha256: String,
    val originalBytes: Long,
    val sourceFormat: String,
    val targetBasis: String? = null,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("schemaVersion", 1)
        .put("parentOperationId", parentOperationId)
        .put("packageSha256", packageSha256)
        .put("bundleSha256", bundleSha256)
        .put("childOperationId", childOperationId)
        .put("bookId", bookId)
        .put("originalSha256", originalSha256)
        .put("originalBytes", originalBytes)
        .put("sourceFormat", sourceFormat)
        .apply { targetBasis?.let { put("targetBasis", it) } }

    fun matches(other: ReaderM4ResourceBinding): Boolean =
        parentOperationId == other.parentOperationId &&
            packageSha256 == other.packageSha256 &&
            bundleSha256 == other.bundleSha256 &&
            childOperationId == other.childOperationId &&
            bookId == other.bookId &&
            originalSha256 == other.originalSha256 &&
            originalBytes == other.originalBytes &&
            sourceFormat == other.sourceFormat &&
            (targetBasis == null || other.targetBasis == null || targetBasis == other.targetBasis)

    companion object {
        fun parse(value: JSONObject): ReaderM4ResourceBinding {
            ReaderM4Json.requireOnly(value, setOf(
                "schemaVersion", "parentOperationId", "packageSha256", "bundleSha256",
                "childOperationId", "bookId", "originalSha256", "originalBytes", "sourceFormat",
            ), setOf("targetBasis"))
            if (ReaderM4Json.requireInt(value, "schemaVersion") != 1) {
                throw ReaderM4ValidationException("RESOURCE_BINDING_SCHEMA")
            }
            val targetBasis = ReaderM4Json.optionalString(value, "targetBasis", 64, 64)
            if (targetBasis != null && !READER_M4_HASH.matches(targetBasis)) {
                throw ReaderM4ValidationException("RESOURCE_BINDING_BASIS")
            }
            val sourceFormat = ReaderM4Json.requireString(value, "sourceFormat", 1, 16)
            if (sourceFormat !in READER_M4_SOURCE_FORMATS) {
                throw ReaderM4ValidationException("RESOURCE_BINDING_FORMAT")
            }
            return ReaderM4ResourceBinding(
                parentOperationId = ReaderM4Json.requireString(value, "parentOperationId", 1, 100),
                packageSha256 = ReaderM4Json.requireHash(value, "packageSha256"),
                bundleSha256 = ReaderM4Json.requireHash(value, "bundleSha256"),
                childOperationId = ReaderM4Json.requireString(value, "childOperationId", 1, 200),
                bookId = ReaderM4Json.requireString(value, "bookId", 1, 8192),
                originalSha256 = ReaderM4Json.requireHash(value, "originalSha256"),
                originalBytes = ReaderM4Json.requireLong(value, "originalBytes", 1, READER_M4_MAX_ORIGINAL_BYTES.toLong()),
                sourceFormat = sourceFormat,
                targetBasis = targetBasis,
            )
        }
    }
}

internal data class ReaderM4OriginalExpectation(
    val original: ReaderM4OriginalDescriptor,
    val basis: String,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("schemaVersion", 1)
        .put("original", ReaderM4Json.originalJson(original))
        .put("basis", basis)

    companion object {
        fun parse(value: JSONObject): ReaderM4OriginalExpectation {
            ReaderM4Json.requireOnly(value, setOf("schemaVersion", "original", "basis"))
            if (ReaderM4Json.requireInt(value, "schemaVersion") != 1) {
                throw ReaderM4ValidationException("RESOURCE_EXPECTATION_SCHEMA")
            }
            val basis = ReaderM4Json.requireString(value, "basis", 64, 64)
            if (!READER_M4_HASH.matches(basis)) throw ReaderM4ValidationException("RESOURCE_EXPECTATION_BASIS")
            return ReaderM4OriginalExpectation(
                original = ReaderM4Json.parseOriginal(ReaderM4Json.requireObject(value, "original")),
                basis = basis,
            )
        }
    }
}

internal enum class ReaderM4ResourcePhase(val wire: String) {
    MISSING("missing"),
    PERSISTED("persisted"),
    FINALIZED("finalized"),
    ROLLED_BACK("rolledBack");

    companion object {
        fun parse(value: String): ReaderM4ResourcePhase =
            entries.firstOrNull { it.wire == value } ?: throw ReaderM4ValidationException("RESOURCE_STATUS_PHASE")
    }
}

internal data class ReaderM4ResourceStatus(
    val binding: ReaderM4ResourceBinding,
    val phase: ReaderM4ResourcePhase,
    val parentStatus: String,
    val rollbackToken: JSONObject?,
    val originalExpectation: ReaderM4OriginalExpectation?,
) {
    companion object {
        fun parse(value: JSONObject): ReaderM4ResourceStatus {
            ReaderM4Json.requireOnly(value, setOf("binding", "status", "parentStatus"),
                setOf("book", "rollbackToken", "originalExpectation"))
            val binding = ReaderM4ResourceBinding.parse(ReaderM4Json.requireObject(value, "binding"))
            val token = ReaderM4Json.optionalObject(value, "rollbackToken")
                ?.let { ReaderM4Json.parseRollbackToken(it, binding) }
            val expectation = ReaderM4Json.optionalObject(value, "originalExpectation")
                ?.let(ReaderM4OriginalExpectation::parse)
            ReaderM4Json.optionalObject(value, "book")?.let {
                ReaderM4Json.requireOnly(it, setOf("bookId", "title", "author"))
                ReaderM4Json.requireString(it, "bookId", 0, 8192)
                ReaderM4Json.requireString(it, "title", 0, 1024 * 1024)
                ReaderM4Json.requireString(it, "author", 0, 1024 * 1024)
            }
            return ReaderM4ResourceStatus(
                binding = binding,
                phase = ReaderM4ResourcePhase.parse(ReaderM4Json.requireString(value, "status", 1, 32)),
                parentStatus = ReaderM4Json.requireString(value, "parentStatus", 1, 32),
                rollbackToken = token,
                originalExpectation = expectation,
            )
        }
    }
}

internal enum class ReaderM4ResourceOutcome(val wire: String) {
    FINALIZED("finalized"),
    METADATA_ONLY("metadataOnly"),
    HISTORICAL("historical");

    companion object {
        fun parse(value: String): ReaderM4ResourceOutcome =
            entries.firstOrNull { it.wire == value }
                ?: throw ReaderM4ValidationException("RESOURCE_RECOVERY_OUTCOME")
    }
}

internal data class ReaderM4ResourceReceipt(
    val binding: ReaderM4ResourceBinding?,
    val outcome: ReaderM4ResourceOutcome,
    val finalPhase: ReaderM4ResourcePhase?,
    val bookId: String? = null,
)

internal data class ReaderM4ShareCopy(
    val file: File,
    val directory: File,
    val mimeType: String,
)

internal object ReaderM4Files {
    fun readBounded(file: File, maximum: Int): ByteArray {
        if (!file.isFile) throw ReaderM4ValidationException("FILE_REQUIRED")
        if (file.length() !in 1..maximum.toLong()) throw ReaderM4ValidationException("FILE_BOUNDS")
        val buffer = ByteArray(maximum + 1)
        var count = 0
        FileInputStream(file).use { input ->
            while (count < buffer.size) {
                val read = input.read(buffer, count, buffer.size - count)
                if (read < 0) break
                if (read == 0) throw ReaderM4ValidationException("FILE_READ_STALLED")
                count += read
            }
        }
        if (count !in 1..maximum) throw ReaderM4ValidationException("FILE_BOUNDS")
        return buffer.copyOf(count)
    }

    fun atomicWrite(target: File, bytes: ByteArray, maximum: Int) {
        if (bytes.isEmpty() || bytes.size > maximum) throw ReaderM4ValidationException("FILE_WRITE_BOUNDS")
        val parent = target.parentFile ?: throw ReaderM4ValidationException("FILE_PARENT")
        check(parent.mkdirs() || parent.isDirectory) { "FILE_DIRECTORY" }
        requireInside(target, parent)
        val temporary = File(parent, ".${target.name}.${UUID.randomUUID()}.tmp")
        try {
            FileOutputStream(temporary).use { output ->
                output.write(bytes)
                output.fd.sync()
            }
            check(temporary.renameTo(target)) { "FILE_RENAME" }
            syncM4Directory(parent)
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    fun requireInside(file: File, root: File) {
        val actual = file.canonicalFile
        val base = root.canonicalFile
        if (actual != base && !actual.path.startsWith(base.path + File.separator)) {
            throw ReaderM4ValidationException("FILE_OUTSIDE_ROOT")
        }
    }

    fun sha256File(file: File): String {
        if (!file.isFile) throw ReaderM4ValidationException("FILE_REQUIRED")
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                if (read == 0) throw ReaderM4ValidationException("FILE_READ_STALLED")
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
    }

    fun deleteTree(file: File) {
        if (!file.exists()) return
        if (file.isDirectory) file.listFiles().orEmpty().forEach(::deleteTree)
        file.delete()
    }

    internal fun syncM4Directory(directory: File) {
        val androidRuntime = System.getProperty("java.runtime.name") == "Android Runtime" ||
            System.getProperty("java.vm.name") == "Dalvik"
        if (androidRuntime) syncDirectory(directory)
    }
}

private fun syncDirectory(directory: File) {
    val descriptor = Os.open(directory.absolutePath, OsConstants.O_RDONLY or OsConstants.O_CLOEXEC, 0)
    try {
        check(OsConstants.S_ISDIR(Os.fstat(descriptor).st_mode)) { "JOURNAL_DIRECTORY_REQUIRED" }
        Os.fsync(descriptor)
    } finally {
        Os.close(descriptor)
    }
}

internal class ReaderM4RestoreJournalStore(journalDirectory: File) {
    val directory: File = journalDirectory.canonicalFile
    private val journalFile = File(directory, "restore-journal.json")
    private val resourceRecoveryFile = File(directory, "resource-recovery.json")

    init {
        check(directory.mkdirs() || directory.isDirectory) { "RESTORE_JOURNAL_DIRECTORY" }
        ReaderM4Files.requireInside(journalFile, directory)
    }

    @Synchronized
    fun read(): ReaderM4RestoreJournal? {
        if (!journalFile.exists()) return null
        val bytes = ReaderM4Files.readBounded(journalFile, READER_M4_MAX_JOURNAL_BYTES)
        return ReaderM4RestoreJournal.parse(ReaderM4Json.decodeUtf8(bytes))
    }

    @Synchronized
    fun write(journal: ReaderM4RestoreJournal) {
        ReaderM4Files.atomicWrite(journalFile, journal.toJson().toString().toByteArray(Charsets.UTF_8),
            READER_M4_MAX_JOURNAL_BYTES)
        val observed = read() ?: throw ReaderM4ValidationException("RESTORE_JOURNAL_PUBLICATION")
        if (observed != journal) throw ReaderM4ValidationException("RESTORE_JOURNAL_PUBLICATION")
    }

    @Synchronized
    fun clearTerminal(): Boolean {
        val current = read() ?: return false
        if (current.phase == ReaderM4RestorePhase.PREPARED) {
            throw ReaderM4JournalConflictException("RESTORE_JOURNAL_PREPARED")
        }
        if (current.resourceRecoveryState == ReaderM4ResourceRecoveryState.PENDING) {
            throw ReaderM4JournalConflictException("RESTORE_JOURNAL_RESOURCES_PENDING")
        }
        check(journalFile.delete()) { "RESTORE_JOURNAL_DELETE" }
        if (resourceRecoveryFile.exists()) check(resourceRecoveryFile.delete()) { "RESOURCE_RECOVERY_DELETE" }
        ReaderM4Files.syncM4Directory(directory)
        return true
    }
}

internal object ReaderM4ShareNames {
    private val invalid = Regex("[\\\\/:*?\"<>|\\u0000-\\u001F\\u007F]")

    fun normalizedExtension(extension: String): String {
        val normalized = extension.trim().lowercase().removePrefix(".")
        if (normalized !in READER_M4_SHARE_EXTENSIONS) {
            throw ReaderM4ValidationException("SHARE_EXTENSION")
        }
        return normalized
    }

    fun safeName(displayName: String, extension: String): String {
        val ext = normalizedExtension(extension)
        val base = displayName.replace('\\', '/').substringAfterLast('/')
            .replace(invalid, "_")
            .trim()
            .trimStart('.')
            .ifBlank { "shared" }
        val lower = base.lowercase()
        val withoutExtension = if (lower.endsWith(".$ext")) base.dropLast(ext.length + 1) else {
            val dot = base.lastIndexOf('.')
            if (dot > 0 && base.substring(dot + 1).matches(Regex("[A-Za-z0-9]{1,8}"))) base.substring(0, dot) else base
        }
        val stem = withoutExtension.trim().trimStart('.').ifBlank { "shared" }
        val bounded = takeCodePoints(stem, 80).ifBlank { "shared" }
        val name = "$bounded.$ext"
        if (name == "." || name == ".." || !safeFileName(name)) {
            throw ReaderM4ValidationException("SHARE_NAME")
        }
        return name
    }

    fun safeFileName(name: String): Boolean =
        name.isNotEmpty() && name != "." && name != ".." && name.trim() == name &&
            !name.contains('/') && !name.contains('\\') && name.none { it.isISOControl() }

    fun mimeType(extension: String): String = when (extension) {
        "txt" -> "text/plain"
        "epub" -> "application/epub+zip"
        "mobi" -> "application/x-mobipocket-ebook"
        "azw" -> "application/vnd.amazon.ebook"
        "html" -> "text/html"
        "md" -> "text/markdown"
        "json" -> "application/json"
        else -> throw ReaderM4ValidationException("SHARE_EXTENSION")
    }

    private fun takeCodePoints(value: String, maximumBytes: Int): String {
        if (value.toByteArray(Charsets.UTF_8).size <= maximumBytes) return value
        var end = 0
        var bytes = 0
        while (end < value.length) {
            val codePoint = value.codePointAt(end)
            val width = if (codePoint <= 0x7f) 1 else if (codePoint <= 0x7ff) 2 else if (codePoint <= 0xffff) 3 else 4
            if (bytes + width > maximumBytes) break
            bytes += width
            end += Character.charCount(codePoint)
        }
        return value.substring(0, end)
    }
}
