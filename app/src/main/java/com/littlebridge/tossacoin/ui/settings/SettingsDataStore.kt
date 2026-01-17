package com.littlebridge.tossacoin.ui.settings


import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

// App-wide DataStore instance
val Context.settingsDataStore by preferencesDataStore(
    name = "settings"
)
