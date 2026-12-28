package com.allmonitor.app

import android.webkit.MimeTypeMap
import java.net.URLDecoder

/** Menentukan nama dan jenis file unduhan supaya tidak jatuh menjadi .bin. */
object DownloadNames {
    const val SNIFF_BYTES = 64 * 1024

    fun fromDisposition(header: String?): String? {
        if (header.isNullOrBlank()) return null
        Regex("""filename\*\s*=\s*([\w-]*)'[^']*'([^;]+)""", RegexOption.IGNORE_CASE).find(header)?.let {
            val charset = it.groupValues[1].ifBlank { "UTF-8" }
            val value = it.groupValues[2].trim().trim('"').replace("+", "%2B")
            runCatching { URLDecoder.decode(value, charset) }.getOrNull()?.let { name -> return name }
        }
        val plain = Regex("""filename\s*=\s*(?:"([^"]+)"|([^;]+))""", RegexOption.IGNORE_CASE).find(header)
            ?: return null
        return plain.groupValues[1].ifBlank { plain.groupValues[2] }.trim().ifBlank { null }
    }

    /** Nama dari parameter alamat, atau dari ujung alamat kalau berekstensi. */
    fun fromUrl(url: String): String? {
        if (!url.startsWith("http")) return null
        val query = url.substringAfter('?', "").substringBefore('#')
        val params = query.split('&').filter { '=' in it }.associate {
            it.substringBefore('=').lowercase() to
                runCatching { URLDecoder.decode(it.substringAfter('='), "UTF-8") }.getOrDefault("")
        }
        fromDisposition(params["response-content-disposition"] ?: params["rscd"])?.let { return it }
        params["filename"]?.takeIf { it.isNotBlank() }?.let { return it }
        val path = url.substringBefore('?').substringBefore('#').substringAfter("://").substringAfter('/', "")
        val last = runCatching { URLDecoder.decode(path.substringAfterLast('/').replace("+", "%2B"), "UTF-8") }
            .getOrDefault("")
        return last.takeIf { extensionOf(it) != null }
    }

    fun extensionOf(name: String): String? {
        val ext = name.substringAfterLast('.', "")
        return ext.lowercase().takeIf { it.matches(Regex("[a-z0-9]{1,8}")) && it.any(Char::isLetter) }
    }

    fun needsProbe(name: String): Boolean = extensionOf(name).let { it == null || it == "bin" }

    fun resolve(name: String?, mimeType: String, content: ByteArray? = null): String {
        var clean = name.orEmpty().substringAfterLast('/').substringAfterLast('\\')
            .replace(Regex("""[\\/:*?"<>|\x00-\x1f]+"""), "_").trim().trim('.')
        val base = clean.substringBeforeLast('.')
        val random = base.matches(Regex("[0-9a-fA-F]{8}-[0-9a-fA-F-]{20,}"))
        if (clean.isBlank() || base.equals("downloadfile", true) || random) {
            val ext = extensionOf(clean)
            clean = "unduhan_${System.currentTimeMillis()}" + (ext?.let { ".$it" } ?: "")
        }
        val current = extensionOf(clean)
        if (current != null && current != "bin") return clean.takeLast(120)
        val found = fromMime(mimeType) ?: content?.let(::sniff) ?: current ?: "bin"
        val stem = if (current == "bin") clean.dropLast(4) else clean
        return stem.take(110) + ".$found"
    }

    fun mimeFor(name: String, fallback: String): String =
        extensionOf(name)?.let { MimeTypeMap.getSingleton().getMimeTypeFromExtension(it) } ?: fallback

    private fun fromMime(mimeType: String): String? {
        val mime = mimeType.substringBefore(';').trim().lowercase()
        // Jenis umum ini tidak memberi petunjuk, jadi isi filenya yang diperiksa
        if (mime.isEmpty() || mime.endsWith("octet-stream") || mime == "application/zip" || mime == "text/plain") {
            return null
        }
        return when (mime) {
            "text/markdown" -> "md"
            "text/csv" -> "csv"
            "application/json" -> "json"
            else -> MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.takeIf { it != "bin" }
        }
    }

    /** Kenali jenis file dari isinya. */
    fun sniff(data: ByteArray): String? {
        fun at(offset: Int, text: String) =
            data.size >= offset + text.length && text.indices.all { data[offset + it] == text[it].code.toByte() }
        return when {
            at(0, "%PDF") -> "pdf"
            at(0, "\u0089PNG") -> "png"
            at(0, "\u00ff\u00d8\u00ff") -> "jpg"
            at(0, "GIF8") -> "gif"
            at(0, "RIFF") && at(8, "WEBP") -> "webp"
            at(0, "RIFF") && at(8, "WAVE") -> "wav"
            at(4, "ftypM4A") -> "m4a"
            at(4, "ftypheic") -> "heic"
            at(4, "ftyp") -> "mp4"
            at(0, "ID3") || at(0, "\u00ff\u00fb") -> "mp3"
            at(0, "OggS") -> "ogg"
            at(0, "\u001a\u0045\u00df\u00a3") -> "webm"
            at(0, "Rar!") -> "rar"
            at(0, "7z\u00bc\u00af") -> "7z"
            at(0, "\u001f\u008b") -> "gz"
            at(0, "PK\u0003\u0004") -> zipKind(data)
            else -> textKind(data)
        }
    }

    private fun zipKind(data: ByteArray): String {
        // Daftar isi ZIP ada di awal dan di akhir file
        val text = String(data, 0, minOf(data.size, SNIFF_BYTES), Charsets.ISO_8859_1) +
            String(data, maxOf(0, data.size - SNIFF_BYTES), minOf(data.size, SNIFF_BYTES), Charsets.ISO_8859_1)
        return when {
            "AndroidManifest.xml" in text -> "apk"
            "word/" in text -> "docx"
            "xl/" in text -> "xlsx"
            "ppt/" in text -> "pptx"
            else -> "zip"
        }
    }

    private fun textKind(data: ByteArray): String? {
        val sample = data.copyOf(minOf(data.size, 4096))
        if (sample.isEmpty() || sample.any { it >= 0 && it < 32 && it.toInt() !in listOf(9, 10, 12, 13) }) return null
        val start = String(sample, Charsets.UTF_8).trimStart().lowercase()
        return when {
            start.startsWith("<!doctype html") || start.startsWith("<html") -> "html"
            start.startsWith("<svg") -> "svg"
            start.startsWith("{") || start.startsWith("[{") -> "json"
            else -> "txt"
        }
    }
}
