package com.allmonitor.app.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

enum class AccountStatus(val label: String) {
    ACTIVE("Aktif"),
    NEW("Baru")
}

enum class AccountFilter(val label: String) {
    ALL("Semua"),
    ACTIVE("Aktif"),
    NEW("Baru")
}

enum class HomeTab(val label: String) {
    ACCOUNTS("Akun"),
    MONITOR("Monitor"),
    GROUP_ROOM("All Space"),
    SETTINGS("Pengaturan")
}

enum class AccentPreset(
    val id: String,
    val label: String,
    private val base: Color
) {
    ORANGE("emerald", "Biru Royal", Color(0xFF1D4ED8)),
    TEAL("mint", "Biru Laut", Color(0xFF0369A1)),
    CYAN("cyan", "Biru", Color(0xFF2563EB)),
    LAVENDER("lavender", "Indigo", Color(0xFF3730A3)),
    PINK("coral", "Biru Baja", Color(0xFF35618E)),
    YELLOW("amber", "Navy", Color(0xFF172554));

    // Di mode gelap warna dicerahkan supaya tetap terbaca
    val color: Color
        get() = if (ThemeState.dark) lerp(base, Color.White, 0.55f) else base

    companion object {
        fun fromId(id: String): AccentPreset =
            entries.firstOrNull { it.id == id } ?: ORANGE
    }
}

enum class AvatarIconPreset(
    val id: String,
    val label: String
) {
    INITIALS("initials", "Inisial"),
    PERSON("person", "Profil"),
    HEADPHONES("headphones", "Audio"),
    WORK("work", "Kerja"),
    CODE("code", "Kode"),
    FACE("face", "Santai"),
    BOLT("bolt", "Cepat");

    companion object {
        fun fromId(id: String?): AvatarIconPreset =
            entries.firstOrNull { it.id == id } ?: INITIALS
    }
}

@Immutable
data class MuseUsageQuota(
    val planName: String = "",
    val weeklyUsedPercent: Int? = null,
    val weeklyResetText: String = "",
    val additionalUsedPercent: Int? = null,
    val additionalLeftText: String = "",
    val additionalPermanent: Boolean = false,
    val syncedAtEpochMs: Long = 0L,
    val syncedAtText: String = ""
)

@Immutable
data class MuseAccount(
    val id: String,
    val label: String,
    val status: AccountStatus = AccountStatus.NEW,
    val accentId: String = AccentPreset.ORANGE.id,
    val avatarPath: String? = null,
    val avatarIconId: String = AvatarIconPreset.INITIALS.id,
    val lastOpenedText: String = "Belum dibuka",
    val platformId: String = AiPlatform.MUSE.id,
    val targetUrl: String = MUSE_BASE_URL,
    val openCount: Int = 0,
    val totalSessionSeconds: Long = 0L,
    val lastOpenedEpochMs: Long = 0L,
    val usageQuota: MuseUsageQuota? = null,
    val detectedName: String? = null,
    val vmState: String? = null,
    val vmName: String? = null,
    val sessionExpired: Boolean = false,
    val unreadCount: Int = 0,
    val pendingApprovalsCount: Int = 0,
    val scheduledTasks: List<String> = emptyList(),
    /** Saklar on/off: akun yang mati tidak dimuat dan tidak berjalan di latar. */
    val enabled: Boolean = true
) {
    val platform: AiPlatform
        get() = AiPlatform.fromId(platformId)

    val accentColor: Color
        get() = AccentPreset.fromId(accentId).color

    val initials: String
        get() = label
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "M" }

    companion object {
        const val MUSE_BASE_URL = "https://muse.ai"
    }
}

@Immutable
data class DailyActivityPoint(
    val dayLabel: String,
    val count: Int
)

@Immutable
data class HomeTelemetry(
    val appHeapUsedMb: Int = 0,
    val appHeapMaxMb: Int = 1,
    val deviceRamUsedGb: Float = 0f,
    val deviceRamTotalGb: Float = 0f,
    val deviceRamPercent: Int = 0,
    val profileStorageBytes: Long = 0L,
    val deviceFreeGb: Float = 0f,
    val webViewVersion: String = "-",
    val multiProfileSupported: Boolean = true,
    val warmWebViewCount: Int = 0,
    val cookieProfileCount: Int = 0,
    val museOnline: Boolean? = null,
    val museLatencyMs: Long? = null,
    val museHttpStatus: Int? = null,
    val isProbing: Boolean = false,
    val lastUpdatedText: String = "-"
)
