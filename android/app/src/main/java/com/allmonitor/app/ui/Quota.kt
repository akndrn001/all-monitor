package com.allmonitor.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Semua angka kuota ditampilkan sebagai yang SUDAH TERPAKAI, sama seperti di muse.ai. */
internal fun quotaColor(used: Int, normal: Color): Color = when {
    used >= 90 -> MuseColors.StatusDanger
    used >= 70 -> Color(0xFFF2994A)
    else -> normal
}

private fun weeklyDetail(quota: MuseUsageQuota): String {
    val reset = quota.weeklyResetText.trim()
    return when {
        reset.isEmpty() -> ""
        reset.contains("atur ulang", ignoreCase = true) || reset.contains("reset", ignoreCase = true) -> reset
        else -> "Diatur ulang $reset"
    }
}

/** Ambil hanya keterangan sisa token, misalnya "Sisa 29 M token". */
internal fun permanentDetail(quota: MuseUsageQuota): String {
    val raw = quota.additionalLeftText.trim()
    val inside = Regex("""\(([^)]*)\)""").find(raw)?.groupValues?.get(1)?.trim()
    val text = inside ?: raw.takeIf { '%' !in it }.orEmpty()
    return text.replaceFirstChar { it.uppercase() }
}

@Composable
private fun QuotaRow(title: String, used: Int?, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MuseColors.TextSecondary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = used?.let { "$it% terpakai" } ?: "Belum terbaca",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = if (used != null && used >= 90) MuseColors.StatusDanger else MuseColors.TextPrimary,
                maxLines = 1
            )
        }
        if (used != null) {
            LinearProgressIndicator(
                progress = { used.coerceIn(0, 100) / 100f },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = quotaColor(used, MuseColors.Accent),
                trackColor = MuseColors.SurfaceMuted,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
        }
        if (detail.isNotEmpty()) {
            Text(text = detail, style = MaterialTheme.typography.bodySmall, color = MuseColors.TextMuted)
        }
    }
}

/** Mingguan di atas, permanen di bawah. */
@Composable
internal fun QuotaBlock(quota: MuseUsageQuota) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        QuotaRow("Kuota mingguan", quota.weeklyUsedPercent, weeklyDetail(quota))
        if (quota.additionalUsedPercent != null || quota.additionalLeftText.isNotBlank()) {
            QuotaRow("Kuota permanen", quota.additionalUsedPercent, permanentDetail(quota))
        }
    }
}

/** Ringkasan di kartu biru Beranda. */
@Composable
internal fun CardQuotaSummary(quota: MuseUsageQuota) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf("Mingguan terpakai" to quota.weeklyUsedPercent, "Permanen terpakai" to quota.additionalUsedPercent)
            .forEach { (title, used) ->
                if (used == null) return@forEach
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(quotaColor(used, Color.White.copy(alpha = 0.22f)))
                            .padding(horizontal = 10.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "$used%",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
    }
}
