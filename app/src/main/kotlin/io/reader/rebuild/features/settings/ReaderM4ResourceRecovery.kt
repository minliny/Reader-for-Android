package io.reader.rebuild.features.settings

import org.json.JSONObject
import java.io.File

internal data class ReaderM4ResourceRecoverySnapshot(
    val state: ReaderM4ResourceRecoveryState,
    val total: Int,
    val finalized: Int,
    val metadataOnly: Int,
    val superseded: Int,
    val failed: Int = 0,
)

internal class ReaderM4ResourceRecoveryStore(journalDirectory: File) {
    private val directory = journalDirectory.canonicalFile
    private val file = File(directory, "resource-recovery.json")

    init {
        check(directory.mkdirs() || directory.isDirectory) { "RESOURCE_RECOVERY_DIRECTORY" }
        ReaderM4Files.requireInside(file, directory)
    }

    @Synchronized
    fun record(
        journal: ReaderM4RestoreJournal,
        bookId: String?,
        outcome: ReaderM4ResourceOutcome,
    ): ReaderM4ResourceRecoverySnapshot {
        val key = bookId ?: throw ReaderM4ValidationException("RESOURCE_RECOVERY_BOOK")
        val current = read()
        val matching = current?.takeIf {
            it.operationId == journal.operationId && it.packageSha256 == journal.packageSha256
        }
        val items = matching?.items?.toMutableMap() ?: mutableMapOf()
        items[key] = outcome.wire
        val total = maxOf(
            journal.resourceRecoveryTotal,
            items.size,
            matching?.total ?: 0,
        )
        val snapshot = snapshot(total, items, journal)
        write(Record(journal.operationId, journal.packageSha256, total, items))
        return snapshot
    }

    @Synchronized
    fun recordFailure(
        journal: ReaderM4RestoreJournal,
        bookId: String,
        failureCode: String,
    ): ReaderM4ResourceRecoverySnapshot {
        if (bookId.isBlank() || bookId.length > 8192) {
            throw ReaderM4ValidationException("RESOURCE_RECOVERY_BOOK")
        }
        val code = failureCode.trim().take(96)
        if (code.isEmpty() || code.any { it.isISOControl() || it == ':' }) {
            throw ReaderM4ValidationException("RESOURCE_RECOVERY_FAILURE")
        }
        val current = read()
        val matching = current?.takeIf {
            it.operationId == journal.operationId && it.packageSha256 == journal.packageSha256
        }
        val items = matching?.items?.toMutableMap() ?: mutableMapOf()
        items[bookId] = "$FAILED_PREFIX$code"
        val total = maxOf(journal.resourceRecoveryTotal, items.size, matching?.total ?: 0)
        val snapshot = snapshot(total, items, journal)
        write(Record(journal.operationId, journal.packageSha256, total, items))
        return snapshot
    }

    @Synchronized
    fun reconcile(journal: ReaderM4RestoreJournal): ReaderM4ResourceRecoverySnapshot? {
        val current = read() ?: return null
        if (current.operationId != journal.operationId || current.packageSha256 != journal.packageSha256) {
            return null
        }
        val total = maxOf(journal.resourceRecoveryTotal, current.total, current.items.size)
        return snapshot(total, current.items, journal)
    }

    private fun snapshot(
        total: Int,
        items: Map<String, String>,
        previous: ReaderM4RestoreJournal? = null,
    ): ReaderM4ResourceRecoverySnapshot {
        val outcomes = items.values.filterNot { it.startsWith(FAILED_PREFIX) }
            .map { ReaderM4ResourceOutcome.parse(it) }
        val failed = items.values.count { it.startsWith(FAILED_PREFIX) }
        val finalized = maxOf(previous?.resourceRecoveryFinalized ?: 0,
            outcomes.count { it == ReaderM4ResourceOutcome.FINALIZED })
        val metadataOnly = maxOf(previous?.resourceRecoveryMetadataOnly ?: 0,
            outcomes.count { it == ReaderM4ResourceOutcome.METADATA_ONLY })
        val superseded = maxOf(previous?.resourceRecoverySuperseded ?: 0,
            outcomes.count { it == ReaderM4ResourceOutcome.HISTORICAL })
        val terminal = maxOf(items.size, finalized + metadataOnly + superseded)
        val state = when {
            failed > 0 || total <= 0 || terminal < total -> ReaderM4ResourceRecoveryState.PENDING
            superseded > 0 -> ReaderM4ResourceRecoveryState.SUPERSEDED
            metadataOnly > 0 -> ReaderM4ResourceRecoveryState.METADATA_ONLY
            else -> ReaderM4ResourceRecoveryState.COMPLETE
        }
        return ReaderM4ResourceRecoverySnapshot(state, total, finalized, metadataOnly, superseded, failed)
    }

    private fun read(): Record? {
        if (!file.exists()) return null
        val value = ReaderM4Json.parseObject(
            ReaderM4Json.decodeUtf8(ReaderM4Files.readBounded(file, READER_M4_MAX_RESOURCE_RECOVERY_BYTES)),
            "RESOURCE_RECOVERY_JSON",
        )
        ReaderM4Json.requireOnly(value, setOf("schemaVersion", "operationId", "packageSha256", "total", "items"))
        if (ReaderM4Json.requireInt(value, "schemaVersion") != 1) {
            throw ReaderM4ValidationException("RESOURCE_RECOVERY_SCHEMA")
        }
        val operationId = ReaderM4Json.requireString(value, "operationId", 1, 100)
        if (!READER_M4_QUARANTINED_OPERATION.matches(operationId) &&
            !READER_M4_ROLLBACK_OPERATION.matches(operationId)) {
            throw ReaderM4ValidationException("RESOURCE_RECOVERY_OPERATION")
        }
        val total = ReaderM4Json.requireInt(value, "total")
        if (total !in 0..1_000_000) throw ReaderM4ValidationException("RESOURCE_RECOVERY_TOTAL")
        val rawItems = ReaderM4Json.requireObject(value, "items")
        val items = rawItems.keys().asSequence().associateWith { key ->
            val outcome = ReaderM4Json.requireString(rawItems, key, 1, 128)
            if (!outcome.startsWith(FAILED_PREFIX)) {
                ReaderM4ResourceOutcome.parse(outcome).wire
            } else {
                val code = outcome.removePrefix(FAILED_PREFIX)
                if (code.isBlank() || code.length > 96 || code.any { it.isISOControl() || it == ':' }) {
                    throw ReaderM4ValidationException("RESOURCE_RECOVERY_FAILURE")
                }
                outcome
            }
        }
        if (items.size > 1_000_000) throw ReaderM4ValidationException("RESOURCE_RECOVERY_ITEMS")
        return Record(operationId, ReaderM4Json.requireHash(value, "packageSha256"), total, items)
    }

    private fun write(value: Record) {
        val items = JSONObject()
        value.items.toSortedMap().forEach { (key, outcome) -> items.put(key, outcome) }
        val bytes = JSONObject()
            .put("schemaVersion", 1)
            .put("operationId", value.operationId)
            .put("packageSha256", value.packageSha256)
            .put("total", value.total)
            .put("items", items)
            .toString()
            .toByteArray(Charsets.UTF_8)
        ReaderM4Files.atomicWrite(file, bytes, READER_M4_MAX_RESOURCE_RECOVERY_BYTES)
    }

    private data class Record(
        val operationId: String,
        val packageSha256: String,
        val total: Int,
        val items: Map<String, String>,
    )

    private companion object {
        const val FAILED_PREFIX = "failed:"
    }
}

internal data class ReaderM4RollbackResourceEvidence(
    val revokedResourceGrants: Long,
    val evidenceRequiringValidation: Long,
) {
    init {
        if (revokedResourceGrants < 0 || evidenceRequiringValidation < 0) {
            throw ReaderM4ValidationException("ROLLBACK_RESOURCE_EVIDENCE")
        }
    }

    val requiresValidation: Boolean
        get() = revokedResourceGrants > 0 || evidenceRequiringValidation > 0

    fun toJson(): JSONObject = JSONObject()
        .put("revokedResourceGrants", revokedResourceGrants)
        .put("evidenceRequiringValidation", evidenceRequiringValidation)

    companion object {
        fun parse(value: JSONObject): ReaderM4RollbackResourceEvidence {
            ReaderM4Json.requireOnly(
                value,
                setOf("revokedResourceGrants", "evidenceRequiringValidation"),
            )
            return ReaderM4RollbackResourceEvidence(
                ReaderM4Json.requireLong(value, "revokedResourceGrants", 0, Long.MAX_VALUE),
                ReaderM4Json.requireLong(value, "evidenceRequiringValidation", 0, Long.MAX_VALUE),
            )
        }
    }
}
