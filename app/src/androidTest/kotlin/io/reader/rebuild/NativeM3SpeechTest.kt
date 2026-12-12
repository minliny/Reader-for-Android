package io.reader.rebuild

import android.app.Activity
import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Process
import android.os.Looper
import android.view.View
import androidx.activity.ComponentActivity
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.lifecycle.ViewModelProvider
import com.reader.core.protocol.M2HostHttpRequest
import com.reader.core.protocol.M2HostHttpResponse
import com.reader.core.protocol.BookshelfAddParams
import com.reader.core.protocol.BookshelfRemoveParams
import com.reader.core.protocol.M2BookTocParams
import com.reader.core.protocol.M2SourceDeleteParams
import com.reader.core.protocol.M2SourceImportParams
import com.reader.core.protocol.M3HttpTtsPutParams
import com.reader.core.protocol.M3TtsChapterRef
import com.reader.core.protocol.M3TtsQueueState
import com.reader.core.protocol.ReaderM3
import com.reader.core.protocol.ReaderM1
import com.reader.core.protocol.ReaderM2
import io.reader.rebuild.core.CoreRuntimeActor
import io.reader.rebuild.features.reading.ReaderSpeechEngine
import io.reader.rebuild.features.reading.ReadingStyle
import io.reader.rebuild.features.reading.SpeechChapter
import io.reader.rebuild.features.reading.SpeechSessionCoordinator
import io.reader.rebuild.features.reading.StaticLayoutReadingSurface
import io.reader.rebuild.features.reading.TextScalarMap
import io.reader.rebuild.features.reading.TextSurfaceChapter
import io.reader.rebuild.features.shell.ReaderActivity
import io.reader.rebuild.features.shell.ReaderActivityOwner
import io.reader.rebuild.host.media.ReaderSpeechSessionService
import io.reader.rebuild.host.media.SpeechAndMediaHost
import io.reader.rebuild.host.network.HTTP_BYTES
import io.reader.rebuild.host.network.readBounded
import io.reader.rebuild.host.storage.LibraryRuntime
import io.reader.rebuild.host.system.SystemSurfaceHost
import java.io.File
import java.util.UUID
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.Base64
import java.util.Locale
import java.util.concurrent.Executor
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NativeM3SpeechTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app = runner.targetContext
    private val application = app.applicationContext as Application
    private val args = InstrumentationRegistry.getArguments()

    @Test fun systemRangesDriveNativeHighlightAndMedia3Commands() = runBlocking {
        hosted({ error("The system driver does not send HTTP") }) { _, coordinator ->
            val words = "with several spoken words ".repeat(12).trimEnd()
            val content = "Hello 𠀀 and Café $words. Next sentence $words."
            val chapter = chapter("wave3-system", content)
            coordinator.start(chapter, "Native system speech", 0, ReaderSpeechEngine.System(Locale.US))
            val highlight = awaitValue { coordinator.currentHighlight(chapter.identity, chapter.bodyVersion, chapter.processingVersion) }
            val spoken = checkNotNull(TextScalarMap(content).substring(highlight.start, highlight.endExclusive))
            check(spoken.isNotBlank() && highlight.start < highlight.endExclusive)
            check(coordinator.currentHighlight(chapter.identity.copy(bookId = "another"), chapter.bodyVersion, chapter.processingVersion) == null)
            check(coordinator.currentHighlight(chapter.identity, "stale", chapter.processingVersion) == null)
            check(coordinator.currentHighlight(chapter.identity, chapter.bodyVersion, "other-processing") == null)
            val surface = StaticLayoutReadingSurface(app)
            surface.open(TextSurfaceChapter(content), highlight.start, ReadingStyle(fontSize = 18.0))
            verifyHighlightedPixels(surface, 520, 850, highlight)
            surface.reflow(ReadingStyle(fontSize = 23.0), highlight.start)
            verifyHighlightedPixels(surface, 660, 850, highlight)
            check(coordinator.currentHighlight(chapter.identity, chapter.bodyVersion, chapter.processingVersion) == highlight)
            surface.retire()
            connect().use { observer ->
                awaitValue { true.takeIf { observer.mediaMetadata.title == "Native system speech" && observer.playWhenReady } }
            }
            delay(150)
            check(coordinator.snapshot.value?.state == M3TtsQueueState.PLAYING)
            connect().use { controller ->
                awaitValue { true.takeIf { controller.mediaMetadata.title == "Native system speech" && controller.playWhenReady } }
                controller.pause()
                awaitValue { true.takeIf { coordinator.snapshot.value?.state == M3TtsQueueState.PAUSED && !controller.playWhenReady } }
                controller.play()
                awaitValue { true.takeIf { coordinator.snapshot.value?.state == M3TtsQueueState.PLAYING && controller.playWhenReady } }
                controller.seekToNext()
                awaitValue { true.takeIf { coordinator.snapshot.value?.currentSliceIndex == 1L && controller.canSeekPrevious } }
                controller.seekToPrevious()
                awaitValue { true.takeIf { coordinator.snapshot.value?.currentSliceIndex == 0L } }
                val replacement = chapter("wave3-system-replacement", content)
                coordinator.start(replacement, "Replacement speech owner", 0, ReaderSpeechEngine.System(Locale.US))
                awaitValue { coordinator.currentHighlight(replacement.identity, replacement.bodyVersion, replacement.processingVersion) }
                check(coordinator.currentHighlight(chapter.identity, chapter.bodyVersion, chapter.processingVersion) == null)
                awaitValue { true.takeIf { controller.mediaMetadata.title == "Replacement speech owner" && controller.playWhenReady } }
                coordinator.retire()
                awaitValue { true.takeIf { controller.currentMediaItem == null } }
            }
            check(coordinator.highlight.value == null && coordinator.snapshot.value == null)
            println("ANDROID_M3_SYSTEM_TTS pid=${Process.myPid()} trueNativeRange=${highlight.start}..<${highlight.endExclusive} staticLayout18to23=true projectionRetiredPlayback=true platformMediaController=true pauseResume=true nextPrevious=true switchedOwner=true retired=true")
        }
    }

    @Test fun coreHTTPSRequestPlaysThroughExoPlayerAndSettles() = runBlocking {
        val port = requireNotNull(args.getString("readerSpeechTlsPort")).toInt().also { require(it in 1024..65535) }
        val origin = "https://127.0.0.1:$port"
        val received = mutableListOf<String>()
        val client = testLocalTLS(requireNotNull(args.getString("readerSpeechCA")))
        hosted({ request ->
            check(request.url.startsWith("$origin/") && request.method == "GET" && request.responseAsset == true)
            withContext(Dispatchers.IO) {
                client.newCall(Request.Builder().url(request.url).build()).execute().use { response ->
                    check(response.isSuccessful)
                    received.add(response.request.url.queryParameter("rate").orEmpty())
                    M2HostHttpResponse(body = "", status = response.code.toLong(), finalUrl = response.request.url.toString(),
                        bodyBase64 = Base64.getEncoder().encodeToString(response.body.readBounded(HTTP_BYTES)))
                }
            }
        }) { runtime, coordinator ->
            runtime.call(ReaderM3.httpTtsPut, M3HttpTtsPutParams(3, "Wave 3 WAV",
                "$origin/wave3.wav?q={{text}}&rate={{rate}}", readerProfile = """{"version":1,"format":"wav"}"""))
            val chapter = chapter("wave3-http", "Audio fixture.")
            coordinator.start(chapter, "Native HTTPS speech", 0, ReaderSpeechEngine.Http(3), ratePercent = 125)
            val highlight = try {
                awaitValue { coordinator.highlight.value }
            } catch (failure: Throwable) {
                println("ANDROID_M3_HTTP_DIAGNOSTIC failure=${coordinator.failure.value} snapshot=${coordinator.snapshot.value} requests=$received")
                throw failure
            }
            check(highlight.start == 0L && highlight.endExclusive == 14L)
            check(received.toList() == listOf("1.25"))
            connect().use { controller ->
                awaitValue { true.takeIf { controller.mediaMetadata.title == "Native HTTPS speech" && controller.playWhenReady } }
                awaitValue { true.takeIf { coordinator.snapshot.value?.state == M3TtsQueueState.COMPLETED } }
                awaitValue { true.takeIf { controller.currentMediaItem == null } }
            }
            check(coordinator.failure.value == null)
            println("ANDROID_M3_HTTP_TTS pid=${Process.myPid()} tls=true wireRate=1.25 nativeExoPlayer=true scalar=0..<14 coreQueueCompleted=true sessionItemRetired=true")
        }
    }

    @Test fun activitySpeechControlsAndLifecycleRetire() = runBlocking {
        val httpPort = requireNotNull(args.getString("readerSpeechHttpPort")).toInt()
            .also { require(it in 1024..65535) }
        val token = UUID.randomUUID().toString().replace("-", "").take(16)
        val origin = "http://127.0.0.1:$httpPort"
        val base = "$origin/text/$token"
        val sourceId = base
        val bookId = "$base/detail"
        val title = "Speech Activity $token"
        val home = createM3ActivityHome(application, "speech-activity", token)
        val ui = M3ActivityUi()
        withAppLibrary(application, File(home, "seed-host")) { runtime ->
            val core = runtime.core
            check(core.call(ReaderM2.sourceImport, M2SourceImportParams(
                sourceId = sourceId, name = "Speech activity source", baseUrl = base,
                bookSource = buildJsonObject {
                    put("bookSourceUrl", base)
                    put("bookSourceName", "Speech activity source")
                    put("bookSourceType", 0)
                    put("searchUrl", "$base/search?q={{key}}")
                    putJsonObject("ruleSearch") {
                        put("bookList", "ul.results li")
                        put("name", "span.name@text")
                        put("author", "span.author@text")
                        put("bookUrl", "a.detail@href")
                    }
                    putJsonObject("ruleBookInfo") {
                        put("name", "h1@text")
                        put("author", "p.author@text")
                        put("intro", "p.intro@text")
                        put("tocUrl", "a.toc@href")
                    }
                    putJsonObject("ruleToc") {
                        put("chapterList", "ol.toc li")
                        put("chapterName", "a@text")
                        put("chapterUrl", "a@href")
                    }
                    putJsonObject("ruleContent") { put("content", "article.content@text") }
                },
            )).imported)
            core.call(ReaderM2.bookToc, M2BookTocParams(sourceId = sourceId, bookId = bookId, tocUrl = "$base/toc"))
            check(core.call(ReaderM1.bookshelfAdd, BookshelfAddParams(
                sourceId = sourceId, bookId = bookId, title = title, author = "Fixture Author", kind = "text",
            )).bookId == bookId)
        }
        val activity = runner.startActivitySync(Intent(application, ReaderActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        var completed = false
        var step = "shelf"
        try {
            ui.waitForDescription("书架书籍：$title", 60_000)
            step = "detail"
            ui.clickDescription("书架书籍：$title")
            ui.waitForText("继续阅读", 60_000)
            ui.clickText("继续阅读")
            ui.waitForDescriptionPrefix("阅读页已载入：", 60_000)
            val owner = ViewModelProvider(activity as ComponentActivity)[ReaderActivityOwner::class.java]
            val speech = awaitValue { owner.library.value?.getOrNull()?.speech }
            step = "open-controls"
            ui.tapCenter()
            ui.waitForDescription("展开阅读控制")
            ui.clickDescription("展开阅读控制")
            step = "open-speech"
            ui.clickDescription("阅读控制：朗读")
            val openPanel = ui.pointForDescription("打开朗读面板")
            ui.tapPoint(openPanel)
            ui.waitForDescription("朗读面板")
            step = "start"
            val playback = ui.pointForDescription("开始朗读")
            val stopCollapsed = ui.pointForDescription("停止朗读")
            val closeCollapsed = ui.pointForDescription("关闭朗读面板")
            val exitReading = ui.pointForDescription("退出阅读")
            ui.tapPoint(playback)
            awaitValue { true.takeIf { speech.snapshot.value?.state == M3TtsQueueState.PLAYING } }
            connect().use { controller ->
                awaitValue { true.takeIf { controller.currentMediaItem != null && controller.playWhenReady } }
                step = "playing"
                awaitValue { true.takeIf { speech.snapshot.value?.currentSliceIndex == 0L } }
                step = "pause"
                ui.tapPoint(playback)
                awaitValue { true.takeIf { speech.snapshot.value?.state == M3TtsQueueState.PAUSED } }
                awaitValue { true.takeIf { !controller.playWhenReady } }
                step = "resume"
                ui.tapPoint(playback)
                awaitValue { true.takeIf { speech.snapshot.value?.state == M3TtsQueueState.PLAYING } }
                awaitValue { true.takeIf { controller.playWhenReady } }
                step = "next"
                ui.clickDescription("朗读下一段")
                awaitValue { true.takeIf { speech.snapshot.value?.currentSliceIndex == 1L } }
                step = "previous"
                ui.clickDescription("朗读上一段")
                awaitValue { true.takeIf { speech.snapshot.value?.currentSliceIndex == 0L } }
                step = "rate"
                ui.clickDescription("展开朗读设置")
                ui.clickDescription("朗读语速 1.25 倍")
                awaitValue { true.takeIf { speech.ratePercent.value == 125L } }
                check(speech.snapshot.value?.state == M3TtsQueueState.PLAYING)
                check(controller.playWhenReady) { "Changing the system TTS rate interrupted playback" }
                step = "close-panel"
                val expandedClose = ui.pointForDescription("关闭朗读面板")
                ui.tapPoint(expandedClose)
                delay(500)
                check(speech.snapshot.value?.state == M3TtsQueueState.PLAYING)
                check(controller.playWhenReady) { "Closing the speech panel interrupted playback" }
                step = "reopen-panel"
                ui.tapPoint(openPanel)
                delay(500)
                step = "stop"
                ui.tapPoint(stopCollapsed)
                awaitValue { true.takeIf { speech.snapshot.value == null } }
                awaitValue { true.takeIf { controller.currentMediaItem == null } }
                step = "restart"
                ui.tapPoint(playback)
                awaitValue { true.takeIf { controller.currentMediaItem != null && controller.playWhenReady } }
                awaitValue { true.takeIf { speech.snapshot.value?.state == M3TtsQueueState.PLAYING } }
                runCatching {
                    val screenshot = runner.uiAutomation.takeScreenshot()
                    File(application.cacheDir, "m3-speech-activity-restarted.png").outputStream().use {
                        check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
                    }
                }
                step = "leave"
                ui.tapPoint(closeCollapsed)
                delay(500)
                ui.tapPoint(exitReading)
                awaitValue { true.takeIf { controller.currentMediaItem == null } }
            }
            step = "complete"
            completed = true
            println("ANDROID_M3_ACTIVITY_TTS engine=system pauseResume=true prevNext=true rate=125(core) panelCloseKeepsPlayback=true leavePageRetired=true")
        } finally {
            if (!completed) {
                println("M3_SPEECH_ACTIVITY_FAIL step=$step\n${ui.dump()}")
                runCatching {
                    val screenshot = runner.uiAutomation.takeScreenshot()
                    File(application.cacheDir, "m3-speech-activity-failure.png").outputStream().use {
                        check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it))
                    }
                }.onFailure { println("M3_SPEECH_SCREENSHOT_FAILED $it") }
            }
            runner.runOnMainSync { activity.finish() }
            delay(1_000)
            var last: Throwable? = null
            var cleaned = false
            for (attempt in 0 until 20) {
                val result = runCatching {
                    withAppLibrary(application, File(home, "cleanup-host")) { runtime ->
                        runtime.core.call(ReaderM1.bookshelfRemove, BookshelfRemoveParams(sourceId, bookId))
                        runtime.core.call(ReaderM2.sourceDelete, M2SourceDeleteParams(listOf(sourceId)))
                    }
                }
                if (result.isSuccess) {
                    cleaned = true
                    break
                }
                last = result.exceptionOrNull()
                delay(250)
            }
            deleteM3ActivityHome(application, home)
            if (!cleaned) throw checkNotNull(last) { "Unable to clean M3 speech activity fixture" }
        }
    }

    private fun verifyHighlightedPixels(surface: StaticLayoutReadingSurface, width: Int, height: Int,
                                        highlight: io.reader.rebuild.features.reading.SpeechHighlight) {
        surface.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY))
        surface.layout(0, 0, width, height)
        val plain = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val colored = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            surface.projectSpeech(null)
            surface.draw(Canvas(plain))
            surface.projectSpeech(highlight)
            surface.draw(Canvas(colored))
            check(!plain.sameAs(colored)) { "Native line highlight did not change pixels" }
        } finally {
            plain.recycle()
            colored.recycle()
        }
    }

    private suspend fun connect(): ConnectedController {
        val token = SessionToken(app, ComponentName(app, ReaderSpeechSessionService::class.java))
        return withContext(Dispatchers.Main.immediate) {
            val future = MediaController.Builder(app, token).buildAsync()
            withTimeout(6_000) {
                suspendCancellableCoroutine { continuation ->
                    continuation.invokeOnCancellation { future.cancel(true) }
                    future.addListener({
                        try { continuation.resume(ConnectedController(future.get())) } catch (error: Throwable) {
                            continuation.resumeWithException(error)
                        }
                    }, Executor { it.run() })
                }
            }
        }
    }

    private class ConnectedController(private val raw: MediaController) : AutoCloseable {
        val mediaMetadata get() = onMain { raw.mediaMetadata }
        val playWhenReady get() = onMain { raw.playWhenReady }
        val currentMediaItem get() = onMain { raw.currentMediaItem }
        val canSeekPrevious get() = onMain { raw.isCommandAvailable(Player.COMMAND_SEEK_TO_PREVIOUS) }
        val playbackSpeed get() = onMain { raw.playbackParameters.speed }
        fun pause() = onMain { raw.pause() }
        fun play() = onMain { raw.play() }
        fun seekToNext() = onMain { raw.seekToNext() }
        fun seekToPrevious() = onMain { raw.seekToPrevious() }
        override fun close() = onMain { raw.release() }

        private fun <T> onMain(block: () -> T): T {
            if (Looper.myLooper() == Looper.getMainLooper()) return block()
            val outcome = AtomicReference<Result<T>>()
            val latch = CountDownLatch(1)
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                outcome.set(runCatching(block))
                latch.countDown()
            }
            check(latch.await(5, TimeUnit.SECONDS)) { "Media3 main-thread call timed out" }
            return outcome.get().getOrThrow()
        }
    }

    private fun chapter(bookId: String, content: String) =
        SpeechChapter(M3TtsChapterRef("local", bookId, 0, "Synthesized fixture chapter"), content, "body-1", "processing-1")

    private suspend fun <T : Any> awaitValue(value: () -> T?): T = withTimeout(22_000) {
        var current = value()
        while (current == null) {
            delay(25)
            current = value()
        }
        checkNotNull(current)
    }

    private suspend fun hosted(fetch: suspend (M2HostHttpRequest) -> M2HostHttpResponse,
                               test: suspend (CoreRuntimeActor, SpeechSessionCoordinator) -> Unit) {
        check(app.packageName == "io.reader.minliny.rebuild.android.dev")
        val root = File(app.cacheDir, "m3-speech-test").apply { mkdirs() }
        val directory = java.nio.file.Files.createTempDirectory(root.toPath(), "run-").toFile()
        val activity: Activity = runner.startActivitySync(Intent(app, ReaderActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            val library = LibraryRuntime.open(File(directory, "library"), SystemSurfaceHost())
            try {
                withContext(Dispatchers.Main.immediate) {
                    val speech = SpeechSessionCoordinator(library.core, SpeechAndMediaHost(app, File(directory, "audio"), fetch))
                    try { test(library.core, speech) } finally { speech.close() }
                }
            } finally {
                library.close()
            }
        } finally {
            runner.runOnMainSync { activity.finish() }
            directory.deleteRecursively()
        }
    }

    private fun testLocalTLS(derBase64: String): OkHttpClient {
        val certificate = CertificateFactory.getInstance("X.509")
            .generateCertificate(Base64.getDecoder().decode(derBase64).inputStream())
        val expected = certificate.encoded
        val trust = object : X509TrustManager {
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()

            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit

            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {
                check(chain.any { it.encoded.contentEquals(expected) })
            }
        }
        val context = SSLContext.getInstance("TLS").apply { init(null, arrayOf(trust), null) }
        return OkHttpClient.Builder().sslSocketFactory(context.socketFactory, trust)
            .hostnameVerifier { _, _ -> true }.followRedirects(false).build()
    }
}
