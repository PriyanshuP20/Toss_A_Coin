package com.littlebridge.tossacoin.ui.settings


import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(
    context: Context
) {

    private val dataStore = context.settingsDataStore

    val soundEnabled: Flow<Boolean> =
        dataStore.data.map { prefs ->
            prefs[SettingsKeys.SOUND_ENABLED] ?: true
        }

    val vibrationEnabled: Flow<Boolean> =
        dataStore.data.map { prefs ->
            prefs[SettingsKeys.VIBRATION_ENABLED] ?: true
        }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[SettingsKeys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[SettingsKeys.VIBRATION_ENABLED] = enabled
        }
    }
}
