package io.reader.rebuild.goldens

import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "zh-rCN-w402dp-h700dp-port-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class ReaderGoldenCandidateRecorder {
    @Test fun generateCandidateGoldens() {
        val baseline = File("src/test/resources/goldens")
        val proposal = GoldenModeContract.requireCandidateDirectory(
            System.getenv(GOLDEN_ENV_CANDIDATES),
            System.getProperty(GOLDEN_PROP_MODE),
            baseline,
        )
        val scenes = GoldenModeContract.allScenes()
        val pins = GoldenModeContract.readPins()
        val output = scenes.map { scene ->
            val image = AndroidGoldenRenderer.capture(scene)
            try {
                val file = File(proposal, "${scene.id}.png")
                AndroidGoldenRenderer.save(image, file)
                val entry = GoldenModeContract.entryFor(scene, image, file)
                println(GoldenModeContract.formatCandidateLine(entry))
                entry
            } finally {
                image.recycle()
            }
        }
        File(proposal, "manifest.json").writeText(
            GoldenModeContract.encodeCandidateManifest(pins, GOLDEN_RUNTIME, GOLDEN_RENDERING, output),
        )
        File(proposal, "CANDIDATE_ONLY.txt").writeText(
            "mode=$GOLDEN_CANDIDATE_MODE\nverifiedBaseline=false\n" +
                "Candidate output is unreviewed and does not constitute pixel verification PASS.\n",
        )
        println(GoldenModeContract.formatCandidateTotal(output.size))
    }
}
