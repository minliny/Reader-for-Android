package io.reader.rebuild.host.network

import com.reader.core.ReaderCoreRuntime
import com.reader.core.protocol.M2HostErrorPhase
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

internal data class EncodedHttpBody(
    val bytes: ByteArray,
    val contentType: String?,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EncodedHttpBody) return false
        return bytes.contentEquals(other.bytes) && contentType == other.contentType
    }

    override fun hashCode(): Int = 31 * bytes.contentHashCode() + (contentType?.hashCode() ?: 0)
}

internal object HttpRequestBody {
    private val objectKeys = setOf("fields", "files")
    private val fileKeys = setOf("fieldName", "filename", "contentType", "data", "filePath")
    private val hexDigits = "0123456789ABCDEF".toCharArray()

    /** Encodes Core's `HttpBody` wire model into bounded request bytes and optional Content-Type override. */
    fun encode(body: JsonElement?, charset: String, limit: Long = HTTP_BYTES): EncodedHttpBody? {
        require(limit > 0)
        return when (body) {
            null, JsonNull -> null
            is JsonPrimitive -> {
                if (!body.isString) throw invalidRequest("Unsupported HTTP request body")
                EncodedHttpBody(encodeCoreText(body.content, charset, limit), null)
            }
            is JsonObject -> encodeObject(body, charset, limit)
            else -> throw invalidRequest("Unsupported HTTP request body")
        }
    }

    private fun encodeObject(body: JsonObject, charset: String, limit: Long): EncodedHttpBody {
        if (body.isEmpty() || !body.keys.all { it in objectKeys }) {
            throw invalidRequest("Unsupported HTTP request body object")
        }
        val filesElement = body["files"]
        val fieldsElement = body["fields"]
        if (filesElement == null) {
            val fields = parseFields(fieldsElement)
            return encodeForm(fields, charset, limit)
        }
        val fields = if (fieldsElement == null || fieldsElement is JsonNull) emptyList() else parseFields(fieldsElement)
        val files = parseFiles(filesElement, limit)
        return encodeMultipart(fields, files, charset, limit)
    }

    private fun parseFields(element: JsonElement?): List<Pair<String, String>> {
        val array = element as? JsonArray ?: throw invalidRequest("HTTP form fields must be an array")
        return array.map { entry ->
            val pair = entry as? JsonArray ?: throw invalidRequest("HTTP form field entry must be [name, value]")
            if (pair.size != 2) throw invalidRequest("HTTP form field entry must be [name, value]")
            val key = (pair[0] as? JsonPrimitive)?.takeIf { it.isString }?.content
                ?: throw invalidRequest("HTTP form field name must be a string")
            val value = (pair[1] as? JsonPrimitive)?.takeIf { it.isString }?.content
                ?: throw invalidRequest("HTTP form field value must be a string")
            key to value
        }
    }

    private fun encodeForm(fields: List<Pair<String, String>>, charset: String, limit: Long): EncodedHttpBody {
        val writer = BoundedWriter(limit, "HTTP form request body exceeds byte budget")
        fields.forEachIndexed { index, (name, value) ->
            if (index > 0) writer.writeByte('&'.code)
            writeFormEncoded(writer, encodeCoreTextWithinBudget(name, charset, writer))
            writer.writeByte('='.code)
            writeFormEncoded(writer, encodeCoreTextWithinBudget(value, charset, writer))
        }
        return EncodedHttpBody(writer.toByteArray(), "application/x-www-form-urlencoded; charset=$charset")
    }

    private fun writeFormEncoded(writer: BoundedWriter, raw: ByteArray) {
        for (byte in raw) {
            val unsigned = byte.toInt() and 0xFF
            val unreserved = unsigned in 'A'.code..'Z'.code ||
                unsigned in 'a'.code..'z'.code ||
                unsigned in '0'.code..'9'.code ||
                unsigned == '*'.code ||
                unsigned == '-'.code ||
                unsigned == '.'.code ||
                unsigned == '_'.code
            when {
                unreserved -> writer.writeByte(unsigned)
                unsigned == 0x20 -> writer.writeByte('+'.code)
                else -> {
                    writer.writeByte('%'.code)
                    writer.writeByte(hexDigits[(unsigned ushr 4) and 0xF].code)
                    writer.writeByte(hexDigits[unsigned and 0xF].code)
                }
            }
        }
    }

    private data class MultipartFile(
        val fieldName: String,
        val filename: String,
        val contentType: String,
        val data: ByteArray,
    )

    private fun parseFiles(element: JsonElement, limit: Long): List<MultipartFile> {
        val array = element as? JsonArray ?: throw invalidRequest("HTTP multipart files must be an array")
        return array.map { entry ->
            val obj = entry as? JsonObject ?: throw invalidRequest("HTTP multipart file entry must be an object")
            if (!obj.keys.all { it in fileKeys }) {
                throw invalidRequest("HTTP multipart file entry contains unsupported keys")
            }
            val filePath = obj["filePath"]
            if (filePath != null && filePath !is JsonNull) {
                if (filePath is JsonPrimitive && filePath.isString) {
                    throw NetworkHostFailure.denied("HTTP multipart file bytes must come from Core")
                }
                throw invalidRequest("HTTP multipart filePath must be a string")
            }
            val fieldName = requireSafeHeaderToken(obj["fieldName"], "fieldName", rejectQuotes = true)
            val filename = requireSafeHeaderToken(obj["filename"], "filename", rejectQuotes = true)
            val contentType = requireSafeHeaderToken(obj["contentType"], "contentType", rejectQuotes = false)
            val dataArray = obj["data"] as? JsonArray ?: throw invalidRequest("HTTP multipart file data must be an array")
            if (dataArray.size.toLong() > limit) {
                throw invalidRequest("HTTP multipart file data exceeds byte budget")
            }
            val bytes = ByteArray(dataArray.size)
            for (index in dataArray.indices) {
                val primitive = dataArray[index] as? JsonPrimitive
                    ?: throw invalidRequest("HTTP multipart file data must contain integers in 0..255")
                val value = if (!primitive.isString) primitive.content.toLongOrNull() else null
                if (value == null || value !in 0L..255L) {
                    throw invalidRequest("HTTP multipart file data must contain integers in 0..255")
                }
                bytes[index] = value.toInt().toByte()
            }
            MultipartFile(fieldName, filename, contentType, bytes)
        }
    }

    private fun encodeMultipart(
        fields: List<Pair<String, String>>,
        files: List<MultipartFile>,
        charset: String,
        limit: Long,
    ): EncodedHttpBody {
        val boundary = "ReaderBoundary-${UUID.randomUUID()}"
        val writer = BoundedWriter(limit, "HTTP multipart request body exceeds byte budget")
        for ((name, value) in fields) {
            rejectUnsafeHeaderChars(name, "fieldName", rejectQuotes = true)
            writer.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"$name\"\r\n\r\n".toByteArray(Charsets.UTF_8))
            writer.writeBytes(encodeCoreTextWithinBudget(value, charset, writer))
            writer.writeBytes("\r\n".toByteArray(Charsets.UTF_8))
        }
        for (file in files) {
            writer.writeBytes(
                ("--$boundary\r\nContent-Disposition: form-data; name=\"${file.fieldName}\"; " +
                    "filename=\"${file.filename}\"\r\nContent-Type: ${file.contentType}\r\n\r\n")
                    .toByteArray(Charsets.UTF_8),
            )
            writer.writeBytes(file.data)
            writer.writeBytes("\r\n".toByteArray(Charsets.UTF_8))
        }
        writer.writeBytes("--$boundary--\r\n".toByteArray(Charsets.UTF_8))
        return EncodedHttpBody(writer.toByteArray(), "multipart/form-data; boundary=$boundary")
    }

    private fun requireSafeHeaderToken(element: JsonElement?, field: String, rejectQuotes: Boolean): String {
        val value = (element as? JsonPrimitive)?.takeIf { it.isString }?.content
            ?: throw invalidRequest("HTTP multipart $field must be a string")
        rejectUnsafeHeaderChars(value, field, rejectQuotes)
        return value
    }

    private fun rejectUnsafeHeaderChars(value: String, field: String, rejectQuotes: Boolean) {
        if ('\r' in value || '\n' in value || (rejectQuotes && '"' in value)) {
            throw invalidRequest("HTTP multipart $field contains illegal control or quote characters")
        }
    }

    private fun encodeCoreTextWithinBudget(text: String, charset: String, writer: BoundedWriter): ByteArray {
        val remaining = writer.remaining()
        if (text.isNotEmpty() && remaining <= 0L) throw invalidRequest(writer.overflowMessage)
        val effectiveLimit = if (text.isEmpty()) maxOf(1L, remaining) else remaining
        return encodeCoreText(text, charset, effectiveLimit)
    }

    private fun encodeCoreText(text: String, charset: String, limit: Long): ByteArray =
        try {
            ReaderCoreRuntime.encodeText(text, charset, limit)
        } catch (_: Exception) {
            throw invalidRequest("Core refused request character encoding")
        }

    private fun invalidRequest(message: String): NetworkHostFailure =
        NetworkHostFailure.invalid(message, M2HostErrorPhase.REQUEST)

    private class BoundedWriter(private val limit: Long, val overflowMessage: String) {
        private val stream = ByteArrayOutputStream()
        private var count = 0L

        fun remaining(): Long = limit - count

        fun writeByte(byte: Int) {
            if (count + 1 > limit) throw invalidRequest(overflowMessage)
            stream.write(byte)
            count += 1
        }

        fun writeBytes(bytes: ByteArray) {
            if (bytes.size.toLong() > limit - count) throw invalidRequest(overflowMessage)
            stream.write(bytes)
            count += bytes.size.toLong()
        }

        fun toByteArray(): ByteArray = stream.toByteArray()
    }
}
