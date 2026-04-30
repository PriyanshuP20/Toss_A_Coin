package com.littlebridge.tossacoin.utils

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresPermission

fun triggerVibration(context: Context, strength: VibrationEffectStyle) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager)
            .defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    if (!vibrator.hasVibrator()) return

    val effect = when (strength) {
        VibrationEffectStyle.TICK ->
            VibrationEffect.createOneShot(40, 60)

        VibrationEffectStyle.CLICK ->
            VibrationEffect.createOneShot(60, 150)

        VibrationEffectStyle.HEAVY ->
            VibrationEffect.createOneShot(90, 255)
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(effect)
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(effect)
    }
}


enum class VibrationEffectStyle { TICK, CLICK, HEAVY }