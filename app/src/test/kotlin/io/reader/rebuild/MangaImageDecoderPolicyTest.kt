package io.reader.rebuild

import com.reader.core.protocol.M3MangaImageDecodeProfile
import com.reader.core.protocol.M3MangaImageDecodeProfileAllocationClass
import com.reader.core.protocol.M3MangaImageDecodeProfileFormat
import io.reader.rebuild.host.media.MANGA_FULL_FRAME_MAX_SOURCE_PIXELS
import io.reader.rebuild.host.media.MANGA_SCANLINE_MAX_SOURCE_PIXELS
import io.reader.rebuild.host.media.MangaImageDecoder
import org.junit.Assert.assertEquals
import org.junit.Test

class MangaImageDecoderPolicyTest {
    @Test
    fun scanlinePngAndJpegUseTwentyMillionPixelBudget() {
        assertEquals(
            MANGA_SCANLINE_MAX_SOURCE_PIXELS,
            MangaImageDecoder.sourcePixelLimit(
                M3MangaImageDecodeProfile(
                    format = M3MangaImageDecodeProfileFormat.PNG,
                    allocationClass = M3MangaImageDecodeProfileAllocationClass.SCANLINE,
                ),
            ),
        )
        assertEquals(
            MANGA_SCANLINE_MAX_SOURCE_PIXELS,
            MangaImageDecoder.sourcePixelLimit(
                M3MangaImageDecodeProfile(
                    format = M3MangaImageDecodeProfileFormat.JPEG,
                    allocationClass = M3MangaImageDecodeProfileAllocationClass.SCANLINE,
                ),
            ),
        )
    }

    @Test
    fun webpAndFullFrameAndInterlacedUseFullFramePixelBudget() {
        val fullFrameCases = listOf(
            M3MangaImageDecodeProfile(
                format = M3MangaImageDecodeProfileFormat.WEBP,
                allocationClass = M3MangaImageDecodeProfileAllocationClass.SCANLINE,
            ),
            M3MangaImageDecodeProfile(
                format = M3MangaImageDecodeProfileFormat.WEBP,
                allocationClass = M3MangaImageDecodeProfileAllocationClass.FULL_FRAME,
            ),
            M3MangaImageDecodeProfile(
                format = M3MangaImageDecodeProfileFormat.WEBP,
                allocationClass = M3MangaImageDecodeProfileAllocationClass.PNG_INTERLACED,
            ),
            M3MangaImageDecodeProfile(
                format = M3MangaImageDecodeProfileFormat.PNG,
                allocationClass = M3MangaImageDecodeProfileAllocationClass.PNG_INTERLACED,
            ),
            M3MangaImageDecodeProfile(
                format = M3MangaImageDecodeProfileFormat.PNG,
                allocationClass = M3MangaImageDecodeProfileAllocationClass.FULL_FRAME,
            ),
            M3MangaImageDecodeProfile(
                format = M3MangaImageDecodeProfileFormat.JPEG,
                allocationClass = M3MangaImageDecodeProfileAllocationClass.FULL_FRAME,
            ),
        )
        fullFrameCases.forEach { profile ->
            assertEquals(
                "Expected full-frame budget for $profile",
                MANGA_FULL_FRAME_MAX_SOURCE_PIXELS,
                MangaImageDecoder.sourcePixelLimit(profile),
            )
        }
        assertEquals(8_388_608L, MANGA_FULL_FRAME_MAX_SOURCE_PIXELS)
        assertEquals(20_000_000L, MANGA_SCANLINE_MAX_SOURCE_PIXELS)
    }
}
