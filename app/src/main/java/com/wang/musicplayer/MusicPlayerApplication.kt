package com.wang.musicplayer

import android.app.Application
import android.util.Log
import com.yausername.aria2c.Aria2c
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL

class MusicPlayerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            // YoutubeDL.init() internally initializes Python as well
            YoutubeDL.getInstance().init(this)
            FFmpeg.getInstance().init(this)
            Aria2c.getInstance().init(this)
        } catch (e: Exception) {
            Log.e("MusicPlayerApp", "Failed to initialize YoutubeDL or FFmpeg", e)
        }
    }
}
