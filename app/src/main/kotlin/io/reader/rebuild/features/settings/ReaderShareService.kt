package io.reader.rebuild.features.settings

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID

internal const val READER_M4_MAX_SHARE_FILE_BYTES = 64 * 1024 * 1024
internal const val READER_M4_MAX_SHARE_TEXT_BYTES = 16 * 1024 * 1024
internal const val READER_M4_SHARE_RETENTION_MILLIS = 24L * 60 * 60 * 1000

internal class ReaderShareService(
    appCacheDirectory: File,
    allowedSourceRoot: File? = null,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val cacheRoot = File(appCacheDirectory, "reader-m4/share").canonicalFile
    private val sourceRoot = allowedSourceRoot?.canonicalFile
    private val sensitiveSource = Regex(
        "(?i).*(\\.sqlite3?|\\.db|\\.db-wal|\\.db-shm|-wal|-shm|\\.journal)$",
    )

    init {
        check(cacheRoot.mkdirs() || cacheRoot.isDirectory) { "SHARE_CACHE_DIRECTORY" }
        pruneStaleCopies()
    }

    fun copyFile(
        source: File,
        displayName: String,
        extension: String? = null,
    ): ReaderM4ShareCopy {
        if (!source.isFile || source.length() !in 1..READER_M4_MAX_SHARE_FILE_BYTES.toLong()) {
            throw ReaderM4ValidationException("SHARE_SOURCE_BOUNDS")
        }
        val canonicalSource = source.canonicalFile
        sourceRoot?.let { ReaderM4Files.requireInside(canonicalSource, it) }
        if (sensitiveSource.matches(canonicalSource.name)) {
            throw ReaderM4ValidationException("SHARE_SOURCE_SENSITIVE")
        }
        val ext = extension
            ?: canonicalSource.name.substringAfterLast('.', "").takeIf { it.lowercase() in READER_M4_SHARE_EXTENSIONS }
            ?: displayName.substringAfterLast('.', "").takeIf { it.lowercase() in READER_M4_SHARE_EXTENSIONS }
            ?: throw ReaderM4ValidationException("SHARE_EXTENSION")
        val sourceExtension = canonicalSource.name.substringAfterLast('.', "").lowercase()
        if (extension != null && sourceExtension in READER_M4_SHARE_EXTENSIONS &&
            ReaderM4ShareNames.normalizedExtension(extension) != sourceExtension) {
            throw ReaderM4ValidationException("SHARE_EXTENSION_MISMATCH")
        }
        return publish(canonicalSource, displayName, ext) { input, output ->
            val buffer = ByteArray(64 * 1024)
            var count = 0L
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                if (read == 0) throw ReaderM4ValidationException("SHARE_SOURCE_STALLED")
                output.write(buffer, 0, read)
                count += read
            }
            if (count != canonicalSource.length()) throw ReaderM4ValidationException("SHARE_SOURCE_CHANGED")
        }
    }

    fun copyText(
        text: String,
        displayName: String = "shared.txt",
        extension: String = "txt",
    ): ReaderM4ShareCopy {
        val bytes = text.toByteArray(Charsets.UTF_8)
        if (bytes.size !in 1..READER_M4_MAX_SHARE_TEXT_BYTES) {
            throw ReaderM4ValidationException("SHARE_TEXT_BOUNDS")
        }
        val ext = ReaderM4ShareNames.normalizedExtension(extension)
        val directory = newDirectory()
        try {
            val target = target(directory, displayName, ext)
            ReaderM4Files.atomicWrite(target, bytes, READER_M4_MAX_SHARE_TEXT_BYTES)
            target.setReadOnly()
            return ReaderM4ShareCopy(target, directory, ReaderM4ShareNames.mimeType(ext))
        } catch (failure: Exception) {
            ReaderM4Files.deleteTree(directory)
            throw failure
        }
    }

    fun delete(copy: ReaderM4ShareCopy) {
        ReaderM4Files.requireInside(copy.directory, cacheRoot)
        ReaderM4Files.deleteTree(copy.directory)
    }

    private fun publish(
        source: File,
        displayName: String,
        extension: String,
        writer: (FileInputStream, FileOutputStream) -> Unit,
    ): ReaderM4ShareCopy {
        val ext = ReaderM4ShareNames.normalizedExtension(extension)
        val directory = newDirectory()
        try {
            val target = target(directory, displayName, ext)
            val temporary = File(directory, ".${target.name}.${UUID.randomUUID()}.part")
            ReaderM4Files.requireInside(temporary, directory)
            try {
                FileInputStream(source).use { input ->
                    FileOutputStream(temporary).use { output ->
                        writer(input, output)
                        output.fd.sync()
                    }
                }
                if (temporary.length() != source.length()) {
                    throw ReaderM4ValidationException("SHARE_COPY_IDENTITY")
                }
                check(temporary.renameTo(target)) { "SHARE_COPY_RENAME" }
                target.setReadOnly()
            } finally {
                if (temporary.exists()) temporary.delete()
            }
            return ReaderM4ShareCopy(target, directory, ReaderM4ShareNames.mimeType(ext))
        } catch (failure: Exception) {
            ReaderM4Files.deleteTree(directory)
            throw failure
        }
    }

    private fun newDirectory(): File {
        pruneStaleCopies()
        val directory = File(cacheRoot, "share-${UUID.randomUUID()}").canonicalFile
        ReaderM4Files.requireInside(directory, cacheRoot)
        check(directory.mkdirs() || directory.isDirectory) { "SHARE_COPY_DIRECTORY" }
        return directory
    }

    private fun pruneStaleCopies() {
        val cutoff = clock() - READER_M4_SHARE_RETENTION_MILLIS
        cacheRoot.listFiles().orEmpty()
            .filter { it.isDirectory && it.name.startsWith("share-") && it.lastModified() < cutoff }
            .forEach(ReaderM4Files::deleteTree)
    }

    private fun target(directory: File, displayName: String, extension: String): File {
        val name = ReaderM4ShareNames.safeName(displayName, extension)
        return File(directory, name).canonicalFile.also {
            ReaderM4Files.requireInside(it, directory)
            if (it.name != name) throw ReaderM4ValidationException("SHARE_NAME")
        }
    }
}
