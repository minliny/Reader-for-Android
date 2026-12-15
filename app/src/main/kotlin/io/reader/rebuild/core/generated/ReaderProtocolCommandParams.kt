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

// Command params models: 249 definitions.
/** Params schema `BookChapterReviewParams` (7 declared properties). */
@Serializable
public data class BookChapterReviewParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterUrl: String? = null,
    public val reviewResponse: String? = null,
    public val reviewRequest: JsonElement? = null,
    public val source: JsonElement? = null,
    public val reviewUrl: String? = null,
)

/** Params schema `BookDetailParams` (7 declared properties). */
@Serializable
public data class BookDetailParams(
    public val sourceId: String,
    public val book: JsonElement,
    public val preparationRevision: Long? = null,
    public val detailResponse: String? = null,
    public val detailRequest: JsonElement? = null,
    public val source: JsonElement? = null,
    public val bookUrl: String? = null,
)

/** Params schema `BookHighlightCreateParams` (14 declared properties). */
@Serializable
public data class BookHighlightCreateParams(
    public val time: JsonElement? = null,
    public val bookUrl: String? = null,
    public val chapterUrl: String? = null,
    public val bookName: String? = null,
    public val bookAuthor: String? = null,
    public val chapterIndex: Long? = null,
    public val chapterPos: Long? = null,
    public val chapterPosEnd: Long? = null,
    public val layoutTitleLength: Long? = null,
    public val chapterName: String? = null,
    public val bookText: String? = null,
    public val style: String? = null,
    public val note: String? = null,
    public val positionScope: JsonElement? = null,
)

/** Params schema `BookHighlightUpdateParams` (14 declared properties). */
@Serializable
public data class BookHighlightUpdateParams(
    public val time: Long,
    public val bookUrl: String? = null,
    public val chapterUrl: JsonElement? = null,
    public val bookName: JsonElement? = null,
    public val bookAuthor: JsonElement? = null,
    public val chapterIndex: JsonElement? = null,
    public val chapterPos: JsonElement? = null,
    public val chapterPosEnd: JsonElement? = null,
    public val layoutTitleLength: JsonElement? = null,
    public val chapterName: JsonElement? = null,
    public val bookText: JsonElement? = null,
    public val style: JsonElement? = null,
    public val note: JsonElement? = null,
    public val positionScope: JsonElement? = null,
)

/** Params schema `BookSearchParams` (8 declared properties). */
@Serializable
public data class BookSearchParams(
    public val sourceId: String,
    public val searchResponse: String? = null,
    public val searchRequest: JsonElement? = null,
    public val source: JsonElement? = null,
    public val keyword: String? = null,
    public val page: Long? = null,
    public val pageReceipt: Boolean? = null,
    public val expectedSourceVersion: String? = null,
)

/** Params schema `BookTocParams` (8 declared properties). */
@Serializable
public data class BookTocParams(
    public val sourceId: String,
    public val bookId: String,
    public val preparationRevision: Long? = null,
    public val tocResponse: String? = null,
    public val tocRequest: JsonElement? = null,
    public val source: JsonElement? = null,
    public val tocUrl: String? = null,
    public val variables: JsonElement? = null,
)

/** Params schema `BookshelfGroupAssignParams` (3 declared properties). */
@Serializable
public data class BookshelfGroupAssignParams(
    public val sourceId: String,
    public val bookId: String,
    public val group: String,
)

/** Params schema `BookshelfManagementApplyParams` (3 declared properties). */
@Serializable
public data class BookshelfManagementApplyParams(
    public val operationId: String,
    public val sequence: Long,
    public val mutation: JsonElement,
)

/** Params schema `BookshelfManagementQueryParams` (2 declared properties). */
@Serializable
public data class BookshelfManagementQueryParams(
    public val operationId: JsonElement? = null,
    public val expected: JsonElement? = null,
)

/** Params schema `CacheBookPrefetchParams` (10 declared properties). */
@Serializable
public data class CacheBookPrefetchParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterRange: List<JsonElement>,
    public val preparationRevision: Long? = null,
    public val priority: Long? = null,
    public val requestedAt: Long? = null,
    public val contentKind: String? = null,
    public val operationId: String? = null,
    public val sequence: Long? = null,
    public val progressEvents: Boolean? = null,
)

/** Params schema `CacheBookStatusParams` (4 declared properties). */
@Serializable
public data class CacheBookStatusParams(
    public val sourceId: String,
    public val bookId: String,
    public val includeGlobalStats: Boolean? = null,
    public val includeChapterStates: Boolean? = null,
)

/** Params schema `CacheChapterMaterializationReportParams` (10 declared properties). */
@Serializable
public data class CacheChapterMaterializationReportParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val token: String,
    public val outcome: String,
    public val errorCode: String? = null,
    public val reportedAt: Long? = null,
    public val manga: JsonElement? = null,
    public val operationId: String? = null,
    public val sequence: Long? = null,
)

/** Params schema `CacheClearOperationQueryParams` (2 declared properties). */
@Serializable
public data class CacheClearOperationQueryParams(
    public val operationId: JsonElement? = null,
    public val expected: JsonElement? = null,
)

/** Params schema `CacheClearParams` has no declared properties. */
@Serializable
public object CacheClearParams

/** Params schema `CacheDownloadTaskParams` (6 declared properties). */
@Serializable
public data class CacheDownloadTaskParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val now: Long? = null,
    public val operationId: String? = null,
    public val sequence: Long? = null,
)

/** Params schema `CacheStorageCleanupOperationQueryParams` (1 declared properties). */
@Serializable
public data class CacheStorageCleanupOperationQueryParams(
    public val operationId: String,
)

/** Params schema `CacheStorageCleanupOperationSettleParams` (3 declared properties). */
@Serializable
public data class CacheStorageCleanupOperationSettleParams(
    public val operationId: String,
    public val sequence: Long,
    public val acknowledgedHostFiles: List<JsonElement>,
)

/** Params schema `CacheStorageParams` (12 declared properties). */
@Serializable
public data class CacheStorageParams(
    public val retainCompletedQueue: Boolean? = null,
    public val retainedChapters: List<JsonElement>? = null,
    public val protectedChapters: List<JsonElement>? = null,
    public val reason: String? = null,
    public val nowSeconds: JsonElement? = null,
    public val ttlSeconds: JsonElement? = null,
    public val capacityBytes: JsonElement? = null,
    public val hostImageChapters: List<JsonElement>? = null,
    public val completedQueueAfter: JsonElement? = null,
    public val contentScope: String? = null,
    public val operationId: String? = null,
    public val sequence: Long? = null,
)

/** Params schema `ChangeBookSourceParams` (4 declared properties). */
@Serializable
public data class ChangeBookSourceParams(
    public val sourceId: String,
    public val bookId: String,
    public val sourceIds: List<String>,
    public val keyword: String? = null,
)

/** Params schema `ChangeCoverParams` (3 declared properties). */
@Serializable
public data class ChangeCoverParams(
    public val sourceId: String,
    public val bookId: String,
    public val sourceIds: List<String>,
)

/** Params schema `ChapterContentParams` (16 declared properties). */
@Serializable
public data class ChapterContentParams(
    public val sourceId: String,
    public val bookId: String,
    public val directoryTargetProof: JsonElement? = null,
    public val preparationRevision: Long? = null,
    public val cacheOnly: Boolean? = null,
    public val forceRefresh: Boolean? = null,
    public val chapterTitle: String? = null,
    public val chapterIndex: Long? = null,
    public val chapterResponse: String? = null,
    public val chapterRequest: JsonElement? = null,
    public val jsRule: String? = null,
    public val source: JsonElement? = null,
    public val chapterUrl: String? = null,
    public val variables: JsonElement? = null,
    public val upgradeCachedContent: Boolean? = null,
    public val positionContext: JsonElement? = null,
)

/** Params schema `ChineseConversionPutParams` (1 declared properties). */
@Serializable
public data class ChineseConversionPutParams(
    public val mode: JsonElement,
)

/** Params schema `ContentEditDeleteParams` (3 declared properties). */
@Serializable
public data class ContentEditDeleteParams(
    public val editId: Long? = null,
    public val sourceId: String? = null,
    public val bookId: String? = null,
)

/** Params schema `ContentEditGetParams` (3 declared properties). */
@Serializable
public data class ContentEditGetParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
)

/** Params schema `ContentEditListParams` (2 declared properties). */
@Serializable
public data class ContentEditListParams(
    public val sourceId: String,
    public val bookId: String,
)

/** Params schema `ContentEditPutParams` (5 declared properties). */
@Serializable
public data class ContentEditPutParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val editedContent: String? = null,
    public val editedAt: Long? = null,
)

/** Params schema `DictRuleDeleteParams` (1 declared properties). */
@Serializable
public data class DictRuleDeleteParams(
    public val name: String,
)

/** Params schema `DictRulePutParams` (5 declared properties). */
@Serializable
public data class DictRulePutParams(
    public val name: String,
    public val urlRule: String? = null,
    public val showRule: String? = null,
    public val enabled: Boolean? = null,
    public val sortNumber: Long? = null,
)

/** Params schema `DictRuleQueryParams` (4 declared properties). */
@Serializable
public data class DictRuleQueryParams(
    public val ruleName: String,
    public val word: String,
    public val dictResponse: String? = null,
    public val dictRequest: JsonElement? = null,
)

/** Params schema `DirectoryRulesParamsV2` (3 declared properties). */
@Serializable
public data class DirectoryRulesParamsV2(
    public val sourceId: JsonElement,
    public val bookId: String,
    public val rules: List<JsonElement>,
)

/** Params schema `DirectoryRulesPrepareParamsV2` (3 declared properties). */
@Serializable
public data class DirectoryRulesPrepareParamsV2(
    public val sourceId: JsonElement,
    public val bookId: String,
    public val rules: List<JsonElement>? = null,
)

/** Params schema `DirectoryTargetResolveParamsV2` (6 declared properties). */
@Serializable
public data class DirectoryTargetResolveParamsV2(
    public val bookId: String,
    public val viewId: String,
    public val nodeId: String,
    public val sourceId: String,
    public val catalogRevision: String,
    public val structureRevision: String,
)

/** Params schema `DirectoryViewOpenParams` (8 declared properties). */
@Serializable
public data class DirectoryViewOpenParams(
    public val bookId: String,
    public val collapsedNodeIds: List<String>? = null,
    public val query: String? = null,
    public val descending: Boolean? = null,
    public val chapterIndex: Long? = null,
    public val chapterOffsetScalar: Long? = null,
    public val anchorNodeId: String? = null,
    public val limit: Long? = null,
)

/** Params schema `DirectoryViewOpenParamsV2` (9 declared properties). */
@Serializable
public data class DirectoryViewOpenParamsV2(
    public val bookId: String,
    public val sourceId: String,
    public val collapsedNodeIds: List<String>? = null,
    public val query: String? = null,
    public val descending: Boolean? = null,
    public val chapterIndex: Long? = null,
    public val chapterOffsetScalar: Long? = null,
    public val anchorNodeId: String? = null,
    public val limit: Long? = null,
)

/** Params schema `DirectoryViewPageParams` (4 declared properties). */
@Serializable
public data class DirectoryViewPageParams(
    public val bookId: String,
    public val viewId: String,
    public val offset: Long,
    public val limit: Long,
)

/** Params schema `DirectoryViewPageParamsV2` (7 declared properties). */
@Serializable
public data class DirectoryViewPageParamsV2(
    public val bookId: String,
    public val viewId: String,
    public val offset: Long,
    public val limit: Long,
    public val sourceId: String,
    public val catalogRevision: String,
    public val structureRevision: String,
)

/** Params schema `DirectoryViewTargetResolveParams` (3 declared properties). */
@Serializable
public data class DirectoryViewTargetResolveParams(
    public val bookId: String,
    public val viewId: String,
    public val nodeId: String,
)

/** Params schema `DownloadOperationQueryParams` (6 declared properties). */
@Serializable
public data class DownloadOperationQueryParams(
    public val sourceId: String,
    public val bookId: String,
    public val action: String,
    public val operationId: String? = null,
    public val expected: JsonElement? = null,
    public val chapterIndex: Long? = null,
)

/** Params schema `DownloadOperationSettleParams` (7 declared properties). */
@Serializable
public data class DownloadOperationSettleParams(
    public val operationId: String,
    public val sequence: Long,
    public val payloadFingerprint: String,
    public val sourceId: String,
    public val bookId: String,
    public val action: String,
    public val chapterIndex: Long? = null,
)

/** Params schema `HostBrowserInteractiveRequest` (4 declared properties). */
@Serializable
public data class HostBrowserInteractiveRequest(
    public val url: String,
    public val title: String? = null,
    public val awaitCompletion: Boolean? = null,
    public val refetchAfterSuccess: Boolean? = null,
)

/** Params schema `HostCacheGetRequest` (2 declared properties). */
@Serializable
public data class HostCacheGetRequest(
    public val namespace: String,
    public val key: String,
)

/** Params schema `HostCachePutRequest` (5 declared properties). */
@Serializable
public data class HostCachePutRequest(
    public val namespace: String,
    public val key: String,
    public val `value`: String? = null,
    public val valueBase64: String? = null,
    public val ttlMillis: Long? = null,
)

/** Params schema `HostCaptchaVerifyRequest` (1 declared properties). */
@Serializable
public data class HostCaptchaVerifyRequest(
    public val imageUrl: String,
)

/** Params schema `HostCompleteParams` (2 declared properties). */
@Serializable
public data class HostCompleteParams(
    public val operationId: Long,
    public val result: JsonElement,
)

/** Params schema `HostCookieSetRequest` (3 declared properties). */
@Serializable
public data class HostCookieSetRequest(
    public val cookie: JsonElement,
    public val url: String? = null,
    public val sessionId: String? = null,
)

/** Params schema `HostFileReadRequest` (4 declared properties). */
@Serializable
public data class HostFileReadRequest(
    public val path: String,
    public val encoding: String? = null,
    public val byteOffset: Long? = null,
    public val maxBytes: Long? = null,
)

/** Params schema `HostFileWriteRequest` (6 declared properties). */
@Serializable
public data class HostFileWriteRequest(
    public val path: String,
    public val content: String? = null,
    public val contentBase64: String? = null,
    public val encoding: String? = null,
    public val createDirectories: Boolean? = null,
    public val append: Boolean? = null,
)

/** Params schema `HostLogEmitRequest` (4 declared properties). */
@Serializable
public data class HostLogEmitRequest(
    public val level: JsonElement,
    public val message: String,
    public val target: String? = null,
    public val fields: JsonElement? = null,
)

/** Params schema `HostPersistenceGetRequest` (2 declared properties). */
@Serializable
public data class HostPersistenceGetRequest(
    public val namespace: String,
    public val key: String,
)

/** Params schema `HostPersistencePutRequest` (5 declared properties). */
@Serializable
public data class HostPersistencePutRequest(
    public val namespace: String,
    public val key: String,
    public val `value`: String? = null,
    public val valueBase64: String? = null,
    public val expectedRevision: String? = null,
)

/** Params schema `HostSmokeParams` (2 declared properties). */
@Serializable
public data class HostSmokeParams(
    public val capability: JsonElement? = null,
    public val params: JsonElement? = null,
)

/** Params schema `HostSourceActionRequest` (3 declared properties). */
@Serializable
public data class HostSourceActionRequest(
    public val action: String,
    public val message: String? = null,
    public val sourceId: String? = null,
)

/** Params schema `HostSystemInfoRequest` (1 declared properties). */
@Serializable
public data class HostSystemInfoRequest(
    public val keys: List<String>? = null,
)

/** Params schema `HostWebViewEvaluateJavaScriptRequest` (7 declared properties). */
@Serializable
public data class HostWebViewEvaluateJavaScriptRequest(
    public val document: JsonElement,
    public val javaScript: String,
    public val resourceUrlMatcherJavaScript: String? = null,
    public val headers: JsonElement? = null,
    public val settleDelayMillis: Long? = null,
    public val timeoutMillis: Long? = null,
    public val profileId: String? = null,
)

/** Params schema `HttpTtsImportParams` (2 declared properties). */
@Serializable
public data class HttpTtsImportParams(
    public val json: String,
    public val replaceExisting: Boolean? = null,
)

/** Params schema `ImportFinalizeParams` has no declared properties. */
@Serializable
public object ImportFinalizeParams

/** Params schema `ImportParseParams` has no declared properties. */
@Serializable
public object ImportParseParams

/** Params schema `ImportPersistParams` has no declared properties. */
@Serializable
public object ImportPersistParams

/** Params schema `ImportRollbackParams` has no declared properties. */
@Serializable
public object ImportRollbackParams

/** Params schema `LibraryPackageExportParams` (1 declared properties). */
@Serializable
public data class LibraryPackageExportParams(
    public val password: String,
)

/** Params schema `LibraryPackageInspectParams` (4 declared properties). */
@Serializable
public data class LibraryPackageInspectParams(
    public val content: String,
    public val password: String,
    public val includeLocalOriginals: Boolean? = null,
    public val includeSourceLibraryId: Boolean? = null,
)

/** Params schema `LibraryPackageRestoreApplyParams` (5 declared properties). */
@Serializable
public data class LibraryPackageRestoreApplyParams(
    public val operationId: String,
    public val packageSha256: String,
    public val password: String,
    public val content: String,
    public val quarantineRestoredRules: Boolean? = null,
)

/** Params schema `LibraryPackageRestoreStatusParams` (2 declared properties). */
@Serializable
public data class LibraryPackageRestoreStatusParams(
    public val operationId: String,
    public val packageSha256: String,
)

/** Params schema `LibraryResourceRestorePersistParams` (2 declared properties). */
@Serializable
public data class LibraryResourceRestorePersistParams(
    public val binding: JsonElement,
    public val parsed: JsonElement,
)

/** Params schema `LibraryResourceRestoreStatusParams` (1 declared properties). */
@Serializable
public data class LibraryResourceRestoreStatusParams(
    public val binding: JsonElement,
)

/** Params schema `LocalBookCatalogParams` (4 declared properties). */
@Serializable
public data class LocalBookCatalogParams(
    public val catalog: JsonElement,
    public val entry: JsonElement,
    public val chapters: List<JsonElement>? = null,
    public val resources: List<JsonElement>? = null,
)

/** Params schema `LocalBookContentMetricsParams` (1 declared properties). */
@Serializable
public data class LocalBookContentMetricsParams(
    public val bookId: String,
)

/** Params schema `LocalBookNavigationBackfillParams` (2 declared properties). */
@Serializable
public data class LocalBookNavigationBackfillParams(
    public val bookId: String,
    public val filePath: String,
)

/** Params schema `LocalBookPositionArchiveListParams` (3 declared properties). */
@Serializable
public data class LocalBookPositionArchiveListParams(
    public val bookId: String,
    public val offset: Long? = null,
    public val limit: Long? = null,
)

/** Params schema `MangaCacheClassifyBatchParams` (1 declared properties). */
@Serializable
public data class MangaCacheClassifyBatchParams(
    public val versions: List<JsonElement>,
)

/** Params schema `MangaCacheEvictParams` (2 declared properties). */
@Serializable
public data class MangaCacheEvictParams(
    public val nowSeconds: Long,
    public val ttlSeconds: Long,
)

/** Params schema `MangaCacheEvictionClaimParams` (4 declared properties). */
@Serializable
public data class MangaCacheEvictionClaimParams(
    public val chapter: JsonElement,
    public val manifestVersion: String,
    public val nowSeconds: Long? = null,
    public val ttlSeconds: Long? = null,
)

/** Params schema `MangaCacheEvictionCompleteParams` (2 declared properties). */
@Serializable
public data class MangaCacheEvictionCompleteParams(
    public val token: String,
    public val removed: Boolean,
)

/** Params schema `MangaCacheEvictionPendingParams` has no declared properties. */
@Serializable
public object MangaCacheEvictionPendingParams

/** Params schema `MangaCacheMaterializationAbortParams` (1 declared properties). */
@Serializable
public data class MangaCacheMaterializationAbortParams(
    public val token: String,
)

/** Params schema `MangaCacheMaterializationCompleteParams` (4 declared properties). */
@Serializable
public data class MangaCacheMaterializationCompleteParams(
    public val chapter: JsonElement,
    public val manifestVersion: String,
    public val token: String,
    public val resourceRefs: List<String>,
)

/** Params schema `MangaCacheMaterializationPrepareParams` (3 declared properties). */
@Serializable
public data class MangaCacheMaterializationPrepareParams(
    public val chapter: JsonElement,
    public val manifestVersion: String,
    public val intent: String,
)

/** Params schema `MangaCacheRecordReadParams` (3 declared properties). */
@Serializable
public data class MangaCacheRecordReadParams(
    public val chapter: JsonElement,
    public val manifestVersion: String,
    public val readAt: Long,
)

/** Params schema `MangaCacheVersionParams` (2 declared properties). */
@Serializable
public data class MangaCacheVersionParams(
    public val chapter: JsonElement,
    public val manifestVersion: String,
)

/** Params schema `MangaChapterGetParams` (8 declared properties). */
@Serializable
public data class MangaChapterGetParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val directoryTargetProof: JsonElement? = null,
    public val policy: String? = null,
    public val expectedManifestVersion: String? = null,
    public val preparationRevision: Long? = null,
    public val anchor: JsonElement? = null,
)

/** Params schema `MangaEntryGetParams` (4 declared properties). */
@Serializable
public data class MangaEntryGetParams(
    public val sourceId: String,
    public val bookId: String,
    public val directoryTargetProof: JsonElement? = null,
    public val chapterIndex: Long? = null,
)

/** Params schema `MangaPagesExtractParams` (8 declared properties). */
@Serializable
public data class MangaPagesExtractParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterTitle: String? = null,
    public val chapterResponse: String? = null,
    public val chapterRequest: JsonElement? = null,
    public val source: JsonElement? = null,
    public val chapterUrl: String? = null,
    public val variables: JsonElement? = null,
)

/** Params schema `MangaPagesWindowParams` (6 declared properties). */
@Serializable
public data class MangaPagesWindowParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterId: String,
    public val manifestVersion: String,
    public val start: Long,
    public val limit: Long,
)

/** Params schema `MangaResourceInspectParams` (3 declared properties). */
@Serializable
public data class MangaResourceInspectParams(
    public val transferId: String,
    public val sha256: String,
    public val bytes: Long,
)

/** Params schema `MangaResourcePrepareParams` (5 declared properties). */
@Serializable
public data class MangaResourcePrepareParams(
    public val chapter: JsonElement,
    public val manifestVersion: String,
    public val resourceRef: String,
    public val sourceRuleVersion: String,
    public val transferId: String,
)

/** Params schema `MangaRetentionGetParams` (1 declared properties). */
@Serializable
public data class MangaRetentionGetParams(
    public val chapter: JsonElement,
)

/** Params schema `MangaRetentionListParams` (2 declared properties). */
@Serializable
public data class MangaRetentionListParams(
    public val sourceId: String,
    public val bookId: String,
)

/** Params schema `MangaRetentionSetParams` (3 declared properties). */
@Serializable
public data class MangaRetentionSetParams(
    public val chapter: JsonElement,
    public val retain: Boolean,
    public val retainedAt: Long? = null,
)

/** Params schema `MangaSessionProtectParams` (2 declared properties). */
@Serializable
public data class MangaSessionProtectParams(
    public val chapters: List<JsonElement>,
    public val sessionEpoch: Long,
)

/** Params schema `MangaSessionReleaseParams` (2 declared properties). */
@Serializable
public data class MangaSessionReleaseParams(
    public val sessionEpoch: Long,
    public val expectedRuntimeEpoch: Long? = null,
)

/** Params schema `MangaSessionReplaceParams` (3 declared properties). */
@Serializable
public data class MangaSessionReplaceParams(
    public val chapters: List<JsonElement>,
    public val sessionEpoch: Long,
    public val expectedRuntimeEpoch: Long,
)

/** Params schema `MangaSessionRuntimeParams` has no declared properties. */
@Serializable
public object MangaSessionRuntimeParams

/** Params schema `MangaSourceSwitchOperationParams` (9 declared properties). */
@Serializable
public data class MangaSourceSwitchOperationParams(
    public val operationId: String,
    public val sequence: Long,
    public val fromSourceId: String,
    public val fromBookId: String,
    public val expectedFrom: JsonElement,
    public val expectedTarget: JsonElement,
    public val firstImage: JsonElement,
    public val targetPageOrdinal: Long,
    public val acceptApproximate: JsonElement,
)

/** Params schema `MangaSourceSwitchOperationQueryParams` (2 declared properties). */
@Serializable
public data class MangaSourceSwitchOperationQueryParams(
    public val operationId: String? = null,
    public val expected: JsonElement? = null,
)

/** Params schema `MangaSourceSwitchParams` (7 declared properties). */
@Serializable
public data class MangaSourceSwitchParams(
    public val fromSourceId: String,
    public val fromBookId: String,
    public val expectedFrom: JsonElement,
    public val expectedTarget: JsonElement,
    public val firstImage: JsonElement,
    public val targetPageOrdinal: Long,
    public val acceptApproximate: JsonElement,
)

/** Params schema `ProcessingSettingsGetParams` (2 declared properties). */
@Serializable
public data class ProcessingSettingsGetParams(
    public val sourceId: String,
    public val bookId: String,
)

/** Params schema `ProcessingSettingsPutParams` (5 declared properties). */
@Serializable
public data class ProcessingSettingsPutParams(
    public val sourceId: String,
    public val bookId: String,
    public val useReplace: Boolean? = null,
    public val reSegment: Boolean? = null,
    public val upRemoveSameTitle: Boolean? = null,
)

/** Params schema `ReadRecordAccumulateParams` (7 declared properties). */
@Serializable
public data class ReadRecordAccumulateParams(
    public val deviceId: String,
    public val bookName: String,
    public val elapsedMillis: Long,
    public val readAt: Long,
    public val author: String? = null,
    public val operationId: String? = null,
    public val sequence: Long? = null,
)

/** Params schema `ReadRecordClearParams` has no declared properties. */
@Serializable
public object ReadRecordClearParams

/** Params schema `ReadRecordCreateParams` (5 declared properties). */
@Serializable
public data class ReadRecordCreateParams(
    public val bookName: String,
    public val deviceId: String? = null,
    public val author: String? = null,
    public val readTime: Long? = null,
    public val lastRead: Long? = null,
)

/** Params schema `ReadRecordDeleteByBookParams` (1 declared properties). */
@Serializable
public data class ReadRecordDeleteByBookParams(
    public val bookName: String,
)

/** Params schema `ReadRecordDeleteParams` (2 declared properties). */
@Serializable
public data class ReadRecordDeleteParams(
    public val deviceId: String,
    public val bookName: String,
)

/** Params schema `ReadRecordListParams` (1 declared properties). */
@Serializable
public data class ReadRecordListParams(
    public val deviceId: String? = null,
)

/** Params schema `ReadRecordSummaryParams` (2 declared properties). */
@Serializable
public data class ReadRecordSummaryParams(
    public val query: String? = null,
    public val sortBy: String? = null,
)

/** Params schema `ReadRecordUpdateParams` (5 declared properties). */
@Serializable
public data class ReadRecordUpdateParams(
    public val deviceId: String,
    public val bookName: String,
    public val author: String? = null,
    public val readTime: Long? = null,
    public val lastRead: Long? = null,
)

/** Params schema `ReaderLocationResolveParams` (6 declared properties). */
@Serializable
public data class ReaderLocationResolveParams(
    public val bookId: String,
    public val chapterIndex: Long,
    public val anchor: JsonElement,
    public val layout: JsonElement,
    public val sourceId: String? = null,
    public val chapterTitle: String? = null,
)

/** Params schema `ReadingCatalogPageParams` (5 declared properties). */
@Serializable
public data class ReadingCatalogPageParams(
    public val sourceId: String,
    public val bookId: String,
    public val limit: Long,
    public val offset: Long? = null,
    public val revision: String? = null,
)

/** Params schema `ReadingDocumentWindowParams` (6 declared properties). */
@Serializable
public data class ReadingDocumentWindowParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val startScalar: Long,
    public val scalarLimit: Long,
    public val positionContext: JsonElement,
)

/** Params schema `ReadingEntryPrepareParams` (5 declared properties). */
@Serializable
public data class ReadingEntryPrepareParams(
    public val sourceId: String,
    public val bookId: String,
    public val neighborOffset: Long,
    public val localSourcePath: String? = null,
    public val chapterIndex: Long? = null,
)

/** Params schema `ReadingEntrySnapshotParams` (6 declared properties). */
@Serializable
public data class ReadingEntrySnapshotParams(
    public val sourceId: String,
    public val bookId: String,
    public val directoryTargetProof: JsonElement? = null,
    public val chapterIndex: Long? = null,
    public val windowScalarLimit: Long? = null,
    public val positionContext: JsonElement? = null,
)

/** Params schema `ReadingPreparationParams` (9 declared properties). */
@Serializable
public data class ReadingPreparationParams(
    public val action: String,
    public val sourceId: String? = null,
    public val bookId: String? = null,
    public val reason: String? = null,
    public val revision: Long? = null,
    public val blockReason: String? = null,
    public val pendingAdd: JsonElement? = null,
    public val offset: Long? = null,
    public val limit: Long? = null,
)

/** Params schema `ReplaceApplyParams` (4 declared properties). */
@Serializable
public data class ReplaceApplyParams(
    public val text: String,
    public val bookName: String,
    public val bookOrigin: String,
    public val target: String,
)

/** Params schema `ReplacePersistParams` has no declared properties. */
@Serializable
public object ReplacePersistParams

/** Params schema `ReplacePreviewParams` (4 declared properties). */
@Serializable
public data class ReplacePreviewParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val maxScalars: Long? = null,
)

/** Params schema `ReplaceRuleCreateParams` (14 declared properties). */
@Serializable
public data class ReplaceRuleCreateParams(
    public val id: Long? = null,
    public val name: String? = null,
    public val group: String? = null,
    public val pattern: String? = null,
    public val replacement: String? = null,
    public val scope: String? = null,
    public val scopeTitle: Boolean? = null,
    public val scopeSource: Boolean? = null,
    public val scopeContent: Boolean? = null,
    public val excludeScope: String? = null,
    public val isEnabled: Boolean? = null,
    public val isRegex: Boolean? = null,
    public val timeoutMillisecond: Long? = null,
    public val order: Long? = null,
)

/** Params schema `ReplaceRuleDeleteParams` (1 declared properties). */
@Serializable
public data class ReplaceRuleDeleteParams(
    public val id: Long,
)

/** Params schema `ReplaceRuleListParams` (1 declared properties). */
@Serializable
public data class ReplaceRuleListParams(
    public val enabledOnly: Boolean? = null,
)

/** Params schema `ReplaceRuleUpdateParams` (14 declared properties). */
@Serializable
public data class ReplaceRuleUpdateParams(
    public val id: Long,
    public val name: String? = null,
    public val group: String? = null,
    public val pattern: String? = null,
    public val replacement: String? = null,
    public val scope: String? = null,
    public val scopeTitle: Boolean? = null,
    public val scopeSource: Boolean? = null,
    public val scopeContent: Boolean? = null,
    public val excludeScope: String? = null,
    public val isEnabled: Boolean? = null,
    public val isRegex: Boolean? = null,
    public val timeoutMillisecond: Long? = null,
    public val order: Long? = null,
)

/** Params schema `ReplaceUndoParams` (1 declared properties). */
@Serializable
public data class ReplaceUndoParams(
    public val undoToken: JsonElement,
)

/** Params schema `ReplaceValidateParams` (3 declared properties). */
@Serializable
public data class ReplaceValidateParams(
    public val pattern: String,
    public val scope: List<String>,
    public val isRegex: Boolean? = null,
)

/** Params schema `RssFavoriteListParams` (2 declared properties). */
@Serializable
public data class RssFavoriteListParams(
    public val subscriptionId: String? = null,
    public val limit: Long? = null,
)

/** Params schema `RssItemReadParams` (3 declared properties). */
@Serializable
public data class RssItemReadParams(
    public val guid: String,
    public val read: Boolean,
    public val subscriptionId: String? = null,
)

/** Params schema `RssListParams` (4 declared properties). */
@Serializable
public data class RssListParams(
    public val xml: String,
    public val feedUrl: String? = null,
    public val unreadOnly: Boolean? = null,
    public val limit: Long? = null,
)

/** Params schema `RssParseParams` (2 declared properties). */
@Serializable
public data class RssParseParams(
    public val xml: String,
    public val feedUrl: String? = null,
)

/** Params schema `RssRefreshParams` (6 declared properties). */
@Serializable
public data class RssRefreshParams(
    public val subscriptionId: String,
    public val evaluatedAt: Long,
    public val enabled: Boolean? = null,
    public val updateIntervalMinutes: Long? = null,
    public val lastFetchedAt: Long? = null,
    public val forceRefresh: Boolean? = null,
)

/** Params schema `RssSourceExportParams` (1 declared properties). */
@Serializable
public data class RssSourceExportParams(
    public val exportedAt: Long? = null,
)

/** Params schema `RssSourceImportParams` (2 declared properties). */
@Serializable
public data class RssSourceImportParams(
    public val json: String,
    public val replaceExisting: Boolean? = null,
)

/** Params schema `RssSourcePutParams` (2 declared properties). */
@Serializable
public data class RssSourcePutParams(
    public val source: JsonElement,
    public val subscriptionId: String? = null,
)

/** Params schema `RssSubscriptionAddParams` (5 declared properties). */
@Serializable
public data class RssSubscriptionAddParams(
    public val subscriptionId: String,
    public val feedUrl: String,
    public val title: String? = null,
    public val siteUrl: String? = null,
    public val enabled: Boolean? = null,
)

/** Params schema `RssSubscriptionCreateParams` (3 declared properties). */
@Serializable
public data class RssSubscriptionCreateParams(
    public val feedUrl: String,
    public val title: String? = null,
    public val enabled: Boolean? = null,
)

/** Params schema `RssSubscriptionDeleteParams` (1 declared properties). */
@Serializable
public data class RssSubscriptionDeleteParams(
    public val subscriptionId: String,
)

/** Params schema `RssSubscriptionItemsParams` (3 declared properties). */
@Serializable
public data class RssSubscriptionItemsParams(
    public val subscriptionId: String,
    public val unreadOnly: Boolean? = null,
    public val limit: Long? = null,
)

/** Params schema `RssSubscriptionListParams` has no declared properties. */
@Serializable
public object RssSubscriptionListParams

/** Params schema `RssSubscriptionRefreshParams` (2 declared properties). */
@Serializable
public data class RssSubscriptionRefreshParams(
    public val subscriptionId: String,
    public val evaluatedAt: Long? = null,
)

/** Params schema `RssSubscriptionUpdateParams` (4 declared properties). */
@Serializable
public data class RssSubscriptionUpdateParams(
    public val subscriptionId: String,
    public val feedUrl: String? = null,
    public val title: String? = null,
    public val enabled: Boolean? = null,
)

/** Params schema `RuleBundleImportParams` (3 declared properties). */
@Serializable
public data class RuleBundleImportParams(
    public val json: String,
    public val replaceExisting: Boolean? = null,
    public val format: String? = null,
)

/** Params schema `RuleSubKeyParams` (1 declared properties). */
@Serializable
public data class RuleSubKeyParams(
    public val id: Long,
)

/** Params schema `RuleSubPutParams` (7 declared properties). */
@Serializable
public data class RuleSubPutParams(
    public val id: Long,
    public val name: String? = null,
    public val url: String? = null,
    public val type: Long? = null,
    public val customOrder: Long? = null,
    public val autoUpdate: Boolean? = null,
    public val update: Long? = null,
)

/** Params schema `RuleSubUpdatePreviewParams` (4 declared properties). */
@Serializable
public data class RuleSubUpdatePreviewParams(
    public val subscriptionId: Long,
    public val remoteJson: String,
    public val targetKind: String? = null,
    public val expected: JsonElement? = null,
)

/** Params schema `RulesMutationApplyParams` (3 declared properties). */
@Serializable
public data class RulesMutationApplyParams(
    public val operationId: String,
    public val sequence: Long,
    public val mutation: JsonElement,
)

/** Params schema `RulesMutationQueryParams` (2 declared properties). */
@Serializable
public data class RulesMutationQueryParams(
    public val operationId: JsonElement? = null,
    public val expected: JsonElement? = null,
)

/** Params schema `RuntimeCancelParams` (1 declared properties). */
@Serializable
public data class RuntimeCancelParams(
    public val requestId: Long,
)

/** Params schema `RuntimeShutdownParams` has no declared properties. */
@Serializable
public object RuntimeShutdownParams

/** Params schema `RuntimeStorageApplyParams` (2 declared properties). */
@Serializable
public data class RuntimeStorageApplyParams(
    public val manifest: JsonElement,
    public val payload: String,
)

/** Params schema `RuntimeStorageBackupCreateParams` has no declared properties. */
@Serializable
public object RuntimeStorageBackupCreateParams

/** Params schema `RuntimeStorageBackupRestoreParams` (4 declared properties). */
@Serializable
public data class RuntimeStorageBackupRestoreParams(
    public val operationId: String,
    public val backupId: String,
    public val expectedSha256: String,
    public val expectedLiveProof: JsonElement,
)

/** Params schema `RuntimeStorageBackupRestoreStatusParams` (2 declared properties). */
@Serializable
public data class RuntimeStorageBackupRestoreStatusParams(
    public val operationId: String,
    public val expectedLiveProof: JsonElement? = null,
)

/** Params schema `RuntimeStorageExportParams` has no declared properties. */
@Serializable
public object RuntimeStorageExportParams

/** Params schema `RuntimeStorageFlushParams` has no declared properties. */
@Serializable
public object RuntimeStorageFlushParams

/** Params schema `RuntimeStorageRestoreParams` has no declared properties. */
@Serializable
public object RuntimeStorageRestoreParams

/** Params schema `SearchBookBatchGetParams` (1 declared properties). */
@Serializable
public data class SearchBookBatchGetParams(
    public val identities: List<JsonElement>,
)

/** Params schema `SearchBookKeyParams` (2 declared properties). */
@Serializable
public data class SearchBookKeyParams(
    public val bookUrl: String,
    public val origin: String? = null,
)

/** Params schema `SearchBookListParams` (1 declared properties). */
@Serializable
public data class SearchBookListParams(
    public val origin: String? = null,
)

/** Params schema `SearchBookPutParams` (19 declared properties). */
@Serializable
public data class SearchBookPutParams(
    public val bookUrl: String,
    public val origin: String? = null,
    public val originName: String? = null,
    public val type: Long? = null,
    public val name: String? = null,
    public val author: String? = null,
    public val kind: String? = null,
    public val coverUrl: String? = null,
    public val intro: String? = null,
    public val wordCount: String? = null,
    public val latestChapterTitle: String? = null,
    public val tocUrl: String? = null,
    public val time: Long? = null,
    public val variable: String? = null,
    public val originOrder: Long? = null,
    public val chapterWordCountText: String? = null,
    public val chapterWordCount: Long? = null,
    public val respondTime: Long? = null,
    public val acquisition: JsonElement? = null,
)

/** Params schema `SearchBookRelatedParams` (6 declared properties). */
@Serializable
public data class SearchBookRelatedParams(
    public val mode: String? = null,
    public val identity: JsonElement? = null,
    public val name: String? = null,
    public val author: String? = null,
    public val limit: Long? = null,
    public val cursor: String? = null,
)

/** Params schema `SearchContentParams` (8 declared properties). */
@Serializable
public data class SearchContentParams(
    public val keyword: String,
    public val sourceId: String? = null,
    public val bookId: String? = null,
    public val maxResults: Long? = null,
    public val offset: Long? = null,
    public val useCursor: Boolean? = null,
    public val cursor: String? = null,
    public val closeCursor: Boolean? = null,
)

/** Params schema `SearchCoverParams` (3 declared properties). */
@Serializable
public data class SearchCoverParams(
    public val bookName: String,
    public val sourceIds: List<String>,
    public val author: String? = null,
)

/** Params schema `SearchHistoryAddParams` (1 declared properties). */
@Serializable
public data class SearchHistoryAddParams(
    public val keyword: String,
)

/** Params schema `SearchHistoryClearParams` has no declared properties. */
@Serializable
public object SearchHistoryClearParams

/** Params schema `SearchHistoryListParams` (1 declared properties). */
@Serializable
public data class SearchHistoryListParams(
    public val limit: Long? = null,
)

/** Params schema `SearchKeywordKeyParams` (1 declared properties). */
@Serializable
public data class SearchKeywordKeyParams(
    public val word: String,
)

/** Params schema `SearchKeywordPutParams` (3 declared properties). */
@Serializable
public data class SearchKeywordPutParams(
    public val word: String,
    public val usage: Long? = null,
    public val lastUseTime: Long? = null,
)

/** Params schema `SourceCheckEphemeralRunParams` (7 declared properties). */
@Serializable
public data class SourceCheckEphemeralRunParams(
    public val sources: List<JsonElement>,
    public val reportVersion: Long? = null,
    public val mode: String? = null,
    public val keyword: JsonElement? = null,
    public val keywordOverride: JsonElement? = null,
    public val timeoutMs: JsonElement? = null,
    public val levels: JsonElement? = null,
)

/** Params schema `SourceCheckParams` (5 declared properties). */
@Serializable
public data class SourceCheckParams(
    public val sourceIds: List<String>,
    public val keyword: String? = null,
    public val timeoutMs: Long? = null,
    public val levels: List<String>? = null,
    public val responses: List<JsonElement>? = null,
)

/** Params schema `SourceCheckReportClearParams` (1 declared properties). */
@Serializable
public data class SourceCheckReportClearParams(
    public val sourceIds: List<String>,
)

/** Params schema `SourceCheckRunParams` (7 declared properties). */
@Serializable
public data class SourceCheckRunParams(
    public val sourceIds: List<String>,
    public val reportVersion: String? = null,
    public val mode: String? = null,
    public val keyword: String? = null,
    public val keywordOverride: Boolean? = null,
    public val timeoutMs: Long? = null,
    public val levels: List<String>? = null,
)

/** Params schema `SourceDebugParams` (3 declared properties). */
@Serializable
public data class SourceDebugParams(
    public val sourceId: String,
    public val key: String? = null,
    public val responses: JsonElement? = null,
)

/** Params schema `SourceDeleteParams` (1 declared properties). */
@Serializable
public data class SourceDeleteParams(
    public val sourceIds: List<String>,
)

/** Params schema `SourceExploreKindsParams` (3 declared properties). */
@Serializable
public data class SourceExploreKindsParams(
    public val source: JsonElement? = null,
    public val sourceId: String? = null,
    public val exploreUrl: String? = null,
)

/** Params schema `SourceExploreParams` (6 declared properties). */
@Serializable
public data class SourceExploreParams(
    public val source: JsonElement? = null,
    public val sourceId: String? = null,
    public val url: String? = null,
    public val page: Long? = null,
    public val exploreResponse: String? = null,
    public val exploreRequest: JsonElement? = null,
)

/** Params schema `SourceExportParams` (3 declared properties). */
@Serializable
public data class SourceExportParams(
    public val sourceIds: List<String>? = null,
    public val format: String? = null,
    public val encryptKey: String? = null,
)

/** Params schema `SourceGroupCatalogParams` (1 declared properties). */
@Serializable
public data class SourceGroupCatalogParams(
    public val reportVersion: JsonElement,
)

/** Params schema `SourceImageRequestParams` (5 declared properties). */
@Serializable
public data class SourceImageRequestParams(
    public val sourceId: String,
    public val imageUrl: String,
    public val baseUrl: String? = null,
    public val source: JsonElement? = null,
    public val expectedSourceVersion: String? = null,
)

/** Params schema `SourceImportParams` (7 declared properties). */
@Serializable
public data class SourceImportParams(
    public val sourceId: String? = null,
    public val name: String? = null,
    public val baseUrl: String? = null,
    public val rules: JsonElement? = null,
    public val bookSource: JsonElement? = null,
    public val useSourceReplacement: Boolean? = null,
    public val expectedVersion: String? = null,
)

/** Params schema `SourceListParams` (5 declared properties). */
@Serializable
public data class SourceListParams(
    public val includeCheckReports: Boolean? = null,
    public val checkReportVersion: String? = null,
    public val sourceId: String? = null,
    public val enabledOnly: Boolean? = null,
    public val includeBookSource: Boolean? = null,
)

/** Params schema `SourceLoginInspectParams` (1 declared properties). */
@Serializable
public data class SourceLoginInspectParams(
    public val sourceId: String,
)

/** Params schema `SourceLoginSubmitParams` (4 declared properties). */
@Serializable
public data class SourceLoginSubmitParams(
    public val sourceId: String,
    public val fields: JsonElement? = null,
    public val action: String? = null,
    public val responseBody: String? = null,
)

/** Params schema `SourceSupplyParams` has no declared properties. */
@Serializable
public object SourceSupplyParams

/** Params schema `SourceSwitchCommitParams` (8 declared properties). */
@Serializable
public data class SourceSwitchCommitParams(
    public val from: JsonElement,
    public val target: JsonElement,
    public val newToc: List<JsonElement>,
    public val currentChapterTitle: String,
    public val currentChapterIndex: Long,
    public val updatedAt: Long,
    public val operationId: String? = null,
    public val sequence: Long? = null,
)

/** Params schema `SourceSwitchTransactionParams` (3 declared properties). */
@Serializable
public data class SourceSwitchTransactionParams(
    public val transactionId: String,
    public val operationId: String? = null,
    public val sequence: Long? = null,
)

/** Params schema `SourceSwitchTransactionQueryParams` (4 declared properties). */
@Serializable
public data class SourceSwitchTransactionQueryParams(
    public val operationId: String,
    public val expected: JsonElement? = null,
    public val expectedStage: JsonElement? = null,
    public val expectedCanonical: JsonElement? = null,
)

/** Params schema `SourceUpdateParams` (3 declared properties). */
@Serializable
public data class SourceUpdateParams(
    public val sourceId: String,
    public val enabled: Boolean,
    public val expectedSourceVersion: String? = null,
)

/** Params schema `SyncBackupAutoDecisionParams` (3 declared properties). */
@Serializable
public data class SyncBackupAutoDecisionParams(
    public val enabled: Boolean,
    public val evaluatedAt: Long,
    public val lastBackupAt: Long? = null,
)

/** Params schema `SyncBackupContentPlanParams` (1 declared properties). */
@Serializable
public data class SyncBackupContentPlanParams(
    public val request: JsonElement,
)

/** Params schema `SyncBackupParams` (2 declared properties). */
@Serializable
public data class SyncBackupParams(
    public val `package`: JsonElement,
    public val policy: JsonElement,
)

/** Params schema `SyncBackupRestoreScopePlanParams` (1 declared properties). */
@Serializable
public data class SyncBackupRestoreScopePlanParams(
    public val request: JsonElement,
)

/** Params schema `SyncBackupRetentionParams` (4 declared properties). */
@Serializable
public data class SyncBackupRetentionParams(
    public val config: JsonElement,
    public val preservingBackupId: String,
    public val evaluatedAt: Long,
    public val candidates: List<JsonElement>? = null,
)

/** Params schema `SyncConflictResolveParams` (6 declared properties). */
@Serializable
public data class SyncConflictResolveParams(
    public val local: JsonElement,
    public val remote: JsonElement,
    public val resolutions: List<JsonElement>,
    public val mergedSnapshotId: String? = null,
    public val mergedDeviceId: String? = null,
    public val mergedCreatedAt: Long? = null,
)

/** Params schema `SyncMergeParams` (5 declared properties). */
@Serializable
public data class SyncMergeParams(
    public val local: JsonElement,
    public val remote: JsonElement,
    public val mergedSnapshotId: String? = null,
    public val mergedDeviceId: String? = null,
    public val mergedCreatedAt: Long? = null,
)

/** Params schema `SyncWebDavBackupReceiptQueryParams` (3 declared properties). */
@Serializable
public data class SyncWebDavBackupReceiptQueryParams(
    public val transactionId: String,
    public val auth: String? = null,
    public val response: JsonElement? = null,
)

/** Params schema `SyncWebDavBackupRetentionSkipParams` (2 declared properties). */
@Serializable
public data class SyncWebDavBackupRetentionSkipParams(
    public val transactionId: String,
    public val response: JsonElement? = null,
)

/** Params schema `SyncWebDavDirectoryListPlanParams` (3 declared properties). */
@Serializable
public data class SyncWebDavDirectoryListPlanParams(
    public val baseUrl: String,
    public val directory: String,
    public val auth: String? = null,
)

/** Params schema `SyncWebDavMultistatusParseParams` (1 declared properties). */
@Serializable
public data class SyncWebDavMultistatusParseParams(
    public val response: JsonElement,
)

/** Params schema `SyncWebDavPlanParams` (3 declared properties). */
@Serializable
public data class SyncWebDavPlanParams(
    public val baseUrl: String,
    public val auth: String? = null,
    public val requests: List<JsonElement>? = null,
)

/** Params schema `SyncWebDavProgressMergeParams` (3 declared properties). */
@Serializable
public data class SyncWebDavProgressMergeParams(
    public val localRecords: List<JsonElement>,
    public val remoteRecords: List<JsonElement>,
    public val config: JsonElement,
)

/** Params schema `SyncWebDavProgressPushPlanParams` (3 declared properties). */
@Serializable
public data class SyncWebDavProgressPushPlanParams(
    public val localRecords: List<JsonElement>,
    public val remoteRecords: List<JsonElement>,
    public val conflictPolicy: String,
)

/** Params schema `SyncWebDavRemoteBookLocalImportPlanParams` (2 declared properties). */
@Serializable
public data class SyncWebDavRemoteBookLocalImportPlanParams(
    public val book: JsonElement,
    public val downloadedByteCount: Long,
)

/** Params schema `SyncWebDavRemoteBookPlanParams` (1 declared properties). */
@Serializable
public data class SyncWebDavRemoteBookPlanParams(
    public val request: JsonElement,
)

/** Params schema `SyncWebDavRemoteBookResultParams` (1 declared properties). */
@Serializable
public data class SyncWebDavRemoteBookResultParams(
    public val request: JsonElement,
)

/** Params schema `SyncWebDavTransactionAbortParams` (2 declared properties). */
@Serializable
public data class SyncWebDavTransactionAbortParams(
    public val transactionId: String,
    public val publisherUndispatched: Boolean? = null,
)

/** Params schema `SyncWebDavTransactionAdvanceParams` (2 declared properties). */
@Serializable
public data class SyncWebDavTransactionAdvanceParams(
    public val transactionId: String,
    public val responses: List<JsonElement>,
)

/** Params schema `SyncWebDavTransactionCommitParams` (4 declared properties). */
@Serializable
public data class SyncWebDavTransactionCommitParams(
    public val transactionId: String,
    public val appliedChecksum: String,
    public val hostConfigApplied: Boolean? = null,
    public val queryOnly: Boolean? = null,
)

/** Params schema `SyncWebDavTransactionResolveParams` (2 declared properties). */
@Serializable
public data class SyncWebDavTransactionResolveParams(
    public val transactionId: String,
    public val choice: String,
)

/** Params schema `SyncWebDavTransactionStartParams` (10 declared properties). */
@Serializable
public data class SyncWebDavTransactionStartParams(
    public val operation: String,
    public val baseUrl: String,
    public val directory: String,
    public val systemScheme: String? = null,
    public val hostConfig: JsonElement? = null,
    public val auth: String? = null,
    public val encryptionKey: String? = null,
    public val maxBackups: Long? = null,
    public val maxAgeDays: Long? = null,
    public val operationId: String? = null,
)

/** Params schema `TtsChapterPlanParams` (3 declared properties). */
@Serializable
public data class TtsChapterPlanParams(
    public val chapter: JsonElement,
    public val drainBehavior: JsonElement? = null,
    public val nextChapter: JsonElement? = null,
)

/** Params schema `TtsConfigPutParams` (5 declared properties). */
@Serializable
public data class TtsConfigPutParams(
    public val rate: Long,
    public val pitch: Long,
    public val followSys: Boolean,
    public val engine: String? = null,
    public val ratePercent: Long? = null,
)

/** Params schema `TtsQueueNextParams` (1 declared properties). */
@Serializable
public data class TtsQueueNextParams(
    public val chapter: JsonElement,
)

/** Params schema `TtsQueuePauseParams` (1 declared properties). */
@Serializable
public data class TtsQueuePauseParams(
    public val chapter: JsonElement,
)

/** Params schema `TtsQueuePlayParams` (2 declared properties). */
@Serializable
public data class TtsQueuePlayParams(
    public val plan: JsonElement,
    public val startSliceIndex: Long? = null,
)

/** Params schema `TtsQueuePrevParams` (1 declared properties). */
@Serializable
public data class TtsQueuePrevParams(
    public val chapter: JsonElement,
)

/** Params schema `TtsQueueReportCallbackParams` (6 declared properties). */
@Serializable
public data class TtsQueueReportCallbackParams(
    public val chapter: JsonElement,
    public val sliceIndex: Long,
    public val status: JsonElement,
    public val callbackId: String,
    public val failurePolicy: JsonElement? = null,
    public val failureLimit: Long? = null,
)

/** Params schema `TtsQueueReportStatusParams` (3 declared properties). */
@Serializable
public data class TtsQueueReportStatusParams(
    public val chapter: JsonElement,
    public val sliceIndex: Long,
    public val status: JsonElement,
)

/** Params schema `TtsQueueResumeParams` (1 declared properties). */
@Serializable
public data class TtsQueueResumeParams(
    public val chapter: JsonElement,
)

/** Params schema `TtsQueueSeekParams` (2 declared properties). */
@Serializable
public data class TtsQueueSeekParams(
    public val chapter: JsonElement,
    public val sliceIndex: Long,
)

/** Params schema `TtsQueueSetRateParams` (2 declared properties). */
@Serializable
public data class TtsQueueSetRateParams(
    public val chapter: JsonElement,
    public val rate: Long,
)

/** Params schema `TtsQueueSkipParams` (1 declared properties). */
@Serializable
public data class TtsQueueSkipParams(
    public val chapter: JsonElement,
)

/** Params schema `TtsQueueStatusParams` (1 declared properties). */
@Serializable
public data class TtsQueueStatusParams(
    public val chapter: JsonElement,
)

/** Params schema `TtsQueueStopParams` (1 declared properties). */
@Serializable
public data class TtsQueueStopParams(
    public val chapter: JsonElement,
)

/** Params schema `TtsSliceParams` (3 declared properties). */
@Serializable
public data class TtsSliceParams(
    public val chapter: JsonElement,
    public val content: String,
    public val strategy: JsonElement? = null,
)

/** Params schema `TxtTocRuleCreateParams` (6 declared properties). */
@Serializable
public data class TxtTocRuleCreateParams(
    public val name: String,
    public val rule: String,
    public val id: Long? = null,
    public val example: String? = null,
    public val serialNumber: Long? = null,
    public val enable: Boolean? = null,
)

/** Params schema `TxtTocRuleDeleteParams` (1 declared properties). */
@Serializable
public data class TxtTocRuleDeleteParams(
    public val id: Long,
)

/** Params schema `TxtTocRuleListParams` (1 declared properties). */
@Serializable
public data class TxtTocRuleListParams(
    public val enabledOnly: Boolean? = null,
)

/** Params schema `TxtTocRulePreviewParams` (5 declared properties). */
@Serializable
public data class TxtTocRulePreviewParams(
    public val bookId: String,
    public val filePath: String,
    public val draft: JsonElement,
    public val editingRuleId: Long? = null,
    public val limit: Long? = null,
)

/** Params schema `TxtTocRuleUpdateParams` (6 declared properties). */
@Serializable
public data class TxtTocRuleUpdateParams(
    public val id: Long,
    public val name: String? = null,
    public val rule: String? = null,
    public val example: String? = null,
    public val serialNumber: Long? = null,
    public val enable: Boolean? = null,
)
