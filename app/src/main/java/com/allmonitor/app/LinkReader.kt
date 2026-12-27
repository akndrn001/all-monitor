package com.allmonitor.app

import android.text.Html
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class LinkInfo(val url: String, val source: String, val title: String, val author: String, val description: String)

/** Membaca judul dan keterangan publik dari link YouTube, TikTok, dan Instagram. Bukan isi videonya. */
object LinkReader {
    private val LINK = Regex("""https://[^\s<>"]+""")

    fun sourceOf(url: String): String? {
        val host = runCatching { URL(url).host.lowercase() }.getOrNull() ?: return null
        fun on(domain: String) = host == domain || host.endsWith(".$domain")
        return when {
            on("youtube.com") || on("youtu.be") -> "YouTube"
            on("tiktok.com") -> "TikTok"
            on("instagram.com") -> "Instagram"
            else -> null
        }
    }

    fun links(text: String): List<String> =
        LINK.findAll(text).map { it.value.trimEnd('.', ',', ')', ']') }
            .filter { sourceOf(it) != null }.distinct().take(3).toList()

    suspend fun read(url: String): LinkInfo? = withContext(Dispatchers.IO) {
        val source = sourceOf(url) ?: return@withContext null
        // Link "bagikan" TikTok (vm./vt.) harus diteruskan dulu ke alamat videonya
        val full = if (source == "TikTok" && isShort(url)) resolve(url) else url
        val encoded = URLEncoder.encode(full, "UTF-8")
        val embed = when (source) {
            "YouTube" -> "https://www.youtube.com/oembed?format=json&url=$encoded"
            "TikTok" -> "https://www.tiktok.com/oembed?url=$encoded"
            else -> null
        }?.let { address -> fetch(address)?.let { runCatching { JSONObject(it) }.getOrNull() } }
        val page = fetch(full)
        var title = embed?.optString("title").orEmpty().ifBlank { meta(page, "og:title") }
        var author = embed?.optString("author_name").orEmpty()
        var description = meta(page, "og:description")
        if (source == "TikTok") {
            // TikTok sering tidak mengirim judul lewat oEmbed; keterangannya ada di halaman video
            val caption = tiktokCaption(page)
            if (title.isBlank()) title = caption
            if (description.isBlank()) description = caption
            if (author.isBlank()) author = Regex("""/(@[\w.]+)/""").find(full)?.groupValues?.get(1).orEmpty()
        }
        // Halaman tanpa data (mis. dinding login) hanya memberi nama situsnya
        if (title.equals(source, ignoreCase = true) || title.equals("- $source", ignoreCase = true)) title = ""
        if (title.isBlank() && (source != "Instagram" || description.isBlank())) null
        else LinkInfo(url, source, title.take(300), author.take(120), description.take(700))
    }

    private fun tiktokCaption(page: String?): String {
        val value = page?.let { Regex(""""desc":"((?:[^"\\]|\\.){1,2000})"""").find(it) }?.groupValues?.get(1)
            ?: return ""
        return runCatching { JSONObject("{\"v\":\"$value\"}").getString("v").trim() }.getOrDefault("")
    }

    private fun isShort(url: String): Boolean {
        val parsed = URL(url)
        return parsed.host.startsWith("vm.") || parsed.host.startsWith("vt.") || parsed.path.startsWith("/t/")
    }

    private fun resolve(url: String): String = runCatching {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 7000
        connection.readTimeout = 7000
        connection.setRequestProperty("User-Agent", "AllMonitor/1.3 (Android)")
        try {
            connection.responseCode
            connection.url.toString().substringBefore('?')
        } finally {
            connection.disconnect()
        }
    }.getOrDefault(url)

    fun meta(page: String?, property: String): String {
        if (page == null) return ""
        val tag = Regex("""<meta[^>]+property=["']$property["'][^>]*>""").find(page)?.value ?: return ""
        val content = Regex("""content="([^"]*)"|content='([^']*)'""").find(tag) ?: return ""
        val raw = content.groupValues[1].ifEmpty { content.groupValues[2] }
        return Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString().trim()
    }

    private fun fetch(address: String): String? = runCatching {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 7000
        connection.readTimeout = 7000
        connection.setRequestProperty("Accept-Language", "id,en")
        connection.setRequestProperty("User-Agent", "AllMonitor/1.3 (Android)")
        try {
            val status = connection.responseCode
            Log.i("LinkReader", "${connection.url.host} menjawab $status")
            if (status != 200) return@runCatching null
            connection.inputStream.bufferedReader().use { reader ->
                val text = StringBuilder()
                val buffer = CharArray(8192)
                // Tag og: ada di awal halaman; YouTube menaruhnya agak jauh
                while (text.length < 1_200_000) {
                    val count = reader.read(buffer)
                    if (count < 0) break
                    text.append(buffer, 0, count)
                }
                text.toString()
            }
        } finally {
            connection.disconnect()
        }
    }.getOrNull()
}
