package io.reader.rebuild

import android.app.Application
import io.reader.rebuild.core.HostCapabilityRouter
import io.reader.rebuild.host.network.NetworkAndWebHost
import io.reader.rebuild.host.storage.LibraryRuntime
import io.reader.rebuild.host.system.SystemSurfaceHost
import java.io.File
import java.util.concurrent.ConcurrentLinkedQueue

internal suspend fun withAppLibrary(
    app: Application,
    hostHome: File,
    block: suspend (LibraryRuntime) -> Unit,
) {
    val errors = ConcurrentLinkedQueue<Throwable>()
    val network = NetworkAndWebHost.android(app, File(hostHome, "network"))
    try {
        val runtime = LibraryRuntime.open(
            File(app.filesDir, "Library"),
            HostCapabilityRouter(SystemSurfaceHost(), network),
            errors::add,
        )
        try {
            block(runtime)
        } finally {
            runtime.close()
        }
        check(errors.isEmpty()) { errors.joinToString() }
    } finally {
        network.close()
    }
}

internal fun createM3ActivityHome(app: Application, prefix: String, run: String): File {
    val directory = File(app.filesDir, "instrumentation-m3-activity/$prefix-$run").canonicalFile
    check(directory.parentFile?.canonicalFile == File(app.filesDir, "instrumentation-m3-activity").canonicalFile)
    check(!directory.exists()) { "Use a new instrumentation run key: $directory already exists" }
    check(directory.mkdirs())
    return directory
}

internal fun deleteM3ActivityHome(app: Application, directory: File) {
    val root = File(app.filesDir, "instrumentation-m3-activity").canonicalFile
    val target = directory.canonicalFile
    check(target.parentFile == root && target.name.isNotBlank())
    check(target.deleteRecursively()) { "Unable to remove instrumentation run directory: $target" }
}
