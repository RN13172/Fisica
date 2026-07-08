package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.QuizzesScreen
import com.example.ui.screens.SimulatorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ConceptsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.PhysicsViewModel
import com.example.ui.viewmodel.Screen

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.ui.screens.GoogleAuthScreen
import com.example.ui.screens.t

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PhysicsViewModel = viewModel()
            val settings by viewModel.settingsState.collectAsState()
            val currentLanguage = settings?.language ?: "Español"
            
            val isDarkTheme = when (settings?.themeMode ?: "Sistema") {
                "Oscuro" -> true
                "Claro" -> false
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            
            MyApplicationTheme(darkTheme = isDarkTheme) {
                val showLoginGate = settings?.isLoggedIn != true && !viewModel.hasSkippedAuth
                
                if (showLoginGate) {
                    GoogleAuthScreen(
                        viewModel = viewModel,
                        onContinueAsGuest = { viewModel.hasSkippedAuth = true }
                    )
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            PhysicsBottomBar(
                                currentScreen = viewModel.currentScreen,
                                language = currentLanguage,
                                onScreenSelected = { 
                                    viewModel.currentScreen = it 
                                    // stop any running physics loop if leaving active simulation screen
                                    if (it != Screen.Simulator) {
                                        viewModel.stopSimulation()
                                    }
                                }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = innerPadding.calculateBottomPadding()) // let top screen handle status bars or safe edges
                        ) {
                            when (viewModel.currentScreen) {
                                Screen.Chat -> ChatScreen(viewModel = viewModel)
                                Screen.Simulator -> SimulatorScreen(viewModel = viewModel)
                                Screen.Concepts -> ConceptsScreen(viewModel = viewModel)
                                Screen.Quizzes -> QuizzesScreen(viewModel = viewModel)
                                Screen.Settings -> SettingsScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhysicsBottomBar(
    currentScreen: Screen,
    language: String,
    onScreenSelected: (Screen) -> Unit
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding() // Ensures edge-to-edge support for system nav bars
    ) {
        val navItems = listOf(
            NavigationItem(Screen.Chat, "Asistente".t(language), Icons.Default.ChatBubble, "nav_chat"),
            NavigationItem(Screen.Simulator, "Laboratorio".t(language), Icons.Default.Science, "nav_simulator"),
            NavigationItem(Screen.Concepts, "Fórmulas".t(language), Icons.AutoMirrored.Filled.MenuBook, "nav_concepts"),
            NavigationItem(Screen.Quizzes, "Desafíos".t(language), Icons.Default.AutoAwesome, "nav_quizzes"),
            NavigationItem(Screen.Settings, "Ajustes".t(language), Icons.Default.Settings, "nav_settings")
        )

        navItems.forEach { item ->
            NavigationBarItem(
                selected = currentScreen == item.screen,
                onClick = { onScreenSelected(item.screen) },
                icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                modifier = Modifier.testTag(item.testTag)
            )
        }
    }
}

private data class NavigationItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)
