package io.reader.rebuild.goldens

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class GoldenModeContractTest {
    @get:Rule
    val temporary = TemporaryFolder()

    private val pins = GoldenPins(
        core = "43fef24073cef178bc05192cf82c51727e37139c",
        ui = "b26b4357112ec9707966dd562ce142e9ecaa2f75",
        harmony = "756a705881bb05725ff157491c3741c5d00417ec",
    )

    private val sampleEntry = GoldenEntry(
        id = "message-toast",
        referenceState = "前台宿主短提示",
        sample = "书签已保存",
        width = 402,
        height = 700,
        fontScale = 1.0f,
        theme = "day",
        platformDifference = "Android Material 3",
        pixelSHA256 = "0".repeat(64),
        pngSHA256 = "1".repeat(64),
    )

    @Test
    fun verifyModeRejectsCandidateEnvironmentAndMixedProperty() {
        GoldenModeContract.requireVerifyMode(null, null)
        GoldenModeContract.requireVerifyMode("   ", GOLDEN_VERIFY_MODE)
        GoldenModeContract.requireVerifyMode(null, "verify")

        assertThrows(IllegalStateException::class.java) {
            GoldenModeContract.requireVerifyMode("/tmp/candidates", null)
        }
        assertThrows(IllegalStateException::class.java) {
            GoldenModeContract.requireVerifyMode(null, GOLDEN_CANDIDATE_MODE)
        }
        assertThrows(IllegalStateException::class.java) {
            GoldenModeContract.requireVerifyMode(null, "candidate")
        }
    }

    @Test
    fun candidateModeRejectsMissingRelativeBaselineOrMixedVerifyProperty() {
        val baseline = temporary.newFolder("goldens")
        val target = temporary.newFolder("candidates")

        assertThrows(IllegalStateException::class.java) {
            GoldenModeContract.requireCandidateDirectory(null, null, baseline)
        }
        assertThrows(IllegalStateException::class.java) {
            GoldenModeContract.requireCandidateDirectory(target.absolutePath, GOLDEN_VERIFY_MODE, baseline)
        }
        assertThrows(IllegalStateException::class.java) {
            GoldenModeContract.requireCandidateDirectory(target.absolutePath, "verify", baseline)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GoldenModeContract.requireCandidateDirectory("relative/candidates", null, baseline)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GoldenModeContract.requireCandidateDirectory(baseline.absolutePath, null, baseline)
        }

        val resolved = GoldenModeContract.requireCandidateDirectory(target.absolutePath, GOLDEN_CANDIDATE_MODE, baseline)
        assertTrue(resolved.canonicalFile == target.canonicalFile)
    }

    @Test
    fun verifiedManifestDecoderRejectsCandidateManifest() {
        val candidateJson = GoldenModeContract.encodeCandidateManifest(
            pins = pins,
            runtime = GOLDEN_RUNTIME,
            rendering = GOLDEN_RENDERING,
            scenes = listOf(sampleEntry),
        )
        assertTrue(candidateJson.contains("\"mode\": \"$GOLDEN_CANDIDATE_MODE\""))
        assertTrue(candidateJson.contains("\"candidateOnly\": true"))
        assertTrue(candidateJson.contains("\"verifiedBaseline\": false"))

        assertThrows(IllegalStateException::class.java) {
            GoldenModeContract.decodeVerifiedManifest(
                manifestText = candidateJson,
                expectedPins = pins,
                expectedRuntime = GOLDEN_RUNTIME,
                expectedRendering = GOLDEN_RENDERING,
                expectedSceneIds = listOf("message-toast"),
                baselinePngIds = setOf("message-toast"),
            )
        }

        val reviewedJson = """
            {
              "pins": {"core": "${pins.core}", "ui": "${pins.ui}", "harmony": "${pins.harmony}"},
              "runtime": "$GOLDEN_RUNTIME",
              "rendering": "$GOLDEN_RENDERING",
              "scenes": [{
                "id": "message-toast",
                "referenceState": "前台宿主短提示",
                "sample": "书签已保存",
                "width": 402,
                "height": 700,
                "fontScale": 1.0,
                "theme": "day",
                "platformDifference": "Android Material 3",
                "pixelSHA256": "${"0".repeat(64)}",
                "pngSHA256": "${"1".repeat(64)}"
              }]
            }
        """.trimIndent()
        val decoded = GoldenModeContract.decodeVerifiedManifest(
            manifestText = reviewedJson,
            expectedPins = pins,
            expectedRuntime = GOLDEN_RUNTIME,
            expectedRendering = GOLDEN_RENDERING,
            expectedSceneIds = listOf("message-toast"),
            baselinePngIds = setOf("message-toast"),
        )
        assertTrue(decoded.scenes.single().id == "message-toast")
    }

    @Test
    fun outputMarkersStrictlySeparateCandidateFromVerifiedPass() {
        val verifiedLine = GoldenModeContract.formatVerifiedLine(sampleEntry)
        val verifiedTotal = GoldenModeContract.formatVerifiedTotal(34)
        val candidateLine = GoldenModeContract.formatCandidateLine(sampleEntry)
        val candidateTotal = GoldenModeContract.formatCandidateTotal(34)

        assertTrue(verifiedLine.startsWith("$GOLDEN_VERIFY_LINE_PREFIX "))
        assertTrue(verifiedLine.contains("mode=$GOLDEN_VERIFY_MODE") && verifiedLine.contains("verified=true"))
        assertFalse(verifiedLine.contains(GOLDEN_CANDIDATE_LINE_PREFIX) || verifiedLine.contains("verified=false"))

        assertTrue(verifiedTotal.startsWith("$GOLDEN_VERIFY_TOTAL_PREFIX="))
        assertTrue(verifiedTotal.contains("mode=$GOLDEN_VERIFY_MODE") && verifiedTotal.contains("verified=true"))

        assertTrue(candidateLine.startsWith("$GOLDEN_CANDIDATE_LINE_PREFIX "))
        assertTrue(candidateLine.contains("mode=$GOLDEN_CANDIDATE_MODE") && candidateLine.contains("verified=false"))
        assertFalse(candidateLine.contains(GOLDEN_VERIFY_LINE_PREFIX) || candidateLine.contains("verified=true"))

        assertTrue(candidateTotal.startsWith("$GOLDEN_CANDIDATE_TOTAL_PREFIX="))
        assertTrue(candidateTotal.contains("mode=$GOLDEN_CANDIDATE_MODE") && candidateTotal.contains("verified=false"))
        assertFalse(candidateTotal.contains(GOLDEN_VERIFY_TOTAL_PREFIX) || candidateTotal.contains("verified=true"))
    }
}
