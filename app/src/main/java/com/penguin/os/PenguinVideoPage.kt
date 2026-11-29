package com.penguin.os

import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    val accent: Color,
    val tag: String = "Сервис"
)

private val videoProviders = listOf(
    VideoProvider("YouTube", "Видео, каналы и прямые эфиры", "https://m.youtube.com/", Color(0xFFFF4545), "Видео"),
    VideoProvider("Twitch", "Стримы и игровые трансляции", "https://m.twitch.tv/", Color(0xFFAA75FF), "Стримы"),
    VideoProvider("VK Видео", "Видео и авторские каналы", "https://vkvideo.ru/", Color(0xFF5B9BFF), "Видео"),
    VideoProvider("RuTube", "Видео, шоу и телеканалы", "https://rutube.ru/", Color(0xFFFF713D), "Видео")
)

// Curated legal sources with free Russian-language content. Availability and catalog can change.
private val russianFreeCinemaProviders = listOf(
    VideoProvider("Мосфильм", "Бесплатные фильмы на русском языке от киностудии", "https://www.youtube.com/@MosfilmRu", Color(0xFFFFC46B), "Бесплатно"),
    VideoProvider("Смотрим", "Фильмы, сериалы и программы; доступность зависит от региона", "https://smotrim.ru/", Color(0xFF70B7FF), "Бесплатный каталог"),
    VideoProvider("Star Media", "Официальные фильмы и сериалы на русском языке", "https://www.youtube.com/@StarMedia", Color(0xFFB879FF), "Бесплатно"),
    VideoProvider("Ленфильм", "Классика отечественного кино на официальном канале", "https://www.youtube.com/@Lenfilm", Color(0xFF8BD6B0), "Бесплатно"),
    VideoProvider("VK Видео", "Есть бесплатные фильмы и сериалы; проверяй источник публикации", "https://vkvideo.ru/", Color(0xFF5B9BFF), "Есть бесплатно"),
    VideoProvider("RuTube", "Есть бесплатные фильмы и сериалы; проверяй права и условия", "https://rutube.ru/", Color(0xFFFF713D), "Есть бесплатно")
)

@Composable
fun PenguinVideoPage() {
    var section by remember { mutableStateOf("Видео") }
    var selectedProvider by remember { mutableStateOf<VideoProvider?>(null) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = selectedProvider != null) {
        val current = webView
        if (current != null && current.canGoBack()) current.goBack() else selectedProvider = null
    }

    if (selectedProvider != null) {
        Column(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF160E20), Color(0xFF09070F))))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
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
                    Text("Встроенный просмотр • PenguinOS", color = VideoMuted, fontSize = 10.sp)
                }
                Surface(color = Color(0xFF30203F), shape = CircleShape) {
                    Text("P", color = VideoPurple, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp))
                }
            }
            key(selectedProvider!!.url) {
                AndroidView(
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            setBackgroundColor(android.graphics.Color.rgb(9, 7, 15))
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                loadsImagesAutomatically = true
                                mediaPlaybackRequiresUserGesture = true
                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                cacheMode = WebSettings.LOAD_DEFAULT
                                setSupportZoom(false)
                                builtInZoomControls = false
                                displayZoomControls = false
                            }
                            isNestedScrollingEnabled = true
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                }
                            }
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

    Column(
        Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFF160E20), Color(0xFF09070F))))
    ) {
        Text("ТВОЁ ВИДЕОПРОСТРАНСТВО", color = VideoPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(5.dp))
        Text("Смотри в стиле PenguinOS", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text("Платформы и бесплатное кино собраны в одном месте.", color = VideoMuted, fontSize = 12.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(15.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Видео", "Кино").forEach { tab ->
                val selected = section == tab
                val container by animateColorAsState(
                    if (selected) Color(0xFF39234F) else Color(0xFF171020),
                    animationSpec = tween(220), label = "tab color"
                )
                Surface(
                    onClick = { section = tab },
                    color = container,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (selected) VideoPurple.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.08f))
                ) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (tab == "Кино") Icons.Default.Movie else Icons.Default.PlayArrow, contentDescription = null, tint = if (selected) VideoPurple else VideoMuted, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (tab == "Кино") "Кино на русском" else "Видеосервисы", color = if (selected) Color.White else VideoMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        AnimatedContent(
            targetState = section,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.985f, animationSpec = tween(220))) togetherWith fadeOut(tween(140))
            },
            label = "video section transition"
        ) { currentSection ->
            if (currentSection == "Видео") {
                ProviderList(
                    heading = "ВИДЕОПЛАТФОРМЫ",
                    description = "YouTube, Twitch, VK Видео и RuTube — открываются во встроенном окне.",
                    providers = videoProviders
                ) { selectedProvider = it }
            } else {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Tv, contentDescription = null, tint = VideoPurple, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("БЕСПЛАТНОЕ КИНО С РУССКИМ ЯЗЫКОМ", color = VideoPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    }
                    Spacer(Modifier.height(7.dp))
                    Text("Подборка официальных площадок и каналов. Ищи фильмы и сериалы с русской озвучкой или оригинальной русской дорожкой.", color = VideoMuted, fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, VideoPurple.copy(alpha = 0.28f))
                    ) {
                        Box(Modifier.background(Brush.linearGradient(listOf(Color(0xFF38204E), Color(0xFF171020)))).padding(14.dp)) {
                            Column {
                                Text("PENGUINOS FREE CINEMA", color = VideoPurple, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                                Spacer(Modifier.height(5.dp))
                                Text("Фильмы и сериалы без подписки", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text("Бесплатный контент может содержать рекламу и быть ограничен по стране. Перед просмотром проверяй язык дорожки и источник.", color = VideoMuted, fontSize = 11.sp, lineHeight = 16.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(11.dp))
                    ProviderList(
                        heading = "БЕСПЛАТНЫЕ РУССКОЯЗЫЧНЫЕ ИСТОЧНИКИ",
                        description = "Официальные каналы киностудий и легальные каталоги.",
                        providers = russianFreeCinemaProviders
                    ) { selectedProvider = it }
                }
            }
        }
    }
}

@Composable
private fun ProviderList(
    heading: String,
    description: String,
    providers: List<VideoProvider>,
    onSelect: (VideoProvider) -> Unit
) {
    Column {
        Text(heading, color = VideoMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp)
        Spacer(Modifier.height(5.dp))
        Text(description, color = VideoMuted, fontSize = 11.sp, lineHeight = 16.sp)
        Spacer(Modifier.height(9.dp))
        LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 510.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
            contentPadding = PaddingValues(bottom = 14.dp)
        ) {
            items(providers, key = { it.name + it.url }) { provider ->
                ProviderCard(provider) { onSelect(provider) }
            }
        }
    }
}

@Composable
private fun ProviderCard(provider: VideoProvider, onClick: () -> Unit) {
    val accent by animateColorAsState(provider.accent, animationSpec = tween(240), label = "provider accent")
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = VideoPanel),
        shape = RoundedCornerShape(17.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Row(
            Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.10f), VideoPanel))).padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(43.dp).background(accent.copy(alpha = 0.16f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(if (provider.tag == "Видео" || provider.tag == "Стримы") Icons.Default.PlayArrow else Icons.Default.Movie, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(provider.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(provider.subtitle, color = VideoMuted, fontSize = 10.sp, lineHeight = 14.sp)
                Spacer(Modifier.height(5.dp))
                Surface(color = accent.copy(alpha = 0.13f), shape = RoundedCornerShape(6.dp)) {
                    Text(provider.tag, color = accent, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                }
            }
            Spacer(Modifier.width(6.dp))
            Text("Открыть", color = accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
