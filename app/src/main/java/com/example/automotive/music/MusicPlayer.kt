package com.example.automotive.music

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri

class MusicPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null

    fun play() {
        if (mediaPlayer == null) {
            val uri = Uri.parse("https://github.com/rafaelreis-hotmart/Audio-Sample-files/raw/master/sample.mp3")
            mediaPlayer = MediaPlayer.create(context, uri)
        }
        mediaPlayer?.start()
    }

    fun pause() {
        mediaPlayer?.pause()
    }

    fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
