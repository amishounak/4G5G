package com.networkswitcher.app.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.networkswitcher.app.data.local.HistoryEntity
import com.networkswitcher.app.data.model.ThemeMode
import com.networkswitcher.app.data.repository.NetworkModeRepository
import com.networkswitcher.app.util.ThemeManager
import kotlinx.coroutines.launch

class SettingsViewModel(private val repo: NetworkModeRepository) : ViewModel() {

    val theme: LiveData<ThemeMode> = repo.themeLive
    val haptic: LiveData<Boolean> = repo.hapticLive
    val autoDismiss: LiveData<Boolean> = repo.autoDismissLive
    val history: LiveData<List<HistoryEntity>> = repo.history()

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch {
            repo.setTheme(mode)
            ThemeManager.apply(mode)
        }
    }

    fun setHaptic(enabled: Boolean) {
        viewModelScope.launch { repo.setHapticEnabled(enabled) }
    }

    fun setAutoDismiss(enabled: Boolean) {
        viewModelScope.launch { repo.setAutoDismissEnabled(enabled) }
    }

    fun clearHistory() {
        viewModelScope.launch { repo.clearHistory() }
    }
}
