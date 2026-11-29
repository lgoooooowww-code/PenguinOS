package com.penguin.os

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.OpenInNew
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

private val VideoBg = Color(0xFF09070F)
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

private val cinemaProviders = listOf(
    VideoProvider("Кинопоиск", "Фильмы и сериалы по подписке и покупке", "https://www.kinopoisk.ru/", Color(0xFFFFC247)),
    VideoProvider("Иви", "Онлайн-кинотеатр", "https://www.ivi.ru/", Color(0xFFFF536C)),
    VideoProvider("Okko", "Фильмы, сериалы и подборки", "https://okko.tv/", Color(0xFF9C83FF)),
    VideoProvider("Wink", "Кино, сериалы и телевидение", "https://wink.ru/", Color(0xFFEA6BFF))
)

@Composable
fun PenguinVideoPage() {
    val context = LocalContext.current
    var section by remember { mutableStateOf("Видео") }

    fun openProvider(provider: VideoProvider) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(provider.url))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Не удалось открыть сервис", Toast.LENGTH_SHORT).show()
        }
    }

    Column(Modifier.fillMaxWidth()) {
        Text(
            "Все видеосервисы в одном пространстве",
            color = VideoMuted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf("Видео", "Cinema").forEach { tab ->
                FilterChip(
                    selected = section == tab,
                    onClick = { section = tab },
                    label = { Text(if (tab == "Cinema") "Кино и сериалы" else "Видеоплатформы") },
                    leadingIcon = {
                        Icon(
                            if (tab == "Cinema") Icons.Default.Movie else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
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
            Text("Выбери сервис — PenguinOS откроет его официальный сайт или установленное приложение.", color = VideoMuted, fontSize = 12.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 14.dp)
            ) {
                items(videoProviders) { provider ->
                    ProviderCard(provider = provider, actionLabel = "Открыть") { openProvider(provider) }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Tv, contentDescription = null, tint = VideoPurple, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("PENGUINOS CINEMA", color = VideoPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            }
            Spacer(Modifier.height(7.dp))
            Text("Фильмы и сериалы — через официальные онлайн-кинотеатры.", color = VideoMuted, fontSize = 12.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF38204E), Color(0xFF171020))),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Text("ТВОЙ КИНОЗАЛ", color = VideoPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Выбирай, что посмотреть", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Text("Открой онлайн-кинотеатр и найди фильм или сериал в его каталоге.", color = VideoMuted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("ОНЛАЙН-КИНОТЕАТРЫ", color = VideoMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 14.dp)
            ) {
                items(cinemaProviders) { provider ->
                    ProviderCard(provider = provider, actionLabel = "Смотреть") { openProvider(provider) }
                }
            }
            Text(
                "Доступность фильмов, сериалов и подписок зависит от страны и условий выбранного сервиса. Встроенный общий каталог и единый плеер пока не подключены.",
                color = VideoMuted.copy(alpha = 0.8f),
                fontSize = 10.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun ProviderCard(provider: VideoProvider, actionLabel: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = VideoPanel),
        shape = RoundedCornerShape(17.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, provider.accent.copy(alpha = 0.35f))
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
                    if (provider.name in listOf("Кинопоиск", "Иви", "Okko", "Wink")) Icons.Default.Movie else Icons.Default.PlayArrow,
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
            Icon(Icons.Default.OpenInNew, contentDescription = actionLabel, tint = provider.accent, modifier = Modifier.size(19.dp))
        }
    }
}
