package com.fluxcore.launcher

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.fluxcore.launcher.data.AuthRepository
import com.fluxcore.launcher.data.AuthResult
import com.fluxcore.launcher.data.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.sin

private val Graphite = Color(0xFF071019)
private val DeepBlue = Color(0xFF0D1B2A)
private val Panel = Color(0xFF11253A)
private val PanelAlt = Color(0xFF15334A)
private val Cyan = Color(0xFF35D8F2)
private val Teal = Color(0xFF42E0C1)
private val Muted = Color(0xFF91A4B8)
private val Warning = Color(0xFFFFC56D)

private enum class Screen { HOME, SERVERS, NEWS, SETTINGS, REGISTER }

private data class ServerCard(
    val name: String,
    val region: String,
    val status: String,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        setContent { FluxCoreLauncher() }
    }
}

@Composable
fun FluxCoreLauncher() {
    val context = LocalContext.current
    val profileRepository = remember { ProfileRepository(context) }
    val preferences by profileRepository.preferences.collectAsState(
        initial = com.fluxcore.launcher.data.LauncherPreferences()
    )
    val scope = rememberCoroutineScope()
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(900)
        initialized = true
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan,
            background = Graphite,
            surface = Panel,
            onSurface = Color.White,
            onBackground = Color.White,
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Graphite) {
            Box(Modifier.fillMaxSize()) {
                Snowfall(Modifier.fillMaxSize())
                Crossfade(
                    targetState = initialized,
                    label = "launcher_start",
                    animationSpec = tween(650),
                ) { isInitialized ->
                    if (!isInitialized) {
                        SplashScreen()
                    } else {
                        MainShell(
                            nickname = preferences.nickname,
                            graphics = preferences.graphics,
                            autoUpdate = preferences.autoUpdate,
                            onSaveNickname = { scope.launch { profileRepository.saveNickname(it) } },
                            onSaveGraphics = { scope.launch { profileRepository.saveGraphics(it) } },
                            onSaveAutoUpdate = { scope.launch { profileRepository.saveAutoUpdate(it) } },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Snowfall(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "snowfall")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "snow_progress",
    )
    val flakes = remember {
        List(52) {
            floatArrayOf(
                kotlin.random.Random.nextFloat(),
                kotlin.random.Random.nextFloat(),
                kotlin.random.Random.nextFloat() * 1.7f + .7f,
                kotlin.random.Random.nextFloat() * .035f + .008f,
            )
        }
    }

    Canvas(modifier = modifier) {
        flakes.forEachIndexed { index, flake ->
            val yProgress = (flake[1] + progress * flake[2]) % 1f
            val drift = sin((progress * 6.28f) + index) * 9f
            drawCircle(
                color = Color(0xFFD8F3FF).copy(alpha = .34f),
                radius = flake[3] * 2.2f,
                center = Offset(flake[0] * size.width + drift, yProgress * size.height),
            )
        }
    }
}

@Composable
private fun SplashScreen() {
    val transition = rememberInfiniteTransition(label = "splash")
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "logo_pulse",
    )
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "progress",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF153D4A), Graphite, Color(0xFF050A11)),
                    radius = 900f,
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "FLUX",
                color = Color.White,
                fontSize = 52.sp,
                lineHeight = 48.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.scale(pulse),
            )
            Text(
                text = "CORE",
                color = Cyan,
                fontSize = 27.sp,
                letterSpacing = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.scale(pulse),
            )
            Spacer(Modifier.height(34.dp))
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(42.dp),
                color = Teal,
                trackColor = Color(0x1A35D8F2),
                strokeWidth = 3.dp,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "INITIALIZING FLUX-CORE",
                color = Muted,
                fontSize = 10.sp,
                letterSpacing = 2.sp,
            )
        }
    }
}

@Composable
private fun MainShell(
    nickname: String,
    graphics: String,
    autoUpdate: Boolean,
    onSaveNickname: (String) -> Unit,
    onSaveGraphics: (String) -> Unit,
    onSaveAutoUpdate: (Boolean) -> Unit,
) {
    var screen by remember { mutableStateOf(Screen.HOME) }
    var selectedServer by remember { mutableIntStateOf(0) }
    var showPlayStatus by remember { mutableStateOf(false) }
    val servers = remember {
        listOf(
            ServerCard("SERVER 01 [WINTER]", "Зимний сезон • Основной сервер", "Нет данных"),
            ServerCard("SERVER 02", "Дополнительный сервер", "Нет данных"),
            ServerCard("SERVER 03 [TEST]", "Технический сервер", "Нет данных"),
        )
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 12.dp),
    ) {
        LeftRail(
            nickname = nickname,
            selected = screen,
            onScreen = { screen = it },
            onRegister = { screen = Screen.REGISTER },
        )
        Spacer(Modifier.width(18.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            AnimatedVisibility(
                visible = screen != Screen.REGISTER,
                enter = fadeIn(tween(250)),
                exit = fadeOut(tween(180)),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1.55f).fillMaxHeight(),
                    ) {
                        Crossfade(
                            targetState = screen,
                            animationSpec = tween(300),
                            label = "main_screen",
                        ) { target ->
                            when (target) {
                                Screen.HOME -> HomeCenter(
                                    server = servers[selectedServer],
                                    onServers = { screen = Screen.SERVERS },
                                    onPlay = { showPlayStatus = true },
                                )
                                Screen.SERVERS -> ServersCenter(
                                    servers = servers,
                                    selected = selectedServer,
                                    onSelect = {
                                        selectedServer = it
                                        screen = Screen.HOME
                                    },
                                )
                                Screen.NEWS -> NewsCenter()
                                Screen.SETTINGS -> SettingsCenter(
                                    graphics = graphics,
                                    autoUpdate = autoUpdate,
                                    onGraphics = onSaveGraphics,
                                    onAutoUpdate = onSaveAutoUpdate,
                                )
                                Screen.REGISTER -> Unit
                            }
                        }
                    }
                    RightRail(
                        modifier = Modifier.weight(.72f).fillMaxHeight(),
                        nickname = nickname,
                        onPlay = { showPlayStatus = true },
                        onNews = { screen = Screen.NEWS },
                        onEdit = { screen = Screen.REGISTER },
                    )
                }
            }
            AnimatedVisibility(
                visible = screen == Screen.REGISTER,
                enter = fadeIn(tween(250)),
                exit = fadeOut(tween(180)),
            ) {
                RegistrationScreen(
                    nickname = nickname,
                    onSave = { value ->
                        onSaveNickname(value)
                        screen = Screen.HOME
                    },
                    onCancel = { screen = Screen.HOME },
                )
            }
        }
    }

    if (showPlayStatus) {
        PlayStatusDialog(onDismiss = { showPlayStatus = false })
    }
}

@Composable
private fun LeftRail(
    nickname: String,
    selected: Screen,
    onScreen: (Screen) -> Unit,
    onRegister: () -> Unit,
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.width(170.dp).fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text("FLUX", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text(
                "CORE",
                color = Cyan,
                fontSize = 11.sp,
                letterSpacing = 7.sp,
                fontWeight = FontWeight.Black,
            )
            Spacer(Modifier.height(22.dp))
            PanelSurface(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Cyan, PanelAlt))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Person, null, tint = Graphite, modifier = Modifier.size(21.dp))
                    }
                    Spacer(Modifier.width(9.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Nick_Name", color = Muted, fontSize = 8.sp)
                        Text(
                            nickname.ifBlank { "Не создан" },
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                    IconButton(onClick = onRegister, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Edit, null, tint = Cyan, modifier = Modifier.size(15.dp))
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            NavButton("Главная", Icons.Default.Home, selected == Screen.HOME) { onScreen(Screen.HOME) }
            Spacer(Modifier.height(7.dp))
            NavButton("Серверы", Icons.Default.Dns, selected == Screen.SERVERS) { onScreen(Screen.SERVERS) }
            Spacer(Modifier.height(7.dp))
            NavButton("Новости", Icons.Default.Campaign, selected == Screen.NEWS) { onScreen(Screen.NEWS) }
            Spacer(Modifier.height(7.dp))
            NavButton("Настройки", Icons.Default.Settings, selected == Screen.SETTINGS) { onScreen(Screen.SETTINGS) }
        }
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CommunityButton("VK", "ВКонтакте") {
                    openCommunityLink(context, "https://vk.ru/flux.core.official")
                }
                CommunityButton("TG", "Telegram") {
                    openCommunityLink(context, "https://t.me/fluxCoreOfficial")
                }
            }
            Spacer(Modifier.height(9.dp))
            Text("LAUNCHER 0.1.0", color = Muted, fontSize = 8.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun CommunityButton(label: String, description: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Panel)
            .border(1.dp, Color.White.copy(alpha = .08f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = description
                role = Role.Button
            },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

private fun openCommunityLink(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Не найдено приложение для открытия ссылки", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun NavButton(label: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "nav_press")
    Row(
        modifier = Modifier
            .scale(scale)
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (active) PanelAlt else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (active) Cyan.copy(alpha = .45f) else Color.White.copy(alpha = .05f),
                shape = RoundedCornerShape(13.dp),
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (active) Cyan else Muted, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            label,
            color = if (active) Color.White else Muted,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
private fun HomeCenter(server: ServerCard, onServers: () -> Unit, onPlay: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 8.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(188.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF17384C), DeepBlue, Color(0xFF09111B)),
                        )
                    )
                    .border(1.dp, Cyan.copy(alpha = .18f), RoundedCornerShape(20.dp)),
            ) {
                Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                    Text("WINTER SEASON • ROLEPLAY", color = Teal, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(7.dp))
                    Text("ТВОЯ ИСТОРИЯ\nНАЧИНАЕТСЯ ЗДЕСЬ", color = Color.White, fontSize = 21.sp, lineHeight = 25.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(6.dp))
                    Text("Открытый мир. Живые люди. Твои правила.", color = Muted, fontSize = 10.sp)
                }
                Icon(
                    Icons.Default.Bolt,
                    null,
                    tint = Cyan.copy(alpha = .10f),
                    modifier = Modifier.align(Alignment.TopEnd).size(150.dp).padding(18.dp),
                )
                StatusPill("ALPHA 0.1", Modifier.align(Alignment.TopStart).padding(14.dp))
            }
        }
        item {
            PanelSurface(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(42.dp).clip(RoundedCornerShape(11.dp)).background(PanelAlt),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Dns, null, tint = Cyan)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(server.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(server.region, color = Muted, fontSize = 9.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(server.status, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("Ping: нет данных", color = Muted, fontSize = 8.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = onServers) { Text("ИЗМЕНИТЬ", color = Cyan, fontSize = 9.sp) }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("ОНЛАЙН", "Нет данных", Icons.Default.Group, Modifier.weight(1f))
                MetricCard("СТАТУС СЕРВЕРА", "Нет данных", Icons.Default.WifiOff, Modifier.weight(1f))
            }
        }
        item {
            Button(
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Graphite),
            ) {
                Icon(Icons.Default.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text("ВОЙТИ В ИГРУ", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
private fun RightRail(
    modifier: Modifier,
    nickname: String,
    onPlay: () -> Unit,
    onNews: () -> Unit,
    onEdit: () -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PanelSurface(modifier = Modifier.fillMaxWidth()) {
            Text("ПРОФИЛЬ", color = Muted, fontSize = 8.sp, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(7.dp))
            Text(nickname.ifBlank { "Nick_Name не задан" }, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onEdit, modifier = Modifier.height(30.dp), contentPadding = PaddingValues(horizontal = 0.dp)) {
                Icon(Icons.Default.Edit, null, tint = Cyan, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("ИЗМЕНИТЬ НИК", color = Cyan, fontSize = 9.sp)
            }
        }
        PressButton(
            text = "ВОЙТИ В ИГРУ",
            modifier = Modifier.fillMaxWidth().height(62.dp),
            onClick = onPlay,
        )
        PanelSurface(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("НОВОСТИ", color = Muted, fontSize = 8.sp, letterSpacing = 1.4.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = onNews, contentPadding = PaddingValues(0.dp), modifier = Modifier.height(24.dp)) {
                    Text("ВСЕ", color = Cyan, fontSize = 8.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("FLUX-CORE стартовал", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text("Зимний сезон FLUX-CORE Roleplay. Выбери сервер и подготовь профиль.", color = Muted, fontSize = 9.sp)
        }
    }
}

@Composable
private fun PressButton(text: String, modifier: Modifier, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, label = "button_press")
    Button(
        onClick = onClick,
        interactionSource = interaction,
        modifier = modifier.scale(scale),
        shape = RoundedCornerShape(15.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Graphite),
    ) {
        Icon(Icons.Default.PlayArrow, null)
        Spacer(Modifier.width(8.dp))
        Text(text, fontWeight = FontWeight.Black, fontSize = 12.sp)
    }
}

@Composable
private fun ServersCenter(
    servers: List<ServerCard>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("ВЫБОР СЕРВЕРА", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
        Text("Статус и ping появятся после подключения API.", color = Muted, fontSize = 9.sp)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(servers.indices.toList()) { index ->
                val server = servers[index]
                val active = selected == index
                PanelSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .border(
                            1.dp,
                            if (active) Cyan.copy(alpha = .55f) else Color.Transparent,
                            RoundedCornerShape(15.dp),
                        )
                        .clickable { onSelect(index) },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(PanelAlt),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Dns, null, tint = if (active) Cyan else Muted)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(server.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(server.region, color = Muted, fontSize = 9.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(server.status, color = Muted, fontSize = 8.sp)
                            Text("Онлайн: нет данных", color = Muted, fontSize = 8.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewsCenter() {
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item {
            Text("ПОСЛЕДНИЕ ОБНОВЛЕНИЯ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
        items(
            listOf(
                "Интерфейс FLUX-CORE" to "Горизонтальный лаунчер с локальным профилем.",
                "Профиль игрока" to "Локальное сохранение Nick_Name через DataStore.",
                "Авторизация" to "API не подключён. Реальный сервер авторизации доступен после интеграции.",
            )
        ) { (title, body) ->
            PanelSurface(modifier = Modifier.fillMaxWidth()) {
                Row {
                    Icon(Icons.Default.Campaign, null, tint = Cyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(9.dp))
                    Column {
                        Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(body, color = Muted, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCenter(
    graphics: String,
    autoUpdate: Boolean,
    onGraphics: (String) -> Unit,
    onAutoUpdate: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    var cacheMessage by remember { mutableStateOf("Кэш доступен для очистки") }
    var integrityMessage by remember { mutableStateOf("Игровые файлы не подключены") }
    var updateMessage by remember { mutableStateOf("Сервис обновлений не подключён") }
    val scope = rememberCoroutineScope()

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item {
            Text("НАСТРОЙКИ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
        item {
            PanelSurface(modifier = Modifier.fillMaxWidth()) {
                Text("ПРОФИЛЬ ГРАФИКИ КЛИЕНТА", color = Muted, fontSize = 8.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("Low", "Balanced", "High").forEach { option ->
                        FilterChip(
                            selected = graphics == option,
                            onClick = { onGraphics(option) },
                            label = { Text(option, fontSize = 9.sp) },
                        )
                    }
                }
                Text(
                    "Профиль сохранится и будет применён после подключения игрового клиента.",
                    color = Muted,
                    fontSize = 8.sp,
                )
            }
        }
        item {
            PanelSurface(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Автоматическая проверка обновлений", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(updateMessage, color = Muted, fontSize = 8.sp)
                    }
                    Switch(checked = autoUpdate, onCheckedChange = onAutoUpdate)
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        updateMessage = "Сервис обновлений не подключён"
                    },
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Icon(Icons.Default.Update, null, tint = Cyan, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ПРОВЕРИТЬ ОБНОВЛЕНИЯ", color = Cyan, fontSize = 9.sp)
                }
            }
        }
        item {
            PanelSurface(modifier = Modifier.fillMaxWidth()) {
                Text("ФАЙЛЫ И КЭШ", color = Muted, fontSize = 8.sp)
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { integrityMessage = "Игровые файлы не подключены" },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Shield, null, tint = Cyan, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("ПРОВЕРИТЬ ЦЕЛОСТНОСТЬ", color = Cyan, fontSize = 8.sp)
                    }
                    TextButton(
                        onClick = {
                            scope.launch {
                                cacheMessage = "Очистка временного кэша..."
                                val deleted = withContext(Dispatchers.IO) {
                                    clearCache(context.cacheDir)
                                }
                                cacheMessage = if (deleted) {
                                    "Временный кэш очищен"
                                } else {
                                    "Не удалось полностью очистить кэш"
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Delete, null, tint = Cyan, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("ОЧИСТИТЬ КЭШ", color = Cyan, fontSize = 8.sp)
                    }
                }
                Text(integrityMessage, color = Muted, fontSize = 8.sp)
                Text(cacheMessage, color = Muted, fontSize = 8.sp)
            }
        }
        item {
            Text("Версия лаунчера: 0.1.0-alpha", color = Muted, fontSize = 9.sp)
        }
    }
}

private fun clearCache(directory: java.io.File): Boolean =
    directory.listFiles()?.all { it.deleteRecursively() } ?: false

@Composable
private fun RegistrationScreen(
    nickname: String,
    onSave: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var name by remember(nickname) { mutableStateOf(nickname) }
    var error by remember { mutableStateOf("") }
    val valid = Regex("^[A-Za-zА-Яа-я0-9_]{3,16}$").matches(name.trim())

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        PanelSurface(modifier = Modifier.width(420.dp)) {
            Text("ПРОФИЛЬ ИГРОКА", color = Cyan, fontSize = 10.sp, letterSpacing = 1.6.sp)
            Spacer(Modifier.height(12.dp))
            Text("Nick_Name", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(5.dp))
            Text("Ник будет сохранён на этом устройстве.", color = Muted, fontSize = 9.sp)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    error = ""
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Nick_Name") },
                isError = error.isNotBlank(),
                colors = FluxTextFieldColors(),
            )
            if (error.isNotBlank()) {
                Spacer(Modifier.height(5.dp))
                Text(error, color = Color(0xFFFF7777), fontSize = 9.sp)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                    Text("ОТМЕНА", color = Muted)
                }
                Button(
                    onClick = {
                        when {
                            name.trim().isBlank() -> error = "Nick_Name не может быть пустым"
                            !valid -> error = "Используйте 3–16 букв, цифр или _"
                            else -> onSave(name.trim())
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Graphite),
                ) {
                    Text("СОХРАНИТЬ", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PlayStatusDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        shape = RoundedCornerShape(18.dp),
        title = {
            Text(
                "ИГРА ПОКА НЕДОСТУПНА",
                color = Color.White,
                fontWeight = FontWeight.Black,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Мод игры ещё не готов.",
                    color = Cyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
                Text(
                    "Скачивание запускается только после появления готового APK или игрового клиента.",
                    color = Muted,
                    fontSize = 10.sp,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { openCommunityLink(context, "https://t.me/fluxCoreOfficial") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Cyan,
                    contentColor = Graphite,
                ),
            ) {
                Text("ОТКРЫТЬ TELEGRAM")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ЗАКРЫТЬ", color = Muted)
            }
        },
    )
}

@Composable
private fun AuthDialog(nickname: String, onDismiss: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!loading) onDismiss() },
        containerColor = Panel,
        shape = RoundedCornerShape(18.dp),
        title = { Text("АВТОРИЗАЦИЯ", color = Color.White, fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Nick_Name", color = Muted, fontSize = 9.sp)
                Text(nickname.ifBlank { "Не задан" }, color = Cyan, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        message = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Пароль") },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                null,
                                tint = Muted,
                            )
                        }
                    },
                    colors = FluxTextFieldColors(),
                )
                if (message.isNotBlank()) {
                    Text(message, color = Warning, fontSize = 9.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        loading = true
                        val result = AuthRepository().authenticate(nickname, password)
                        loading = false
                        message = when (result) {
                            is AuthResult.Success -> "Авторизация успешна"
                            is AuthResult.Error -> result.message
                        }
                    }
                },
                enabled = !loading,
                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Graphite),
            ) {
                if (loading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.Lock, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ПОДТВЕРДИТЬ")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !loading) {
                Text("ОТМЕНА", color = Muted)
            }
        },
    )
}

@Composable
private fun MetricCard(title: String, value: String, icon: ImageVector, modifier: Modifier) {
    PanelSurface(modifier = modifier) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(7.dp))
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(title, color = Muted, fontSize = 8.sp, letterSpacing = .7.sp)
    }
}

@Composable
private fun StatusPill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Teal.copy(alpha = .14f))
            .border(1.dp, Teal.copy(alpha = .25f), CircleShape)
            .padding(horizontal = 9.dp, vertical = 5.dp),
    ) {
        Text(text, color = Teal, fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PanelSurface(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.animateContentSize(),
        shape = RoundedCornerShape(15.dp),
        color = Panel,
        border = BorderStroke(1.dp, Color.White.copy(alpha = .055f)),
    ) {
        Column(modifier = Modifier.padding(12.dp), content = content)
    }
}

@Composable
private fun FluxTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Cyan,
    unfocusedBorderColor = Muted.copy(alpha = .35f),
    focusedLabelColor = Cyan,
    unfocusedLabelColor = Muted,
    cursorColor = Cyan,
)
