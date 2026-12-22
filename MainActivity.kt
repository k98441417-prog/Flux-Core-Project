package com.fluxcore.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF080F1B)
private val Panel = Color(0xFF111E2E)
private val Cyan = Color(0xFF21D4D0)
private val Muted = Color(0xFF91A4B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FluxLauncher() }
    }
}

@Composable
fun FluxLauncher() {
    var tab by remember { mutableStateOf("Главная") }
    var selectedServer by remember { mutableStateOf("Основной сервер") }
    var showLogin by remember { mutableStateOf(false) }
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf("Добро пожаловать в FLUX-CORE RP") }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Cyan,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Главная", "Серверы", "Новости", "Настройки").forEach {
                    NavigationBarItem(
                        selected = tab == it,
                        onClick = { tab = it },
                        icon = { Text(when(it) { "Главная" -> "⌂"; "Серверы" -> "◉"; "Новости" -> "▤"; else -> "⚙" }, fontSize = 18.sp) },
                        label = { Text(it) }
                    )
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("FLUX-CORE", color = Cyan, fontSize = 25.sp, fontWeight = FontWeight.Black)
                        Text("ROLEPLAY • MOBILE", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
                    }
                    Text("ALPHA 0.1", color = Cyan, fontSize = 11.sp)
                }
                Spacer(Modifier.height(20.dp))
                when (tab) {
                    "Главная" -> {
                        CardBlock {
                            Text("ТВОЯ ИСТОРИЯ НАЧИНАЕТСЯ ЗДЕСЬ", color = Muted, fontSize = 11.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Добро пожаловать", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text("Войди в аккаунт и выбери сервер, чтобы продолжить.", color = Muted)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { showLogin = true }, modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Bg)) {
                                Text("ВОЙТИ В АККАУНТ", fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        CardBlock {
                            Text("ВЫБРАННЫЙ СЕРВЕР", color = Muted, fontSize = 11.sp)
                            Text(selectedServer, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text("Статус: демонстрационные данные", color = Cyan, fontSize = 12.sp)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { notice = "Клиент игры ещё не подключён." },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF20364A))) {
                                Text("ЗАПУСТИТЬ ИГРУ")
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(notice, color = Muted, fontSize = 12.sp)
                    }
                    "Серверы" -> {
                        Text("ВЫБОР СЕРВЕРА", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(12.dp))
                        listOf("Основной сервер", "Тестовый сервер", "Будущий сервер").forEachIndexed { index, name ->
                            CardBlock(Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(name, fontWeight = FontWeight.Bold)
                                        Text(if (index == 2) "Скоро открытие" else "Демо • онлайн не подключён", color = Muted, fontSize = 12.sp)
                                    }
                                    RadioButton(selected = selectedServer == name, onClick = { selectedServer = name })
                                }
                            }
                        }
                    }
                    "Новости" -> {
                        Text("НОВОСТИ ПРОЕКТА", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(12.dp))
                        CardBlock {
                            Text("FLUX-CORE RP", color = Cyan, fontWeight = FontWeight.Bold)
                            Text("Это альфа-версия интерфейса лаунчера. Новости будут загружаться с сервера после подключения backend.")
                        }
                    }
                    else -> {
                        CardBlock {
                            Text("НАСТРОЙКИ", fontWeight = FontWeight.Bold)
                            var notifications by remember { mutableStateOf(true) }
                            var quality by remember { mutableStateOf("Стандартная") }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Уведомления", Modifier.weight(1f))
                                Switch(checked = notifications, onCheckedChange = { notifications = it })
                            }
                            Text("Профиль графики", color = Muted)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Низкая", "Стандартная", "Высокая").forEach {
                                    FilterChip(selected = quality == it, onClick = { quality = it }, label = { Text(it) })
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showLogin) {
            AlertDialog(
                onDismissRequest = { showLogin = false },
                title = { Text("Вход в аккаунт") },
                text = {
                    Column {
                        OutlinedTextField(value = nickname, onValueChange = { nickname = it }, label = { Text("Логин") })
                        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Пароль") })
                        Text("Демонстрационная форма: авторизация не подключена.", color = Muted, fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        notice = if (nickname.isBlank() || password.isBlank()) "Заполни логин и пароль." else "Форма готова; сервер авторизации не подключён."
                        showLogin = false
                    }) { Text("Продолжить") }
                },
                dismissButton = { TextButton(onClick = { showLogin = false }) { Text("Отмена") } }
            )
        }
    }
}

@Composable
private fun CardBlock(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(16.dp), content = content)
    }
}
