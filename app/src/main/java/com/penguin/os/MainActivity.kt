package com.penguin.os

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF09070F)
private val Panel = Color(0xFF191225)
private val Purple = Color(0xFFB879FF)
private val Muted = Color(0xFFB8AFC4)

data class Module(val name: String, val description: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PenguinOSApp() }
    }
}

@Composable
fun PenguinOSApp() {
    val modules = listOf(
        Module("PenguinGram", "Сообщения и общение", Icons.Default.Chat),
        Module("YouTube", "Видео и каналы", Icons.Default.PlayCircle),
        Module("PenguinTok", "Короткие видео", Icons.Default.VideoLibrary),
        Module("Медиатека", "Локальные файлы", Icons.Default.Folder),
        Module("Penguin AI", "Умные помощники", Icons.Default.AutoAwesome),
        Module("Penguin Lab", "Экспериментальные функции", Icons.Default.Science)
    )
    var selected by remember { mutableStateOf("Главная") }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Purple) {
                    listOf("Главная", "Поиск", "Медиатека", "Настройки").forEach { item ->
                        val icon = when(item) {
                            "Главная" -> Icons.Default.Home
                            "Поиск" -> Icons.Default.Search
                            "Медиатека" -> Icons.Default.Folder
                            else -> Icons.Default.Settings
                        }
                        NavigationBarItem(
                            selected = selected == item,
                            onClick = { selected = item },
                            icon = { Icon(icon, contentDescription = item) },
                            label = { Text(item, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🐧", fontSize = 34.sp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("PenguinOS", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Твоя цифровая экосистема", color = Muted, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
                when(selected) {
                    "Главная" -> {
                        Text("Добро пожаловать!", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                        Text("Выбери раздел, чтобы начать", color = Muted)
                        Spacer(Modifier.height(16.dp))
                        LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(modules) { module ->
                                ModuleCard(module) { selected = module.name }
                            }
                        }
                    }
                    "Поиск" -> PlaceholderPage("Поиск", "Поиск по подключённым сервисам появится после настройки официальных API.", Icons.Default.Search)
                    "Медиатека" -> PlaceholderPage("Медиатека", "Здесь будут локальные видео и файлы устройства.", Icons.Default.Folder)
                    "Настройки" -> PlaceholderPage("Настройки", "Общие настройки, безопасность, оформление и управление разделами.", Icons.Default.Settings)
                    else -> {
                        val module = modules.firstOrNull { it.name == selected }
                        PlaceholderPage(selected, "Раздел подготовлен. Подключение сервиса будет добавлено отдельным этапом.", module?.icon ?: Icons.Default.Apps)
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleCard(module: Module, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(142.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(module.icon, contentDescription = null, tint = Purple, modifier = Modifier.size(30.dp))
            Column {
                Text(module.name, fontWeight = FontWeight.Bold, color = Color.White)
                Text(module.description, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun PlaceholderPage(title: String, description: String, icon: ImageVector) {
    Column(Modifier.fillMaxWidth().padding(top = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = Purple, modifier = Modifier.size(54.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Muted)
        Spacer(Modifier.height(20.dp))
        Text("PenguinOS Core 0.1.0", color = Purple, fontSize = 12.sp)
    }
}
