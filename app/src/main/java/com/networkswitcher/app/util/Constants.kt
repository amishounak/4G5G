package com.networkswitcher.app.util

object Constants {
    const val PREF_LAST_MODE = "pref_last_mode"
    const val PREF_THEME = "pref_theme"
    const val PREF_HAPTIC = "pref_haptic"
    const val PREF_AUTO_DISMISS = "pref_auto_dismiss"
    const val PREF_LAST_SIM_SUB_ID = "pref_last_sim_sub_id"

    /** Per-SIM last selected mode: pref_last_mode_sub_<subId>. */
    fun lastModeKey(subId: Int): String = "${PREF_LAST_MODE}_sub_$subId"

    /** Intent extras used by various OEMs to target a specific SIM. */
    const val EXTRA_SUB_ID = "android.provider.extra.SUB_ID"
    const val EXTRA_SUB_ID_LEGACY = "sub_id"
    const val EXTRA_SUBSCRIPTION_ID = "subscription"
    const val EXTRA_SLOT_INDEX = "slot"
}
