package com.xqm.aidemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.xqm.aidemo.ui.*
import com.xqm.aidemo.ui.theme.MyApplicationTheme

// 定义页面类型
sealed class Screen {
    object Main : Screen()
    object Contacts : Screen()
    object Emergency : Screen()
    object Info : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppContent()
                }
            }
        }
    }
}

@Composable
fun AppContent() {
    // 使用 remember 保存当前页面状态
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Main) }

    // 根据当前页面显示不同的内容
    when (currentScreen) {
        is Screen.Main -> {
            MainScreen(
                onNavigateToContacts = { currentScreen = Screen.Contacts },
                onNavigateToEmergency = { currentScreen = Screen.Emergency },
                onNavigateToInfo = { currentScreen = Screen.Info }
            )
        }
        is Screen.Contacts -> {
            ContactsScreen(
                onBack = { currentScreen = Screen.Main }
            )
        }
        is Screen.Emergency -> {
            EmergencyScreen(
                onBack = { currentScreen = Screen.Main }
            )
        }
        is Screen.Info -> {
            InfoScreen(
                onBack = { currentScreen = Screen.Main }
            )
        }
    }
}