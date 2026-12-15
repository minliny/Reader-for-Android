// GENERATED FILE — DO NOT EDIT.
// Generator: scripts/generate-protocol-bindings.mjs
// Inputs and SHA-256 fingerprints:
//   protocol/reader-command.schema.json  f2a209b664bc3bba1c8888377648088a92c7af9ea4a54942a6b0122c07e0c4e9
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

/** Wire values of M2CacheStorageParamsContentScope. */
@Serializable
public enum class M2CacheStorageParamsContentScope(public val wireValue: String) {
    @SerialName("all") ALL("all"),
    @SerialName("text") TEXT("text"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheStorageParamsContentScope> =
            values().associateBy(M2CacheStorageParamsContentScope::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheStorageParamsContentScope? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CacheStorageData(
    public val totalBytes: Long,
    public val retainedBytes: Long,
    public val automaticBytes: Long,
    public val cleanableBytes: Long,
    public val protectedChapters: List<M2CacheStorageChapter>,
    public val removedChapters: List<M2CacheStorageChapter>,
    public val hasMore: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val cleanupError: String? = null,
    public val removedContentBytes: Long,
    public val completedQueueChapters: List<M2CacheStorageChapter>,
    public val completedQueueHasMore: Boolean,
)

@Serializable
public data class M2CacheStorageCleanupOperationQueryParams(
    public val operationId: String,
)

@Serializable
public data class M2CacheStorageCleanupOperationReceipt(
    public val operationId: String,
    public val sequence: Long,
    public val phase: M2CacheStorageCleanupOperationReceiptPhase,
    public val removedChapters: List<M2CacheStorageChapter>,
    public val remainingChapters: List<M2CacheStorageChapter>,
    public val removedContentBytes: Long,
    public val pendingHostFiles: List<M2CacheStorageCleanupHostFiles>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val cleanupError: String? = null,
)

/** Wire values of M2CacheStorageCleanupOperationReceiptPhase. */
@Serializable
public enum class M2CacheStorageCleanupOperationReceiptPhase(public val wireValue: String) {
    @SerialName("completed") COMPLETED("completed"),
    @SerialName("interrupted") INTERRUPTED("interrupted"),
    @SerialName("settled") SETTLED("settled"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheStorageCleanupOperationReceiptPhase> =
            values().associateBy(M2CacheStorageCleanupOperationReceiptPhase::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheStorageCleanupOperationReceiptPhase? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CacheStorageCleanupHostFiles(
    public val chapter: M2CacheStorageChapter,
    public val fileTokens: List<String>,
)

@Serializable
public data class M2CacheStorageCleanupOperationSettleParams(
    public val operationId: String,
    public val sequence: Long,
    public val acknowledgedHostFiles: List<M2CacheStorageCleanupHostFiles>,
)

@Serializable
public data class M2DirectoryViewOpenParamsV2(
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val collapsedNodeIds: List<String>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val query: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val descending: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterOffsetScalar: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val anchorNodeId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val limit: Long? = null,
    public val sourceId: String,
)

@Serializable
public data class M2DirectoryViewOpenDataV2(
    public val status: M2DirectoryViewOpenDataV2Status,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reason: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val viewId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val navigationRevision: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val visibleTotal: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val nodes: List<M2DirectoryViewNodeV2>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val nextOffset: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val currentVisibleIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val currentAncestorNodeId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val anchorVisibleIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val catalogRevision: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val structureRevision: String? = null,
)

/** Wire values of M2DirectoryViewOpenDataV2Status. */
@Serializable
public enum class M2DirectoryViewOpenDataV2Status(public val wireValue: String) {
    @SerialName("ready") READY("ready"),
    @SerialName("unavailable") UNAVAILABLE("unavailable"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DirectoryViewOpenDataV2Status> =
            values().associateBy(M2DirectoryViewOpenDataV2Status::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DirectoryViewOpenDataV2Status? = BY_WIRE[value]
    }
}

@Serializable
public data class M2DirectoryViewNodeV2(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val displayTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contextTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val isVip: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val isPay: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val parentTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val readableDescendantCount: Long? = null,
    public val nodeId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val parentId: String? = null,
    public val depth: Long,
    public val title: String,
    public val kind: M2DirectoryViewNodeV2Kind,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterOffsetScalar: Long? = null,
    public val hasChildren: Boolean,
    public val expanded: Boolean,
)

/** Wire values of M2DirectoryViewNodeV2Kind. */
@Serializable
public enum class M2DirectoryViewNodeV2Kind(public val wireValue: String) {
    @SerialName("group") GROUP("group"),
    @SerialName("target") TARGET("target"),
    @SerialName("disabled") DISABLED("disabled"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DirectoryViewNodeV2Kind> =
            values().associateBy(M2DirectoryViewNodeV2Kind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DirectoryViewNodeV2Kind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2DirectoryViewPageParamsV2(
    public val bookId: String,
    public val viewId: String,
    public val offset: Long,
    public val limit: Long,
    public val sourceId: String,
    public val catalogRevision: String,
    public val structureRevision: String,
)

@Serializable
public data class M2DirectoryViewPageDataV2(
    public val viewId: String,
    public val navigationRevision: String,
    public val visibleTotal: Long,
    public val nodes: List<M2DirectoryViewNodeV2>,
    public val nextOffset: Long?,
    public val sourceId: String,
    public val bookId: String,
    public val catalogRevision: String,
    public val structureRevision: String,
)

@Serializable
public data class M2DirectoryTargetResolveParamsV2(
    public val bookId: String,
    public val viewId: String,
    public val nodeId: String,
    public val sourceId: String,
    public val catalogRevision: String,
    public val structureRevision: String,
)

@Serializable
public data class M2DirectoryTargetResolveDataV2(
    public val chapterIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterOffsetScalar: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val positionScope: M2RemoteContentPositionScope? = null,
    public val sourceId: String,
    public val bookId: String,
    public val catalogRevision: String,
    public val structureRevision: String,
    public val kind: M2DirectoryTargetResolveDataV2Kind,
    public val viewId: String,
    public val nodeId: String,
    public val directoryTargetProof: M2DirectoryTargetProof,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val navigationRevision: String? = null,
)

@Serializable
public data class M2RemoteContentPositionScope(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val bodyVersion: String,
    public val processingVersion: String,
)

/** Wire values of M2DirectoryTargetResolveDataV2Kind. */
@Serializable
public enum class M2DirectoryTargetResolveDataV2Kind(public val wireValue: String) {
    @SerialName("chapterStart") CHAPTER_START("chapterStart"),
    @SerialName("exact") EXACT("exact"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DirectoryTargetResolveDataV2Kind> =
            values().associateBy(M2DirectoryTargetResolveDataV2Kind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DirectoryTargetResolveDataV2Kind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceExportParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceIds: List<String>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val format: M2SourceExportParamsFormat? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val encryptKey: String? = null,
)

/** Wire values of M2SourceExportParamsFormat. */
@Serializable
public enum class M2SourceExportParamsFormat(public val wireValue: String) {
    @SerialName("json") JSON("json"),
    @SerialName("encrypted-json") ENCRYPTED_JSON("encrypted-json"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceExportParamsFormat> =
            values().associateBy(M2SourceExportParamsFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceExportParamsFormat? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceExportData(
    public val `data`: String,
    public val count: Long,
    public val format: M2SourceExportDataFormat,
)

/** Wire values of M2SourceExportDataFormat. */
@Serializable
public enum class M2SourceExportDataFormat(public val wireValue: String) {
    @SerialName("json") JSON("json"),
    @SerialName("encrypted-json") ENCRYPTED_JSON("encrypted-json"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceExportDataFormat> =
            values().associateBy(M2SourceExportDataFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceExportDataFormat? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceDebugParams(
    public val sourceId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val key: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val responses: M2SourceCheckInput? = null,
)

@Serializable
public data class M2SourceDebugData(
    public val logs: List<M2SourceDebugLog>,
    public val finalState: Long,
    public val durationMs: Long,
)

@Serializable
public data class M2SourceDebugLog(
    public val state: Long,
    public val msg: String,
    public val timestampMs: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val step: String? = null,
)

@Serializable
public data class M2RuleSubListData(
    public val subs: List<M2RuleSubData>,
)

@Serializable
public data class M2RuleSubData(
    public val id: Long,
    public val name: String,
    public val url: String,
    public val type: Long,
    public val customOrder: Long,
    public val autoUpdate: Boolean,
    public val update: Long,
)

@Serializable
public data class M2RuleSubPutData(
    public val sub: M2RuleSubData,
)

@Serializable
public data class M2RuleSubKeyParams(
    public val id: Long,
)

@Serializable
public data class M2RuleSubGetData(
    public val sub: M2RuleSubData?,
)

@Serializable
public data class M2RuleSubDeleteData(
    public val id: Long,
    public val deleted: Boolean,
)

@Serializable
public data class M2BookSearchParams(
    public val sourceId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val searchResponse: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val searchRequest: M2HostHttpRequest? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val source: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val keyword: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val page: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val pageReceipt: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedSourceVersion: String? = null,
)

@Serializable
public data class M2BookSearchData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val searchTiming: M2BookSearchDataSearchTiming? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceVersion: String? = null,
    public val sourceId: String,
    public val books: List<M2BookSearchBookData>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val http: M2RemoteHttpDiagnosticsData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentKind: M2BookSearchDataContentKind? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val pageReceipt: M2BookSearchPageReceiptData? = null,
)

@Serializable
public data class M2BookSearchDataSearchTiming(
    @Required
    public val kind: M2BookSearchDataSearchTimingKind = M2BookSearchDataSearchTimingKind.SEARCH,
    public val durationMs: Long,
    public val measuredAt: Long,
    public val sourceVersion: String,
)

/** Wire values of M2BookSearchDataSearchTimingKind. */
@Serializable
public enum class M2BookSearchDataSearchTimingKind(public val wireValue: String) {
    @SerialName("search") SEARCH("search"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookSearchDataSearchTimingKind> =
            values().associateBy(M2BookSearchDataSearchTimingKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookSearchDataSearchTimingKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2BookSearchBookData(
    public val bookId: String,
    public val title: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val authorIdentity: M2BookAuthorIdentityData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val author: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val coverUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val intro: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val tocUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val kind: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lastChapter: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val wordCount: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val variables: Map<String, String>? = null,
)

/** Wire values of M2BookSearchDataContentKind. */
@Serializable
public enum class M2BookSearchDataContentKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    @SerialName("manga") MANGA("manga"),
    @SerialName("audio") AUDIO("audio"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookSearchDataContentKind> =
            values().associateBy(M2BookSearchDataContentKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookSearchDataContentKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2BookSearchPageReceiptData(
    public val sourceId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceVersion: String? = null,
    public val query: String,
    public val requestedPage: Long,
    public val state: M2BookSearchPageReceiptDataState,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val nextPage: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val requestFingerprint: String? = null,
    public val responseFingerprint: String,
    public val candidateFingerprint: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reason: String? = null,
)

/** Wire values of M2BookSearchPageReceiptDataState. */
@Serializable
public enum class M2BookSearchPageReceiptDataState(public val wireValue: String) {
    @SerialName("next") NEXT("next"),
    @SerialName("end") END("end"),
    @SerialName("unknown") UNKNOWN("unknown"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookSearchPageReceiptDataState> =
            values().associateBy(M2BookSearchPageReceiptDataState::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookSearchPageReceiptDataState? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SearchBookPutParams(
    public val bookUrl: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val origin: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val originName: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val type: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val name: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val author: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val kind: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val coverUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val intro: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val wordCount: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val latestChapterTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val tocUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val time: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val variable: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val originOrder: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterWordCountText: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterWordCount: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val respondTime: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val acquisition: M2BookAcquisitionVerdict? = null,
)

@Serializable(with = M2BookAcquisitionVerdictSerializer::class)
public sealed interface M2BookAcquisitionVerdict

public object M2BookAcquisitionVerdictSerializer : JsonContentPolymorphicSerializer<M2BookAcquisitionVerdict>(M2BookAcquisitionVerdict::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2BookAcquisitionVerdict> =
        when ((element as? JsonObject)?.get("schemaVersion")?.jsonPrimitive?.content) {
            "1" -> M2BookAcquisitionVerdictV1.serializer()
            "2" -> M2BookAcquisitionVerdictV2.serializer()
            else -> throw SerializationException("Unknown M2BookAcquisitionVerdict kind")
        }
}

@Serializable
public data class M2BookAcquisitionVerdictV1(
    @Required
    public val schemaVersion: M2BookAcquisitionVerdictV1SchemaVersion = M2BookAcquisitionVerdictV1SchemaVersion.V1,
    public val sourceVersion: String,
    public val stage: M2BookAcquisitionVerdictV1Stage,
    public val checkedAt: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val message: String? = null,
) : M2BookAcquisitionVerdict

@Serializable
public data class M2BookAcquisitionVerdictV2(
    @Required
    public val schemaVersion: M2BookAcquisitionVerdictV2SchemaVersion = M2BookAcquisitionVerdictV2SchemaVersion.V2,
    public val sourceVersion: String,
    public val stage: M2BookAcquisitionVerdictV2Stage,
    public val checkedAt: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val catalogVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contextVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bodyVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val processingVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val projectionVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val failureStage: M2BookAcquisitionVerdictV2FailureStage? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val failureCategory: M2BookAcquisitionVerdictV2FailureCategory? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val message: String? = null,
) : M2BookAcquisitionVerdict

@Serializable(with = M2BookAcquisitionVerdictV1SchemaVersionSerializer::class)
public enum class M2BookAcquisitionVerdictV1SchemaVersion(public val wireValue: Long) {
    V1(1L),
}

public object M2BookAcquisitionVerdictV1SchemaVersionSerializer : KSerializer<M2BookAcquisitionVerdictV1SchemaVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M2BookAcquisitionVerdictV1SchemaVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M2BookAcquisitionVerdictV1SchemaVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M2BookAcquisitionVerdictV1SchemaVersion {
        val wire = decoder.decodeLong()
        return M2BookAcquisitionVerdictV1SchemaVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M2BookAcquisitionVerdictV1SchemaVersion value: $wire")
    }
}

/** Wire values of M2BookAcquisitionVerdictV1Stage. */
@Serializable
public enum class M2BookAcquisitionVerdictV1Stage(public val wireValue: String) {
    @SerialName("readable") READABLE("readable"),
    @SerialName("failed") FAILED("failed"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookAcquisitionVerdictV1Stage> =
            values().associateBy(M2BookAcquisitionVerdictV1Stage::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookAcquisitionVerdictV1Stage? = BY_WIRE[value]
    }
}

@Serializable(with = M2BookAcquisitionVerdictV2SchemaVersionSerializer::class)
public enum class M2BookAcquisitionVerdictV2SchemaVersion(public val wireValue: Long) {
    V2(2L),
}

public object M2BookAcquisitionVerdictV2SchemaVersionSerializer : KSerializer<M2BookAcquisitionVerdictV2SchemaVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M2BookAcquisitionVerdictV2SchemaVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M2BookAcquisitionVerdictV2SchemaVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M2BookAcquisitionVerdictV2SchemaVersion {
        val wire = decoder.decodeLong()
        return M2BookAcquisitionVerdictV2SchemaVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M2BookAcquisitionVerdictV2SchemaVersion value: $wire")
    }
}

/** Wire values of M2BookAcquisitionVerdictV2Stage. */
@Serializable
public enum class M2BookAcquisitionVerdictV2Stage(public val wireValue: String) {
    @SerialName("readable") READABLE("readable"),
    @SerialName("failed") FAILED("failed"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookAcquisitionVerdictV2Stage> =
            values().associateBy(M2BookAcquisitionVerdictV2Stage::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookAcquisitionVerdictV2Stage? = BY_WIRE[value]
    }
}

/** Wire values of M2BookAcquisitionVerdictV2FailureStage. */
@Serializable
public enum class M2BookAcquisitionVerdictV2FailureStage(public val wireValue: String) {
    @SerialName("detail") DETAIL("detail"),
    @SerialName("catalog") CATALOG("catalog"),
    @SerialName("chapter") CHAPTER("chapter"),
    @SerialName("refresh") REFRESH("refresh"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookAcquisitionVerdictV2FailureStage> =
            values().associateBy(M2BookAcquisitionVerdictV2FailureStage::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookAcquisitionVerdictV2FailureStage? = BY_WIRE[value]
    }
}

/** Wire values of M2BookAcquisitionVerdictV2FailureCategory. */
@Serializable
public enum class M2BookAcquisitionVerdictV2FailureCategory(public val wireValue: String) {
    @SerialName("CACHE_MISSING") CACHE_MISSING("CACHE_MISSING"),
    @SerialName("CACHE_DERIVED_CORRUPT") CACHE_DERIVED_CORRUPT("CACHE_DERIVED_CORRUPT"),
    @SerialName("STORAGE_FAILURE") STORAGE_FAILURE("STORAGE_FAILURE"),
    @SerialName("CANCELLED") CANCELLED("CANCELLED"),
    @SerialName("IDENTITY_MISMATCH") IDENTITY_MISMATCH("IDENTITY_MISMATCH"),
    @SerialName("SOURCE_VERSION_CHANGED") SOURCE_VERSION_CHANGED("SOURCE_VERSION_CHANGED"),
    @SerialName("SOURCE_HTTP_FAILED") SOURCE_HTTP_FAILED("SOURCE_HTTP_FAILED"),
    @SerialName("SOURCE_RESPONSE_FORMAT") SOURCE_RESPONSE_FORMAT("SOURCE_RESPONSE_FORMAT"),
    @SerialName("SOURCE_RULE_FAILED") SOURCE_RULE_FAILED("SOURCE_RULE_FAILED"),
    @SerialName("SOURCE_TOC_EMPTY") SOURCE_TOC_EMPTY("SOURCE_TOC_EMPTY"),
    @SerialName("SOURCE_CONTENT_EMPTY") SOURCE_CONTENT_EMPTY("SOURCE_CONTENT_EMPTY"),
    @SerialName("POSITION_CONTEXT_STALE") POSITION_CONTEXT_STALE("POSITION_CONTEXT_STALE"),
    @SerialName("NETWORK_ENVIRONMENT") NETWORK_ENVIRONMENT("NETWORK_ENVIRONMENT"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookAcquisitionVerdictV2FailureCategory> =
            values().associateBy(M2BookAcquisitionVerdictV2FailureCategory::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookAcquisitionVerdictV2FailureCategory? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SearchBookPutData(
    public val book: M2SearchBookData,
)

@Serializable
public data class M2SearchBookData(
    public val bookUrl: String,
    public val origin: String,
    public val originName: String,
    public val type: Long,
    public val name: String,
    public val author: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val kind: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val coverUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val intro: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val wordCount: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val latestChapterTitle: String? = null,
    public val tocUrl: String,
    public val time: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val variable: String? = null,
    public val originOrder: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterWordCountText: String? = null,
    public val chapterWordCount: Long,
    public val respondTime: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val acquisition: M2BookAcquisitionVerdict? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val relationKey: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val relationRevision: String? = null,
)

@Serializable
public data class M2SearchBookKeyParams(
    public val bookUrl: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val origin: String? = null,
)

@Serializable
public data class M2SearchBookGetData(
    public val book: M2SearchBookData?,
)

@Serializable
public data class M2SearchBookBatchGetParams(
    public val identities: List<M2SearchBookIdentity>,
)

@Serializable
public data class M2SearchBookIdentity(
    public val sourceId: String,
    public val bookId: String,
)

@Serializable
public data class M2SearchBookBatchGetData(
    public val books: List<M2SearchBookData>,
    public val missing: List<M2SearchBookIdentity>,
    public val sourceVersions: List<M2SearchBookSourceVersion>,
    public val snapshotRevision: String,
    public val complete: Boolean,
)

@Serializable
public data class M2SearchBookSourceVersion(
    public val sourceId: String,
    public val sourceVersion: String,
    public val enabled: Boolean,
)

@Serializable
public data class M2SearchBookRelatedParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val mode: M2SearchBookRelatedParamsMode? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val identity: M2SearchBookIdentity? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val name: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val author: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val limit: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val cursor: String? = null,
)

/** Wire values of M2SearchBookRelatedParamsMode. */
@Serializable
public enum class M2SearchBookRelatedParamsMode(public val wireValue: String) {
    @SerialName("mangaCandidates") MANGA_CANDIDATES("mangaCandidates"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SearchBookRelatedParamsMode> =
            values().associateBy(M2SearchBookRelatedParamsMode::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SearchBookRelatedParamsMode? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SearchBookRelatedData(
    public val books: List<M2SearchBookData>,
    public val sourceVersions: List<M2SearchBookSourceVersion>,
    public val snapshotRevision: String,
    public val complete: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val nextCursor: String? = null,
)

@Serializable
public data class M2SearchBookDeleteData(
    public val bookUrl: String,
    public val deleted: Boolean,
)

@Serializable
public data class M2SearchBookListParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val origin: String? = null,
)

@Serializable
public data class M2SearchBookListData(
    public val books: List<M2SearchBookData>,
)

@Serializable
public data class M2SearchHistoryListParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val limit: Long? = null,
)

@Serializable
public data class M2SearchHistoryListData(
    public val keywords: List<String>,
    public val count: Long,
)

@Serializable
public data class M2SearchHistoryAddParams(
    public val keyword: String,
)

@Serializable
public data class M2SearchHistoryAddData(
    public val added: Boolean,
    public val keyword: String,
)

@Serializable
public class M2SearchHistoryClearParams

@Serializable
public data class M2SearchHistoryClearData(
    public val cleared: Long,
)

@Serializable
public data class M2SearchKeywordKeyParams(
    public val word: String,
)

@Serializable
public data class M2SearchKeywordDeleteData(
    public val word: String,
    public val deleted: Boolean,
)

@Serializable
public data class M2ReadingPreparationParams(
    public val action: M2ReadingPreparationParamsAction,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reason: M2ReadingPreparationParamsReason? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val revision: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val blockReason: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val pendingAdd: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val offset: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val limit: Long? = null,
)

/** Wire values of M2ReadingPreparationParamsAction. */
@Serializable
public enum class M2ReadingPreparationParamsAction(public val wireValue: String) {
    @SerialName("begin") BEGIN("begin"),
    @SerialName("list") LIST("list"),
    @SerialName("status") STATUS("status"),
    @SerialName("pause") PAUSE("pause"),
    @SerialName("resume") RESUME("resume"),
    @SerialName("cancel") CANCEL("cancel"),
    @SerialName("block") BLOCK("block"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ReadingPreparationParamsAction> =
            values().associateBy(M2ReadingPreparationParamsAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ReadingPreparationParamsAction? = BY_WIRE[value]
    }
}

/** Wire values of M2ReadingPreparationParamsReason. */
@Serializable
public enum class M2ReadingPreparationParamsReason(public val wireValue: String) {
    @SerialName("add") ADD("add"),
    @SerialName("read") READ("read"),
    @SerialName("download") DOWNLOAD("download"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ReadingPreparationParamsReason> =
            values().associateBy(M2ReadingPreparationParamsReason::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ReadingPreparationParamsReason? = BY_WIRE[value]
    }
}

@Serializable
public data class M2ReadingPreparationData(
    public val intents: List<M2ReadingPreparationIntent>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val total: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val issues: List<M2ReadingPreparationIssue>? = null,
)

@Serializable
public data class M2ReadingPreparationIntent(
    public val schemaVersion: Long,
    public val sourceId: String,
    public val bookId: String,
    public val revision: Long,
    public val sourceVersion: String,
    public val reason: String,
    public val state: String,
    public val updatedAt: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val blockReason: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val pendingAdd: M2BookshelfAddParams? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val entryChapterIndex: Long? = null,
)

@Serializable
public data class M2BookshelfAddParams(
    public val sourceId: String,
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
    public val group: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sortIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val mangaFirstImage: M2MangaFirstImageReceipt? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val preparationRevision: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val requireReadable: Boolean? = null,
)

@Serializable
public data class M2MangaFirstImageReceipt(
    public val chapter: M2MangaChapterIdentity,
    public val chapterIndex: Long,
    public val width: Long,
    public val height: Long,
    public val manifestVersion: String,
    public val sourceRuleVersion: String,
    public val decodeRevision: String,
    public val pageId: String,
    public val resourceRef: String,
    public val imageRevision: String,
)

@Serializable
public data class M2ReadingPreparationIssue(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reason: String? = null,
)

@Serializable
public data class M2ReadingEntryPrepareParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val localSourcePath: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
    public val sourceId: String,
    public val bookId: String,
    public val neighborOffset: Long,
)

@Serializable
public data class M2ReadingEntryPrepareData(
    public val kind: String,
    public val reason: String,
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long?,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imagePresentationChanged: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val pendingRestore: M2LocalPositionPendingRestoreData? = null,
)

@Serializable
public data class M2LocalPositionPendingRestoreData(
    public val archiveIds: List<String>,
    public val progressEntries: Long,
    public val legacyProgressEntries: Long,
    public val historyEntries: Long,
    public val bookmarkEntries: Long,
    public val highlightEntries: Long,
    public val currentProgressUnverified: Boolean,
)

@Serializable
public data class M2RulesMutationApplyParams(
    public val operationId: String,
    public val sequence: Long,
    public val mutation: M2RulesMutation,
)

@Serializable(with = M2RulesMutationSerializer::class)
public sealed interface M2RulesMutation

public object M2RulesMutationSerializer : JsonContentPolymorphicSerializer<M2RulesMutation>(M2RulesMutation::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2RulesMutation> =
        when ((element as? JsonObject)?.get("method")?.jsonPrimitive?.content) {
            "rule-sub.put" -> M2RulesMutationRuleSubPut.serializer()
            "rule-sub.delete" -> M2RulesMutationRuleSubDelete.serializer()
            "source.import" -> M2RulesMutationSourceImport.serializer()
            "source.update" -> M2RulesMutationSourceUpdate.serializer()
            "source.delete" -> M2RulesMutationSourceDelete.serializer()
            "rule-sub.update.apply.v1" -> M2RulesMutationRuleSubUpdateApplyV1.serializer()
            "source.group.mutate" -> M2RulesMutationSourceGroupMutate.serializer()
            "source.import.grouped" -> M2RulesMutationSourceImportGrouped.serializer()
            else -> throw SerializationException("Unknown M2RulesMutation kind")
        }
}

@Serializable
public data class M2RulesMutationRuleSubPut(
    @Required
    public val method: M2RulesMutationRuleSubPutMethod = M2RulesMutationRuleSubPutMethod.RULE_SUB_PUT,
    public val params: M2RuleSubPutParams,
) : M2RulesMutation

@Serializable
public data class M2RulesMutationRuleSubDelete(
    @Required
    public val method: M2RulesMutationRuleSubDeleteMethod = M2RulesMutationRuleSubDeleteMethod.RULE_SUB_DELETE,
    public val params: M2RuleSubKeyParams,
) : M2RulesMutation

@Serializable
public data class M2RulesMutationSourceImport(
    @Required
    public val method: M2RulesMutationSourceImportMethod = M2RulesMutationSourceImportMethod.SOURCE_IMPORT,
    public val params: M2SourceImportParams,
) : M2RulesMutation

@Serializable
public data class M2RulesMutationSourceUpdate(
    @Required
    public val method: M2RulesMutationSourceUpdateMethod = M2RulesMutationSourceUpdateMethod.SOURCE_UPDATE,
    public val params: M2SourceUpdateParams,
) : M2RulesMutation

@Serializable
public data class M2RulesMutationSourceDelete(
    @Required
    public val method: M2RulesMutationSourceDeleteMethod = M2RulesMutationSourceDeleteMethod.SOURCE_DELETE,
    public val params: M2SourceDeleteParams,
) : M2RulesMutation

@Serializable
public data class M2RulesMutationRuleSubUpdateApplyV1(
    @Required
    public val method: M2RulesMutationRuleSubUpdateApplyV1Method = M2RulesMutationRuleSubUpdateApplyV1Method.RULE_SUB_UPDATE_APPLY_V1,
    public val params: M2RuleSubUpdateApplyParams,
) : M2RulesMutation

@Serializable
public data class M2RulesMutationSourceGroupMutate(
    @Required
    public val method: M2RulesMutationSourceGroupMutateMethod = M2RulesMutationSourceGroupMutateMethod.SOURCE_GROUP_MUTATE,
    public val params: M2SourceGroupMutateParams,
) : M2RulesMutation

@Serializable
public data class M2RulesMutationSourceImportGrouped(
    @Required
    public val method: M2RulesMutationSourceImportGroupedMethod = M2RulesMutationSourceImportGroupedMethod.SOURCE_IMPORT_GROUPED,
    public val params: M2SourceGroupedImportParams,
) : M2RulesMutation

/** Wire values of M2RulesMutationRuleSubPutMethod. */
@Serializable
public enum class M2RulesMutationRuleSubPutMethod(public val wireValue: String) {
    @SerialName("rule-sub.put") RULE_SUB_PUT("rule-sub.put"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationRuleSubPutMethod> =
            values().associateBy(M2RulesMutationRuleSubPutMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationRuleSubPutMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationRuleSubDeleteMethod. */
@Serializable
public enum class M2RulesMutationRuleSubDeleteMethod(public val wireValue: String) {
    @SerialName("rule-sub.delete") RULE_SUB_DELETE("rule-sub.delete"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationRuleSubDeleteMethod> =
            values().associateBy(M2RulesMutationRuleSubDeleteMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationRuleSubDeleteMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationSourceImportMethod. */
@Serializable
public enum class M2RulesMutationSourceImportMethod(public val wireValue: String) {
    @SerialName("source.import") SOURCE_IMPORT("source.import"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationSourceImportMethod> =
            values().associateBy(M2RulesMutationSourceImportMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationSourceImportMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationSourceUpdateMethod. */
@Serializable
public enum class M2RulesMutationSourceUpdateMethod(public val wireValue: String) {
    @SerialName("source.update") SOURCE_UPDATE("source.update"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationSourceUpdateMethod> =
            values().associateBy(M2RulesMutationSourceUpdateMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationSourceUpdateMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationSourceDeleteMethod. */
@Serializable
public enum class M2RulesMutationSourceDeleteMethod(public val wireValue: String) {
    @SerialName("source.delete") SOURCE_DELETE("source.delete"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationSourceDeleteMethod> =
            values().associateBy(M2RulesMutationSourceDeleteMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationSourceDeleteMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationRuleSubUpdateApplyV1Method. */
@Serializable
public enum class M2RulesMutationRuleSubUpdateApplyV1Method(public val wireValue: String) {
    @SerialName("rule-sub.update.apply.v1") RULE_SUB_UPDATE_APPLY_V1("rule-sub.update.apply.v1"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationRuleSubUpdateApplyV1Method> =
            values().associateBy(M2RulesMutationRuleSubUpdateApplyV1Method::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationRuleSubUpdateApplyV1Method? = BY_WIRE[value]
    }
}

@Serializable
public data class M2RuleSubUpdateApplyParams(
    public val planId: String,
    public val sourceIds: List<String>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetKind: M2RuleSubUpdateApplyParamsTargetKind? = null,
)

/** Wire values of M2RuleSubUpdateApplyParamsTargetKind. */
@Serializable
public enum class M2RuleSubUpdateApplyParamsTargetKind(public val wireValue: String) {
    @SerialName("bookSource") BOOK_SOURCE("bookSource"),
    @SerialName("replaceRule") REPLACE_RULE("replaceRule"),
    @SerialName("rss") RSS("rss"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RuleSubUpdateApplyParamsTargetKind> =
            values().associateBy(M2RuleSubUpdateApplyParamsTargetKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RuleSubUpdateApplyParamsTargetKind? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationSourceGroupMutateMethod. */
@Serializable
public enum class M2RulesMutationSourceGroupMutateMethod(public val wireValue: String) {
    @SerialName("source.group.mutate") SOURCE_GROUP_MUTATE("source.group.mutate"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationSourceGroupMutateMethod> =
            values().associateBy(M2RulesMutationSourceGroupMutateMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationSourceGroupMutateMethod? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceGroupMutateParams(
    public val expectedRevision: Long,
    public val action: M2SourceGroupMutateParamsAction,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val groupId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val name: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetGroupId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceIds: List<String>? = null,
)

/** Wire values of M2SourceGroupMutateParamsAction. */
@Serializable
public enum class M2SourceGroupMutateParamsAction(public val wireValue: String) {
    @SerialName("create") CREATE("create"),
    @SerialName("rename") RENAME("rename"),
    @SerialName("delete") DELETE("delete"),
    @SerialName("assign") ASSIGN("assign"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceGroupMutateParamsAction> =
            values().associateBy(M2SourceGroupMutateParamsAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceGroupMutateParamsAction? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationSourceImportGroupedMethod. */
@Serializable
public enum class M2RulesMutationSourceImportGroupedMethod(public val wireValue: String) {
    @SerialName("source.import.grouped") SOURCE_IMPORT_GROUPED("source.import.grouped"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationSourceImportGroupedMethod> =
            values().associateBy(M2RulesMutationSourceImportGroupedMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationSourceImportGroupedMethod? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceGroupedImportParams(
    public val expectedRevision: Long,
    public val strategy: M2SourceGroupedImportParamsStrategy,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetGroupId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetGroupName: String? = null,
    public val items: List<M2SourceImportParams>,
)

/** Wire values of M2SourceGroupedImportParamsStrategy. */
@Serializable
public enum class M2SourceGroupedImportParamsStrategy(public val wireValue: String) {
    @SerialName("preserve") PRESERVE("preserve"),
    @SerialName("fill") FILL("fill"),
    @SerialName("all") ALL("all"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceGroupedImportParamsStrategy> =
            values().associateBy(M2SourceGroupedImportParamsStrategy::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceGroupedImportParamsStrategy? = BY_WIRE[value]
    }
}

@Serializable(with = M2RulesMutationReceiptSerializer::class)
public sealed interface M2RulesMutationReceipt

public object M2RulesMutationReceiptSerializer : JsonContentPolymorphicSerializer<M2RulesMutationReceipt>(M2RulesMutationReceipt::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2RulesMutationReceipt> {
        val fields = element as? JsonObject ?: throw SerializationException("Expected M2RulesMutationReceipt object")
        val variants = listOfNotNull<DeserializationStrategy<M2RulesMutationReceipt>>(
            if (fields["method"]?.jsonPrimitive?.content == "source.import" && fields["outcome"]?.jsonPrimitive?.content == "applied") M2RulesMutationReceiptSourceImport.serializer() else null,
            if (fields["method"]?.jsonPrimitive?.content == "source.update" && fields["outcome"]?.jsonPrimitive?.content == "applied") M2RulesMutationReceiptSourceUpdate.serializer() else null,
            if (fields["method"]?.jsonPrimitive?.content == "source.delete" && fields["outcome"]?.jsonPrimitive?.content == "applied") M2RulesMutationReceiptSourceDelete.serializer() else null,
            if (fields["method"]?.jsonPrimitive?.content == "source.group.mutate" && fields["outcome"]?.jsonPrimitive?.content == "applied") M2RulesMutationReceiptSourceGroupMutate.serializer() else null,
            if (fields["method"]?.jsonPrimitive?.content == "source.import.grouped" && fields["outcome"]?.jsonPrimitive?.content == "applied") M2RulesMutationReceiptSourceImportGrouped.serializer() else null,
            if (fields["method"]?.jsonPrimitive?.content == "rule-sub.put" && fields["outcome"]?.jsonPrimitive?.content == "applied") M2RulesMutationReceiptRuleSubPut.serializer() else null,
            if (fields["method"]?.jsonPrimitive?.content == "rule-sub.delete" && fields["outcome"]?.jsonPrimitive?.content == "applied") M2RulesMutationReceiptRuleSubDelete.serializer() else null,
            if (fields["method"]?.jsonPrimitive?.content == "rule-sub.update.apply.v1" && fields["outcome"]?.jsonPrimitive?.content == "applied") M2RulesMutationReceiptRuleSubUpdateApplyV1.serializer() else null,
            if (fields["outcome"]?.jsonPrimitive?.content == "rejected") M2RulesMutationReceiptRejected.serializer() else null,
        )
        return variants.singleOrNull() ?: throw SerializationException("Unknown or ambiguous M2RulesMutationReceipt variant")
    }
}

@Serializable
public data class M2RulesMutationReceiptSourceImport(
    public val binding: M2RulesMutationBinding,
    public val ackFingerprint: String,
    @Required
    public val method: M2RulesMutationReceiptSourceImportMethod = M2RulesMutationReceiptSourceImportMethod.SOURCE_IMPORT,
    @Required
    public val outcome: M2RulesMutationReceiptSourceImportOutcome = M2RulesMutationReceiptSourceImportOutcome.APPLIED,
    public val `data`: M2SourceImportData,
) : M2RulesMutationReceipt

@Serializable
public data class M2RulesMutationReceiptSourceUpdate(
    public val binding: M2RulesMutationBinding,
    public val ackFingerprint: String,
    @Required
    public val method: M2RulesMutationReceiptSourceUpdateMethod = M2RulesMutationReceiptSourceUpdateMethod.SOURCE_UPDATE,
    @Required
    public val outcome: M2RulesMutationReceiptSourceUpdateOutcome = M2RulesMutationReceiptSourceUpdateOutcome.APPLIED,
    public val `data`: M2SourceUpdateData,
) : M2RulesMutationReceipt

@Serializable
public data class M2RulesMutationReceiptSourceDelete(
    public val binding: M2RulesMutationBinding,
    public val ackFingerprint: String,
    @Required
    public val method: M2RulesMutationReceiptSourceDeleteMethod = M2RulesMutationReceiptSourceDeleteMethod.SOURCE_DELETE,
    @Required
    public val outcome: M2RulesMutationReceiptSourceDeleteOutcome = M2RulesMutationReceiptSourceDeleteOutcome.APPLIED,
    public val `data`: M2SourceDeleteData,
) : M2RulesMutationReceipt

@Serializable
public data class M2RulesMutationReceiptSourceGroupMutate(
    public val binding: M2RulesMutationBinding,
    public val ackFingerprint: String,
    @Required
    public val method: M2RulesMutationReceiptSourceGroupMutateMethod = M2RulesMutationReceiptSourceGroupMutateMethod.SOURCE_GROUP_MUTATE,
    @Required
    public val outcome: M2RulesMutationReceiptSourceGroupMutateOutcome = M2RulesMutationReceiptSourceGroupMutateOutcome.APPLIED,
    public val `data`: M2SourceGroupMutateData,
) : M2RulesMutationReceipt

@Serializable
public data class M2RulesMutationReceiptSourceImportGrouped(
    public val binding: M2RulesMutationBinding,
    public val ackFingerprint: String,
    @Required
    public val method: M2RulesMutationReceiptSourceImportGroupedMethod = M2RulesMutationReceiptSourceImportGroupedMethod.SOURCE_IMPORT_GROUPED,
    @Required
    public val outcome: M2RulesMutationReceiptSourceImportGroupedOutcome = M2RulesMutationReceiptSourceImportGroupedOutcome.APPLIED,
    public val `data`: M2SourceGroupedImportData,
) : M2RulesMutationReceipt

@Serializable
public data class M2RulesMutationReceiptRuleSubPut(
    public val binding: M2RulesMutationBinding,
    public val ackFingerprint: String,
    @Required
    public val method: M2RulesMutationReceiptRuleSubPutMethod = M2RulesMutationReceiptRuleSubPutMethod.RULE_SUB_PUT,
    @Required
    public val outcome: M2RulesMutationReceiptRuleSubPutOutcome = M2RulesMutationReceiptRuleSubPutOutcome.APPLIED,
    public val `data`: M2RuleSubPutData,
) : M2RulesMutationReceipt

@Serializable
public data class M2RulesMutationReceiptRuleSubDelete(
    public val binding: M2RulesMutationBinding,
    public val ackFingerprint: String,
    @Required
    public val method: M2RulesMutationReceiptRuleSubDeleteMethod = M2RulesMutationReceiptRuleSubDeleteMethod.RULE_SUB_DELETE,
    @Required
    public val outcome: M2RulesMutationReceiptRuleSubDeleteOutcome = M2RulesMutationReceiptRuleSubDeleteOutcome.APPLIED,
    public val `data`: M2RuleSubDeleteData,
) : M2RulesMutationReceipt

@Serializable
public data class M2RulesMutationReceiptRuleSubUpdateApplyV1(
    public val binding: M2RulesMutationBinding,
    public val ackFingerprint: String,
    @Required
    public val method: M2RulesMutationReceiptRuleSubUpdateApplyV1Method = M2RulesMutationReceiptRuleSubUpdateApplyV1Method.RULE_SUB_UPDATE_APPLY_V1,
    @Required
    public val outcome: M2RulesMutationReceiptRuleSubUpdateApplyV1Outcome = M2RulesMutationReceiptRuleSubUpdateApplyV1Outcome.APPLIED,
    public val `data`: M2RuleSubUpdateApplyData,
) : M2RulesMutationReceipt

@Serializable
public data class M2RulesMutationReceiptRejected(
    public val binding: M2RulesMutationBinding,
    public val ackFingerprint: String,
    public val method: M2RulesMutationReceiptRejectedMethod,
    @Required
    public val outcome: M2RulesMutationReceiptRejectedOutcome = M2RulesMutationReceiptRejectedOutcome.REJECTED,
    public val `data`: M2RulesMutationReceiptRejectedData,
) : M2RulesMutationReceipt

@Serializable
public data class M2RulesMutationBinding(
    public val operationId: String,
    public val sequence: Long,
    public val payloadFingerprint: String,
)

/** Wire values of M2RulesMutationReceiptSourceImportMethod. */
@Serializable
public enum class M2RulesMutationReceiptSourceImportMethod(public val wireValue: String) {
    @SerialName("source.import") SOURCE_IMPORT("source.import"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptSourceImportMethod> =
            values().associateBy(M2RulesMutationReceiptSourceImportMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptSourceImportMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptSourceImportOutcome. */
@Serializable
public enum class M2RulesMutationReceiptSourceImportOutcome(public val wireValue: String) {
    @SerialName("applied") APPLIED("applied"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptSourceImportOutcome> =
            values().associateBy(M2RulesMutationReceiptSourceImportOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptSourceImportOutcome? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptSourceUpdateMethod. */
@Serializable
public enum class M2RulesMutationReceiptSourceUpdateMethod(public val wireValue: String) {
    @SerialName("source.update") SOURCE_UPDATE("source.update"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptSourceUpdateMethod> =
            values().associateBy(M2RulesMutationReceiptSourceUpdateMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptSourceUpdateMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptSourceUpdateOutcome. */
@Serializable
public enum class M2RulesMutationReceiptSourceUpdateOutcome(public val wireValue: String) {
    @SerialName("applied") APPLIED("applied"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptSourceUpdateOutcome> =
            values().associateBy(M2RulesMutationReceiptSourceUpdateOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptSourceUpdateOutcome? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptSourceDeleteMethod. */
@Serializable
public enum class M2RulesMutationReceiptSourceDeleteMethod(public val wireValue: String) {
    @SerialName("source.delete") SOURCE_DELETE("source.delete"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptSourceDeleteMethod> =
            values().associateBy(M2RulesMutationReceiptSourceDeleteMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptSourceDeleteMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptSourceDeleteOutcome. */
@Serializable
public enum class M2RulesMutationReceiptSourceDeleteOutcome(public val wireValue: String) {
    @SerialName("applied") APPLIED("applied"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptSourceDeleteOutcome> =
            values().associateBy(M2RulesMutationReceiptSourceDeleteOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptSourceDeleteOutcome? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptSourceGroupMutateMethod. */
@Serializable
public enum class M2RulesMutationReceiptSourceGroupMutateMethod(public val wireValue: String) {
    @SerialName("source.group.mutate") SOURCE_GROUP_MUTATE("source.group.mutate"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptSourceGroupMutateMethod> =
            values().associateBy(M2RulesMutationReceiptSourceGroupMutateMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptSourceGroupMutateMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptSourceGroupMutateOutcome. */
@Serializable
public enum class M2RulesMutationReceiptSourceGroupMutateOutcome(public val wireValue: String) {
    @SerialName("applied") APPLIED("applied"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptSourceGroupMutateOutcome> =
            values().associateBy(M2RulesMutationReceiptSourceGroupMutateOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptSourceGroupMutateOutcome? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceGroupMutateData(
    @Required
    public val version: M2SourceGroupMutateDataVersion = M2SourceGroupMutateDataVersion.V1,
    public val revision: Long,
    public val action: M2SourceGroupMutateDataAction,
    public val groupId: String,
    public val affectedSourceIds: List<String>,
)

@Serializable(with = M2SourceGroupMutateDataVersionSerializer::class)
public enum class M2SourceGroupMutateDataVersion(public val wireValue: Long) {
    V1(1L),
}

public object M2SourceGroupMutateDataVersionSerializer : KSerializer<M2SourceGroupMutateDataVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M2SourceGroupMutateDataVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M2SourceGroupMutateDataVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M2SourceGroupMutateDataVersion {
        val wire = decoder.decodeLong()
        return M2SourceGroupMutateDataVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M2SourceGroupMutateDataVersion value: $wire")
    }
}

/** Wire values of M2SourceGroupMutateDataAction. */
@Serializable
public enum class M2SourceGroupMutateDataAction(public val wireValue: String) {
    @SerialName("create") CREATE("create"),
    @SerialName("rename") RENAME("rename"),
    @SerialName("delete") DELETE("delete"),
    @SerialName("assign") ASSIGN("assign"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceGroupMutateDataAction> =
            values().associateBy(M2SourceGroupMutateDataAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceGroupMutateDataAction? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptSourceImportGroupedMethod. */
@Serializable
public enum class M2RulesMutationReceiptSourceImportGroupedMethod(public val wireValue: String) {
    @SerialName("source.import.grouped") SOURCE_IMPORT_GROUPED("source.import.grouped"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptSourceImportGroupedMethod> =
            values().associateBy(M2RulesMutationReceiptSourceImportGroupedMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptSourceImportGroupedMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptSourceImportGroupedOutcome. */
@Serializable
public enum class M2RulesMutationReceiptSourceImportGroupedOutcome(public val wireValue: String) {
    @SerialName("applied") APPLIED("applied"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptSourceImportGroupedOutcome> =
            values().associateBy(M2RulesMutationReceiptSourceImportGroupedOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptSourceImportGroupedOutcome? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceGroupedImportData(
    @Required
    public val version: M2SourceGroupedImportDataVersion = M2SourceGroupedImportDataVersion.V1,
    public val revision: Long,
    public val importedCount: Long,
    public val failedCount: Long,
    public val results: List<M2SourceGroupedImportResult>,
)

@Serializable(with = M2SourceGroupedImportDataVersionSerializer::class)
public enum class M2SourceGroupedImportDataVersion(public val wireValue: Long) {
    V1(1L),
}

public object M2SourceGroupedImportDataVersionSerializer : KSerializer<M2SourceGroupedImportDataVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M2SourceGroupedImportDataVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M2SourceGroupedImportDataVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M2SourceGroupedImportDataVersion {
        val wire = decoder.decodeLong()
        return M2SourceGroupedImportDataVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M2SourceGroupedImportDataVersion value: $wire")
    }
}

@Serializable
public data class M2SourceGroupedImportResult(
    public val index: Long,
    public val sourceId: String,
    public val status: M2SourceGroupedImportResultStatus,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val name: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val groupId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val locallyAssigned: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val error: String? = null,
)

/** Wire values of M2SourceGroupedImportResultStatus. */
@Serializable
public enum class M2SourceGroupedImportResultStatus(public val wireValue: String) {
    @SerialName("imported") IMPORTED("imported"),
    @SerialName("failed") FAILED("failed"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceGroupedImportResultStatus> =
            values().associateBy(M2SourceGroupedImportResultStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceGroupedImportResultStatus? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptRuleSubPutMethod. */
@Serializable
public enum class M2RulesMutationReceiptRuleSubPutMethod(public val wireValue: String) {
    @SerialName("rule-sub.put") RULE_SUB_PUT("rule-sub.put"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptRuleSubPutMethod> =
            values().associateBy(M2RulesMutationReceiptRuleSubPutMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptRuleSubPutMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptRuleSubPutOutcome. */
@Serializable
public enum class M2RulesMutationReceiptRuleSubPutOutcome(public val wireValue: String) {
    @SerialName("applied") APPLIED("applied"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptRuleSubPutOutcome> =
            values().associateBy(M2RulesMutationReceiptRuleSubPutOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptRuleSubPutOutcome? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptRuleSubDeleteMethod. */
@Serializable
public enum class M2RulesMutationReceiptRuleSubDeleteMethod(public val wireValue: String) {
    @SerialName("rule-sub.delete") RULE_SUB_DELETE("rule-sub.delete"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptRuleSubDeleteMethod> =
            values().associateBy(M2RulesMutationReceiptRuleSubDeleteMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptRuleSubDeleteMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptRuleSubDeleteOutcome. */
@Serializable
public enum class M2RulesMutationReceiptRuleSubDeleteOutcome(public val wireValue: String) {
    @SerialName("applied") APPLIED("applied"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptRuleSubDeleteOutcome> =
            values().associateBy(M2RulesMutationReceiptRuleSubDeleteOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptRuleSubDeleteOutcome? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptRuleSubUpdateApplyV1Method. */
@Serializable
public enum class M2RulesMutationReceiptRuleSubUpdateApplyV1Method(public val wireValue: String) {
    @SerialName("rule-sub.update.apply.v1") RULE_SUB_UPDATE_APPLY_V1("rule-sub.update.apply.v1"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptRuleSubUpdateApplyV1Method> =
            values().associateBy(M2RulesMutationReceiptRuleSubUpdateApplyV1Method::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptRuleSubUpdateApplyV1Method? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptRuleSubUpdateApplyV1Outcome. */
@Serializable
public enum class M2RulesMutationReceiptRuleSubUpdateApplyV1Outcome(public val wireValue: String) {
    @SerialName("applied") APPLIED("applied"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptRuleSubUpdateApplyV1Outcome> =
            values().associateBy(M2RulesMutationReceiptRuleSubUpdateApplyV1Outcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptRuleSubUpdateApplyV1Outcome? = BY_WIRE[value]
    }
}

@Serializable
public data class M2RuleSubUpdateApplyData(
    public val subscriptionId: Long,
    public val remoteDigest: String,
    public val appliedSourceIds: List<String>,
    public val skippedSourceIds: List<String>,
    public val updatedAt: Long,
)

/** Wire values of M2RulesMutationReceiptRejectedMethod. */
@Serializable
public enum class M2RulesMutationReceiptRejectedMethod(public val wireValue: String) {
    @SerialName("source.import") SOURCE_IMPORT("source.import"),
    @SerialName("source.update") SOURCE_UPDATE("source.update"),
    @SerialName("source.delete") SOURCE_DELETE("source.delete"),
    @SerialName("source.group.mutate") SOURCE_GROUP_MUTATE("source.group.mutate"),
    @SerialName("source.import.grouped") SOURCE_IMPORT_GROUPED("source.import.grouped"),
    @SerialName("rule-sub.put") RULE_SUB_PUT("rule-sub.put"),
    @SerialName("rule-sub.delete") RULE_SUB_DELETE("rule-sub.delete"),
    @SerialName("rule-sub.update.apply.v1") RULE_SUB_UPDATE_APPLY_V1("rule-sub.update.apply.v1"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptRejectedMethod> =
            values().associateBy(M2RulesMutationReceiptRejectedMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptRejectedMethod? = BY_WIRE[value]
    }
}

/** Wire values of M2RulesMutationReceiptRejectedOutcome. */
@Serializable
public enum class M2RulesMutationReceiptRejectedOutcome(public val wireValue: String) {
    @SerialName("rejected") REJECTED("rejected"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RulesMutationReceiptRejectedOutcome> =
            values().associateBy(M2RulesMutationReceiptRejectedOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RulesMutationReceiptRejectedOutcome? = BY_WIRE[value]
    }
}

@Serializable
public data class M2RulesMutationReceiptRejectedData(
    public val error: M2ProtocolError,
)

@Serializable
public data class M2ProtocolError(
    public val code: ReaderErrorCode,
    public val message: String,
    public val retryable: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val details: M2ProtocolErrorDetails? = null,
)

@Serializable
public data class M2ProtocolErrorDetails(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reason: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val category: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val domain: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val stage: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val httpStatus: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val originalPending: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val nonExecution: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val binding: M2ProtocolErrorDetailsBinding? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val host: M2ProtocolHostErrorDetails? = null,
)

@Serializable
public data class M2ProtocolErrorDetailsBinding(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val payloadFingerprint: String? = null,
)

@Serializable
public data class M2ProtocolHostErrorDetails(
    public val capability: ReaderHostCapability,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val requestId: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val diagnostics: M2HostErrorDiagnostics? = null,
)

@Serializable
public data class M2RulesMutationQueryParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expected: M2RulesMutationApplyParams? = null,
)

@Serializable
public data class M2RulesMutationQueryData(
    public val head: M2RulesMutationBinding?,
    public val receipt: M2RulesMutationReceipt?,
)

@Serializable
public data class M2ReadingEntrySnapshotParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val directoryTargetProof: M2DirectoryTargetProof? = null,
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val windowScalarLimit: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val positionContext: M2RemoteContentPositionContext? = null,
)

@Serializable(with = M2ReadingEntrySnapshotDataSerializer::class)
public sealed interface M2ReadingEntrySnapshotData

public object M2ReadingEntrySnapshotDataSerializer : JsonContentPolymorphicSerializer<M2ReadingEntrySnapshotData>(M2ReadingEntrySnapshotData::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2ReadingEntrySnapshotData> =
        when ((element as? JsonObject)?.get("kind")?.jsonPrimitive?.content) {
            "missing" -> M2ReadingEntrySnapshotDataMissing.serializer()
            "ready" -> M2ReadingEntrySnapshotDataReady.serializer()
            else -> throw SerializationException("Unknown M2ReadingEntrySnapshotData kind")
        }
}

@Serializable
public data class M2ReadingEntrySnapshotDataMissing(
    @Required
    public val kind: M2ReadingEntrySnapshotDataMissingKind = M2ReadingEntrySnapshotDataMissingKind.MISSING,
    public val sourceId: String,
    public val bookId: String,
    public val reason: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val pendingRestore: M2LocalPositionPendingRestoreData? = null,
) : M2ReadingEntrySnapshotData

@Serializable
public data class M2ReadingEntrySnapshotDataReady(
    @Required
    public val kind: M2ReadingEntrySnapshotDataReadyKind = M2ReadingEntrySnapshotDataReadyKind.READY,
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val chapterTitle: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val resumeOnly: Boolean? = null,
    public val content: String,
    public val blocks: List<M2ReadingDocumentBlockData>,
    public val positionScope: M2RemoteContentPositionScope,
    public val progress: M2ReadingProgressData?,
    public val pendingRestore: M2LocalPositionPendingRestoreData?,
    public val navigation: M2ReadingNavigation?,
    public val baseUrl: String?,
    public val contentFormatVersion: Long,
    public val contentRefreshRequired: Boolean,
    public val sourceCorrectionRequired: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imagePresentationVersion: String? = null,
    public val documentWindow: M2ReadingEntryWindow?,
) : M2ReadingEntrySnapshotData

/** Wire values of M2ReadingEntrySnapshotDataMissingKind. */
@Serializable
public enum class M2ReadingEntrySnapshotDataMissingKind(public val wireValue: String) {
    @SerialName("missing") MISSING("missing"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ReadingEntrySnapshotDataMissingKind> =
            values().associateBy(M2ReadingEntrySnapshotDataMissingKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ReadingEntrySnapshotDataMissingKind? = BY_WIRE[value]
    }
}

/** Wire values of M2ReadingEntrySnapshotDataReadyKind. */
@Serializable
public enum class M2ReadingEntrySnapshotDataReadyKind(public val wireValue: String) {
    @SerialName("ready") READY("ready"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ReadingEntrySnapshotDataReadyKind> =
            values().associateBy(M2ReadingEntrySnapshotDataReadyKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ReadingEntrySnapshotDataReadyKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2ReadingNavigation(
    public val revision: String,
    public val chapterCount: Long,
    public val readableChapterCount: Long,
    public val current: M2ReadingCatalogChapter,
    public val before: List<M2ReadingCatalogChapter>,
    public val after: List<M2ReadingCatalogChapter>,
)

@Serializable
public data class M2ReadingCatalogChapter(
    public val index: Long,
    public val position: Long,
    public val readablePosition: Long?,
    public val title: String,
    public val navigable: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val level: Long? = null,
)

@Serializable
public data class M2ReadingEntryWindow(
    public val startScalar: Long,
    public val endScalar: Long,
    public val totalScalars: Long,
    public val requestedScalar: Long,
)

@Serializable
public data class M2ReadingCatalogPageParams(
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val offset: Long? = null,
    public val limit: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val revision: String? = null,
)

@Serializable(with = M2ReadingCatalogPageDataSerializer::class)
public sealed interface M2ReadingCatalogPageData

public object M2ReadingCatalogPageDataSerializer : JsonContentPolymorphicSerializer<M2ReadingCatalogPageData>(M2ReadingCatalogPageData::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2ReadingCatalogPageData> =
        when ((element as? JsonObject)?.get("kind")?.jsonPrimitive?.content) {
            "missing" -> M2ReadingCatalogPageDataMissing.serializer()
            "changed" -> M2ReadingCatalogPageDataChanged.serializer()
            "ready" -> M2ReadingCatalogPageDataReady.serializer()
            else -> throw SerializationException("Unknown M2ReadingCatalogPageData kind")
        }
}

@Serializable
public data class M2ReadingCatalogPageDataMissing(
    @Required
    public val kind: M2ReadingCatalogPageDataMissingKind = M2ReadingCatalogPageDataMissingKind.MISSING,
    public val sourceId: String,
    public val bookId: String,
) : M2ReadingCatalogPageData

@Serializable
public data class M2ReadingCatalogPageDataChanged(
    @Required
    public val kind: M2ReadingCatalogPageDataChangedKind = M2ReadingCatalogPageDataChangedKind.CHANGED,
    public val sourceId: String,
    public val bookId: String,
    public val revision: String,
) : M2ReadingCatalogPageData

@Serializable
public data class M2ReadingCatalogPageDataReady(
    @Required
    public val kind: M2ReadingCatalogPageDataReadyKind = M2ReadingCatalogPageDataReadyKind.READY,
    public val sourceId: String,
    public val bookId: String,
    public val revision: String,
    public val offset: Long,
    public val chapterCount: Long,
    public val readableChapterCount: Long,
    public val entries: List<M2ReadingCatalogChapter>,
) : M2ReadingCatalogPageData

/** Wire values of M2ReadingCatalogPageDataMissingKind. */
@Serializable
public enum class M2ReadingCatalogPageDataMissingKind(public val wireValue: String) {
    @SerialName("missing") MISSING("missing"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ReadingCatalogPageDataMissingKind> =
            values().associateBy(M2ReadingCatalogPageDataMissingKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ReadingCatalogPageDataMissingKind? = BY_WIRE[value]
    }
}

/** Wire values of M2ReadingCatalogPageDataChangedKind. */
@Serializable
public enum class M2ReadingCatalogPageDataChangedKind(public val wireValue: String) {
    @SerialName("changed") CHANGED("changed"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ReadingCatalogPageDataChangedKind> =
            values().associateBy(M2ReadingCatalogPageDataChangedKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ReadingCatalogPageDataChangedKind? = BY_WIRE[value]
    }
}

/** Wire values of M2ReadingCatalogPageDataReadyKind. */
@Serializable
public enum class M2ReadingCatalogPageDataReadyKind(public val wireValue: String) {
    @SerialName("ready") READY("ready"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ReadingCatalogPageDataReadyKind> =
            values().associateBy(M2ReadingCatalogPageDataReadyKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ReadingCatalogPageDataReadyKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2ReadingDocumentWindowParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val startScalar: Long,
    public val scalarLimit: Long,
    public val positionContext: M2RemoteContentPositionContext,
)

@Serializable(with = M2ReadingDocumentWindowDataSerializer::class)
public sealed interface M2ReadingDocumentWindowData

public object M2ReadingDocumentWindowDataSerializer : JsonContentPolymorphicSerializer<M2ReadingDocumentWindowData>(M2ReadingDocumentWindowData::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2ReadingDocumentWindowData> =
        when ((element as? JsonObject)?.get("kind")?.jsonPrimitive?.content) {
            "missing" -> M2ReadingDocumentWindowDataMissing.serializer()
            "ready" -> M2ReadingDocumentWindowDataReady.serializer()
            else -> throw SerializationException("Unknown M2ReadingDocumentWindowData kind")
        }
}

@Serializable
public data class M2ReadingDocumentWindowDataMissing(
    @Required
    public val kind: M2ReadingDocumentWindowDataMissingKind = M2ReadingDocumentWindowDataMissingKind.MISSING,
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val reason: String,
) : M2ReadingDocumentWindowData

@Serializable
public data class M2ReadingDocumentWindowDataReady(
    @Required
    public val kind: M2ReadingDocumentWindowDataReadyKind = M2ReadingDocumentWindowDataReadyKind.READY,
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val positionScope: M2RemoteContentPositionScope,
    public val startScalar: Long,
    public val endScalar: Long,
    public val totalScalars: Long,
    public val hasMore: Boolean,
    public val content: String,
    public val blocks: List<M2ReadingDocumentBlockData>,
    public val baseUrl: String?,
    public val chapterTitle: String,
) : M2ReadingDocumentWindowData

/** Wire values of M2ReadingDocumentWindowDataMissingKind. */
@Serializable
public enum class M2ReadingDocumentWindowDataMissingKind(public val wireValue: String) {
    @SerialName("missing") MISSING("missing"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ReadingDocumentWindowDataMissingKind> =
            values().associateBy(M2ReadingDocumentWindowDataMissingKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ReadingDocumentWindowDataMissingKind? = BY_WIRE[value]
    }
}

/** Wire values of M2ReadingDocumentWindowDataReadyKind. */
@Serializable
public enum class M2ReadingDocumentWindowDataReadyKind(public val wireValue: String) {
    @SerialName("ready") READY("ready"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ReadingDocumentWindowDataReadyKind> =
            values().associateBy(M2ReadingDocumentWindowDataReadyKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ReadingDocumentWindowDataReadyKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceImageRequestParams(
    public val sourceId: String,
    public val imageUrl: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val baseUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val source: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedSourceVersion: String? = null,
)

@Serializable
public data class M2SourceImageRequestData(
    public val request: M2HostHttpRequest,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val coverDecodeJs: String? = null,
)

@Serializable(with = M2CacheClearParamsSerializer::class)
public sealed interface M2CacheClearParams

public object M2CacheClearParamsSerializer : JsonContentPolymorphicSerializer<M2CacheClearParams>(M2CacheClearParams::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2CacheClearParams> =
        when ((element as? JsonObject)?.get("scope")?.jsonPrimitive?.content) {
            "all" -> M2CacheClearParamsAll.serializer()
            "cache" -> M2CacheClearParamsCache.serializer()
            "book" -> M2CacheClearParamsBook.serializer()
            "chapter" -> M2CacheClearParamsChapter.serializer()
            else -> throw SerializationException("Unknown M2CacheClearParams kind")
        }
}

@Serializable
public data class M2CacheClearParamsAll(
    @Required
    public val scope: M2CacheClearParamsAllScope = M2CacheClearParamsAllScope.ALL,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
) : M2CacheClearParams

@Serializable
public data class M2CacheClearParamsCache(
    @Required
    public val scope: M2CacheClearParamsCacheScope = M2CacheClearParamsCacheScope.CACHE,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
) : M2CacheClearParams

@Serializable
public data class M2CacheClearParamsBook(
    @Required
    public val scope: M2CacheClearParamsBookScope = M2CacheClearParamsBookScope.BOOK,
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedCatalogVersion: String? = null,
) : M2CacheClearParams

@Serializable
public data class M2CacheClearParamsChapter(
    @Required
    public val scope: M2CacheClearParamsChapterScope = M2CacheClearParamsChapterScope.CHAPTER,
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
    public val chapterIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedCatalogVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedChapterId: String? = null,
) : M2CacheClearParams

/** Wire values of M2CacheClearParamsAllScope. */
@Serializable
public enum class M2CacheClearParamsAllScope(public val wireValue: String) {
    @SerialName("all") ALL("all"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheClearParamsAllScope> =
            values().associateBy(M2CacheClearParamsAllScope::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheClearParamsAllScope? = BY_WIRE[value]
    }
}

/** Wire values of M2CacheClearParamsCacheScope. */
@Serializable
public enum class M2CacheClearParamsCacheScope(public val wireValue: String) {
    @SerialName("cache") CACHE("cache"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheClearParamsCacheScope> =
            values().associateBy(M2CacheClearParamsCacheScope::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheClearParamsCacheScope? = BY_WIRE[value]
    }
}

/** Wire values of M2CacheClearParamsBookScope. */
@Serializable
public enum class M2CacheClearParamsBookScope(public val wireValue: String) {
    @SerialName("book") BOOK("book"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheClearParamsBookScope> =
            values().associateBy(M2CacheClearParamsBookScope::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheClearParamsBookScope? = BY_WIRE[value]
    }
}

/** Wire values of M2CacheClearParamsChapterScope. */
@Serializable
public enum class M2CacheClearParamsChapterScope(public val wireValue: String) {
    @SerialName("chapter") CHAPTER("chapter"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheClearParamsChapterScope> =
            values().associateBy(M2CacheClearParamsChapterScope::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheClearParamsChapterScope? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CacheClearData(
    public val scope: M2CacheClearScope,
    public val cacheEntriesRemoved: Long,
    public val chapterEntriesRemoved: Long,
    public val queueEntriesRemoved: Long,
    public val removedContentBytes: Long,
)

/** Wire values of M2CacheClearScope. */
@Serializable
public enum class M2CacheClearScope(public val wireValue: String) {
    @SerialName("all") ALL("all"),
    @SerialName("cache") CACHE("cache"),
    @SerialName("book") BOOK("book"),
    @SerialName("chapter") CHAPTER("chapter"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheClearScope> =
            values().associateBy(M2CacheClearScope::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheClearScope? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CacheClearOperationQueryParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expected: M2CacheClearParams? = null,
)

@Serializable
public data class M2CacheClearOperationQueryData(
    public val head: M2ReadingOperationBinding?,
    public val receipt: M2CacheClearOperationReceipt?,
)

@Serializable
public data class M2CacheClearOperationReceipt(
    public val binding: M2ReadingOperationBinding,
    public val phase: M2CacheClearOperationReceiptPhase,
    public val result: M2CacheClearData,
)

/** Wire values of M2CacheClearOperationReceiptPhase. */
@Serializable
public enum class M2CacheClearOperationReceiptPhase(public val wireValue: String) {
    @SerialName("committed") COMMITTED("committed"),
    @SerialName("settled") SETTLED("settled"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheClearOperationReceiptPhase> =
            values().associateBy(M2CacheClearOperationReceiptPhase::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheClearOperationReceiptPhase? = BY_WIRE[value]
    }
}

@Serializable
public data class M2BrowserInteractiveSmokeParams(
    @Required
    public val capability: M2BrowserInteractiveSmokeParamsCapability = M2BrowserInteractiveSmokeParamsCapability.BROWSER_INTERACTIVE,
    public val params: M2HostBrowserInteractiveRequest,
)

/** Wire values of M2BrowserInteractiveSmokeParamsCapability. */
@Serializable
public enum class M2BrowserInteractiveSmokeParamsCapability(public val wireValue: String) {
    @SerialName("browser.interactive") BROWSER_INTERACTIVE("browser.interactive"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BrowserInteractiveSmokeParamsCapability> =
            values().associateBy(M2BrowserInteractiveSmokeParamsCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BrowserInteractiveSmokeParamsCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2HostBrowserInteractiveRequest(
    public val url: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val title: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val awaitCompletion: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val refetchAfterSuccess: Boolean? = null,
)

@Serializable
public data class M2HostBrowserInteractiveResponse(
    public val accepted: Boolean,
    public val completed: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val finalUrl: String? = null,
)

@Serializable
public data class M2BrowserInteractiveCompleteParams(
    public val operationId: Long,
    public val result: M2HostBrowserInteractiveResponse,
)

@Serializable
public data class M2CaptchaVerifySmokeParams(
    @Required
    public val capability: M2CaptchaVerifySmokeParamsCapability = M2CaptchaVerifySmokeParamsCapability.CAPTCHA_VERIFY,
    public val params: M2HostCaptchaVerifyRequest,
)

/** Wire values of M2CaptchaVerifySmokeParamsCapability. */
@Serializable
public enum class M2CaptchaVerifySmokeParamsCapability(public val wireValue: String) {
    @SerialName("captcha.verify") CAPTCHA_VERIFY("captcha.verify"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CaptchaVerifySmokeParamsCapability> =
            values().associateBy(M2CaptchaVerifySmokeParamsCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CaptchaVerifySmokeParamsCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2HostCaptchaVerifyRequest(
    public val imageUrl: String,
)

@Serializable
public data class M2HostCaptchaVerifyResponse(
    public val code: String,
)

@Serializable
public data class M2CaptchaVerifyCompleteParams(
    public val operationId: Long,
    public val result: M2HostCaptchaVerifyResponse,
)

@Serializable
public data class M2SourceLoginInspectParams(
    public val sourceId: String,
)

@Serializable
public data class M2SourceLoginInspectData(
    public val sourceId: String,
    public val mode: M2SourceLoginInspectDataMode,
    public val fields: List<M2SourceLoginField>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val loginUrl: String? = null,
)

/** Wire values of M2SourceLoginInspectDataMode. */
@Serializable
public enum class M2SourceLoginInspectDataMode(public val wireValue: String) {
    @SerialName("form") FORM("form"),
    @SerialName("webview") WEBVIEW("webview"),
    @SerialName("none") NONE("none"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceLoginInspectDataMode> =
            values().associateBy(M2SourceLoginInspectDataMode::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceLoginInspectDataMode? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceLoginField(
    public val name: String,
    public val type: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val label: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val action: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val default: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val hint: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val options: List<String>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val countdown: Long? = null,
)

@Serializable
public data class M2SourceLoginSubmitParams(
    public val sourceId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val fields: Map<String, String>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val action: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val responseBody: String? = null,
)

@Serializable
public data class M2SourceLoginSubmitData(
    public val sourceId: String,
    public val mode: M2SourceLoginSubmitDataMode,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val request: M2HostHttpRequest? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val updatedLoginHeader: JsonElement? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val updatedLoginInfo: JsonElement? = null,
)

/** Wire values of M2SourceLoginSubmitDataMode. */
@Serializable
public enum class M2SourceLoginSubmitDataMode(public val wireValue: String) {
    @SerialName("form") FORM("form"),
    @SerialName("webview") WEBVIEW("webview"),
    @SerialName("none") NONE("none"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceLoginSubmitDataMode> =
            values().associateBy(M2SourceLoginSubmitDataMode::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceLoginSubmitDataMode? = BY_WIRE[value]
    }
}

@Serializable
public data class M2HttpExecuteHostRequest(
    public val protocolVersion: Long,
    public val requestId: Long,
    @Required
    public val type: M2HttpExecuteHostRequestType = M2HttpExecuteHostRequestType.HOST_REQUEST,
    public val operationId: Long,
    @Required
    public val capability: M2HttpExecuteHostRequestCapability = M2HttpExecuteHostRequestCapability.HTTP_EXECUTE,
    public val params: M2HostHttpRequest,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deliveryId: Long? = null,
)

/** Wire values of M2HttpExecuteHostRequestType. */
@Serializable
public enum class M2HttpExecuteHostRequestType(public val wireValue: String) {
    @SerialName("host.request") HOST_REQUEST("host.request"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2HttpExecuteHostRequestType> =
            values().associateBy(M2HttpExecuteHostRequestType::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2HttpExecuteHostRequestType? = BY_WIRE[value]
    }
}

/** Wire values of M2HttpExecuteHostRequestCapability. */
@Serializable
public enum class M2HttpExecuteHostRequestCapability(public val wireValue: String) {
    @SerialName("http.execute") HTTP_EXECUTE("http.execute"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2HttpExecuteHostRequestCapability> =
            values().associateBy(M2HttpExecuteHostRequestCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2HttpExecuteHostRequestCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CookieGetHostRequest(
    public val protocolVersion: Long,
    public val requestId: Long,
    @Required
    public val type: M2CookieGetHostRequestType = M2CookieGetHostRequestType.HOST_REQUEST,
    public val operationId: Long,
    @Required
    public val capability: M2CookieGetHostRequestCapability = M2CookieGetHostRequestCapability.COOKIE_GET,
    public val params: M2HostCookieGetRequest,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deliveryId: Long? = null,
)

/** Wire values of M2CookieGetHostRequestType. */
@Serializable
public enum class M2CookieGetHostRequestType(public val wireValue: String) {
    @SerialName("host.request") HOST_REQUEST("host.request"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CookieGetHostRequestType> =
            values().associateBy(M2CookieGetHostRequestType::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CookieGetHostRequestType? = BY_WIRE[value]
    }
}

/** Wire values of M2CookieGetHostRequestCapability. */
@Serializable
public enum class M2CookieGetHostRequestCapability(public val wireValue: String) {
    @SerialName("cookie.get") COOKIE_GET("cookie.get"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CookieGetHostRequestCapability> =
            values().associateBy(M2CookieGetHostRequestCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CookieGetHostRequestCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CookieSetHostRequest(
    public val protocolVersion: Long,
    public val requestId: Long,
    @Required
    public val type: M2CookieSetHostRequestType = M2CookieSetHostRequestType.HOST_REQUEST,
    public val operationId: Long,
    @Required
    public val capability: M2CookieSetHostRequestCapability = M2CookieSetHostRequestCapability.COOKIE_SET,
    public val params: M2HostCookieSetRequest,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deliveryId: Long? = null,
)

/** Wire values of M2CookieSetHostRequestType. */
@Serializable
public enum class M2CookieSetHostRequestType(public val wireValue: String) {
    @SerialName("host.request") HOST_REQUEST("host.request"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CookieSetHostRequestType> =
            values().associateBy(M2CookieSetHostRequestType::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CookieSetHostRequestType? = BY_WIRE[value]
    }
}

/** Wire values of M2CookieSetHostRequestCapability. */
@Serializable
public enum class M2CookieSetHostRequestCapability(public val wireValue: String) {
    @SerialName("cookie.set") COOKIE_SET("cookie.set"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CookieSetHostRequestCapability> =
            values().associateBy(M2CookieSetHostRequestCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CookieSetHostRequestCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2WebViewEvaluateJavaScriptHostRequest(
    public val protocolVersion: Long,
    public val requestId: Long,
    @Required
    public val type: M2WebViewEvaluateJavaScriptHostRequestType = M2WebViewEvaluateJavaScriptHostRequestType.HOST_REQUEST,
    public val operationId: Long,
    @Required
    public val capability: M2WebViewEvaluateJavaScriptHostRequestCapability = M2WebViewEvaluateJavaScriptHostRequestCapability.WEBVIEW_EVALUATE_JAVA_SCRIPT,
    public val params: M2HostWebViewEvaluateJavaScriptRequest,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deliveryId: Long? = null,
)

/** Wire values of M2WebViewEvaluateJavaScriptHostRequestType. */
@Serializable
public enum class M2WebViewEvaluateJavaScriptHostRequestType(public val wireValue: String) {
    @SerialName("host.request") HOST_REQUEST("host.request"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2WebViewEvaluateJavaScriptHostRequestType> =
            values().associateBy(M2WebViewEvaluateJavaScriptHostRequestType::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2WebViewEvaluateJavaScriptHostRequestType? = BY_WIRE[value]
    }
}

/** Wire values of M2WebViewEvaluateJavaScriptHostRequestCapability. */
@Serializable
public enum class M2WebViewEvaluateJavaScriptHostRequestCapability(public val wireValue: String) {
    @SerialName("webview.evaluateJavaScript") WEBVIEW_EVALUATE_JAVA_SCRIPT("webview.evaluateJavaScript"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2WebViewEvaluateJavaScriptHostRequestCapability> =
            values().associateBy(M2WebViewEvaluateJavaScriptHostRequestCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2WebViewEvaluateJavaScriptHostRequestCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2MediaDownloadHostRequest(
    public val protocolVersion: Long,
    public val requestId: Long,
    @Required
    public val type: M2MediaDownloadHostRequestType = M2MediaDownloadHostRequestType.HOST_REQUEST,
    public val operationId: Long,
    @Required
    public val capability: M2MediaDownloadHostRequestCapability = M2MediaDownloadHostRequestCapability.MEDIA_DOWNLOAD,
    public val params: M2HostMediaDownloadRequest,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deliveryId: Long? = null,
)

/** Wire values of M2MediaDownloadHostRequestType. */
@Serializable
public enum class M2MediaDownloadHostRequestType(public val wireValue: String) {
    @SerialName("host.request") HOST_REQUEST("host.request"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2MediaDownloadHostRequestType> =
            values().associateBy(M2MediaDownloadHostRequestType::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2MediaDownloadHostRequestType? = BY_WIRE[value]
    }
}

/** Wire values of M2MediaDownloadHostRequestCapability. */
@Serializable
public enum class M2MediaDownloadHostRequestCapability(public val wireValue: String) {
    @SerialName("media.download") MEDIA_DOWNLOAD("media.download"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2MediaDownloadHostRequestCapability> =
            values().associateBy(M2MediaDownloadHostRequestCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2MediaDownloadHostRequestCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2ProtocolErrorEvent(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deliveryId: Long? = null,
    public val protocolVersion: Long,
    public val requestId: Long,
    @Required
    public val type: M2ProtocolErrorEventType = M2ProtocolErrorEventType.ERROR,
    public val error: M2ProtocolError,
)

/** Wire values of M2ProtocolErrorEventType. */
@Serializable
public enum class M2ProtocolErrorEventType(public val wireValue: String) {
    @SerialName("error") ERROR("error"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ProtocolErrorEventType> =
            values().associateBy(M2ProtocolErrorEventType::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ProtocolErrorEventType? = BY_WIRE[value]
    }
}

@Serializable
public data class M2BrowserInteractiveHostRequest(
    public val protocolVersion: Long,
    public val requestId: Long,
    @Required
    public val type: M2BrowserInteractiveHostRequestType = M2BrowserInteractiveHostRequestType.HOST_REQUEST,
    public val operationId: Long,
    @Required
    public val capability: M2BrowserInteractiveHostRequestCapability = M2BrowserInteractiveHostRequestCapability.BROWSER_INTERACTIVE,
    public val params: M2HostBrowserInteractiveRequest,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deliveryId: Long? = null,
)

/** Wire values of M2BrowserInteractiveHostRequestType. */
@Serializable
public enum class M2BrowserInteractiveHostRequestType(public val wireValue: String) {
    @SerialName("host.request") HOST_REQUEST("host.request"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BrowserInteractiveHostRequestType> =
            values().associateBy(M2BrowserInteractiveHostRequestType::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BrowserInteractiveHostRequestType? = BY_WIRE[value]
    }
}

/** Wire values of M2BrowserInteractiveHostRequestCapability. */
@Serializable
public enum class M2BrowserInteractiveHostRequestCapability(public val wireValue: String) {
    @SerialName("browser.interactive") BROWSER_INTERACTIVE("browser.interactive"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BrowserInteractiveHostRequestCapability> =
            values().associateBy(M2BrowserInteractiveHostRequestCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BrowserInteractiveHostRequestCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CaptchaVerifyHostRequest(
    public val protocolVersion: Long,
    public val requestId: Long,
    @Required
    public val type: M2CaptchaVerifyHostRequestType = M2CaptchaVerifyHostRequestType.HOST_REQUEST,
    public val operationId: Long,
    @Required
    public val capability: M2CaptchaVerifyHostRequestCapability = M2CaptchaVerifyHostRequestCapability.CAPTCHA_VERIFY,
    public val params: M2HostCaptchaVerifyRequest,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deliveryId: Long? = null,
)

/** Wire values of M2CaptchaVerifyHostRequestType. */
@Serializable
public enum class M2CaptchaVerifyHostRequestType(public val wireValue: String) {
    @SerialName("host.request") HOST_REQUEST("host.request"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CaptchaVerifyHostRequestType> =
            values().associateBy(M2CaptchaVerifyHostRequestType::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CaptchaVerifyHostRequestType? = BY_WIRE[value]
    }
}

/** Wire values of M2CaptchaVerifyHostRequestCapability. */
@Serializable
public enum class M2CaptchaVerifyHostRequestCapability(public val wireValue: String) {
    @SerialName("captcha.verify") CAPTCHA_VERIFY("captcha.verify"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CaptchaVerifyHostRequestCapability> =
            values().associateBy(M2CaptchaVerifyHostRequestCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CaptchaVerifyHostRequestCapability? = BY_WIRE[value]
    }
}
