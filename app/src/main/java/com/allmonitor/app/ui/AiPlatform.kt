package com.allmonitor.app.ui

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
    CHATGPT("chatgpt", "ChatGPT", "GP", "http://10.0.2.2:8000/a.html", listOf("chatgpt.com")),
    DOLA("dola", "Dola", "Do", "https://www.dola.com/chat/", listOf("dola.com")),
    FLOW("flow", "Flow", "Fl", "https://labs.google/fx/tools/flow", listOf("labs.google")),
    GROK("grok", "Grok", "Gk", "https://grok.com", listOf("grok.com")),
    DEEPSEEK("deepseek", "DeepSeek", "DS", "http://10.0.2.2:8000/b.html", listOf("chat.deepseek.com")),
    PERPLEXITY("perplexity", "Perplexity", "Px", "https://www.perplexity.ai", listOf("perplexity.ai"));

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
