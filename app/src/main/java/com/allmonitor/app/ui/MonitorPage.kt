package com.allmonitor.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale

private const val MAX_RUNNING = 6

@Composable
fun MonitorPage(
    accounts: List<MuseAccount>,
    telemetry: HomeTelemetry,
    warmAccountIds: Set<String>,
    onRefreshTelemetry: () -> Unit,
    onAddAccountClick: () -> Unit,
    onOpenAccount: (MuseAccount) -> Unit,
    onSetEnabled: (MuseAccount, Boolean) -> Unit,
    quotaStatus: Map<String, String>,
    onSyncAccountQuota: (MuseAccount) -> Unit,
    onCloseAllWarmTabs: () -> Unit
) {
    val running = accounts.count { it.id in warmAccountIds }
    val on = accounts.count { it.enabled }

    Column(modifier = Modifier.fillMaxSize()) {
        LightPageHeader(title = "Monitor", onRefresh = onRefreshTelemetry, onAddClick = onAddAccountClick)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "summary") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Akun menyala", "$on/${accounts.size}", Modifier.weight(1f))
                    StatTile("Berjalan", "$running/$MAX_RUNNING", Modifier.weight(1f))
                    StatTile(
                        "Internet",
                        when {
                            telemetry.isProbing -> "…"
                            telemetry.museOnline == false -> "Putus"
                            telemetry.museLatencyMs != null -> "${telemetry.museLatencyMs} ms"
                            else -> "-"
                        },
                        Modifier.weight(1f)
                    )
                }
            }

            item(key = "performance") {
                EditorialCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionTitle("Performa", "Diperbarui ${telemetry.lastUpdatedText}")
                        Meter(
                            label = "RAM HP",
                            value = String.format(
                                Locale.US, "%.1f / %.1f GB (%d%%)",
                                telemetry.deviceRamUsedGb, telemetry.deviceRamTotalGb, telemetry.deviceRamPercent
                            ),
                            progress = telemetry.deviceRamPercent / 100f
                        )
                        Meter(
                            label = "Memori aplikasi",
                            value = "${telemetry.appHeapUsedMb} / ${telemetry.appHeapMaxMb} MB",
                            progress = telemetry.appHeapUsedMb.toFloat() / telemetry.appHeapMaxMb.coerceAtLeast(1)
                        )
                        InfoRow("Data login & cache", formatBytes(telemetry.profileStorageBytes))
                        InfoRow("Sisa penyimpanan HP", String.format(Locale.US, "%.1f GB", telemetry.deviceFreeGb))
                    }
                }
            }

            item(key = "accounts_title") {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Akun AI",
                        style = MaterialTheme.typography.titleMedium,
                        color = MuseColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (running > 0) {
                        TextButton(onClick = onCloseAllWarmTabs) { Text("Hentikan yang berjalan") }
                    }
                }
            }

            if (accounts.isEmpty()) {
                item(key = "empty") {
                    Text("Belum ada akun AI.", style = MaterialTheme.typography.bodyMedium, color = MuseColors.TextSecondary)
                }
            }

            items(accounts, key = { it.id }) { account ->
                val isRunning = account.id in warmAccountIds
                EditorialCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    onClick = { onOpenAccount(account) }
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PlatformBadge(platform = account.platform, size = 40.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    account.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MuseColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when {
                                        !account.enabled -> "Mati · tidak berjalan"
                                        isRunning -> "Berjalan di latar"
                                        else -> "Siaga · belum dimuat"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isRunning) MuseColors.StatusLive else MuseColors.TextSecondary
                                )
                            }
                            Switch(checked = account.enabled, onCheckedChange = { onSetEnabled(account, it) })
                        }
                        if (account.platform == AiPlatform.MUSE && account.enabled) {
                            val used = account.usageQuota?.weeklyUsedPercent
                            if (used != null) Meter("Kuota mingguan terpakai", "$used%", used / 100f)
                            val synced = account.usageQuota?.syncedAtText.orEmpty()
                            val status = quotaStatus[account.id]
                            Text(
                                text = status ?: if (synced.isBlank()) "Kuota belum pernah dibaca" else "Terakhir dibaca $synced",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (status?.startsWith("Gagal") == true) MuseColors.StatusDangerText else MuseColors.TextSecondary
                            )
                            TextButton(
                                enabled = status != "Menyinkron…",
                                onClick = { onSyncAccountQuota(account) }
                            ) { Text("Sinkron kuota") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier) {
    EditorialCard(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MuseColors.TextMuted, maxLines = 1)
            Text(
                value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MuseColors.TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String, note: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MuseColors.TextPrimary, modifier = Modifier.weight(1f))
        Text(note, style = MaterialTheme.typography.bodySmall, color = MuseColors.TextMuted)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MuseColors.TextSecondary, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MuseColors.TextPrimary)
    }
}

@Composable
private fun Meter(label: String, value: String, progress: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        InfoRow(label, value)
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = if (progress >= 0.85f) MuseColors.StatusDanger else MuseColors.Accent,
            trackColor = MuseColors.SurfaceMuted,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}
