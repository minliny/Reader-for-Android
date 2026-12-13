package io.reader.rebuild.features.settings

import com.reader.core.protocol.M4RuntimeStorageBackupCreateDataFormat
import com.reader.core.protocol.M4RuntimeStorageBackupCreateDataSchemaUserVersion
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreDataFormat
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreDataSchemaUserVersion
import kotlinx.serialization.json.JsonElement
import org.json.JSONArray
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.security.MessageDigest

internal object ReaderM4Json {
    private val base64 = Regex("[A-Za-z0-9+/]*={0,2}")

    fun parseObject(raw: String, error: String): JSONObject =
        try { JSONObject(raw) } catch (_: Exception) { throw ReaderM4ValidationException(error) }

    fun requireOnly(value: JSONObject, required: Set<String>, optional: Set<String> = emptySet()) {
        val actual = value.keys().asSequence().toSet()
        if (!actual.containsAll(required) || !(required + optional).containsAll(actual)) {
            throw ReaderM4ValidationException("JSON_FIELDS")
        }
    }

    fun requireObject(value: JSONObject, field: String): JSONObject =
        optionalObject(value, field) ?: throw ReaderM4ValidationException("JSON_OBJECT: $field")

    fun optionalObject(value: JSONObject, field: String): JSONObject? {
        if (!value.has(field) || value.isNull(field)) return null
        return value.opt(field) as? JSONObject ?: throw ReaderM4ValidationException("JSON_OBJECT: $field")
    }

    fun requireArray(value: JSONObject, field: String): JSONArray {
        if (!value.has(field) || value.isNull(field)) throw ReaderM4ValidationException("JSON_ARRAY: $field")
        return value.opt(field) as? JSONArray ?: throw ReaderM4ValidationException("JSON_ARRAY: $field")
    }

    fun optionalArray(value: JSONObject, field: String): JSONArray? {
        if (!value.has(field) || value.isNull(field)) return null
        return value.opt(field) as? JSONArray ?: throw ReaderM4ValidationException("JSON_ARRAY: $field")
    }

    fun requireString(value: JSONObject, field: String, min: Int, max: Int): String {
        val actual = optionalString(value, field, min, max)
            ?: throw ReaderM4ValidationException("JSON_STRING: $field")
        return actual
    }

    fun optionalString(value: JSONObject, field: String, min: Int, max: Int): String? {
        if (!value.has(field) || value.isNull(field)) return null
        val actual = value.opt(field) as? String ?: throw ReaderM4ValidationException("JSON_STRING: $field")
        if (actual.length !in min..max) throw ReaderM4ValidationException("JSON_STRING_BOUNDS: $field")
        return actual
    }

    fun requireInt(value: JSONObject, field: String): Int {
        val actual = integralLong(value, field)
        if (actual !in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) {
            throw ReaderM4ValidationException("JSON_INT: $field")
        }
        return actual.toInt()
    }

    fun requireLong(value: JSONObject, field: String, min: Long, max: Long): Long {
        val actual = integralLong(value, field)
        if (actual !in min..max) {
            throw ReaderM4ValidationException("JSON_LONG: $field")
        }
        return actual
    }

    fun optionalBoolean(value: JSONObject, field: String): Boolean? {
        if (!value.has(field) || value.isNull(field)) return null
        return value.opt(field) as? Boolean ?: throw ReaderM4ValidationException("JSON_BOOLEAN: $field")
    }

    fun requireHash(value: JSONObject, field: String): String =
        requireString(value, field, 64, 64).also {
            if (!READER_M4_HASH.matches(it)) throw ReaderM4ValidationException("JSON_HASH: $field")
        }

    private fun requireBoolean(value: JSONObject, field: String): Boolean =
        optionalBoolean(value, field) ?: throw ReaderM4ValidationException("JSON_BOOLEAN: $field")

    fun parseIdentity(raw: String): ReaderM4LibraryIdentity {
        val value = parseObject(raw, "LIBRARY_IDENTITY_JSON")
        requireOnly(value, setOf("schemaVersion", "libraryId", "writerInstanceId"))
        if (requireInt(value, "schemaVersion") != 1) throw ReaderM4ValidationException("LIBRARY_IDENTITY_SCHEMA")
        val libraryId = optionalString(value, "libraryId", 32, 32)
        val writer = optionalString(value, "writerInstanceId", 64, 64)
        if ((libraryId == null) != (writer == null)) {
            throw ReaderM4ValidationException("LIBRARY_IDENTITY_PAIR")
        }
        if (libraryId != null && !READER_M4_BACKUP_ID.matches(libraryId)) {
            throw ReaderM4ValidationException("LIBRARY_IDENTITY_ID")
        }
        if (writer != null && !READER_M4_HASH.matches(writer)) {
            throw ReaderM4ValidationException("LIBRARY_IDENTITY_WRITER")
        }
        return ReaderM4LibraryIdentity(libraryId, writer)
    }

    fun parseExportEnvelope(bytes: ByteArray): ReaderM4ExportEnvelope {
        if (bytes.isEmpty() || bytes.size > READER_M4_MAX_PACKAGE_BYTES) {
            throw ReaderM4ValidationException("EXPORT_OUTPUT_BOUNDS")
        }
        val value = parseObject(decodeUtf8(bytes), "EXPORT_OUTPUT_JSON")
        requireOnly(value, setOf("schemaVersion", "scope", "content", "packageSha256", "localOriginals"),
            setOf("byteLength", "format", "version"))
        if (requireInt(value, "schemaVersion") != 1) throw ReaderM4ValidationException("EXPORT_OUTPUT_SCHEMA")
        if (requireString(value, "scope", 1, 64) != "coreLibraryMetadata") {
            throw ReaderM4ValidationException("EXPORT_OUTPUT_SCOPE")
        }
        if (value.has("format") && requireString(value, "format", 1, 64) != "reader.library.package") {
            throw ReaderM4ValidationException("EXPORT_OUTPUT_FORMAT")
        }
        if (value.has("version") && requireInt(value, "version") != 2) {
            throw ReaderM4ValidationException("EXPORT_OUTPUT_VERSION")
        }
        val content = requireString(value, "content", 1, READER_M4_MAX_PACKAGE_BYTES)
        val contentBytes = encodeUtf8(content)
        if (contentBytes.size > READER_M4_MAX_PACKAGE_BYTES) {
            throw ReaderM4ValidationException("EXPORT_CONTENT_BOUNDS")
        }
        val expectedHash = requireHash(value, "packageSha256")
        val actualHash = sha256(contentBytes)
        if (actualHash != expectedHash) throw ReaderM4ValidationException("EXPORT_CONTENT_HASH")
        if (value.has("byteLength") && requireLong(value, "byteLength", 1, READER_M4_MAX_PACKAGE_BYTES.toLong()) != contentBytes.size.toLong()) {
            throw ReaderM4ValidationException("EXPORT_CONTENT_BYTES")
        }
        return ReaderM4ExportEnvelope(
            content = content,
            contentBytes = contentBytes,
            packageSha256 = actualHash,
            header = validateV2(content),
            localOriginals = parseCoverage(optionalArray(value, "localOriginals")),
        )
    }

    fun parsePortableSnapshot(value: JSONObject): ReaderM4PortableSnapshot {
        requireOnly(value, setOf("format", "version", "content", "packageSha256", "byteLength"))
        if (requireString(value, "format", 1, 64) != "reader.library.package" ||
            requireInt(value, "version") != 2) {
            throw ReaderM4ValidationException("PORTABLE_SNAPSHOT_PROFILE")
        }
        val content = requireString(value, "content", 1, READER_M4_MAX_PACKAGE_BYTES)
        val contentBytes = encodeUtf8(content)
        if (contentBytes.size > READER_M4_MAX_PACKAGE_BYTES) {
            throw ReaderM4ValidationException("PORTABLE_SNAPSHOT_BOUNDS")
        }
        val expectedHash = requireHash(value, "packageSha256")
        val actualHash = sha256(contentBytes)
        if (actualHash != expectedHash) {
            throw ReaderM4ValidationException("PORTABLE_SNAPSHOT_HASH")
        }
        val byteLength = requireLong(value, "byteLength", 1, READER_M4_MAX_PACKAGE_BYTES.toLong())
        if (byteLength != contentBytes.size.toLong()) {
            throw ReaderM4ValidationException("PORTABLE_SNAPSHOT_BYTES")
        }
        validateV2(content)
        return ReaderM4PortableSnapshot(content, contentBytes, actualHash, byteLength.toInt())
    }

    fun parseRollbackCapabilities(value: JSONObject): ReaderM4RollbackCapabilities {
        val storage = optionalObject(value, "storageFormat")
            ?: throw ReaderM4ValidationException("ROLLBACK_CAPABILITIES_MISSING")
        requireOnly(storage, setOf("format", "portableSnapshotSupported"), setOf("capabilities"))
        val capabilities = optionalObject(storage, "capabilities")
            ?: throw ReaderM4ValidationException("ROLLBACK_CAPABILITIES_MISSING")
        requireOnly(capabilities, setOf(
            "logicalExport", "logicalRestore", "legacyHostImport", "physicalBackup", "physicalRestore",
            "webdavConfigRestore", "activeLibrarySync", "logicalExportRequiresDataPreflight",
            "logicalRestoreRequiresCompleteCoverage", "resourceEvidenceOnly", "externalFilesIncluded",
        ))
        return ReaderM4RollbackCapabilities(
            physicalBackup = requireBoolean(capabilities, "physicalBackup"),
            physicalRestore = requireBoolean(capabilities, "physicalRestore"),
            logicalExport = requireBoolean(capabilities, "logicalExport"),
            logicalRestore = requireBoolean(capabilities, "logicalRestore"),
        )
    }

    fun validateV2(content: String): ReaderM4PackageHeader {
        val bytes = encodeUtf8(content)
        if (bytes.isEmpty() || bytes.size > READER_M4_MAX_PACKAGE_BYTES) {
            throw ReaderM4ValidationException("LIBRARY_PACKAGE_BOUNDS")
        }
        val value = parseObject(content, "LIBRARY_PACKAGE_JSON")
        requireOnly(value, setOf("format", "formatVersion", "header", "sealed"))
        if (requireString(value, "format", 1, 64) != "reader.library.package") {
            throw ReaderM4ValidationException("LIBRARY_PACKAGE_FORMAT")
        }
        if (requireInt(value, "formatVersion") != 2) throw ReaderM4ValidationException("LIBRARY_PACKAGE_VERSION")
        val header = requireObject(value, "header")
        requireOnly(header, setOf(
            "version", "scope", "projectionVersion", "createdAtUnixMillis", "producer",
            "metadataSchemaVersion", "configSchemaVersion", "hostCapture", "hostSchemaVersion",
            "resources",
        ))
        if (requireInt(header, "version") != 1) throw ReaderM4ValidationException("LIBRARY_HEADER_VERSION")
        if (requireString(header, "scope", 1, 64) != "coreLibraryMetadata") {
            throw ReaderM4ValidationException("LIBRARY_HEADER_SCOPE")
        }
        if (requireInt(header, "projectionVersion") != 1) {
            throw ReaderM4ValidationException("LIBRARY_HEADER_PROJECTION")
        }
        val createdAt = requireLong(header, "createdAtUnixMillis", 1, 9_007_199_254_740_991L)
        if (requireInt(header, "metadataSchemaVersion") !in 1..2 ||
            requireInt(header, "configSchemaVersion") !in 2..3) {
            throw ReaderM4ValidationException("LIBRARY_HEADER_SCHEMA")
        }
        if (requireString(header, "hostCapture", 1, 32) != "notSelected" ||
            !header.has("hostSchemaVersion") || !header.isNull("hostSchemaVersion") ||
            requireString(header, "resources", 1, 32) != "notIncluded") {
            throw ReaderM4ValidationException("LIBRARY_HEADER_PROFILE")
        }
        val producer = requireObject(header, "producer")
        requireOnly(producer, setOf("coreBuildVersion", "coreBuildId"))
        val version = requireString(producer, "coreBuildVersion", 1, 128)
        if (!version.all { it.isLetterOrDigit() || it in " .-_+" }) {
            throw ReaderM4ValidationException("LIBRARY_PRODUCER_VERSION")
        }
        val buildId = requireString(producer, "coreBuildId", 64, 64)
        if (!READER_M4_HASH.matches(buildId)) throw ReaderM4ValidationException("LIBRARY_PRODUCER_ID")
        val sealed = requireObject(value, "sealed")
        requireOnly(sealed, setOf("kdf", "iterations", "aead", "saltBase64", "nonceBase64", "ciphertextBase64"))
        if (requireString(sealed, "kdf", 1, 64) != "pbkdf2-hmac-sha256" ||
            requireInt(sealed, "iterations") != 600_000 ||
            requireString(sealed, "aead", 1, 64) != "aes-256-gcm") {
            throw ReaderM4ValidationException("LIBRARY_SEALED_PROFILE")
        }
        val salt = requireString(sealed, "saltBase64", 24, 24)
        val nonce = requireString(sealed, "nonceBase64", 16, 16)
        val ciphertext = requireString(sealed, "ciphertextBase64", 24, 22_369_624)
        if (!salt.matches(base64) || !nonce.matches(base64) || !ciphertext.matches(base64) ||
            salt.length % 4 != 0 || nonce.length % 4 != 0 || ciphertext.length % 4 != 0) {
            throw ReaderM4ValidationException("LIBRARY_SEALED_BASE64")
        }
        return ReaderM4PackageHeader(createdAt, version, buildId)
    }

    fun parseInspection(
        value: JSONObject,
        expectedSha256: String,
        expectedBytes: Int,
    ): ReaderM4InspectionReceipt {
        requireOnly(value, setOf(
            "format", "version", "packageSha256", "byteLength", "createdAtUnixMillis",
            "scope", "resourcesIncluded", "counts",
        ), setOf("localOriginals", "sourceLibraryId"))
        if (requireString(value, "format", 1, 64) != "reader.library.package" ||
            requireInt(value, "version") != 2 ||
            requireString(value, "scope", 1, 64) != "coreLibraryMetadata" ||
            optionalBoolean(value, "resourcesIncluded") != false) {
            throw ReaderM4ValidationException("INSPECT_PROFILE")
        }
        val sha = requireHash(value, "packageSha256")
        if (sha != expectedSha256) throw ReaderM4ValidationException("INSPECT_PACKAGE_HASH")
        val bytes = requireLong(value, "byteLength", 1, READER_M4_MAX_PACKAGE_BYTES.toLong())
        if (bytes != expectedBytes.toLong()) throw ReaderM4ValidationException("INSPECT_PACKAGE_BYTES")
        val createdAt = requireLong(value, "createdAtUnixMillis", 1, 9_007_199_254_740_991L)
        val source = optionalString(value, "sourceLibraryId", 32, 32)
        if (source != null && !READER_M4_BACKUP_ID.matches(source)) {
            throw ReaderM4ValidationException("INSPECT_SOURCE_LIBRARY")
        }
        return ReaderM4InspectionReceipt(
            packageSha256 = sha,
            byteLength = bytes.toInt(),
            createdAtUnixMillis = createdAt,
            counts = parseCounts(requireObject(value, "counts")),
            localOriginals = parseCoverage(optionalArray(value, "localOriginals")),
            sourceLibraryId = source,
        )
    }

    fun parseParentStatus(value: JSONObject, expectedOperation: String, expectedSha256: String): ReaderM4ParentStatus {
        requireOnly(value, setOf("operationId", "packageSha256", "status"))
        if (requireString(value, "operationId", 1, 100) != expectedOperation) {
            throw ReaderM4ValidationException("RESTORE_STATUS_OPERATION")
        }
        if (requireHash(value, "packageSha256") != expectedSha256) {
            throw ReaderM4ValidationException("RESTORE_STATUS_PACKAGE")
        }
        return ReaderM4ParentStatus.parse(requireString(value, "status", 1, 32))
    }

    fun parseApplyStatus(value: JSONObject, expectedOperation: String, expectedSha256: String): ReaderM4ParentStatus {
        val status = parseParentStatus(value, expectedOperation, expectedSha256)
        if (status == ReaderM4ParentStatus.MISSING) throw ReaderM4ValidationException("RESTORE_APPLY_STATUS")
        return status
    }

    fun isSupportedBackupStorage(formatWire: String, schemaUserVersion: Long): Boolean {
        val format = M4RuntimeStorageBackupCreateDataFormat.fromWire(formatWire) ?: return false
        val version = M4RuntimeStorageBackupCreateDataSchemaUserVersion.entries
            .firstOrNull { it.wireValue == schemaUserVersion } ?: return false
        return M4RuntimeStorageBackupRestoreDataFormat.fromWire(formatWire) != null &&
            M4RuntimeStorageBackupRestoreDataSchemaUserVersion.entries.any { it.wireValue == schemaUserVersion } &&
            format.wireValue == "library${version.wireValue}"
    }

    fun parseBackup(value: JSONObject): Pair<String, String> {
        requireOnly(value, setOf("backupId", "sha256", "bytes", "format", "schemaUserVersion"))
        val id = requireString(value, "backupId", 32, 32)
        if (!READER_M4_BACKUP_ID.matches(id)) throw ReaderM4ValidationException("BACKUP_ID")
        val sha = requireHash(value, "sha256")
        requireLong(value, "bytes", 1, Long.MAX_VALUE)
        if (!isSupportedBackupStorage(
                requireString(value, "format", 1, 16),
                requireLong(value, "schemaUserVersion", 1, Long.MAX_VALUE),
            )) {
            throw ReaderM4ValidationException("BACKUP_FORMAT")
        }
        return id to sha
    }

    fun parseRollback(value: JSONObject, expectedId: String, expectedSha256: String) {
        requireOnly(value, setOf(
            "restored", "backupId", "sha256", "format", "schemaUserVersion",
            "revokedResourceGrants", "resourceEvidenceRequiringValidation",
        ))
        if (optionalBoolean(value, "restored") != true ||
            requireString(value, "backupId", 32, 32) != expectedId ||
            requireHash(value, "sha256") != expectedSha256 ||
            !isSupportedBackupStorage(
                requireString(value, "format", 1, 16),
                requireLong(value, "schemaUserVersion", 1, Long.MAX_VALUE),
            )) {
            throw ReaderM4ValidationException("ROLLBACK_RECEIPT")
        }
        requireLong(value, "revokedResourceGrants", 0, Long.MAX_VALUE)
        requireLong(value, "resourceEvidenceRequiringValidation", 0, Long.MAX_VALUE)
    }

    fun originalJson(original: ReaderM4OriginalDescriptor): JSONObject = JSONObject()
        .put("schemaVersion", 1)
        .put("provenance", "rawBytes")
        .put("bookId", original.bookId)
        .put("sha256", original.sha256)
        .put("byteLength", original.byteLength)
        .put("sourceFormat", original.sourceFormat)
        .apply { original.fileName?.let { put("fileName", it) } }

    fun parseOriginal(value: JSONObject): ReaderM4OriginalDescriptor {
        requireOnly(value, setOf(
            "schemaVersion", "provenance", "bookId", "sha256", "byteLength", "sourceFormat",
        ), setOf("fileName"))
        if (requireInt(value, "schemaVersion") != 1 ||
            requireString(value, "provenance", 1, 32) != "rawBytes") {
            throw ReaderM4ValidationException("ORIGINAL_SCHEMA")
        }
        val sourceFormat = requireString(value, "sourceFormat", 1, 16)
        if (sourceFormat !in READER_M4_SOURCE_FORMATS) {
            throw ReaderM4ValidationException("ORIGINAL_FORMAT")
        }
        val fileName = optionalString(value, "fileName", 1, 1024)
        if (fileName != null && !safeOriginalFileName(fileName)) {
            throw ReaderM4ValidationException("ORIGINAL_FILE_NAME")
        }
        return ReaderM4OriginalDescriptor(
            bookId = requireString(value, "bookId", 1, 8192),
            sha256 = requireHash(value, "sha256"),
            byteLength = requireLong(value, "byteLength", 1, READER_M4_MAX_ORIGINAL_BYTES.toLong()),
            sourceFormat = sourceFormat,
            fileName = fileName,
        )
    }

    fun encodeUtf8(value: String): ByteArray = value.toByteArray(Charsets.UTF_8)

    fun decodeUtf8(bytes: ByteArray): String = try {
        Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes)).toString()
    } catch (_: Exception) {
        throw ReaderM4ValidationException("UTF8_REQUIRED")
    }

    fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it.toInt() and 255) }

    fun jsonStringArray(values: List<String>): String =
        values.joinToString(prefix = "[", postfix = "]", separator = ",") { quoteJsonString(it) }

    fun safeOriginalFileName(name: String): Boolean =
        name.isNotEmpty() && name != "." && name != ".." && name.trim() == name &&
            !name.contains('/') && !name.contains('\\') && name.none { it.isISOControl() }

    private fun quoteJsonString(value: String): String = buildString(value.length + 2) {
        append('"')
        value.forEach { character ->
            when (character) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\b' -> append("\\b")
                '\t' -> append("\\t")
                '\n' -> append("\\n")
                '\u000c' -> append("\\f")
                '\r' -> append("\\r")
                else -> if (character < ' ') append("\\u%04x".format(character.code)) else append(character)
            }
        }
        append('"')
    }

    private fun integralLong(value: JSONObject, field: String): Long {
        if (!value.has(field) || value.isNull(field)) throw ReaderM4ValidationException("JSON_NUMBER: $field")
        val actual = value.opt(field) as? Number ?: throw ReaderM4ValidationException("JSON_NUMBER: $field")
        return when (actual) {
            is Byte -> actual.toLong()
            is Short -> actual.toLong()
            is Int -> actual.toLong()
            is Long -> actual
            is java.math.BigInteger -> try {
                actual.longValueExact()
            } catch (_: ArithmeticException) {
                throw ReaderM4ValidationException("JSON_INTEGER: $field")
            }
            else -> {
                val converted = actual.toDouble()
                if (!converted.isFinite() || converted != kotlin.math.floor(converted) ||
                    converted < Long.MIN_VALUE.toDouble() || converted > Long.MAX_VALUE.toDouble()) {
                    throw ReaderM4ValidationException("JSON_INTEGER: $field")
                }
                converted.toLong()
            }
        }
    }

    private fun parseCounts(value: JSONObject): ReaderM4Counts {
        requireOnly(value, setOf(
            "books", "shelfEntries", "progressEntries", "historyEntries", "bookmarks",
            "highlights", "groups", "readRecords", "sources", "configurationEntries",
        ))
        return ReaderM4Counts(
            books = requireLong(value, "books", 0, Long.MAX_VALUE),
            shelfEntries = requireLong(value, "shelfEntries", 0, Long.MAX_VALUE),
            progressEntries = requireLong(value, "progressEntries", 0, Long.MAX_VALUE),
            historyEntries = requireLong(value, "historyEntries", 0, Long.MAX_VALUE),
            bookmarks = requireLong(value, "bookmarks", 0, Long.MAX_VALUE),
            highlights = requireLong(value, "highlights", 0, Long.MAX_VALUE),
            groups = requireLong(value, "groups", 0, Long.MAX_VALUE),
            readRecords = requireLong(value, "readRecords", 0, Long.MAX_VALUE),
            sources = requireLong(value, "sources", 0, Long.MAX_VALUE),
            configurationEntries = requireLong(value, "configurationEntries", 0, Long.MAX_VALUE),
        )
    }

    fun parseRollbackToken(value: JSONObject, binding: ReaderM4ResourceBinding): JSONObject {
        requireOnly(value, setOf("kind", "token"))
        if (requireString(value, "kind", 1, 32) != "localBook") {
            throw ReaderM4ValidationException("RESOURCE_ROLLBACK_TOKEN_KIND")
        }
        val token = requireObject(value, "token")
        requireOnly(token, setOf("transactionId", "journal"))
        if (requireString(token, "transactionId", 1, 256) != binding.childOperationId) {
            throw ReaderM4ValidationException("RESOURCE_ROLLBACK_TOKEN_TRANSACTION")
        }
        requireObject(token, "journal")
        return JSONObject(value.toString())
    }

    fun parseCoverage(list: List<JsonElement>?): List<ReaderM4OriginalCoverage> {
        if (list == null) return emptyList()
        val array = JSONArray()
        list.forEach { element ->
            val row = try {
                JSONObject(element.toString())
            } catch (_: Exception) {
                throw ReaderM4ValidationException("ORIGINAL_COVERAGE_ROW")
            }
            array.put(row)
        }
        return parseCoverage(array)
    }

    private fun parseCoverage(array: JSONArray?): List<ReaderM4OriginalCoverage> {
        if (array == null) return emptyList()
        if (array.length() > 10_000) throw ReaderM4ValidationException("ORIGINAL_COVERAGE_COUNT")
        val seen = mutableSetOf<String>()
        return (0 until array.length()).map { index ->
            val row = array.opt(index) as? JSONObject ?: throw ReaderM4ValidationException("ORIGINAL_COVERAGE_ROW")
            requireOnly(row, setOf("bookId", "original"))
            val bookId = requireString(row, "bookId", 1, 8192)
            if (!seen.add(bookId)) throw ReaderM4ValidationException("ORIGINAL_COVERAGE_DUPLICATE")
            val original = if (row.isNull("original")) null else parseOriginal(requireObject(row, "original"))
            if (original != null && original.bookId != bookId) {
                throw ReaderM4ValidationException("ORIGINAL_COVERAGE_BOOK")
            }
            ReaderM4OriginalCoverage(bookId, original)
        }
    }
}
