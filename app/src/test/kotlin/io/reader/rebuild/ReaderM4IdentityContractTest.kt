package io.reader.rebuild

import io.reader.rebuild.features.settings.ReaderM4Json
import io.reader.rebuild.features.settings.ReaderM4ValidationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ReaderM4IdentityContractTest {
    @Test
    fun canonicalCoreIdentityAcceptsSixtyFourCharacterWriterFingerprint() {
        val libraryId = "1".repeat(32)
        val writer = "a".repeat(64)

        val identity = ReaderM4Json.parseIdentity(
            """{"schemaVersion":1,"libraryId":"$libraryId","writerInstanceId":"$writer"}""",
        )

        assertEquals(libraryId, identity.libraryId)
        assertEquals(64, identity.writerInstanceId?.length)
        assertEquals(writer, identity.writerInstanceId)
    }

    @Test
    fun explicitAbsenceRequiresBothIdentityFieldsToBeNull() {
        val identity = ReaderM4Json.parseIdentity(
            """{"schemaVersion":1,"libraryId":null,"writerInstanceId":null}""",
        )

        assertNull(identity.libraryId)
        assertNull(identity.writerInstanceId)
        assertThrows(ReaderM4ValidationException::class.java) {
            ReaderM4Json.parseIdentity(
                """{"schemaVersion":1,"libraryId":null,"writerInstanceId":"${"a".repeat(64)}"}""",
            )
        }
    }

    @Test
    fun writerFingerprintMustBeExactlySixtyFourLowercaseHexCharacters() {
        assertThrows(ReaderM4ValidationException::class.java) {
            ReaderM4Json.parseIdentity(
                """{"schemaVersion":1,"libraryId":"${"1".repeat(32)}","writerInstanceId":"${"a".repeat(32)}"}""",
            )
        }
        assertThrows(ReaderM4ValidationException::class.java) {
            ReaderM4Json.parseIdentity(
                """{"schemaVersion":1,"libraryId":"${"1".repeat(32)}","writerInstanceId":"${"A".repeat(64)}"}""",
            )
        }
    }

    @Test
    fun emptyWriterFingerprintIsRejectedWithoutRelaxingBounds() {
        val failure = assertThrows(ReaderM4ValidationException::class.java) {
            ReaderM4Json.parseIdentity(
                """{"schemaVersion":1,"libraryId":"${"1".repeat(32)}","writerInstanceId":""}""",
            )
        }

        assertEquals("JSON_STRING_BOUNDS: writerInstanceId", failure.message)
    }
}
