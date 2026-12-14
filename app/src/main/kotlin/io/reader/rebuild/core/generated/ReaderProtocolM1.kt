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

public object ReaderM1 {
    public val coreInfo: ReaderRPC<EmptyParams, CoreInfoData> = ReaderRPC(
        ReaderCommandMethod.CORE_INFO, EmptyParams.serializer(), CoreInfoData.serializer(),
    )
    public val runtimeStatus: ReaderRPC<RuntimeStatusParams, RuntimeStatusData> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_STATUS, RuntimeStatusParams.serializer(), RuntimeStatusData.serializer(),
    )
    public val runtimeSetHostCapabilities: ReaderRPC<RuntimeSetHostCapabilitiesParams, RuntimeSetHostCapabilitiesData> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_SET_HOST_CAPABILITIES, RuntimeSetHostCapabilitiesParams.serializer(), RuntimeSetHostCapabilitiesData.serializer(),
    )
    public val runtimeHostSmoke: ReaderRPC<M1HostSmokeParams, M1HostEchoData> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_HOST_SMOKE, M1HostSmokeParams.serializer(), M1HostEchoData.serializer(),
    )
    public val hostComplete: ReaderRPC<M1HostCompleteParams, EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_COMPLETE, M1HostCompleteParams.serializer(), EmptyParams.serializer(),
    )
    public val hostError: ReaderRPC<HostErrorParams, EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_ERROR, HostErrorParams.serializer(), EmptyParams.serializer(),
    )
    public val importParse: ReaderRPC<ImportLocalBookParseParams, ImportLocalBookParseData> = ReaderRPC(
        ReaderCommandMethod.IMPORT_PARSE, ImportLocalBookParseParams.serializer(), ImportLocalBookParseData.serializer(),
    )
    public val importPersist: ReaderRPC<ImportLocalBookPersistParams, ImportLocalBookPersistData> = ReaderRPC(
        ReaderCommandMethod.IMPORT_PERSIST, ImportLocalBookPersistParams.serializer(), ImportLocalBookPersistData.serializer(),
    )
    public val importRollback: ReaderRPC<ImportLocalBookRollbackParams, ImportLocalBookRollbackData> = ReaderRPC(
        ReaderCommandMethod.IMPORT_ROLLBACK, ImportLocalBookRollbackParams.serializer(), ImportLocalBookRollbackData.serializer(),
    )
    public val importFinalize: ReaderRPC<ImportLocalBookFinalizeParams, ImportLocalBookFinalizeData> = ReaderRPC(
        ReaderCommandMethod.IMPORT_FINALIZE, ImportLocalBookFinalizeParams.serializer(), ImportLocalBookFinalizeData.serializer(),
    )
    public val importTransactionQuery: ReaderRPC<ImportTransactionQueryParams, ImportTransactionQueryData> = ReaderRPC(
        ReaderCommandMethod.IMPORT_TRANSACTION_QUERY, ImportTransactionQueryParams.serializer(), ImportTransactionQueryData.serializer(),
    )
    public val bookshelfAdd: ReaderRPC<BookshelfAddParams, BookshelfAddData> = ReaderRPC(
        ReaderCommandMethod.BOOKSHELF_ADD, BookshelfAddParams.serializer(), BookshelfAddData.serializer(),
    )
    public val bookshelfList: ReaderRPC<BookshelfListParams, BookshelfListData> = ReaderRPC(
        ReaderCommandMethod.BOOKSHELF_LIST, BookshelfListParams.serializer(), BookshelfListData.serializer(),
    )
    public val bookshelfGet: ReaderRPC<BookshelfGetParams, BookshelfGetData> = ReaderRPC(
        ReaderCommandMethod.BOOKSHELF_GET, BookshelfGetParams.serializer(), BookshelfGetData.serializer(),
    )
    public val bookshelfBookUpdate: ReaderRPC<BookshelfBookUpdateParams, BookshelfBookUpdateData> = ReaderRPC(
        ReaderCommandMethod.BOOKSHELF_BOOK_UPDATE, BookshelfBookUpdateParams.serializer(), BookshelfBookUpdateData.serializer(),
    )
    public val localBookToc: ReaderRPC<LocalBookTocParams, LocalBookTocData> = ReaderRPC(
        ReaderCommandMethod.LOCAL_BOOK_TOC, LocalBookTocParams.serializer(), LocalBookTocData.serializer(),
    )
    public val localBookChapterContent: ReaderRPC<LocalBookChapterContentParams, LocalBookChapterContentData> = ReaderRPC(
        ReaderCommandMethod.LOCAL_BOOK_CHAPTER_CONTENT, LocalBookChapterContentParams.serializer(), LocalBookChapterContentData.serializer(),
    )
    public val localBookChapterPresentationV1: ReaderRPC<LocalBookChapterPresentationParams, LocalBookChapterPresentationData> = ReaderRPC(
        ReaderCommandMethod.LOCAL_BOOK_CHAPTER_PRESENTATION_V1, LocalBookChapterPresentationParams.serializer(), LocalBookChapterPresentationData.serializer(),
    )
    public val localBookPresentationKindV1: ReaderRPC<LocalBookTocParams, LocalBookPresentationKindData> = ReaderRPC(
        ReaderCommandMethod.LOCAL_BOOK_PRESENTATION_KIND_V1, LocalBookTocParams.serializer(), LocalBookPresentationKindData.serializer(),
    )
    public val readingProgressGet: ReaderRPC<TextReadingProgressGetParams, ReadingProgressGetData> = ReaderRPC(
        ReaderCommandMethod.READING_PROGRESS_GET, TextReadingProgressGetParams.serializer(), ReadingProgressGetData.serializer(),
    )
    public val readingProgressUpdate: ReaderRPC<TextReadingProgressUpdateParams, ReadingProgressUpdateData> = ReaderRPC(
        ReaderCommandMethod.READING_PROGRESS_UPDATE, TextReadingProgressUpdateParams.serializer(), ReadingProgressUpdateData.serializer(),
    )
    public val readingProgressOperationQuery: ReaderRPC<ReadingProgressOperationQueryParams, ReadingProgressOperationQueryData> = ReaderRPC(
        ReaderCommandMethod.READING_PROGRESS_OPERATION_QUERY, ReadingProgressOperationQueryParams.serializer(), ReadingProgressOperationQueryData.serializer(),
    )
    public val bookmarkCreate: ReaderRPC<BookmarkCreateParams, BookmarkCreateData> = ReaderRPC(
        ReaderCommandMethod.BOOKMARK_CREATE, BookmarkCreateParams.serializer(), BookmarkCreateData.serializer(),
    )
    public val bookmarkList: ReaderRPC<BookmarkListParams, BookmarkListData> = ReaderRPC(
        ReaderCommandMethod.BOOKMARK_LIST, BookmarkListParams.serializer(), BookmarkListData.serializer(),
    )
    public val bookmarkUpdate: ReaderRPC<BookmarkUpdateParams, BookmarkUpdateData> = ReaderRPC(
        ReaderCommandMethod.BOOKMARK_UPDATE, BookmarkUpdateParams.serializer(), BookmarkUpdateData.serializer(),
    )
    public val bookmarkDelete: ReaderRPC<BookmarkDeleteParams, BookmarkDeleteData> = ReaderRPC(
        ReaderCommandMethod.BOOKMARK_DELETE, BookmarkDeleteParams.serializer(), BookmarkDeleteData.serializer(),
    )
    public val bookmarkOperationQuery: ReaderRPC<BookmarkOperationQueryParams, BookmarkOperationQueryData> = ReaderRPC(
        ReaderCommandMethod.BOOKMARK_OPERATION_QUERY, BookmarkOperationQueryParams.serializer(), BookmarkOperationQueryData.serializer(),
    )
    public val runtimeHostSmokeTimeNow: ReaderRPC<M1TimeNowSmokeParams, HostTimeNowResponse> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_HOST_SMOKE, M1TimeNowSmokeParams.serializer(), HostTimeNowResponse.serializer(),
    )
    public val runtimeHostSmokeCookieGet: ReaderRPC<M1CookieGetSmokeParams, HostCookieGetResponse> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_HOST_SMOKE, M1CookieGetSmokeParams.serializer(), HostCookieGetResponse.serializer(),
    )
    public val hostCompleteTimeNow: ReaderRPC<M1HostTimeCompleteParams, EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_COMPLETE, M1HostTimeCompleteParams.serializer(), EmptyParams.serializer(),
    )
    public val bookshelfRemove: ReaderRPC<BookshelfRemoveParams, BookshelfRemoveData> = ReaderRPC(
        ReaderCommandMethod.BOOKSHELF_REMOVE, BookshelfRemoveParams.serializer(), BookshelfRemoveData.serializer(),
    )
    public val bookshelfRemoveBatch: ReaderRPC<BookshelfRemoveBatchParams, BookshelfRemoveBatchData> = ReaderRPC(
        ReaderCommandMethod.BOOKSHELF_REMOVE_BATCH, BookshelfRemoveBatchParams.serializer(), BookshelfRemoveBatchData.serializer(),
    )
    public val bookmarkOperationSettle: ReaderRPC<ReadingOperationBinding, BookmarkOperationReceipt> = ReaderRPC(
        ReaderCommandMethod.BOOKMARK_OPERATION_SETTLE, ReadingOperationBinding.serializer(), BookmarkOperationReceipt.serializer(),
    )
    public val readingProgressGetManga: ReaderRPC<MangaProgressGetParams, MangaProgressState> = ReaderRPC(
        ReaderCommandMethod.READING_PROGRESS_GET, MangaProgressGetParams.serializer(), MangaProgressState.serializer(),
    )
    public val readingProgressUpdateManga: ReaderRPC<MangaProgressUpdateParams, MangaProgressState> = ReaderRPC(
        ReaderCommandMethod.READING_PROGRESS_UPDATE, MangaProgressUpdateParams.serializer(), MangaProgressState.serializer(),
    )
}

@Serializable
public class EmptyParams

@Serializable
public data class CoreInfoData(
    public val abiVersion: Long,
    public val protocolVersion: Long,
    public val buildVersion: String,
    public val buildIdentity: CoreBuildIdentity,
    public val capabilities: List<String>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sqliteUserVersion: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val storageFormat: CoreStorageFormatInfo? = null,
)

@Serializable
public data class CoreBuildIdentity(
    public val schemaVersion: Long,
    public val buildId: String,
    public val gitCommit: String,
    public val gitDirty: Boolean,
    public val cargoLockSha256: String,
    public val protocolSha256: String,
    public val rustProfile: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val storageCompatibility: CoreBuildIdentityStorageCompatibility? = null,
)

@Serializable
public data class CoreBuildIdentityStorageCompatibility(
    public val sqliteMaxUserVersion: Long,
    public val sqliteStorageSourceSha256: String,
)

@Serializable
public data class CoreStorageFormatInfo(
    public val format: CoreStorageFormatInfoFormat,
    public val portableSnapshotSupported: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val capabilities: CoreStorageCapabilities? = null,
)

/** Wire values of CoreStorageFormatInfoFormat. */
@Serializable
public enum class CoreStorageFormatInfoFormat(public val wireValue: String) {
    @SerialName("legacy") LEGACY("legacy"),
    @SerialName("library47") LIBRARY47("library47"),
    @SerialName("library48") LIBRARY48("library48"),
    @SerialName("library49") LIBRARY49("library49"),
    @SerialName("library50") LIBRARY50("library50"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, CoreStorageFormatInfoFormat> =
            values().associateBy(CoreStorageFormatInfoFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): CoreStorageFormatInfoFormat? = BY_WIRE[value]
    }
}

@Serializable
public data class CoreStorageCapabilities(
    public val logicalExport: Boolean,
    public val logicalRestore: Boolean,
    public val legacyHostImport: Boolean,
    public val physicalBackup: Boolean,
    public val physicalRestore: Boolean,
    public val webdavConfigRestore: Boolean,
    public val activeLibrarySync: Boolean,
    public val logicalExportRequiresDataPreflight: Boolean,
    public val logicalRestoreRequiresCompleteCoverage: Boolean,
    public val resourceEvidenceOnly: Boolean,
    public val externalFilesIncluded: Boolean,
)

@Serializable
public data class RuntimeStatusParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val includeCapacity: Boolean? = null,
)

@Serializable
public data class RuntimeStatusData(
    public val activeRequestCount: Long,
    public val activeRequestIds: List<Long>,
    public val pendingHostOperationCount: Long,
    public val pendingHostOperations: List<PendingHostOperationStatus>,
    public val shuttingDown: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val capacity: RuntimeCapacityStatusData? = null,
)

@Serializable
public data class PendingHostOperationStatus(
    public val operationId: Long,
    public val requestId: Long,
    public val capability: ReaderHostCapability,
    public val state: String,
)

@Serializable
public data class RuntimeCapacityStatusData(
    public val current: RuntimeCapacityUsageData,
    public val peak: RuntimeCapacityUsageData,
)

@Serializable
public data class RuntimeCapacityUsageData(
    public val retainedRequestCount: Long,
    public val queuedCommandCount: Long,
    public val queuedInputBytes: Long,
    public val inputReservedBytes: Long,
    public val resultReservedBytes: Long,
    public val hostReservedBytes: Long,
    public val pendingDeliveryCount: Long,
    public val hostOperationCount: Long,
)

@Serializable
public data class RuntimeSetHostCapabilitiesParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val extensions: List<String>? = null,
    public val capabilities: List<ReaderHostCapability>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lanes: List<HostLane>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val platform: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val platformVersion: String? = null,
)

/** Wire values of HostLane. */
@Serializable
public enum class HostLane(public val wireValue: String) {
    @SerialName("anti_bot") ANTI_BOT("anti_bot"),
    @SerialName("login_cookie") LOGIN_COOKIE("login_cookie"),
    @SerialName("webview_render") WEBVIEW_RENDER("webview_render"),
    @SerialName("media_download") MEDIA_DOWNLOAD("media_download"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, HostLane> =
            values().associateBy(HostLane::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): HostLane? = BY_WIRE[value]
    }
}

@Serializable
public data class RuntimeSetHostCapabilitiesData(
    public val applied: Boolean,
    public val capabilities: Long,
    public val lanes: Long,
)

@Serializable
public data class M1HostSmokeParams(
    @Required
    public val capability: M1HostSmokeParamsCapability = M1HostSmokeParamsCapability.HOST_SMOKE_ECHO,
    public val params: M1HostSmokePayload,
)

/** Wire values of M1HostSmokeParamsCapability. */
@Serializable
public enum class M1HostSmokeParamsCapability(public val wireValue: String) {
    @SerialName("host.smoke.echo") HOST_SMOKE_ECHO("host.smoke.echo"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M1HostSmokeParamsCapability> =
            values().associateBy(M1HostSmokeParamsCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M1HostSmokeParamsCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M1HostSmokePayload(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val message: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val clock: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val timezone: String? = null,
)

@Serializable
public data class M1HostEchoData(
    public val message: String,
)

@Serializable
public data class M1HostCompleteParams(
    public val operationId: Long,
    public val result: M1HostEchoData,
)

@Serializable
public data class HostErrorParams(
    public val operationId: Long,
    public val error: ReaderCoreError,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val diagnostics: HostErrorDiagnostics? = null,
)

@Serializable
public data class HostErrorDiagnostics(
    public val code: HostErrorCode,
    public val phase: HostErrorPhase,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val message: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val details: JsonObject? = null,
)

/** Wire values of HostErrorCode. */
@Serializable
public enum class HostErrorCode(public val wireValue: String) {
    @SerialName("CAPABILITY_UNAVAILABLE") CAPABILITY_UNAVAILABLE("CAPABILITY_UNAVAILABLE"),
    @SerialName("PERMISSION_DENIED") PERMISSION_DENIED("PERMISSION_DENIED"),
    @SerialName("TIMEOUT") TIMEOUT("TIMEOUT"),
    @SerialName("NETWORK_ERROR") NETWORK_ERROR("NETWORK_ERROR"),
    @SerialName("TLS_ERROR") TLS_ERROR("TLS_ERROR"),
    @SerialName("HTTP_ERROR") HTTP_ERROR("HTTP_ERROR"),
    @SerialName("INVALID_RESPONSE") INVALID_RESPONSE("INVALID_RESPONSE"),
    @SerialName("CANCELLED") CANCELLED("CANCELLED"),
    @SerialName("CHALLENGE_REQUIRED") CHALLENGE_REQUIRED("CHALLENGE_REQUIRED"),
    @SerialName("INTERNAL") INTERNAL("INTERNAL"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, HostErrorCode> =
            values().associateBy(HostErrorCode::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): HostErrorCode? = BY_WIRE[value]
    }
}

/** Wire values of HostErrorPhase. */
@Serializable
public enum class HostErrorPhase(public val wireValue: String) {
    @SerialName("request") REQUEST("request"),
    @SerialName("transport") TRANSPORT("transport"),
    @SerialName("response") RESPONSE("response"),
    @SerialName("decode") DECODE("decode"),
    @SerialName("storage") STORAGE("storage"),
    @SerialName("runtime") RUNTIME("runtime"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, HostErrorPhase> =
            values().associateBy(HostErrorPhase::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): HostErrorPhase? = BY_WIRE[value]
    }
}

@Serializable
public data class ImportLocalBookParseParams(
    @Required
    public val kind: ImportLocalBookParseParamsKind = ImportLocalBookParseParamsKind.LOCAL_BOOK,
    public val input: LocalBookParseParams,
)

/** Wire values of ImportLocalBookParseParamsKind. */
@Serializable
public enum class ImportLocalBookParseParamsKind(public val wireValue: String) {
    @SerialName("localBook") LOCAL_BOOK("localBook"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ImportLocalBookParseParamsKind> =
            values().associateBy(ImportLocalBookParseParamsKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ImportLocalBookParseParamsKind? = BY_WIRE[value]
    }
}

@Serializable
public data class LocalBookParseParams(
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
public data class ImportLocalBookParseData(
    @Required
    public val kind: ImportLocalBookParseDataKind = ImportLocalBookParseDataKind.LOCAL_BOOK,
    public val preview: ImportLocalBookPreview,
)

/** Wire values of ImportLocalBookParseDataKind. */
@Serializable
public enum class ImportLocalBookParseDataKind(public val wireValue: String) {
    @SerialName("localBook") LOCAL_BOOK("localBook"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ImportLocalBookParseDataKind> =
            values().associateBy(ImportLocalBookParseDataKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ImportLocalBookParseDataKind? = BY_WIRE[value]
    }
}

@Serializable
public data class ImportLocalBookPreview(
    public val input: LocalBookParseParams,
    public val summary: LocalBookImportData,
    public val contentSha256: String,
)

@Serializable
public data class LocalBookImportData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val integrity: LocalBookIntegrity? = null,
    public val book: LocalBookImportBook,
    public val format: String,
    public val encoding: String,
    public val byteLen: Long,
    public val charLen: Long,
    public val chapterCount: Long,
    public val toc: List<BookTocEntryData>,
)

@Serializable
public data class LocalBookIntegrity(
    public val schemaVersion: Long,
    public val parserVersion: String,
    public val readability: LocalBookIntegrityReadability,
    public val sourceDocumentCount: Long,
    public val warnings: List<String>,
)

/** Wire values of LocalBookIntegrityReadability. */
@Serializable
public enum class LocalBookIntegrityReadability(public val wireValue: String) {
    @SerialName("complete") COMPLETE("complete"),
    @SerialName("recoverable") RECOVERABLE("recoverable"),
    @SerialName("metadataOnly") METADATA_ONLY("metadataOnly"),
    @SerialName("unreadable") UNREADABLE("unreadable"),
    @SerialName("unverified") UNVERIFIED("unverified"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, LocalBookIntegrityReadability> =
            values().associateBy(LocalBookIntegrityReadability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): LocalBookIntegrityReadability? = BY_WIRE[value]
    }
}

@Serializable
public data class LocalBookImportBook(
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
public data class BookTocEntryData(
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
public data class ImportLocalBookPersistParams(
    public val transactionId: String,
    public val parsed: ImportLocalBookParseData,
)

@Serializable
public data class ImportLocalBookPersistData(
    public val persisted: ImportLocalBookPersistedData,
    public val rollbackToken: ImportLocalBookRollbackToken,
)

@Serializable
public data class ImportLocalBookPersistedData(
    @Required
    public val kind: ImportLocalBookPersistedDataKind = ImportLocalBookPersistedDataKind.LOCAL_BOOK,
    public val `data`: LocalBookImportData,
)

/** Wire values of ImportLocalBookPersistedDataKind. */
@Serializable
public enum class ImportLocalBookPersistedDataKind(public val wireValue: String) {
    @SerialName("localBook") LOCAL_BOOK("localBook"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ImportLocalBookPersistedDataKind> =
            values().associateBy(ImportLocalBookPersistedDataKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ImportLocalBookPersistedDataKind? = BY_WIRE[value]
    }
}

@Serializable
public data class ImportLocalBookRollbackToken(
    @Required
    public val kind: ImportLocalBookRollbackTokenKind = ImportLocalBookRollbackTokenKind.LOCAL_BOOK,
    public val token: ImportRollbackTokenBody,
)

/** Wire values of ImportLocalBookRollbackTokenKind. */
@Serializable
public enum class ImportLocalBookRollbackTokenKind(public val wireValue: String) {
    @SerialName("localBook") LOCAL_BOOK("localBook"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ImportLocalBookRollbackTokenKind> =
            values().associateBy(ImportLocalBookRollbackTokenKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ImportLocalBookRollbackTokenKind? = BY_WIRE[value]
    }
}

@Serializable
public data class ImportRollbackTokenBody(
    public val transactionId: String,
    public val journal: JsonElement,
)

@Serializable
public data class ImportLocalBookRollbackParams(
    public val rollbackToken: ImportLocalBookRollbackToken,
)

@Serializable
public data class ImportLocalBookRollbackData(
    @Required
    public val kind: ImportLocalBookRollbackDataKind = ImportLocalBookRollbackDataKind.LOCAL_BOOK,
    public val `data`: ImportLocalBookRollbackDataData,
)

/** Wire values of ImportLocalBookRollbackDataKind. */
@Serializable
public enum class ImportLocalBookRollbackDataKind(public val wireValue: String) {
    @SerialName("localBook") LOCAL_BOOK("localBook"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ImportLocalBookRollbackDataKind> =
            values().associateBy(ImportLocalBookRollbackDataKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ImportLocalBookRollbackDataKind? = BY_WIRE[value]
    }
}

@Serializable
public data class ImportLocalBookRollbackDataData(
    @SerialName("book_id")
    public val bookId: String,
    public val restored: Boolean,
)

@Serializable
public data class ImportLocalBookFinalizeParams(
    public val rollbackToken: ImportLocalBookRollbackToken,
)

@Serializable
public data class ImportLocalBookFinalizeData(
    @Required
    public val kind: ImportLocalBookFinalizeDataKind = ImportLocalBookFinalizeDataKind.LOCAL_BOOK,
    public val `data`: ImportLocalBookFinalizeDataData,
)

/** Wire values of ImportLocalBookFinalizeDataKind. */
@Serializable
public enum class ImportLocalBookFinalizeDataKind(public val wireValue: String) {
    @SerialName("localBook") LOCAL_BOOK("localBook"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ImportLocalBookFinalizeDataKind> =
            values().associateBy(ImportLocalBookFinalizeDataKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ImportLocalBookFinalizeDataKind? = BY_WIRE[value]
    }
}

@Serializable
public data class ImportLocalBookFinalizeDataData(
    public val bookId: String,
    public val finalized: Boolean,
)

@Serializable
public data class ImportTransactionQueryParams(
    public val transactionId: String,
)

@Serializable
public data class ImportTransactionQueryData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val receipt: ImportTransactionReceiptData? = null,
)

@Serializable
public data class ImportTransactionReceiptData(
    public val transactionId: String,
    public val sourceId: String,
    public val bookId: String,
    public val status: ImportTransactionStatus,
    public val journalSha256: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val rollbackToken: ImportLocalBookRollbackToken? = null,
)

/** Wire values of ImportTransactionStatus. */
@Serializable
public enum class ImportTransactionStatus(public val wireValue: String) {
    @SerialName("committed") COMMITTED("committed"),
    @SerialName("rolledBack") ROLLED_BACK("rolledBack"),
    @SerialName("finalized") FINALIZED("finalized"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ImportTransactionStatus> =
            values().associateBy(ImportTransactionStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ImportTransactionStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class BookshelfAddParams(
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
    public val mangaFirstImage: MangaFirstImageReceipt? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val preparationRevision: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val requireReadable: Boolean? = null,
)

@Serializable
public data class MangaFirstImageReceipt(
    public val chapter: MangaChapterIdentity,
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
public data class MangaChapterIdentity(
    public val sourceId: String,
    public val bookId: String,
    public val chapterId: String,
)

@Serializable
public data class BookshelfAddData(
    public val sourceId: String,
    public val bookId: String,
    public val created: Boolean,
    public val addedAt: Long,
)

@Serializable
public data class BookshelfListParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val anchor: BookshelfGetParams? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val pageProjection: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val membershipOnly: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val projectionRevision: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val readingState: BookshelfListParamsReadingState? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceKind: BookshelfListParamsSourceKind? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentKind: BookshelfListParamsContentKind? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val group: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val keyword: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val hasReadingProgress: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sortBy: BookshelfListParamsSortBy? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sortDirection: BookshelfListParamsSortDirection? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val offset: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val limit: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val hasGroup: Boolean? = null,
)

@Serializable
public data class BookshelfGetParams(
    public val sourceId: String,
    public val bookId: String,
)

/** Wire values of BookshelfListParamsReadingState. */
@Serializable
public enum class BookshelfListParamsReadingState(public val wireValue: String) {
    @SerialName("all") ALL("all"),
    @SerialName("unread") UNREAD("unread"),
    @SerialName("reading") READING("reading"),
    @SerialName("finished") FINISHED("finished"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookshelfListParamsReadingState> =
            values().associateBy(BookshelfListParamsReadingState::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookshelfListParamsReadingState? = BY_WIRE[value]
    }
}

/** Wire values of BookshelfListParamsSourceKind. */
@Serializable
public enum class BookshelfListParamsSourceKind(public val wireValue: String) {
    @SerialName("all") ALL("all"),
    @SerialName("local") LOCAL("local"),
    @SerialName("online") ONLINE("online"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookshelfListParamsSourceKind> =
            values().associateBy(BookshelfListParamsSourceKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookshelfListParamsSourceKind? = BY_WIRE[value]
    }
}

/** Wire values of BookshelfListParamsContentKind. */
@Serializable
public enum class BookshelfListParamsContentKind(public val wireValue: String) {
    @SerialName("all") ALL("all"),
    @SerialName("text") TEXT("text"),
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookshelfListParamsContentKind> =
            values().associateBy(BookshelfListParamsContentKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookshelfListParamsContentKind? = BY_WIRE[value]
    }
}

/** Wire values of BookshelfListParamsSortBy. */
@Serializable
public enum class BookshelfListParamsSortBy(public val wireValue: String) {
    @SerialName("manual") MANUAL("manual"),
    @SerialName("addedAt") ADDED_AT("addedAt"),
    @SerialName("lastReadAt") LAST_READ_AT("lastReadAt"),
    @SerialName("title") TITLE("title"),
    @SerialName("author") AUTHOR("author"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookshelfListParamsSortBy> =
            values().associateBy(BookshelfListParamsSortBy::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookshelfListParamsSortBy? = BY_WIRE[value]
    }
}

/** Wire values of BookshelfListParamsSortDirection. */
@Serializable
public enum class BookshelfListParamsSortDirection(public val wireValue: String) {
    @SerialName("ascending") ASCENDING("ascending"),
    @SerialName("descending") DESCENDING("descending"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookshelfListParamsSortDirection> =
            values().associateBy(BookshelfListParamsSortDirection::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookshelfListParamsSortDirection? = BY_WIRE[value]
    }
}

@Serializable
public data class BookshelfListData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val offset: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val anchorFound: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val unfilteredTotal: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val unfilteredOnlineTotal: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val projectionRevision: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val changed: Boolean? = null,
    public val books: List<BookshelfEntryData>,
    public val total: Long,
)

@Serializable
public data class BookshelfEntryData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val readingPosition: BookshelfReadingPositionData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceName: String? = null,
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
    public val addedAt: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lastReadAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val group: String? = null,
    public val sortIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentKind: BookshelfEntryDataContentKind? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val unreadCount: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lastCheckAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val currentChapterTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val currentChapterIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterCount: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val readProgress: Long? = null,
)

@Serializable
public data class BookshelfReadingPositionData(
    public val chapterIndex: Long,
    public val chapterOffset: Long,
    public val updatedAt: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val locationRevision: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bodyVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val processingVersion: String? = null,
)

/** Wire values of BookshelfEntryDataContentKind. */
@Serializable
public enum class BookshelfEntryDataContentKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    @SerialName("manga") MANGA("manga"),
    @SerialName("audio") AUDIO("audio"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookshelfEntryDataContentKind> =
            values().associateBy(BookshelfEntryDataContentKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookshelfEntryDataContentKind? = BY_WIRE[value]
    }
}

@Serializable
public data class BookshelfGetData(
    public val book: BookshelfEntryData?,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val original: LocalBookOriginalData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val originalExpectation: LocalBookOriginalExpectationData? = null,
)

@Serializable
public data class LocalBookOriginalData(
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
public data class LocalBookOriginalExpectationData(
    public val schemaVersion: Long,
    public val original: LocalBookOriginalData,
    public val basis: String,
)

@Serializable
public data class BookshelfBookUpdateParams(
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val title: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val author: PatchField<String> = PatchField.Absent,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val coverUrl: PatchField<String> = PatchField.Absent,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val intro: PatchField<String> = PatchField.Absent,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val kind: PatchField<String> = PatchField.Absent,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lastChapter: PatchField<String> = PatchField.Absent,
)

@Serializable
public data class BookshelfBookUpdateData(
    public val book: BookshelfEntryData,
)

@Serializable
public data class LocalBookTocParams(
    public val bookId: String,
)

@Serializable
public data class LocalBookTocData(
    public val sourceId: String,
    public val bookId: String,
    public val toc: List<BookTocEntryData>,
)

@Serializable
public data class LocalBookChapterContentParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val directoryTargetProof: DirectoryTargetProof? = null,
    public val bookId: String,
    public val chapterIndex: Long,
)

@Serializable
public data class DirectoryTargetProof(
    public val sourceId: String,
    public val bookId: String,
    public val catalogRevision: String,
    public val structureRevision: String,
    public val nodeId: String,
    public val chapterIndex: Long,
    public val url: String,
)

@Serializable
public data class LocalBookChapterContentData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bodyVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val processingVersion: String? = null,
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val chapterTitle: String,
    public val content: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val blocks: List<ReadingDocumentBlockData>? = null,
)

@Serializable(with = ReadingDocumentBlockDataSerializer::class)
public sealed interface ReadingDocumentBlockData

public object ReadingDocumentBlockDataSerializer : JsonContentPolymorphicSerializer<ReadingDocumentBlockData>(ReadingDocumentBlockData::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ReadingDocumentBlockData> =
        when ((element as? JsonObject)?.get("kind")?.jsonPrimitive?.content) {
            "text" -> ReadingDocumentBlockDataText.serializer()
            "image" -> ReadingDocumentBlockDataImage.serializer()
            else -> throw SerializationException("Unknown ReadingDocumentBlockData kind")
        }
}

@Serializable
public data class ReadingDocumentBlockDataText(
    @Required
    public val kind: ReadingDocumentBlockDataTextKind = ReadingDocumentBlockDataTextKind.TEXT,
    public val text: String,
    public val startScalar: Long,
    public val endScalar: Long,
) : ReadingDocumentBlockData

/** Wire values of ReadingDocumentBlockDataTextKind. */
@Serializable
public enum class ReadingDocumentBlockDataTextKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ReadingDocumentBlockDataTextKind> =
            values().associateBy(ReadingDocumentBlockDataTextKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ReadingDocumentBlockDataTextKind? = BY_WIRE[value]
    }
}

@Serializable
public data class ReadingDocumentBlockDataImage(
    @Required
    public val kind: ReadingDocumentBlockDataImageKind = ReadingDocumentBlockDataImageKind.IMAGE,
    public val source: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imageWidthBasisPoints: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imageIntrinsicWidth: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imageIntrinsicHeight: Long? = null,
    public val startScalar: Long,
    public val endScalar: Long,
) : ReadingDocumentBlockData

/** Wire values of ReadingDocumentBlockDataImageKind. */
@Serializable
public enum class ReadingDocumentBlockDataImageKind(public val wireValue: String) {
    @SerialName("image") IMAGE("image"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ReadingDocumentBlockDataImageKind> =
            values().associateBy(ReadingDocumentBlockDataImageKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ReadingDocumentBlockDataImageKind? = BY_WIRE[value]
    }
}

@Serializable
public data class LocalBookChapterPresentationParams(
    public val bookId: String,
    public val chapterIndex: Long,
    public val localSourcePath: String,
)

@Serializable
public data class LocalBookChapterPresentationData(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val bodyVersion: String,
    public val processingVersion: String,
    public val entryPath: String,
    public val documentCanonicalContent: String,
    public val chapterStartScalar: Long,
    public val chapterEndScalar: Long,
)

@Serializable
public data class LocalBookPresentationKindData(
    @Required
    public val sourceId: LocalBookPresentationKindDataSourceId = LocalBookPresentationKindDataSourceId.LOCAL,
    public val bookId: String,
    public val kind: LocalBookPresentationKindDataKind,
    public val format: String,
    public val reimportRequired: Boolean,
)

/** Wire values of LocalBookPresentationKindDataSourceId. */
@Serializable
public enum class LocalBookPresentationKindDataSourceId(public val wireValue: String) {
    @SerialName("local") LOCAL("local"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, LocalBookPresentationKindDataSourceId> =
            values().associateBy(LocalBookPresentationKindDataSourceId::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): LocalBookPresentationKindDataSourceId? = BY_WIRE[value]
    }
}

/** Wire values of LocalBookPresentationKindDataKind. */
@Serializable
public enum class LocalBookPresentationKindDataKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    @SerialName("ebook") EBOOK("ebook"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, LocalBookPresentationKindDataKind> =
            values().associateBy(LocalBookPresentationKindDataKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): LocalBookPresentationKindDataKind? = BY_WIRE[value]
    }
}

@Serializable
public data class TextReadingProgressGetParams(
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceId: String? = null,
) : ReadingProgressGetParams

@Serializable
public data class ReadingProgressGetData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val progressRevision: String? = null,
    public val found: Boolean,
    public val progress: ReadingProgressData?,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val pendingRestore: LocalPositionPendingRestoreData? = null,
)

@Serializable
public data class ReadingProgressData(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val chapterOffset: Long,
    public val chapterProgress: Double,
    public val updatedAt: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deviceId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val locationRevision: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bodyVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val processingVersion: String? = null,
)

@Serializable
public data class LocalPositionPendingRestoreData(
    public val archiveIds: List<String>,
    public val progressEntries: Long,
    public val legacyProgressEntries: Long,
    public val historyEntries: Long,
    public val bookmarkEntries: Long,
    public val highlightEntries: Long,
    public val currentProgressUnverified: Boolean,
)

@Serializable
public data class TextReadingProgressUpdateParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val directoryTargetProof: DirectoryTargetProof? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedProgressRevision: String? = null,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deviceId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val updatedAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterOffset: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterProgress: Double? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val anchor: ReaderLocationAnchorData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val layout: ReaderLocationLayoutData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val locationRevision: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val transactionId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedBodyVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedProcessingVersion: String? = null,
) : ReadingProgressUpdateParams

@Serializable
public data class ReaderLocationAnchorData(
    public val chapterOffset: Long,
    public val chapterProgress: Double,
)

@Serializable
public data class ReaderLocationLayoutData(
    public val viewportWidth: Long,
    public val viewportHeight: Long,
    public val fontScale: Double,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lineHeight: Double? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val pageIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val pageCount: Long? = null,
)

@Serializable
public data class ReadingProgressUpdateData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val progressRevision: String? = null,
    public val bookId: String,
    public val sourceId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deviceId: String? = null,
    public val updatedAt: Long,
    public val chapterIndex: Long,
    public val chapterOffset: Long,
    public val chapterProgress: Double,
    public val stored: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val locationRevision: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val transactionId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceSwitchFinalized: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationReplayed: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bodyVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val processingVersion: String? = null,
)

@Serializable
public data class ReadingProgressOperationQueryParams(
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceId: String? = null,
    public val operationId: String,
)

@Serializable
public data class ReadingProgressOperationQueryData(
    public val status: ReadingProgressOperationStatus,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val receipt: ReadingProgressOperationReceipt? = null,
)

/** Wire values of ReadingProgressOperationStatus. */
@Serializable
public enum class ReadingProgressOperationStatus(public val wireValue: String) {
    @SerialName("committed") COMMITTED("committed"),
    @SerialName("not_found") NOT_FOUND("not_found"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ReadingProgressOperationStatus> =
            values().associateBy(ReadingProgressOperationStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ReadingProgressOperationStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class ReadingProgressOperationReceipt(
    public val sourceId: String,
    public val bookId: String,
    public val operationId: String,
    public val sequence: Long,
    public val committedRevision: String,
    public val committedAt: Long,
    public val result: ReadingProgressUpdateData,
)

@Serializable
public data class BookmarkCreateParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val time: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookName: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookAuthor: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterPos: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterName: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookText: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val content: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val positionScope: RemoteContentPositionScope? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
)

@Serializable
public data class RemoteContentPositionScope(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val bodyVersion: String,
    public val processingVersion: String,
)

@Serializable
public data class BookmarkCreateData(
    public val bookmark: BookmarkData,
)

@Serializable
public data class BookmarkData(
    public val time: Long,
    public val bookName: String,
    public val bookAuthor: String,
    public val chapterIndex: Long,
    public val chapterPos: Long,
    public val chapterName: String,
    public val bookText: String,
    public val content: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val positionScope: RemoteContentPositionScope? = null,
)

@Serializable
public data class BookmarkListParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookName: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookAuthor: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val query: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sortBy: BookmarkListParamsSortBy? = null,
)

/** Wire values of BookmarkListParamsSortBy. */
@Serializable
public enum class BookmarkListParamsSortBy(public val wireValue: String) {
    @SerialName("time") TIME("time"),
    @SerialName("bookLocation") BOOK_LOCATION("bookLocation"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookmarkListParamsSortBy> =
            values().associateBy(BookmarkListParamsSortBy::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookmarkListParamsSortBy? = BY_WIRE[value]
    }
}

@Serializable
public data class BookmarkListData(
    public val bookmarks: List<BookmarkData>,
)

@Serializable
public data class BookmarkUpdateParams(
    public val time: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookName: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookAuthor: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterPos: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterName: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookText: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val content: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val positionScope: RemoteContentPositionScope? = null,
)

@Serializable
public data class BookmarkUpdateData(
    public val bookmark: BookmarkData,
)

@Serializable
public data class BookmarkDeleteParams(
    public val time: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
)

@Serializable
public data class BookmarkDeleteData(
    public val time: Long,
    public val deleted: Boolean,
)

@Serializable
public data class BookmarkOperationQueryParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expected: BookmarkOperationExpected? = null,
)

@Serializable(with = BookmarkOperationExpectedSerializer::class)
public sealed interface BookmarkOperationExpected

public object BookmarkOperationExpectedSerializer : JsonContentPolymorphicSerializer<BookmarkOperationExpected>(BookmarkOperationExpected::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<BookmarkOperationExpected> =
        when ((element as? JsonObject)?.get("action")?.jsonPrimitive?.content) {
            "create" -> BookmarkOperationExpectedCreate.serializer()
            "delete" -> BookmarkOperationExpectedDelete.serializer()
            else -> throw SerializationException("Unknown BookmarkOperationExpected kind")
        }
}

@Serializable
public data class BookmarkOperationExpectedCreate(
    @Required
    public val action: BookmarkOperationExpectedCreateAction = BookmarkOperationExpectedCreateAction.CREATE,
    public val params: BookmarkCreateParams,
) : BookmarkOperationExpected

/** Wire values of BookmarkOperationExpectedCreateAction. */
@Serializable
public enum class BookmarkOperationExpectedCreateAction(public val wireValue: String) {
    @SerialName("create") CREATE("create"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookmarkOperationExpectedCreateAction> =
            values().associateBy(BookmarkOperationExpectedCreateAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookmarkOperationExpectedCreateAction? = BY_WIRE[value]
    }
}

@Serializable
public data class BookmarkOperationExpectedDelete(
    @Required
    public val action: BookmarkOperationExpectedDeleteAction = BookmarkOperationExpectedDeleteAction.DELETE,
    public val params: BookmarkDeleteParams,
) : BookmarkOperationExpected

/** Wire values of BookmarkOperationExpectedDeleteAction. */
@Serializable
public enum class BookmarkOperationExpectedDeleteAction(public val wireValue: String) {
    @SerialName("delete") DELETE("delete"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookmarkOperationExpectedDeleteAction> =
            values().associateBy(BookmarkOperationExpectedDeleteAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookmarkOperationExpectedDeleteAction? = BY_WIRE[value]
    }
}

@Serializable
public data class BookmarkOperationQueryData(
    public val head: ReadingOperationBinding?,
    public val receipt: BookmarkOperationReceipt?,
)

@Serializable
public data class ReadingOperationBinding(
    public val operationId: String,
    public val sequence: Long,
    public val payloadFingerprint: String,
)

@Serializable
public data class BookmarkOperationReceipt(
    public val binding: ReadingOperationBinding,
    public val phase: BookmarkOperationReceiptPhase,
    public val outcome: BookmarkOperationResult,
)

/** Wire values of BookmarkOperationReceiptPhase. */
@Serializable
public enum class BookmarkOperationReceiptPhase(public val wireValue: String) {
    @SerialName("committed") COMMITTED("committed"),
    @SerialName("settled") SETTLED("settled"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookmarkOperationReceiptPhase> =
            values().associateBy(BookmarkOperationReceiptPhase::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookmarkOperationReceiptPhase? = BY_WIRE[value]
    }
}

@Serializable(with = BookmarkOperationResultSerializer::class)
public sealed interface BookmarkOperationResult

public object BookmarkOperationResultSerializer : JsonContentPolymorphicSerializer<BookmarkOperationResult>(BookmarkOperationResult::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<BookmarkOperationResult> =
        when ((element as? JsonObject)?.get("action")?.jsonPrimitive?.content) {
            "create" -> BookmarkOperationResultCreate.serializer()
            "delete" -> BookmarkOperationResultDelete.serializer()
            else -> throw SerializationException("Unknown BookmarkOperationResult kind")
        }
}

@Serializable
public data class BookmarkOperationResultCreate(
    @Required
    public val action: BookmarkOperationResultCreateAction = BookmarkOperationResultCreateAction.CREATE,
    public val result: BookmarkCreateData,
) : BookmarkOperationResult

/** Wire values of BookmarkOperationResultCreateAction. */
@Serializable
public enum class BookmarkOperationResultCreateAction(public val wireValue: String) {
    @SerialName("create") CREATE("create"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookmarkOperationResultCreateAction> =
            values().associateBy(BookmarkOperationResultCreateAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookmarkOperationResultCreateAction? = BY_WIRE[value]
    }
}

@Serializable
public data class BookmarkOperationResultDelete(
    @Required
    public val action: BookmarkOperationResultDeleteAction = BookmarkOperationResultDeleteAction.DELETE,
    public val result: BookmarkDeleteData,
) : BookmarkOperationResult

/** Wire values of BookmarkOperationResultDeleteAction. */
@Serializable
public enum class BookmarkOperationResultDeleteAction(public val wireValue: String) {
    @SerialName("delete") DELETE("delete"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, BookmarkOperationResultDeleteAction> =
            values().associateBy(BookmarkOperationResultDeleteAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): BookmarkOperationResultDeleteAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M1TimeNowSmokeParams(
    @Required
    public val capability: M1TimeNowSmokeParamsCapability = M1TimeNowSmokeParamsCapability.TIME_NOW,
    public val params: HostTimeNowRequest,
)

/** Wire values of M1TimeNowSmokeParamsCapability. */
@Serializable
public enum class M1TimeNowSmokeParamsCapability(public val wireValue: String) {
    @SerialName("time.now") TIME_NOW("time.now"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M1TimeNowSmokeParamsCapability> =
            values().associateBy(M1TimeNowSmokeParamsCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M1TimeNowSmokeParamsCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class HostTimeNowRequest(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val clock: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val timezone: String? = null,
)

@Serializable
public data class HostTimeNowResponse(
    public val unixMillis: Long,
    public val iso8601: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val timezone: String? = null,
)

@Serializable
public data class M1CookieGetSmokeParams(
    @Required
    public val capability: M1CookieGetSmokeParamsCapability = M1CookieGetSmokeParamsCapability.COOKIE_GET,
    public val params: HostCookieGetRequest,
)

/** Wire values of M1CookieGetSmokeParamsCapability. */
@Serializable
public enum class M1CookieGetSmokeParamsCapability(public val wireValue: String) {
    @SerialName("cookie.get") COOKIE_GET("cookie.get"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M1CookieGetSmokeParamsCapability> =
            values().associateBy(M1CookieGetSmokeParamsCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M1CookieGetSmokeParamsCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class HostCookieGetRequest(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val url: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val domain: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val name: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sessionId: String? = null,
)

@Serializable
public data class HostCookieGetResponse(
    public val cookies: List<HostCookieRecord>,
)

@Serializable
public data class HostCookieRecord(
    public val name: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val `value`: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val domain: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val path: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expiresAt: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val httpOnly: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val secure: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sameSite: String? = null,
)

@Serializable
public data class M1HostTimeCompleteParams(
    public val operationId: Long,
    public val result: HostTimeNowResponse,
)

@Serializable
public data class BookshelfRemoveParams(
    public val sourceId: String,
    public val bookId: String,
)

@Serializable
public data class BookshelfRemoveData(
    public val removed: Boolean,
)

@Serializable
public data class BookshelfRemoveBatchParams(
    public val targets: List<BookshelfRemoveBatchTarget>,
)

@Serializable
public data class BookshelfRemoveBatchTarget(
    public val sourceId: String,
    public val bookId: String,
)

@Serializable
public data class BookshelfRemoveBatchData(
    public val requestedCount: Long,
    public val uniqueCount: Long,
    public val removedTargets: List<BookshelfRemoveBatchTarget>,
    public val missingTargets: List<BookshelfRemoveBatchTarget>,
    public val duplicateTargets: List<BookshelfRemoveBatchTarget>,
)

@Serializable
public data class MangaProgressGetParams(
    @Required
    public val kind: MangaProgressGetParamsKind = MangaProgressGetParamsKind.MANGA,
    public val sourceId: String,
    public val bookId: String,
) : ReadingProgressGetParams

/** Wire values of MangaProgressGetParamsKind. */
@Serializable
public enum class MangaProgressGetParamsKind(public val wireValue: String) {
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, MangaProgressGetParamsKind> =
            values().associateBy(MangaProgressGetParamsKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): MangaProgressGetParamsKind? = BY_WIRE[value]
    }
}

@Serializable
public data class MangaProgressState(
    public val token: MangaProgressToken,
    public val location: MangaLocation?,
)

@Serializable
public data class MangaProgressToken(
    public val epoch: Long,
    public val revision: Long,
)

@Serializable
public data class MangaLocation(
    @Required
    public val kind: MangaLocationKind = MangaLocationKind.MANGA,
    public val chapter: MangaChapterIdentity,
    public val manifestVersion: String,
    public val pageId: String,
    public val pageOrdinalFallback: Long,
    public val x: Double,
    public val y: Double,
    public val progressRevision: Long,
)

/** Wire values of MangaLocationKind. */
@Serializable
public enum class MangaLocationKind(public val wireValue: String) {
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, MangaLocationKind> =
            values().associateBy(MangaLocationKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): MangaLocationKind? = BY_WIRE[value]
    }
}

@Serializable
public data class MangaProgressUpdateParams(
    @Required
    public val kind: MangaProgressUpdateParamsKind = MangaProgressUpdateParamsKind.MANGA,
    public val location: MangaLocation,
    public val expectedEpoch: Long,
    public val expectedRevision: Long,
) : ReadingProgressUpdateParams

/** Wire values of MangaProgressUpdateParamsKind. */
@Serializable
public enum class MangaProgressUpdateParamsKind(public val wireValue: String) {
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, MangaProgressUpdateParamsKind> =
            values().associateBy(MangaProgressUpdateParamsKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): MangaProgressUpdateParamsKind? = BY_WIRE[value]
    }
}

@Serializable(with = ReadingProgressGetParamsSerializer::class)
public sealed interface ReadingProgressGetParams

public object ReadingProgressGetParamsSerializer : JsonContentPolymorphicSerializer<ReadingProgressGetParams>(ReadingProgressGetParams::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ReadingProgressGetParams> =
        when ((element as? JsonObject)?.get("kind")?.jsonPrimitive?.content) {
            null -> TextReadingProgressGetParams.serializer()
            "manga" -> MangaProgressGetParams.serializer()
            else -> throw SerializationException("Unknown ReadingProgressGetParams kind")
        }
}

@Serializable(with = ReadingProgressUpdateParamsSerializer::class)
public sealed interface ReadingProgressUpdateParams

public object ReadingProgressUpdateParamsSerializer : JsonContentPolymorphicSerializer<ReadingProgressUpdateParams>(ReadingProgressUpdateParams::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ReadingProgressUpdateParams> =
        when ((element as? JsonObject)?.get("kind")?.jsonPrimitive?.content) {
            null -> TextReadingProgressUpdateParams.serializer()
            "manga" -> MangaProgressUpdateParams.serializer()
            else -> throw SerializationException("Unknown ReadingProgressUpdateParams kind")
        }
}

@Serializable
public data class ReaderM1ErrorEvent(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deliveryId: Long? = null,
    public val protocolVersion: Long,
    public val requestId: Long,
    public val type: String,
    public val error: ReaderM1Error,
)

@Serializable
public data class ReaderM1Error(
    public val code: ReaderErrorCode,
    public val message: String,
    public val retryable: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val details: ReaderM1ErrorDetails? = null,
)

@Serializable
public data class ReaderM1ErrorDetails(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reason: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val host: ReaderM1HostErrorDetails? = null,
)

@Serializable
public data class ReaderM1HostErrorDetails(
    public val capability: ReaderHostCapability,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val requestId: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val diagnostics: HostErrorDiagnostics? = null,
)
