package com.networkswitcher.app.util

import androidx.appcompat.app.AppCompatDelegate
import com.networkswitcher.app.data.model.ThemeMode

object ThemeManager {
    fun apply(theme: ThemeMode) {
        AppCompatDelegate.setDefaultNightMode(theme.nightMode)
    }
}
