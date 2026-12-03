package io.reader.rebuild

import android.app.Instrumentation
import android.graphics.Point
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.delay
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

internal class M3ActivityUi(
    instrumentation: Instrumentation = InstrumentationRegistry.getInstrumentation(),
) {
    private val device = UiDevice.getInstance(instrumentation)

    suspend fun waitForText(text: String, timeoutMillis: Long = 20_000) {
        try {
            awaitNode("text=$text", timeoutMillis) { device.findObject(By.text(text)) }
        } catch (failure: TimeoutCancellationException) {
            println("M3_UI_WAIT_FAIL text=$text timeout=$timeoutMillis\n${dump()}")
            throw failure
        }
    }

    suspend fun waitForDescription(description: String, timeoutMillis: Long = 20_000) {
        awaitNode("description=$description", timeoutMillis) { device.findObject(By.desc(description)) }
    }

    suspend fun waitForDescriptionPrefix(prefix: String, timeoutMillis: Long = 20_000): String =
        awaitDescription("description prefix=$prefix", timeoutMillis) { it.startsWith(prefix) }

    suspend fun waitForDescriptionRegex(pattern: Regex, timeoutMillis: Long = 20_000): String =
        awaitDescription("description regex=${pattern.pattern}", timeoutMillis) { pattern.containsMatchIn(it) }

    suspend fun waitForTextGone(text: String, timeoutMillis: Long = 10_000) {
        await("text gone=$text", timeoutMillis) { device.findObject(By.text(text)) == null }
    }

    suspend fun waitForDescriptionGone(description: String, timeoutMillis: Long = 10_000) {
        await("description gone=$description", timeoutMillis) { device.findObject(By.desc(description)) == null }
    }

    suspend fun clickText(text: String) {
        clickObject(awaitNode("text=$text") { device.findObject(By.text(text)) }, "text=$text")
    }

    suspend fun clickDescription(description: String) {
        clickObject(awaitNode("description=$description") { device.findObject(By.desc(description)) },
            "description=$description")
    }

    suspend fun tapDescription(description: String) {
        clickObject(awaitNode("description=$description") { device.findObject(By.desc(description)) },
            "description=$description")
    }

    suspend fun pointForDescription(description: String): Point =
        awaitNode("description=$description") { device.findObject(By.desc(description)) }.visibleCenter

    fun tapPoint(point: Point) {
        println("M3_UI_TAP point=$point")
        check(device.click(point.x, point.y))
    }

    suspend fun setText(value: String) {
        val node = awaitNode("editable") { device.findObject(By.clazz("android.widget.EditText")) }
        node.click()
        node.setText(value)
    }

    suspend fun pressBack() {
        val acknowledged = device.pressBack()
        println("M3_UI_BACK acknowledged=$acknowledged")
        delay(750)
    }

    fun tapCenter(xFraction: Float = .5f, yFraction: Float = .55f) {
        check(device.click((device.displayWidth * xFraction).toInt(), (device.displayHeight * yFraction).toInt()))
    }

    fun swipeUp() {
        val x = device.displayWidth / 2
        check(device.swipe(x, (device.displayHeight * .72f).toInt(),
            x, (device.displayHeight * .28f).toInt(), 18))
    }

    fun dump(): String = ByteArrayOutputStream().use {
        device.dumpWindowHierarchy(it)
        it.toString(Charsets.UTF_8.name())
    }

    private suspend fun awaitDescription(
        label: String,
        timeoutMillis: Long,
        predicate: (String) -> Boolean,
    ): String = withTimeout(timeoutMillis) {
        while (true) {
            val candidates = runCatching {
                device.findObjects(By.descStartsWith("朗读状态：")).mapNotNull(UiObject2::getContentDescription) +
                    device.findObjects(By.descStartsWith("阅读页已载入："))
                        .mapNotNull(UiObject2::getContentDescription) +
                    device.findObjects(By.descStartsWith("漫画第 "))
                        .mapNotNull(UiObject2::getContentDescription)
            }.getOrDefault(emptyList())
            candidates.firstOrNull(predicate)?.let { return@withTimeout it }
            delay(75)
        }
        error("Unreachable")
    }

    private suspend fun awaitNode(
        label: String,
        timeoutMillis: Long = 20_000,
        predicate: () -> UiObject2?,
    ): UiObject2 = withTimeout(timeoutMillis) {
        while (true) {
            runCatching(predicate).getOrNull()?.let { return@withTimeout it }
            delay(75)
        }
        error("Unreachable")
    }

    private suspend fun await(
        label: String,
        timeoutMillis: Long,
        condition: () -> Boolean,
    ) {
        withTimeout(timeoutMillis) {
            while (!runCatching(condition).getOrDefault(false)) delay(75)
        }
    }

    private fun clickObject(node: UiObject2, label: String) {
        val bounds = node.visibleBounds
        println("M3_UI_TAP $label bounds=$bounds clickable=${node.isClickable} action=touch")
        check(device.click(bounds.exactCenterX().toInt(), bounds.exactCenterY().toInt()))
    }
}
