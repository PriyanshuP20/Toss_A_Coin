package com.littlebridge.tossacoin.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.tossacoin.TossACoinApplication
import com.littlebridge.tossacoin.data.local.CoinDatabase
import com.littlebridge.tossacoin.data.local.TossEntity
import com.littlebridge.tossacoin.ui.StatsRepository
import com.littlebridge.tossacoin.ui.components.DrawerItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class MainViewModel(application: Application, private val statsRepository: StatsRepository) : AndroidViewModel(application) {

    var finalResult by mutableStateOf("Heads")
        private set

    var currentFace by mutableStateOf("Heads")
        private set

    var isTossing by mutableStateOf(false)
        private set
    var tossCount by mutableIntStateOf(0)
        private set

    var headsCount by mutableIntStateOf(0)
        private set

    var tailsCount by mutableIntStateOf(0)
        private set

    init {
        viewModelScope.launch {
            combine(
                statsRepository.tossCount,
                statsRepository.headsCount,
                statsRepository.tailsCount
            ) { toss, heads, tails ->
                TossStats(
                    toss = toss,
                    heads = heads,
                    tails = tails
                )
            }.collect { stats ->
                tossCount = stats.toss
                headsCount = stats.heads
                tailsCount = stats.tails
            }
        }
    }
    fun startToss() {
        if (isTossing) return
        isTossing = true
        finalResult = if (Random.nextBoolean()) "Heads" else "Tails"
    }
    fun clearStats() {
        tossCount =0
        headsCount = 0
        tailsCount = 0
        viewModelScope.launch {
            statsRepository.clearStats()
        }
    }

    fun updateFaceForRotation(rotation: Float) {
        currentFace = if ((rotation / 180).toInt() % 2 == 0) {
            "Heads"
        } else {
            "Tails"
        }
    }

    fun finishToss(current: Context) {
        isTossing = false
        currentFace = finalResult
        tossCount++
        if(finalResult == "Heads") {
            headsCount++
        } else {
            tailsCount++
        }
        viewModelScope.launch {
            statsRepository.saveStats(
                toss = tossCount,
                heads = headsCount,
                tails = tailsCount
            )
        }
        saveTossToDb(current, finalResult)
    }

    fun saveTossToDb(context: Context, finalResult: String) {
        val tossEntity = TossEntity(
            result = finalResult,
            formattedTimeStamp = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(Date(System.currentTimeMillis()))
        )
        val db = CoinDatabase.getDatabase(context)
        val dao = db.coinDao()

        viewModelScope.launch(Dispatchers.IO) {
            dao.insertTossResult(tossEntity)
        }
    }

    private val tossDao = (application as TossACoinApplication).database.coinDao()
    val allTosses: Flow<List<TossEntity>> = tossDao.getAllResults()

    val activeDrawerSelection  = MutableStateFlow(DrawerItems.HOME)
    val _activeScreen  = MutableStateFlow(Screen.HOME)
    val activeScreen : StateFlow<Screen> = _activeScreen.asStateFlow()

    fun setCurrentScreen(screen : Screen){
        if (_activeScreen.value==screen) return
        _activeScreen.value = screen
    }
    fun updateActiveDrawerSelection(drawerItems: DrawerItems) {
        activeDrawerSelection.value = drawerItems
    }

    enum class Screen {
        HOME,
        SETTINGS,
        HISTORY
    }

    enum class DrawerItems{
        HOME,
        SETTINGS,
        HISTORY
    }

    val drawerItems = listOf(
        DrawerItem(
            id = MainViewModel.DrawerItems.HOME,
            title = "Home",
            icon = Icons.Default.Home,
            isLive = true
        ),
        DrawerItem(
            id = MainViewModel.DrawerItems.HISTORY,
            title = "History",
            icon = Icons.Default.DateRange,
            isLive = true // coming soon
        ),
        DrawerItem(
            id = MainViewModel.DrawerItems.SETTINGS,
            title = "Setting",
            icon = Icons.Default.Settings,
            isLive = true // coming soon
        )
    )
}

data class TossStats(
    val toss: Int,
    val heads: Int,
    val tails: Int
)
