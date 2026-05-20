package com.networkswitcher.app.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.networkswitcher.app.data.model.NetworkMode
import com.networkswitcher.app.data.model.SimSlot
import com.networkswitcher.app.data.repository.NetworkModeRepository
import kotlinx.coroutines.launch

class MainViewModel(private val repo: NetworkModeRepository) : ViewModel() {

    val haptic: LiveData<Boolean> = repo.hapticLive
    val autoDismiss: LiveData<Boolean> = repo.autoDismissLive

    // ---- SIM state ----
    private val _sims = MutableLiveData<List<SimSlot>>(emptyList())
    val sims: LiveData<List<SimSlot>> = _sims

    private val _selectedSubId = MutableLiveData<Int?>(null)
    val selectedSubId: LiveData<Int?> = _selectedSubId

    /** Last-selected mode for the *currently selected* SIM. */
    val lastModeForSelectedSim: LiveData<NetworkMode?> = MediatorLiveData<NetworkMode?>().apply {
        var attachedSource: LiveData<NetworkMode?>? = null
        addSource(_selectedSubId) { subId ->
            attachedSource?.let { removeSource(it) }
            if (subId == null) {
                value = null
                attachedSource = null
            } else {
                val src = repo.lastModeForSim(subId)
                addSource(src) { value = it }
                attachedSource = src
            }
        }
    }

    // ---- Events ----
    data class SwitchRequest(val mode: NetworkMode, val subId: Int)
    private val _switchEvent = MutableLiveData<SwitchRequest?>()
    val switchEvent: LiveData<SwitchRequest?> = _switchEvent

    /** Populate SIM list (called from Activity once permission state is known). */
    fun setSims(slots: List<SimSlot>, fallbackSubId: Int) {
        _sims.value = slots
        viewModelScope.launch {
            val saved = repo.getLastSimSubId()
            val chosen = when {
                saved != null && slots.any { it.subscriptionId == saved } -> saved
                slots.isNotEmpty() -> slots.first().subscriptionId
                else -> fallbackSubId
            }
            _selectedSubId.postValue(chosen)
        }
    }

    fun selectSim(subId: Int) {
        _selectedSubId.value = subId
        viewModelScope.launch { repo.setLastSimSubId(subId) }
    }

    fun onModeSelected(mode: NetworkMode) {
        val subId = _selectedSubId.value ?: return
        viewModelScope.launch {
            repo.saveLastMode(mode, subId)
            repo.logSwitch(mode, subId, success = true)
        }
        _switchEvent.value = SwitchRequest(mode, subId)
    }

    fun consumeSwitchEvent() {
        _switchEvent.value = null
    }
}
