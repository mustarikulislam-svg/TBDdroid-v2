package com.torrentbd.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
    VERIFYING,
    PREPARING,
    READY,
    NEEDS_PERMISSION,
    ERROR,
}

data class UpdateInstallState(
    val release: UpdateInfo? = null,
    val stage: InstallStage = InstallStage.IDLE,
    val progress: Float = 0f,
    val bytesRead: Long = 0L,
    val totalBytes: Long = 0L,
    val error: String? = null,
    val apkFile: File? = null,
) {
    val active: Boolean get() = release != null && stage != InstallStage.IDLE
}

/** Downloads a signed release APK from GitHub Releases and launches Android's package installer. */
object UpdateInstaller {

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
        // Clean older cached APKs so cache stays tidy.
        dir.listFiles()?.forEach { runCatching { it.delete() } }
        val target = File(dir, safeName)

        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/octet-stream")
            .build()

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
                        if (now - lastEmit >= 60L || (total > 0 && readTotal >= total)) {
                            lastEmit = now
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
        // Verify APK ZIP magic header ("PK\x03\x04").
        val magic = ByteArray(4)
        target.inputStream().use { it.read(magic) }
        if (magic[0] != 0x50.toByte() || magic[1] != 0x4B.toByte()) {
            runCatching { target.delete() }
            throw IOException("Downloaded file is not a valid Android APK.")
        }
        target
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

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format("%.0f KB", kb)
        val mb = kb / 1024.0
        return String.format("%.1f MB", mb)
    }
}
