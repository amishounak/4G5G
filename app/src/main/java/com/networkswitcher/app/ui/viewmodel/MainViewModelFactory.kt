package com.networkswitcher.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.networkswitcher.app.data.local.AppDatabase
import com.networkswitcher.app.data.repository.NetworkModeRepository

class MainViewModelFactory(private val app: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repo = NetworkModeRepository(AppDatabase.get(app))
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repo) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(repo) as T
            else -> throw IllegalArgumentException("Unknown VM: $modelClass")
        }
    }
}
