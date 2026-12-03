package io.reader.rebuild.features.settings

import com.reader.core.protocol.ReaderProtocolJson
import java.io.File

internal const val READER_M4_MAX_SNAPSHOT_ARTIFACT_BYTES = 96 * 1024 * 1024

internal class ReaderM4PackageCache(appCacheDirectory: File) {
    val directory: File = File(appCacheDirectory, "reader-m4/backup").canonicalFile

    init {
        check(directory.mkdirs() || directory.isDirectory) { "PACKAGE_CACHE_DIRECTORY" }
        ReaderM4Files.requireInside(directory, appCacheDirectory)
    }

    fun fileFor(sha256: String): File {
        if (!READER_M4_HASH.matches(sha256)) throw ReaderM4ValidationException("PACKAGE_CACHE_HASH")
        return File(directory, "$sha256.reader.library.package").also {
            ReaderM4Files.requireInside(it, directory)
        }
    }

    fun store(bytes: ByteArray): File {
        if (bytes.isEmpty() || bytes.size > READER_M4_MAX_PACKAGE_BYTES) {
            throw ReaderM4ValidationException("PACKAGE_CACHE_BOUNDS")
        }
        val sha = ReaderM4Json.sha256(bytes)
        val target = fileFor(sha)
        if (target.exists()) {
            verify(target, sha)
            return target
        }
        ReaderM4Files.atomicWrite(target, bytes, READER_M4_MAX_PACKAGE_BYTES)
        verify(target, sha)
        target.setReadOnly()
        return target
    }

    fun readVerified(sha256: String): ByteArray {
        val file = fileFor(sha256)
        val bytes = ReaderM4Files.readBounded(file, READER_M4_MAX_PACKAGE_BYTES)
        if (ReaderM4Json.sha256(bytes) != sha256) throw ReaderM4ValidationException("PACKAGE_CACHE_HASH_MISMATCH")
        return bytes
    }

    fun verify(file: File, sha256: String) {
        ReaderM4Files.requireInside(file, directory)
        val bytes = ReaderM4Files.readBounded(file, READER_M4_MAX_PACKAGE_BYTES)
        if (ReaderM4Json.sha256(bytes) != sha256) throw ReaderM4ValidationException("PACKAGE_CACHE_HASH_MISMATCH")
    }
}

internal class ReaderM4StorageSnapshotCache(appCacheDirectory: File) {
    val directory: File = File(appCacheDirectory, "reader-m4/rollback").canonicalFile

    init {
        check(directory.mkdirs() || directory.isDirectory) { "SNAPSHOT_CACHE_DIRECTORY" }
        ReaderM4Files.requireInside(directory, appCacheDirectory)
    }

    fun store(export: ReaderM4StorageExportData): String {
        validate(export)
        val encoded = ReaderProtocolJson.encodeToString(
            ReaderM4StorageExportData.serializer(),
            export,
        ).toByteArray(Charsets.UTF_8)
        if (encoded.isEmpty() || encoded.size > READER_M4_MAX_SNAPSHOT_ARTIFACT_BYTES) {
            throw ReaderM4ValidationException("SNAPSHOT_CACHE_BOUNDS")
        }
        val sha = ReaderM4Json.sha256(encoded)
        val target = fileFor(sha)
        if (target.exists()) {
            verify(target, sha)
        } else {
            ReaderM4Files.atomicWrite(target, encoded, READER_M4_MAX_SNAPSHOT_ARTIFACT_BYTES)
            verify(target, sha)
            target.setReadOnly()
        }
        return sha
    }

    fun readVerified(sha256: String): ReaderM4StorageExportData {
        val file = fileFor(sha256)
        val bytes = ReaderM4Files.readBounded(file, READER_M4_MAX_SNAPSHOT_ARTIFACT_BYTES)
        if (ReaderM4Json.sha256(bytes) != sha256) {
            throw ReaderM4ValidationException("SNAPSHOT_CACHE_HASH_MISMATCH")
        }
        val export = ReaderProtocolJson.decodeFromString<ReaderM4StorageExportData>(
            ReaderM4Json.decodeUtf8(bytes),
        )
        validate(export)
        return export
    }

    private fun fileFor(sha256: String): File {
        if (!READER_M4_HASH.matches(sha256)) throw ReaderM4ValidationException("SNAPSHOT_CACHE_HASH")
        return File(directory, "$sha256.reader.storage.snapshot.json").also {
            ReaderM4Files.requireInside(it, directory)
        }
    }

    private fun verify(file: File, sha256: String) {
        ReaderM4Files.requireInside(file, directory)
        val bytes = ReaderM4Files.readBounded(file, READER_M4_MAX_SNAPSHOT_ARTIFACT_BYTES)
        if (ReaderM4Json.sha256(bytes) != sha256) {
            throw ReaderM4ValidationException("SNAPSHOT_CACHE_HASH_MISMATCH")
        }
    }

    private fun validate(export: ReaderM4StorageExportData) {
        val manifest = export.manifest
        val payload = export.payload.toByteArray(Charsets.UTF_8)
        if (manifest.schemaVersion <= 0 || manifest.exportedAt < 0 ||
            manifest.bytes <= 0 || !READER_M4_HASH.matches(manifest.checksum) ||
            payload.isEmpty() || payload.size.toLong() != manifest.bytes ||
            ReaderM4Json.sha256(payload) != manifest.checksum) {
            throw ReaderM4ValidationException("SNAPSHOT_MANIFEST")
        }
    }
}
