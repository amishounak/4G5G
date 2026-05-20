package com.networkswitcher.app.data.model

import androidx.appcompat.app.AppCompatDelegate

enum class ThemeMode(val id: String, val nightMode: Int, val label: String) {
    LIGHT("light", AppCompatDelegate.MODE_NIGHT_NO, "Light"),
    DARK("dark", AppCompatDelegate.MODE_NIGHT_YES, "Dark"),
    AUTO("auto", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, "Auto");

    companion object {
        fun fromId(id: String?): ThemeMode = values().firstOrNull { it.id == id } ?: AUTO
    }
}
