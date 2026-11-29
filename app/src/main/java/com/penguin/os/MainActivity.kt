package com.penguin.os

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF09070F)
private val Panel = Color(0xFF171020)
private val Purple = Color(0xFFB879FF)
private val Muted = Color(0xFFB8AFC4)
private val BorderPurple = Color(0xFF49305F)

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
    BackHandler(enabled = selected != "Главная") { selected = "Главная" }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF120D1B),
                    contentColor = Purple,
                    tonalElevation = 0.dp
                ) {
                    listOf("Главная", "Поиск", "Медиатека", "Настройки").forEach { item ->
                        val icon = when (item) {
                            "Главная" -> Icons.Default.Home
                            "Поиск" -> Icons.Default.Search
                            "Медиатека" -> Icons.Default.Folder
                            else -> Icons.Default.Settings
                        }
                        NavigationBarItem(
                            selected = selected == item || (item == "Главная" && selected in modules.map { it.name }),
                            onClick = { selected = item },
                            icon = { Icon(icon, contentDescription = item) },
                            label = { Text(item, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Purple,
                                selectedTextColor = Purple,
                                indicatorColor = Color(0xFF30203F),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding)
                    .background(Brush.verticalGradient(listOf(Color(0xFF130D1D), Bg)))
                    .padding(horizontal = 18.dp)
            ) {
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selected != "Главная") {
                        IconButton(onClick = { selected = "Главная" }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = Color.White)
                        }
                        Spacer(Modifier.width(4.dp))
                    } else {
                        Text("🐧", fontSize = 32.sp)
                        Spacer(Modifier.width(10.dp))
                    }
                    Column {
                        Text(
                            if (selected == "Главная") "PenguinOS" else selected,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            if (selected == "Главная") "Твоя цифровая экосистема" else "Раздел PenguinOS",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                AnimatedContent(
                    targetState = selected,
                    transitionSpec = {
                        (slideInHorizontally { it / 7 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 9 } + fadeOut())
                    },
                    label = "PenguinOS page transition"
                ) { screen ->
                    when (screen) {
                        "Главная" -> {
                            Column {
                                Text("Добро пожаловать!", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(Modifier.height(4.dp))
                                Text("Всё нужное — в одном месте", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(18.dp))
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(bottom = 20.dp)
                                ) {
                                    items(modules) { module ->
                                        ModuleCard(module) { selected = module.name }
                                    }
                                }
                            }
                        }
                        "Поиск" -> PlaceholderPage("Поиск", "Поиск по подключённым сервисам появится после настройки официальных API.", Icons.Default.Search)
                        "Медиатека" -> PlaceholderPage("Медиатека", "Здесь будут локальные видео и файлы устройства.", Icons.Default.Folder)
                        "Настройки" -> PlaceholderPage("Настройки", "Общие настройки, безопасность, оформление и управление разделами.", Icons.Default.Settings)
                        else -> {
                            val module = modules.firstOrNull { it.name == screen }
                            PlaceholderPage(screen, "Раздел подготовлен. Подключение сервиса будет добавлено отдельным этапом.", module?.icon ?: Icons.Default.Apps)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleCard(module: Module, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(154.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, BorderPurple)
    ) {
        Column(
            Modifier.fillMaxSize()
                .background(Brush.linearGradient(listOf(Color(0xFF241632), Panel)))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                Modifier.size(44.dp).background(Color(0xFF352047), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(module.icon, contentDescription = null, tint = Purple, modifier = Modifier.size(25.dp))
            }
            Column {
                Text(module.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.height(3.dp))
                Text(module.description, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun PlaceholderPage(title: String, description: String, icon: ImageVector) {
    Column(
        Modifier.fillMaxWidth().padding(top = 42.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(88.dp).background(Color(0xFF241632), RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Purple, modifier = Modifier.size(46.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Muted)
        Spacer(Modifier.height(20.dp))
        Text("PenguinOS Core 0.1.0", color = Purple, fontSize = 12.sp)
    }
}
