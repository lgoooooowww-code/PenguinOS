package com.penguin.os

import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tv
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
import androidx.compose.ui.viewinterop.AndroidView

private val VideoPanel = Color(0xFF171020)
private val VideoPurple = Color(0xFFB879FF)
private val VideoMuted = Color(0xFFB8AFC4)

private data class VideoProvider(
    val name: String,
    val subtitle: String,
    val url: String,
    val accent: Color
)

private val videoProviders = listOf(
    VideoProvider("YouTube", "Видео, каналы и трансляции", "https://www.youtube.com/", Color(0xFFFF4545)),
    VideoProvider("Twitch", "Стримы и игровые трансляции", "https://www.twitch.tv/", Color(0xFFAA75FF)),
    VideoProvider("VK Видео", "Видео и авторские каналы", "https://vkvideo.ru/", Color(0xFF5B9BFF)),
    VideoProvider("RuTube", "Видео и телеканалы", "https://rutube.ru/", Color(0xFFFF713D))
)

private val freeCinemaProviders = listOf(
    VideoProvider("ARD Mediathek", "Бесплатные фильмы, сериалы и передачи", "https://www.ardmediathek.de/", Color(0xFFFFB74D)),
    VideoProvider("ZDF", "Бесплатные фильмы, сериалы и документальные проекты", "https://www.zdf.de/", Color(0xFF6FA8FF)),
    VideoProvider("ARTE", "Бесплатное кино и документальные фильмы", "https://www.arte.tv/", Color(0xFFB879FF)),
    VideoProvider("Joyn", "Бесплатный контент с рекламой; часть каталога платная", "https://www.joyn.de/", Color(0xFFFF6D8A)),
    VideoProvider("Pluto TV", "Бесплатные каналы и фильмы с рекламой", "https://pluto.tv/", Color(0xFF69C7FF)),
    VideoProvider("Netzkino", "Бесплатные фильмы с рекламой", "https://www.netzkino.de/", Color(0xFF7ED6A5)),
    VideoProvider("Rakuten TV Free", "Бесплатный раздел с рекламой; доступность зависит от региона", "https://www.rakuten.tv/", Color(0xFFE8A4FF))
)

@Composable
fun PenguinVideoPage() {
    val context = LocalContext.current
    var section by remember { mutableStateOf("Видео") }
    var selectedProvider by remember { mutableStateOf<VideoProvider?>(null) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = selectedProvider != null) {
        val current = webView
        if (current != null && current.canGoBack()) current.goBack() else selectedProvider = null
    }

    if (selectedProvider != null) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    val current = webView
                    if (current != null && current.canGoBack()) current.goBack() else selectedProvider = null
                }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = Color.White)
                }
                Column(Modifier.weight(1f)) {
                    Text(selectedProvider!!.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Просмотр внутри PenguinOS", color = VideoMuted, fontSize = 10.sp)
                }
            }
            key(selectedProvider!!.url) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadsImagesAutomatically = true
                            settings.mediaPlaybackRequiresUserGesture = true
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            webViewClient = WebViewClient()
                            webChromeClient = WebChromeClient()
                            CookieManager.getInstance().setAcceptCookie(true)
                            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                            loadUrl(selectedProvider!!.url)
                            webView = this
                        }
                    },
                    update = { view -> webView = view }
                )
            }
        }
        return
    }

    Column(Modifier.fillMaxWidth()) {
        Text("Видео и бесплатное кино — в одном пространстве", color = VideoMuted, fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf("Видео", "Кино").forEach { tab ->
                FilterChip(
                    selected = section == tab,
                    onClick = { section = tab },
                    label = { Text(if (tab == "Кино") "Бесплатное кино" else "Видеоплатформы") },
                    leadingIcon = {
                        Icon(if (tab == "Кино") Icons.Default.Movie else Icons.Default.PlayArrow, contentDescription = null)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF39234F),
                        selectedLabelColor = VideoPurple,
                        selectedLeadingIconColor = VideoPurple
                    )
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        if (section == "Видео") {
            Text("ВИДЕОПЛАТФОРМЫ", color = VideoMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(5.dp))
            Text("Выбирай сервис: его сайт откроется во встроенном окне PenguinOS.", color = VideoMuted, fontSize = 12.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 540.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 14.dp)
            ) {
                items(videoProviders) { provider ->
                    ProviderCard(provider) { selectedProvider = provider }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Tv, contentDescription = null, tint = VideoPurple, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("PENGUINOS FREE CINEMA", color = VideoPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            }
            Spacer(Modifier.height(7.dp))
            Text("Подборка легальных бесплатных площадок. У некоторых есть реклама, регистрация или ограничения по стране.", color = VideoMuted, fontSize = 12.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFF38204E), Color(0xFF171020))),
                    RoundedCornerShape(20.dp)
                ).padding(16.dp)
            ) {
                Column {
                    Text("ТВОЙ БЕСПЛАТНЫЙ КИНОЗАЛ", color = VideoPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Смотри без платной подписки", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Text("Выбирай бесплатные фильмы и сериалы у официальных правообладателей.", color = VideoMuted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 14.dp)
            ) {
                items(freeCinemaProviders) { provider ->
                    ProviderCard(provider) { selectedProvider = provider }
                }
            }
            Text("Каталоги меняются. Часть фильмов доступна только ограниченное время или в определённых странах. Платные разделы не обходятся.", color = VideoMuted.copy(alpha = 0.8f), fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun ProviderCard(provider: VideoProvider, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = VideoPanel),
        shape = RoundedCornerShape(17.dp),
        border = BorderStroke(1.dp, provider.accent.copy(alpha = 0.35f))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(43.dp).background(provider.accent.copy(alpha = 0.16f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (provider.name in freeCinemaProviders.map { it.name }) Icons.Default.Movie else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = provider.accent,
                    modifier = Modifier.size(25.dp)
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(provider.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(provider.subtitle, color = VideoMuted, fontSize = 10.sp, lineHeight = 14.sp)
            }
            Spacer(Modifier.width(5.dp))
            Text("Открыть", color = provider.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
