package com.personal.despiertaya.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.personal.despiertaya.ui.theme.AccentPalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "despiertaya_settings")

data class BarcodeSettings(
    val codeValue: String? = null,
    val label: String? = null
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val SAVED_BARCODE_VALUE = stringPreferencesKey("saved_barcode_value")
        val SAVED_BARCODE_LABEL = stringPreferencesKey("saved_barcode_label")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
    }

    val barcodeSettingsFlow: Flow<BarcodeSettings> = context.dataStore.data.map { prefs ->
        BarcodeSettings(
            codeValue = prefs[Keys.SAVED_BARCODE_VALUE],
            label = prefs[Keys.SAVED_BARCODE_LABEL]
        )
    }

    val accentPaletteFlow: Flow<AccentPalette> = context.dataStore.data.map { prefs ->
        AccentPalette.fromName(prefs[Keys.ACCENT_PALETTE])
    }

    suspend fun getSavedBarcode(): BarcodeSettings = barcodeSettingsFlow.first()

    suspend fun saveBarcode(codeValue: String, label: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SAVED_BARCODE_VALUE] = codeValue
            prefs[Keys.SAVED_BARCODE_LABEL] = label.ifBlank { "Código guardado" }
        }
    }

    suspend fun clearBarcode() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.SAVED_BARCODE_VALUE)
            prefs.remove(Keys.SAVED_BARCODE_LABEL)
        }
    }

    suspend fun saveAccentPalette(palette: AccentPalette) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCENT_PALETTE] = palette.name
        }
    }
}
