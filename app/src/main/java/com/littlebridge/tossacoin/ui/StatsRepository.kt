package com.littlebridge.tossacoin.ui

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.littlebridge.tossacoin.ui.settings.SettingsKeys
import com.littlebridge.tossacoin.ui.settings.settingsDataStore
import kotlinx.coroutines.flow.map

class StatsRepository(
    context: Context
) {

    private val dataStore = context.settingsDataStore

    val tossCount = dataStore.data.map {
        it[SettingsKeys.TOSS_COUNT] ?: 0
    }

    val headsCount = dataStore.data.map {
        it[SettingsKeys.HEADS_COUNT] ?: 0
    }

    val tailsCount = dataStore.data.map {
        it[SettingsKeys.TAILS_COUNT] ?: 0
    }

    suspend fun saveStats(
        toss: Int,
        heads: Int,
        tails: Int
    ) {
        dataStore.edit { prefs ->
            prefs[SettingsKeys.TOSS_COUNT] = toss
            prefs[SettingsKeys.HEADS_COUNT] = heads
            prefs[SettingsKeys.TAILS_COUNT] = tails
        }
    }

    suspend fun clearStats() {
        dataStore.edit { prefs ->
            prefs[SettingsKeys.TOSS_COUNT] = 0
            prefs[SettingsKeys.HEADS_COUNT] = 0
            prefs[SettingsKeys.TAILS_COUNT] = 0
        }
    }
}
