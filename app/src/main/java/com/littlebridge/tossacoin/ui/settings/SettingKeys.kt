package com.littlebridge.tossacoin.ui.settings
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey

object SettingsKeys {
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")

    val TOSS_COUNT = intPreferencesKey("toss_count")
    val HEADS_COUNT = intPreferencesKey("heads_count")
    val TAILS_COUNT = intPreferencesKey("tails_count")
}

