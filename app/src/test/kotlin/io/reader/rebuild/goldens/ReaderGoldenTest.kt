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
class ReaderGoldenTest {
    @Test fun productScenesMatchReviewedPixels() {
        GoldenModeContract.requireVerifyMode(
            System.getenv(GOLDEN_ENV_CANDIDATES),
            System.getProperty(GOLDEN_PROP_MODE),
        )
        val scenes = GoldenModeContract.allScenes()
        val baseline = File("src/test/resources/goldens")
        val pins = GoldenModeContract.readPins()
        val pngIds = baseline.listFiles().orEmpty()
            .filter { file -> file.extension == "png" }
            .map(File::nameWithoutExtension)
            .toSet()
        val recorded = GoldenModeContract.decodeVerifiedManifest(
            manifestText = File(baseline, "manifest.json").readText(),
            expectedPins = pins,
            expectedRuntime = GOLDEN_RUNTIME,
            expectedRendering = GOLDEN_RENDERING,
            expectedSceneIds = scenes.map(AndroidGoldenScene::id),
            baselinePngIds = pngIds,
        )
        val output = scenes.map { scene ->
            val image = AndroidGoldenRenderer.capture(scene)
            try {
                val file = File(baseline, "${scene.id}.png")
                AndroidGoldenRenderer.compare(scene.id, image, file)
                val entry = GoldenModeContract.entryFor(scene, image, file)
                check(entry == recorded.scenes.single { it.id == scene.id }) {
                    "${scene.id}: manifest sample, environment or SHA-256 drift"
                }
                println(GoldenModeContract.formatVerifiedLine(entry))
                entry
            } finally {
                image.recycle()
            }
        }
        println(GoldenModeContract.formatVerifiedTotal(output.size))
    }
}
