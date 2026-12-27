package com.torrentbd.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

enum class InstallStage {
    IDLE,
    DOWNLOADING,
    READY,
    NEEDS_PERMISSION,
    ERROR,
}

data class UpdateInstallState(
    val release: UpdateInfo? = null,
    val stage: InstallStage = InstallStage.IDLE,
    val progress: Float = 0f,
    val error: String? = null,
    val apkFile: File? = null,
) {
    val active: Boolean get() = release != null && stage != InstallStage.IDLE
}

/** Downloads a signed release APK from GitHub Releases and launches Android's package installer. */
object UpdateInstaller {

    private const val CHANNEL_ID = "tbd_updates"
    private const val CHANNEL_NAME = "App updates"
    private const val NOTIF_ID = 9402

    private val client = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun updatesDir(context: Context): File {
        val dir = File(context.cacheDir, "updates")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun canNotify(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW,
        ).apply { description = "Background app update downloads" }
        manager.createNotificationChannel(channel)
    }

    private fun notifyProgress(context: Context, title: String, percent: Int?, bytesRead: Long = 0L) {
        if (!canNotify(context)) return
        runCatching {
            ensureChannel(context)
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_monochrome)
                .setContentTitle(title)
                .setOnlyAlertOnce(true)
                .setOngoing(true)
            if (percent != null) {
                val clamped = percent.coerceIn(0, 100)
                builder.setProgress(100, clamped, false)
                    .setContentText("$clamped%")
            } else if (bytesRead > 0L) {
                val mb = bytesRead / (1024f * 1024f)
                builder.setContentText(String.format("%.1f MB downloaded", mb))
            } else {
                builder.setContentText("Connecting…")
            }
            manager.notify(NOTIF_ID, builder.build())
        }
    }

    fun clearNotification(context: Context) {
        runCatching {
            context.getSystemService(NotificationManager::class.java)?.cancel(NOTIF_ID)
        }
    }

    suspend fun downloadApk(
        context: Context,
        release: UpdateInfo,
        onProgress: (bytesRead: Long, totalBytes: Long) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        val url = release.apkUrl.trim()
        if (!url.startsWith("https://")) {
            throw IOException("Invalid APK download URL.")
        }
        val safeName = release.apkName
            .ifBlank { "TBD-Flow-${release.version}.apk" }
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val dir = updatesDir(context)
        dir.listFiles()?.forEach { runCatching { it.delete() } }
        val target = File(dir, safeName)
        val label = "Downloading ${release.tag.ifBlank { "v${release.version}" }}"
        notifyProgress(context, label, null)

        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/octet-stream")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Download failed (HTTP ${response.code}).")
                }
                val body = response.body ?: throw IOException("Empty download response.")
                val total = if (body.contentLength() > 0L) body.contentLength() else release.apkSize
                var readTotal = 0L
                var lastEmit = 0L
                body.byteStream().use { input ->
                    FileOutputStream(target).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            readTotal += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmit >= 120L || (total > 0 && readTotal >= total)) {
                                lastEmit = now
                                val pct = if (total > 0L) ((readTotal * 100L) / total).toInt() else null
                                notifyProgress(context, label, pct, readTotal)
                                onProgress(readTotal, total)
                            }
                        }
                        output.flush()
                    }
                }
            }
            if (!target.exists() || target.length() < 4) {
                throw IOException("Downloaded APK is incomplete.")
            }
            val magic = ByteArray(4)
            target.inputStream().use { it.read(magic) }
            if (magic[0] != 0x50.toByte() || magic[1] != 0x4B.toByte()) {
                runCatching { target.delete() }
                throw IOException("Downloaded file is not a valid Android APK.")
            }
            clearNotification(context)
            target
        } catch (t: Throwable) {
            clearNotification(context)
            throw t
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
        }
    }

    fun launchInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) return false
        return runCatching {
            val authority = "${context.packageName}.files"
            val uri = FileProvider.getUriForFile(context, authority, apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
