package com.littlebridge.tossacoin.ui.settings

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class SettingsViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            val repo = SettingsRepository(context.applicationContext)
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
/*
@Composable
fun rememberSettingsViewModel(): SettingsViewModel {
    val context = LocalContext.current
    return viewModel(
        factory = SettingsViewModelFactory(context)
    )
}
*/
