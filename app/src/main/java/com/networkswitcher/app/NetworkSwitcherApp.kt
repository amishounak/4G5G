package com.networkswitcher.app

import android.app.Application
import com.networkswitcher.app.data.local.AppDatabase
import com.networkswitcher.app.data.repository.NetworkModeRepository
import com.networkswitcher.app.util.ThemeManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NetworkSwitcherApp : Application() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        val repo = NetworkModeRepository(AppDatabase.get(this))
        // Apply saved theme as early as possible.
        scope.launch {
            ThemeManager.apply(repo.getTheme())
        }
    }
}
