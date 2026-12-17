package com.personal.despiertaya.data.repository

import android.content.Context
import com.personal.despiertaya.data.local.AlarmDatabase
import com.personal.despiertaya.data.local.BarcodeSettings
import com.personal.despiertaya.data.local.SettingsDataStore
import com.personal.despiertaya.data.model.AlarmEntity
import com.personal.despiertaya.ui.theme.AccentPalette
import kotlinx.coroutines.flow.Flow

class AlarmRepository(context: Context) {
    private val dao = AlarmDatabase.getInstance(context).alarmDao()
    private val settings = SettingsDataStore(context.applicationContext)

    val alarmsFlow: Flow<List<AlarmEntity>> = dao.observeAll()
    val barcodeSettingsFlow: Flow<BarcodeSettings> = settings.barcodeSettingsFlow
    val accentPaletteFlow: Flow<AccentPalette> = settings.accentPaletteFlow

    suspend fun getAllAlarms(): List<AlarmEntity> = dao.getAll()

    suspend fun getAlarmById(id: Long): AlarmEntity? = dao.getById(id)

    suspend fun saveAlarm(alarm: AlarmEntity): Long {
        return if (alarm.id == 0L) {
            dao.insert(alarm)
        } else {
            dao.update(alarm)
            alarm.id
        }
    }

    suspend fun deleteAlarm(id: Long) = dao.deleteById(id)

    suspend fun setAlarmEnabled(id: Long, enabled: Boolean) = dao.setEnabled(id, enabled)

    suspend fun getSavedBarcode(): BarcodeSettings = settings.getSavedBarcode()

    suspend fun saveBarcode(codeValue: String, label: String) = settings.saveBarcode(codeValue, label)

    suspend fun clearBarcode() = settings.clearBarcode()

    suspend fun saveAccentPalette(palette: AccentPalette) = settings.saveAccentPalette(palette)
}
