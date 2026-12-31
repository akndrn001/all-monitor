package com.allmonitor.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/**
 * Ikon tiap asisten diambil dari situs resminya saat aplikasi dipakai (seperti ikon tab browser),
 * lalu disimpan di HP. Tidak ada logo yang dibundel di dalam aplikasi.
 */
object PlatformIcons {
    val icons = mutableStateMapOf<String, ImageBitmap>()

    private val sizes = mutableMapOf<String, Int>()
    private val main = Handler(Looper.getMainLooper())
    private lateinit var folder: File
    private var started = false

    fun init(context: Context) {
        if (started) return
        started = true
        folder = File(context.filesDir, "platform_icons").apply { mkdirs() }
        thread {
            AiPlatform.entries.forEach { platform ->
                val saved = File(folder, "${platform.id}.png")
                val cached = if (saved.exists()) BitmapFactory.decodeFile(saved.path) else null
                if (cached != null) {
                    publish(platform, cached)
                } else {
                    val base = URL(platform.url).let { "${it.protocol}://${it.host}" }
                    listOf("$base/apple-touch-icon.png", "$base/favicon.ico")
                        .firstNotNullOfOrNull { download(it) }
                        ?.let { offer(platform, it) }
                }
            }
        }
    }

    /** Simpan kalau lebih tajam daripada yang sudah ada. */
    fun offer(platform: AiPlatform, bitmap: Bitmap) {
        main.post {
            if (bitmap.width < 16 || bitmap.width <= (sizes[platform.id] ?: 0)) return@post
            sizes[platform.id] = bitmap.width
            icons[platform.id] = bitmap.asImageBitmap()
            val target = File(folder, "${platform.id}.png")
            thread { runCatching { target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } } }
        }
    }

    fun offerFromUrl(platform: AiPlatform, url: String) {
        if (url.startsWith("https://")) thread { download(url)?.let { offer(platform, it) } }
    }

    private fun publish(platform: AiPlatform, bitmap: Bitmap) {
        main.post {
            sizes[platform.id] = bitmap.width
            icons[platform.id] = bitmap.asImageBitmap()
        }
    }

    private fun download(address: String): Bitmap? = runCatching {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 6000
        connection.readTimeout = 6000
        try {
            if (connection.responseCode != 200) return@runCatching null
            val bytes = connection.inputStream.use { it.readBytes() }
            if (bytes.size > 2_000_000) null else BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } finally {
            connection.disconnect()
        }
    }.getOrNull()
}
