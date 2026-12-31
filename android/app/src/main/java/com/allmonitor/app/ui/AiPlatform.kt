package com.allmonitor.app.ui

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.allmonitor.app.R
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Daftar asisten AI. Tambah platform baru cukup dengan menambah satu baris di sini. */
enum class AiPlatform(
    val id: String,
    val label: String,
    val mark: String,
    val url: String,
    val domains: List<String>
) {
    MUSE("muse", "Muse", "Mu", "https://muse.ai", listOf("muse.ai")),
    CLAUDE("claude", "Claude", "Cl", "https://claude.ai", listOf("claude.ai")),
    GEMINI("gemini", "Gemini", "Ge", "https://gemini.google.com/app", listOf("gemini.google.com")),
    CHATGPT("chatgpt", "ChatGPT", "GP", "https://chatgpt.com", listOf("chatgpt.com")),
    DOLA("dola", "Dola", "Do", "https://www.dola.com/chat/", listOf("dola.com")),
    FLOW("flow", "Flow", "Fl", "https://labs.google/fx/tools/flow", listOf("labs.google")),
    GROK("grok", "Grok", "Gk", "https://grok.com", listOf("grok.com")),
    DEEPSEEK("deepseek", "DeepSeek", "DS", "https://chat.deepseek.com", listOf("chat.deepseek.com")),
    PERPLEXITY("perplexity", "Perplexity", "Px", "https://www.perplexity.ai", listOf("perplexity.ai")),
    QWEN("qwen", "Qwen", "Qw", "https://chat.qwen.ai", listOf("chat.qwen.ai", "qwen.ai")),
    KIMI("kimi", "Kimi", "Ki", "https://www.kimi.com", listOf("kimi.com")),
    COPILOT("copilot", "Copilot", "Co", "https://copilot.microsoft.com", listOf("copilot.microsoft.com", "copilot.com")),
    MANUS("manus", "Manus", "Ma", "https://manus.im/app", listOf("manus.im"));

    /** Alamat chat kosong. Null = lanjutkan halaman terakhir (khusus Muse). */
    val newChatUrl: String?
        get() = when (this) {
            MUSE -> null
            CLAUDE -> "https://claude.ai/new"
            else -> url
        }

    /** Cocokkan host persis atau subdomainnya, bukan sekadar "mengandung teks". */
    fun matches(rawUrl: String): Boolean {
        val host = runCatching { java.net.URI(rawUrl.substringBefore('?').substringBefore('#')).host }
            .getOrNull()?.lowercase() ?: return false
        return domains.any { host == it || host.endsWith(".$it") }
    }

    companion object {
        fun fromId(id: String?): AiPlatform = entries.firstOrNull { it.id == id } ?: MUSE
    }
}

@Composable
fun PlatformBadge(platform: AiPlatform, size: Dp, modifier: Modifier = Modifier) {
    // Ikon yang dibundel dipakai lebih dulu
    val bundled = bundledLogo(platform)
    if (bundled != null) {
        Image(
            painter = painterResource(bundled),
            contentDescription = platform.label,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.3f))
                .border(1.dp, MuseColors.AccentBorder, RoundedCornerShape(size * 0.3f))
        )
        return
    }
    // Ikon resmi yang diambil dari situsnya; singkatan dipakai kalau belum tersedia
    val icon = PlatformIcons.icons[platform.id]
    if (icon != null) {
        Image(
            bitmap = icon,
            contentDescription = platform.label,
            contentScale = ContentScale.Fit,
            filterQuality = FilterQuality.High,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.3f))
                .background(Color.White)
                .border(1.dp, MuseColors.AccentBorder, RoundedCornerShape(size * 0.3f))
                .padding(size * 0.14f)
        )
        return
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(MuseColors.AccentSoft)
            .border(1.dp, MuseColors.AccentBorder, RoundedCornerShape(size * 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = platform.mark,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = (size.value * 0.36f).sp,
                fontWeight = FontWeight.Bold
            ),
            color = MuseColors.AccentText,
            maxLines = 1
        )
    }
}

private fun bundledLogo(platform: AiPlatform): Int? = when (platform) {
    AiPlatform.CHATGPT -> R.drawable.logo_chatgpt
    AiPlatform.GEMINI -> R.drawable.logo_gemini
    AiPlatform.GROK -> R.drawable.logo_grok
    AiPlatform.DEEPSEEK -> R.drawable.logo_deepseek
    AiPlatform.QWEN -> R.drawable.logo_qwen
    AiPlatform.DOLA -> R.drawable.logo_dola
    else -> null
}
