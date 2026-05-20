package com.networkswitcher.app.util

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.text.TextUtils
import com.networkswitcher.app.service.NetworkSwitchAccessibilityService

object AccessibilityUtils {

    fun isServiceEnabled(context: Context): Boolean {
        val expected = ComponentName(
            context, NetworkSwitchAccessibilityService::class.java
        ).flattenToString()

        val enabled = Settings.Secure.getInt(
            context.contentResolver,
            Settings.Secure.ACCESSIBILITY_ENABLED, 0
        ) == 1
        if (!enabled) return false

        val list = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(list)
        for (entry in splitter) {
            if (entry.equals(expected, ignoreCase = true)) return true
            // Some OEMs use flattenToShortString
            val cn = ComponentName.unflattenFromString(entry) ?: continue
            if (cn.packageName == context.packageName &&
                cn.className == NetworkSwitchAccessibilityService::class.java.name
            ) return true
        }
        return false
    }
}
