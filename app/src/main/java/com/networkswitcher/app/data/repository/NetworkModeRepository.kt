package com.networkswitcher.app.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.networkswitcher.app.data.local.AppDatabase
import com.networkswitcher.app.data.local.HistoryEntity
import com.networkswitcher.app.data.local.PreferenceEntity
import com.networkswitcher.app.data.model.NetworkMode
import com.networkswitcher.app.data.model.ThemeMode
import com.networkswitcher.app.util.Constants

class NetworkModeRepository(private val db: AppDatabase) {

    private val preferenceDao = db.preferenceDao()
    private val historyDao = db.historyDao()

    // ---------- Last selected mode (per SIM) ----------
    /** Observe the last-selected mode for a given subscription ID. */
    fun lastModeForSim(subId: Int): LiveData<NetworkMode?> =
        preferenceDao.observe(Constants.lastModeKey(subId)).map { NetworkMode.fromId(it) }

    suspend fun saveLastMode(mode: NetworkMode, subId: Int) {
        preferenceDao.put(PreferenceEntity(Constants.lastModeKey(subId), mode.id))
    }

    // ---------- Last selected SIM ----------
    val lastSimSubId: LiveData<Int?> =
        preferenceDao.observe(Constants.PREF_LAST_SIM_SUB_ID).map { it?.toIntOrNull() }

    suspend fun getLastSimSubId(): Int? =
        preferenceDao.get(Constants.PREF_LAST_SIM_SUB_ID)?.toIntOrNull()

    suspend fun setLastSimSubId(subId: Int) {
        preferenceDao.put(PreferenceEntity(Constants.PREF_LAST_SIM_SUB_ID, subId.toString()))
    }

    // ---------- Theme ----------
    suspend fun getTheme(): ThemeMode =
        ThemeMode.fromId(preferenceDao.get(Constants.PREF_THEME))

    val themeLive: LiveData<ThemeMode> =
        preferenceDao.observe(Constants.PREF_THEME).map { ThemeMode.fromId(it) }

    suspend fun setTheme(theme: ThemeMode) {
        preferenceDao.put(PreferenceEntity(Constants.PREF_THEME, theme.id))
    }

    // ---------- Haptic feedback ----------
    suspend fun isHapticEnabled(): Boolean =
        preferenceDao.get(Constants.PREF_HAPTIC)?.toBooleanStrictOrNull() ?: true

    suspend fun setHapticEnabled(enabled: Boolean) {
        preferenceDao.put(PreferenceEntity(Constants.PREF_HAPTIC, enabled.toString()))
    }

    val hapticLive: LiveData<Boolean> =
        preferenceDao.observe(Constants.PREF_HAPTIC).map { it?.toBooleanStrictOrNull() ?: true }

    // ---------- Auto-dismiss after switch ----------
    suspend fun isAutoDismissEnabled(): Boolean =
        preferenceDao.get(Constants.PREF_AUTO_DISMISS)?.toBooleanStrictOrNull() ?: true

    val autoDismissLive: LiveData<Boolean> =
        preferenceDao.observe(Constants.PREF_AUTO_DISMISS)
            .map { it?.toBooleanStrictOrNull() ?: true }

    suspend fun setAutoDismissEnabled(enabled: Boolean) {
        preferenceDao.put(PreferenceEntity(Constants.PREF_AUTO_DISMISS, enabled.toString()))
    }

    // ---------- History ----------
    fun history(limit: Int = 20): LiveData<List<HistoryEntity>> = historyDao.observeRecent(limit)

    suspend fun logSwitch(mode: NetworkMode, subId: Int, success: Boolean) {
        historyDao.insert(
            HistoryEntity(
                modeId = mode.id,
                modeTitle = mode.displayTitle,
                timestamp = System.currentTimeMillis(),
                success = success
            )
        )
    }

    suspend fun clearHistory() = historyDao.clear()
}
