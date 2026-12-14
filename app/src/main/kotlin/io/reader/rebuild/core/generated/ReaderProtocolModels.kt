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

/** Every command method declared by reader-command.schema.json (263). */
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
    @SerialName("cache.storage.cleanup.operation.query") CACHE_STORAGE_CLEANUP_OPERATION_QUERY("cache.storage.cleanup.operation.query"),
    @SerialName("cache.storage.cleanup.operation.settle") CACHE_STORAGE_CLEANUP_OPERATION_SETTLE("cache.storage.cleanup.operation.settle"),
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
    @SerialName("import.transaction.query") IMPORT_TRANSACTION_QUERY("import.transaction.query"),
    @SerialName("library.package.export") LIBRARY_PACKAGE_EXPORT("library.package.export"),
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
    @SerialName("reading.progress.operation.query") READING_PROGRESS_OPERATION_QUERY("reading.progress.operation.query"),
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
    @SerialName("runtime.storage.backup.restore.status") RUNTIME_STORAGE_BACKUP_RESTORE_STATUS("runtime.storage.backup.restore.status"),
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
        "cache.storage.cleanup.operation.v1",
        "book.search.page-receipt.v1",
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
        "cache.storage.cleanup.operation.query" to "CacheStorageCleanupOperationReceipt",
        "cache.storage.cleanup.operation.settle" to "CacheStorageCleanupOperationReceipt",
        "cache.storage.summary" to "CacheStorageData",
        "chapter.content" to "ChapterContentData",
        "core.info" to "CoreInfoData",
        "import.transaction.query" to "ImportTransactionQueryData",
        "library.package.export" to "LibraryPackageExportData",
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
        "reading.progress.operation.query" to "ReadingProgressOperationQueryData",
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
        "runtime.storage.backup.restore.status" to "RuntimeStorageBackupRestoreStatusData",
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

/** Event envelopes from reader-event.schema.json. */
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

/** Kind of non-terminal command update. */
@Serializable
public enum class ReaderUpdateKind(public val wireValue: String) {
    @SerialName("bookChanged") BOOK_CHANGED("bookChanged"),
    @SerialName("downloadProgress") DOWNLOAD_PROGRESS("downloadProgress"),
    @SerialName("sourceChanged") SOURCE_CHANGED("sourceChanged"),
    ;
    public companion object {
        private val BY_WIRE: Map<String, ReaderUpdateKind> =
            values().associateBy(ReaderUpdateKind::wireValue)
        /** Returns null for a wire value outside the frozen v1 schema. */
        public fun fromWire(value: String): ReaderUpdateKind? = BY_WIRE[value]
    }
}

@Serializable
public data class ReaderUpdateEvent(
    public val deliveryId: Long? = null,
    public val protocolVersion: Int,
    public val requestId: Long,
    public val type: String = "update",
    public val kind: ReaderUpdateKind,
    public val data: JsonObject,
)

/** Event kinds declared by the schema: result, error, host.request, update. */
public object ReaderEventKinds {
    public val wires: List<String> = listOf("result", "error", "host.request", "update")
}

/** Storage format selection for a fresh runtime directory. */
@Serializable
public enum class ReaderFreshStorageFormat(public val wireValue: String) {
    @SerialName("library47") LIBRARY47("library47"),
    @SerialName("library48") LIBRARY48("library48"),
    @SerialName("library49") LIBRARY49("library49"),
    @SerialName("library50") LIBRARY50("library50"),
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
