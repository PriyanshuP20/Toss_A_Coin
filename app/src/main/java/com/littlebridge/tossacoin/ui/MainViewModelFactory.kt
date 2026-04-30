package com.littlebridge.tossacoin.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.littlebridge.tossacoin.viewmodel.MainViewModel

class MainViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {

            val statsRepository = StatsRepository(context.applicationContext)

            @Suppress("UNCHECKED_CAST")
            return MainViewModel(application =  context.applicationContext as android.app.Application, statsRepository= statsRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
