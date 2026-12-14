package io.reader.rebuild.goldens

import android.graphics.Bitmap
import com.reader.core.protocol.ReaderProtocolJson
import java.io.File
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

internal const val GOLDEN_VERIFY_MODE = "verified-pixel-comparison"
internal const val GOLDEN_CANDIDATE_MODE = "candidate-generation"
internal const val GOLDEN_ENV_CANDIDATES = "READER_GOLDEN_CANDIDATES"
internal const val GOLDEN_PROP_MODE = "reader.golden.mode"
internal const val GOLDEN_VERIFY_LINE_PREFIX = "READER_GOLDEN_VERIFY"
internal const val GOLDEN_VERIFY_TOTAL_PREFIX = "READER_GOLDEN_VERIFY_TOTAL"
internal const val GOLDEN_CANDIDATE_LINE_PREFIX = "READER_GOLDEN_CANDIDATE"
internal const val GOLDEN_CANDIDATE_TOTAL_PREFIX = "READER_GOLDEN_CANDIDATE_TOTAL"
internal const val GOLDEN_RUNTIME = "Android API 35 / Robolectric 4.16.1 (MIT) / native Skia / zh-CN / mdpi"
internal const val GOLDEN_RENDERING =
    "Production Compose/View content, Android Canvas to 1x ARGB_8888, exact pixels and SHA-256. Approved Android capture differs from iOS by system chrome, layout engines and symbols."

@Serializable
internal data class GoldenPins(val core: String, val ui: String, val harmony: String)

@Serializable
internal data class GoldenEntry(
    val id: String,
    val referenceState: String,
    val sample: String,
    val width: Int,
    val height: Int,
    val fontScale: Float,
    val theme: String,
    val platformDifference: String,
    val pixelSHA256: String,
    val pngSHA256: String,
)

@Serializable
internal data class GoldenReviewedManifest(
    val pins: GoldenPins,
    val runtime: String,
    val rendering: String,
    val scenes: List<GoldenEntry>,
    val mode: String? = null,
    val candidateOnly: Boolean? = null,
    val verifiedBaseline: Boolean? = null,
)

@Serializable
internal data class GoldenCandidateManifest(
    val mode: String,
    val candidateOnly: Boolean,
    val verifiedBaseline: Boolean,
    val pins: GoldenPins,
    val runtime: String,
    val rendering: String,
    val scenes: List<GoldenEntry>,
)

internal object GoldenModeContract {
    private val manifestJson = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    fun allScenes(): List<AndroidGoldenScene> {
        val scenes = messageGoldenScenes() + localGoldenScenes() + onlineGoldenScenes() +
            sourceGoldenScenes() + m3GoldenScenes()
        check(scenes.map { it.id }.distinct().size == scenes.size) { "Duplicate golden scene ids" }
        return scenes
    }

    fun readPins(): GoldenPins {
        val pinsFile = File(requireNotNull(System.getProperty("reader.pins")) { "Missing reader.pins" })
        return ReaderProtocolJson.decodeFromString(pinsFile.readText())
    }

    fun requireVerifyMode(candidatesEnv: String?, modeProperty: String?) {
        check(candidatesEnv.isNullOrBlank()) {
            "$GOLDEN_ENV_CANDIDATES is set; candidate generation cannot execute or pass under verified pixel comparison"
        }
        check(modeProperty == null || modeProperty == GOLDEN_VERIFY_MODE || modeProperty == "verify") {
            "Mixed or invalid $GOLDEN_PROP_MODE='$modeProperty' for verified pixel comparison"
        }
    }

    fun requireCandidateDirectory(candidatesEnv: String?, modeProperty: String?, baselineDir: File): File {
        val raw = candidatesEnv?.takeIf { it.isNotBlank() }
            ?: error("Missing $GOLDEN_ENV_CANDIDATES for candidate generation")
        check(modeProperty == null || modeProperty == GOLDEN_CANDIDATE_MODE || modeProperty == "candidate") {
            "Mixed or invalid $GOLDEN_PROP_MODE='$modeProperty' for candidate generation"
        }
        val proposal = File(raw)
        require(proposal.isAbsolute && proposal.canonicalFile != baselineDir.canonicalFile) {
            "$GOLDEN_ENV_CANDIDATES must be an absolute path distinct from baseline $baselineDir"
        }
        return proposal
    }

    fun decodeVerifiedManifest(
        manifestText: String,
        expectedPins: GoldenPins,
        expectedRuntime: String,
        expectedRendering: String,
        expectedSceneIds: List<String>,
        baselinePngIds: Set<String>,
    ): GoldenReviewedManifest {
        val manifest = ReaderProtocolJson.decodeFromString<GoldenReviewedManifest>(manifestText)
        check(manifest.mode == null || manifest.mode == GOLDEN_VERIFY_MODE) {
            "Non-verified golden manifest mode '${manifest.mode}' cannot be used as an official baseline"
        }
        check(manifest.candidateOnly != true) {
            "Candidate-only golden manifest cannot be used as an official baseline"
        }
        check(manifest.verifiedBaseline != false) {
            "Unverified golden manifest cannot be used as an official baseline"
        }
        check(manifest.pins == expectedPins) {
            "Golden manifest pins ${manifest.pins} do not match expected pins $expectedPins"
        }
        check(manifest.runtime == expectedRuntime && manifest.rendering == expectedRendering) {
            "Golden manifest runtime/rendering metadata mismatch"
        }
        check(manifest.scenes.map(GoldenEntry::id) == expectedSceneIds) {
            "Golden manifest scene list mismatch"
        }
        check(baselinePngIds == expectedSceneIds.toSet()) {
            "Golden baseline PNG files do not match expected scene set"
        }
        return manifest
    }

    fun encodeCandidateManifest(
        pins: GoldenPins,
        runtime: String,
        rendering: String,
        scenes: List<GoldenEntry>,
    ): String = manifestJson.encodeToString(
        GoldenCandidateManifest(
            mode = GOLDEN_CANDIDATE_MODE,
            candidateOnly = true,
            verifiedBaseline = false,
            pins = pins,
            runtime = runtime,
            rendering = rendering,
            scenes = scenes,
        ),
    ) + "\n"

    fun entryFor(scene: AndroidGoldenScene, image: Bitmap, file: File): GoldenEntry = GoldenEntry(
        id = scene.id,
        referenceState = scene.state,
        sample = scene.sample,
        width = scene.width,
        height = scene.height,
        fontScale = scene.fontScale,
        theme = if (scene.night) "night" else "day",
        platformDifference = scene.difference,
        pixelSHA256 = AndroidGoldenRenderer.pixelSHA256(image),
        pngSHA256 = AndroidGoldenRenderer.sha256(file.readBytes()),
    )

    fun formatVerifiedLine(entry: GoldenEntry): String =
        "$GOLDEN_VERIFY_LINE_PREFIX mode=$GOLDEN_VERIFY_MODE verified=true id=${entry.id} " +
            "${entry.width}x${entry.height} fontScale=${entry.fontScale} theme=${entry.theme} pixel=${entry.pixelSHA256}"

    fun formatVerifiedTotal(count: Int): String =
        "$GOLDEN_VERIFY_TOTAL_PREFIX=$count mode=$GOLDEN_VERIFY_MODE verified=true"

    fun formatCandidateLine(entry: GoldenEntry): String =
        "$GOLDEN_CANDIDATE_LINE_PREFIX mode=$GOLDEN_CANDIDATE_MODE verified=false id=${entry.id} " +
            "${entry.width}x${entry.height} fontScale=${entry.fontScale} theme=${entry.theme} pixel=${entry.pixelSHA256}"

    fun formatCandidateTotal(count: Int): String =
        "$GOLDEN_CANDIDATE_TOTAL_PREFIX=$count mode=$GOLDEN_CANDIDATE_MODE verified=false"
}
