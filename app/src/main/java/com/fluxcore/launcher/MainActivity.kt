package com.fluxcore.launcher

import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Graphite = Color(0xFF090D14)
private val Panel = Color(0xFF111A28)
private val PanelRaised = Color(0xFF172437)
private val Cyan = Color(0xFF34E8D3)
private val NeonBlue = Color(0xFF508DFF)
private val Violet = Color(0xFFBE59FF)
private val TextPrimary = Color(0xFFEAF2FA)
private val TextMuted = Color(0xFF8494A8)
private val Border = Color(0xFF25364B)
private const val NICKNAME_PREFERENCE = "nickname"

private enum class LauncherPage(val title: String) {
    Home("Главная"),
    Servers("Серверы"),
    News("Новости"),
    Settings("Настройки")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val preferences = getSharedPreferences("flux_core_launcher", Context.MODE_PRIVATE)
        setContent {
            FluxLauncher(
                savedNickname = preferences.getString(NICKNAME_PREFERENCE, "").orEmpty(),
                saveNickname = { nickname ->
                    preferences.edit().putString(NICKNAME_PREFERENCE, nickname).apply()
                }
            )
        }
    }
}

@Composable
fun FluxLauncher(savedNickname: String = "", saveNickname: (String) -> Unit = {}) {
    var nickname by remember { mutableStateOf(savedNickname) }
    var page by remember { mutableStateOf(LauncherPage.Home) }
    var showRegistration by remember { mutableStateOf(nickname.isBlank()) }
    var showLogin by remember { mutableStateOf(false) }
    var selectedServer by remember { mutableStateOf("Основной сервер") }
    var nicknameDraft by remember { mutableStateOf(nickname) }
    var registrationError by remember { mutableStateOf<String?>(null) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isSplashVisible by remember { mutableStateOf(true) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan,
            secondary = NeonBlue,
            background = Graphite,
            surface = Panel,
            onPrimary = Graphite,
            onBackground = TextPrimary,
            onSurface = TextPrimary,
            outline = Border
        )
    ) {
        LaunchedEffect(Unit) {
            delay(1900)
            isSplashVisible = false
        }
        Crossfade(
            targetState = isSplashVisible,
            animationSpec = tween(500, easing = FastOutSlowInEasing),
            label = "splash-transition"
        ) { showingSplash ->
            if (showingSplash) {
                FluxSplashScreen()
            } else {
                Crossfade(
                    targetState = showRegistration,
                    animationSpec = tween(420, easing = FastOutSlowInEasing),
                    label = "registration-transition"
                ) { registering ->
                    if (registering) {
                        RegistrationScreen(
                            nickname = nicknameDraft,
                            isEditing = nickname.isNotBlank(),
                            error = registrationError,
                            onNicknameChange = {
                                nicknameDraft = it
                                registrationError = null
                            },
                            onContinue = {
                                val cleanedNickname = nicknameDraft.trim()
                                if (cleanedNickname.isBlank()) {
                                    registrationError = "Введите Nick_Name, чтобы создать персонажа."
                                } else {
                                    nickname = cleanedNickname
                                    nicknameDraft = cleanedNickname
                                    saveNickname(cleanedNickname)
                                    showRegistration = false
                                }
                            }
                        )
                    } else {
                        LauncherShell(
                            nickname = nickname,
                            page = page,
                            selectedServer = selectedServer,
                            onPageSelected = { page = it },
                            onEditNickname = {
                                nicknameDraft = nickname
                                registrationError = null
                                showRegistration = true
                            },
                            onServerSelected = { selectedServer = it },
                            onLogin = {
                                password = ""
                                showPassword = false
                                showLogin = true
                            }
                        )
                    }
                }
            }
        }

        if (showLogin) {
            LoginDialog(
                nickname = nickname,
                password = password,
                showPassword = showPassword,
                onPasswordChange = { password = it },
                onTogglePasswordVisibility = { showPassword = !showPassword },
                onDismiss = {
                    password = ""
                    showLogin = false
                }
            )
        }
    }
}

@Composable
private fun FluxSplashScreen() {
    val glow by rememberInfiniteTransition(label = "splash-glow").animateFloat(
        initialValue = 0.25f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
        label = "splash-glow-alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF080711), Color(0xFF130C25), Color(0xFF090D14))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 30.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Violet.copy(alpha = 0.2f), Color.Transparent)
                        )
                    )
                    .border(1.dp, Violet.copy(alpha = glow), CircleShape)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.flux_core_logo),
                    contentDescription = "Логотип FLUX-CORE",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
            Column(
                modifier = Modifier.width(300.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "ROLEPLAY  /  MOBILE",
                    color = Cyan,
                    fontSize = 10.sp,
                    letterSpacing = 3.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "FLUX-CORE",
                    color = TextPrimary,
                    fontSize = 34.sp,
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "ТВОЯ ИСТОРИЯ НАЧИНАЕТСЯ ЗДЕСЬ",
                    color = Violet,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(24.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .width(190.dp)
                        .height(3.dp),
                    color = Violet,
                    trackColor = Color.White.copy(alpha = 0.12f)
                )
                Spacer(Modifier.height(9.dp))
                Text("Подготовка лаунчера", color = TextMuted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun RegistrationScreen(
    nickname: String,
    isEditing: Boolean,
    error: String?,
    onNicknameChange: (String) -> Unit,
    onContinue: () -> Unit
) {
    val pulse by rememberInfiniteTransition(label = "registration-glow").animateFloat(
        initialValue = 0.28f,
        targetValue = 0.68f,
        animationSpec = infiniteRepeatable(tween(1700), RepeatMode.Reverse),
        label = "glow-alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Graphite, Color(0xFF0D1827), Color(0xFF09121D))
                )
            )
            .padding(horizontal = 34.dp, vertical = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 32.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Cyan.copy(alpha = 0.12f))
                        .border(1.dp, Cyan.copy(alpha = pulse), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("F", color = Cyan, fontWeight = FontWeight.Black, fontSize = 25.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("FLUX-CORE", color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    Text("ROLEPLAY  /  MOBILE", color = Cyan, fontSize = 10.sp, letterSpacing = 2.4.sp)
                }
            }
            Spacer(Modifier.height(27.dp))
            Text("ТВОЯ ИСТОРИЯ.", color = TextPrimary, fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Text("ТВОЙ ПЕРСОНАЖ.", color = Cyan, fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(
                "Создай профиль, чтобы начать свой путь в городе.",
                color = TextMuted,
                fontSize = 14.sp
            )
        }

        Card(
            modifier = Modifier.width(350.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Panel)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Text(
                    if (isEditing) "ИЗМЕНИТЬ Nick_Name" else "СОЗДАТЬ ПЕРСОНАЖА",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (isEditing) "Обнови имя своего персонажа." else "Укажи имя, которое увидят другие игроки.",
                    color = TextMuted,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = nickname,
                    onValueChange = onNicknameChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Nick_Name") },
                    placeholder = { Text("Например, Alex_River") },
                    isError = error != null,
                    supportingText = error?.let { message -> ({ Text(message) }) },
                    colors = launcherTextFieldColors()
                )
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Graphite)
                ) {
                    Text(
                        if (isEditing) "СОХРАНИТЬ Nick_Name" else "СОЗДАТЬ ПЕРСОНАЖА",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
                Text("Пароль не нужен для создания профиля.", color = TextMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun LauncherShell(
    nickname: String,
    page: LauncherPage,
    selectedServer: String,
    onPageSelected: (LauncherPage) -> Unit,
    onEditNickname: () -> Unit,
    onServerSelected: (String) -> Unit,
    onLogin: () -> Unit
) {
    Scaffold(
        containerColor = Graphite,
        content = { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                NavigationRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(start = 8.dp, top = 8.dp, bottom = 8.dp),
                    containerColor = Graphite
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp, bottom = 18.dp)
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Cyan.copy(alpha = 0.12f))
                                .border(1.dp, Border.copy(alpha = 0.8f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("F", color = Cyan, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        }
                        LauncherPage.entries.forEach { item ->
                            val icon = when (item) {
                                LauncherPage.Home -> Icons.Outlined.Home
                                LauncherPage.Servers -> Icons.Outlined.Dns
                                LauncherPage.News -> Icons.Outlined.Campaign
                                LauncherPage.Settings -> Icons.Outlined.Settings
                            }
                            NavigationRailItem(
                                selected = page == item,
                                onClick = { onPageSelected(item) },
                                icon = { Icon(icon, contentDescription = item.title) },
                                label = { Text(item.title, fontSize = 9.sp) },
                                alwaysShowLabel = false
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Профиль",
                        tint = TextMuted,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 24.dp, top = 16.dp, bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("FLUX-CORE", color = TextPrimary, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                            Text("ROLEPLAY  •  MOBILE", color = Cyan, fontSize = 9.sp, letterSpacing = 2.sp)
                        }
                        Surface(
                            shape = CircleShape,
                            color = Panel,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(7.dp).clip(CircleShape).background(TextMuted))
                                Spacer(Modifier.width(8.dp))
                                Text("СТАТУС: НЕТ ДАННЫХ", color = TextMuted, fontSize = 9.sp, letterSpacing = 0.7.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    AnimatedContent(
                        targetState = page,
                        modifier = Modifier.weight(1f),
                        transitionSpec = {
                            fadeIn(tween(260, easing = FastOutSlowInEasing)) togetherWith
                                fadeOut(tween(170, easing = FastOutSlowInEasing))
                        },
                        label = "page-transition"
                    ) { targetPage ->
                        when (targetPage) {
                            LauncherPage.Home -> HomePage(
                                nickname = nickname,
                                selectedServer = selectedServer,
                                onEditNickname = onEditNickname,
                                onLogin = onLogin
                            )
                            LauncherPage.Servers -> ServersPage(
                                selectedServer = selectedServer,
                                onServerSelected = onServerSelected
                            )
                            LauncherPage.News -> NewsPage()
                            LauncherPage.Settings -> SettingsPage()
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun HomePage(
    nickname: String,
    selectedServer: String,
    onEditNickname: () -> Unit,
    onLogin: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1.12f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            CardPanel(modifier = Modifier.fillMaxWidth(), accent = Cyan) {
                Text("ДОБРО ПОЖАЛОВАТЬ В ГОРОД", color = Cyan, fontSize = 10.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(7.dp))
                Text(nickname, color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Твой персонаж готов к новой истории.", color = TextMuted, fontSize = 12.sp)
                Spacer(Modifier.height(9.dp))
                TextButton(onClick = onEditNickname) {
                    Text("ИЗМЕНИТЬ Nick_Name", color = Cyan, fontSize = 10.sp, letterSpacing = 0.6.sp)
                }
            }

            CardPanel(modifier = Modifier.fillMaxWidth()) {
                Text("ВЫБРАННЫЙ СЕРВЕР", color = TextMuted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(6.dp))
                Text(selectedServer, color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    ServerMetric(label = "СТАТУС", value = "Нет данных")
                    ServerMetric(label = "ИГРОКИ ОНЛАЙН", value = "Нет данных")
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.88f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            CardPanel(modifier = Modifier.fillMaxWidth(), accent = NeonBlue) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ГОТОВ К ИГРЕ?", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Войди в аккаунт, чтобы продолжить.", color = TextMuted, fontSize = 11.sp)
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(NeonBlue.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("01", color = NeonBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onLogin,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Graphite)
                ) {
                    Text("ВОЙТИ В ИГРУ", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }
            }
            CardPanel(modifier = Modifier.fillMaxWidth()) {
                Text("НОВОСТИ ПРОЕКТА", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Новости появятся после подключения сервиса новостей.", color = TextMuted, fontSize = 11.sp)
                Spacer(Modifier.height(6.dp))
                Text("Нет новых публикаций", color = TextMuted.copy(alpha = 0.75f), fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun ServersPage(selectedServer: String, onServerSelected: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PageHeading("СЕРВЕРЫ", "Выбери сервер для своего персонажа.")
        listOf("Основной сервер", "Тестовый сервер").forEach { server ->
            CardPanel(
                modifier = Modifier.fillMaxWidth(),
                accent = if (server == selectedServer) Cyan else null,
                onClick = { onServerSelected(server) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(server, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Статус: Нет данных  •  Онлайн: Нет данных", color = TextMuted, fontSize = 11.sp)
                    }
                    Text(if (server == selectedServer) "ВЫБРАН" else "ВЫБРАТЬ", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun NewsPage() {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PageHeading("НОВОСТИ", "Актуальная информация о мире FLUX-CORE.")
        CardPanel(modifier = Modifier.fillMaxWidth(), accent = NeonBlue) {
            Text("ЛЕНТА ПРОЕКТА", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(6.dp))
            Text("Нет данных", color = TextMuted, fontSize = 12.sp)
            Text("Лента новостей станет доступна после подключения API.", color = TextMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SettingsPage() {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PageHeading("НАСТРОЙКИ ЛАУНЧЕРА", "Настройки интерфейса и подключения.")
        CardPanel(modifier = Modifier.fillMaxWidth()) {
            Text("ПОДКЛЮЧЕНИЕ", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            SettingRow("Авторизация", "Сервер не настроен")
            SettingRow("Сервисы серверов", "Нет данных")
            SettingRow("Обновления", "Проверка не выполнялась")
        }
        Text("Настройки игры и загрузка клиента появятся после подключения игровых сервисов.", color = TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun PageHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(subtitle, color = TextMuted, fontSize = 12.sp)
    }
}

@Composable
private fun SettingRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextPrimary, fontSize = 12.sp)
        Text(value, color = TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun ServerMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = TextMuted, fontSize = 8.sp, letterSpacing = 1.sp)
        Text(value, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CardPanel(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        onClick = onClick ?: {},
        enabled = onClick != null,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = accent?.copy(alpha = 0.34f) ?: Border.copy(alpha = 0.75f)
        ),
        content = {
            Column(modifier = Modifier.padding(17.dp), content = content)
        }
    )
}

@Composable
private fun LoginDialog(
    nickname: String,
    password: String,
    showPassword: Boolean,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("ВХОД В ИГРУ", color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("Авторизация персонажа", color = TextMuted, fontSize = 12.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    singleLine = true,
                    label = { Text("Nick_Name") },
                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                    colors = launcherTextFieldColors()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Пароль") },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = onTogglePasswordVisibility) {
                            Icon(
                                imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (showPassword) "Скрыть пароль" else "Показать пароль",
                                tint = TextMuted
                            )
                        }
                    },
                    colors = launcherTextFieldColors()
                )
                Text(
                    "Сервер авторизации не подключён. Вход недоступен; данные не отправляются.",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {},
                enabled = false,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("СЕРВЕР НЕ НАСТРОЕН")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ЗАКРЫТЬ", color = Cyan)
            }
        }
    )
}

@Composable
private fun launcherTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Cyan,
    unfocusedBorderColor = Border,
    focusedLabelColor = Cyan,
    unfocusedLabelColor = TextMuted,
    cursorColor = Cyan,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = PanelRaised,
    unfocusedContainerColor = PanelRaised
)
