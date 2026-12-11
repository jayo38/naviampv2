package app.naviamp.android

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Fork (Nazmo): "Actualizar" descarga el APK de la Release de GitHub y abre el instalador de Android.
 * La primera vez Android pide permitir "Instalar apps desconocidas" para Nazmo.
 */
internal object AndroidForkUpdateInstaller {
    fun attach(activity: Activity) {
        app.naviamp.ui.ForkUpdate.androidInstaller = { url, onProgress, onDone ->
            download(activity, url, onProgress, onDone)
        }
        // v33: si la versión descargada ya está instalada, se borra el APK (no se acumulan).
        runCatching {
            File(activity.cacheDir, "updates").listFiles()?.forEach { f ->
                if (f.name.contains(app.naviamp.ui.ForkUpdate.installedTag) || f.name == "nazmo.apk") f.delete()
            }
        }
    }

    /** v33: nombre del APK según la versión (la etiqueta de la Release va en la URL). */
    private fun apkName(url: String): String =
        "nazmo-" + url.substringBeforeLast('/').substringAfterLast('/').replace(Regex("[^A-Za-z0-9._-]"), "_") + ".apk"

    private fun download(activity: Activity, url: String, onProgress: (Int) -> Unit, onDone: (String?) -> Unit) {
        val main = Handler(Looper.getMainLooper())
        Thread {
            val result = runCatching {
                val dir = File(activity.cacheDir, "updates").apply { mkdirs() }
                val file = File(dir, apkName(url))
                val done = File(dir, file.name + ".ok")
                // v33: ya descargada (y completa) → se instala sin volver a descargar.
                if (file.exists() && done.exists()) return@runCatching file
                // Las demás descargas (viejas o a medias) se borran.
                dir.listFiles()?.forEach { it.delete() }
                var current = URL(url)
                var found: HttpURLConnection? = null
                var redirects = 0
                while (found == null) {
                    val attempt = (current.openConnection() as HttpURLConnection).apply {
                        instanceFollowRedirects = false
                        connectTimeout = 15_000
                        readTimeout = 30_000
                        setRequestProperty("User-Agent", "Nazmo")
                    }
                    val code = attempt.responseCode
                    if (code in 300..399 && redirects < 8) {
                        val location = attempt.getHeaderField("Location") ?: error("redirección sin destino")
                        attempt.disconnect()
                        current = URL(current, location)
                        redirects += 1
                    } else if (code !in 200..299) {
                        error("HTTP $code")
                    } else {
                        found = attempt
                    }
                }
                val connection: HttpURLConnection = found ?: error("sin conexión")
                val total = connection.contentLengthLong
                var read = 0L
                var lastPct = -2
                connection.inputStream.use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val n = input.read(buffer)
                            if (n < 0) break
                            output.write(buffer, 0, n)
                            read += n
                            val pct = if (total > 0) (read * 100 / total).toInt() else -1
                            if (pct != lastPct) {
                                lastPct = pct
                                main.post { onProgress(pct) }
                            }
                        }
                    }
                }
                connection.disconnect()
                done.writeText("ok")
                file
            }
            main.post {
                result.onSuccess { file ->
                    onDone(null)
                    openInstaller(activity, file)
                }.onFailure { onDone(it.message ?: it::class.simpleName) }
            }
        }.start()
    }

    private fun openInstaller(activity: Activity, file: File) {
        if (Build.VERSION.SDK_INT >= 26 && !activity.packageManager.canRequestPackageInstalls()) {
            // Primera vez: Android tiene que dejar a Nazmo instalar apps. Al volver, se reintenta.
            runCatching {
                activity.startActivity(
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${activity.packageName}")),
                )
            }
            pendingFile = file
            return
        }
        val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.reports", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { activity.startActivity(intent) }
            .onFailure { app.naviamp.ui.ForkUpdate.status = "No se pudo abrir el instalador." }
    }

    private var pendingFile: File? = null

    /** Al volver de los ajustes de "Instalar apps desconocidas", continúa con la instalación. */
    fun onResume(activity: Activity) {
        val file = pendingFile ?: return
        if (Build.VERSION.SDK_INT >= 26 && !activity.packageManager.canRequestPackageInstalls()) return
        pendingFile = null
        openInstaller(activity, file)
    }
}
