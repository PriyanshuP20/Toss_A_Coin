package com.littlebridge.tossacoin.utils

import android.content.Context
import android.media.MediaPlayer
import com.littlebridge.tossacoin.R

object SoundPlayer {

    private var tickPlayer: MediaPlayer? = null
    private var landPlayer: MediaPlayer? = null

    fun init(context: Context) {
        if (tickPlayer == null) {
            tickPlayer = MediaPlayer.create(context, R.raw.sound_spin)
        }
        if (landPlayer == null) {
            landPlayer = MediaPlayer.create(context, R.raw.sound_win)
        }
    }

    fun playTick() {
        tickPlayer?.let {
            it.seekTo(0)
            it.start()
        }
    }

    fun stopTick() {
        tickPlayer?.pause()
        tickPlayer?.seekTo(0)
    }
    fun playLand() {
        stopTick()
        landPlayer?.let {
            it.seekTo(0)
            it.start()
        }
    }

    fun stopAll() {
        tickPlayer?.pause()
        landPlayer?.pause()
        tickPlayer?.seekTo(0)
        landPlayer?.seekTo(0)
    }

    fun release() {
        tickPlayer?.release()
        landPlayer?.release()
        tickPlayer = null
        landPlayer = null
    }
}
