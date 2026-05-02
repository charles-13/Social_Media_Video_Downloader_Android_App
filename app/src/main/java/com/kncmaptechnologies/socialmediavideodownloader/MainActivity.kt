package com.kncmaptechnologies.socialmediavideodownloader

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.kncmaptechnologies.socialmediavideodownloader.ui.theme.SocialMediaVideoDownloaderTheme
import kotlinx.coroutines.delay

data class Platform(
    val name: String,
    val icon: String,
    val subtitle: String,
    val color: Color
)

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SocialMediaVideoDownloaderTheme {
                var showSplash by remember { mutableStateOf(true) }
                if (showSplash) {
                    SplashContent(onTimeout = { showSplash = false })
                } else {
                    MainScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun SplashContent(onTimeout: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1B8415)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier.size(180.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground_image),
                    contentDescription = null,
                    modifier = Modifier.padding(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "KNCMAP VIDEO DOWNLOADER",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Welcome Back!",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
    LaunchedEffect(Unit) {
        delay(2000)
        onTimeout()
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val platforms = listOf(
        Platform("TikTok", "🎵", "No watermark", Color.Black),
        Platform("YouTube", "▶️", "Up to 4K", Color(0xFFFF0000)),
        Platform("Instagram", "📸", "Reels & Posts", Color(0xFFE4405F)),
        Platform("Facebook", "📘", "Public Videos", Color(0xFF1877F2)),
        Platform("Twitter", "🐦", "Video Tweets", Color(0xFF1DA1F2)),
        Platform("Reddit", "🤖", "Videos from posts", Color(0xFFFF4500)),
        Platform("Vimeo", "🎬", "High Quality", Color(0xFF1AB7EA)),
        Platform("Twitch", "🎮", "Clips & VODs", Color(0xFF9146FF)),
        Platform("Dailymotion", "🎥", "Video Sharing", Color(0xFF0066DC)),
        Platform("LinkedIn", "💼", "Video Posts", Color(0xFF0077B5)),
        Platform("Pinterest", "📌", "Video Pins", Color(0xFFBD081C)),
        Platform("VK", "🌐", "Russian Social", Color(0xFF4C75A3)),
        Platform("Telegram", "✈️", "Public Videos", Color(0xFF0088CC)),
        Platform("Other", "🌍", "1000+ supported", Color(0xFF667EEA))
    )

    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1B8415), Color(0xFF1B8415))
                        )
                    )
                    .statusBarsPadding()
                    .padding(16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                "KNCMAP VIDEO DOWNLOADER",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            /*val engineVersion = remember { mutableStateOf("...") }
                            LaunchedEffect(Unit) {
                                withContext(Dispatchers.IO) {
                                    val version = com.yausername.youtubedl_android.YoutubeDL.getInstance().versionName(context)
                                    engineVersion.value = version ?: "Unknown"
                                }
                            }
                            Text(
                                "Engine: v${engineVersion.value}",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 10.sp
                            )*/
                        }
                        /*Button(
                            onClick = { viewModel.updateLibrary(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("Update Engine", color = Color.White, fontSize = 10.sp)
                        }*/
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFFF0F2F5))
        ) {
            viewModel.updateStatus?.let { status ->
                Surface(
                    color = Color(0xFFD1ECF1),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = status,
                        color = Color(0xFF0C5460),
                        modifier = Modifier.padding(8.dp),
                        fontSize = 12.sp
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(platforms) { platform ->
                    PlatformCard(platform) { url, quality ->
                        viewModel.downloadVideo(url, quality, platform.name, context)
                    }
                }
            }

            if (viewModel.isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val etaText = if (viewModel.downloadEta > 0) {
                        val minutes = viewModel.downloadEta / 60
                        val seconds = viewModel.downloadEta % 60
                        String.format(" - %d:%02d remaining", minutes, seconds)
                    } else ""
                    
                    val progressText = if (viewModel.downloadProgress > 0f || viewModel.statusMessage == "Processing...") {
                        val sizeText = if (viewModel.downloadSizeInfo.isNotEmpty()) " - ${viewModel.downloadSizeInfo}" else ""
                        "${viewModel.statusMessage} ${viewModel.downloadProgress.toInt()}%$etaText$sizeText"
                    } else {
                        viewModel.statusMessage
                    }

                    Text(
                        text = progressText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (viewModel.downloadProgress > 0f || viewModel.statusMessage == "Processing...") {
                        LinearProgressIndicator(
                            progress = { viewModel.downloadProgress / 100f },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            viewModel.downloadResult?.let { info ->
                ResultCard(info)
            }

            viewModel.error?.let { err ->
                Text(
                    text = err,
                    color = Color.Red,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun PlatformCard(platform: Platform, onDownload: (String, String) -> Unit) {
    var url by remember { mutableStateOf("") }
    var quality by remember { mutableStateOf("best") }
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .background(platform.color, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(platform.icon, fontSize = 24.sp, color = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(platform.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(platform.subtitle, color = Color.Gray, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                placeholder = { Text("${platform.name} URL...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                trailingIcon = {
                    IconButton(onClick = {
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboard.primaryClip?.getItemAt(0)?.text?.let { url = it.toString() }
                    }) {
                        Text("📋")
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Quality: ", fontSize = 14.sp)
                RadioButton(selected = quality == "best", onClick = { quality = "best" })
                Text("Best", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(8.dp))
                RadioButton(selected = quality == "worst", onClick = { quality = "worst" })
                Text("Standard", fontSize = 14.sp)
            }
            Button(
                onClick = { onDownload(url, quality) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = platform.color)
            ) {
                Text("Download")
            }
        }
    }
}

@Composable
fun ResultCard(info: DownloadResult) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = info.thumbnail.ifEmpty { "https://via.placeholder.com/150" },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.LightGray, RoundedCornerShape(10.dp)),
                error = coil.compose.rememberAsyncImagePainter(model = "https://via.placeholder.com/150?text=No+Thumb"),
                placeholder = coil.compose.rememberAsyncImagePainter(model = "https://via.placeholder.com/150?text=Loading")
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(info.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2)
                Text(info.author, color = Color.Gray, fontSize = 14.sp)
                Surface(
                    color = Color(0xFFE9ECEF),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        info.platform,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 11.sp
                    )
                }
            }
        }
        Button(
            onClick = {
                Toast.makeText(context, "Video saved to Downloads/SocialDownloader", Toast.LENGTH_LONG).show()
            },
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28A745))
        ) {
            Text("Video Downloaded")
        }
    }
}
