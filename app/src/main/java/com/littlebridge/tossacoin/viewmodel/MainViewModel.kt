package com.littlebridge.tossacoin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlin.random.Random

class MainViewModel : ViewModel() {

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

    fun startToss() {
        if (isTossing) return
        isTossing = true
        finalResult = if (Random.nextBoolean()) "Heads" else "Tails"
    }
    fun clearStats() {
        tossCount =0
        headsCount = 0
        tailsCount = 0
    }

    fun updateFaceForRotation(rotation: Float) {
        currentFace = if ((rotation / 180).toInt() % 2 == 0) {
            "Heads"
        } else {
            "Tails"
        }
    }

    fun finishToss() {
        isTossing = false
        currentFace = finalResult
        tossCount++
        if(finalResult == "Heads") {
            headsCount++
        } else {
            tailsCount++
        }
    }
}
