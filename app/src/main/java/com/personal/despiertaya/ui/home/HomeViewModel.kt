package com.personal.despiertaya.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.despiertaya.alarm.AlarmScheduler
import com.personal.despiertaya.data.local.BarcodeSettings
import com.personal.despiertaya.data.model.AlarmEntity
import com.personal.despiertaya.data.repository.AlarmRepository
import com.personal.despiertaya.ui.theme.AccentPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AlarmRepository(application)

    val alarms: StateFlow<List<AlarmEntity>> = repository.alarmsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val barcodeSettings: StateFlow<BarcodeSettings> = repository.barcodeSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BarcodeSettings())

    val accentPalette: StateFlow<AccentPalette> = repository.accentPaletteFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AccentPalette.Default)

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(30_000L)
        }
    }

    val nextAlarmText: StateFlow<String> = combine(alarms, tickerFlow) { list, now ->
        val enabled = list.filter { it.isEnabled }
        if (enabled.isEmpty()) {
            "Sin alarmas activas"
        } else {
            val nextMillis = enabled.minOf { AlarmScheduler.computeNextTriggerMillis(it) }
            AlarmScheduler.formatTimeUntil(nextMillis, now)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Sin alarmas activas")

    private val _selectedAlarmForEdit = MutableStateFlow<AlarmEntity?>(null)
    val selectedAlarmForEdit: StateFlow<AlarmEntity?> = _selectedAlarmForEdit

    fun loadAlarmForEdit(alarmId: Long) {
        viewModelScope.launch {
            _selectedAlarmForEdit.value = if (alarmId <= 0L) {
                AlarmEntity(hour = 7, minute = 0)
            } else {
                repository.getAlarmById(alarmId) ?: AlarmEntity(hour = 7, minute = 0)
            }
        }
    }

    fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = alarm.copy(isEnabled = enabled)
            repository.setAlarmEnabled(alarm.id, enabled)
            if (enabled) {
                AlarmScheduler.schedule(getApplication(), updated)
            } else {
                AlarmScheduler.cancel(getApplication(), alarm.id)
            }
        }
    }

    fun saveAlarm(alarm: AlarmEntity, onSaved: () -> Unit) {
        viewModelScope.launch {
            val id = repository.saveAlarm(alarm)
            val saved = alarm.copy(id = id)
            if (saved.isEnabled) {
                AlarmScheduler.schedule(getApplication(), saved)
            } else {
                AlarmScheduler.cancel(getApplication(), id)
            }
            onSaved()
        }
    }

    fun deleteAlarm(alarmId: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            AlarmScheduler.cancel(getApplication(), alarmId)
            repository.deleteAlarm(alarmId)
            onDeleted()
        }
    }

    fun saveBarcode(codeValue: String, label: String) {
        viewModelScope.launch {
            repository.saveBarcode(codeValue, label)
        }
    }

    fun clearBarcode() {
        viewModelScope.launch {
            repository.clearBarcode()
        }
    }

    fun selectAccentPalette(palette: AccentPalette) {
        viewModelScope.launch {
            repository.saveAccentPalette(palette)
        }
    }
}
