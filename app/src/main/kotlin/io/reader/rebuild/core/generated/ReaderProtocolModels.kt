// GENERATED FILE — DO NOT EDIT.
// Generator: scripts/generate-protocol-bindings.mjs
// Inputs and SHA-256 fingerprints:
//   protocol/reader-command.schema.json  c20114fc57fd7124f08211fe83a4e749d65bebae106fc6ab5c472bdfa8630f95
//   protocol/reader-event.schema.json  16e282f668fad668a2dcbea3dd2246af109ebef6241115bbecbc73dbdaa384db
//   protocol/reader-runtime-config.schema.json  7f80c3a548f71ab2b5d4415af83579f03c725cb0bec0fc72a1e7dc6e91368afa
//   protocol/reader-m2-bindings.schema.json  ad799ac3aa564af6cb837b58203882b9ca948fc3b44282487dd1e9098a34fa16
//   protocol/reader-m2-host.schema.json  f74615cd4fa59a1d5b284f36cc958fa05c55432e9d9d773a1540c2114de4ea98
//   protocol/reader-m2-sources.schema.json  9c18d4b3f6f9d69fa1bfbc2652afca6d247b1f4660dce8a9afc766d041786e60
//   protocol/reader-m2-source-receipts.schema.json  ec7eb3696e653992272bd7cbf8117fa525704a73ec384e2183dbec716aa786cc
//   protocol/reader-m2-search.schema.json  64f69b9b22522f5af679db85e0510f7779cffcfddbd294b7c52408bde5accd81
//   protocol/reader-m2-download.schema.json  ad1dcd655280eff33ad53c099fa5a8d4a670e76306f0472243465408cf108554
//   protocol/reader-m2-reading.schema.json  fbb56ca5ca79008b89175303053b185366a23aa0f25cd58b4c8f9374418b554d
//   protocol/reader-m3-bindings.schema.json  57bab07360efa8c8d4b8034ac250d50e3da30058256c7c83d6c926a270ee5bc0
//   protocol/reader-m3-manga.schema.json  6b4f2724126b1beddd69192908ee690aca37f2b9775d2297c98fcabb49d115a7
//   protocol/reader-m3-speech.schema.json  2b4f58a59c1329782fa90bd271217d2187a292171577cc9cb89cac1dbc54fed4
//   protocol/reader-m3-reading-entry.schema.json  cb9f04605baf3975d109703c32da3e955aed6957d0f481757645be7a1691641e
//   protocol/reader-m4-bindings.schema.json  6b1d48f92685348c3e27deb3178671af10ff3a8aa3d4e7fbe9c6ffc834971137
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

/** Every command method declared by reader-command.schema.json (257). */
@Serializable
public enum class ReaderCommandMethod(public val wireValue: String) {
    @SerialName("book-highlight.create") BOOK_HIGHLIGHT_CREATE("book-highlight.create"),
    @SerialName("book-highlight.update") BOOK_HIGHLIGHT_UPDATE("book-highlight.update"),
    @SerialName("book.chapterReview") BOOK_CHAPTER_REVIEW("book.chapterReview"),
    @SerialName("book.detail") BOOK_DETAIL("book.detail"),
    @SerialName("book.search") BOOK_SEARCH("book.search"),
    @SerialName("book.toc") BOOK_TOC("book.toc"),
    @SerialName("bookmark.create") BOOKMARK_CREATE("bookmark.create"),
    @SerialName("bookmark.delete") BOOKMARK_DELETE("bookmark.delete"),
    @SerialName("bookmark.list") BOOKMARK_LIST("bookmark.list"),
    @SerialName("bookmark.operation.query") BOOKMARK_OPERATION_QUERY("bookmark.operation.query"),
    @SerialName("bookmark.operation.settle") BOOKMARK_OPERATION_SETTLE("bookmark.operation.settle"),
    @SerialName("bookmark.update") BOOKMARK_UPDATE("bookmark.update"),
    @SerialName("bookshelf.add") BOOKSHELF_ADD("bookshelf.add"),
    @SerialName("bookshelf.book.update") BOOKSHELF_BOOK_UPDATE("bookshelf.book.update"),
    @SerialName("bookshelf.get") BOOKSHELF_GET("bookshelf.get"),
    @SerialName("bookshelf.group.assign") BOOKSHELF_GROUP_ASSIGN("bookshelf.group.assign"),
    @SerialName("bookshelf.list") BOOKSHELF_LIST("bookshelf.list"),
    @SerialName("bookshelf.management.mutation.apply") BOOKSHELF_MANAGEMENT_MUTATION_APPLY("bookshelf.management.mutation.apply"),
    @SerialName("bookshelf.management.mutation.query") BOOKSHELF_MANAGEMENT_MUTATION_QUERY("bookshelf.management.mutation.query"),
    @SerialName("bookshelf.remove") BOOKSHELF_REMOVE("bookshelf.remove"),
    @SerialName("bookshelf.removeBatch") BOOKSHELF_REMOVE_BATCH("bookshelf.removeBatch"),
    @SerialName("cache.book.prefetch") CACHE_BOOK_PREFETCH("cache.book.prefetch"),
    @SerialName("cache.book.status") CACHE_BOOK_STATUS("cache.book.status"),
    @SerialName("cache.chapter.materialization.report") CACHE_CHAPTER_MATERIALIZATION_REPORT("cache.chapter.materialization.report"),
    @SerialName("cache.clear") CACHE_CLEAR("cache.clear"),
    @SerialName("cache.clear.operation.query") CACHE_CLEAR_OPERATION_QUERY("cache.clear.operation.query"),
    @SerialName("cache.clear.operation.settle") CACHE_CLEAR_OPERATION_SETTLE("cache.clear.operation.settle"),
    @SerialName("cache.download.cancel") CACHE_DOWNLOAD_CANCEL("cache.download.cancel"),
    @SerialName("cache.download.operation.query") CACHE_DOWNLOAD_OPERATION_QUERY("cache.download.operation.query"),
    @SerialName("cache.download.operation.settle") CACHE_DOWNLOAD_OPERATION_SETTLE("cache.download.operation.settle"),
    @SerialName("cache.download.pause") CACHE_DOWNLOAD_PAUSE("cache.download.pause"),
    @SerialName("cache.download.resume") CACHE_DOWNLOAD_RESUME("cache.download.resume"),
    @SerialName("cache.storage.cleanup") CACHE_STORAGE_CLEANUP("cache.storage.cleanup"),
    @SerialName("cache.storage.summary") CACHE_STORAGE_SUMMARY("cache.storage.summary"),
    @SerialName("change.bookSource") CHANGE_BOOK_SOURCE("change.bookSource"),
    @SerialName("change.cover") CHANGE_COVER("change.cover"),
    @SerialName("chapter.content") CHAPTER_CONTENT("chapter.content"),
    @SerialName("content-edit.delete") CONTENT_EDIT_DELETE("content-edit.delete"),
    @SerialName("content-edit.get") CONTENT_EDIT_GET("content-edit.get"),
    @SerialName("content-edit.list") CONTENT_EDIT_LIST("content-edit.list"),
    @SerialName("content-edit.put") CONTENT_EDIT_PUT("content-edit.put"),
    @SerialName("core.info") CORE_INFO("core.info"),
    @SerialName("dict-rule.delete") DICT_RULE_DELETE("dict-rule.delete"),
    @SerialName("dict-rule.list") DICT_RULE_LIST("dict-rule.list"),
    @SerialName("dict-rule.put") DICT_RULE_PUT("dict-rule.put"),
    @SerialName("dict-rule.query") DICT_RULE_QUERY("dict-rule.query"),
    @SerialName("host.complete") HOST_COMPLETE("host.complete"),
    @SerialName("host.error") HOST_ERROR("host.error"),
    @SerialName("http-tts.build-request") HTTP_TTS_BUILD_REQUEST("http-tts.build-request"),
    @SerialName("http-tts.delete") HTTP_TTS_DELETE("http-tts.delete"),
    @SerialName("http-tts.get") HTTP_TTS_GET("http-tts.get"),
    @SerialName("http-tts.import") HTTP_TTS_IMPORT("http-tts.import"),
    @SerialName("http-tts.list") HTTP_TTS_LIST("http-tts.list"),
    @SerialName("http-tts.put") HTTP_TTS_PUT("http-tts.put"),
    @SerialName("import.finalize") IMPORT_FINALIZE("import.finalize"),
    @SerialName("import.parse") IMPORT_PARSE("import.parse"),
    @SerialName("import.persist") IMPORT_PERSIST("import.persist"),
    @SerialName("import.rollback") IMPORT_ROLLBACK("import.rollback"),
    @SerialName("library.package.inspect") LIBRARY_PACKAGE_INSPECT("library.package.inspect"),
    @SerialName("library.package.restore.apply") LIBRARY_PACKAGE_RESTORE_APPLY("library.package.restore.apply"),
    @SerialName("library.package.restore.status") LIBRARY_PACKAGE_RESTORE_STATUS("library.package.restore.status"),
    @SerialName("library.resource.restore.persist") LIBRARY_RESOURCE_RESTORE_PERSIST("library.resource.restore.persist"),
    @SerialName("library.resource.restore.status") LIBRARY_RESOURCE_RESTORE_STATUS("library.resource.restore.status"),
    @SerialName("local.book.positionArchive.list") LOCAL_BOOK_POSITION_ARCHIVE_LIST("local.book.positionArchive.list"),
    @SerialName("local_book.catalog") LOCAL_BOOK_CATALOG("local_book.catalog"),
    @SerialName("local_book.chapter.content") LOCAL_BOOK_CHAPTER_CONTENT("local_book.chapter.content"),
    @SerialName("local_book.chapter.presentation.v1") LOCAL_BOOK_CHAPTER_PRESENTATION_V1("local_book.chapter.presentation.v1"),
    @SerialName("local_book.content.metrics") LOCAL_BOOK_CONTENT_METRICS("local_book.content.metrics"),
    @SerialName("local_book.import") LOCAL_BOOK_IMPORT("local_book.import"),
    @SerialName("local_book.navigation.backfill.v1") LOCAL_BOOK_NAVIGATION_BACKFILL_V1("local_book.navigation.backfill.v1"),
    @SerialName("local_book.parse") LOCAL_BOOK_PARSE("local_book.parse"),
    @SerialName("local_book.presentation.kind.v1") LOCAL_BOOK_PRESENTATION_KIND_V1("local_book.presentation.kind.v1"),
    @SerialName("local_book.toc") LOCAL_BOOK_TOC("local_book.toc"),
    @SerialName("manga.cache.classify") MANGA_CACHE_CLASSIFY("manga.cache.classify"),
    @SerialName("manga.cache.classifyBatch") MANGA_CACHE_CLASSIFY_BATCH("manga.cache.classifyBatch"),
    @SerialName("manga.cache.evict") MANGA_CACHE_EVICT("manga.cache.evict"),
    @SerialName("manga.cache.eviction.claim") MANGA_CACHE_EVICTION_CLAIM("manga.cache.eviction.claim"),
    @SerialName("manga.cache.eviction.complete") MANGA_CACHE_EVICTION_COMPLETE("manga.cache.eviction.complete"),
    @SerialName("manga.cache.eviction.pending") MANGA_CACHE_EVICTION_PENDING("manga.cache.eviction.pending"),
    @SerialName("manga.cache.materialization.abort") MANGA_CACHE_MATERIALIZATION_ABORT("manga.cache.materialization.abort"),
    @SerialName("manga.cache.materialization.complete") MANGA_CACHE_MATERIALIZATION_COMPLETE("manga.cache.materialization.complete"),
    @SerialName("manga.cache.materialization.prepare") MANGA_CACHE_MATERIALIZATION_PREPARE("manga.cache.materialization.prepare"),
    @SerialName("manga.cache.recordRead") MANGA_CACHE_RECORD_READ("manga.cache.recordRead"),
    @SerialName("manga.chapter.get") MANGA_CHAPTER_GET("manga.chapter.get"),
    @SerialName("manga.entry.get") MANGA_ENTRY_GET("manga.entry.get"),
    @SerialName("manga.pages.extract") MANGA_PAGES_EXTRACT("manga.pages.extract"),
    @SerialName("manga.pages.window") MANGA_PAGES_WINDOW("manga.pages.window"),
    @SerialName("manga.resource.inspect") MANGA_RESOURCE_INSPECT("manga.resource.inspect"),
    @SerialName("manga.resource.prepare") MANGA_RESOURCE_PREPARE("manga.resource.prepare"),
    @SerialName("manga.retention.get") MANGA_RETENTION_GET("manga.retention.get"),
    @SerialName("manga.retention.list") MANGA_RETENTION_LIST("manga.retention.list"),
    @SerialName("manga.retention.set") MANGA_RETENTION_SET("manga.retention.set"),
    @SerialName("manga.session.protect") MANGA_SESSION_PROTECT("manga.session.protect"),
    @SerialName("manga.session.release") MANGA_SESSION_RELEASE("manga.session.release"),
    @SerialName("manga.session.replace") MANGA_SESSION_REPLACE("manga.session.replace"),
    @SerialName("manga.session.runtime") MANGA_SESSION_RUNTIME("manga.session.runtime"),
    @SerialName("manga.sourceSwitch.commit") MANGA_SOURCE_SWITCH_COMMIT("manga.sourceSwitch.commit"),
    @SerialName("manga.sourceSwitch.commit.v2") MANGA_SOURCE_SWITCH_COMMIT_V2("manga.sourceSwitch.commit.v2"),
    @SerialName("manga.sourceSwitch.operation.query.v1") MANGA_SOURCE_SWITCH_OPERATION_QUERY_V1("manga.sourceSwitch.operation.query.v1"),
    @SerialName("read-record.accumulate") READ_RECORD_ACCUMULATE("read-record.accumulate"),
    @SerialName("read-record.accumulate-receipt") READ_RECORD_ACCUMULATE_RECEIPT("read-record.accumulate-receipt"),
    @SerialName("read-record.clear") READ_RECORD_CLEAR("read-record.clear"),
    @SerialName("read-record.create") READ_RECORD_CREATE("read-record.create"),
    @SerialName("read-record.delete") READ_RECORD_DELETE("read-record.delete"),
    @SerialName("read-record.deleteByBook") READ_RECORD_DELETE_BY_BOOK("read-record.deleteByBook"),
    @SerialName("read-record.list") READ_RECORD_LIST("read-record.list"),
    @SerialName("read-record.summary") READ_RECORD_SUMMARY("read-record.summary"),
    @SerialName("read-record.update") READ_RECORD_UPDATE("read-record.update"),
    @SerialName("reader.chinese-conversion.get") READER_CHINESE_CONVERSION_GET("reader.chinese-conversion.get"),
    @SerialName("reader.chinese-conversion.put") READER_CHINESE_CONVERSION_PUT("reader.chinese-conversion.put"),
    @SerialName("reader.location.resolve") READER_LOCATION_RESOLVE("reader.location.resolve"),
    @SerialName("reading.catalog.page") READING_CATALOG_PAGE("reading.catalog.page"),
    @SerialName("reading.directory.rules.apply.v2") READING_DIRECTORY_RULES_APPLY_V2("reading.directory.rules.apply.v2"),
    @SerialName("reading.directory.rules.get.v2") READING_DIRECTORY_RULES_GET_V2("reading.directory.rules.get.v2"),
    @SerialName("reading.directory.rules.prepare.v2") READING_DIRECTORY_RULES_PREPARE_V2("reading.directory.rules.prepare.v2"),
    @SerialName("reading.directory.rules.preview.v2") READING_DIRECTORY_RULES_PREVIEW_V2("reading.directory.rules.preview.v2"),
    @SerialName("reading.directory.target.resolve.v2") READING_DIRECTORY_TARGET_RESOLVE_V2("reading.directory.target.resolve.v2"),
    @SerialName("reading.directory.view.open.v1") READING_DIRECTORY_VIEW_OPEN_V1("reading.directory.view.open.v1"),
    @SerialName("reading.directory.view.open.v2") READING_DIRECTORY_VIEW_OPEN_V2("reading.directory.view.open.v2"),
    @SerialName("reading.directory.view.page.v1") READING_DIRECTORY_VIEW_PAGE_V1("reading.directory.view.page.v1"),
    @SerialName("reading.directory.view.page.v2") READING_DIRECTORY_VIEW_PAGE_V2("reading.directory.view.page.v2"),
    @SerialName("reading.directory.view.target.resolve.v1") READING_DIRECTORY_VIEW_TARGET_RESOLVE_V1("reading.directory.view.target.resolve.v1"),
    @SerialName("reading.document.window") READING_DOCUMENT_WINDOW("reading.document.window"),
    @SerialName("reading.entry.prepare") READING_ENTRY_PREPARE("reading.entry.prepare"),
    @SerialName("reading.entry.snapshot") READING_ENTRY_SNAPSHOT("reading.entry.snapshot"),
    @SerialName("reading.preparation") READING_PREPARATION("reading.preparation"),
    @SerialName("reading.processing-settings.get") READING_PROCESSING_SETTINGS_GET("reading.processing-settings.get"),
    @SerialName("reading.processing-settings.put") READING_PROCESSING_SETTINGS_PUT("reading.processing-settings.put"),
    @SerialName("reading.progress.get") READING_PROGRESS_GET("reading.progress.get"),
    @SerialName("reading.progress.update") READING_PROGRESS_UPDATE("reading.progress.update"),
    @SerialName("replace-rule.create") REPLACE_RULE_CREATE("replace-rule.create"),
    @SerialName("replace-rule.delete") REPLACE_RULE_DELETE("replace-rule.delete"),
    @SerialName("replace-rule.list") REPLACE_RULE_LIST("replace-rule.list"),
    @SerialName("replace-rule.update") REPLACE_RULE_UPDATE("replace-rule.update"),
    @SerialName("replace.apply") REPLACE_APPLY("replace.apply"),
    @SerialName("replace.persist") REPLACE_PERSIST("replace.persist"),
    @SerialName("replace.preview") REPLACE_PREVIEW("replace.preview"),
    @SerialName("replace.undo") REPLACE_UNDO("replace.undo"),
    @SerialName("replace.validate") REPLACE_VALIDATE("replace.validate"),
    @SerialName("rss-source.export") RSS_SOURCE_EXPORT("rss-source.export"),
    @SerialName("rss-source.import") RSS_SOURCE_IMPORT("rss-source.import"),
    @SerialName("rss-source.list") RSS_SOURCE_LIST("rss-source.list"),
    @SerialName("rss-source.put") RSS_SOURCE_PUT("rss-source.put"),
    @SerialName("rss.favorite.list") RSS_FAVORITE_LIST("rss.favorite.list"),
    @SerialName("rss.item.read") RSS_ITEM_READ("rss.item.read"),
    @SerialName("rss.list") RSS_LIST("rss.list"),
    @SerialName("rss.parse") RSS_PARSE("rss.parse"),
    @SerialName("rss.refresh") RSS_REFRESH("rss.refresh"),
    @SerialName("rss.subscription.add") RSS_SUBSCRIPTION_ADD("rss.subscription.add"),
    @SerialName("rss.subscription.create") RSS_SUBSCRIPTION_CREATE("rss.subscription.create"),
    @SerialName("rss.subscription.delete") RSS_SUBSCRIPTION_DELETE("rss.subscription.delete"),
    @SerialName("rss.subscription.items") RSS_SUBSCRIPTION_ITEMS("rss.subscription.items"),
    @SerialName("rss.subscription.list") RSS_SUBSCRIPTION_LIST("rss.subscription.list"),
    @SerialName("rss.subscription.refresh") RSS_SUBSCRIPTION_REFRESH("rss.subscription.refresh"),
    @SerialName("rss.subscription.update") RSS_SUBSCRIPTION_UPDATE("rss.subscription.update"),
    @SerialName("rule-bundle.export") RULE_BUNDLE_EXPORT("rule-bundle.export"),
    @SerialName("rule-bundle.import") RULE_BUNDLE_IMPORT("rule-bundle.import"),
    @SerialName("rule-sub.delete") RULE_SUB_DELETE("rule-sub.delete"),
    @SerialName("rule-sub.get") RULE_SUB_GET("rule-sub.get"),
    @SerialName("rule-sub.list") RULE_SUB_LIST("rule-sub.list"),
    @SerialName("rule-sub.put") RULE_SUB_PUT("rule-sub.put"),
    @SerialName("rule-sub.update.preview.v1") RULE_SUB_UPDATE_PREVIEW_V1("rule-sub.update.preview.v1"),
    @SerialName("rules.mutation.apply") RULES_MUTATION_APPLY("rules.mutation.apply"),
    @SerialName("rules.mutation.query") RULES_MUTATION_QUERY("rules.mutation.query"),
    @SerialName("runtime.cancel") RUNTIME_CANCEL("runtime.cancel"),
    @SerialName("runtime.hostSmoke") RUNTIME_HOST_SMOKE("runtime.hostSmoke"),
    @SerialName("runtime.ping") RUNTIME_PING("runtime.ping"),
    @SerialName("runtime.setHostCapabilities") RUNTIME_SET_HOST_CAPABILITIES("runtime.setHostCapabilities"),
    @SerialName("runtime.shutdown") RUNTIME_SHUTDOWN("runtime.shutdown"),
    @SerialName("runtime.status") RUNTIME_STATUS("runtime.status"),
    @SerialName("runtime.storage.apply") RUNTIME_STORAGE_APPLY("runtime.storage.apply"),
    @SerialName("runtime.storage.backup.create") RUNTIME_STORAGE_BACKUP_CREATE("runtime.storage.backup.create"),
    @SerialName("runtime.storage.backup.restore") RUNTIME_STORAGE_BACKUP_RESTORE("runtime.storage.backup.restore"),
    @SerialName("runtime.storage.export") RUNTIME_STORAGE_EXPORT("runtime.storage.export"),
    @SerialName("runtime.storage.flush") RUNTIME_STORAGE_FLUSH("runtime.storage.flush"),
    @SerialName("runtime.storage.restore") RUNTIME_STORAGE_RESTORE("runtime.storage.restore"),
    @SerialName("search-book.batch.get") SEARCH_BOOK_BATCH_GET("search-book.batch.get"),
    @SerialName("search-book.delete") SEARCH_BOOK_DELETE("search-book.delete"),
    @SerialName("search-book.get") SEARCH_BOOK_GET("search-book.get"),
    @SerialName("search-book.list") SEARCH_BOOK_LIST("search-book.list"),
    @SerialName("search-book.put") SEARCH_BOOK_PUT("search-book.put"),
    @SerialName("search-book.related") SEARCH_BOOK_RELATED("search-book.related"),
    @SerialName("search-keyword.delete") SEARCH_KEYWORD_DELETE("search-keyword.delete"),
    @SerialName("search-keyword.get") SEARCH_KEYWORD_GET("search-keyword.get"),
    @SerialName("search-keyword.list") SEARCH_KEYWORD_LIST("search-keyword.list"),
    @SerialName("search-keyword.put") SEARCH_KEYWORD_PUT("search-keyword.put"),
    @SerialName("search.content") SEARCH_CONTENT("search.content"),
    @SerialName("search.cover") SEARCH_COVER("search.cover"),
    @SerialName("search.history.add") SEARCH_HISTORY_ADD("search.history.add"),
    @SerialName("search.history.clear") SEARCH_HISTORY_CLEAR("search.history.clear"),
    @SerialName("search.history.list") SEARCH_HISTORY_LIST("search.history.list"),
    @SerialName("source.check") SOURCE_CHECK("source.check"),
    @SerialName("source.check.ephemeral.run") SOURCE_CHECK_EPHEMERAL_RUN("source.check.ephemeral.run"),
    @SerialName("source.check.report.clear") SOURCE_CHECK_REPORT_CLEAR("source.check.report.clear"),
    @SerialName("source.check.run") SOURCE_CHECK_RUN("source.check.run"),
    @SerialName("source.debug") SOURCE_DEBUG("source.debug"),
    @SerialName("source.delete") SOURCE_DELETE("source.delete"),
    @SerialName("source.explore") SOURCE_EXPLORE("source.explore"),
    @SerialName("source.exploreKinds") SOURCE_EXPLORE_KINDS("source.exploreKinds"),
    @SerialName("source.export") SOURCE_EXPORT("source.export"),
    @SerialName("source.group.catalog") SOURCE_GROUP_CATALOG("source.group.catalog"),
    @SerialName("source.imageRequest") SOURCE_IMAGE_REQUEST("source.imageRequest"),
    @SerialName("source.import") SOURCE_IMPORT("source.import"),
    @SerialName("source.list") SOURCE_LIST("source.list"),
    @SerialName("source.login.inspect") SOURCE_LOGIN_INSPECT("source.login.inspect"),
    @SerialName("source.login.submit") SOURCE_LOGIN_SUBMIT("source.login.submit"),
    @SerialName("source.supply") SOURCE_SUPPLY("source.supply"),
    @SerialName("source.switch.commit") SOURCE_SWITCH_COMMIT("source.switch.commit"),
    @SerialName("source.switch.finalize") SOURCE_SWITCH_FINALIZE("source.switch.finalize"),
    @SerialName("source.switch.pending.list") SOURCE_SWITCH_PENDING_LIST("source.switch.pending.list"),
    @SerialName("source.switch.recover") SOURCE_SWITCH_RECOVER("source.switch.recover"),
    @SerialName("source.switch.rollback") SOURCE_SWITCH_ROLLBACK("source.switch.rollback"),
    @SerialName("source.switch.transaction.query") SOURCE_SWITCH_TRANSACTION_QUERY("source.switch.transaction.query"),
    @SerialName("source.update") SOURCE_UPDATE("source.update"),
    @SerialName("sync.backup") SYNC_BACKUP("sync.backup"),
    @SerialName("sync.backup.auto.decision") SYNC_BACKUP_AUTO_DECISION("sync.backup.auto.decision"),
    @SerialName("sync.backup.content.plan") SYNC_BACKUP_CONTENT_PLAN("sync.backup.content.plan"),
    @SerialName("sync.backup.restore.scope.plan") SYNC_BACKUP_RESTORE_SCOPE_PLAN("sync.backup.restore.scope.plan"),
    @SerialName("sync.backup.retention") SYNC_BACKUP_RETENTION("sync.backup.retention"),
    @SerialName("sync.conflict.resolve") SYNC_CONFLICT_RESOLVE("sync.conflict.resolve"),
    @SerialName("sync.merge") SYNC_MERGE("sync.merge"),
    @SerialName("sync.webdav.backup.receipt.query") SYNC_WEBDAV_BACKUP_RECEIPT_QUERY("sync.webdav.backup.receipt.query"),
    @SerialName("sync.webdav.backup.retention.skip") SYNC_WEBDAV_BACKUP_RETENTION_SKIP("sync.webdav.backup.retention.skip"),
    @SerialName("sync.webdav.directory.list.plan") SYNC_WEBDAV_DIRECTORY_LIST_PLAN("sync.webdav.directory.list.plan"),
    @SerialName("sync.webdav.multistatus.parse") SYNC_WEBDAV_MULTISTATUS_PARSE("sync.webdav.multistatus.parse"),
    @SerialName("sync.webdav.plan") SYNC_WEBDAV_PLAN("sync.webdav.plan"),
    @SerialName("sync.webdav.progress.merge") SYNC_WEBDAV_PROGRESS_MERGE("sync.webdav.progress.merge"),
    @SerialName("sync.webdav.progress.push.plan") SYNC_WEBDAV_PROGRESS_PUSH_PLAN("sync.webdav.progress.push.plan"),
    @SerialName("sync.webdav.remote-book.local-import.plan") SYNC_WEBDAV_REMOTE_BOOK_LOCAL_IMPORT_PLAN("sync.webdav.remote-book.local-import.plan"),
    @SerialName("sync.webdav.remote-book.plan") SYNC_WEBDAV_REMOTE_BOOK_PLAN("sync.webdav.remote-book.plan"),
    @SerialName("sync.webdav.remote-book.result") SYNC_WEBDAV_REMOTE_BOOK_RESULT("sync.webdav.remote-book.result"),
    @SerialName("sync.webdav.transaction.abort") SYNC_WEBDAV_TRANSACTION_ABORT("sync.webdav.transaction.abort"),
    @SerialName("sync.webdav.transaction.advance") SYNC_WEBDAV_TRANSACTION_ADVANCE("sync.webdav.transaction.advance"),
    @SerialName("sync.webdav.transaction.commit") SYNC_WEBDAV_TRANSACTION_COMMIT("sync.webdav.transaction.commit"),
    @SerialName("sync.webdav.transaction.resolve") SYNC_WEBDAV_TRANSACTION_RESOLVE("sync.webdav.transaction.resolve"),
    @SerialName("sync.webdav.transaction.start") SYNC_WEBDAV_TRANSACTION_START("sync.webdav.transaction.start"),
    @SerialName("tts.chapter.plan") TTS_CHAPTER_PLAN("tts.chapter.plan"),
    @SerialName("tts.config.get") TTS_CONFIG_GET("tts.config.get"),
    @SerialName("tts.config.put") TTS_CONFIG_PUT("tts.config.put"),
    @SerialName("tts.queue.next") TTS_QUEUE_NEXT("tts.queue.next"),
    @SerialName("tts.queue.pause") TTS_QUEUE_PAUSE("tts.queue.pause"),
    @SerialName("tts.queue.play") TTS_QUEUE_PLAY("tts.queue.play"),
    @SerialName("tts.queue.prev") TTS_QUEUE_PREV("tts.queue.prev"),
    @SerialName("tts.queue.report-callback") TTS_QUEUE_REPORT_CALLBACK("tts.queue.report-callback"),
    @SerialName("tts.queue.report-status") TTS_QUEUE_REPORT_STATUS("tts.queue.report-status"),
    @SerialName("tts.queue.resume") TTS_QUEUE_RESUME("tts.queue.resume"),
    @SerialName("tts.queue.seek") TTS_QUEUE_SEEK("tts.queue.seek"),
    @SerialName("tts.queue.set-rate") TTS_QUEUE_SET_RATE("tts.queue.set-rate"),
    @SerialName("tts.queue.skip") TTS_QUEUE_SKIP("tts.queue.skip"),
    @SerialName("tts.queue.status") TTS_QUEUE_STATUS("tts.queue.status"),
    @SerialName("tts.queue.stop") TTS_QUEUE_STOP("tts.queue.stop"),
    @SerialName("tts.slice") TTS_SLICE("tts.slice"),
    @SerialName("txt-toc-rule.create") TXT_TOC_RULE_CREATE("txt-toc-rule.create"),
    @SerialName("txt-toc-rule.delete") TXT_TOC_RULE_DELETE("txt-toc-rule.delete"),
    @SerialName("txt-toc-rule.list") TXT_TOC_RULE_LIST("txt-toc-rule.list"),
    @SerialName("txt-toc-rule.preview") TXT_TOC_RULE_PREVIEW("txt-toc-rule.preview"),
    @SerialName("txt-toc-rule.update") TXT_TOC_RULE_UPDATE("txt-toc-rule.update"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ReaderCommandMethod> =
            values().associateBy(ReaderCommandMethod::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ReaderCommandMethod? = BY_WIRE[value]
    }
}

/** Host capabilities declared by reader-command.schema.json (19). */
@Serializable
public enum class ReaderHostCapability(public val wireValue: String) {
    @SerialName("browser.interactive") BROWSER_INTERACTIVE("browser.interactive"),
    @SerialName("cache.get") CACHE_GET("cache.get"),
    @SerialName("cache.put") CACHE_PUT("cache.put"),
    @SerialName("captcha.verify") CAPTCHA_VERIFY("captcha.verify"),
    @SerialName("cookie.get") COOKIE_GET("cookie.get"),
    @SerialName("cookie.set") COOKIE_SET("cookie.set"),
    @SerialName("file.read") FILE_READ("file.read"),
    @SerialName("file.write") FILE_WRITE("file.write"),
    @SerialName("host.smoke.echo") HOST_SMOKE_ECHO("host.smoke.echo"),
    @SerialName("http.execute") HTTP_EXECUTE("http.execute"),
    @SerialName("log.emit") LOG_EMIT("log.emit"),
    @SerialName("manga.resource.transfer") MANGA_RESOURCE_TRANSFER("manga.resource.transfer"),
    @SerialName("media.download") MEDIA_DOWNLOAD("media.download"),
    @SerialName("persistence.get") PERSISTENCE_GET("persistence.get"),
    @SerialName("persistence.put") PERSISTENCE_PUT("persistence.put"),
    @SerialName("source.action") SOURCE_ACTION("source.action"),
    @SerialName("system.info") SYSTEM_INFO("system.info"),
    @SerialName("time.now") TIME_NOW("time.now"),
    @SerialName("webview.evaluateJavaScript") WEBVIEW_EVALUATE_JAVA_SCRIPT("webview.evaluateJavaScript"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ReaderHostCapability> =
            values().associateBy(ReaderHostCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ReaderHostCapability? = BY_WIRE[value]
    }
}

/** ErrorCode vocabulary from reader-event.schema.json (11). */
@Serializable
public enum class ReaderErrorCode(public val wireValue: String) {
    @SerialName("BOOK_ALREADY_ON_SHELF") BOOK_ALREADY_ON_SHELF("BOOK_ALREADY_ON_SHELF"),
    @SerialName("BUSY") BUSY("BUSY"),
    @SerialName("CANCELLED") CANCELLED("CANCELLED"),
    @SerialName("INTERNAL") INTERNAL("INTERNAL"),
    @SerialName("INVALID_MESSAGE") INVALID_MESSAGE("INVALID_MESSAGE"),
    @SerialName("INVALID_PARAMS") INVALID_PARAMS("INVALID_PARAMS"),
    @SerialName("INVALID_PROTOCOL_VERSION") INVALID_PROTOCOL_VERSION("INVALID_PROTOCOL_VERSION"),
    @SerialName("RESOURCE_EXHAUSTED") RESOURCE_EXHAUSTED("RESOURCE_EXHAUSTED"),
    @SerialName("TIMEOUT") TIMEOUT("TIMEOUT"),
    @SerialName("TRANSACTION_PENDING") TRANSACTION_PENDING("TRANSACTION_PENDING"),
    @SerialName("UNKNOWN_METHOD") UNKNOWN_METHOD("UNKNOWN_METHOD"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ReaderErrorCode> =
            values().associateBy(ReaderErrorCode::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ReaderErrorCode? = BY_WIRE[value]
    }
}

/** Advertised feature-gate names (x-reader-core-v1-capabilities).
 * These are capability gates, not 1:1 method names; keep them as raw wire strings. */
public object ReaderAdvertisedCapabilities {
    public val names: List<String> = listOf(
        "core.info",
        "runtime.ping",
        "runtime.hostSmoke",
        "runtime.cancel",
        "runtime.status",
        "runtime.storage.restore",
        "runtime.storage.flush",
        "runtime.storage.export",
        "runtime.storage.apply",
        "runtime.shutdown",
        "runtime.setHostCapabilities",
        "host.complete",
        "host.error",
        "manga.chapter.v1",
        "manga.resource.prepare.v1",
        "manga.offline.v1",
        "manga.entry.v1",
        "manga.sourceSwitch.receipt.v1",
        "host.bus.v1",
        "http.execute",
        "runtime.config.v1",
        "remote.reading.v1",
        "rss.v1",
        "sync.v1",
        "local_book.v1",
        "bookshelf.v1",
        "search.content.cursor.v1",
        "chapter.content.cacheOnly.v1",
        "reading.document.window.v1",
        "reading.progress.compareAndSet.v1",
        "reading.progress.sourceFinalizeReceipt.v1",
        "reading.catalog.page.v1",
        "reading.directory.view.v1",
        "reading.directory.view.v2",
        "local_book.navigation.v1",
        "bookshelf.pageProjection.v1",
        "bookshelf.anchorPage.v1",
        "bookshelf.contentKindFilter.v1",
        "reading.preparation.v1",
        "reading.entry.prepare.v1",
        "reading.entry.localImageStyle.v1",
        "reading.entry.snapshot.v1",
        "reading.entry.firstFrame.v1",
        "reading.entry.snapshot.window.v1",
        "source.supply.v1",
        "source.list.byId.v1",
        "source.check.mode.v1",
        "host.http.timeout.v1",
        "source.check.report.v1",
        "source.check.report.v2",
        "rules.mutation.exact.v1",
        "rules.mutation.subscription.v1",
        "rules.mutation.conversion.v1",
        "bookshelf.managementMutation.v1",
        "rules.mutation.source-management.v1",
        "source.group.metadata.v1",
        "rules.mutation.source-groups.v1",
        "bookshelf.removalMutation.v1",
        "rules.mutation.rss-management.v1",
        "rules.mutation.directory-rules.v1",
        "library.metadataRestore.status.v1",
        "library.metadataRestore.apply.v1",
        "library.metadataExport.v1",
        "library.metadataInspect.v1",
        "sync.webdav.restoreSelection.v1",
        "local_book.originalExpectation.v1",
        "library.resourceBundle.v1",
        "library.resourceRestore.v1",
        "runtime.storage.backup.create",
        "runtime.storage.backup.restore",
        "source.check.keyword_override.v1",
        "source.check.ephemeral.v1",
        "source.check.report.clear.v1",
        "source.import.conditional.v1",
        "source.list.summary.v1",
    )
}

/** Method -> result data $ref name, from x-reader-core-v1-result-data-defs. */
public object ReaderResultDataDefs {
    public val defByMethod: Map<String, String> = mapOf(
        "book-highlight.create" to "BookHighlightCreateData",
        "book-highlight.list" to "BookHighlightListData",
        "book-highlight.update" to "BookHighlightUpdateData",
        "bookmark.create" to "BookmarkCreateData",
        "bookmark.delete" to "BookmarkDeleteData",
        "bookmark.list" to "BookmarkListData",
        "bookmark.operation.query" to "BookmarkOperationQueryData",
        "bookmark.operation.settle" to "BookmarkOperationReceipt",
        "bookmark.update" to "BookmarkUpdateData",
        "bookshelf.add" to "BookshelfAddData",
        "bookshelf.book.update" to "BookshelfBookUpdateData",
        "bookshelf.get" to "BookshelfGetData",
        "bookshelf.list" to "BookshelfListData",
        "bookshelf.management.mutation.apply" to "BookshelfManagementReceipt",
        "bookshelf.management.mutation.query" to "BookshelfManagementQueryData",
        "bookshelf.remove" to "BookshelfRemoveData",
        "bookshelf.removeBatch" to "BookshelfRemoveBatchData",
        "cache.book.prefetch" to "CacheBookPrefetchData",
        "cache.book.status" to "CacheBookStatusData",
        "cache.chapter.materialization.report" to "CacheChapterMaterializationReportData",
        "cache.clear" to "CacheClearData",
        "cache.clear.operation.query" to "CacheClearOperationQueryData",
        "cache.clear.operation.settle" to "CacheClearOperationReceipt",
        "cache.download.cancel" to "CacheDownloadTaskResult",
        "cache.download.operation.query" to "DownloadOperationQueryData",
        "cache.download.operation.settle" to "DownloadOperationReceipt",
        "cache.download.pause" to "CacheDownloadTaskResult",
        "cache.download.resume" to "CacheDownloadTaskResult",
        "cache.storage.cleanup" to "CacheStorageData",
        "cache.storage.summary" to "CacheStorageData",
        "chapter.content" to "ChapterContentData",
        "core.info" to "CoreInfoData",
        "library.package.inspect" to "LibraryPackageInspectData",
        "library.package.restore.apply" to "LibraryPackageRestoreApplyData",
        "library.package.restore.status" to "LibraryPackageRestoreStatusData",
        "library.resource.restore.persist" to "LibraryResourceRestoreData",
        "library.resource.restore.status" to "LibraryResourceRestoreData",
        "local.book.positionArchive.list" to "LocalBookPositionArchiveListData",
        "local_book.chapter.content" to "LocalBookChapterContentData",
        "local_book.chapter.presentation.v1" to "LocalBookChapterPresentationData",
        "local_book.content.metrics" to "LocalBookContentMetricsData",
        "local_book.navigation.backfill.v1" to "LocalBookNavigationBackfillData",
        "local_book.presentation.kind.v1" to "LocalBookPresentationKindData",
        "local_book.toc" to "LocalBookTocData",
        "manga.cache.classify" to "MangaCacheClassifyResult",
        "manga.cache.classifyBatch" to "MangaCacheClassifyBatchResult",
        "manga.cache.evict" to "MangaCacheEvictResult",
        "manga.cache.eviction.claim" to "MangaCacheEvictionClaimResult",
        "manga.cache.eviction.complete" to "MangaCacheEvictionCompleteResult",
        "manga.cache.eviction.pending" to "MangaCacheEvictionPendingResult",
        "manga.cache.materialization.abort" to "MangaCacheMaterializationAbortResult",
        "manga.cache.materialization.complete" to "MangaCacheMaterializationCompleteResult",
        "manga.cache.materialization.prepare" to "MangaCacheMaterializationPrepareResult",
        "manga.cache.recordRead" to "MangaCacheRecordReadResult",
        "manga.chapter.get" to "MangaChapterData",
        "manga.entry.get" to "MangaEntryData",
        "manga.pages.window" to "MangaChapterWindow",
        "manga.resource.inspect" to "MangaResourceInspectData",
        "manga.resource.prepare" to "MangaResourcePrepareData",
        "manga.retention.get" to "MangaRetentionSetResult",
        "manga.retention.list" to "MangaRetentionListResult",
        "manga.retention.set" to "MangaRetentionSetResult",
        "manga.session.protect" to "MangaSessionProtectResult",
        "manga.session.release" to "MangaSessionReleaseResult",
        "manga.session.replace" to "MangaSessionReplaceResult",
        "manga.session.runtime" to "MangaSessionRuntimeResult",
        "manga.sourceSwitch.commit" to "MangaSourceSwitchData",
        "manga.sourceSwitch.commit.v2" to "MangaSourceSwitchOperationReceipt",
        "manga.sourceSwitch.operation.query.v1" to "MangaSourceSwitchOperationQueryData",
        "read-record.accumulate" to "ReadRecordAccumulateData",
        "read-record.accumulate-receipt" to "ReadRecordAccumulateReceiptData",
        "read-record.clear" to "ReadRecordClearData",
        "read-record.create" to "ReadRecordCreateData",
        "read-record.delete" to "ReadRecordDeleteData",
        "read-record.deleteByBook" to "ReadRecordDeleteByBookData",
        "read-record.list" to "ReadRecordListData",
        "read-record.summary" to "ReadRecordSummaryData",
        "read-record.update" to "ReadRecordUpdateData",
        "reading.directory.rules.apply.v2" to "DirectoryRulesDataV2",
        "reading.directory.rules.get.v2" to "DirectoryRulesDataV2",
        "reading.directory.rules.prepare.v2" to "DirectoryRulesDataV2",
        "reading.directory.rules.preview.v2" to "DirectoryRulesDataV2",
        "reading.directory.target.resolve.v2" to "DirectoryTargetResolveDataV2",
        "reading.directory.view.open.v1" to "DirectoryViewOpenData",
        "reading.directory.view.open.v2" to "DirectoryViewOpenDataV2",
        "reading.directory.view.page.v1" to "DirectoryViewPageData",
        "reading.directory.view.page.v2" to "DirectoryViewPageDataV2",
        "reading.directory.view.target.resolve.v1" to "DirectoryViewTargetResolveData",
        "reading.progress.get" to "ReadingProgressGetData",
        "reading.progress.update" to "ReadingProgressUpdateData",
        "replace.apply" to "ReplaceApplyData",
        "replace.persist" to "ReplacePersistData",
        "replace.preview" to "ReplacePreviewData",
        "replace.undo" to "ReplaceUndoData",
        "replace.validate" to "ReplaceValidateData",
        "rules.mutation.apply" to "RulesMutationReceipt",
        "rules.mutation.query" to "RulesMutationQueryData",
        "runtime.setHostCapabilities" to "RuntimeSetHostCapabilitiesData",
        "runtime.status" to "RuntimeStatusData",
        "runtime.storage.backup.create" to "RuntimeStorageBackupCreateData",
        "runtime.storage.backup.restore" to "RuntimeStorageBackupRestoreData",
        "search-book.batch.get" to "SearchBookBatchGetData",
        "search-book.related" to "SearchBookRelatedData",
        "search.content" to "SearchContentData",
        "source.check.ephemeral.run" to "SourceCheckResultData",
        "source.check.report.clear" to "SourceCheckReportClearData",
        "source.check.run" to "SourceCheckResultData",
        "source.group.catalog" to "SourceGroupCatalogData",
        "source.login.inspect" to "SourceLoginInspectData",
        "source.login.submit" to "SourceLoginSubmitData",
        "source.switch.commit" to "SourceSwitchCommitData",
        "source.switch.finalize" to "SourceSwitchFinalizeData",
        "source.switch.pending.list" to "SourceSwitchPendingListData",
        "source.switch.recover" to "SourceSwitchRecoverData",
        "source.switch.rollback" to "SourceSwitchRollbackData",
        "source.switch.transaction.query" to "SourceSwitchTransactionQueryData",
        "sync.backup.auto.decision" to "SyncBackupAutoDecisionData",
        "sync.backup.content.plan" to "SyncBackupContentPlanData",
        "sync.backup.restore.scope.plan" to "SyncBackupRestoreScopePlanData",
        "sync.webdav.backup.receipt.query" to "SyncWebDavBackupReceiptData",
        "sync.webdav.backup.retention.skip" to "SyncWebDavBackupReceiptData",
        "sync.webdav.directory.list.plan" to "SyncWebDavDirectoryListPlanData",
        "sync.webdav.multistatus.parse" to "SyncWebDavMultistatusParseData",
        "sync.webdav.progress.merge" to "SyncWebDavProgressMergeData",
        "sync.webdav.progress.push.plan" to "SyncWebDavProgressPushPlanData",
        "sync.webdav.remote-book.local-import.plan" to "SyncWebDavRemoteBookLocalImportPlanData",
        "sync.webdav.remote-book.plan" to "SyncWebDavRemoteBookPlanData",
        "sync.webdav.remote-book.result" to "SyncWebDavRemoteBookResultData",
        "sync.webdav.transaction.abort" to "SyncWebDavTransactionData",
        "sync.webdav.transaction.advance" to "SyncWebDavTransactionData",
        "sync.webdav.transaction.commit" to "SyncWebDavTransactionData",
        "sync.webdav.transaction.resolve" to "SyncWebDavTransactionData",
        "sync.webdav.transaction.start" to "SyncWebDavTransactionData",
    )
}

/** Structured Core error carried by `error` events. */
@Serializable
public data class ReaderCoreError(
    public val code: ReaderErrorCode,
    public val message: String,
    public val retryable: Boolean,
    public val details: JsonObject? = null,
)

/** Command envelope. `params` stays a JsonObject because v1 is method-polymorphic;
 * typed bodies are published below and selected by ReaderCommandMethod. */
@Serializable
public data class ReaderCommandEnvelope(
    public val protocolVersion: Int = 1,
    public val requestId: Long,
    public val method: ReaderCommandMethod,
    public val params: JsonObject? = null,
)

/** Event envelopes from reader-event.schema.json (`oneOf` over 3 shapes). */
@Serializable
public data class ReaderResultEvent(
    public val deliveryId: Long? = null,
    public val protocolVersion: Int,
    public val requestId: Long,
    public val type: String = "result",
    public val data: JsonObject,
)

@Serializable
public data class ReaderErrorEvent(
    public val deliveryId: Long? = null,
    public val protocolVersion: Int,
    public val requestId: Long,
    public val type: String = "error",
    public val error: ReaderCoreError,
)

@Serializable
public data class ReaderHostRequestEvent(
    public val deliveryId: Long? = null,
    public val protocolVersion: Int,
    public val requestId: Long,
    public val type: String = "host.request",
    public val operationId: Long,
    public val capability: ReaderHostCapability,
    public val params: JsonObject,
)

/** Event kinds declared by the schema: result, error, host.request. */
public object ReaderEventKinds {
    public val wires: List<String> = listOf("result", "error", "host.request")
}

/** Storage format selection for a fresh runtime directory. */
@Serializable
public enum class ReaderFreshStorageFormat(public val wireValue: String) {
    @SerialName("library47") LIBRARY47("library47"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ReaderFreshStorageFormat> =
            values().associateBy(ReaderFreshStorageFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ReaderFreshStorageFormat? = BY_WIRE[value]
    }
}

/** Runtime config (reader-runtime-config.schema.json). */
@Serializable
public data class ReaderRuntimeConfig(
    public val dataDirectory: String? = null,
    public val cacheDirectory: String? = null,
    public val storageMigration: ReaderStorageMigration? = null,
    public val freshStorageFormat: ReaderFreshStorageFormat? = null,
)

@Serializable
public data class ReaderStorageMigration(
    public val sourceSchemaVersion: Long,
    public val targetSchemaVersion: Long,
)

// Command params models: 243 definitions.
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

/** Params schema `BookDetailParams` (6 declared properties). */
@Serializable
public data class BookDetailParams(
    public val sourceId: String,
    public val book: JsonElement,
    public val preparationRevision: Long? = null,
    public val detailResponse: String? = null,
    public val detailRequest: JsonElement? = null,
    public val source: JsonElement? = null,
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
    public val bookUrl: JsonElement? = null,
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

/** Params schema `BookSearchParams` (6 declared properties). */
@Serializable
public data class BookSearchParams(
    public val sourceId: String,
    public val searchResponse: String? = null,
    public val searchRequest: JsonElement? = null,
    public val source: JsonElement? = null,
    public val keyword: String? = null,
    public val page: Long? = null,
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

/** Params schema `CacheBookPrefetchParams` (9 declared properties). */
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
)

/** Params schema `CacheBookStatusParams` (2 declared properties). */
@Serializable
public data class CacheBookStatusParams(
    public val sourceId: String,
    public val bookId: String,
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

/** Params schema `CacheStorageParams` (10 declared properties). */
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

/** Params schema `RuntimeStorageBackupRestoreParams` (2 declared properties). */
@Serializable
public data class RuntimeStorageBackupRestoreParams(
    public val backupId: String,
    public val expectedSha256: String,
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

/** Params schema `SourceUpdateParams` (2 declared properties). */
@Serializable
public data class SourceUpdateParams(
    public val sourceId: String,
    public val enabled: Boolean,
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

/** The shared JSON codec for the Reader Core protocol. */
public val ReaderProtocolJson: Json = Json {
    encodeDefaults = false
    ignoreUnknownKeys = true
}

/** An optional property whose explicit null is a business operation. */
@Serializable(with = PatchFieldSerializer::class)
public sealed interface PatchField<out T> {
    public data object Absent : PatchField<Nothing>
    public data object Null : PatchField<Nothing>
    public data class Value<T>(public val value: T) : PatchField<T>
}

public class PatchFieldSerializer<T>(
    private val valueSerializer: KSerializer<T>,
) : KSerializer<PatchField<T>> {
    override val descriptor: SerialDescriptor =
        buildClassSerialDescriptor("com.reader.core.protocol.PatchField", valueSerializer.descriptor)

    override fun deserialize(decoder: Decoder): PatchField<T> {
        val json = decoder as JsonDecoder
        val element = json.decodeJsonElement()
        return if (element == JsonNull) PatchField.Null
        else PatchField.Value(json.json.decodeFromJsonElement(valueSerializer, element))
    }

    override fun serialize(encoder: Encoder, value: PatchField<T>) {
        val json = encoder as JsonEncoder
        val element = when (value) {
            PatchField.Absent -> throw SerializationException("Absent belongs in an omitted property")
            PatchField.Null -> JsonNull
            is PatchField.Value -> json.json.encodeToJsonElement(valueSerializer, value.value)
        }
        json.encodeJsonElement(element)
    }
}

@Serializable
public data class ReaderTypedCommand<Params>(
    public val requestId: Long,
    public val method: ReaderCommandMethod,
    public val params: Params,
    @Required public val protocolVersion: Int = 1,
)

@Serializable
public data class ReaderTypedResult<Data>(
    public val protocolVersion: Int,
    public val requestId: Long,
    public val type: String,
    public val data: Data,
    public val deliveryId: Long? = null,
)

@Serializable
public data class ReaderTypedHostRequest<Params>(
    public val protocolVersion: Int,
    public val requestId: Long,
    public val type: String,
    public val operationId: Long,
    public val capability: ReaderHostCapability,
    public val params: Params,
    public val deliveryId: Long? = null,
)

/** The method identity and codecs retained by the original pending request. */
public class ReaderRPC<Params, Data>(
    public val method: ReaderCommandMethod,
    public val paramsSerializer: KSerializer<Params>,
    public val resultSerializer: KSerializer<Data>,
) {
    public fun encode(requestId: Long, params: Params): String =
        encode(ReaderProtocolJson, requestId, params)

    public fun encode(json: Json, requestId: Long, params: Params): String =
        json.encodeToString(ReaderTypedCommand.serializer(paramsSerializer), ReaderTypedCommand(requestId, method, params))

    public fun decode(bytes: String): ReaderTypedResult<Data> =
        decode(ReaderProtocolJson, bytes)

    public fun decode(json: Json, bytes: String): ReaderTypedResult<Data> =
        json.decodeFromString(ReaderTypedResult.serializer(resultSerializer), bytes)
}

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
    public val bodyVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val processingVersion: String? = null,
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

@Serializable
public data class M2HostWebViewDocumentUrl(
    @Required
    public val kind: M2HostWebViewDocumentUrlKind = M2HostWebViewDocumentUrlKind.URL,
    public val url: String,
) : M2HostWebViewDocument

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

@Serializable
public data class M2DownloadOperationExpectedPause(
    @Required
    public val action: M2DownloadOperationExpectedPauseAction = M2DownloadOperationExpectedPauseAction.PAUSE,
    public val params: M2DownloadOperationExpectedPauseParams,
) : M2DownloadOperationExpected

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

@Serializable
public data class M2DownloadOperationExpectedResume(
    @Required
    public val action: M2DownloadOperationExpectedResumeAction = M2DownloadOperationExpectedResumeAction.RESUME,
    public val params: M2DownloadOperationExpectedResumeParams,
) : M2DownloadOperationExpected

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

@Serializable
public data class M2DownloadOperationExpectedCancel(
    @Required
    public val action: M2DownloadOperationExpectedCancelAction = M2DownloadOperationExpectedCancelAction.CANCEL,
    public val params: M2DownloadOperationExpectedCancelParams,
) : M2DownloadOperationExpected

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

@Serializable
public data class M2DownloadOperationExpectedReport(
    @Required
    public val action: M2DownloadOperationExpectedReportAction = M2DownloadOperationExpectedReportAction.REPORT,
    public val params: M2DownloadOperationExpectedReportParams,
) : M2DownloadOperationExpected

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

@Serializable
public data class M2CacheChapterMaterializationReportData(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val state: M2CacheChapterState,
    public val retainedCachedBody: Boolean,
) : M2DownloadOperationData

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
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val includeGlobalStats: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val includeChapterStates: Boolean? = null,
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
    public val expectedBodyVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedProcessingVersion: String? = null,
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

@Serializable
public data class M2MangaProgressUpdateParams(
    @Required
    public val kind: M2MangaProgressUpdateParamsKind = M2MangaProgressUpdateParamsKind.MANGA,
    public val location: M2MangaLocation,
    public val expectedEpoch: Long,
    public val expectedRevision: Long,
) : M2ReadingProgressUpdateParams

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
)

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

@Serializable
public data class M2RulesMutationRuleSubDelete(
    @Required
    public val method: M2RulesMutationRuleSubDeleteMethod = M2RulesMutationRuleSubDeleteMethod.RULE_SUB_DELETE,
    public val params: M2RuleSubKeyParams,
) : M2RulesMutation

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

@Serializable
public data class M2RulesMutationSourceImport(
    @Required
    public val method: M2RulesMutationSourceImportMethod = M2RulesMutationSourceImportMethod.SOURCE_IMPORT,
    public val params: M2SourceImportParams,
) : M2RulesMutation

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

@Serializable
public data class M2RulesMutationSourceUpdate(
    @Required
    public val method: M2RulesMutationSourceUpdateMethod = M2RulesMutationSourceUpdateMethod.SOURCE_UPDATE,
    public val params: M2SourceUpdateParams,
) : M2RulesMutation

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

@Serializable
public data class M2RulesMutationSourceDelete(
    @Required
    public val method: M2RulesMutationSourceDeleteMethod = M2RulesMutationSourceDeleteMethod.SOURCE_DELETE,
    public val params: M2SourceDeleteParams,
) : M2RulesMutation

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

@Serializable
public data class M2RulesMutationRuleSubUpdateApplyV1(
    @Required
    public val method: M2RulesMutationRuleSubUpdateApplyV1Method = M2RulesMutationRuleSubUpdateApplyV1Method.RULE_SUB_UPDATE_APPLY_V1,
    public val params: M2RuleSubUpdateApplyParams,
) : M2RulesMutation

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

@Serializable
public data class M2RulesMutationSourceGroupMutate(
    @Required
    public val method: M2RulesMutationSourceGroupMutateMethod = M2RulesMutationSourceGroupMutateMethod.SOURCE_GROUP_MUTATE,
    public val params: M2SourceGroupMutateParams,
) : M2RulesMutation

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

@Serializable
public data class M2RulesMutationSourceImportGrouped(
    @Required
    public val method: M2RulesMutationSourceImportGroupedMethod = M2RulesMutationSourceImportGroupedMethod.SOURCE_IMPORT_GROUPED,
    public val params: M2SourceGroupedImportParams,
) : M2RulesMutation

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

@Serializable
public data class M2RulesMutationReceiptRejected(
    public val binding: M2RulesMutationBinding,
    public val ackFingerprint: String,
    public val method: M2RulesMutationReceiptRejectedMethod,
    @Required
    public val outcome: M2RulesMutationReceiptRejectedOutcome = M2RulesMutationReceiptRejectedOutcome.REJECTED,
    public val `data`: M2RulesMutationReceiptRejectedData,
) : M2RulesMutationReceipt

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

@Serializable
public data class M2ReadingCatalogPageDataChanged(
    @Required
    public val kind: M2ReadingCatalogPageDataChangedKind = M2ReadingCatalogPageDataChangedKind.CHANGED,
    public val sourceId: String,
    public val bookId: String,
    public val revision: String,
) : M2ReadingCatalogPageData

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

@Serializable
public data class M2CacheClearParamsCache(
    @Required
    public val scope: M2CacheClearParamsCacheScope = M2CacheClearParamsCacheScope.CACHE,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
) : M2CacheClearParams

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
) : M2CacheClearParams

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
) : M2CacheClearParams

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

public object ReaderM3 {
    public val mangaChapterGet: ReaderRPC<M3MangaChapterGetParams, M3MangaChapterData> = ReaderRPC(
        ReaderCommandMethod.MANGA_CHAPTER_GET, M3MangaChapterGetParams.serializer(), M3MangaChapterData.serializer(),
    )
    public val mangaResourcePrepare: ReaderRPC<M3MangaResourcePrepareParams, M3MangaResourcePrepareData> = ReaderRPC(
        ReaderCommandMethod.MANGA_RESOURCE_PREPARE, M3MangaResourcePrepareParams.serializer(), M3MangaResourcePrepareData.serializer(),
    )
    public val mangaEntryGet: ReaderRPC<M3MangaEntryGetParams, M3MangaEntryData> = ReaderRPC(
        ReaderCommandMethod.MANGA_ENTRY_GET, M3MangaEntryGetParams.serializer(), M3MangaEntryData.serializer(),
    )
    public val mangaPagesWindow: ReaderRPC<M3MangaPagesWindowParams, M3MangaChapterWindow> = ReaderRPC(
        ReaderCommandMethod.MANGA_PAGES_WINDOW, M3MangaPagesWindowParams.serializer(), M3MangaChapterWindow.serializer(),
    )
    public val mangaSourceSwitchCommit: ReaderRPC<M3MangaSourceSwitchParams, M3MangaSourceSwitchData> = ReaderRPC(
        ReaderCommandMethod.MANGA_SOURCE_SWITCH_COMMIT, M3MangaSourceSwitchParams.serializer(), M3MangaSourceSwitchData.serializer(),
    )
    public val mangaResourceInspect: ReaderRPC<M3MangaResourceInspectParams, M3MangaResourceInspectData> = ReaderRPC(
        ReaderCommandMethod.MANGA_RESOURCE_INSPECT, M3MangaResourceInspectParams.serializer(), M3MangaResourceInspectData.serializer(),
    )
    public val mangaRetentionSet: ReaderRPC<M3MangaRetentionSetParams, M3MangaRetentionSetResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_RETENTION_SET, M3MangaRetentionSetParams.serializer(), M3MangaRetentionSetResult.serializer(),
    )
    public val mangaRetentionGet: ReaderRPC<M3MangaRetentionGetParams, M3MangaRetentionSetResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_RETENTION_GET, M3MangaRetentionGetParams.serializer(), M3MangaRetentionSetResult.serializer(),
    )
    public val mangaRetentionList: ReaderRPC<M3MangaRetentionListParams, M3MangaRetentionListResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_RETENTION_LIST, M3MangaRetentionListParams.serializer(), M3MangaRetentionListResult.serializer(),
    )
    public val mangaCacheRecordRead: ReaderRPC<M3MangaCacheRecordReadParams, M3MangaCacheRecordReadResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_CACHE_RECORD_READ, M3MangaCacheRecordReadParams.serializer(), M3MangaCacheRecordReadResult.serializer(),
    )
    public val mangaCacheEvict: ReaderRPC<M3MangaCacheEvictParams, M3MangaCacheEvictResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_CACHE_EVICT, M3MangaCacheEvictParams.serializer(), M3MangaCacheEvictResult.serializer(),
    )
    public val mangaSessionProtect: ReaderRPC<M3MangaSessionProtectParams, M3MangaSessionProtectResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_SESSION_PROTECT, M3MangaSessionProtectParams.serializer(), M3MangaSessionProtectResult.serializer(),
    )
    public val mangaSessionRelease: ReaderRPC<M3MangaSessionReleaseParams, M3MangaSessionReleaseResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_SESSION_RELEASE, M3MangaSessionReleaseParams.serializer(), M3MangaSessionReleaseResult.serializer(),
    )
    public val mangaSessionRuntime: ReaderRPC<M3MangaSessionRuntimeParams, M3MangaSessionRuntimeResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_SESSION_RUNTIME, M3MangaSessionRuntimeParams.serializer(), M3MangaSessionRuntimeResult.serializer(),
    )
    public val mangaSessionReplace: ReaderRPC<M3MangaSessionReplaceParams, M3MangaSessionReplaceResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_SESSION_REPLACE, M3MangaSessionReplaceParams.serializer(), M3MangaSessionReplaceResult.serializer(),
    )
    public val mangaCacheMaterializationPrepare: ReaderRPC<M3MangaCacheMaterializationPrepareParams, M3MangaCacheMaterializationPrepareResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_CACHE_MATERIALIZATION_PREPARE, M3MangaCacheMaterializationPrepareParams.serializer(), M3MangaCacheMaterializationPrepareResult.serializer(),
    )
    public val mangaCacheMaterializationComplete: ReaderRPC<M3MangaCacheMaterializationCompleteParams, M3MangaCacheMaterializationCompleteResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_CACHE_MATERIALIZATION_COMPLETE, M3MangaCacheMaterializationCompleteParams.serializer(), M3MangaCacheMaterializationCompleteResult.serializer(),
    )
    public val mangaCacheMaterializationAbort: ReaderRPC<M3MangaCacheMaterializationAbortParams, M3MangaCacheMaterializationAbortResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_CACHE_MATERIALIZATION_ABORT, M3MangaCacheMaterializationAbortParams.serializer(), M3MangaCacheMaterializationAbortResult.serializer(),
    )
    public val mangaCacheClassify: ReaderRPC<M3MangaCacheVersionParams, M3MangaCacheClassifyResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_CACHE_CLASSIFY, M3MangaCacheVersionParams.serializer(), M3MangaCacheClassifyResult.serializer(),
    )
    public val mangaCacheClassifyBatch: ReaderRPC<M3MangaCacheClassifyBatchParams, M3MangaCacheClassifyBatchResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_CACHE_CLASSIFY_BATCH, M3MangaCacheClassifyBatchParams.serializer(), M3MangaCacheClassifyBatchResult.serializer(),
    )
    public val mangaCacheEvictionClaim: ReaderRPC<M3MangaCacheEvictionClaimParams, M3MangaCacheEvictionClaimResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_CACHE_EVICTION_CLAIM, M3MangaCacheEvictionClaimParams.serializer(), M3MangaCacheEvictionClaimResult.serializer(),
    )
    public val mangaCacheEvictionComplete: ReaderRPC<M3MangaCacheEvictionCompleteParams, M3MangaCacheEvictionCompleteResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_CACHE_EVICTION_COMPLETE, M3MangaCacheEvictionCompleteParams.serializer(), M3MangaCacheEvictionCompleteResult.serializer(),
    )
    public val mangaCacheEvictionPending: ReaderRPC<M3MangaCacheEvictionPendingParams, M3MangaCacheEvictionPendingResult> = ReaderRPC(
        ReaderCommandMethod.MANGA_CACHE_EVICTION_PENDING, M3MangaCacheEvictionPendingParams.serializer(), M3MangaCacheEvictionPendingResult.serializer(),
    )
    public val mangaSourceSwitchCommitV2: ReaderRPC<M3MangaSourceSwitchOperationParams, M3MangaSourceSwitchOperationReceipt> = ReaderRPC(
        ReaderCommandMethod.MANGA_SOURCE_SWITCH_COMMIT_V2, M3MangaSourceSwitchOperationParams.serializer(), M3MangaSourceSwitchOperationReceipt.serializer(),
    )
    public val mangaSourceSwitchOperationQueryV1: ReaderRPC<M3MangaSourceSwitchOperationQueryParams, M3MangaSourceSwitchOperationQueryData> = ReaderRPC(
        ReaderCommandMethod.MANGA_SOURCE_SWITCH_OPERATION_QUERY_V1, M3MangaSourceSwitchOperationQueryParams.serializer(), M3MangaSourceSwitchOperationQueryData.serializer(),
    )
    public val readingProgressGetManga: ReaderRPC<M3MangaProgressGetParams, M3MangaProgressState> = ReaderRPC(
        ReaderCommandMethod.READING_PROGRESS_GET, M3MangaProgressGetParams.serializer(), M3MangaProgressState.serializer(),
    )
    public val readingProgressUpdateManga: ReaderRPC<M3MangaProgressUpdateParams, M3MangaProgressState> = ReaderRPC(
        ReaderCommandMethod.READING_PROGRESS_UPDATE, M3MangaProgressUpdateParams.serializer(), M3MangaProgressState.serializer(),
    )
    public val cacheBookPrefetch: ReaderRPC<M3CacheBookPrefetchParams, M3CacheBookPrefetchData> = ReaderRPC(
        ReaderCommandMethod.CACHE_BOOK_PREFETCH, M3CacheBookPrefetchParams.serializer(), M3CacheBookPrefetchData.serializer(),
    )
    public val cacheBookStatus: ReaderRPC<M3CacheBookStatusParams, M3CacheBookStatusData> = ReaderRPC(
        ReaderCommandMethod.CACHE_BOOK_STATUS, M3CacheBookStatusParams.serializer(), M3CacheBookStatusData.serializer(),
    )
    public val cacheDownloadPause: ReaderRPC<M3CacheDownloadTaskParams, M3CacheDownloadTaskResult> = ReaderRPC(
        ReaderCommandMethod.CACHE_DOWNLOAD_PAUSE, M3CacheDownloadTaskParams.serializer(), M3CacheDownloadTaskResult.serializer(),
    )
    public val cacheDownloadResume: ReaderRPC<M3CacheDownloadTaskParams, M3CacheDownloadTaskResult> = ReaderRPC(
        ReaderCommandMethod.CACHE_DOWNLOAD_RESUME, M3CacheDownloadTaskParams.serializer(), M3CacheDownloadTaskResult.serializer(),
    )
    public val cacheDownloadCancel: ReaderRPC<M3CacheDownloadTaskParams, M3CacheDownloadTaskResult> = ReaderRPC(
        ReaderCommandMethod.CACHE_DOWNLOAD_CANCEL, M3CacheDownloadTaskParams.serializer(), M3CacheDownloadTaskResult.serializer(),
    )
    public val cacheDownloadOperationQuery: ReaderRPC<M3CacheDownloadOperationQueryParams, M3DownloadOperationQueryData> = ReaderRPC(
        ReaderCommandMethod.CACHE_DOWNLOAD_OPERATION_QUERY, M3CacheDownloadOperationQueryParams.serializer(), M3DownloadOperationQueryData.serializer(),
    )
    public val cacheDownloadOperationSettle: ReaderRPC<M3CacheDownloadOperationSettleParams, M3DownloadOperationReceipt> = ReaderRPC(
        ReaderCommandMethod.CACHE_DOWNLOAD_OPERATION_SETTLE, M3CacheDownloadOperationSettleParams.serializer(), M3DownloadOperationReceipt.serializer(),
    )
    public val cacheChapterMaterializationReport: ReaderRPC<M3CacheChapterMaterializationReportParams, M3CacheChapterMaterializationReportData> = ReaderRPC(
        ReaderCommandMethod.CACHE_CHAPTER_MATERIALIZATION_REPORT, M3CacheChapterMaterializationReportParams.serializer(), M3CacheChapterMaterializationReportData.serializer(),
    )
    public val readingEntryPrepare: ReaderRPC<M3ReadingEntryPrepareParams, M3ReadingEntryPrepareData> = ReaderRPC(
        ReaderCommandMethod.READING_ENTRY_PREPARE, M3ReadingEntryPrepareParams.serializer(), M3ReadingEntryPrepareData.serializer(),
    )
    public val ttsQueueReportCallback: ReaderRPC<M3TtsQueueReportCallbackParams, M3TtsQueueReportCallbackData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_REPORT_CALLBACK, M3TtsQueueReportCallbackParams.serializer(), M3TtsQueueReportCallbackData.serializer(),
    )
    public val ttsSlice: ReaderRPC<M3TtsSliceParams, M3TtsSliceData> = ReaderRPC(
        ReaderCommandMethod.TTS_SLICE, M3TtsSliceParams.serializer(), M3TtsSliceData.serializer(),
    )
    public val ttsQueueStatus: ReaderRPC<M3TtsQueueStatusParams, M3TtsQueueStatusData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_STATUS, M3TtsQueueStatusParams.serializer(), M3TtsQueueStatusData.serializer(),
    )
    public val ttsChapterPlan: ReaderRPC<M3TtsChapterPlanParams, M3TtsChapterPlanData> = ReaderRPC(
        ReaderCommandMethod.TTS_CHAPTER_PLAN, M3TtsChapterPlanParams.serializer(), M3TtsChapterPlanData.serializer(),
    )
    public val ttsQueuePlay: ReaderRPC<M3TtsQueuePlayParams, M3TtsQueuePlayData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_PLAY, M3TtsQueuePlayParams.serializer(), M3TtsQueuePlayData.serializer(),
    )
    public val ttsQueuePause: ReaderRPC<M3TtsQueuePauseParams, M3TtsQueuePauseData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_PAUSE, M3TtsQueuePauseParams.serializer(), M3TtsQueuePauseData.serializer(),
    )
    public val ttsQueueResume: ReaderRPC<M3TtsQueueResumeParams, M3TtsQueueResumeData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_RESUME, M3TtsQueueResumeParams.serializer(), M3TtsQueueResumeData.serializer(),
    )
    public val ttsQueueStop: ReaderRPC<M3TtsQueueStopParams, M3TtsQueueStopData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_STOP, M3TtsQueueStopParams.serializer(), M3TtsQueueStopData.serializer(),
    )
    public val ttsQueueNext: ReaderRPC<M3TtsQueueNextParams, M3TtsQueueNextData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_NEXT, M3TtsQueueNextParams.serializer(), M3TtsQueueNextData.serializer(),
    )
    public val ttsQueuePrev: ReaderRPC<M3TtsQueuePrevParams, M3TtsQueuePrevData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_PREV, M3TtsQueuePrevParams.serializer(), M3TtsQueuePrevData.serializer(),
    )
    public val ttsQueueSeek: ReaderRPC<M3TtsQueueSeekParams, M3TtsQueueSeekData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_SEEK, M3TtsQueueSeekParams.serializer(), M3TtsQueueSeekData.serializer(),
    )
    public val ttsQueueSkip: ReaderRPC<M3TtsQueueSkipParams, M3TtsQueueSkipData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_SKIP, M3TtsQueueSkipParams.serializer(), M3TtsQueueSkipData.serializer(),
    )
    public val ttsQueueSetRate: ReaderRPC<M3TtsQueueSetRateParams, M3TtsQueueSetRateData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_SET_RATE, M3TtsQueueSetRateParams.serializer(), M3TtsQueueSetRateData.serializer(),
    )
    public val ttsQueueReportStatus: ReaderRPC<M3TtsQueueReportStatusParams, M3TtsQueueReportStatusData> = ReaderRPC(
        ReaderCommandMethod.TTS_QUEUE_REPORT_STATUS, M3TtsQueueReportStatusParams.serializer(), M3TtsQueueReportStatusData.serializer(),
    )
    public val ttsConfigGet: ReaderRPC<M3EmptyParams, M3TtsConfigGetData> = ReaderRPC(
        ReaderCommandMethod.TTS_CONFIG_GET, M3EmptyParams.serializer(), M3TtsConfigGetData.serializer(),
    )
    public val ttsConfigPut: ReaderRPC<M3TtsConfigPutParams, M3TtsConfigPutData> = ReaderRPC(
        ReaderCommandMethod.TTS_CONFIG_PUT, M3TtsConfigPutParams.serializer(), M3TtsConfigPutData.serializer(),
    )
    public val httpTtsPut: ReaderRPC<M3HttpTtsPutParams, M3HttpTtsPutData> = ReaderRPC(
        ReaderCommandMethod.HTTP_TTS_PUT, M3HttpTtsPutParams.serializer(), M3HttpTtsPutData.serializer(),
    )
    public val httpTtsGet: ReaderRPC<M3HttpTtsGetParams, M3HttpTtsGetData> = ReaderRPC(
        ReaderCommandMethod.HTTP_TTS_GET, M3HttpTtsGetParams.serializer(), M3HttpTtsGetData.serializer(),
    )
    public val httpTtsList: ReaderRPC<M3EmptyParams, M3HttpTtsListData> = ReaderRPC(
        ReaderCommandMethod.HTTP_TTS_LIST, M3EmptyParams.serializer(), M3HttpTtsListData.serializer(),
    )
    public val httpTtsDelete: ReaderRPC<M3HttpTtsDeleteParams, M3HttpTtsDeleteData> = ReaderRPC(
        ReaderCommandMethod.HTTP_TTS_DELETE, M3HttpTtsDeleteParams.serializer(), M3HttpTtsDeleteData.serializer(),
    )
    public val httpTtsBuildRequest: ReaderRPC<M3HttpTtsBuildRequestParams, M3HttpTtsBuildRequestData> = ReaderRPC(
        ReaderCommandMethod.HTTP_TTS_BUILD_REQUEST, M3HttpTtsBuildRequestParams.serializer(), M3HttpTtsBuildRequestData.serializer(),
    )
    public val hostCompleteMangaTransferInput: ReaderRPC<M3MangaTransferInputCompleteParams, M3EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_COMPLETE, M3MangaTransferInputCompleteParams.serializer(), M3EmptyParams.serializer(),
    )
    public val hostCompleteMangaTransferOutput: ReaderRPC<M3MangaTransferOutputCompleteParams, M3EmptyParams> = ReaderRPC(
        ReaderCommandMethod.HOST_COMPLETE, M3MangaTransferOutputCompleteParams.serializer(), M3EmptyParams.serializer(),
    )
    /** Codec for rc_runtime_read_prepared_entry. No RPC envelope or requestId. */
    public fun encodePreparedEntryParams(params: M3ReadingEntryFirstFrameParams): String =
        ReaderProtocolJson.encodeToString(M3ReadingEntryFirstFrameParams.serializer(), params)
    public fun decodePreparedEntryResult(bytes: ByteArray): M3ReadingEntryFirstFrameData =
        ReaderProtocolJson.decodeFromString(M3ReadingEntryFirstFrameData.serializer(), bytes.decodeToString(throwOnInvalidSequence = true))
}

@Serializable
public data class M3MangaChapterGetParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val directoryTargetProof: M3DirectoryTargetProof? = null,
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val policy: M3MangaChapterGetParamsPolicy? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedManifestVersion: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val preparationRevision: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val anchor: M3MangaChapterAnchor? = null,
)

@Serializable
public data class M3DirectoryTargetProof(
    public val sourceId: String,
    public val bookId: String,
    public val catalogRevision: String,
    public val structureRevision: String,
    public val nodeId: String,
    public val chapterIndex: Long,
    public val url: String,
)

/** Wire values of M3MangaChapterGetParamsPolicy. */
@Serializable
public enum class M3MangaChapterGetParamsPolicy(public val wireValue: String) {
    @SerialName("cacheOnly") CACHE_ONLY("cacheOnly"),
    @SerialName("cacheFirst") CACHE_FIRST("cacheFirst"),
    @SerialName("refresh") REFRESH("refresh"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaChapterGetParamsPolicy> =
            values().associateBy(M3MangaChapterGetParamsPolicy::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaChapterGetParamsPolicy? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaChapterAnchor(
    public val pageId: String,
    public val ordinal: Long,
)

@Serializable
public data class M3MangaChapterData(
    public val manifest: M3MangaManifest,
    public val chapterIndex: Long,
    public val chapterTitle: String,
    public val cached: Boolean,
    public val resources: List<M3MangaResourceData>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val progressMapping: M3MangaProgressMapping? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val anchorMapping: M3MangaAnchorMapping? = null,
)

@Serializable
public data class M3MangaManifest(
    public val chapter: M3MangaChapterIdentity,
    public val sourceRuleVersion: String,
    public val manifestVersion: String,
    public val decodeRevision: String,
    public val pages: List<M3MangaManifestPage>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val displayHints: M3MangaDisplayHints? = null,
)

@Serializable
public data class M3MangaChapterIdentity(
    public val sourceId: String,
    public val bookId: String,
    public val chapterId: String,
)

@Serializable
public data class M3MangaManifestPage(
    public val pageId: String,
    public val ordinal: Long,
    public val resourceRef: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val identity: M3MangaPageIdentity? = null,
)

@Serializable
public data class M3MangaPageIdentity(
    public val kind: M3MangaPageIdentityKind,
    public val `value`: String,
)

/** Wire values of M3MangaPageIdentityKind. */
@Serializable
public enum class M3MangaPageIdentityKind(public val wireValue: String) {
    @SerialName("sourceId") SOURCE_ID("sourceId"),
    @SerialName("request") REQUEST("request"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaPageIdentityKind> =
            values().associateBy(M3MangaPageIdentityKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaPageIdentityKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaDisplayHints(
    public val sourceImageStyle: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val fit: M3MangaDisplayHintsFit? = null,
)

/** Wire values of M3MangaDisplayHintsFit. */
@Serializable
public enum class M3MangaDisplayHintsFit(public val wireValue: String) {
    @SerialName("width") WIDTH("width"),
    @SerialName("contain") CONTAIN("contain"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaDisplayHintsFit> =
            values().associateBy(M3MangaDisplayHintsFit::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaDisplayHintsFit? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaResourceData(
    public val resourceRef: String,
    public val request: M3MangaResourceDataRequest,
)

@Serializable
public data class M3MangaResourceDataRequest(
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
public data class M3MangaProgressMapping(
    public val status: M3MangaProgressMappingStatus,
    public val reason: String,
    public val fromManifestVersion: String,
    public val fromPageId: String,
    public val progressRevision: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetPageId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetOrdinal: Long? = null,
)

/** Wire values of M3MangaProgressMappingStatus. */
@Serializable
public enum class M3MangaProgressMappingStatus(public val wireValue: String) {
    @SerialName("exact") EXACT("exact"),
    @SerialName("approximate") APPROXIMATE("approximate"),
    @SerialName("unresolved") UNRESOLVED("unresolved"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaProgressMappingStatus> =
            values().associateBy(M3MangaProgressMappingStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaProgressMappingStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaAnchorMapping(
    public val status: M3MangaAnchorMappingStatus,
    public val reason: String,
    public val fromManifestVersion: String,
    public val fromPageId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetPageId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val targetOrdinal: Long? = null,
)

/** Wire values of M3MangaAnchorMappingStatus. */
@Serializable
public enum class M3MangaAnchorMappingStatus(public val wireValue: String) {
    @SerialName("exact") EXACT("exact"),
    @SerialName("approximate") APPROXIMATE("approximate"),
    @SerialName("unresolved") UNRESOLVED("unresolved"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaAnchorMappingStatus> =
            values().associateBy(M3MangaAnchorMappingStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaAnchorMappingStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaResourcePrepareParams(
    public val chapter: M3MangaChapterIdentity,
    public val manifestVersion: String,
    public val resourceRef: String,
    public val sourceRuleVersion: String,
    public val transferId: String,
)

@Serializable
public data class M3MangaResourcePrepareData(
    public val prepared: Boolean,
    public val resourceRef: String,
    public val transferId: String,
    public val bytes: Long,
)

@Serializable
public data class M3MangaEntryGetParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val directoryTargetProof: M3DirectoryTargetProof? = null,
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
)

@Serializable
public data class M3MangaEntryData(
    public val entry: M3MangaPreparedEntry?,
)

@Serializable
public data class M3MangaPreparedEntry(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val resumeOnly: Boolean? = null,
    public val chapter: M3MangaChapterWindow,
    public val progress: M3MangaProgressState,
    public val targetOrdinal: Long,
    public val recoveryRequired: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val progressMapping: M3MangaProgressMapping? = null,
)

@Serializable
public data class M3MangaChapterWindow(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val resumeOnly: Boolean? = null,
    public val manifest: M3MangaWindowManifest,
    public val chapterIndex: Long,
    public val chapterTitle: String,
    public val cached: Boolean,
    public val resources: List<M3MangaResourceData>,
    public val pageStart: Long,
    public val totalPages: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val progressMapping: M3MangaProgressMapping? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val anchorMapping: M3MangaAnchorMapping? = null,
)

@Serializable
public data class M3MangaWindowManifest(
    public val chapter: M3MangaChapterIdentity,
    public val sourceRuleVersion: String,
    public val manifestVersion: String,
    public val decodeRevision: String,
    public val pages: List<M3MangaManifestPage>,
)

@Serializable
public data class M3MangaProgressState(
    public val token: M3MangaProgressToken,
    public val location: M3MangaLocation?,
)

@Serializable
public data class M3MangaProgressToken(
    public val epoch: Long,
    public val revision: Long,
)

@Serializable
public data class M3MangaLocation(
    @Required
    public val kind: M3MangaLocationKind = M3MangaLocationKind.MANGA,
    public val chapter: M3MangaChapterIdentity,
    public val manifestVersion: String,
    public val pageId: String,
    public val pageOrdinalFallback: Long,
    public val x: Double,
    public val y: Double,
    public val progressRevision: Long,
)

/** Wire values of M3MangaLocationKind. */
@Serializable
public enum class M3MangaLocationKind(public val wireValue: String) {
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaLocationKind> =
            values().associateBy(M3MangaLocationKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaLocationKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaPagesWindowParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterId: String,
    public val manifestVersion: String,
    public val start: Long,
    public val limit: Long,
)

@Serializable
public data class M3MangaSourceSwitchParams(
    public val fromSourceId: String,
    public val fromBookId: String,
    public val expectedFrom: M3MangaProgressToken,
    public val expectedTarget: M3MangaProgressToken,
    public val firstImage: M3MangaFirstImageReceipt,
    public val targetPageOrdinal: Long,
    public val acceptApproximate: Boolean,
)

@Serializable
public data class M3MangaFirstImageReceipt(
    public val chapter: M3MangaChapterIdentity,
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
public data class M3MangaSourceSwitchData(
    @Required
    public val mapping: M3MangaSourceSwitchDataMapping = M3MangaSourceSwitchDataMapping.APPROXIMATE,
    public val progress: M3MangaProgressState,
)

/** Wire values of M3MangaSourceSwitchDataMapping. */
@Serializable
public enum class M3MangaSourceSwitchDataMapping(public val wireValue: String) {
    @SerialName("approximate") APPROXIMATE("approximate"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaSourceSwitchDataMapping> =
            values().associateBy(M3MangaSourceSwitchDataMapping::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaSourceSwitchDataMapping? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaResourceInspectParams(
    public val transferId: String,
    public val sha256: String,
    public val bytes: Long,
)

@Serializable(with = M3MangaResourceInspectDataSerializer::class)
public sealed interface M3MangaResourceInspectData

public object M3MangaResourceInspectDataSerializer : JsonContentPolymorphicSerializer<M3MangaResourceInspectData>(M3MangaResourceInspectData::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M3MangaResourceInspectData> =
        when ((element as? JsonObject)?.get("status")?.jsonPrimitive?.content) {
            "absent" -> M3MangaResourceInspectDataAbsent.serializer()
            "present" -> M3MangaResourceInspectDataPresent.serializer()
            else -> throw SerializationException("Unknown M3MangaResourceInspectData kind")
        }
}

@Serializable
public data class M3MangaResourceInspectDataAbsent(
    public val transferId: String,
    public val sha256: String,
    public val bytes: Long,
    @Required
    public val status: M3MangaResourceInspectDataAbsentStatus = M3MangaResourceInspectDataAbsentStatus.ABSENT,
    public val orientation: M3Null,
    public val decodeProfile: M3MangaImageDecodeProfile,
) : M3MangaResourceInspectData

/** Wire values of M3MangaResourceInspectDataAbsentStatus. */
@Serializable
public enum class M3MangaResourceInspectDataAbsentStatus(public val wireValue: String) {
    @SerialName("absent") ABSENT("absent"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaResourceInspectDataAbsentStatus> =
            values().associateBy(M3MangaResourceInspectDataAbsentStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaResourceInspectDataAbsentStatus? = BY_WIRE[value]
    }
}

@Serializable(with = M3NullSerializer::class)
public object M3Null

public object M3NullSerializer : KSerializer<M3Null> {
    override val descriptor: SerialDescriptor = JsonNull.serializer().descriptor
    override fun serialize(encoder: Encoder, value: M3Null) {
        (encoder as JsonEncoder).encodeJsonElement(JsonNull)
    }
    override fun deserialize(decoder: Decoder): M3Null {
        if ((decoder as JsonDecoder).decodeJsonElement() !== JsonNull) throw SerializationException("Expected null for M3Null")
        return M3Null
    }
}

@Serializable
public data class M3MangaImageDecodeProfile(
    public val format: M3MangaImageDecodeProfileFormat,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val encodedWidth: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val encodedHeight: Long? = null,
    public val allocationClass: M3MangaImageDecodeProfileAllocationClass,
)

/** Wire values of M3MangaImageDecodeProfileFormat. */
@Serializable
public enum class M3MangaImageDecodeProfileFormat(public val wireValue: String) {
    @SerialName("jpeg") JPEG("jpeg"),
    @SerialName("png") PNG("png"),
    @SerialName("webp") WEBP("webp"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaImageDecodeProfileFormat> =
            values().associateBy(M3MangaImageDecodeProfileFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaImageDecodeProfileFormat? = BY_WIRE[value]
    }
}

/** Wire values of M3MangaImageDecodeProfileAllocationClass. */
@Serializable
public enum class M3MangaImageDecodeProfileAllocationClass(public val wireValue: String) {
    @SerialName("scanline") SCANLINE("scanline"),
    @SerialName("pngInterlaced") PNG_INTERLACED("pngInterlaced"),
    @SerialName("fullFrame") FULL_FRAME("fullFrame"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaImageDecodeProfileAllocationClass> =
            values().associateBy(M3MangaImageDecodeProfileAllocationClass::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaImageDecodeProfileAllocationClass? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaResourceInspectDataPresent(
    public val transferId: String,
    public val sha256: String,
    public val bytes: Long,
    @Required
    public val status: M3MangaResourceInspectDataPresentStatus = M3MangaResourceInspectDataPresentStatus.PRESENT,
    public val orientation: Long,
    public val decodeProfile: M3MangaImageDecodeProfile,
) : M3MangaResourceInspectData

/** Wire values of M3MangaResourceInspectDataPresentStatus. */
@Serializable
public enum class M3MangaResourceInspectDataPresentStatus(public val wireValue: String) {
    @SerialName("present") PRESENT("present"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaResourceInspectDataPresentStatus> =
            values().associateBy(M3MangaResourceInspectDataPresentStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaResourceInspectDataPresentStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaRetentionSetParams(
    public val chapter: M3MangaRetentionChapterIdentity,
    public val retain: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val retainedAt: Long? = null,
)

@Serializable
public data class M3MangaRetentionChapterIdentity(
    public val sourceId: String,
    public val bookId: String,
    public val chapterId: String,
)

@Serializable
public data class M3MangaRetentionSetResult(
    public val retention: M3MangaRetentionData?,
)

@Serializable
public data class M3MangaRetentionData(
    public val chapter: M3MangaRetentionChapterIdentity,
    public val manifestVersion: String,
    public val retainedAt: Long,
)

@Serializable
public data class M3MangaRetentionGetParams(
    public val chapter: M3MangaRetentionChapterIdentity,
)

@Serializable
public data class M3MangaRetentionListParams(
    public val sourceId: String,
    public val bookId: String,
)

@Serializable
public data class M3MangaRetentionListResult(
    public val retentions: List<M3MangaRetentionData>,
)

@Serializable
public data class M3MangaCacheRecordReadParams(
    public val chapter: M3MangaRetentionChapterIdentity,
    public val manifestVersion: String,
    public val readAt: Long,
)

@Serializable
public data class M3MangaCacheRecordReadResult(
    public val recorded: Boolean,
)

@Serializable
public data class M3MangaCacheEvictParams(
    public val nowSeconds: Long,
    public val ttlSeconds: Long,
)

@Serializable
public data class M3MangaCacheEvictResult(
    public val candidates: List<M3MangaEvictionCandidateData>,
)

@Serializable
public data class M3MangaEvictionCandidateData(
    public val chapter: M3MangaRetentionChapterIdentity,
    public val manifestVersion: String,
    public val lastReadAt: Long?,
)

@Serializable
public data class M3MangaSessionProtectParams(
    public val chapters: List<M3MangaRetentionChapterIdentity>,
    public val sessionEpoch: Long,
)

@Serializable
public data class M3MangaSessionProtectResult(
    public val `protected`: Long,
)

@Serializable
public data class M3MangaSessionReleaseParams(
    public val sessionEpoch: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expectedRuntimeEpoch: Long? = null,
)

@Serializable
public data class M3MangaSessionReleaseResult(
    public val released: Boolean,
)

@Serializable
public class M3MangaSessionRuntimeParams

@Serializable
public data class M3MangaSessionRuntimeResult(
    public val runtimeEpoch: Long,
)

@Serializable
public data class M3MangaSessionReplaceParams(
    public val chapters: List<M3MangaRetentionChapterIdentity>,
    public val sessionEpoch: Long,
    public val expectedRuntimeEpoch: Long,
)

@Serializable
public data class M3MangaSessionReplaceResult(
    public val `protected`: Long,
    public val runtimeEpoch: Long,
)

@Serializable
public data class M3MangaCacheMaterializationPrepareParams(
    public val chapter: M3MangaRetentionChapterIdentity,
    public val manifestVersion: String,
    public val intent: M3MangaCacheMaterializationPrepareParamsIntent,
)

/** Wire values of M3MangaCacheMaterializationPrepareParamsIntent. */
@Serializable
public enum class M3MangaCacheMaterializationPrepareParamsIntent(public val wireValue: String) {
    @SerialName("cache") CACHE("cache"),
    @SerialName("download") DOWNLOAD("download"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaCacheMaterializationPrepareParamsIntent> =
            values().associateBy(M3MangaCacheMaterializationPrepareParamsIntent::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaCacheMaterializationPrepareParamsIntent? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaCacheMaterializationPrepareResult(
    public val token: String,
    public val chapter: M3MangaRetentionChapterIdentity,
    public val manifestVersion: String,
    public val intent: M3MangaCacheMaterializationPrepareResultIntent,
)

/** Wire values of M3MangaCacheMaterializationPrepareResultIntent. */
@Serializable
public enum class M3MangaCacheMaterializationPrepareResultIntent(public val wireValue: String) {
    @SerialName("cache") CACHE("cache"),
    @SerialName("download") DOWNLOAD("download"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaCacheMaterializationPrepareResultIntent> =
            values().associateBy(M3MangaCacheMaterializationPrepareResultIntent::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaCacheMaterializationPrepareResultIntent? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaCacheMaterializationCompleteParams(
    public val chapter: M3MangaRetentionChapterIdentity,
    public val manifestVersion: String,
    public val token: String,
    public val resourceRefs: List<String>,
)

@Serializable
public data class M3MangaCacheMaterializationCompleteResult(
    public val completed: Boolean,
    public val manifestVersion: String,
)

@Serializable
public data class M3MangaCacheMaterializationAbortParams(
    public val token: String,
)

@Serializable
public data class M3MangaCacheMaterializationAbortResult(
    public val aborted: Boolean,
)

@Serializable
public data class M3MangaCacheVersionParams(
    public val chapter: M3MangaRetentionChapterIdentity,
    public val manifestVersion: String,
)

@Serializable
public data class M3MangaCacheClassifyResult(
    public val status: M3MangaCacheClassifyResultStatus,
    public val inUse: Boolean,
    public val lastReadAt: Long?,
)

/** Wire values of M3MangaCacheClassifyResultStatus. */
@Serializable
public enum class M3MangaCacheClassifyResultStatus(public val wireValue: String) {
    @SerialName("cache") CACHE("cache"),
    @SerialName("download") DOWNLOAD("download"),
    @SerialName("protected") PROTECTED("protected"),
    @SerialName("unknown") UNKNOWN("unknown"),
    @SerialName("missing") MISSING("missing"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaCacheClassifyResultStatus> =
            values().associateBy(M3MangaCacheClassifyResultStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaCacheClassifyResultStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaCacheClassifyBatchParams(
    public val versions: List<M3MangaCacheVersionParams>,
)

@Serializable
public data class M3MangaCacheClassifyBatchResult(
    public val results: List<M3MangaCacheClassifyResult>,
)

@Serializable
public data class M3MangaCacheEvictionClaimParams(
    public val chapter: M3MangaRetentionChapterIdentity,
    public val manifestVersion: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val nowSeconds: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val ttlSeconds: Long? = null,
)

@Serializable
public data class M3MangaCacheEvictionClaimResult(
    public val grant: M3MangaEvictionGrantData?,
)

@Serializable
public data class M3MangaEvictionGrantData(
    public val chapter: M3MangaRetentionChapterIdentity,
    public val manifestVersion: String,
    public val token: String,
)

@Serializable
public data class M3MangaCacheEvictionCompleteParams(
    public val token: String,
    public val removed: Boolean,
)

@Serializable
public data class M3MangaCacheEvictionCompleteResult(
    public val completed: Boolean,
)

@Serializable
public class M3MangaCacheEvictionPendingParams

@Serializable
public data class M3MangaCacheEvictionPendingResult(
    public val grants: List<M3MangaEvictionGrantData>,
)

@Serializable
public data class M3MangaSourceSwitchOperationParams(
    public val operationId: String,
    public val sequence: Long,
    public val fromSourceId: String,
    public val fromBookId: String,
    public val expectedFrom: M3MangaProgressToken,
    public val expectedTarget: M3MangaProgressToken,
    public val firstImage: M3MangaFirstImageReceipt,
    public val targetPageOrdinal: Long,
    public val acceptApproximate: Boolean,
)

@Serializable
public data class M3MangaSourceSwitchOperationReceipt(
    public val binding: M3ReadingOperationBinding,
    @Required
    public val mapping: M3MangaSourceSwitchOperationReceiptMapping = M3MangaSourceSwitchOperationReceiptMapping.APPROXIMATE,
    public val progress: M3MangaProgressState,
)

@Serializable
public data class M3ReadingOperationBinding(
    public val operationId: String,
    public val sequence: Long,
    public val payloadFingerprint: String,
)

/** Wire values of M3MangaSourceSwitchOperationReceiptMapping. */
@Serializable
public enum class M3MangaSourceSwitchOperationReceiptMapping(public val wireValue: String) {
    @SerialName("approximate") APPROXIMATE("approximate"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaSourceSwitchOperationReceiptMapping> =
            values().associateBy(M3MangaSourceSwitchOperationReceiptMapping::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaSourceSwitchOperationReceiptMapping? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaSourceSwitchOperationQueryParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expected: M3MangaSourceSwitchOperationParams? = null,
)

@Serializable
public data class M3MangaSourceSwitchOperationQueryData(
    public val head: M3ReadingOperationBinding?,
    public val receipt: M3MangaSourceSwitchOperationReceipt?,
)

@Serializable
public data class M3MangaProgressGetParams(
    @Required
    public val kind: M3MangaProgressGetParamsKind = M3MangaProgressGetParamsKind.MANGA,
    public val sourceId: String,
    public val bookId: String,
)

/** Wire values of M3MangaProgressGetParamsKind. */
@Serializable
public enum class M3MangaProgressGetParamsKind(public val wireValue: String) {
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaProgressGetParamsKind> =
            values().associateBy(M3MangaProgressGetParamsKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaProgressGetParamsKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaProgressUpdateParams(
    @Required
    public val kind: M3MangaProgressUpdateParamsKind = M3MangaProgressUpdateParamsKind.MANGA,
    public val location: M3MangaLocation,
    public val expectedEpoch: Long,
    public val expectedRevision: Long,
)

/** Wire values of M3MangaProgressUpdateParamsKind. */
@Serializable
public enum class M3MangaProgressUpdateParamsKind(public val wireValue: String) {
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaProgressUpdateParamsKind> =
            values().associateBy(M3MangaProgressUpdateParamsKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaProgressUpdateParamsKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M3CacheBookPrefetchParams(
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
    public val contentKind: M3CacheBookPrefetchParamsContentKind? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
)

/** Wire values of M3CacheBookPrefetchParamsContentKind. */
@Serializable
public enum class M3CacheBookPrefetchParamsContentKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3CacheBookPrefetchParamsContentKind> =
            values().associateBy(M3CacheBookPrefetchParamsContentKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3CacheBookPrefetchParamsContentKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M3CacheBookPrefetchData(
    public val sourceId: String,
    public val bookId: String,
    public val chapterRange: List<Long>,
    public val chapterCount: Long,
    public val prefetchedCount: Long,
    public val queuedIndexes: List<Long>,
    public val alreadyQueuedIndexes: List<Long>,
    public val skippedCachedIndexes: List<Long>,
    public val materializations: List<M3CacheChapterMaterializationData>,
) : M3DownloadOperationData

@Serializable
public data class M3CacheChapterMaterializationData(
    public val chapterIndex: Long,
    public val token: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val manga: M3MangaChapterData? = null,
)

@Serializable
public data class M3CacheBookStatusParams(
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val includeGlobalStats: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val includeChapterStates: Boolean? = null,
)

@Serializable
public data class M3CacheBookStatusData(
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
    public val chapterCount: Long,
    public val chapters: List<M3CacheChapterStatusData>,
    public val cachedCount: Long,
    public val queuedCount: Long,
    public val inProgressCount: Long,
    public val completedCount: Long,
    public val failedCount: Long,
    public val cancelledCount: Long,
    public val missingCount: Long,
    public val globalStats: M3CacheGlobalStatsData,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val readableChapterCount: Long? = null,
)

@Serializable
public data class M3CacheChapterStatusData(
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
    public val state: M3CacheChapterState,
    public val cachedBytes: Long,
    public val attempts: Long,
    public val maxAttempts: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lastError: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val navigable: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val proofState: M3CacheChapterStatusDataProofState? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val resumeOnly: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val mangaManifestVersion: String? = null,
)

/** Wire values of M3CacheChapterState. */
@Serializable
public enum class M3CacheChapterState(public val wireValue: String) {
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
        private val BY_WIRE: Map<String, M3CacheChapterState> =
            values().associateBy(M3CacheChapterState::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3CacheChapterState? = BY_WIRE[value]
    }
}

/** Wire values of M3CacheChapterStatusDataProofState. */
@Serializable
public enum class M3CacheChapterStatusDataProofState(public val wireValue: String) {
    @SerialName("verified") VERIFIED("verified"),
    @SerialName("legacyUnknown") LEGACY_UNKNOWN("legacyUnknown"),
    @SerialName("invalid") INVALID("invalid"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3CacheChapterStatusDataProofState> =
            values().associateBy(M3CacheChapterStatusDataProofState::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3CacheChapterStatusDataProofState? = BY_WIRE[value]
    }
}

@Serializable
public data class M3CacheGlobalStatsData(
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
public data class M3CacheDownloadTaskParams(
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
public data class M3CacheDownloadTaskResult(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val status: M3CacheDownloadTaskResultStatus,
    public val attempts: Long,
    public val maxAttempts: Long,
) : M3DownloadOperationData

/** Wire values of M3CacheDownloadTaskResultStatus. */
@Serializable
public enum class M3CacheDownloadTaskResultStatus(public val wireValue: String) {
    @SerialName("pending") PENDING("pending"),
    @SerialName("paused") PAUSED("paused"),
    @SerialName("inProgress") IN_PROGRESS("inProgress"),
    @SerialName("completed") COMPLETED("completed"),
    @SerialName("failed") FAILED("failed"),
    @SerialName("cancelled") CANCELLED("cancelled"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3CacheDownloadTaskResultStatus> =
            values().associateBy(M3CacheDownloadTaskResultStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3CacheDownloadTaskResultStatus? = BY_WIRE[value]
    }
}

@Serializable
public data class M3CacheDownloadOperationQueryParams(
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val expected: M3DownloadOperationExpected? = null,
    public val action: M3CacheDownloadOperationQueryParamsAction,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
)

@Serializable(with = M3DownloadOperationExpectedSerializer::class)
public sealed interface M3DownloadOperationExpected

public object M3DownloadOperationExpectedSerializer : JsonContentPolymorphicSerializer<M3DownloadOperationExpected>(M3DownloadOperationExpected::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M3DownloadOperationExpected> =
        when ((element as? JsonObject)?.get("action")?.jsonPrimitive?.content) {
            "prefetch" -> M3DownloadOperationExpectedPrefetch.serializer()
            "pause" -> M3DownloadOperationExpectedPause.serializer()
            "resume" -> M3DownloadOperationExpectedResume.serializer()
            "cancel" -> M3DownloadOperationExpectedCancel.serializer()
            "report" -> M3DownloadOperationExpectedReport.serializer()
            else -> throw SerializationException("Unknown M3DownloadOperationExpected kind")
        }
}

@Serializable
public data class M3DownloadOperationExpectedPrefetch(
    @Required
    public val action: M3DownloadOperationExpectedPrefetchAction = M3DownloadOperationExpectedPrefetchAction.PREFETCH,
    public val params: M3DownloadOperationExpectedPrefetchParams,
) : M3DownloadOperationExpected

/** Wire values of M3DownloadOperationExpectedPrefetchAction. */
@Serializable
public enum class M3DownloadOperationExpectedPrefetchAction(public val wireValue: String) {
    @SerialName("prefetch") PREFETCH("prefetch"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3DownloadOperationExpectedPrefetchAction> =
            values().associateBy(M3DownloadOperationExpectedPrefetchAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3DownloadOperationExpectedPrefetchAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M3DownloadOperationExpectedPrefetchParams(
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
    public val contentKind: M3DownloadOperationExpectedPrefetchParamsContentKind? = null,
    public val operationId: String,
    public val sequence: Long,
)

/** Wire values of M3DownloadOperationExpectedPrefetchParamsContentKind. */
@Serializable
public enum class M3DownloadOperationExpectedPrefetchParamsContentKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    @SerialName("manga") MANGA("manga"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3DownloadOperationExpectedPrefetchParamsContentKind> =
            values().associateBy(M3DownloadOperationExpectedPrefetchParamsContentKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3DownloadOperationExpectedPrefetchParamsContentKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M3DownloadOperationExpectedPause(
    @Required
    public val action: M3DownloadOperationExpectedPauseAction = M3DownloadOperationExpectedPauseAction.PAUSE,
    public val params: M3DownloadOperationExpectedPauseParams,
) : M3DownloadOperationExpected

/** Wire values of M3DownloadOperationExpectedPauseAction. */
@Serializable
public enum class M3DownloadOperationExpectedPauseAction(public val wireValue: String) {
    @SerialName("pause") PAUSE("pause"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3DownloadOperationExpectedPauseAction> =
            values().associateBy(M3DownloadOperationExpectedPauseAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3DownloadOperationExpectedPauseAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M3DownloadOperationExpectedPauseParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val now: Long? = null,
    public val operationId: String,
    public val sequence: Long,
)

@Serializable
public data class M3DownloadOperationExpectedResume(
    @Required
    public val action: M3DownloadOperationExpectedResumeAction = M3DownloadOperationExpectedResumeAction.RESUME,
    public val params: M3DownloadOperationExpectedResumeParams,
) : M3DownloadOperationExpected

/** Wire values of M3DownloadOperationExpectedResumeAction. */
@Serializable
public enum class M3DownloadOperationExpectedResumeAction(public val wireValue: String) {
    @SerialName("resume") RESUME("resume"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3DownloadOperationExpectedResumeAction> =
            values().associateBy(M3DownloadOperationExpectedResumeAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3DownloadOperationExpectedResumeAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M3DownloadOperationExpectedResumeParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val now: Long? = null,
    public val operationId: String,
    public val sequence: Long,
)

@Serializable
public data class M3DownloadOperationExpectedCancel(
    @Required
    public val action: M3DownloadOperationExpectedCancelAction = M3DownloadOperationExpectedCancelAction.CANCEL,
    public val params: M3DownloadOperationExpectedCancelParams,
) : M3DownloadOperationExpected

/** Wire values of M3DownloadOperationExpectedCancelAction. */
@Serializable
public enum class M3DownloadOperationExpectedCancelAction(public val wireValue: String) {
    @SerialName("cancel") CANCEL("cancel"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3DownloadOperationExpectedCancelAction> =
            values().associateBy(M3DownloadOperationExpectedCancelAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3DownloadOperationExpectedCancelAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M3DownloadOperationExpectedCancelParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val now: Long? = null,
    public val operationId: String,
    public val sequence: Long,
)

@Serializable
public data class M3DownloadOperationExpectedReport(
    @Required
    public val action: M3DownloadOperationExpectedReportAction = M3DownloadOperationExpectedReportAction.REPORT,
    public val params: M3DownloadOperationExpectedReportParams,
) : M3DownloadOperationExpected

/** Wire values of M3DownloadOperationExpectedReportAction. */
@Serializable
public enum class M3DownloadOperationExpectedReportAction(public val wireValue: String) {
    @SerialName("report") REPORT("report"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3DownloadOperationExpectedReportAction> =
            values().associateBy(M3DownloadOperationExpectedReportAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3DownloadOperationExpectedReportAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M3DownloadOperationExpectedReportParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val token: String,
    public val outcome: M3DownloadOperationExpectedReportParamsOutcome,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val errorCode: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reportedAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val manga: M3MangaOfflineReceipt? = null,
    public val operationId: String,
    public val sequence: Long,
)

/** Wire values of M3DownloadOperationExpectedReportParamsOutcome. */
@Serializable
public enum class M3DownloadOperationExpectedReportParamsOutcome(public val wireValue: String) {
    @SerialName("completed") COMPLETED("completed"),
    @SerialName("failed") FAILED("failed"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3DownloadOperationExpectedReportParamsOutcome> =
            values().associateBy(M3DownloadOperationExpectedReportParamsOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3DownloadOperationExpectedReportParamsOutcome? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaOfflineReceipt(
    public val chapter: M3MangaChapterIdentity,
    public val manifestVersion: String,
    public val resourceRefs: List<String>,
)

/** Wire values of M3CacheDownloadOperationQueryParamsAction. */
@Serializable
public enum class M3CacheDownloadOperationQueryParamsAction(public val wireValue: String) {
    @SerialName("prefetch") PREFETCH("prefetch"),
    @SerialName("pause") PAUSE("pause"),
    @SerialName("resume") RESUME("resume"),
    @SerialName("cancel") CANCEL("cancel"),
    @SerialName("report") REPORT("report"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3CacheDownloadOperationQueryParamsAction> =
            values().associateBy(M3CacheDownloadOperationQueryParamsAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3CacheDownloadOperationQueryParamsAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M3DownloadOperationQueryData(
    public val head: M3ReadingOperationBinding?,
    public val receipt: M3DownloadOperationReceipt?,
    public val canResumeOriginal: Boolean,
)

@Serializable
public data class M3DownloadOperationReceipt(
    public val binding: M3ReadingOperationBinding,
    public val phase: M3DownloadOperationReceiptPhase,
    public val action: M3DownloadOperationReceiptAction,
    public val `data`: M3DownloadOperationData?,
)

/** Wire values of M3DownloadOperationReceiptPhase. */
@Serializable
public enum class M3DownloadOperationReceiptPhase(public val wireValue: String) {
    @SerialName("pending") PENDING("pending"),
    @SerialName("committed") COMMITTED("committed"),
    @SerialName("settled") SETTLED("settled"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3DownloadOperationReceiptPhase> =
            values().associateBy(M3DownloadOperationReceiptPhase::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3DownloadOperationReceiptPhase? = BY_WIRE[value]
    }
}

/** Wire values of M3DownloadOperationReceiptAction. */
@Serializable
public enum class M3DownloadOperationReceiptAction(public val wireValue: String) {
    @SerialName("prefetch") PREFETCH("prefetch"),
    @SerialName("pause") PAUSE("pause"),
    @SerialName("resume") RESUME("resume"),
    @SerialName("cancel") CANCEL("cancel"),
    @SerialName("report") REPORT("report"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3DownloadOperationReceiptAction> =
            values().associateBy(M3DownloadOperationReceiptAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3DownloadOperationReceiptAction? = BY_WIRE[value]
    }
}

@Serializable(with = M3DownloadOperationDataSerializer::class)
public sealed interface M3DownloadOperationData

public object M3DownloadOperationDataSerializer : JsonContentPolymorphicSerializer<M3DownloadOperationData>(M3DownloadOperationData::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M3DownloadOperationData> {
        val fields = element as? JsonObject ?: throw SerializationException("Expected M3DownloadOperationData object")
        val variants = listOfNotNull<DeserializationStrategy<M3DownloadOperationData>>(
            if (fields.containsKey("chapterRange")) M3CacheBookPrefetchData.serializer() else null,
            if (fields.containsKey("status")) M3CacheDownloadTaskResult.serializer() else null,
            if (fields.containsKey("state")) M3CacheChapterMaterializationReportData.serializer() else null,
        )
        return variants.singleOrNull() ?: throw SerializationException("Unknown or ambiguous M3DownloadOperationData variant")
    }
}

@Serializable
public data class M3CacheChapterMaterializationReportData(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val state: M3CacheChapterState,
    public val retainedCachedBody: Boolean,
) : M3DownloadOperationData

@Serializable
public data class M3CacheDownloadOperationSettleParams(
    public val operationId: String,
    public val sequence: Long,
    public val payloadFingerprint: String,
    public val sourceId: String,
    public val bookId: String,
    public val action: M3CacheDownloadOperationSettleParamsAction,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
)

/** Wire values of M3CacheDownloadOperationSettleParamsAction. */
@Serializable
public enum class M3CacheDownloadOperationSettleParamsAction(public val wireValue: String) {
    @SerialName("prefetch") PREFETCH("prefetch"),
    @SerialName("pause") PAUSE("pause"),
    @SerialName("resume") RESUME("resume"),
    @SerialName("cancel") CANCEL("cancel"),
    @SerialName("report") REPORT("report"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3CacheDownloadOperationSettleParamsAction> =
            values().associateBy(M3CacheDownloadOperationSettleParamsAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3CacheDownloadOperationSettleParamsAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M3CacheChapterMaterializationReportParams(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val token: String,
    public val outcome: M3CacheChapterMaterializationReportParamsOutcome,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val errorCode: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val reportedAt: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val manga: M3MangaOfflineReceipt? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val operationId: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sequence: Long? = null,
)

/** Wire values of M3CacheChapterMaterializationReportParamsOutcome. */
@Serializable
public enum class M3CacheChapterMaterializationReportParamsOutcome(public val wireValue: String) {
    @SerialName("completed") COMPLETED("completed"),
    @SerialName("failed") FAILED("failed"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3CacheChapterMaterializationReportParamsOutcome> =
            values().associateBy(M3CacheChapterMaterializationReportParamsOutcome::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3CacheChapterMaterializationReportParamsOutcome? = BY_WIRE[value]
    }
}

@Serializable
public data class M3ReadingEntryPrepareParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val localSourcePath: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
    public val sourceId: String,
    public val bookId: String,
    public val neighborOffset: Long,
)

@Serializable
public data class M3ReadingEntryPrepareData(
    public val kind: String,
    public val reason: String,
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long?,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imagePresentationChanged: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val pendingRestore: M3LocalPositionPendingRestoreData? = null,
)

@Serializable
public data class M3LocalPositionPendingRestoreData(
    public val archiveIds: List<String>,
    public val progressEntries: Long,
    public val legacyProgressEntries: Long,
    public val historyEntries: Long,
    public val bookmarkEntries: Long,
    public val highlightEntries: Long,
    public val currentProgressUnverified: Boolean,
)

@Serializable
public data class M3TtsQueueReportCallbackParams(
    public val chapter: M3TtsChapterRef,
    public val sliceIndex: Long,
    public val status: M3TtsSliceStatus,
    public val callbackId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val failurePolicy: M3TtsFailurePolicy? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val failureLimit: Long? = null,
)

@Serializable
public data class M3TtsChapterRef(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterTitle: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterUrl: String? = null,
)

/** Wire values of M3TtsSliceStatus. */
@Serializable
public enum class M3TtsSliceStatus(public val wireValue: String) {
    @SerialName("pending") PENDING("pending"),
    @SerialName("speaking") SPEAKING("speaking"),
    @SerialName("done") DONE("done"),
    @SerialName("skipped") SKIPPED("skipped"),
    @SerialName("failed") FAILED("failed"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3TtsSliceStatus> =
            values().associateBy(M3TtsSliceStatus::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3TtsSliceStatus? = BY_WIRE[value]
    }
}

/** Wire values of M3TtsFailurePolicy. */
@Serializable
public enum class M3TtsFailurePolicy(public val wireValue: String) {
    @SerialName("skip") SKIP("skip"),
    @SerialName("stop") STOP("stop"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3TtsFailurePolicy> =
            values().associateBy(M3TtsFailurePolicy::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3TtsFailurePolicy? = BY_WIRE[value]
    }
}

@Serializable
public data class M3TtsQueueReportCallbackData(
    public val snapshot: M3TtsQueueSnapshot,
    public val callbackDisposition: M3TtsCallbackDisposition,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val failureAction: M3TtsFailureAction? = null,
)

@Serializable
public data class M3TtsQueueSnapshot(
    public val state: M3TtsQueueState,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val currentSliceIndex: Long? = null,
    public val totalSlices: Long,
    public val completedSlices: Long,
    public val chapter: M3TtsChapterRef,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val sliceStatuses: List<M3TtsSliceStatus>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val failurePolicy: M3TtsFailurePolicy? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val consecutiveFailures: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val failureLimit: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val drainBehavior: M3TtsQueueDrainBehavior? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val restartPolicy: M3TtsQueueRestartPolicy? = null,
)

/** Wire values of M3TtsQueueState. */
@Serializable
public enum class M3TtsQueueState(public val wireValue: String) {
    @SerialName("idle") IDLE("idle"),
    @SerialName("playing") PLAYING("playing"),
    @SerialName("paused") PAUSED("paused"),
    @SerialName("completed") COMPLETED("completed"),
    @SerialName("stopped") STOPPED("stopped"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3TtsQueueState> =
            values().associateBy(M3TtsQueueState::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3TtsQueueState? = BY_WIRE[value]
    }
}

/** Wire values of M3TtsQueueDrainBehavior. */
@Serializable
public enum class M3TtsQueueDrainBehavior(public val wireValue: String) {
    @SerialName("stop-on-boundary") STOP_ON_BOUNDARY("stop-on-boundary"),
    @SerialName("advance-to-next") ADVANCE_TO_NEXT("advance-to-next"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3TtsQueueDrainBehavior> =
            values().associateBy(M3TtsQueueDrainBehavior::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3TtsQueueDrainBehavior? = BY_WIRE[value]
    }
}

/** Wire values of M3TtsQueueRestartPolicy. */
@Serializable
public enum class M3TtsQueueRestartPolicy(public val wireValue: String) {
    @SerialName("reset-on-core-restart") RESET_ON_CORE_RESTART("reset-on-core-restart"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3TtsQueueRestartPolicy> =
            values().associateBy(M3TtsQueueRestartPolicy::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3TtsQueueRestartPolicy? = BY_WIRE[value]
    }
}

/** Wire values of M3TtsCallbackDisposition. */
@Serializable
public enum class M3TtsCallbackDisposition(public val wireValue: String) {
    @SerialName("applied") APPLIED("applied"),
    @SerialName("duplicate") DUPLICATE("duplicate"),
    @SerialName("stale") STALE("stale"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3TtsCallbackDisposition> =
            values().associateBy(M3TtsCallbackDisposition::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3TtsCallbackDisposition? = BY_WIRE[value]
    }
}

/** Wire values of M3TtsFailureAction. */
@Serializable
public enum class M3TtsFailureAction(public val wireValue: String) {
    @SerialName("skip") SKIP("skip"),
    @SerialName("stop") STOP("stop"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3TtsFailureAction> =
            values().associateBy(M3TtsFailureAction::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3TtsFailureAction? = BY_WIRE[value]
    }
}

@Serializable
public data class M3TtsSliceParams(
    public val chapter: M3TtsChapterRef,
    public val content: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val strategy: M3TtsSlicingStrategy? = null,
)

/** Wire values of M3TtsSlicingStrategy. */
@Serializable
public enum class M3TtsSlicingStrategy(public val wireValue: String) {
    @SerialName("paragraph") PARAGRAPH("paragraph"),
    @SerialName("sentence") SENTENCE("sentence"),
    @SerialName("paragraph-then-sentence") PARAGRAPH_THEN_SENTENCE("paragraph-then-sentence"),
    @SerialName("line-break") LINE_BREAK("line-break"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3TtsSlicingStrategy> =
            values().associateBy(M3TtsSlicingStrategy::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3TtsSlicingStrategy? = BY_WIRE[value]
    }
}

@Serializable
public data class M3TtsSliceData(
    public val plan: M3TtsSlicePlan,
)

@Serializable
public data class M3TtsSlicePlan(
    public val chapter: M3TtsChapterRef,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val strategy: M3TtsSlicingStrategy? = null,
    public val slices: List<M3TtsSlice>,
    public val sourceCharCount: Long,
)

@Serializable
public data class M3TtsSlice(
    public val index: Long,
    public val text: String,
    public val charStart: Long,
    public val charEnd: Long,
    public val paragraphIndex: Long,
)

@Serializable
public data class M3TtsQueueStatusParams(
    public val chapter: M3TtsChapterRef,
)

@Serializable
public data class M3TtsQueueStatusData(
    public val snapshot: M3TtsQueueSnapshot,
)

@Serializable
public data class M3TtsChapterPlanParams(
    public val chapter: M3TtsChapterRef,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val drainBehavior: M3TtsQueueDrainBehavior? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val nextChapter: M3TtsChapterRef? = null,
)

@Serializable
public data class M3TtsChapterPlanData(
    public val transition: M3TtsChapterTransition,
)

@Serializable
public data class M3TtsChapterTransition(
    public val current: M3TtsChapterRef,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val next: M3TtsChapterRef? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val drainBehavior: M3TtsQueueDrainBehavior? = null,
)

@Serializable
public data class M3TtsQueuePlayParams(
    public val plan: M3TtsSlicePlan,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val startSliceIndex: Long? = null,
)

@Serializable
public data class M3TtsQueuePlayData(
    public val snapshot: M3TtsQueueSnapshot,
)

@Serializable
public data class M3TtsQueuePauseParams(
    public val chapter: M3TtsChapterRef,
)

@Serializable
public data class M3TtsQueuePauseData(
    public val snapshot: M3TtsQueueSnapshot,
)

@Serializable
public data class M3TtsQueueResumeParams(
    public val chapter: M3TtsChapterRef,
)

@Serializable
public data class M3TtsQueueResumeData(
    public val snapshot: M3TtsQueueSnapshot,
)

@Serializable
public data class M3TtsQueueStopParams(
    public val chapter: M3TtsChapterRef,
)

@Serializable
public data class M3TtsQueueStopData(
    public val snapshot: M3TtsQueueSnapshot,
)

@Serializable
public data class M3TtsQueueNextParams(
    public val chapter: M3TtsChapterRef,
)

@Serializable
public data class M3TtsQueueNextData(
    public val snapshot: M3TtsQueueSnapshot,
)

@Serializable
public data class M3TtsQueuePrevParams(
    public val chapter: M3TtsChapterRef,
)

@Serializable
public data class M3TtsQueuePrevData(
    public val snapshot: M3TtsQueueSnapshot,
)

@Serializable
public data class M3TtsQueueSeekParams(
    public val chapter: M3TtsChapterRef,
    public val sliceIndex: Long,
)

@Serializable
public data class M3TtsQueueSeekData(
    public val snapshot: M3TtsQueueSnapshot,
)

@Serializable
public data class M3TtsQueueSkipParams(
    public val chapter: M3TtsChapterRef,
)

@Serializable
public data class M3TtsQueueSkipData(
    public val snapshot: M3TtsQueueSnapshot,
)

@Serializable
public data class M3TtsQueueSetRateParams(
    public val chapter: M3TtsChapterRef,
    public val rate: Long,
)

@Serializable
public data class M3TtsQueueSetRateData(
    public val snapshot: M3TtsQueueSnapshot,
    public val rate: Long,
)

@Serializable
public data class M3TtsQueueReportStatusParams(
    public val chapter: M3TtsChapterRef,
    public val sliceIndex: Long,
    public val status: M3TtsSliceStatus,
)

@Serializable
public data class M3TtsQueueReportStatusData(
    public val snapshot: M3TtsQueueSnapshot,
)

@Serializable
public class M3EmptyParams

@Serializable
public data class M3TtsConfigGetData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val config: M3TtsConfigData? = null,
)

@Serializable
public data class M3TtsConfigData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val configId: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val engine: String? = null,
    public val rate: Long,
    public val pitch: Long,
    public val followSys: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val ratePercent: Long? = null,
)

@Serializable
public data class M3TtsConfigPutParams(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val engine: String? = null,
    public val rate: Long,
    public val pitch: Long,
    public val followSys: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val ratePercent: Long? = null,
)

@Serializable
public data class M3TtsConfigPutData(
    public val config: M3TtsConfigData,
)

@Serializable
public data class M3HttpTtsPutParams(
    public val id: Long,
    public val name: String,
    public val url: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentType: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val concurrentRate: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val loginUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val loginUi: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val header: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val jsLib: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val enabledCookieJar: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val loginCheckJs: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val lastUpdateTime: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val readerProfile: String? = null,
)

@Serializable
public data class M3HttpTtsPutData(
    public val tts: M3HttpTtsData,
)

@Serializable
public data class M3HttpTtsData(
    public val id: Long,
    public val name: String,
    public val url: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentType: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val concurrentRate: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val loginUrl: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val loginUi: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val header: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val jsLib: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val enabledCookieJar: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val loginCheckJs: String? = null,
    public val lastUpdateTime: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val readerProfile: String? = null,
)

@Serializable
public data class M3HttpTtsGetParams(
    public val id: Long,
)

@Serializable
public data class M3HttpTtsGetData(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val tts: M3HttpTtsData? = null,
)

@Serializable
public data class M3HttpTtsListData(
    public val items: List<M3HttpTtsData>,
)

@Serializable
public data class M3HttpTtsDeleteParams(
    public val id: Long,
)

@Serializable
public data class M3HttpTtsDeleteData(
    public val id: Long,
    public val deleted: Boolean,
)

@Serializable
public data class M3HttpTtsBuildRequestParams(
    public val id: Long,
    public val text: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val ratePercent: Long? = null,
)

@Serializable
public data class M3HttpTtsBuildRequestData(
    public val method: String,
    public val url: String,
    public val headers: Map<String, String>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val body: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val contentType: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val concurrentRate: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val playback: M3HttpTtsPlayback? = null,
)

@Serializable
public data class M3HttpTtsPlayback(
    public val format: M3HttpTtsPlaybackFormat,
    public val sampleRate: Long?,
    public val channels: M3HttpTtsPlaybackChannels?,
    @Required
    public val sampleFormat: M3HttpTtsPlaybackSampleFormat = M3HttpTtsPlaybackSampleFormat.S16LE,
    public val credentialRef: String?,
    public val credentialHeader: String?,
    public val credentialPrefix: String,
    public val rateApplied: Boolean,
    public val ratePercent: Long,
)

/** Wire values of M3HttpTtsPlaybackFormat. */
@Serializable
public enum class M3HttpTtsPlaybackFormat(public val wireValue: String) {
    @SerialName("mp3") MP3("mp3"),
    @SerialName("wav") WAV("wav"),
    @SerialName("pcm") PCM("pcm"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3HttpTtsPlaybackFormat> =
            values().associateBy(M3HttpTtsPlaybackFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3HttpTtsPlaybackFormat? = BY_WIRE[value]
    }
}

@Serializable(with = M3HttpTtsPlaybackChannelsSerializer::class)
public enum class M3HttpTtsPlaybackChannels(public val wireValue: Long) {
    V1(1L),
    V2(2L),
}

public object M3HttpTtsPlaybackChannelsSerializer : KSerializer<M3HttpTtsPlaybackChannels> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M3HttpTtsPlaybackChannels", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M3HttpTtsPlaybackChannels) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M3HttpTtsPlaybackChannels {
        val wire = decoder.decodeLong()
        return M3HttpTtsPlaybackChannels.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M3HttpTtsPlaybackChannels value: $wire")
    }
}

/** Wire values of M3HttpTtsPlaybackSampleFormat. */
@Serializable
public enum class M3HttpTtsPlaybackSampleFormat(public val wireValue: String) {
    @SerialName("s16le") S16LE("s16le"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3HttpTtsPlaybackSampleFormat> =
            values().associateBy(M3HttpTtsPlaybackSampleFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3HttpTtsPlaybackSampleFormat? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaTransferInputCompleteParams(
    public val operationId: Long,
    public val result: M3MangaTransferInputReceipt,
)

@Serializable
public data class M3MangaTransferInputReceipt(
    public val assetId: Long,
    public val operationId: Long,
    public val bytes: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val width: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val height: Long? = null,
)

@Serializable
public data class M3MangaTransferOutputCompleteParams(
    public val operationId: Long,
    public val result: M3MangaTransferOutputReceipt,
)

@Serializable
public data class M3MangaTransferOutputReceipt(
    public val consumed: Boolean,
    public val assetId: Long,
    public val bytes: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val preparedBytes: Long? = null,
)

@Serializable
public data class M3MangaResourceTransferHostRequest(
    @Required
    public val type: M3MangaResourceTransferHostRequestType = M3MangaResourceTransferHostRequestType.HOST_REQUEST,
    public val protocolVersion: Long,
    public val requestId: Long,
    public val operationId: Long,
    @Required
    public val capability: M3MangaResourceTransferHostRequestCapability = M3MangaResourceTransferHostRequestCapability.MANGA_RESOURCE_TRANSFER,
    public val params: M3MangaTransferStage,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val deliveryId: Long? = null,
)

/** Wire values of M3MangaResourceTransferHostRequestType. */
@Serializable
public enum class M3MangaResourceTransferHostRequestType(public val wireValue: String) {
    @SerialName("host.request") HOST_REQUEST("host.request"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaResourceTransferHostRequestType> =
            values().associateBy(M3MangaResourceTransferHostRequestType::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaResourceTransferHostRequestType? = BY_WIRE[value]
    }
}

/** Wire values of M3MangaResourceTransferHostRequestCapability. */
@Serializable
public enum class M3MangaResourceTransferHostRequestCapability(public val wireValue: String) {
    @SerialName("manga.resource.transfer") MANGA_RESOURCE_TRANSFER("manga.resource.transfer"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaResourceTransferHostRequestCapability> =
            values().associateBy(M3MangaResourceTransferHostRequestCapability::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaResourceTransferHostRequestCapability? = BY_WIRE[value]
    }
}

@Serializable(with = M3MangaTransferStageSerializer::class)
public sealed interface M3MangaTransferStage

public object M3MangaTransferStageSerializer : JsonContentPolymorphicSerializer<M3MangaTransferStage>(M3MangaTransferStage::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M3MangaTransferStage> =
        when ((element as? JsonObject)?.get("stage")?.jsonPrimitive?.content) {
            "input" -> M3MangaTransferInput.serializer()
            "output" -> M3MangaTransferOutput.serializer()
            "inspectInput" -> M3MangaTransferInspectInput.serializer()
            else -> throw SerializationException("Unknown M3MangaTransferStage kind")
        }
}

@Serializable
public data class M3MangaTransferInput(
    @Required
    public val stage: M3MangaTransferInputStage = M3MangaTransferInputStage.INPUT,
    public val inspectGraphics: Boolean,
    public val transferId: String,
    public val resourceRef: String,
    public val request: M3MangaTransferRequest,
    public val maxBytes: M3MangaTransferInputMaxBytes,
) : M3MangaTransferStage

/** Wire values of M3MangaTransferInputStage. */
@Serializable
public enum class M3MangaTransferInputStage(public val wireValue: String) {
    @SerialName("input") INPUT("input"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaTransferInputStage> =
            values().associateBy(M3MangaTransferInputStage::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaTransferInputStage? = BY_WIRE[value]
    }
}

@Serializable(with = M3MangaTransferRequestSerializer::class)
public sealed interface M3MangaTransferRequest

public object M3MangaTransferRequestSerializer : JsonContentPolymorphicSerializer<M3MangaTransferRequest>(M3MangaTransferRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M3MangaTransferRequest> {
        val fields = element as? JsonObject ?: throw SerializationException("Expected M3MangaTransferRequest object")
        val variants = listOfNotNull<DeserializationStrategy<M3MangaTransferRequest>>(
            if (fields.containsKey("url")) M3HostHttpRequest.serializer() else null,
            if (fields.containsKey("dataUri")) M3MangaTransferDataUri.serializer() else null,
        )
        return variants.singleOrNull() ?: throw SerializationException("Unknown or ambiguous M3MangaTransferRequest variant")
    }
}

@Serializable
public data class M3HostHttpRequest(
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
    public val retry: M3HostHttpRetryPolicy? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val usePlatformCookieJar: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val session: M3HostHttpSession? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val responseAsset: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val diagnostic: M3HostHttpDiagnostic? = null,
) : M3MangaTransferRequest

@Serializable
public data class M3HostHttpRetryPolicy(
    public val maxAttempts: Long,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val backoffMillis: Long? = null,
)

@Serializable
public data class M3HostHttpSession(
    public val id: String,
)

@Serializable
public data class M3HostHttpDiagnostic(
    public val traceId: String,
    public val requestId: Long,
    public val sourceId: String,
    public val stage: M3HostHttpDiagnosticStage,
)

/** Wire values of M3HostHttpDiagnosticStage. */
@Serializable
public enum class M3HostHttpDiagnosticStage(public val wireValue: String) {
    @SerialName("L2") L2("L2"),
    @SerialName("L3") L3("L3"),
    @SerialName("L4") L4("L4"),
    @SerialName("L5") L5("L5"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3HostHttpDiagnosticStage> =
            values().associateBy(M3HostHttpDiagnosticStage::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3HostHttpDiagnosticStage? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaTransferDataUri(
    public val dataUri: String,
) : M3MangaTransferRequest

@Serializable(with = M3MangaTransferInputMaxBytesSerializer::class)
public enum class M3MangaTransferInputMaxBytes(public val wireValue: Long) {
    V8388608(8388608L),
    V16777216(16777216L),
}

public object M3MangaTransferInputMaxBytesSerializer : KSerializer<M3MangaTransferInputMaxBytes> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M3MangaTransferInputMaxBytes", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M3MangaTransferInputMaxBytes) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M3MangaTransferInputMaxBytes {
        val wire = decoder.decodeLong()
        return M3MangaTransferInputMaxBytes.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M3MangaTransferInputMaxBytes value: $wire")
    }
}

@Serializable
public data class M3MangaTransferOutput(
    @Required
    public val stage: M3MangaTransferOutputStage = M3MangaTransferOutputStage.OUTPUT,
    public val graphicsPlan: M3MangaGraphicsPlan?,
    public val transferId: String,
    public val resourceRef: String,
    public val assetId: Long,
    public val operationId: Long,
    public val bytes: Long,
) : M3MangaTransferStage

/** Wire values of M3MangaTransferOutputStage. */
@Serializable
public enum class M3MangaTransferOutputStage(public val wireValue: String) {
    @SerialName("output") OUTPUT("output"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaTransferOutputStage> =
            values().associateBy(M3MangaTransferOutputStage::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaTransferOutputStage? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaGraphicsPlan(
    @SerialName("__readerMangaGraphicsPlan")
    public val readerMangaGraphicsPlan: Boolean,
    @SerialName("toJSON")
    public val toJson: M3Null,
    public val width: Long,
    public val height: Long,
    @Required
    public val format: M3MangaGraphicsPlanFormat = M3MangaGraphicsPlanFormat.JPEG,
    @Required
    public val quality: M3MangaGraphicsPlanQuality = M3MangaGraphicsPlanQuality.V90,
    @Required
    public val pixelFormat: M3MangaGraphicsPlanPixelFormat = M3MangaGraphicsPlanPixelFormat.RGB565,
    public val strips: List<M3MangaGraphicsPlanStripsItem>,
)

/** Wire values of M3MangaGraphicsPlanFormat. */
@Serializable
public enum class M3MangaGraphicsPlanFormat(public val wireValue: String) {
    @SerialName("jpeg") JPEG("jpeg"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaGraphicsPlanFormat> =
            values().associateBy(M3MangaGraphicsPlanFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaGraphicsPlanFormat? = BY_WIRE[value]
    }
}

@Serializable(with = M3MangaGraphicsPlanQualitySerializer::class)
public enum class M3MangaGraphicsPlanQuality(public val wireValue: Long) {
    V90(90L),
}

public object M3MangaGraphicsPlanQualitySerializer : KSerializer<M3MangaGraphicsPlanQuality> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M3MangaGraphicsPlanQuality", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M3MangaGraphicsPlanQuality) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M3MangaGraphicsPlanQuality {
        val wire = decoder.decodeLong()
        return M3MangaGraphicsPlanQuality.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M3MangaGraphicsPlanQuality value: $wire")
    }
}

/** Wire values of M3MangaGraphicsPlanPixelFormat. */
@Serializable
public enum class M3MangaGraphicsPlanPixelFormat(public val wireValue: String) {
    @SerialName("rgb565") RGB565("rgb565"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaGraphicsPlanPixelFormat> =
            values().associateBy(M3MangaGraphicsPlanPixelFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaGraphicsPlanPixelFormat? = BY_WIRE[value]
    }
}

@Serializable
public data class M3MangaGraphicsPlanStripsItem(
    public val sourceY: Long,
    public val targetY: Long,
    public val height: Long,
)

@Serializable
public data class M3MangaTransferInspectInput(
    @Required
    public val stage: M3MangaTransferInspectInputStage = M3MangaTransferInspectInputStage.INSPECT_INPUT,
    public val transferId: String,
    public val sha256: String,
    public val bytes: Long,
    @Required
    public val maxBytes: M3MangaTransferInspectInputMaxBytes = M3MangaTransferInspectInputMaxBytes.V16777216,
) : M3MangaTransferStage

/** Wire values of M3MangaTransferInspectInputStage. */
@Serializable
public enum class M3MangaTransferInspectInputStage(public val wireValue: String) {
    @SerialName("inspectInput") INSPECT_INPUT("inspectInput"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3MangaTransferInspectInputStage> =
            values().associateBy(M3MangaTransferInspectInputStage::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3MangaTransferInspectInputStage? = BY_WIRE[value]
    }
}

@Serializable(with = M3MangaTransferInspectInputMaxBytesSerializer::class)
public enum class M3MangaTransferInspectInputMaxBytes(public val wireValue: Long) {
    V16777216(16777216L),
}

public object M3MangaTransferInspectInputMaxBytesSerializer : KSerializer<M3MangaTransferInspectInputMaxBytes> {
    override val descriptor: SerialDescriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "M3MangaTransferInspectInputMaxBytes", kotlinx.serialization.descriptors.PrimitiveKind.LONG,
    )
    override fun serialize(encoder: Encoder, value: M3MangaTransferInspectInputMaxBytes) = encoder.encodeLong(value.wireValue)
    override fun deserialize(decoder: Decoder): M3MangaTransferInspectInputMaxBytes {
        val wire = decoder.decodeLong()
        return M3MangaTransferInspectInputMaxBytes.entries.firstOrNull { it.wireValue == wire }
            ?: throw SerializationException("Unknown M3MangaTransferInspectInputMaxBytes value: $wire")
    }
}

@Serializable
public data class M3ReadingEntryFirstFrameParams(
    public val sourceId: String,
    public val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val chapterIndex: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val positionContext: M3RemoteContentPositionContext? = null,
    public val windowScalarLimit: Long,
)

@Serializable
public data class M3RemoteContentPositionContext(
    public val bodyVersion: String,
    public val processingVersion: String,
    public val anchors: List<M3RemoteContentPositionAnchor>,
)

@Serializable
public data class M3RemoteContentPositionAnchor(
    public val id: String,
    public val offset: Long,
)

@Serializable(with = M3ReadingEntryFirstFrameDataSerializer::class)
public sealed interface M3ReadingEntryFirstFrameData

public object M3ReadingEntryFirstFrameDataSerializer : JsonContentPolymorphicSerializer<M3ReadingEntryFirstFrameData>(M3ReadingEntryFirstFrameData::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M3ReadingEntryFirstFrameData> =
        when ((element as? JsonObject)?.get("kind")?.jsonPrimitive?.content) {
            "ready" -> M3ReadingEntryFirstFrameReady.serializer()
            "unavailable" -> M3ReadingEntryFirstFrameUnavailable.serializer()
            else -> throw SerializationException("Unknown M3ReadingEntryFirstFrameData kind")
        }
}

@Serializable
public data class M3ReadingEntryFirstFrameReady(
    @Required
    public val kind: M3ReadingEntryFirstFrameReadyKind = M3ReadingEntryFirstFrameReadyKind.READY,
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val chapterTitle: String,
    public val content: String,
    public val blocks: List<M3ReadingDocumentBlockData>,
    public val positionScope: M3RemoteContentPositionScope,
    public val progress: M3ReadingProgressData?,
    public val pendingRestore: M3LocalPositionPendingRestoreData?,
    public val baseUrl: String?,
    public val contentFormatVersion: Long,
    public val contentRefreshRequired: Boolean,
    public val sourceCorrectionRequired: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imagePresentationVersion: String? = null,
    public val progressRevision: String,
    public val navigation: M3ReadingNavigation,
    public val documentWindow: M3ReadingEntryWindow,
) : M3ReadingEntryFirstFrameData

/** Wire values of M3ReadingEntryFirstFrameReadyKind. */
@Serializable
public enum class M3ReadingEntryFirstFrameReadyKind(public val wireValue: String) {
    @SerialName("ready") READY("ready"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3ReadingEntryFirstFrameReadyKind> =
            values().associateBy(M3ReadingEntryFirstFrameReadyKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3ReadingEntryFirstFrameReadyKind? = BY_WIRE[value]
    }
}

@Serializable(with = M3ReadingDocumentBlockDataSerializer::class)
public sealed interface M3ReadingDocumentBlockData

public object M3ReadingDocumentBlockDataSerializer : JsonContentPolymorphicSerializer<M3ReadingDocumentBlockData>(M3ReadingDocumentBlockData::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<M3ReadingDocumentBlockData> =
        when ((element as? JsonObject)?.get("kind")?.jsonPrimitive?.content) {
            "text" -> M3ReadingDocumentBlockDataText.serializer()
            "image" -> M3ReadingDocumentBlockDataImage.serializer()
            else -> throw SerializationException("Unknown M3ReadingDocumentBlockData kind")
        }
}

@Serializable
public data class M3ReadingDocumentBlockDataText(
    @Required
    public val kind: M3ReadingDocumentBlockDataTextKind = M3ReadingDocumentBlockDataTextKind.TEXT,
    public val text: String,
    public val startScalar: Long,
    public val endScalar: Long,
) : M3ReadingDocumentBlockData

/** Wire values of M3ReadingDocumentBlockDataTextKind. */
@Serializable
public enum class M3ReadingDocumentBlockDataTextKind(public val wireValue: String) {
    @SerialName("text") TEXT("text"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3ReadingDocumentBlockDataTextKind> =
            values().associateBy(M3ReadingDocumentBlockDataTextKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3ReadingDocumentBlockDataTextKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M3ReadingDocumentBlockDataImage(
    @Required
    public val kind: M3ReadingDocumentBlockDataImageKind = M3ReadingDocumentBlockDataImageKind.IMAGE,
    public val source: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imageWidthBasisPoints: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imageIntrinsicWidth: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val imageIntrinsicHeight: Long? = null,
    public val startScalar: Long,
    public val endScalar: Long,
) : M3ReadingDocumentBlockData

/** Wire values of M3ReadingDocumentBlockDataImageKind. */
@Serializable
public enum class M3ReadingDocumentBlockDataImageKind(public val wireValue: String) {
    @SerialName("image") IMAGE("image"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3ReadingDocumentBlockDataImageKind> =
            values().associateBy(M3ReadingDocumentBlockDataImageKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3ReadingDocumentBlockDataImageKind? = BY_WIRE[value]
    }
}

@Serializable
public data class M3RemoteContentPositionScope(
    public val sourceId: String,
    public val bookId: String,
    public val chapterIndex: Long,
    public val bodyVersion: String,
    public val processingVersion: String,
)

@Serializable
public data class M3ReadingProgressData(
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
public data class M3ReadingNavigation(
    public val revision: String,
    public val chapterCount: Long,
    public val readableChapterCount: Long,
    public val current: M3ReadingCatalogChapter,
    public val before: List<M3ReadingCatalogChapter>,
    public val after: List<M3ReadingCatalogChapter>,
)

@Serializable
public data class M3ReadingCatalogChapter(
    public val index: Long,
    public val position: Long,
    public val readablePosition: Long?,
    public val title: String,
    public val navigable: Boolean,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val level: Long? = null,
)

@Serializable
public data class M3ReadingEntryWindow(
    public val startScalar: Long,
    public val endScalar: Long,
    public val totalScalars: Long,
    public val requestedScalar: Long,
)

@Serializable
public data class M3ReadingEntryFirstFrameUnavailable(
    @Required
    public val kind: M3ReadingEntryFirstFrameUnavailableKind = M3ReadingEntryFirstFrameUnavailableKind.UNAVAILABLE,
    public val sourceId: String,
    public val bookId: String,
    public val reason: String,
) : M3ReadingEntryFirstFrameData

/** Wire values of M3ReadingEntryFirstFrameUnavailableKind. */
@Serializable
public enum class M3ReadingEntryFirstFrameUnavailableKind(public val wireValue: String) {
    @SerialName("unavailable") UNAVAILABLE("unavailable"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M3ReadingEntryFirstFrameUnavailableKind> =
            values().associateBy(M3ReadingEntryFirstFrameUnavailableKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M3ReadingEntryFirstFrameUnavailableKind? = BY_WIRE[value]
    }
}

public object ReaderM4 {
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
}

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
    @Required
    public val format: M4RuntimeStorageBackupCreateDataFormat = M4RuntimeStorageBackupCreateDataFormat.LIBRARY47,
    public val schemaUserVersion: Long,
    public val bytes: Long,
)

/** Wire values of M4RuntimeStorageBackupCreateDataFormat. */
@Serializable
public enum class M4RuntimeStorageBackupCreateDataFormat(public val wireValue: String) {
    @SerialName("library47") LIBRARY47("library47"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4RuntimeStorageBackupCreateDataFormat> =
            values().associateBy(M4RuntimeStorageBackupCreateDataFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4RuntimeStorageBackupCreateDataFormat? = BY_WIRE[value]
    }
}

@Serializable
public data class M4RuntimeStorageBackupRestoreParams(
    public val backupId: String,
    public val expectedSha256: String,
)

@Serializable
public data class M4RuntimeStorageBackupRestoreData(
    public val backupId: String,
    public val sha256: String,
    @Required
    public val format: M4RuntimeStorageBackupRestoreDataFormat = M4RuntimeStorageBackupRestoreDataFormat.LIBRARY47,
    public val schemaUserVersion: Long,
    public val restored: Boolean,
    public val revokedResourceGrants: Long,
    public val resourceEvidenceRequiringValidation: Long,
)

/** Wire values of M4RuntimeStorageBackupRestoreDataFormat. */
@Serializable
public enum class M4RuntimeStorageBackupRestoreDataFormat(public val wireValue: String) {
    @SerialName("library47") LIBRARY47("library47"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, M4RuntimeStorageBackupRestoreDataFormat> =
            values().associateBy(M4RuntimeStorageBackupRestoreDataFormat::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): M4RuntimeStorageBackupRestoreDataFormat? = BY_WIRE[value]
    }
}
