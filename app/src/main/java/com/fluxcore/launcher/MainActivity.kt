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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.fluxcore.launcher.data.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.sin

private val Graphite = Color(0xFF071019)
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
    val ping: String = "Ping: нет данных",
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
        delay(1200)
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
    val progress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(1100, easing = LinearEasing),
        label = "splash_progress",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF163650), Color(0xFF0B1B2C), Color(0xFF070F1A)),
                ),
            ),
    ) {
        WinterCityBackdrop(Modifier.fillMaxSize())
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("SERVER 01 • WINTER", color = Color.White.copy(alpha = .7f), fontSize = 9.sp)
                Text("FLUX-CORE ROLEPLAY", color = Color.White.copy(alpha = .7f), fontSize = 9.sp)
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                FluxMark(Modifier.size(76.dp).scale(pulse))
                Spacer(Modifier.height(12.dp))
                Text(
                    "FLUX-CORE",
                    color = Color.White,
                    fontSize = 34.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    "ROLEPLAY",
                    color = Cyan,
                    fontSize = 16.sp,
                    letterSpacing = 8.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text("ЗИМНИЙ СЕЗОН • WINTER SEASON", color = Color.White.copy(alpha = .8f), fontSize = 10.sp)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth(.72f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Panel.copy(alpha = .88f))
                    .border(1.dp, Cyan.copy(alpha = .32f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("ПОДГОТОВКА ЛАУНЧЕРА", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = Cyan,
                    trackColor = Color.White.copy(alpha = .12f),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Настоящая загрузка игры появится вместе с готовым клиентом.",
                    color = Muted,
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Профиль и настройки сохраняются на устройстве", color = Color.White.copy(alpha = .65f), fontSize = 8.sp)
                Text("WINTER BUILD", color = Color.White.copy(alpha = .65f), fontSize = 8.sp)
            }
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
            ServerCard("СЕРВЕР 01 [WINTER]", "Зимний сезон • Основной", "Нет данных"),
            ServerCard("СЕРВЕР 02 [SIBERIA]", "Дополнительный сервер", "Нет данных"),
            ServerCard("СЕРВЕР 03 [TEST ALPHA]", "Тестовый сервер", "Нет данных"),
        )
    }

    if (screen == Screen.HOME) {
        WinterLauncherHome(
            nickname = nickname,
            servers = servers,
            selectedServer = selectedServer,
            onSelectServer = { selectedServer = it },
            onServers = { screen = Screen.SERVERS },
            onNews = { screen = Screen.NEWS },
            onSettings = { screen = Screen.SETTINGS },
            onProfile = { screen = Screen.REGISTER },
            onPlay = { showPlayStatus = true },
        )
    } else {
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
                                    Screen.HOME -> Unit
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
    }

    if (showPlayStatus) {
        PlayStatusDialog(onDismiss = { showPlayStatus = false })
    }
}

@Composable
private fun WinterLauncherHome(
    nickname: String,
    servers: List<ServerCard>,
    selectedServer: Int,
    onSelectServer: (Int) -> Unit,
    onServers: () -> Unit,
    onNews: () -> Unit,
    onSettings: () -> Unit,
    onProfile: () -> Unit,
    onPlay: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxHeight < 400.dp
        val verticalPadding = if (compact) 8.dp else 16.dp
        val horizontalPadding = if (maxWidth < 700.dp) 12.dp else 24.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding)
                .clip(RoundedCornerShape(22.dp))
                .background(Panel.copy(alpha = .88f))
                .border(1.dp, Cyan.copy(alpha = .28f), RoundedCornerShape(22.dp))
                .padding(horizontal = if (compact) 12.dp else 20.dp, vertical = if (compact) 8.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp),
        ) {
            Box(Modifier.fillMaxWidth().height(if (compact) 36.dp else 44.dp)) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clip(CircleShape)
                        .background(Graphite.copy(alpha = .55f))
                        .clickable(onClick = onProfile)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(26.dp).clip(CircleShape).background(Cyan.copy(alpha = .2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Person, null, tint = Cyan, modifier = Modifier.size(15.dp))
                    }
                    Spacer(Modifier.width(7.dp))
                    Column {
                        Text("АККАУНТ", color = Muted, fontSize = 7.sp)
                        Text(nickname.ifBlank { "Nick_Name" }, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.Edit, null, tint = Cyan, modifier = Modifier.size(12.dp))
                }

                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FluxMark(Modifier.size(if (compact) 30.dp else 38.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "FLUX-CORE",
                            color = Color.White,
                            fontSize = if (compact) 13.sp else 17.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            lineHeight = 18.sp,
                        )
                        Text("ROLEPLAY", color = Cyan, fontSize = 8.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                    }
                }

                TextButton(
                    onClick = onSettings,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                    Icon(Icons.Default.Settings, null, tint = Warning, modifier = Modifier.size(15.dp))
                    if (!compact) {
                        Spacer(Modifier.width(5.dp))
                        Text("НАСТРОЙКИ", color = Warning, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "ЛАУНЧЕР ИГРЫ — СЕЗОН WINTER",
                    color = Color.White,
                    fontSize = if (compact) 14.sp else 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = .5.sp,
                    textAlign = TextAlign.Center,
                )
                if (!compact) {
                    Text(
                        "Добро пожаловать в зимний сезон • Winter Build",
                        color = Muted,
                        fontSize = 9.sp,
                    )
                }
            }

            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "ВЫБОР СЕРВЕРА",
                            color = Color(0xFFBAE6FD),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = onServers,
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            modifier = Modifier.height(26.dp),
                        ) {
                            Text("ПОДРОБНЕЕ", color = Cyan, fontSize = 7.sp)
                        }
                    }
                    servers.forEachIndexed { index, server ->
                        WinterServerTile(
                            server = server,
                            selected = selectedServer == index,
                            compact = compact,
                            onClick = { onSelectServer(index) },
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1.05f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 9.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, Cyan.copy(alpha = .3f), RoundedCornerShape(14.dp)),
                    ) {
                        WinterCityBackdrop(Modifier.fillMaxSize())
                        Box(
                            Modifier.fillMaxSize().background(
                                Brush.verticalGradient(
                                    listOf(Color(0xAA07111F), Color(0x2207111F), Color(0xEE07111F)),
                                ),
                            ),
                        )
                        StatusPill("ЗИМНИЙ СЕЗОН", Modifier.align(Alignment.TopStart).padding(10.dp))
                        Column(
                            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                        ) {
                            Text("FLUX-CORE • WINTER", color = Cyan, fontSize = 8.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "ПЕРЕЛОМНАЯ ЭПОХА",
                                color = Color.White,
                                fontSize = if (compact) 12.sp else 16.sp,
                                fontWeight = FontWeight.Black,
                            )
                            Text(
                                "Зимний мир готовится к запуску.",
                                color = Color.White.copy(alpha = .78f),
                                fontSize = 8.sp,
                            )
                        }
                        TextButton(
                            onClick = onNews,
                            modifier = Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 5.dp),
                            contentPadding = PaddingValues(horizontal = 5.dp),
                        ) {
                            Text("НОВОСТИ", color = Color.White, fontSize = 7.sp)
                        }
                    }

                    PanelSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (compact) 58.dp else 72.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).background(Warning.copy(alpha = .14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.WifiOff, null, tint = Warning, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text("ИГРОВОЙ КЛИЕНТ", color = Muted, fontSize = 7.sp, letterSpacing = 1.sp)
                                Text(
                                    "Ещё не подключён",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (!compact) {
                                    Text("Загрузка станет доступна после выхода мода.", color = Muted, fontSize = 7.sp)
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onPlay,
                    modifier = Modifier.weight(1.8f).height(if (compact) 44.dp else 52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Graphite),
                ) {
                    Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(7.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ИГРАТЬ", fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp, lineHeight = 15.sp)
                        Text("КЛИЕНТ ПОКА ГОТОВИТСЯ", fontSize = 7.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = onSettings,
                    modifier = Modifier.weight(1f).height(if (compact) 44.dp else 52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF693C30),
                        contentColor = Color(0xFFFFE6D1),
                    ),
                    border = BorderStroke(1.dp, Warning.copy(alpha = .7f)),
                ) {
                    Icon(Icons.Default.Settings, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("НАСТРОЙКИ", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "СТАТУС СЕРВЕРОВ: ДАННЫЕ НЕДОСТУПНЫ",
                    color = Muted,
                    fontSize = 7.sp,
                )
                Text("WINTER BUILD • ЛАУНЧЕР 0.1.0", color = Muted, fontSize = 7.sp)
            }
        }
    }
}

@Composable
private fun WinterServerTile(
    server: ServerCard,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PanelSurface(
        modifier = modifier
            .animateContentSize()
            .border(
                1.dp,
                if (selected) Cyan.copy(alpha = .82f) else Cyan.copy(alpha = .15f),
                RoundedCornerShape(13.dp),
            )
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    server.name,
                    color = Color.White,
                    fontSize = if (compact) 8.sp else 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                Text(
                    if (compact) "Статус: нет данных" else server.region,
                    color = Muted,
                    fontSize = 7.sp,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(4.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    if (selected) "ВЫБРАН" else "НЕТ ДАННЫХ",
                    color = if (selected) Cyan else Muted,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (!compact) {
                    Text(server.ping, color = Muted, fontSize = 7.sp)
                }
            }
        }
    }
}

@Composable
private fun FluxMark(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = size.minDimension * .075f
        drawLine(
            color = Cyan,
            start = Offset(size.width * .12f, size.height * .15f),
            end = Offset(size.width * .5f, size.height * .86f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Cyan,
            start = Offset(size.width * .5f, size.height * .86f),
            end = Offset(size.width * .88f, size.height * .15f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color(0xFF7DD3FC),
            start = Offset(size.width * .34f, size.height * .16f),
            end = Offset(size.width * .5f, size.height * .48f),
            strokeWidth = stroke * .72f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color(0xFF7DD3FC),
            start = Offset(size.width * .5f, size.height * .48f),
            end = Offset(size.width * .66f, size.height * .16f),
            strokeWidth = stroke * .72f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun WinterCityBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF4A789A), Color(0xFF1E3854), Color(0xFF101A29)),
                endY = h,
            ),
        )
        drawCircle(Color(0xFFBDEBFF).copy(alpha = .5f), radius = h * .035f, center = Offset(w * .77f, h * .21f))

        val buildingColor = Color(0xFF101B2A)
        val windowColor = Color(0xFFFFD18B).copy(alpha = .65f)
        val buildings = listOf(
            floatArrayOf(0f, .08f, .19f, .77f),
            floatArrayOf(.19f, .16f, .32f, .66f),
            floatArrayOf(.69f, .13f, .83f, .71f),
            floatArrayOf(.83f, .06f, 1f, .82f),
        )
        buildings.forEachIndexed { blockIndex, b ->
            val left = b[0] * w
            val top = b[1] * h
            val right = b[2] * w
            val bottom = b[3] * h
            drawRect(buildingColor, Offset(left, top), androidx.compose.ui.geometry.Size(right - left, bottom - top))
            val columns = if (blockIndex % 2 == 0) 3 else 2
            for (row in 0..3) {
                for (column in 0 until columns) {
                    val x = left + (column + .5f) * (right - left) / columns
                    val y = top + (row + .5f) * (bottom - top) / 4f
                    drawRect(
                        color = if ((row + column + blockIndex) % 3 == 0) windowColor else Color(0xFF58748B).copy(alpha = .45f),
                        topLeft = Offset(x - 2f, y - 3f),
                        size = androidx.compose.ui.geometry.Size(4f, 6f),
                    )
                }
            }
        }

        val horizon = Offset(w * .5f, h * .45f)
        drawLine(Color(0xFFB9D7E8).copy(alpha = .25f), horizon, Offset(0f, h), strokeWidth = 1.2f)
        drawLine(Color(0xFFB9D7E8).copy(alpha = .25f), horizon, Offset(w, h), strokeWidth = 1.2f)
        drawLine(Color(0xFFD8E8F0).copy(alpha = .24f), Offset(w * .44f, h * .73f), Offset(w * .25f, h), strokeWidth = 1f)
        drawLine(Color(0xFFD8E8F0).copy(alpha = .24f), Offset(w * .56f, h * .73f), Offset(w * .75f, h), strokeWidth = 1f)
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, Color(0xFF07111F).copy(alpha = .8f)),
                startY = h * .55f,
                endY = h,
            ),
            topLeft = Offset(0f, h * .55f),
            size = androidx.compose.ui.geometry.Size(w, h * .45f),
        )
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
