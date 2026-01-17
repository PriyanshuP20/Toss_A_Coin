package com.littlebridge.tossacoin

import android.app.Application
import android.util.Log
import androidx.room.Room
import com.littlebridge.tossacoin.data.local.CoinDatabase
import java.util.concurrent.Executors


class TossACoinApplication : Application() {
    val database: CoinDatabase by lazy {
        CoinDatabase.getDatabase(this)
    }

    override fun onCreate() {
        super.onCreate()

    }
}
