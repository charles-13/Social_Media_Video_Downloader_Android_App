package com.kncmaptechnologies.socialmediavideodownloader

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.util.Locale

data class DownloadResult(
    val title: String,
    val author: String,
    val thumbnail: String,
    val platform: String,
    val downloadUrl: String
)

class MainViewModel : ViewModel() {
    var isLoading by mutableStateOf(false)
    var downloadProgress by mutableStateOf(0f)
    var downloadEta by mutableStateOf(0L)
    var downloadSizeInfo by mutableStateOf("")
    var statusMessage by mutableStateOf("")
    var error by mutableStateOf<String?>(null)
    var downloadResult by mutableStateOf<DownloadResult?>(null)
    var updateStatus by mutableStateOf<String?>(null)

    private val platformNames = mapOf(
        "tiktok" to "TikTok", "youtube" to "YouTube", "instagram" to "Instagram",
        "facebook" to "Facebook", "twitter" to "Twitter", "reddit" to "Reddit",
        "vimeo" to "Vimeo", "twitch" to "Twitch", "dailymotion" to "Dailymotion",
        "linkedin" to "LinkedIn", "pinterest" to "Pinterest", "vk" to "VK",
        "telegram" to "Telegram"
    )

    fun updateLibrary(context: android.content.Context) {
        viewModelScope.launch {
            isLoading = true
            updateStatus = "Checking for updates..."
            try {
                withContext(Dispatchers.IO) {
                    val status = YoutubeDL.getInstance().updateYoutubeDL(context)
                    val version = YoutubeDL.getInstance().versionName(context)
                    updateStatus = "Update status: $status (v$version)"
                }
            } catch (e: Exception) {
                error = "Update failed: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    private suspend fun <T> retry(
        times: Int = 2,
        initialDelay: Long = 3000,
        factor: Double = 2.0,
        block: suspend () -> T
    ): T {
        var currentDelay = initialDelay
        repeat(times - 1) {
            try {
                return block()
            } catch (e: Exception) {
                delay(currentDelay)
                currentDelay = (currentDelay * factor).toLong()
            }
        }
        return block() // last attempt
    }

    private fun saveVideoToPublicDownloads(context: Context, tempFile: File, title: String): String? {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "${title.replace(Regex("[^a-zA-Z0-9]"), "_")}_${System.currentTimeMillis()}.mp4")
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/SocialDownloader")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val contentUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Downloads.EXTERNAL_CONTENT_URI
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

        val uri = resolver.insert(contentUri, contentValues)
        
        uri?.let {
            resolver.openOutputStream(it)?.use { outputStream ->
                FileInputStream(tempFile).use { inputStream ->
                    inputStream.copyTo(outputStream)
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(it, contentValues, null, null)
            }
            return it.toString()
        }
        return null
    }

    fun downloadVideo(url: String, quality: String, platformName: String, context: Context) {
        if (url.isEmpty()) {
            error = "Enter URL"
            return
        }

        viewModelScope.launch {
            isLoading = true
            downloadProgress = 0f
            downloadEta = 0L
            downloadSizeInfo = ""
            statusMessage = "Fetching video info..."
            error = null
            downloadResult = null
            
            try {
                withContext(Dispatchers.IO) {
                    val infoRequest = YoutubeDLRequest(url)
                    infoRequest.addOption("--quiet")
                    infoRequest.addOption("--no-warnings")
                    infoRequest.addOption("--no-check-certificate")
                    infoRequest.addOption("--ignore-errors")
                    infoRequest.addOption("--no-playlist")
                    infoRequest.addOption("--geo-bypass")
                    
                    val userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                    infoRequest.addOption("--user-agent", userAgent)
                    
                    infoRequest.addOption("--add-header", "Accept: text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7")
                    infoRequest.addOption("--add-header", "Accept-Language: en-US,en;q=0.9")
                    infoRequest.addOption("--add-header", "Sec-Fetch-Dest: document")
                    infoRequest.addOption("--add-header", "Sec-Fetch-Mode: navigate")
                    infoRequest.addOption("--add-header", "Sec-Fetch-Site: none")
                    infoRequest.addOption("--add-header", "Sec-Fetch-User: ?1")
                    infoRequest.addOption("--add-header", "Upgrade-Insecure-Requests: 1")
                    
                    if (url.contains("tiktok.com", ignoreCase = true)) {
                        infoRequest.addOption("--referer", "https://www.tiktok.com/")
                        infoRequest.addOption("--extractor-args", "tiktok:api=web")
                    }
                    
                    infoRequest.addOption("--socket-timeout", "45")
                    infoRequest.addOption("--retries", "5")

                    if (quality == "worst") {
                        infoRequest.addOption("-f", "worst[ext=mp4]")
                    } else {
                        infoRequest.addOption("-f", "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best")
                    }
                    
                    val info = try {
                        retry { YoutubeDL.getInstance().getInfo(infoRequest) }
                    } catch (e: Exception) {
                        if (url.contains("tiktok.com")) {
                            val fallbackRequest = YoutubeDLRequest(url)
                            fallbackRequest.addOption("--user-agent", userAgent)
                            fallbackRequest.addOption("--extractor-args", "tiktok:api_hostname=api16-normal-c-useast1a.tiktokv.com;tiktok:app_name=musical_ly")
                            fallbackRequest.addOption("--referer", "https://www.tiktok.com/")
                            retry { YoutubeDL.getInstance().getInfo(fallbackRequest) }
                        } else {
                            throw e
                        }
                    }

                    val title = info.title ?: "Video"
                    val author = info.uploader ?: platformName
                    val thumbnail = info.thumbnail ?: ""
                    val extractor = info.extractor?.lowercase() ?: "unknown"
                    val displayPlatform = platformNames[extractor] ?: extractor.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                    
                    // Download to cache first
                    val tempFile = File(context.cacheDir, "temp_video_${System.currentTimeMillis()}.mp4")

                    val downloadRequest = YoutubeDLRequest(url)
                    downloadRequest.addOption("-o", tempFile.absolutePath)
                    downloadRequest.addOption("--quiet")
                    downloadRequest.addOption("--no-warnings")
                    downloadRequest.addOption("--no-check-certificate")
                    downloadRequest.addOption("--ignore-errors")
                    downloadRequest.addOption("--user-agent", userAgent)
                    downloadRequest.addOption("--socket-timeout", "90")
                    downloadRequest.addOption("--retries", "5")
                    downloadRequest.addOption("--continue")

                    if (url.contains("tiktok.com", ignoreCase = true)) {
                        downloadRequest.addOption("--referer", "https://www.tiktok.com/")
                        downloadRequest.addOption("--extractor-args", "tiktok:api=web")
                    }

                    if (quality == "worst") {
                        downloadRequest.addOption("-f", "worst[ext=mp4]")
                    } else {
                        downloadRequest.addOption("-f", "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best")
                    }

                    statusMessage = "Processing..."
                    retry {
                        YoutubeDL.getInstance().execute(downloadRequest) { progress, eta, line ->
                            downloadProgress = progress
                            downloadEta = eta
                            
                            // Parse line for size and speed info
                            // Example: [download]  10.0% of 10.51MiB at  1.02MiB/s ETA 00:08
                            val sizeMatch = Regex("""([\d\.]+[KMG]i?B)\s+of\s+([\d\.]+[KMG]i?B)""").find(line)
                            val totalMatch = Regex("""of\s+([\d\.]+[KMG]i?B)""").find(line)
                            val speedMatch = Regex("""at\s+([\d\.]+[KMG]i?B/s)""").find(line)
                            
                            val sizePart = when {
                                sizeMatch != null -> "${sizeMatch.groupValues[1]} / ${sizeMatch.groupValues[2]}"
                                totalMatch != null -> "Total: ${totalMatch.groupValues[1]}"
                                else -> ""
                            }
                            
                            val speedPart = speedMatch?.groupValues?.get(1) ?: ""
                            
                            downloadSizeInfo = when {
                                sizePart.isNotEmpty() && speedPart.isNotEmpty() -> "$sizePart ($speedPart)"
                                sizePart.isNotEmpty() -> sizePart
                                speedPart.isNotEmpty() -> speedPart
                                else -> ""
                            }
                        }
                    }

                    statusMessage = "Saving video..."
                    if (tempFile.exists() && tempFile.length() > 0) {
                        val publicUrl = saveVideoToPublicDownloads(context, tempFile, title)
                        if (publicUrl != null) {
                            downloadResult = DownloadResult(
                                title = title,
                                author = author,
                                thumbnail = thumbnail,
                                platform = displayPlatform,
                                downloadUrl = publicUrl
                            )
                        } else {
                            throw Exception("Failed to save to public Downloads")
                        }
                        tempFile.delete()
                    } else {
                        throw Exception("Download failed - file not saved")
                    }
                }
            } catch (e: Exception) {
                error = e.message ?: "Unknown error"
            } finally {
                isLoading = false
            }
        }
    }
}
