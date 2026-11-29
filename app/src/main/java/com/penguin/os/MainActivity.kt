package com.penguin.os

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Network
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.unit.IntOffset
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF09070F)
private val Panel = Color(0xFF171020)
private val Purple = Color(0xFFB879FF)
private val Muted = Color(0xFFB8AFC4)

data class Module(
    val name: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PenguinOSApp() }
    }
}

@Composable
fun PenguinOSApp() {
    val context = LocalContext.current
    var vpnConnected by remember { mutableStateOf(isAnyVpnConnected(context)) }

    DisposableEffect(context) {
        val manager = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                vpnConnected = isAnyVpnConnected(context)
            }
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                vpnConnected = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
            }
            override fun onLost(network: Network) {
                vpnConnected = isAnyVpnConnected(context)
            }
        }
        try {
            manager.registerDefaultNetworkCallback(callback)
        } catch (_: Exception) { }
        onDispose {
            try { manager.unregisterNetworkCallback(callback) } catch (_: Exception) { }
        }
    }

    AnimatedContent(
        targetState = vpnConnected,
        transitionSpec = {
            (fadeIn(animationSpec = tween(260)) + scaleIn(initialScale = 0.985f, animationSpec = tween(260))) togetherWith
                fadeOut(animationSpec = tween(180))
        },
        label = "VPN gate transition"
    ) { connected ->
        if (connected) {
            PenguinOSHome()
        } else {
            VpnEntryPage(
                onOpenVpn = {
                    try {
                        context.startActivity(Intent(android.provider.Settings.ACTION_VPN_SETTINGS))
                    } catch (_: Exception) {
                        context.startActivity(Intent(android.provider.Settings.ACTION_WIRELESS_SETTINGS))
                    }
                },
                onCheckVpn = { vpnConnected = isAnyVpnConnected(context) }
            )
        }
    }
}

private fun isAnyVpnConnected(context: android.content.Context): Boolean {
    return try {
        val manager = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
    } catch (_: Exception) {
        false
    }
}

@Composable
private fun VpnEntryPage(onOpenVpn: () -> Unit, onCheckVpn: () -> Unit) {
    val infinite = rememberInfiniteTransition(label = "VPN glow")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(animation = tween(1450), repeatMode = RepeatMode.Reverse),
        label = "VPN logo pulse"
    )
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF21132F), Color(0xFF09070F))))
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(116.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }
                .background(Color(0xFF321B48), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "PenguinOS",
                modifier = Modifier.size(100.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text("PenguinOS", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Сначала подключись к VPN", color = Purple, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Text(
            "Для входа подключи любой VPN в настройках Android. После подключения вернись сюда — PenguinOS проверит соединение.",
            color = Muted, fontSize = 13.sp, lineHeight = 20.sp
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onOpenVpn,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("Открыть настройки VPN", color = Color(0xFF170D20), fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(11.dp))
        OutlinedButton(
            onClick = onCheckVpn,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Purple)
        ) {
            Text("Проверить подключение", color = Color.White)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Если VPN отключится, PenguinOS автоматически вернёт этот экран.",
            color = Muted.copy(alpha = 0.82f), fontSize = 11.sp, lineHeight = 16.sp
        )
    }
}

@Composable
private fun PenguinOSHome() {
    val modules = listOf(
        Module("ПингвинЧат", "Сообщения и общение", Icons.Default.Chat, Color(0xFF3998FF)),
        Module("ПингвинВидео", "Видео и каналы", Icons.Default.PlayCircle, Color(0xFFFF3B45)),
        Module("ПингвинКлипы", "Короткие видео", Icons.Default.VideoLibrary, Color(0xFF42E8E8)),
        Module("Медиатека", "Фото, видео и файлы", Icons.Default.Folder, Color(0xFFFFB74D)),
        Module("Пингвин ИИ", "Умные помощники", Icons.Default.AutoAwesome, Color(0xFFB879FF)),
        Module("Лаборатория", "Новые и тестовые функции", Icons.Default.Science, Color(0xFF67D69A))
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
                            selected = selected == item,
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
                    .background(Brush.verticalGradient(listOf(Color(0xFF160E20), Bg)))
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
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "Логотип ПингвинOS",
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Column {
                        Text(
                            if (selected == "Главная") "ПингвинOS" else selected,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            if (selected == "Главная") "Твоя цифровая экосистема" else "Всё в одном приложении",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                AnimatedContent(
                    targetState = selected,
                    transitionSpec = {
                        (slideInHorizontally { it / 7 } + fadeIn() + scaleIn(initialScale = 0.97f)) togetherWith
                            (slideOutHorizontally { -it / 9 } + fadeOut())
                    },
                    label = "Переход между экранами"
                ) { screen ->
                    when (screen) {
                        "Главная" -> {
                            Column {
                                Text("Добро пожаловать!", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(Modifier.height(4.dp))
                                Text("Всё нужное — в одном месте", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(20.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("ТВОИ РАЗДЕЛЫ", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                                    Surface(color = Color(0xFF251832), shape = CircleShape) {
                                        Text("6 пространств", color = Purple, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp))
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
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
                        "Поиск" -> PlaceholderPage("Поиск", "Ищи материалы и разделы в одном месте. Подключение поиска по сервисам появится позже.", Icons.Default.Search, Purple)
                        "Медиатека" -> MediaLibraryPage()
                        "Настройки" -> PlaceholderPage("Настройки", "Оформление, безопасность, уведомления и управление разделами ПингвинOS.", Icons.Default.Settings, Purple)
                        "ПингвинВидео" -> PenguinVideoPage()
                        else -> {
                            val module = modules.firstOrNull { it.name == screen }
                            PlaceholderPage(screen, "Это пространство раздела. Подключение соответствующего сервиса добавим отдельным этапом.", module?.icon ?: Icons.Default.Apps, module?.accent ?: Purple)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleCard(module: Module, onClick: () -> Unit) {
    val accent by animateColorAsState(module.accent, label = "Цвет раздела")
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(154.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, module.accent.copy(alpha = 0.38f))
    ) {
        Column(
            Modifier.fillMaxSize()
                .background(Brush.linearGradient(listOf(module.accent.copy(alpha = 0.16f), Panel)))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                Modifier.size(50.dp).background(module.accent.copy(alpha = 0.17f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(module.icon, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
            }
            Column {
                Text(module.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text(module.description, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun PlaceholderPage(title: String, description: String, icon: ImageVector, accent: Color) {
    Column(
        Modifier.fillMaxWidth().padding(top = 42.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(116.dp).background(
                Brush.linearGradient(listOf(accent.copy(alpha = 0.28f), Color(0xFF241632))),
                RoundedCornerShape(36.dp)
            ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(10.dp))
        Text(description, color = Muted, fontSize = 14.sp, lineHeight = 22.sp)
        Spacer(Modifier.height(22.dp))
        Text("ПИНГВИНOS  •  ЯДРО 0.4", color = accent, fontSize = 11.sp, letterSpacing = 1.4.sp)
    }
}


private data class MediaEntry(
    val uri: Uri,
    val name: String,
    val mime: String,
    val size: Long
) {
    val category: String
        get() = when {
            mime.startsWith("image/") -> "Фото"
            mime.startsWith("video/") -> "Видео"
            else -> "Файлы"
        }
}

private fun readMediaEntry(context: android.content.Context, uri: Uri): MediaEntry {
    var name = "Файл"
    var size = 0L
    try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0) name = cursor.getString(nameIndex) ?: name
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex)
            }
        }
    } catch (_: Exception) { }
    return MediaEntry(uri, name, context.contentResolver.getType(uri) ?: "application/octet-stream", size)
}

@Composable
fun MediaLibraryPage() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("penguin_media", android.content.Context.MODE_PRIVATE)
    }

    val initialUris: List<Uri> = remember {
        val saved: Set<String> = prefs.getStringSet("uris", emptySet<String>()) ?: emptySet()
        saved.map { value -> Uri.parse(value) }
    }
    var uris by remember { mutableStateOf<List<Uri>>(initialUris) }
    var selectedFilter by remember { mutableStateOf("Все") }

    val mediaEntries: List<MediaEntry> = remember(uris) {
        uris.map { uri -> readMediaEntry(context, uri) }
    }
    val filters = listOf("Все", "Фото", "Видео", "Файлы")
    val visibleEntries: List<MediaEntry> = if (selectedFilter == "Все") {
        mediaEntries
    } else {
        mediaEntries.filter { entry -> entry.category == selectedFilter }
    }

    val addUris: (List<Uri>) -> Unit = { newUris ->
        newUris.forEach { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Некоторые провайдеры не поддерживают постоянные разрешения.
            }
        }
        uris = (uris + newUris).distinctBy { uri -> uri.toString() }
    }

    val visualPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(50)
    ) { result: List<Uri> ->
        if (result.isNotEmpty()) addUris(result)
    }

    val documentPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { result: List<Uri> ->
        if (result.isNotEmpty()) addUris(result)
    }

    LaunchedEffect(uris) {
        prefs.edit()
            .putStringSet("uris", uris.map { uri -> uri.toString() }.toSet())
            .apply()
    }

    Column(Modifier.fillMaxSize()) {
        Text("Твои файлы в одном месте", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    visualPicker.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageAndVideo
                        )
                    )
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF39234F),
                    contentColor = Color(0xFFEFE2FF)
                ),
                shape = RoundedCornerShape(15.dp)
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Фото и видео", fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = { documentPicker.launch(arrayOf("*/*")) },
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, Color(0xFF76518E)),
                shape = RoundedCornerShape(15.dp)
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Файлы", fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(18.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            filters.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF39234F),
                        selectedLabelColor = Purple
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "МОЯ МЕДИАТЕКА",
                color = Muted,
                fontSize = 11.sp,
                letterSpacing = 1.3.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.weight(1f))
            Text("${mediaEntries.size} файлов", color = Purple, fontSize = 11.sp)
        }
        Spacer(Modifier.height(8.dp))

        if (visibleEntries.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    Modifier.size(92.dp).background(
                        Color(0xFF241632),
                        RoundedCornerShape(28.dp)
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = Color(0xFFFFB74D),
                        modifier = Modifier.size(46.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    if (mediaEntries.isEmpty()) "Пока здесь пусто" else "В этой категории пока пусто",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Добавь фото, видео или документы с телефона",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(visibleEntries, key = { entry -> entry.uri.toString() }) { entry ->
                    MediaFileRow(
                        entry = entry,
                        onOpen = {
                            try {
                                val openIntent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(entry.uri, entry.mime)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(openIntent)
                            } catch (_: Exception) {
                                android.widget.Toast.makeText(
                                    context,
                                    "Не удалось открыть этот файл",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onRemove = {
                            uris = uris.filterNot { uri -> uri == entry.uri }
                        }
                    )
                }
            }
        }

        Text(
            "Файлы остаются на устройстве. ПингвинOS хранит только выбранные ссылки на них.",
            color = Muted.copy(alpha = 0.75f),
            fontSize = 10.sp,
            lineHeight = 14.sp
        )
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun MediaFileRow(entry: MediaEntry, onOpen: () -> Unit, onRemove: () -> Unit) {
    val icon = when (entry.category) {
        "Фото" -> Icons.Default.Image
        "Видео" -> Icons.Default.PlayCircle
        else -> Icons.Default.InsertDriveFile
    }
    val accent = when (entry.category) {
        "Фото" -> Color(0xFFB879FF)
        "Видео" -> Color(0xFFFF5B66)
        else -> Color(0xFFFFB74D)
    }
    var removing by remember(entry.uri) { mutableStateOf(false) }
    val particleProgress = remember(entry.uri) { Animatable(0f) }

    LaunchedEffect(removing) {
        if (removing) {
            particleProgress.animateTo(1f, animationSpec = tween(durationMillis = 560))
            onRemove()
        }
    }

    Box(Modifier.fillMaxWidth()) {
        Card(
            onClick = onOpen,
            enabled = !removing,
            modifier = Modifier.fillMaxWidth().graphicsLayer {
                alpha = 1f - particleProgress.value
                scaleX = 1f - particleProgress.value * 0.045f
                scaleY = 1f - particleProgress.value * 0.045f
            },
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(44.dp).background(accent.copy(alpha = 0.15f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(entry.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1)
                    Text("${entry.category}  •  ${if (entry.size > 0) android.text.format.Formatter.formatShortFileSize(androidx.compose.ui.platform.LocalContext.current, entry.size) else "Размер неизвестен"}", color = Muted, fontSize = 10.sp)
                }
                IconButton(onClick = { if (!removing) removing = true }, enabled = !removing) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Убрать из медиатеки", tint = Muted)
                }
            }
        }

        if (removing) {
            Canvas(Modifier.matchParentSize()) {
                val progress = particleProgress.value
                val center = Offset(size.width / 2f, size.height / 2f)
                val count = 26
                val travel = (size.width.coerceAtLeast(size.height) * 0.48f) * progress
                for (i in 0 until count) {
                    val angle = (2.0 * Math.PI * i / count) + (i % 3) * 0.19
                    val distance = travel * (0.55f + (i % 5) * 0.12f)
                    val x = center.x + kotlin.math.cos(angle).toFloat() * distance
                    val y = center.y + kotlin.math.sin(angle).toFloat() * distance
                    val radius = (2.2f + (i % 3) * 0.7f) * density * (1f - progress * 0.45f)
                    drawCircle(
                        color = if (i % 4 == 0) Color.White.copy(alpha = 1f - progress) else accent.copy(alpha = 1f - progress),
                        radius = radius,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
