
package com.fluxcore.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
    var server by remember { mutableStateOf("Основной сервер") }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg,
        surface = Panel,
        primary = Cyan
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf("Главная", "Серверы", "Новости", "Настройки").forEach {
                        NavigationBarItem(
                            selected = tab == it,
                            onClick = { tab = it },
                            icon = { Text("◆") },
                            label = { Text(it) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize()
                    .padding(padding)
                    .padding(18.dp)
            ) {
                Text(
                    "FLUX-CORE",
                    color = Cyan,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Black
                )
                Text("ROLEPLAY • MOBILE", color = Muted)

                Spacer(Modifier.height(24.dp))

                when (tab) {
                    "Главная" -> {
                        CardPanel {
                            Text("ДОБРО ПОЖАЛОВАТЬ", color = Cyan)
                            Text(
                                "Твоя история начинается здесь",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Выбери сервер и приготовься к игре.",
                                color = Muted
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = {},
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Cyan,
                                    contentColor = Bg
                                )
                            ) {
                                Text("ЗАПУСТИТЬ ИГРУ")
                            }
                        }
                    }

                    "Серверы" -> {
                        Text("ВЫБОР СЕРВЕРА", color = Muted)
                        listOf(
                            "Основной сервер",
                            "Тестовый сервер"
                        ).forEach {
                            CardPanel {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(it, Modifier.weight(1f))
                                    RadioButton(
                                        selected = server == it,
                                        onClick = { server = it }
                                    )
                                }
                            }
                        }
                    }

                    "Новости" -> CardPanel {
                        Text("НОВОСТИ FLUX-CORE", color = Cyan)
                        Text("Скоро здесь появятся новости проекта.")
                    }

                    else -> CardPanel {
                        Text("НАСТРОЙКИ", color = Cyan)
                        Text("Настройки лаунчера появятся здесь.")
                    }
                }
            }
        }
    }
}

@Composable
fun CardPanel(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(
            Modifier.padding(18.dp),
            content = content
        )
    }
}
