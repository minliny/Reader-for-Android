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

public object ReaderM2 {
    public val runtimeHostSmokeHttpExecute: ReaderRPC<M2HttpExecuteSmokeParams, M2HostHttpResponse> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_HOST_SMOKE, M2HttpExecuteSmokeParams.serializer(), M2HostHttpResponse.serializer(),
    )
    public val hostCompleteHttpExecute: ReaderRPC<M2HttpExecuteCompleteParams, M2EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_COMPLETE, M2HttpExecuteCompleteParams.serializer(), M2EmptyParams.serializer(),
    )
    public val runtimeHostSmokeCookieGet: ReaderRPC<M2CookieGetSmokeParams, M2HostCookieGetResponse> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_HOST_SMOKE, M2CookieGetSmokeParams.serializer(), M2HostCookieGetResponse.serializer(),
    )
    public val hostCompleteCookieGet: ReaderRPC<M2CookieGetCompleteParams, M2EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_COMPLETE, M2CookieGetCompleteParams.serializer(), M2EmptyParams.serializer(),
    )
    public val runtimeHostSmokeCookieSet: ReaderRPC<M2CookieSetSmokeParams, M2HostCookieSetResponse> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_HOST_SMOKE, M2CookieSetSmokeParams.serializer(), M2HostCookieSetResponse.serializer(),
    )
    public val hostCompleteCookieSet: ReaderRPC<M2CookieSetCompleteParams, M2EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_COMPLETE, M2CookieSetCompleteParams.serializer(), M2EmptyParams.serializer(),
    )
    public val runtimeHostSmokeWebViewEvaluateJavaScript: ReaderRPC<M2WebViewEvaluateJavaScriptSmokeParams, M2HostWebViewEvaluateJavaScriptResponse> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_HOST_SMOKE, M2WebViewEvaluateJavaScriptSmokeParams.serializer(), M2HostWebViewEvaluateJavaScriptResponse.serializer(),
    )
    public val hostCompleteWebViewEvaluateJavaScript: ReaderRPC<M2WebViewEvaluateJavaScriptCompleteParams, M2EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_COMPLETE, M2WebViewEvaluateJavaScriptCompleteParams.serializer(), M2EmptyParams.serializer(),
    )
    public val runtimeHostSmokeMediaDownload: ReaderRPC<M2MediaDownloadSmokeParams, M2HostMediaDownloadResponse> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_HOST_SMOKE, M2MediaDownloadSmokeParams.serializer(), M2HostMediaDownloadResponse.serializer(),
    )
    public val hostCompleteMediaDownload: ReaderRPC<M2MediaDownloadCompleteParams, M2EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_COMPLETE, M2MediaDownloadCompleteParams.serializer(), M2EmptyParams.serializer(),
    )
    public val hostError: ReaderRPC<M2HostErrorParams, M2EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_ERROR, M2HostErrorParams.serializer(), M2EmptyParams.serializer(),
    )
    public val runtimeCancel: ReaderRPC<M2RuntimeCancelParams, M2RuntimeCancelData> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_CANCEL, M2RuntimeCancelParams.serializer(), M2RuntimeCancelData.serializer(),
    )
    public val runtimeSetHostCapabilities: ReaderRPC<M2RuntimeSetHostCapabilitiesParams, M2RuntimeSetHostCapabilitiesData> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_SET_HOST_CAPABILITIES, M2RuntimeSetHostCapabilitiesParams.serializer(), M2RuntimeSetHostCapabilitiesData.serializer(),
    )
    public val sourceImport: ReaderRPC<M2SourceImportParams, M2SourceImportData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_IMPORT, M2SourceImportParams.serializer(), M2SourceImportData.serializer(),
    )
    public val bookToc: ReaderRPC<M2BookTocParams, M2BookTocData> = ReaderRPC(
        ReaderCommandMethod.BOOK_TOC, M2BookTocParams.serializer(), M2BookTocData.serializer(),
    )
    public val cacheBookPrefetch: ReaderRPC<M2CacheBookPrefetchParams, M2CacheBookPrefetchData> = ReaderRPC(
        ReaderCommandMethod.CACHE_BOOK_PREFETCH, M2CacheBookPrefetchParams.serializer(), M2CacheBookPrefetchData.serializer(),
    )
    public val cacheDownloadOperationQuery: ReaderRPC<M2CacheDownloadOperationQueryParams, M2DownloadOperationQueryData> = ReaderRPC(
        ReaderCommandMethod.CACHE_DOWNLOAD_OPERATION_QUERY, M2CacheDownloadOperationQueryParams.serializer(), M2DownloadOperationQueryData.serializer(),
    )
    public val cacheDownloadOperationSettle: ReaderRPC<M2CacheDownloadOperationSettleParams, M2DownloadOperationReceipt> = ReaderRPC(
        ReaderCommandMethod.CACHE_DOWNLOAD_OPERATION_SETTLE, M2CacheDownloadOperationSettleParams.serializer(), M2DownloadOperationReceipt.serializer(),
    )
    public val sourceList: ReaderRPC<M2SourceListParams, M2SourceListData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_LIST, M2SourceListParams.serializer(), M2SourceListData.serializer(),
    )
    public val sourceUpdate: ReaderRPC<M2SourceUpdateParams, M2SourceUpdateData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_UPDATE, M2SourceUpdateParams.serializer(), M2SourceUpdateData.serializer(),
    )
    public val sourceDelete: ReaderRPC<M2SourceDeleteParams, M2SourceDeleteData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_DELETE, M2SourceDeleteParams.serializer(), M2SourceDeleteData.serializer(),
    )
    public val sourceCheck: ReaderRPC<M2SourceCheckParams, M2SourceCheckResultData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_CHECK, M2SourceCheckParams.serializer(), M2SourceCheckResultData.serializer(),
    )
    public val sourceCheckRun: ReaderRPC<M2SourceCheckRunParams, M2SourceCheckResultData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_CHECK_RUN, M2SourceCheckRunParams.serializer(), M2SourceCheckResultData.serializer(),
    )
    public val sourceCheckEphemeralRun: ReaderRPC<M2SourceCheckEphemeralRunParams, M2SourceCheckResultData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_CHECK_EPHEMERAL_RUN, M2SourceCheckEphemeralRunParams.serializer(), M2SourceCheckResultData.serializer(),
    )
    public val sourceCheckReportClear: ReaderRPC<M2SourceCheckReportClearParams, M2SourceCheckReportClearData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_CHECK_REPORT_CLEAR, M2SourceCheckReportClearParams.serializer(), M2SourceCheckReportClearData.serializer(),
    )
    public val sourceGroupCatalog: ReaderRPC<M2SourceGroupCatalogParams, M2SourceGroupCatalogData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_GROUP_CATALOG, M2SourceGroupCatalogParams.serializer(), M2SourceGroupCatalogData.serializer(),
    )
    public val ruleSubUpdatePreviewV1: ReaderRPC<M2RuleSubUpdatePreviewParams, M2RuleSubUpdatePreviewData> = ReaderRPC(
        ReaderCommandMethod.RULE_SUB_UPDATE_PREVIEW_V1, M2RuleSubUpdatePreviewParams.serializer(), M2RuleSubUpdatePreviewData.serializer(),
    )
    public val bookDetail: ReaderRPC<M2BookDetailParams, M2BookDetailData> = ReaderRPC(
        ReaderCommandMethod.BOOK_DETAIL, M2BookDetailParams.serializer(), M2BookDetailData.serializer(),
    )
    public val chapterContent: ReaderRPC<M2ChapterContentParams, M2ChapterContentData> = ReaderRPC(
        ReaderCommandMethod.CHAPTER_CONTENT, M2ChapterContentParams.serializer(), M2ChapterContentData.serializer(),
    )
    public val changeBookSource: ReaderRPC<M2ChangeBookSourceParams, M2ChangeBookSourceData> = ReaderRPC(
        ReaderCommandMethod.CHANGE_BOOK_SOURCE, M2ChangeBookSourceParams.serializer(), M2ChangeBookSourceData.serializer(),
    )
    public val sourceSwitchCommit: ReaderRPC<M2SourceSwitchCommitParams, M2SourceSwitchCommitData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_SWITCH_COMMIT, M2SourceSwitchCommitParams.serializer(), M2SourceSwitchCommitData.serializer(),
    )
    public val sourceSwitchPendingList: ReaderRPC<M2EmptyParams, M2SourceSwitchPendingListData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_SWITCH_PENDING_LIST, M2EmptyParams.serializer(), M2SourceSwitchPendingListData.serializer(),
    )
    public val sourceSwitchTransactionQuery: ReaderRPC<M2SourceSwitchTransactionQueryParams, M2SourceSwitchTransactionQueryData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_SWITCH_TRANSACTION_QUERY, M2SourceSwitchTransactionQueryParams.serializer(), M2SourceSwitchTransactionQueryData.serializer(),
    )
    public val sourceSwitchFinalize: ReaderRPC<M2SourceSwitchTransactionParams, M2SourceSwitchFinalizeData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_SWITCH_FINALIZE, M2SourceSwitchTransactionParams.serializer(), M2SourceSwitchFinalizeData.serializer(),
    )
    public val sourceSwitchRecover: ReaderRPC<M2EmptyParams, M2SourceSwitchRecoverData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_SWITCH_RECOVER, M2EmptyParams.serializer(), M2SourceSwitchRecoverData.serializer(),
    )
    public val sourceSwitchRollback: ReaderRPC<M2SourceSwitchTransactionParams, M2SourceSwitchRollbackData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_SWITCH_ROLLBACK, M2SourceSwitchTransactionParams.serializer(), M2SourceSwitchRollbackData.serializer(),
    )
    public val cacheBookStatus: ReaderRPC<M2CacheBookStatusParams, M2CacheBookStatusData> = ReaderRPC(
        ReaderCommandMethod.CACHE_BOOK_STATUS, M2CacheBookStatusParams.serializer(), M2CacheBookStatusData.serializer(),
    )
    public val cacheDownloadPause: ReaderRPC<M2CacheDownloadTaskParams, M2CacheDownloadTaskResult> = ReaderRPC(
        ReaderCommandMethod.CACHE_DOWNLOAD_PAUSE, M2CacheDownloadTaskParams.serializer(), M2CacheDownloadTaskResult.serializer(),
    )
    public val cacheDownloadResume: ReaderRPC<M2CacheDownloadTaskParams, M2CacheDownloadTaskResult> = ReaderRPC(
        ReaderCommandMethod.CACHE_DOWNLOAD_RESUME, M2CacheDownloadTaskParams.serializer(), M2CacheDownloadTaskResult.serializer(),
    )
    public val cacheDownloadCancel: ReaderRPC<M2CacheDownloadTaskParams, M2CacheDownloadTaskResult> = ReaderRPC(
        ReaderCommandMethod.CACHE_DOWNLOAD_CANCEL, M2CacheDownloadTaskParams.serializer(), M2CacheDownloadTaskResult.serializer(),
    )
    public val cacheChapterMaterializationReport: ReaderRPC<M2CacheChapterMaterializationReportParams, M2CacheChapterMaterializationReportData> = ReaderRPC(
        ReaderCommandMethod.CACHE_CHAPTER_MATERIALIZATION_REPORT, M2CacheChapterMaterializationReportParams.serializer(), M2CacheChapterMaterializationReportData.serializer(),
    )
    public val cacheStorageSummary: ReaderRPC<M2CacheStorageParams, M2CacheStorageData> = ReaderRPC(
        ReaderCommandMethod.CACHE_STORAGE_SUMMARY, M2CacheStorageParams.serializer(), M2CacheStorageData.serializer(),
    )
    public val cacheStorageCleanup: ReaderRPC<M2CacheStorageParams, M2CacheStorageData> = ReaderRPC(
        ReaderCommandMethod.CACHE_STORAGE_CLEANUP, M2CacheStorageParams.serializer(), M2CacheStorageData.serializer(),
    )
    public val cacheStorageCleanupOperationQuery: ReaderRPC<M2CacheStorageCleanupOperationQueryParams, M2CacheStorageCleanupOperationReceipt> = ReaderRPC(
        ReaderCommandMethod.CACHE_STORAGE_CLEANUP_OPERATION_QUERY, M2CacheStorageCleanupOperationQueryParams.serializer(), M2CacheStorageCleanupOperationReceipt.serializer(),
    )
    public val cacheStorageCleanupOperationSettle: ReaderRPC<M2CacheStorageCleanupOperationSettleParams, M2CacheStorageCleanupOperationReceipt> = ReaderRPC(
        ReaderCommandMethod.CACHE_STORAGE_CLEANUP_OPERATION_SETTLE, M2CacheStorageCleanupOperationSettleParams.serializer(), M2CacheStorageCleanupOperationReceipt.serializer(),
    )
    public val readingDirectoryViewOpenV2: ReaderRPC<M2DirectoryViewOpenParamsV2, M2DirectoryViewOpenDataV2> = ReaderRPC(
        ReaderCommandMethod.READING_DIRECTORY_VIEW_OPEN_V2, M2DirectoryViewOpenParamsV2.serializer(), M2DirectoryViewOpenDataV2.serializer(),
    )
    public val readingDirectoryViewPageV2: ReaderRPC<M2DirectoryViewPageParamsV2, M2DirectoryViewPageDataV2> = ReaderRPC(
        ReaderCommandMethod.READING_DIRECTORY_VIEW_PAGE_V2, M2DirectoryViewPageParamsV2.serializer(), M2DirectoryViewPageDataV2.serializer(),
    )
    public val readingDirectoryTargetResolveV2: ReaderRPC<M2DirectoryTargetResolveParamsV2, M2DirectoryTargetResolveDataV2> = ReaderRPC(
        ReaderCommandMethod.READING_DIRECTORY_TARGET_RESOLVE_V2, M2DirectoryTargetResolveParamsV2.serializer(), M2DirectoryTargetResolveDataV2.serializer(),
    )
    public val sourceExport: ReaderRPC<M2SourceExportParams, M2SourceExportData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_EXPORT, M2SourceExportParams.serializer(), M2SourceExportData.serializer(),
    )
    public val sourceDebug: ReaderRPC<M2SourceDebugParams, M2SourceDebugData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_DEBUG, M2SourceDebugParams.serializer(), M2SourceDebugData.serializer(),
    )
    public val ruleSubList: ReaderRPC<M2EmptyParams, M2RuleSubListData> = ReaderRPC(
        ReaderCommandMethod.RULE_SUB_LIST, M2EmptyParams.serializer(), M2RuleSubListData.serializer(),
    )
    public val ruleSubPut: ReaderRPC<M2RuleSubPutParams, M2RuleSubPutData> = ReaderRPC(
        ReaderCommandMethod.RULE_SUB_PUT, M2RuleSubPutParams.serializer(), M2RuleSubPutData.serializer(),
    )
    public val ruleSubGet: ReaderRPC<M2RuleSubKeyParams, M2RuleSubGetData> = ReaderRPC(
        ReaderCommandMethod.RULE_SUB_GET, M2RuleSubKeyParams.serializer(), M2RuleSubGetData.serializer(),
    )
    public val ruleSubDelete: ReaderRPC<M2RuleSubKeyParams, M2RuleSubDeleteData> = ReaderRPC(
        ReaderCommandMethod.RULE_SUB_DELETE, M2RuleSubKeyParams.serializer(), M2RuleSubDeleteData.serializer(),
    )
    public val bookSearch: ReaderRPC<M2BookSearchParams, M2BookSearchData> = ReaderRPC(
        ReaderCommandMethod.BOOK_SEARCH, M2BookSearchParams.serializer(), M2BookSearchData.serializer(),
    )
    public val searchBookPut: ReaderRPC<M2SearchBookPutParams, M2SearchBookPutData> = ReaderRPC(
        ReaderCommandMethod.SEARCH_BOOK_PUT, M2SearchBookPutParams.serializer(), M2SearchBookPutData.serializer(),
    )
    public val searchBookGet: ReaderRPC<M2SearchBookKeyParams, M2SearchBookGetData> = ReaderRPC(
        ReaderCommandMethod.SEARCH_BOOK_GET, M2SearchBookKeyParams.serializer(), M2SearchBookGetData.serializer(),
    )
    public val searchBookBatchGet: ReaderRPC<M2SearchBookBatchGetParams, M2SearchBookBatchGetData> = ReaderRPC(
        ReaderCommandMethod.SEARCH_BOOK_BATCH_GET, M2SearchBookBatchGetParams.serializer(), M2SearchBookBatchGetData.serializer(),
    )
    public val searchBookRelated: ReaderRPC<M2SearchBookRelatedParams, M2SearchBookRelatedData> = ReaderRPC(
        ReaderCommandMethod.SEARCH_BOOK_RELATED, M2SearchBookRelatedParams.serializer(), M2SearchBookRelatedData.serializer(),
    )
    public val searchBookDelete: ReaderRPC<M2SearchBookKeyParams, M2SearchBookDeleteData> = ReaderRPC(
        ReaderCommandMethod.SEARCH_BOOK_DELETE, M2SearchBookKeyParams.serializer(), M2SearchBookDeleteData.serializer(),
    )
    public val searchBookList: ReaderRPC<M2SearchBookListParams, M2SearchBookListData> = ReaderRPC(
        ReaderCommandMethod.SEARCH_BOOK_LIST, M2SearchBookListParams.serializer(), M2SearchBookListData.serializer(),
    )
    public val searchHistoryList: ReaderRPC<M2SearchHistoryListParams, M2SearchHistoryListData> = ReaderRPC(
        ReaderCommandMethod.SEARCH_HISTORY_LIST, M2SearchHistoryListParams.serializer(), M2SearchHistoryListData.serializer(),
    )
    public val searchHistoryAdd: ReaderRPC<M2SearchHistoryAddParams, M2SearchHistoryAddData> = ReaderRPC(
        ReaderCommandMethod.SEARCH_HISTORY_ADD, M2SearchHistoryAddParams.serializer(), M2SearchHistoryAddData.serializer(),
    )
    public val searchHistoryClear: ReaderRPC<M2SearchHistoryClearParams, M2SearchHistoryClearData> = ReaderRPC(
        ReaderCommandMethod.SEARCH_HISTORY_CLEAR, M2SearchHistoryClearParams.serializer(), M2SearchHistoryClearData.serializer(),
    )
    public val searchKeywordDelete: ReaderRPC<M2SearchKeywordKeyParams, M2SearchKeywordDeleteData> = ReaderRPC(
        ReaderCommandMethod.SEARCH_KEYWORD_DELETE, M2SearchKeywordKeyParams.serializer(), M2SearchKeywordDeleteData.serializer(),
    )
    public val readingPreparation: ReaderRPC<M2ReadingPreparationParams, M2ReadingPreparationData> = ReaderRPC(
        ReaderCommandMethod.READING_PREPARATION, M2ReadingPreparationParams.serializer(), M2ReadingPreparationData.serializer(),
    )
    public val readingEntryPrepare: ReaderRPC<M2ReadingEntryPrepareParams, M2ReadingEntryPrepareData> = ReaderRPC(
        ReaderCommandMethod.READING_ENTRY_PREPARE, M2ReadingEntryPrepareParams.serializer(), M2ReadingEntryPrepareData.serializer(),
    )
    public val rulesMutationApply: ReaderRPC<M2RulesMutationApplyParams, M2RulesMutationReceipt> = ReaderRPC(
        ReaderCommandMethod.RULES_MUTATION_APPLY, M2RulesMutationApplyParams.serializer(), M2RulesMutationReceipt.serializer(),
    )
    public val rulesMutationQuery: ReaderRPC<M2RulesMutationQueryParams, M2RulesMutationQueryData> = ReaderRPC(
        ReaderCommandMethod.RULES_MUTATION_QUERY, M2RulesMutationQueryParams.serializer(), M2RulesMutationQueryData.serializer(),
    )
    public val readingEntrySnapshot: ReaderRPC<M2ReadingEntrySnapshotParams, M2ReadingEntrySnapshotData> = ReaderRPC(
        ReaderCommandMethod.READING_ENTRY_SNAPSHOT, M2ReadingEntrySnapshotParams.serializer(), M2ReadingEntrySnapshotData.serializer(),
    )
    public val readingCatalogPage: ReaderRPC<M2ReadingCatalogPageParams, M2ReadingCatalogPageData> = ReaderRPC(
        ReaderCommandMethod.READING_CATALOG_PAGE, M2ReadingCatalogPageParams.serializer(), M2ReadingCatalogPageData.serializer(),
    )
    public val readingDocumentWindow: ReaderRPC<M2ReadingDocumentWindowParams, M2ReadingDocumentWindowData> = ReaderRPC(
        ReaderCommandMethod.READING_DOCUMENT_WINDOW, M2ReadingDocumentWindowParams.serializer(), M2ReadingDocumentWindowData.serializer(),
    )
    public val sourceImageRequest: ReaderRPC<M2SourceImageRequestParams, M2SourceImageRequestData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_IMAGE_REQUEST, M2SourceImageRequestParams.serializer(), M2SourceImageRequestData.serializer(),
    )
    public val cacheClear: ReaderRPC<M2CacheClearParams, M2CacheClearData> = ReaderRPC(
        ReaderCommandMethod.CACHE_CLEAR, M2CacheClearParams.serializer(), M2CacheClearData.serializer(),
    )
    public val cacheClearOperationQuery: ReaderRPC<M2CacheClearOperationQueryParams, M2CacheClearOperationQueryData> = ReaderRPC(
        ReaderCommandMethod.CACHE_CLEAR_OPERATION_QUERY, M2CacheClearOperationQueryParams.serializer(), M2CacheClearOperationQueryData.serializer(),
    )
    public val cacheClearOperationSettle: ReaderRPC<M2ReadingOperationBinding, M2CacheClearOperationReceipt> = ReaderRPC(
        ReaderCommandMethod.CACHE_CLEAR_OPERATION_SETTLE, M2ReadingOperationBinding.serializer(), M2CacheClearOperationReceipt.serializer(),
    )
    public val runtimeHostSmokeBrowserInteractive: ReaderRPC<M2BrowserInteractiveSmokeParams, M2HostBrowserInteractiveResponse> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_HOST_SMOKE, M2BrowserInteractiveSmokeParams.serializer(), M2HostBrowserInteractiveResponse.serializer(),
    )
    public val hostCompleteBrowserInteractive: ReaderRPC<M2BrowserInteractiveCompleteParams, M2EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_COMPLETE, M2BrowserInteractiveCompleteParams.serializer(), M2EmptyParams.serializer(),
    )
    public val runtimeHostSmokeCaptchaVerify: ReaderRPC<M2CaptchaVerifySmokeParams, M2HostCaptchaVerifyResponse> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_HOST_SMOKE, M2CaptchaVerifySmokeParams.serializer(), M2HostCaptchaVerifyResponse.serializer(),
    )
    public val hostCompleteCaptchaVerify: ReaderRPC<M2CaptchaVerifyCompleteParams, M2EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_COMPLETE, M2CaptchaVerifyCompleteParams.serializer(), M2EmptyParams.serializer(),
    )
    public val sourceLoginInspect: ReaderRPC<M2SourceLoginInspectParams, M2SourceLoginInspectData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_LOGIN_INSPECT, M2SourceLoginInspectParams.serializer(), M2SourceLoginInspectData.serializer(),
    )
    public val sourceLoginSubmit: ReaderRPC<M2SourceLoginSubmitParams, M2SourceLoginSubmitData> = ReaderRPC(
        ReaderCommandMethod.SOURCE_LOGIN_SUBMIT, M2SourceLoginSubmitParams.serializer(), M2SourceLoginSubmitData.serializer(),
    )
}

@Serializable
public data class M2HttpExecuteSmokeParams(
    @Required
    public val capability: M2HttpExecuteSmokeParamsCapability = M2HttpExecuteSmokeParamsCapability.HTTP_EXECUTE,
    public val params: M2HostHttpRequest,
)

/** Wire values of M2HttpExecuteSmokeParamsCapability. */
@Serializable
public enum class M2HttpExecuteSmokeParamsCapability(public val wireValue: String) {
    @SerialName("http.execute") HTTP_EXECUTE("http.execute"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2HttpExecuteSmokeParamsCapability> =
            values().associateBy(M2HttpExecuteSmokeParamsCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2HttpExecuteSmokeParamsCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2HostHttpRequest(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val timeoutMs: Long? = null,
    public val url: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val method: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val headers: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val body: JsonElement? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val charset: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val followRedirects: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val maxRedirects: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val retry: M2HostHttpRetryPolicy? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val usePlatformCookieJar: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val session: M2HostHttpSession? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val responseAsset: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val diagnostic: M2HostHttpDiagnostic? = null,
)

@Serializable
public data class M2HostHttpRetryPolicy(
    public val maxAttempts: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val backoffMillis: Long? = null,
)

@Serializable
public data class M2HostHttpSession(
    public val id: String,
)

@Serializable
public data class M2HostHttpDiagnostic(
    public val traceId: String,
    public val requestId: Long,
    public val sourceId: String,
    public val stage: M2HostHttpDiagnosticStage,
)

/** Wire values of M2HostHttpDiagnosticStage. */
@Serializable
public enum class M2HostHttpDiagnosticStage(public val wireValue: String) {
    @SerialName("L2") L2("L2"),
    @SerialName("L3") L3("L3"),
    @SerialName("L4") L4("L4"),
    @SerialName("L5") L5("L5"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2HostHttpDiagnosticStage> =
            values().associateBy(M2HostHttpDiagnosticStage::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2HostHttpDiagnosticStage? = BY_WIRE[value]
    }
}

@Serializable
public data class M2HostHttpResponse(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val body: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val status: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val headers: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val finalUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val charsetHint: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bodyBase64: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bodyAsset: M2HostHttpResponseBodyAsset? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val session: M2HostHttpSession? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val redirects: List<M2HostHttpRedirect>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val cookies: List<M2HostHttpCookie>? = null,
)

@Serializable
public data class M2HostHttpResponseBodyAsset(
    public val assetId: Long,
    public val operationId: Long,
    public val bytes: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentType: String? = null,
)

@Serializable
public data class M2HostHttpRedirect(
    public val status: Long,
    public val fromUrl: String,
    public val toUrl: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val headers: JsonObject? = null,
)

@Serializable
public data class M2HostHttpCookie(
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
public data class M2HttpExecuteCompleteParams(
    public val operationId: Long,
    public val result: M2HostHttpResponse,
)

@Serializable
public class M2EmptyParams

@Serializable
public data class M2CookieGetSmokeParams(
    @Required
    public val capability: M2CookieGetSmokeParamsCapability = M2CookieGetSmokeParamsCapability.COOKIE_GET,
    public val params: M2HostCookieGetRequest,
)

/** Wire values of M2CookieGetSmokeParamsCapability. */
@Serializable
public enum class M2CookieGetSmokeParamsCapability(public val wireValue: String) {
    @SerialName("cookie.get") COOKIE_GET("cookie.get"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CookieGetSmokeParamsCapability> =
            values().associateBy(M2CookieGetSmokeParamsCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CookieGetSmokeParamsCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2HostCookieGetRequest(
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
public data class M2HostCookieGetResponse(
    public val cookies: List<M2HostCookieRecord>,
)

@Serializable
public data class M2HostCookieRecord(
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
public data class M2CookieGetCompleteParams(
    public val operationId: Long,
    public val result: M2HostCookieGetResponse,
)

@Serializable
public data class M2CookieSetSmokeParams(
    @Required
    public val capability: M2CookieSetSmokeParamsCapability = M2CookieSetSmokeParamsCapability.COOKIE_SET,
    public val params: M2HostCookieSetRequest,
)

/** Wire values of M2CookieSetSmokeParamsCapability. */
@Serializable
public enum class M2CookieSetSmokeParamsCapability(public val wireValue: String) {
    @SerialName("cookie.set") COOKIE_SET("cookie.set"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CookieSetSmokeParamsCapability> =
            values().associateBy(M2CookieSetSmokeParamsCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CookieSetSmokeParamsCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2HostCookieSetRequest(
    public val cookie: M2HostCookieRecord,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val url: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sessionId: String? = null,
)

@Serializable
public data class M2HostCookieSetResponse(
    public val stored: Boolean,
)

@Serializable
public data class M2CookieSetCompleteParams(
    public val operationId: Long,
    public val result: M2HostCookieSetResponse,
)

@Serializable
public data class M2WebViewEvaluateJavaScriptSmokeParams(
    @Required
    public val capability: M2WebViewEvaluateJavaScriptSmokeParamsCapability = M2WebViewEvaluateJavaScriptSmokeParamsCapability.WEBVIEW_EVALUATE_JAVA_SCRIPT,
    public val params: M2HostWebViewEvaluateJavaScriptRequest,
)

/** Wire values of M2WebViewEvaluateJavaScriptSmokeParamsCapability. */
@Serializable
public enum class M2WebViewEvaluateJavaScriptSmokeParamsCapability(public val wireValue: String) {
    @SerialName("webview.evaluateJavaScript") WEBVIEW_EVALUATE_JAVA_SCRIPT("webview.evaluateJavaScript"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2WebViewEvaluateJavaScriptSmokeParamsCapability> =
            values().associateBy(M2WebViewEvaluateJavaScriptSmokeParamsCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2WebViewEvaluateJavaScriptSmokeParamsCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2HostWebViewEvaluateJavaScriptRequest(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val resourceUrlMatcherJavaScript: String? = null,
    public val document: M2HostWebViewDocument,
    public val javaScript: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val headers: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val settleDelayMillis: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val timeoutMillis: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val profileId: String? = null,
)

@Serializable(with = M2HostWebViewDocumentSerializer::class)
public sealed interface M2HostWebViewDocument

public object M2HostWebViewDocumentSerializer : JsonContentPolymorphicSerializer<M2HostWebViewDocument>(M2HostWebViewDocument::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2HostWebViewDocument> =
        when ((element as? JsonObject)?.get("kind")?.jsonPrimitive?.content) {
            "html" -> M2HostWebViewDocumentHtml.serializer()
            "url" -> M2HostWebViewDocumentUrl.serializer()
            else -> throw SerializationException("Unknown M2HostWebViewDocument kind")
        }
}

@Serializable
public data class M2HostWebViewDocumentHtml(
    @Required
    public val kind: M2HostWebViewDocumentHtmlKind = M2HostWebViewDocumentHtmlKind.HTML,
    public val body: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val baseUrl: String? = null,
) : M2HostWebViewDocument

@Serializable
public data class M2HostWebViewDocumentUrl(
    @Required
    public val kind: M2HostWebViewDocumentUrlKind = M2HostWebViewDocumentUrlKind.URL,
    public val url: String,
) : M2HostWebViewDocument

/** Wire values of M2HostWebViewDocumentHtmlKind. */
@Serializable
public enum class M2HostWebViewDocumentHtmlKind(public val wireValue: String) {
    @SerialName("html") HTML("html"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2HostWebViewDocumentHtmlKind> =
            values().associateBy(M2HostWebViewDocumentHtmlKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2HostWebViewDocumentHtmlKind? = BY_WIRE[value]
    }
}

/** Wire values of M2HostWebViewDocumentUrlKind. */
@Serializable
public enum class M2HostWebViewDocumentUrlKind(public val wireValue: String) {
    @SerialName("url") URL("url"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2HostWebViewDocumentUrlKind> =
            values().associateBy(M2HostWebViewDocumentUrlKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2HostWebViewDocumentUrlKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2HostWebViewEvaluateJavaScriptResponse(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val resourceUrl: String? = null,
    public val `value`: JsonElement,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val finalUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val title: String? = null,
)

@Serializable
public data class M2WebViewEvaluateJavaScriptCompleteParams(
    public val operationId: Long,
    public val result: M2HostWebViewEvaluateJavaScriptResponse,
)

@Serializable
public data class M2MediaDownloadSmokeParams(
    @Required
    public val capability: M2MediaDownloadSmokeParamsCapability = M2MediaDownloadSmokeParamsCapability.MEDIA_DOWNLOAD,
    public val params: M2HostMediaDownloadRequest,
)

/** Wire values of M2MediaDownloadSmokeParamsCapability. */
@Serializable
public enum class M2MediaDownloadSmokeParamsCapability(public val wireValue: String) {
    @SerialName("media.download") MEDIA_DOWNLOAD("media.download"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2MediaDownloadSmokeParamsCapability> =
            values().associateBy(M2MediaDownloadSmokeParamsCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2MediaDownloadSmokeParamsCapability? = BY_WIRE[value]
    }
}

@Serializable
public data class M2HostMediaDownloadRequest(
    public val url: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val method: M2HostMediaDownloadRequestMethod? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val headers: Map<String, String>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val rangeStart: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val rangeEnd: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val ifNoneMatch: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val ifModifiedSince: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val cacheKey: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val savePath: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val maxBytes: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sessionId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val timeoutMillis: Long? = null,
)

/** Wire values of M2HostMediaDownloadRequestMethod. */
@Serializable
public enum class M2HostMediaDownloadRequestMethod(public val wireValue: String) {
    @SerialName("GET") GET("GET"),
    @SerialName("HEAD") HEAD("HEAD"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2HostMediaDownloadRequestMethod> =
            values().associateBy(M2HostMediaDownloadRequestMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2HostMediaDownloadRequestMethod? = BY_WIRE[value]
    }
}

@Serializable
public data class M2HostMediaDownloadResponse(
    public val resourceId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val tempPath: String? = null,
    public val statusCode: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentType: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentLength: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val etag: String? = null,
    public val byteLength: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sha256: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val fromCache: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val finalUrl: String? = null,
)

@Serializable
public data class M2MediaDownloadCompleteParams(
    public val operationId: Long,
    public val result: M2HostMediaDownloadResponse,
)

@Serializable
public data class M2HostErrorParams(
    public val operationId: Long,
    public val error: ReaderCoreError,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val diagnostics: M2HostErrorDiagnostics? = null,
)

@Serializable
public data class M2HostErrorDiagnostics(
    public val code: M2HostErrorCode,
    public val phase: M2HostErrorPhase,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val message: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val details: JsonObject? = null,
)

/** Wire values of M2HostErrorCode. */
@Serializable
public enum class M2HostErrorCode(public val wireValue: String) {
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
        private val BY_WIRE: Map<String, M2HostErrorCode> =
            values().associateBy(M2HostErrorCode::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2HostErrorCode? = BY_WIRE[value]
    }
}

/** Wire values of M2HostErrorPhase. */
@Serializable
public enum class M2HostErrorPhase(public val wireValue: String) {
    @SerialName("request") REQUEST("request"),
    @SerialName("transport") TRANSPORT("transport"),
    @SerialName("response") RESPONSE("response"),
    @SerialName("decode") DECODE("decode"),
    @SerialName("storage") STORAGE("storage"),
    @SerialName("runtime") RUNTIME("runtime"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2HostErrorPhase> =
            values().associateBy(M2HostErrorPhase::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2HostErrorPhase? = BY_WIRE[value]
    }
}

@Serializable
public data class M2RuntimeCancelParams(
    public val requestId: Long,
)

@Serializable
public data class M2RuntimeCancelData(
    public val cancelled: Boolean,
)

@Serializable
public data class M2RuntimeSetHostCapabilitiesParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val extensions: List<String>? = null,
    public val capabilities: List<ReaderHostCapability>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lanes: List<M2HostLane>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val platform: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val platformVersion: String? = null,
)

/** Wire values of M2HostLane. */
@Serializable
public enum class M2HostLane(public val wireValue: String) {
    @SerialName("anti_bot") ANTI_BOT("anti_bot"),
    @SerialName("login_cookie") LOGIN_COOKIE("login_cookie"),
    @SerialName("webview_render") WEBVIEW_RENDER("webview_render"),
    @SerialName("media_download") MEDIA_DOWNLOAD("media_download"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2HostLane> =
            values().associateBy(M2HostLane::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2HostLane? = BY_WIRE[value]
    }
}

@Serializable
public data class M2RuntimeSetHostCapabilitiesData(
    public val applied: Boolean,
    public val capabilities: Long,
    public val lanes: Long,
)

@Serializable
public data class M2SourceImportParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val name: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val baseUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val rules: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookSource: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val useSourceReplacement: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedVersion: String? = null,
)

@Serializable
public data class M2SourceImportData(
    public val sourceId: String,
    public val name: String,
    public val imported: Boolean,
)

@Serializable
public data class M2BookTocParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val preparationRevision: Long? = null,
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val tocResponse: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val tocRequest: M2HostHttpRequest? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val source: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val tocUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val variables: Map<String, String>? = null,
)

@Serializable
public data class M2BookTocData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val catalogAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val catalogVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contextVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val continuationVariables: Map<String, String>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val catalogInstalled: Boolean? = null,
    public val sourceId: String,
    public val bookId: String,
    public val toc: List<M2BookTocEntryData>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val http: M2RemoteHttpDiagnosticsData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val readableChapterIndexes: List<Long>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val directoryProofState: M2BookTocDataDirectoryProofState? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val catalogDeferredReason: M2BookTocDataCatalogDeferredReason? = null,
)

@Serializable
public data class M2BookTocEntryData(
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
public data class M2RemoteHttpDiagnosticsData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val responseBytes: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val firstResponseBytes: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val responseDigest: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val firstResponseDigest: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val finalUrlDigest: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val status: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val headers: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val finalUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val charsetHint: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val session: M2HostHttpSession? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val redirects: List<M2HostHttpRedirect>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val cookies: List<M2HostHttpCookie>? = null,
)

/** Wire values of M2BookTocDataDirectoryProofState. */
@Serializable
public enum class M2BookTocDataDirectoryProofState(public val wireValue: String) {
    @SerialName("verified") VERIFIED("verified"),
    @SerialName("legacyUnknown") LEGACY_UNKNOWN("legacyUnknown"),
    @SerialName("invalid") INVALID("invalid"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookTocDataDirectoryProofState> =
            values().associateBy(M2BookTocDataDirectoryProofState::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookTocDataDirectoryProofState? = BY_WIRE[value]
    }
}

/** Wire values of M2BookTocDataCatalogDeferredReason. */
@Serializable
public enum class M2BookTocDataCatalogDeferredReason(public val wireValue: String) {
    @SerialName("sourceSwitchPending") SOURCE_SWITCH_PENDING("sourceSwitchPending"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookTocDataCatalogDeferredReason> =
            values().associateBy(M2BookTocDataCatalogDeferredReason::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookTocDataCatalogDeferredReason? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CacheBookPrefetchParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val preparationRevision: Long? = null,
    public val sourceId: String,
    public val bookId: String,
    public val chapterRange: List<Long>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val priority: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val requestedAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentKind: M2CacheBookPrefetchParamsContentKind? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val progressEvents: Boolean? = null,
)

/** Wire values of M2CacheBookPrefetchParamsContentKind. */
@Serializable
public enum class M2CacheBookPrefetchParamsContentKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheBookPrefetchParamsContentKind> =
            values().associateBy(M2CacheBookPrefetchParamsContentKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheBookPrefetchParamsContentKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CacheBookPrefetchData(
    public val sourceId: String,
    public val bookId: String,
    public val chapterRange: List<Long>,
    public val chapterCount: Long,
    public val prefetchedCount: Long,
    public val queuedIndexes: List<Long>,
    public val alreadyQueuedIndexes: List<Long>,
    public val skippedCachedIndexes: List<Long>,
    public val materializations: List<M2CacheChapterMaterializationData>,
) : M2DownloadOperationData

@Serializable(with = M2DownloadOperationDataSerializer::class)
public sealed interface M2DownloadOperationData

public object M2DownloadOperationDataSerializer : JsonContentPolymorphicSerializer<M2DownloadOperationData>(M2DownloadOperationData::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2DownloadOperationData> {
        val fields = element as? JsonObject ?: throw SerializationException("Expected M2DownloadOperationData object")
        val variants = listOfNotNull<DeserializationStrategy<M2DownloadOperationData>>(
            if (fields.containsKey("chapterRange")) M2CacheBookPrefetchData.serializer() else null,
            if (fields.containsKey("status")) M2CacheDownloadTaskResult.serializer() else null,
            if (fields.containsKey("state")) M2CacheChapterMaterializationReportData.serializer() else null,
        )
        return variants.singleOrNull() ?: throw SerializationException("Unknown or ambiguous M2DownloadOperationData variant")
    }
}

@Serializable
public data class M2CacheDownloadTaskResult(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val status: M2CacheDownloadTaskResultStatus,
    public val attempts: Long,
    public val maxAttempts: Long,
) : M2DownloadOperationData

@Serializable
public data class M2CacheChapterMaterializationReportData(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val state: M2CacheChapterState,
    public val retainedCachedBody: Boolean,
) : M2DownloadOperationData

@Serializable
public data class M2CacheChapterMaterializationData(
    public val chapterIndex: Long,
    public val token: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val manga: M2MangaChapterData? = null,
)

@Serializable
public data class M2MangaChapterData(
    public val manifest: M2MangaManifest,
    public val chapterIndex: Long,
    public val chapterTitle: String,
    public val cached: Boolean,
    public val resources: List<M2MangaResourceData>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val progressMapping: M2MangaProgressMapping? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val anchorMapping: M2MangaAnchorMapping? = null,
)

@Serializable
public data class M2MangaManifest(
    public val chapter: M2MangaChapterIdentity,
    public val sourceRuleVersion: String,
    public val manifestVersion: String,
    public val decodeRevision: String,
    public val pages: List<M2MangaManifestPage>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val displayHints: M2MangaDisplayHints? = null,
)

@Serializable
public data class M2MangaChapterIdentity(
    public val sourceId: String,
    public val bookId: String,
    public val chapterId: String,
)

@Serializable
public data class M2MangaManifestPage(
    public val pageId: String,
    public val ordinal: Long,
    public val resourceRef: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val identity: M2MangaPageIdentity? = null,
)

@Serializable
public data class M2MangaPageIdentity(
    public val kind: M2MangaPageIdentityKind,
    public val `value`: String,
)

/** Wire values of M2MangaPageIdentityKind. */
@Serializable
public enum class M2MangaPageIdentityKind(public val wireValue: String) {
    @SerialName("sourceId") SOURCE_ID("sourceId"),
    @SerialName("request") REQUEST("request"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2MangaPageIdentityKind> =
            values().associateBy(M2MangaPageIdentityKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2MangaPageIdentityKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2MangaDisplayHints(
    public val sourceImageStyle: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val fit: M2MangaDisplayHintsFit? = null,
)

/** Wire values of M2MangaDisplayHintsFit. */
@Serializable
public enum class M2MangaDisplayHintsFit(public val wireValue: String) {
    @SerialName("width") WIDTH("width"),
    @SerialName("contain") CONTAIN("contain"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2MangaDisplayHintsFit> =
            values().associateBy(M2MangaDisplayHintsFit::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2MangaDisplayHintsFit? = BY_WIRE[value]
    }
}

@Serializable
public data class M2MangaResourceData(
    public val resourceRef: String,
    public val request: M2MangaResourceDataRequest,
)

@Serializable
public data class M2MangaResourceDataRequest(
    public val url: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val requestRule: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val referrer: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val headers: Map<String, String>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourcePageId: String? = null,
)

@Serializable
public data class M2MangaProgressMapping(
    public val status: M2MangaProgressMappingStatus,
    public val reason: String,
    public val fromManifestVersion: String,
    public val fromPageId: String,
    public val progressRevision: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetPageId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetOrdinal: Long? = null,
)

/** Wire values of M2MangaProgressMappingStatus. */
@Serializable
public enum class M2MangaProgressMappingStatus(public val wireValue: String) {
    @SerialName("exact") EXACT("exact"),
    @SerialName("approximate") APPROXIMATE("approximate"),
    @SerialName("unresolved") UNRESOLVED("unresolved"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2MangaProgressMappingStatus> =
            values().associateBy(M2MangaProgressMappingStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2MangaProgressMappingStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M2MangaAnchorMapping(
    public val status: M2MangaAnchorMappingStatus,
    public val reason: String,
    public val fromManifestVersion: String,
    public val fromPageId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetPageId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetOrdinal: Long? = null,
)

/** Wire values of M2MangaAnchorMappingStatus. */
@Serializable
public enum class M2MangaAnchorMappingStatus(public val wireValue: String) {
    @SerialName("exact") EXACT("exact"),
    @SerialName("approximate") APPROXIMATE("approximate"),
    @SerialName("unresolved") UNRESOLVED("unresolved"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2MangaAnchorMappingStatus> =
            values().associateBy(M2MangaAnchorMappingStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2MangaAnchorMappingStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CacheDownloadOperationQueryParams(
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expected: M2DownloadOperationExpected? = null,
    public val action: M2CacheDownloadOperationQueryParamsAction,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
)

@Serializable(with = M2DownloadOperationExpectedSerializer::class)
public sealed interface M2DownloadOperationExpected

public object M2DownloadOperationExpectedSerializer : JsonContentPolymorphicSerializer<M2DownloadOperationExpected>(M2DownloadOperationExpected::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2DownloadOperationExpected> =
        when ((element as? JsonObject)?.get("action")?.jsonPrimitive?.content) {
            "prefetch" -> M2DownloadOperationExpectedPrefetch.serializer()
            "pause" -> M2DownloadOperationExpectedPause.serializer()
            "resume" -> M2DownloadOperationExpectedResume.serializer()
            "cancel" -> M2DownloadOperationExpectedCancel.serializer()
            "report" -> M2DownloadOperationExpectedReport.serializer()
            else -> throw SerializationException("Unknown M2DownloadOperationExpected kind")
        }
}

@Serializable
public data class M2DownloadOperationExpectedPrefetch(
    @Required
    public val action: M2DownloadOperationExpectedPrefetchAction = M2DownloadOperationExpectedPrefetchAction.PREFETCH,
    public val params: M2DownloadOperationExpectedPrefetchParams,
) : M2DownloadOperationExpected

@Serializable
public data class M2DownloadOperationExpectedPause(
    @Required
    public val action: M2DownloadOperationExpectedPauseAction = M2DownloadOperationExpectedPauseAction.PAUSE,
    public val params: M2DownloadOperationExpectedPauseParams,
) : M2DownloadOperationExpected

@Serializable
public data class M2DownloadOperationExpectedResume(
    @Required
    public val action: M2DownloadOperationExpectedResumeAction = M2DownloadOperationExpectedResumeAction.RESUME,
    public val params: M2DownloadOperationExpectedResumeParams,
) : M2DownloadOperationExpected

@Serializable
public data class M2DownloadOperationExpectedCancel(
    @Required
    public val action: M2DownloadOperationExpectedCancelAction = M2DownloadOperationExpectedCancelAction.CANCEL,
    public val params: M2DownloadOperationExpectedCancelParams,
) : M2DownloadOperationExpected

@Serializable
public data class M2DownloadOperationExpectedReport(
    @Required
    public val action: M2DownloadOperationExpectedReportAction = M2DownloadOperationExpectedReportAction.REPORT,
    public val params: M2DownloadOperationExpectedReportParams,
) : M2DownloadOperationExpected

/** Wire values of M2DownloadOperationExpectedPrefetchAction. */
@Serializable
public enum class M2DownloadOperationExpectedPrefetchAction(public val wireValue: String) {
    @SerialName("prefetch") PREFETCH("prefetch"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DownloadOperationExpectedPrefetchAction> =
            values().associateBy(M2DownloadOperationExpectedPrefetchAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DownloadOperationExpectedPrefetchAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M2DownloadOperationExpectedPrefetchParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val preparationRevision: Long? = null,
    public val sourceId: String,
    public val bookId: String,
    public val chapterRange: List<Long>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val priority: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val requestedAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentKind: M2DownloadOperationExpectedPrefetchParamsContentKind? = null,
    public val operationId: String,
    public val sequence: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val progressEvents: Boolean? = null,
)

/** Wire values of M2DownloadOperationExpectedPrefetchParamsContentKind. */
@Serializable
public enum class M2DownloadOperationExpectedPrefetchParamsContentKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DownloadOperationExpectedPrefetchParamsContentKind> =
            values().associateBy(M2DownloadOperationExpectedPrefetchParamsContentKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DownloadOperationExpectedPrefetchParamsContentKind? = BY_WIRE[value]
    }
}

/** Wire values of M2DownloadOperationExpectedPauseAction. */
@Serializable
public enum class M2DownloadOperationExpectedPauseAction(public val wireValue: String) {
    @SerialName("pause") PAUSE("pause"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DownloadOperationExpectedPauseAction> =
            values().associateBy(M2DownloadOperationExpectedPauseAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DownloadOperationExpectedPauseAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M2DownloadOperationExpectedPauseParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val now: Long? = null,
    public val operationId: String,
    public val sequence: Long,
)

/** Wire values of M2DownloadOperationExpectedResumeAction. */
@Serializable
public enum class M2DownloadOperationExpectedResumeAction(public val wireValue: String) {
    @SerialName("resume") RESUME("resume"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DownloadOperationExpectedResumeAction> =
            values().associateBy(M2DownloadOperationExpectedResumeAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DownloadOperationExpectedResumeAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M2DownloadOperationExpectedResumeParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val now: Long? = null,
    public val operationId: String,
    public val sequence: Long,
)

/** Wire values of M2DownloadOperationExpectedCancelAction. */
@Serializable
public enum class M2DownloadOperationExpectedCancelAction(public val wireValue: String) {
    @SerialName("cancel") CANCEL("cancel"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DownloadOperationExpectedCancelAction> =
            values().associateBy(M2DownloadOperationExpectedCancelAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DownloadOperationExpectedCancelAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M2DownloadOperationExpectedCancelParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val now: Long? = null,
    public val operationId: String,
    public val sequence: Long,
)

/** Wire values of M2DownloadOperationExpectedReportAction. */
@Serializable
public enum class M2DownloadOperationExpectedReportAction(public val wireValue: String) {
    @SerialName("report") REPORT("report"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DownloadOperationExpectedReportAction> =
            values().associateBy(M2DownloadOperationExpectedReportAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DownloadOperationExpectedReportAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M2DownloadOperationExpectedReportParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val token: String,
    public val outcome: M2DownloadOperationExpectedReportParamsOutcome,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val errorCode: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reportedAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val manga: M2MangaOfflineReceipt? = null,
    public val operationId: String,
    public val sequence: Long,
)

/** Wire values of M2DownloadOperationExpectedReportParamsOutcome. */
@Serializable
public enum class M2DownloadOperationExpectedReportParamsOutcome(public val wireValue: String) {
    @SerialName("completed") COMPLETED("completed"),
    @SerialName("failed") FAILED("failed"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DownloadOperationExpectedReportParamsOutcome> =
            values().associateBy(M2DownloadOperationExpectedReportParamsOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DownloadOperationExpectedReportParamsOutcome? = BY_WIRE[value]
    }
}

@Serializable
public data class M2MangaOfflineReceipt(
    public val chapter: M2MangaChapterIdentity,
    public val manifestVersion: String,
    public val resourceRefs: List<String>,
)

/** Wire values of M2CacheDownloadOperationQueryParamsAction. */
@Serializable
public enum class M2CacheDownloadOperationQueryParamsAction(public val wireValue: String) {
    @SerialName("prefetch") PREFETCH("prefetch"),
    @SerialName("pause") PAUSE("pause"),
    @SerialName("resume") RESUME("resume"),
    @SerialName("cancel") CANCEL("cancel"),
    @SerialName("report") REPORT("report"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheDownloadOperationQueryParamsAction> =
            values().associateBy(M2CacheDownloadOperationQueryParamsAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheDownloadOperationQueryParamsAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M2DownloadOperationQueryData(
    public val head: M2ReadingOperationBinding?,
    public val receipt: M2DownloadOperationReceipt?,
    public val canResumeOriginal: Boolean,
)

@Serializable
public data class M2ReadingOperationBinding(
    public val operationId: String,
    public val sequence: Long,
    public val payloadFingerprint: String,
)

@Serializable
public data class M2DownloadOperationReceipt(
    public val binding: M2ReadingOperationBinding,
    public val phase: M2DownloadOperationReceiptPhase,
    public val action: M2DownloadOperationReceiptAction,
    public val `data`: M2DownloadOperationData?,
)

/** Wire values of M2DownloadOperationReceiptPhase. */
@Serializable
public enum class M2DownloadOperationReceiptPhase(public val wireValue: String) {
    @SerialName("pending") PENDING("pending"),
    @SerialName("committed") COMMITTED("committed"),
    @SerialName("settled") SETTLED("settled"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DownloadOperationReceiptPhase> =
            values().associateBy(M2DownloadOperationReceiptPhase::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DownloadOperationReceiptPhase? = BY_WIRE[value]
    }
}

/** Wire values of M2DownloadOperationReceiptAction. */
@Serializable
public enum class M2DownloadOperationReceiptAction(public val wireValue: String) {
    @SerialName("prefetch") PREFETCH("prefetch"),
    @SerialName("pause") PAUSE("pause"),
    @SerialName("resume") RESUME("resume"),
    @SerialName("cancel") CANCEL("cancel"),
    @SerialName("report") REPORT("report"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2DownloadOperationReceiptAction> =
            values().associateBy(M2DownloadOperationReceiptAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2DownloadOperationReceiptAction? = BY_WIRE[value]
    }
}

/** Wire values of M2CacheDownloadTaskResultStatus. */
@Serializable
public enum class M2CacheDownloadTaskResultStatus(public val wireValue: String) {
    @SerialName("pending") PENDING("pending"),
    @SerialName("paused") PAUSED("paused"),
    @SerialName("inProgress") IN_PROGRESS("inProgress"),
    @SerialName("completed") COMPLETED("completed"),
    @SerialName("failed") FAILED("failed"),
    @SerialName("cancelled") CANCELLED("cancelled"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheDownloadTaskResultStatus> =
            values().associateBy(M2CacheDownloadTaskResultStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheDownloadTaskResultStatus? = BY_WIRE[value]
    }
}

/** Wire values of M2CacheChapterState. */
@Serializable
public enum class M2CacheChapterState(public val wireValue: String) {
    @SerialName("missing") MISSING("missing"),
    @SerialName("queued") QUEUED("queued"),
    @SerialName("paused") PAUSED("paused"),
    @SerialName("inProgress") IN_PROGRESS("inProgress"),
    @SerialName("cached") CACHED("cached"),
    @SerialName("completed") COMPLETED("completed"),
    @SerialName("failed") FAILED("failed"),
    @SerialName("cancelled") CANCELLED("cancelled"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheChapterState> =
            values().associateBy(M2CacheChapterState::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheChapterState? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CacheDownloadOperationSettleParams(
    public val operationId: String,
    public val sequence: Long,
    public val payloadFingerprint: String,
    public val sourceId: String,
    public val bookId: String,
    public val action: M2CacheDownloadOperationSettleParamsAction,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
)

/** Wire values of M2CacheDownloadOperationSettleParamsAction. */
@Serializable
public enum class M2CacheDownloadOperationSettleParamsAction(public val wireValue: String) {
    @SerialName("prefetch") PREFETCH("prefetch"),
    @SerialName("pause") PAUSE("pause"),
    @SerialName("resume") RESUME("resume"),
    @SerialName("cancel") CANCEL("cancel"),
    @SerialName("report") REPORT("report"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheDownloadOperationSettleParamsAction> =
            values().associateBy(M2CacheDownloadOperationSettleParamsAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheDownloadOperationSettleParamsAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceListParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val includeCheckReports: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val checkReportVersion: M2SourceListParamsCheckReportVersion? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val enabledOnly: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val includeBookSource: Boolean? = null,
)

@Serializable(with = M2SourceListParamsCheckReportVersionSerializer::class)
public enum class M2SourceListParamsCheckReportVersion(public val wireValue: Long) {
    V1(1L),
    V2(2L),
}

public object M2SourceListParamsCheckReportVersionSerializer : KSerializer<M2SourceListParamsCheckReportVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M2SourceListParamsCheckReportVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M2SourceListParamsCheckReportVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M2SourceListParamsCheckReportVersion {
        val wire = decoder.decodeLong()
        return M2SourceListParamsCheckReportVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M2SourceListParamsCheckReportVersion value: $wire")
    }
}

@Serializable
public data class M2SourceListData(
    public val sources: List<M2SourceListEntry>,
    public val total: Long,
)

@Serializable
public data class M2SourceListEntry(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val checkReports: List<M2SourceCheckHistoryEntry>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceVersion: String? = null,
    public val sourceId: String,
    public val name: String,
    public val baseUrl: String,
    public val enabled: Boolean,
    public val enabledExplore: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookSourceGroup: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookSourceType: JsonElement? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val loginUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookSource: JsonObject? = null,
)

@Serializable
public data class M2SourceCheckHistoryEntry(
    public val checkedAtMs: Long,
    public val stale: Boolean,
    public val report: M2SourceCheckReport,
)

@Serializable
public data class M2SourceCheckReport(
    public val version: M2SourceCheckReportVersion,
    public val mode: M2SourceCheckReportMode,
    public val traceId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val ruleDigest: String? = null,
    public val inputDigest: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val executionOptions: M2SourceCheckExecutionOptions? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val executionOptionsDigest: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentKind: M2SourceCheckReportContentKind? = null,
    public val steps: List<M2SourceCheckReportStepsItem>,
)

@Serializable(with = M2SourceCheckReportVersionSerializer::class)
public enum class M2SourceCheckReportVersion(public val wireValue: Long) {
    V1(1L),
    V2(2L),
}

public object M2SourceCheckReportVersionSerializer : KSerializer<M2SourceCheckReportVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M2SourceCheckReportVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M2SourceCheckReportVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M2SourceCheckReportVersion {
        val wire = decoder.decodeLong()
        return M2SourceCheckReportVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M2SourceCheckReportVersion value: $wire")
    }
}

/** Wire values of M2SourceCheckReportMode. */
@Serializable
public enum class M2SourceCheckReportMode(public val wireValue: String) {
    @SerialName("legacy") LEGACY("legacy"),
    @SerialName("search") SEARCH("search"),
    @SerialName("explore") EXPLORE("explore"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceCheckReportMode> =
            values().associateBy(M2SourceCheckReportMode::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceCheckReportMode? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceCheckExecutionOptions(
    public val timeoutMs: Long,
)

/** Wire values of M2SourceCheckReportContentKind. */
@Serializable
public enum class M2SourceCheckReportContentKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    @SerialName("url_only") URL_ONLY("url_only"),
    @SerialName("image") IMAGE("image"),
    @SerialName("audio") AUDIO("audio"),
    @SerialName("empty") EMPTY("empty"),
    @SerialName("unsupported") UNSUPPORTED("unsupported"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceCheckReportContentKind> =
            values().associateBy(M2SourceCheckReportContentKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceCheckReportContentKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceCheckReportStepsItem(
    public val level: M2SourceCheckReportStepsItemLevel,
    public val requested: Boolean,
    public val executed: Boolean,
    public val status: M2SourceCheckReportStepsItemStatus,
    public val durationMs: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reason: String? = null,
)

/** Wire values of M2SourceCheckReportStepsItemLevel. */
@Serializable
public enum class M2SourceCheckReportStepsItemLevel(public val wireValue: String) {
    @SerialName("L1") L1("L1"),
    @SerialName("L2") L2("L2"),
    @SerialName("L3") L3("L3"),
    @SerialName("L4") L4("L4"),
    @SerialName("L5") L5("L5"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceCheckReportStepsItemLevel> =
            values().associateBy(M2SourceCheckReportStepsItemLevel::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceCheckReportStepsItemLevel? = BY_WIRE[value]
    }
}

/** Wire values of M2SourceCheckReportStepsItemStatus. */
@Serializable
public enum class M2SourceCheckReportStepsItemStatus(public val wireValue: String) {
    @SerialName("pass") PASS("pass"),
    @SerialName("fail") FAIL("fail"),
    @SerialName("not_requested") NOT_REQUESTED("not_requested"),
    @SerialName("not_supported") NOT_SUPPORTED("not_supported"),
    @SerialName("blocked") BLOCKED("blocked"),
    @SerialName("cancelled") CANCELLED("cancelled"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceCheckReportStepsItemStatus> =
            values().associateBy(M2SourceCheckReportStepsItemStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceCheckReportStepsItemStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceUpdateParams(
    public val sourceId: String,
    public val enabled: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedSourceVersion: String? = null,
)

@Serializable
public data class M2SourceUpdateData(
    public val source: M2SourceListEntry,
)

@Serializable
public data class M2SourceDeleteParams(
    public val sourceIds: List<String>,
)

@Serializable
public data class M2SourceDeleteData(
    public val deleted: Long,
)

@Serializable
public data class M2SourceCheckParams(
    public val sourceIds: List<String>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val keyword: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val timeoutMs: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val levels: List<M2SourceCheckParamsLevelsItem>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val responses: List<M2SourceCheckInput>? = null,
)

/** Wire values of M2SourceCheckParamsLevelsItem. */
@Serializable
public enum class M2SourceCheckParamsLevelsItem(public val wireValue: String) {
    @SerialName("L1") L1("L1"),
    @SerialName("L2") L2("L2"),
    @SerialName("L3") L3("L3"),
    @SerialName("L4") L4("L4"),
    @SerialName("L5") L5("L5"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceCheckParamsLevelsItem> =
            values().associateBy(M2SourceCheckParamsLevelsItem::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceCheckParamsLevelsItem? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceCheckInput(
    public val sourceId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val searchResponse: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val detailResponse: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val tocResponse: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentResponse: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val book: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterTitle: String? = null,
)

@Serializable
public data class M2SourceCheckResultData(
    public val results: List<M2SourceCheckResult>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val traceId: String? = null,
)

@Serializable
public data class M2SourceCheckResult(
    public val sourceId: String,
    public val available: Boolean,
    public val levelsPassed: List<M2SourceCheckResultLevelsPassedItem>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val failureReason: String? = null,
    public val durationMs: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val report: M2SourceCheckReport? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val debugLogs: List<M2DebugLogEntry>? = null,
)

/** Wire values of M2SourceCheckResultLevelsPassedItem. */
@Serializable
public enum class M2SourceCheckResultLevelsPassedItem(public val wireValue: String) {
    @SerialName("L1") L1("L1"),
    @SerialName("L2") L2("L2"),
    @SerialName("L3") L3("L3"),
    @SerialName("L4") L4("L4"),
    @SerialName("L5") L5("L5"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceCheckResultLevelsPassedItem> =
            values().associateBy(M2SourceCheckResultLevelsPassedItem::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceCheckResultLevelsPassedItem? = BY_WIRE[value]
    }
}

@Serializable
public data class M2DebugLogEntry(
    public val state: Long,
    public val msg: String,
    public val timestampMs: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val step: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val rule: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val extractedCount: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val errorKind: String? = null,
)

@Serializable
public data class M2SourceCheckRunParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reportVersion: M2SourceCheckRunParamsReportVersion? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val mode: M2SourceCheckRunParamsMode? = null,
    public val sourceIds: List<String>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val keyword: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val keywordOverride: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val timeoutMs: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val levels: List<M2SourceCheckRunParamsLevelsItem>? = null,
)

@Serializable(with = M2SourceCheckRunParamsReportVersionSerializer::class)
public enum class M2SourceCheckRunParamsReportVersion(public val wireValue: Long) {
    V1(1L),
    V2(2L),
}

public object M2SourceCheckRunParamsReportVersionSerializer : KSerializer<M2SourceCheckRunParamsReportVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M2SourceCheckRunParamsReportVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M2SourceCheckRunParamsReportVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M2SourceCheckRunParamsReportVersion {
        val wire = decoder.decodeLong()
        return M2SourceCheckRunParamsReportVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M2SourceCheckRunParamsReportVersion value: $wire")
    }
}

/** Wire values of M2SourceCheckRunParamsMode. */
@Serializable
public enum class M2SourceCheckRunParamsMode(public val wireValue: String) {
    @SerialName("legacy") LEGACY("legacy"),
    @SerialName("search") SEARCH("search"),
    @SerialName("explore") EXPLORE("explore"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceCheckRunParamsMode> =
            values().associateBy(M2SourceCheckRunParamsMode::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceCheckRunParamsMode? = BY_WIRE[value]
    }
}

/** Wire values of M2SourceCheckRunParamsLevelsItem. */
@Serializable
public enum class M2SourceCheckRunParamsLevelsItem(public val wireValue: String) {
    @SerialName("L1") L1("L1"),
    @SerialName("L2") L2("L2"),
    @SerialName("L3") L3("L3"),
    @SerialName("L4") L4("L4"),
    @SerialName("L5") L5("L5"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceCheckRunParamsLevelsItem> =
            values().associateBy(M2SourceCheckRunParamsLevelsItem::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceCheckRunParamsLevelsItem? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceCheckEphemeralRunParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reportVersion: Long? = null,
    public val sources: List<JsonElement>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val mode: M2SourceCheckEphemeralRunParamsMode? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val keyword: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val keywordOverride: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val timeoutMs: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val levels: List<M2SourceCheckRunParamsItem>? = null,
)

/** Wire values of M2SourceCheckEphemeralRunParamsMode. */
@Serializable
public enum class M2SourceCheckEphemeralRunParamsMode(public val wireValue: String) {
    @SerialName("legacy") LEGACY("legacy"),
    @SerialName("search") SEARCH("search"),
    @SerialName("explore") EXPLORE("explore"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceCheckEphemeralRunParamsMode> =
            values().associateBy(M2SourceCheckEphemeralRunParamsMode::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceCheckEphemeralRunParamsMode? = BY_WIRE[value]
    }
}

/** Wire values of M2SourceCheckRunParamsItem. */
@Serializable
public enum class M2SourceCheckRunParamsItem(public val wireValue: String) {
    @SerialName("L1") L1("L1"),
    @SerialName("L2") L2("L2"),
    @SerialName("L3") L3("L3"),
    @SerialName("L4") L4("L4"),
    @SerialName("L5") L5("L5"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceCheckRunParamsItem> =
            values().associateBy(M2SourceCheckRunParamsItem::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceCheckRunParamsItem? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceCheckReportClearParams(
    public val sourceIds: List<String>,
)

@Serializable
public data class M2SourceCheckReportClearData(
    public val clearedCount: Long,
    public val sourceIds: List<String>,
)

@Serializable
public data class M2SourceGroupCatalogParams(
    @Required
    public val reportVersion: M2SourceGroupCatalogParamsReportVersion = M2SourceGroupCatalogParamsReportVersion.V1,
)

@Serializable(with = M2SourceGroupCatalogParamsReportVersionSerializer::class)
public enum class M2SourceGroupCatalogParamsReportVersion(public val wireValue: Long) {
    V1(1L),
}

public object M2SourceGroupCatalogParamsReportVersionSerializer : KSerializer<M2SourceGroupCatalogParamsReportVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M2SourceGroupCatalogParamsReportVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M2SourceGroupCatalogParamsReportVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M2SourceGroupCatalogParamsReportVersion {
        val wire = decoder.decodeLong()
        return M2SourceGroupCatalogParamsReportVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M2SourceGroupCatalogParamsReportVersion value: $wire")
    }
}

@Serializable
public data class M2SourceGroupCatalogData(
    @Required
    public val version: M2SourceGroupCatalogDataVersion = M2SourceGroupCatalogDataVersion.V1,
    public val revision: Long,
    public val groups: List<M2SourceGroupRecord>,
    public val memberships: List<M2SourceGroupMembership>,
)

@Serializable(with = M2SourceGroupCatalogDataVersionSerializer::class)
public enum class M2SourceGroupCatalogDataVersion(public val wireValue: Long) {
    V1(1L),
}

public object M2SourceGroupCatalogDataVersionSerializer : KSerializer<M2SourceGroupCatalogDataVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M2SourceGroupCatalogDataVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M2SourceGroupCatalogDataVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M2SourceGroupCatalogDataVersion {
        val wire = decoder.decodeLong()
        return M2SourceGroupCatalogDataVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M2SourceGroupCatalogDataVersion value: $wire")
    }
}

@Serializable
public data class M2SourceGroupRecord(
    public val groupId: String,
    public val name: String,
)

@Serializable
public data class M2SourceGroupMembership(
    public val sourceId: String,
    public val groupId: String,
    public val locallyAssigned: Boolean,
)

@Serializable
public data class M2RuleSubUpdatePreviewParams(
    public val subscriptionId: Long,
    public val remoteJson: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetKind: M2RuleSubUpdatePreviewParamsTargetKind? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expected: M2RuleSubUpdatePreviewExpected? = null,
)

/** Wire values of M2RuleSubUpdatePreviewParamsTargetKind. */
@Serializable
public enum class M2RuleSubUpdatePreviewParamsTargetKind(public val wireValue: String) {
    @SerialName("bookSource") BOOK_SOURCE("bookSource"),
    @SerialName("replaceRule") REPLACE_RULE("replaceRule"),
    @SerialName("rss") RSS("rss"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RuleSubUpdatePreviewParamsTargetKind> =
            values().associateBy(M2RuleSubUpdatePreviewParamsTargetKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RuleSubUpdatePreviewParamsTargetKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2RuleSubUpdatePreviewExpected(
    public val subscription: M2RuleSubPutParams,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val rulesHead: M2ReadingOperationBinding? = null,
)

@Serializable
public data class M2RuleSubPutParams(
    public val id: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val name: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val url: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val type: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val customOrder: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val autoUpdate: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val update: Long? = null,
)

@Serializable
public data class M2RuleSubUpdatePreviewData(
    public val planId: String,
    public val subscriptionId: Long,
    public val remoteDigest: String,
    public val expiresAt: Long,
    public val changes: List<M2RuleSubUpdateChange>,
)

@Serializable
public data class M2RuleSubUpdateChange(
    public val sourceId: String,
    public val name: String,
    public val kind: M2RuleSubUpdateChangeKind,
)

/** Wire values of M2RuleSubUpdateChangeKind. */
@Serializable
public enum class M2RuleSubUpdateChangeKind(public val wireValue: String) {
    @SerialName("added") ADDED("added"),
    @SerialName("update") UPDATE("update"),
    @SerialName("unchanged") UNCHANGED("unchanged"),
    @SerialName("localOnly") LOCAL_ONLY("localOnly"),
    @SerialName("conflict") CONFLICT("conflict"),
    @SerialName("removedRemote") REMOVED_REMOTE("removedRemote"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RuleSubUpdateChangeKind> =
            values().associateBy(M2RuleSubUpdateChangeKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RuleSubUpdateChangeKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2BookDetailParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val preparationRevision: Long? = null,
    public val sourceId: String,
    public val book: M2BookDetailBookInput,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val detailResponse: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val detailRequest: M2HostHttpRequest? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val source: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bookUrl: String? = null,
)

@Serializable
public data class M2BookDetailBookInput(
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val title: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val author: String? = null,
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
public data class M2BookDetailData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceVersion: String? = null,
    public val sourceId: String,
    public val book: M2BookDetailBookData,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val tocUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val http: M2RemoteHttpDiagnosticsData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentKind: M2BookDetailDataContentKind? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val variables: Map<String, String>? = null,
)

@Serializable
public data class M2BookDetailBookData(
    public val bookId: String,
    public val title: String,
    public val author: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val authorIdentity: M2BookAuthorIdentityData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val coverUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val intro: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val kind: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lastChapter: String? = null,
)

@Serializable
public data class M2BookAuthorIdentityData(
    @Required
    public val schemaVersion: M2BookAuthorIdentityDataSchemaVersion = M2BookAuthorIdentityDataSchemaVersion.V1,
    public val sourceVersion: String,
    public val `field`: M2BookAuthorIdentityDataField,
    public val raw: String,
    public val label: String,
    @Required
    public val rule: M2BookAuthorIdentityDataRule = M2BookAuthorIdentityDataRule.AUTHOR_NICKNAME_AT_V1,
)

@Serializable(with = M2BookAuthorIdentityDataSchemaVersionSerializer::class)
public enum class M2BookAuthorIdentityDataSchemaVersion(public val wireValue: Long) {
    V1(1L),
}

public object M2BookAuthorIdentityDataSchemaVersionSerializer : KSerializer<M2BookAuthorIdentityDataSchemaVersion> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M2BookAuthorIdentityDataSchemaVersion", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M2BookAuthorIdentityDataSchemaVersion) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M2BookAuthorIdentityDataSchemaVersion {
        val wire = decoder.decodeLong()
        return M2BookAuthorIdentityDataSchemaVersion.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M2BookAuthorIdentityDataSchemaVersion value: $wire")
    }
}

/** Wire values of M2BookAuthorIdentityDataField. */
@Serializable
public enum class M2BookAuthorIdentityDataField(public val wireValue: String) {
    @SerialName("search") SEARCH("search"),
    @SerialName("detail") DETAIL("detail"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookAuthorIdentityDataField> =
            values().associateBy(M2BookAuthorIdentityDataField::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookAuthorIdentityDataField? = BY_WIRE[value]
    }
}

/** Wire values of M2BookAuthorIdentityDataRule. */
@Serializable
public enum class M2BookAuthorIdentityDataRule(public val wireValue: String) {
    @SerialName("author-nickname-at-v1") AUTHOR_NICKNAME_AT_V1("author-nickname-at-v1"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookAuthorIdentityDataRule> =
            values().associateBy(M2BookAuthorIdentityDataRule::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookAuthorIdentityDataRule? = BY_WIRE[value]
    }
}

/** Wire values of M2BookDetailDataContentKind. */
@Serializable
public enum class M2BookDetailDataContentKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    @SerialName("manga") MANGA("manga"),
    @SerialName("audio") AUDIO("audio"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookDetailDataContentKind> =
            values().associateBy(M2BookDetailDataContentKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookDetailDataContentKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2ChapterContentParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val directoryTargetProof: M2DirectoryTargetProof? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val preparationRevision: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val cacheOnly: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val forceRefresh: Boolean? = null,
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterResponse: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterRequest: M2HostHttpRequest? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val jsRule: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val source: JsonObject? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val variables: Map<String, String>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val upgradeCachedContent: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val positionContext: M2RemoteContentPositionContext? = null,
)

@Serializable
public data class M2DirectoryTargetProof(
    public val sourceId: String,
    public val bookId: String,
    public val catalogRevision: String,
    public val structureRevision: String,
    public val nodeId: String,
    public val chapterIndex: Long,
    public val url: String,
)

@Serializable
public data class M2RemoteContentPositionContext(
    public val bodyVersion: String,
    public val processingVersion: String,
    public val anchors: List<M2RemoteContentPositionAnchor>,
)

@Serializable
public data class M2RemoteContentPositionAnchor(
    public val id: String,
    public val offset: Long,
)

@Serializable
public data class M2ChapterContentData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val bodyVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val processingVersion: String? = null,
    public val sourceId: String,
    public val bookId: String,
    public val chapterTitle: String,
    public val content: JsonElement,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val blocks: List<M2ReadingDocumentBlockData>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentFormatVersion: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentRefreshRequired: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceCorrectionRequired: Boolean? = null,
    public val via: M2ChapterContentDataVia,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val http: M2RemoteHttpDiagnosticsData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val positionMigration: M2RemoteContentPositionMigrationData? = null,
)

@Serializable(with = M2ReadingDocumentBlockDataSerializer::class)
public sealed interface M2ReadingDocumentBlockData

public object M2ReadingDocumentBlockDataSerializer : JsonContentPolymorphicSerializer<M2ReadingDocumentBlockData>(M2ReadingDocumentBlockData::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2ReadingDocumentBlockData> =
        when ((element as? JsonObject)?.get("kind")?.jsonPrimitive?.content) {
            "text" -> M2ReadingDocumentBlockDataText.serializer()
            "image" -> M2ReadingDocumentBlockDataImage.serializer()
            else -> throw SerializationException("Unknown M2ReadingDocumentBlockData kind")
        }
}

@Serializable
public data class M2ReadingDocumentBlockDataText(
    @Required
    public val kind: M2ReadingDocumentBlockDataTextKind = M2ReadingDocumentBlockDataTextKind.TEXT,
    public val text: String,
    public val startScalar: Long,
    public val endScalar: Long,
) : M2ReadingDocumentBlockData

@Serializable
public data class M2ReadingDocumentBlockDataImage(
    @Required
    public val kind: M2ReadingDocumentBlockDataImageKind = M2ReadingDocumentBlockDataImageKind.IMAGE,
    public val source: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imageWidthBasisPoints: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imageIntrinsicWidth: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imageIntrinsicHeight: Long? = null,
    public val startScalar: Long,
    public val endScalar: Long,
) : M2ReadingDocumentBlockData

/** Wire values of M2ReadingDocumentBlockDataTextKind. */
@Serializable
public enum class M2ReadingDocumentBlockDataTextKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ReadingDocumentBlockDataTextKind> =
            values().associateBy(M2ReadingDocumentBlockDataTextKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ReadingDocumentBlockDataTextKind? = BY_WIRE[value]
    }
}

/** Wire values of M2ReadingDocumentBlockDataImageKind. */
@Serializable
public enum class M2ReadingDocumentBlockDataImageKind(public val wireValue: String) {
    @SerialName("image") IMAGE("image"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ReadingDocumentBlockDataImageKind> =
            values().associateBy(M2ReadingDocumentBlockDataImageKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ReadingDocumentBlockDataImageKind? = BY_WIRE[value]
    }
}

/** Wire values of M2ChapterContentDataVia. */
@Serializable
public enum class M2ChapterContentDataVia(public val wireValue: String) {
    @SerialName("rule") RULE("rule"),
    @SerialName("js") JS("js"),
    @SerialName("cache") CACHE("cache"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2ChapterContentDataVia> =
            values().associateBy(M2ChapterContentDataVia::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2ChapterContentDataVia? = BY_WIRE[value]
    }
}

@Serializable
public data class M2RemoteContentPositionMigrationData(
    public val status: M2RemoteContentPositionMigrationDataStatus,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reason: String? = null,
    public val previousBodyVersion: String,
    public val bodyVersion: String,
    public val previousProcessingVersion: String,
    public val processingVersion: String,
    public val anchors: List<M2RemoteContentMappedAnchor>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val progress: M2ReadingProgressData? = null,
)

/** Wire values of M2RemoteContentPositionMigrationDataStatus. */
@Serializable
public enum class M2RemoteContentPositionMigrationDataStatus(public val wireValue: String) {
    @SerialName("committed") COMMITTED("committed"),
    @SerialName("unchanged") UNCHANGED("unchanged"),
    @SerialName("preserved") PRESERVED("preserved"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2RemoteContentPositionMigrationDataStatus> =
            values().associateBy(M2RemoteContentPositionMigrationDataStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2RemoteContentPositionMigrationDataStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M2RemoteContentMappedAnchor(
    public val id: String,
    public val previousOffset: Long,
    public val offset: Long,
)

@Serializable
public data class M2ReadingProgressData(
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
public data class M2ChangeBookSourceParams(
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val keyword: String? = null,
    public val sourceIds: List<String>,
)

@Serializable
public data class M2ChangeBookSourceData(
    public val candidates: List<M2ChangeBookSourceCandidate>,
)

@Serializable
public data class M2ChangeBookSourceCandidate(
    public val sourceId: String,
    public val bookUrl: String,
    public val bookName: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val author: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val authorIdentity: M2BookAuthorIdentityData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val coverUrl: String? = null,
)

@Serializable
public data class M2SourceSwitchCommitParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
    public val from: M2SourceSwitchBookKey,
    public val target: M2SourceSwitchTargetBookData,
    public val newToc: List<M2SourceSwitchChapterData>,
    public val currentChapterTitle: String,
    public val currentChapterIndex: Long,
    public val updatedAt: Long,
)

@Serializable
public data class M2SourceSwitchBookKey(
    public val sourceId: String,
    public val bookId: String,
)

@Serializable
public data class M2SourceSwitchTargetBookData(
    public val sourceId: String,
    public val bookId: String,
    public val title: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val author: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val coverUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val intro: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val kind: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lastChapter: String? = null,
)

@Serializable
public data class M2SourceSwitchChapterData(
    public val chapterId: String,
    public val chapterTitle: String,
    public val chapterUrl: String,
    public val order: Long,
)

@Serializable
public data class M2SourceSwitchCommitData(
    public val transactionId: String,
    public val phase: M2SourceSwitchTransactionPhase,
    public val book: M2BookshelfEntryData,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val progress: M2ReadingProgressData? = null,
    public val matchedChapter: M2SourceSwitchChapterData,
    public val strategy: M2SourceSwitchCommitDataStrategy,
)

/** Wire values of M2SourceSwitchTransactionPhase. */
@Serializable
public enum class M2SourceSwitchTransactionPhase(public val wireValue: String) {
    @SerialName("pending") PENDING("pending"),
    @SerialName("finalized") FINALIZED("finalized"),
    @SerialName("rolledBack") ROLLED_BACK("rolledBack"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceSwitchTransactionPhase> =
            values().associateBy(M2SourceSwitchTransactionPhase::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceSwitchTransactionPhase? = BY_WIRE[value]
    }
}

@Serializable
public data class M2BookshelfEntryData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val readingPosition: M2BookshelfReadingPositionData? = null,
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
    public val contentKind: M2BookshelfEntryDataContentKind? = null,
)

@Serializable
public data class M2BookshelfReadingPositionData(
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

/** Wire values of M2BookshelfEntryDataContentKind. */
@Serializable
public enum class M2BookshelfEntryDataContentKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    @SerialName("manga") MANGA("manga"),
    @SerialName("audio") AUDIO("audio"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2BookshelfEntryDataContentKind> =
            values().associateBy(M2BookshelfEntryDataContentKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2BookshelfEntryDataContentKind? = BY_WIRE[value]
    }
}

/** Wire values of M2SourceSwitchCommitDataStrategy. */
@Serializable
public enum class M2SourceSwitchCommitDataStrategy(public val wireValue: String) {
    @SerialName("exactTitleMatch") EXACT_TITLE_MATCH("exactTitleMatch"),
    @SerialName("orderIndexMatch") ORDER_INDEX_MATCH("orderIndexMatch"),
    @SerialName("fuzzyTitleMatch") FUZZY_TITLE_MATCH("fuzzyTitleMatch"),
    @SerialName("lastReadFallback") LAST_READ_FALLBACK("lastReadFallback"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceSwitchCommitDataStrategy> =
            values().associateBy(M2SourceSwitchCommitDataStrategy::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceSwitchCommitDataStrategy? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceSwitchPendingListData(
    public val pending: List<M2PendingSourceSwitchData>,
)

@Serializable
public data class M2PendingSourceSwitchData(
    public val transactionId: String,
    @Required
    public val phase: M2PendingSourceSwitchDataPhase = M2PendingSourceSwitchDataPhase.PENDING,
    public val createdAt: Long,
    public val from: M2SourceSwitchBookKey,
    public val target: M2SourceSwitchBookKey,
)

/** Wire values of M2PendingSourceSwitchDataPhase. */
@Serializable
public enum class M2PendingSourceSwitchDataPhase(public val wireValue: String) {
    @SerialName("pending") PENDING("pending"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2PendingSourceSwitchDataPhase> =
            values().associateBy(M2PendingSourceSwitchDataPhase::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2PendingSourceSwitchDataPhase? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceSwitchTransactionQueryParams(
    public val operationId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expected: M2SourceSwitchCommitParams? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedStage: M2SourceSwitchStageExpected? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedCanonical: M2ReadingProgressUpdateParams? = null,
)

@Serializable
public data class M2SourceSwitchStageExpected(
    public val method: M2SourceSwitchStageExpectedMethod,
    public val params: M2SourceSwitchTransactionParams,
)

/** Wire values of M2SourceSwitchStageExpectedMethod. */
@Serializable
public enum class M2SourceSwitchStageExpectedMethod(public val wireValue: String) {
    @SerialName("source.switch.finalize") SOURCE_SWITCH_FINALIZE("source.switch.finalize"),
    @SerialName("source.switch.rollback") SOURCE_SWITCH_ROLLBACK("source.switch.rollback"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceSwitchStageExpectedMethod> =
            values().associateBy(M2SourceSwitchStageExpectedMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceSwitchStageExpectedMethod? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceSwitchTransactionParams(
    public val transactionId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
)

@Serializable(with = M2ReadingProgressUpdateParamsSerializer::class)
public sealed interface M2ReadingProgressUpdateParams

public object M2ReadingProgressUpdateParamsSerializer : JsonContentPolymorphicSerializer<M2ReadingProgressUpdateParams>(M2ReadingProgressUpdateParams::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2ReadingProgressUpdateParams> =
        when ((element as? JsonObject)?.get("kind")?.jsonPrimitive?.content) {
            null -> M2TextReadingProgressUpdateParams.serializer()
            "manga" -> M2MangaProgressUpdateParams.serializer()
            else -> throw SerializationException("Unknown M2ReadingProgressUpdateParams kind")
        }
}

@Serializable
public data class M2TextReadingProgressUpdateParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val directoryTargetProof: M2DirectoryTargetProof? = null,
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
    public val anchor: M2ReaderLocationAnchorData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val layout: M2ReaderLocationLayoutData? = null,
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
) : M2ReadingProgressUpdateParams

@Serializable
public data class M2MangaProgressUpdateParams(
    @Required
    public val kind: M2MangaProgressUpdateParamsKind = M2MangaProgressUpdateParamsKind.MANGA,
    public val location: M2MangaLocation,
    public val expectedEpoch: Long,
    public val expectedRevision: Long,
) : M2ReadingProgressUpdateParams

@Serializable
public data class M2ReaderLocationAnchorData(
    public val chapterOffset: Long,
    public val chapterProgress: Double,
)

@Serializable
public data class M2ReaderLocationLayoutData(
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

/** Wire values of M2MangaProgressUpdateParamsKind. */
@Serializable
public enum class M2MangaProgressUpdateParamsKind(public val wireValue: String) {
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2MangaProgressUpdateParamsKind> =
            values().associateBy(M2MangaProgressUpdateParamsKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2MangaProgressUpdateParamsKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2MangaLocation(
    @Required
    public val kind: M2MangaLocationKind = M2MangaLocationKind.MANGA,
    public val chapter: M2MangaChapterIdentity,
    public val manifestVersion: String,
    public val pageId: String,
    public val pageOrdinalFallback: Long,
    public val x: Double,
    public val y: Double,
    public val progressRevision: Long,
)

/** Wire values of M2MangaLocationKind. */
@Serializable
public enum class M2MangaLocationKind(public val wireValue: String) {
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2MangaLocationKind> =
            values().associateBy(M2MangaLocationKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2MangaLocationKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M2SourceSwitchTransactionQueryData(
    public val head: M2SourceSwitchHeadData?,
    public val transaction: M2SourceSwitchTransactionReceiptData?,
)

@Serializable
public data class M2SourceSwitchHeadData(
    public val operationId: String,
    public val sequence: Long,
)

@Serializable
public data class M2SourceSwitchTransactionReceiptData(
    public val operationId: String,
    public val sequence: Long,
    public val payloadFingerprint: String,
    public val from: M2SourceSwitchBookKey,
    public val target: M2SourceSwitchBookKey,
    public val phase: M2SourceSwitchTransactionPhase,
    public val commit: M2SourceSwitchCommitData,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val restoredBook: M2BookshelfEntryData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val restoredProgress: M2ReadingProgressData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val originalCommit: M2SourceSwitchCommitData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val stage: M2SourceSwitchStageReceiptData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val canonicalProgress: M2ReadingProgressUpdateData? = null,
)

@Serializable
public data class M2SourceSwitchStageReceiptData(
    public val operationId: String,
    public val sequence: Long,
    public val method: M2SourceSwitchStageReceiptDataMethod,
    public val payloadFingerprint: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val result: M2SourceSwitchStageReceiptDataResult? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val error: ReaderCoreError? = null,
)

/** Wire values of M2SourceSwitchStageReceiptDataMethod. */
@Serializable
public enum class M2SourceSwitchStageReceiptDataMethod(public val wireValue: String) {
    @SerialName("source.switch.finalize") SOURCE_SWITCH_FINALIZE("source.switch.finalize"),
    @SerialName("source.switch.rollback") SOURCE_SWITCH_ROLLBACK("source.switch.rollback"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceSwitchStageReceiptDataMethod> =
            values().associateBy(M2SourceSwitchStageReceiptDataMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceSwitchStageReceiptDataMethod? = BY_WIRE[value]
    }
}

@Serializable(with = M2SourceSwitchStageReceiptDataResultSerializer::class)
public sealed interface M2SourceSwitchStageReceiptDataResult

public object M2SourceSwitchStageReceiptDataResultSerializer : JsonContentPolymorphicSerializer<M2SourceSwitchStageReceiptDataResult>(M2SourceSwitchStageReceiptDataResult::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M2SourceSwitchStageReceiptDataResult> =
        when ((element as? JsonObject)?.get("phase")?.jsonPrimitive?.content) {
            "finalized" -> M2SourceSwitchFinalizeData.serializer()
            "rolledBack" -> M2SourceSwitchRollbackData.serializer()
            else -> throw SerializationException("Unknown M2SourceSwitchStageReceiptDataResult kind")
        }
}

@Serializable
public data class M2SourceSwitchFinalizeData(
    public val transactionId: String,
    @Required
    public val phase: M2SourceSwitchFinalizeDataPhase = M2SourceSwitchFinalizeDataPhase.FINALIZED,
    public val changed: Boolean,
) : M2SourceSwitchStageReceiptDataResult

@Serializable
public data class M2SourceSwitchRollbackData(
    public val transactionId: String,
    @Required
    public val phase: M2SourceSwitchRollbackDataPhase = M2SourceSwitchRollbackDataPhase.ROLLED_BACK,
    public val changed: Boolean,
    public val restoredBook: M2BookshelfEntryData,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val restoredProgress: M2ReadingProgressData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reinstatedTargetBook: M2BookshelfEntryData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reinstatedTargetProgress: M2ReadingProgressData? = null,
) : M2SourceSwitchStageReceiptDataResult

/** Wire values of M2SourceSwitchFinalizeDataPhase. */
@Serializable
public enum class M2SourceSwitchFinalizeDataPhase(public val wireValue: String) {
    @SerialName("finalized") FINALIZED("finalized"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceSwitchFinalizeDataPhase> =
            values().associateBy(M2SourceSwitchFinalizeDataPhase::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceSwitchFinalizeDataPhase? = BY_WIRE[value]
    }
}

/** Wire values of M2SourceSwitchRollbackDataPhase. */
@Serializable
public enum class M2SourceSwitchRollbackDataPhase(public val wireValue: String) {
    @SerialName("rolledBack") ROLLED_BACK("rolledBack"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2SourceSwitchRollbackDataPhase> =
            values().associateBy(M2SourceSwitchRollbackDataPhase::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2SourceSwitchRollbackDataPhase? = BY_WIRE[value]
    }
}

@Serializable
public data class M2ReadingProgressUpdateData(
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
public data class M2SourceSwitchRecoverData(
    public val recovered: List<M2SourceSwitchRollbackData>,
)

@Serializable
public data class M2CacheBookStatusParams(
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val includeGlobalStats: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val includeChapterStates: Boolean? = null,
)

@Serializable
public data class M2CacheBookStatusData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sourceVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val catalogAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val catalogVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contextVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val continuationVariables: Map<String, String>? = null,
    public val sourceId: String,
    public val bookId: String,
    public val tocAvailable: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterStatesIncluded: Boolean? = null,
    public val chapterCount: Long,
    public val chapters: List<M2CacheChapterStatusData>,
    public val cachedCount: Long,
    public val queuedCount: Long,
    public val inProgressCount: Long,
    public val completedCount: Long,
    public val failedCount: Long,
    public val cancelledCount: Long,
    public val missingCount: Long,
    public val globalStats: M2CacheGlobalStatsData,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val readableChapterCount: Long? = null,
)

@Serializable
public data class M2CacheChapterStatusData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val level: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val displayTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contextTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val isVip: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val isPay: Boolean? = null,
    public val chapterIndex: Long,
    public val title: String,
    public val url: String,
    public val state: M2CacheChapterState,
    public val cachedBytes: Long,
    public val attempts: Long,
    public val maxAttempts: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lastError: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val navigable: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val proofState: M2CacheChapterStatusDataProofState? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val resumeOnly: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val mangaManifestVersion: String? = null,
)

/** Wire values of M2CacheChapterStatusDataProofState. */
@Serializable
public enum class M2CacheChapterStatusDataProofState(public val wireValue: String) {
    @SerialName("verified") VERIFIED("verified"),
    @SerialName("legacyUnknown") LEGACY_UNKNOWN("legacyUnknown"),
    @SerialName("invalid") INVALID("invalid"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheChapterStatusDataProofState> =
            values().associateBy(M2CacheChapterStatusDataProofState::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheChapterStatusDataProofState? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CacheGlobalStatsData(
    public val entryCount: Long,
    public val totalContentBytes: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val oldestCachedAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val newestCachedAt: Long? = null,
    public val queueEntryCount: Long,
    public val queuedCount: Long,
    public val inProgressCount: Long,
    public val completedCount: Long,
    public val failedCount: Long,
    public val cancelledCount: Long,
)

@Serializable
public data class M2CacheDownloadTaskParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val now: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
)

@Serializable
public data class M2CacheChapterMaterializationReportParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val token: String,
    public val outcome: M2CacheChapterMaterializationReportParamsOutcome,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val errorCode: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reportedAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val manga: M2MangaOfflineReceipt? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
)

/** Wire values of M2CacheChapterMaterializationReportParamsOutcome. */
@Serializable
public enum class M2CacheChapterMaterializationReportParamsOutcome(public val wireValue: String) {
    @SerialName("completed") COMPLETED("completed"),
    @SerialName("failed") FAILED("failed"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheChapterMaterializationReportParamsOutcome> =
            values().associateBy(M2CacheChapterMaterializationReportParamsOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheChapterMaterializationReportParamsOutcome? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CacheStorageParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val retainCompletedQueue: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val retainedChapters: List<M2CacheStorageChapter>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val protectedChapters: List<M2CacheStorageChapter>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reason: M2CacheStorageParamsReason? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val nowSeconds: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val ttlSeconds: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val capacityBytes: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val hostImageChapters: List<M2CacheStorageImageChapter>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val completedQueueAfter: M2CacheStorageChapter? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentScope: M2CacheStorageParamsContentScope? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
)

@Serializable
public data class M2CacheStorageChapter(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
)

/** Wire values of M2CacheStorageParamsReason. */
@Serializable
public enum class M2CacheStorageParamsReason(public val wireValue: String) {
    @SerialName("clear") CLEAR("clear"),
    @SerialName("expiry") EXPIRY("expiry"),
    @SerialName("capacity") CAPACITY("capacity"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M2CacheStorageParamsReason> =
            values().associateBy(M2CacheStorageParamsReason::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M2CacheStorageParamsReason? = BY_WIRE[value]
    }
}

@Serializable
public data class M2CacheStorageImageChapter(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val contentBytes: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val cachedAtSeconds: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val fileTokens: List<String>? = null,
)
