package com.allmonitor.app.ui

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class ThemeMode(val label: String) { SYSTEM("Perangkat"), LIGHT("Terang"), DARK("Gelap") }

/** Pilihan tema pengguna. Warna membaca [dark], jadi UI ikut berubah seketika. */
object ThemeState {
    private const val PREFS = "theme_prefs"
    private const val KEY = "mode"

    var mode by mutableStateOf(ThemeMode.SYSTEM)
        private set
    var dark by mutableStateOf(false)
    private var loaded = false

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        mode = ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
        val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        dark = resolve(night == Configuration.UI_MODE_NIGHT_YES)
    }

    fun select(context: Context, value: ThemeMode) {
        mode = value
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, value.name).apply()
    }

    fun resolve(systemDark: Boolean): Boolean = when (mode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
}
