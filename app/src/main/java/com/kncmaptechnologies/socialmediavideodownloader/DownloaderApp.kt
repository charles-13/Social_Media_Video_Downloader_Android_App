package com.kncmaptechnologies.socialmediavideodownloader

import android.app.Application
import android.util.Log
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

// DownloaderApp.kt - Force update on first launch
class DownloaderApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            YoutubeDL.getInstance().init(this)
            FFmpeg.getInstance().init(this)

            val version = YoutubeDL.getInstance().versionName(this)
            Log.d("DownloaderApp", "yt-dlp version: $version")

            // Force update yt-dlp on every start to get latest fixes
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // Delete old binary to force fresh download
                    val ytDlpDir = File(filesDir, "youtubedl-android")
                    if (ytDlpDir.exists()) {
                        ytDlpDir.deleteRecursively()
                        Log.d("DownloaderApp", "Cleared old yt-dlp binary")
                    }

                    // Re-initialize and update
                    YoutubeDL.getInstance().init(this@DownloaderApp)
                    YoutubeDL.getInstance().updateYoutubeDL(this@DownloaderApp)

                    val newVersion = YoutubeDL.getInstance().versionName(this@DownloaderApp)
                    Log.d("DownloaderApp", "Updated yt-dlp to version: $newVersion")
                } catch (e: Exception) {
                    Log.e("DownloaderApp", "Failed to update yt-dlp", e)
                }
            }
        } catch (e: YoutubeDLException) {
            Log.e("DownloaderApp", "failed to initialize youtubedl-android", e)
        }
    }
}