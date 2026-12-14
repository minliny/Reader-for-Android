// GENERATED FILE — DO NOT EDIT.
// Generator: scripts/generate-protocol-bindings.mjs
// Inputs and SHA-256 fingerprints:
//   protocol/reader-command.schema.json  359671c6a466fbb427cf2a9c7727bd429aba31a57f5e5eeb7fff959c539765a7
//   protocol/reader-event.schema.json  71f92173f23d32147e7e8a7a3df5479dc1e81bfd223683d5cad6392e4861623f
//   protocol/reader-runtime-config.schema.json  25a1d92ed101ee6710c23577a4e560f3e2af07f0edf811600d95d7ef538c5239
//   protocol/reader-m2-bindings.schema.json  c0b186444af2c1e8facaa385f27393d66e6a573be1d1399ba86831be93b339aa
//   protocol/reader-m2-host.schema.json  f74615cd4fa59a1d5b284f36cc958fa05c55432e9d9d773a1540c2114de4ea98
//   protocol/reader-m2-sources.schema.json  9c18d4b3f6f9d69fa1bfbc2652afca6d247b1f4660dce8a9afc766d041786e60
//   protocol/reader-m2-source-receipts.schema.json  ec7eb3696e653992272bd7cbf8117fa525704a73ec384e2183dbec716aa786cc
//   protocol/reader-m2-search.schema.json  05504c32457fe81ce8f5ce9f387d5e83352b8be67451c44601cfe3545e5d9972
//   protocol/reader-m2-download.schema.json  ad1dcd655280eff33ad53c099fa5a8d4a670e76306f0472243465408cf108554
//   protocol/reader-m2-reading.schema.json  fbb56ca5ca79008b89175303053b185366a23aa0f25cd58b4c8f9374418b554d
//   protocol/reader-m3-bindings.schema.json  57bab07360efa8c8d4b8034ac250d50e3da30058256c7c83d6c926a270ee5bc0
//   protocol/reader-m3-manga.schema.json  6b4f2724126b1beddd69192908ee690aca37f2b9775d2297c98fcabb49d115a7
//   protocol/reader-m3-speech.schema.json  2b4f58a59c1329782fa90bd271217d2187a292171577cc9cb89cac1dbc54fed4
//   protocol/reader-m3-reading-entry.schema.json  cb9f04605baf3975d109703c32da3e955aed6957d0f481757645be7a1691641e
//   protocol/reader-m4-bindings.schema.json  bb78c962b91c0a02fae8ceef042595650c739f6fc96a0f57cffedfb3b8a5c60f
// Package: com.reader.core.protocol (new namespace; no conflict with the
// hand-written com.reader.core JNI wrapper).
@file:OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
package com.reader.core.protocol

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Required
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

public object ReaderM4 {
    public val libraryPackageExport: ReaderRPC<M4LibraryPackageExportParams, M4LibraryPackageExportData> = ReaderRPC(
        ReaderCommandMethod.LIBRARY_PACKAGE_EXPORT, M4LibraryPackageExportParams.serializer(), M4LibraryPackageExportData.serializer(),
    )
    public val libraryPackageInspect: ReaderRPC<M4LibraryPackageInspectParams, M4LibraryPackageInspectData> = ReaderRPC(
        ReaderCommandMethod.LIBRARY_PACKAGE_INSPECT, M4LibraryPackageInspectParams.serializer(), M4LibraryPackageInspectData.serializer(),
    )
    public val libraryPackageRestoreApply: ReaderRPC<M4LibraryPackageRestoreApplyParams, M4LibraryPackageRestoreApplyData> = ReaderRPC(
        ReaderCommandMethod.LIBRARY_PACKAGE_RESTORE_APPLY, M4LibraryPackageRestoreApplyParams.serializer(), M4LibraryPackageRestoreApplyData.serializer(),
    )
    public val libraryPackageRestoreStatus: ReaderRPC<M4LibraryPackageRestoreStatusParams, M4LibraryPackageRestoreStatusData> = ReaderRPC(
        ReaderCommandMethod.LIBRARY_PACKAGE_RESTORE_STATUS, M4LibraryPackageRestoreStatusParams.serializer(), M4LibraryPackageRestoreStatusData.serializer(),
    )
    public val libraryResourceRestoreStatus: ReaderRPC<M4LibraryResourceRestoreStatusParams, M4LibraryResourceRestoreData> = ReaderRPC(
        ReaderCommandMethod.LIBRARY_RESOURCE_RESTORE_STATUS, M4LibraryResourceRestoreStatusParams.serializer(), M4LibraryResourceRestoreData.serializer(),
    )
    public val libraryResourceRestorePersist: ReaderRPC<M4LibraryResourceRestorePersistParams, M4LibraryResourceRestoreData> = ReaderRPC(
        ReaderCommandMethod.LIBRARY_RESOURCE_RESTORE_PERSIST, M4LibraryResourceRestorePersistParams.serializer(), M4LibraryResourceRestoreData.serializer(),
    )
    public val runtimeStorageBackupCreate: ReaderRPC<M4RuntimeStorageBackupCreateParams, M4RuntimeStorageBackupCreateData> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_STORAGE_BACKUP_CREATE, M4RuntimeStorageBackupCreateParams.serializer(), M4RuntimeStorageBackupCreateData.serializer(),
    )
    public val runtimeStorageBackupRestore: ReaderRPC<M4RuntimeStorageBackupRestoreParams, M4RuntimeStorageBackupRestoreData> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_STORAGE_BACKUP_RESTORE, M4RuntimeStorageBackupRestoreParams.serializer(), M4RuntimeStorageBackupRestoreData.serializer(),
    )
    public val runtimeStorageBackupRestoreStatus: ReaderRPC<M4RuntimeStorageBackupRestoreStatusParams, M4RuntimeStorageBackupRestoreStatusData> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_STORAGE_BACKUP_RESTORE_STATUS, M4RuntimeStorageBackupRestoreStatusParams.serializer(), M4RuntimeStorageBackupRestoreStatusData.serializer(),
    )
}

@Serializable
public data class M4LibraryPackageExportParams(
    public val password: String,
)

@Serializable
public data class M4LibraryPackageExportData(
    public val format: String,
    public val version: Long,
    public val content: String,
    public val packageSha256: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val businessSha256: String? = null,
    public val byteLength: Long,
)

@Serializable
public data class M4LibraryPackageInspectParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val includeLocalOriginals: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val includeSourceLibraryId: Boolean? = null,
    public val content: String,
    public val password: String,
)

@Serializable
public data class M4LibraryPackageInspectData(
    public val format: String,
    public val version: Long,
    public val packageSha256: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val businessSha256: String? = null,
    public val byteLength: Long,
    public val createdAtUnixMillis: Long,
    public val scope: String,
    public val resourcesIncluded: Boolean,
    public val counts: M4LibraryPackageInspectCounts,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val localOriginals: List<JsonElement>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceLibraryId: String? = null,
)

@Serializable
public data class M4LibraryPackageInspectCounts(
    public val books: Long,
    public val shelfEntries: Long,
    public val progressEntries: Long,
    public val historyEntries: Long,
    public val bookmarks: Long,
    public val highlights: Long,
    public val groups: Long,
    public val readRecords: Long,
    public val sources: Long,
    public val configurationEntries: Long,
)

@Serializable
public data class M4LibraryPackageRestoreApplyParams(
    public val operationId: String,
    public val packageSha256: String,
    public val password: String,
    public val content: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val quarantineRestoredRules: Boolean? = null,
)

@Serializable
public data class M4LibraryPackageRestoreApplyData(
    public val operationId: String,
    public val packageSha256: String,
    public val status: M4LibraryPackageRestoreApplyDataStatus,
)

/** Wire values of M4LibraryPackageRestoreApplyDataStatus. */
@Serializable
public enum class M4LibraryPackageRestoreApplyDataStatus(public val wireValue: String) {
    @SerialName("committedCurrent") COMMITTED_CURRENT("committedCurrent"),
    @SerialName("committedHistorical") COMMITTED_HISTORICAL("committedHistorical"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4LibraryPackageRestoreApplyDataStatus> =
            values().associateBy(M4LibraryPackageRestoreApplyDataStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4LibraryPackageRestoreApplyDataStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M4LibraryPackageRestoreStatusParams(
    public val operationId: String,
    public val packageSha256: String,
)

@Serializable
public data class M4LibraryPackageRestoreStatusData(
    public val operationId: String,
    public val packageSha256: String,
    public val status: M4LibraryPackageRestoreStatusDataStatus,
)

/** Wire values of M4LibraryPackageRestoreStatusDataStatus. */
@Serializable
public enum class M4LibraryPackageRestoreStatusDataStatus(public val wireValue: String) {
    @SerialName("missing") MISSING("missing"),
    @SerialName("committedCurrent") COMMITTED_CURRENT("committedCurrent"),
    @SerialName("committedHistorical") COMMITTED_HISTORICAL("committedHistorical"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4LibraryPackageRestoreStatusDataStatus> =
            values().associateBy(M4LibraryPackageRestoreStatusDataStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4LibraryPackageRestoreStatusDataStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M4LibraryResourceRestoreStatusParams(
    public val binding: M4LibraryResourceRestoreBinding,
)

@Serializable
public data class M4LibraryResourceRestoreBinding(
    public val schemaVersion: Long,
    public val parentOperationId: String,
    public val packageSha256: String,
    public val bundleSha256: String,
    public val childOperationId: String,
    public val bookId: String,
    public val originalSha256: String,
    public val originalBytes: Long,
    public val sourceFormat: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetBasis: String? = null,
)

@Serializable
public data class M4LibraryResourceRestoreData(
    public val binding: M4LibraryResourceRestoreBinding,
    public val status: M4LibraryResourceRestoreDataStatus,
    public val parentStatus: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val book: M4LibraryResourceRestoreBook? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val rollbackToken: M4ImportLocalBookRollbackToken? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val originalExpectation: M4LocalBookOriginalExpectationData? = null,
)

/** Wire values of M4LibraryResourceRestoreDataStatus. */
@Serializable
public enum class M4LibraryResourceRestoreDataStatus(public val wireValue: String) {
    @SerialName("missing") MISSING("missing"),
    @SerialName("persisted") PERSISTED("persisted"),
    @SerialName("finalized") FINALIZED("finalized"),
    @SerialName("rolledBack") ROLLED_BACK("rolledBack"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4LibraryResourceRestoreDataStatus> =
            values().associateBy(M4LibraryResourceRestoreDataStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4LibraryResourceRestoreDataStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M4LibraryResourceRestoreBook(
    public val bookId: String,
    public val title: String,
    public val author: String,
)

@Serializable
public data class M4ImportLocalBookRollbackToken(
    @Required
    public val kind: M4ImportLocalBookRollbackTokenKind = M4ImportLocalBookRollbackTokenKind.LOCAL_BOOK,
    public val token: M4ImportRollbackTokenBody,
)

/** Wire values of M4ImportLocalBookRollbackTokenKind. */
@Serializable
public enum class M4ImportLocalBookRollbackTokenKind(public val wireValue: String) {
    @SerialName("localBook") LOCAL_BOOK("localBook"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4ImportLocalBookRollbackTokenKind> =
            values().associateBy(M4ImportLocalBookRollbackTokenKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4ImportLocalBookRollbackTokenKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M4ImportRollbackTokenBody(
    public val transactionId: String,
    public val journal: JsonElement,
)

@Serializable
public data class M4LocalBookOriginalExpectationData(
    public val schemaVersion: Long,
    public val original: M4LocalBookOriginalData,
    public val basis: String,
)

@Serializable
public data class M4LocalBookOriginalData(
    public val schemaVersion: Long,
    public val provenance: String,
    public val bookId: String,
    public val sha256: String,
    public val byteLength: Long,
    public val sourceFormat: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val fileName: String? = null,
)

@Serializable
public data class M4LibraryResourceRestorePersistParams(
    public val binding: M4LibraryResourceRestoreBinding,
    public val parsed: M4ImportLocalBookParseData,
)

@Serializable
public data class M4ImportLocalBookParseData(
    @Required
    public val kind: M4ImportLocalBookParseDataKind = M4ImportLocalBookParseDataKind.LOCAL_BOOK,
    public val preview: M4ImportLocalBookPreview,
)

/** Wire values of M4ImportLocalBookParseDataKind. */
@Serializable
public enum class M4ImportLocalBookParseDataKind(public val wireValue: String) {
    @SerialName("localBook") LOCAL_BOOK("localBook"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4ImportLocalBookParseDataKind> =
            values().associateBy(M4ImportLocalBookParseDataKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4ImportLocalBookParseDataKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M4ImportLocalBookPreview(
    public val input: M4LocalBookParseParams,
    public val summary: M4LocalBookImportData,
    public val contentSha256: String,
)

@Serializable
public data class M4LocalBookParseParams(
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val title: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val author: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val fileName: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val filePath: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val text: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bytesBase64: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val format: String? = null,
)

@Serializable
public data class M4LocalBookImportData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val integrity: M4LocalBookIntegrity? = null,
    public val book: M4LocalBookImportBook,
    public val format: String,
    public val encoding: String,
    public val byteLen: Long,
    public val charLen: Long,
    public val chapterCount: Long,
    public val toc: List<M4BookTocEntryData>,
)

@Serializable
public data class M4LocalBookIntegrity(
    public val schemaVersion: Long,
    public val parserVersion: String,
    public val readability: M4LocalBookIntegrityReadability,
    public val sourceDocumentCount: Long,
    public val warnings: List<String>,
)

/** Wire values of M4LocalBookIntegrityReadability. */
@Serializable
public enum class M4LocalBookIntegrityReadability(public val wireValue: String) {
    @SerialName("complete") COMPLETE("complete"),
    @SerialName("recoverable") RECOVERABLE("recoverable"),
    @SerialName("metadataOnly") METADATA_ONLY("metadataOnly"),
    @SerialName("unreadable") UNREADABLE("unreadable"),
    @SerialName("unverified") UNVERIFIED("unverified"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4LocalBookIntegrityReadability> =
            values().associateBy(M4LocalBookIntegrityReadability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4LocalBookIntegrityReadability? = BY_WIRE[value]
    }
}

@Serializable
public data class M4LocalBookImportBook(
    public val bookId: String,
    public val title: String,
    public val author: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val coverUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val intro: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val kind: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lastChapter: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val variables: Map<String, String>? = null,
)

@Serializable
public data class M4BookTocEntryData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val displayTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contextTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val isVip: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val isPay: Boolean? = null,
    public val index: Long,
    public val title: String,
    public val url: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val level: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val variables: Map<String, String>? = null,
)

@Serializable
public class M4RuntimeStorageBackupCreateParams

@Serializable
public data class M4RuntimeStorageBackupCreateData(
    public val backupId: String,
    public val sha256: String,
    public val format: M4RuntimeStorageBackupCreateDataFormat,
    public val schemaUserVersion: M4RuntimeStorageBackupCreateDataSchemaUserVersion,
    public val bytes: Long,
    public val liveProof: M4RuntimeStorageLiveDatabaseProof,
)

/** Wire values of M4RuntimeStorageBackupCreateDataFormat. */
@Serializable
public enum class M4RuntimeStorageBackupCreateDataFormat(public val wireValue: String) {
    @SerialName("library47") LIBRARY47("library47"),
    @SerialName("library48") LIBRARY48("library48"),
    @SerialName("library49") LIBRARY49("library49"),
    @SerialName("library50") LIBRARY50("library50"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4RuntimeStorageBackupCreateDataFormat> =
            values().associateBy(M4RuntimeStorageBackupCreateDataFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4RuntimeStorageBackupCreateDataFormat? = BY_WIRE[value]
    }
}

@Serializable(with = M4RuntimeStorageBackupCreateDataSchemaUserVersionSerializer::class)
public enum class M4RuntimeStorageBackupCreateDataSchemaUserVersion(public val wireValue: Long) {
    V47(47L),
    V48(48L),
    V49(49L),
    V50(50L),
}

public object M4RuntimeStorageBackupCreateDataSchemaUserVersionSerializer : KSerializer<M4RuntimeStorageBackupCreateDataSchemaUserVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M4RuntimeStorageBackupCreateDataSchemaUserVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M4RuntimeStorageBackupCreateDataSchemaUserVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M4RuntimeStorageBackupCreateDataSchemaUserVersion {
        val wire = decoder.decodeLong()
        return M4RuntimeStorageBackupCreateDataSchemaUserVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M4RuntimeStorageBackupCreateDataSchemaUserVersion value: $wire")
    }
}

@Serializable
public data class M4RuntimeStorageLiveDatabaseProof(
    public val schemaVersion: Long,
    public val databaseIdentity: String,
    public val libraryId: String,
    public val writerInstanceId: String,
    public val writeGeneration: String,
)

@Serializable
public data class M4RuntimeStorageBackupRestoreParams(
    public val operationId: String,
    public val backupId: String,
    public val expectedSha256: String,
    public val expectedLiveProof: M4RuntimeStorageLiveDatabaseProof,
)

@Serializable
public data class M4RuntimeStorageBackupRestoreData(
    public val operationId: String,
    public val backupId: String,
    public val sha256: String,
    public val format: M4RuntimeStorageBackupRestoreDataFormat,
    public val schemaUserVersion: M4RuntimeStorageBackupRestoreDataSchemaUserVersion,
    public val restored: Boolean,
    public val revokedResourceGrants: Long,
    public val resourceEvidenceRequiringValidation: Long,
)

/** Wire values of M4RuntimeStorageBackupRestoreDataFormat. */
@Serializable
public enum class M4RuntimeStorageBackupRestoreDataFormat(public val wireValue: String) {
    @SerialName("library47") LIBRARY47("library47"),
    @SerialName("library48") LIBRARY48("library48"),
    @SerialName("library49") LIBRARY49("library49"),
    @SerialName("library50") LIBRARY50("library50"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4RuntimeStorageBackupRestoreDataFormat> =
            values().associateBy(M4RuntimeStorageBackupRestoreDataFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4RuntimeStorageBackupRestoreDataFormat? = BY_WIRE[value]
    }
}

@Serializable(with = M4RuntimeStorageBackupRestoreDataSchemaUserVersionSerializer::class)
public enum class M4RuntimeStorageBackupRestoreDataSchemaUserVersion(public val wireValue: Long) {
    V47(47L),
    V48(48L),
    V49(49L),
    V50(50L),
}

public object M4RuntimeStorageBackupRestoreDataSchemaUserVersionSerializer : KSerializer<M4RuntimeStorageBackupRestoreDataSchemaUserVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M4RuntimeStorageBackupRestoreDataSchemaUserVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M4RuntimeStorageBackupRestoreDataSchemaUserVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M4RuntimeStorageBackupRestoreDataSchemaUserVersion {
        val wire = decoder.decodeLong()
        return M4RuntimeStorageBackupRestoreDataSchemaUserVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M4RuntimeStorageBackupRestoreDataSchemaUserVersion value: $wire")
    }
}

@Serializable
public data class M4RuntimeStorageBackupRestoreStatusParams(
    public val operationId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedLiveProof: M4RuntimeStorageLiveDatabaseProof? = null,
)

@Serializable
public data class M4RuntimeStorageBackupRestoreStatusData(
    public val operationId: String,
    public val status: M4RuntimeStorageBackupRestoreStatusDataStatus,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val liveProof: M4RuntimeStorageLiveDatabaseProof? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val receipt: M4RuntimeStorageBackupRestoreReceipt? = null,
)

/** Wire values of M4RuntimeStorageBackupRestoreStatusDataStatus. */
@Serializable
public enum class M4RuntimeStorageBackupRestoreStatusDataStatus(public val wireValue: String) {
    @SerialName("current") CURRENT("current"),
    @SerialName("historical") HISTORICAL("historical"),
    @SerialName("notCommitted") NOT_COMMITTED("notCommitted"),
    @SerialName("unknown") UNKNOWN("unknown"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4RuntimeStorageBackupRestoreStatusDataStatus> =
            values().associateBy(M4RuntimeStorageBackupRestoreStatusDataStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4RuntimeStorageBackupRestoreStatusDataStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M4RuntimeStorageBackupRestoreReceipt(
    public val backupId: String,
    public val sha256: String,
    public val format: M4RuntimeStorageBackupRestoreReceiptFormat,
    public val schemaUserVersion: M4RuntimeStorageBackupRestoreReceiptSchemaUserVersion,
    public val revokedResourceGrants: Long,
    public val resourceEvidenceRequiringValidation: Long,
    public val committedLibraryId: String,
    public val committedWriterInstanceId: String,
    public val committedAt: Long,
)

/** Wire values of M4RuntimeStorageBackupRestoreReceiptFormat. */
@Serializable
public enum class M4RuntimeStorageBackupRestoreReceiptFormat(public val wireValue: String) {
    @SerialName("library47") LIBRARY47("library47"),
    @SerialName("library48") LIBRARY48("library48"),
    @SerialName("library49") LIBRARY49("library49"),
    @SerialName("library50") LIBRARY50("library50"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4RuntimeStorageBackupRestoreReceiptFormat> =
            values().associateBy(M4RuntimeStorageBackupRestoreReceiptFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4RuntimeStorageBackupRestoreReceiptFormat? = BY_WIRE[value]
    }
}

@Serializable(with = M4RuntimeStorageBackupRestoreReceiptSchemaUserVersionSerializer::class)
public enum class M4RuntimeStorageBackupRestoreReceiptSchemaUserVersion(public val wireValue: Long) {
    V47(47L),
    V48(48L),
    V49(49L),
    V50(50L),
}

public object M4RuntimeStorageBackupRestoreReceiptSchemaUserVersionSerializer : KSerializer<M4RuntimeStorageBackupRestoreReceiptSchemaUserVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M4RuntimeStorageBackupRestoreReceiptSchemaUserVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M4RuntimeStorageBackupRestoreReceiptSchemaUserVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M4RuntimeStorageBackupRestoreReceiptSchemaUserVersion {
        val wire = decoder.decodeLong()
        return M4RuntimeStorageBackupRestoreReceiptSchemaUserVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M4RuntimeStorageBackupRestoreReceiptSchemaUserVersion value: $wire")
    }
}
