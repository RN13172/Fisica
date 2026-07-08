package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import com.example.data.local.FriendEntity
import com.example.data.local.RegisteredUserEntity
import com.example.data.local.ChallengeDuelEntity
import com.example.ui.viewmodel.PhysicsViewModel
import com.example.ui.screens.t

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(viewModel: PhysicsViewModel) {
    val settings by viewModel.settingsState.collectAsState()
    val friendsList by viewModel.friendsState.collectAsState()
    val registeredUsers by viewModel.registeredUsersState.collectAsState()
    val duelsHistory by viewModel.duelsState.collectAsState()
    val scrollState = rememberScrollState()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddFriendDialog by remember { mutableStateOf(false) }
    var duelFriendTarget by remember { mutableStateOf<FriendEntity?>(null) }

    // Loaded settings mapped directly to mutable screen states for editing
    var levelSelection by remember { mutableStateOf("Básico") }
    var paceSelection by remember { mutableStateOf("Normal") }
    var themeSelection by remember { mutableStateOf("Sistema") }
    var apiOptimizedSelection by remember { mutableStateOf("Optimizado") }
    var languageSelection by remember { mutableStateOf("Español") }

    // Synchronize inputs with flow once loaded
    LaunchedEffect(settings) {
        settings?.let {
            levelSelection = it.studyLevel
            paceSelection = it.studyPace
            themeSelection = it.themeMode
            apiOptimizedSelection = it.apiOptimizationMode
            languageSelection = it.language
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Improved high-polish elegant header layout
        Surface(
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Ajustes",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ajustes de Aprendizaje".t(languageSelection),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Personaliza tu asistente, tu nivel educativo y racha de física.".t(languageSelection),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Form fields
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Google/Gmail Sincronizacion de Perfil Escolar
            if (settings?.isLoggedIn == true) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Profile color initial bubble
                        val avatarColorString = if (settings?.userPhotoUrl?.startsWith("#") == true) settings?.userPhotoUrl!! else "#3D5A80"
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color(android.graphics.Color.parseColor(avatarColorString))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = getAvatarEmoji(settings?.avatarId ?: "einstein"),
                                fontSize = 26.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = settings?.userName ?: "Estudiante de Física",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (settings?.customUsername?.isNotBlank() == true) {
                                Text(
                                    text = "@" + settings?.customUsername!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = settings?.userEmail ?: "correo@gmail.com",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            val streak = settings?.streakCount ?: 0
                            val bestStreak = settings?.bestStreakCount ?: 0
                            if (streak > 0 || bestStreak > 0) {
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("🔥", fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "$streak d.",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFD97706)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = "racha",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("👑", fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "$bestStreak d.",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFF59E0B)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = "mejor",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "Sincronizado",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                    modifier = Modifier.clickable { showEditProfileDialog = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit, 
                                            contentDescription = null, 
                                            modifier = Modifier.size(10.dp), 
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Editar Perfil",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = { viewModel.signOut() },
                            modifier = Modifier.testTag("settings_logout_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Cerrar sesión",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            } else {
                var showInlineAccountChooser by remember { mutableStateOf(false) }
                var showInlineRegisterChooser by remember { mutableStateOf(false) }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Mi Perfil Escolar",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Registra tu perfil en la nube iniciando sesión con tus credenciales de Google o Gmail de forma segura para desbloquear la sincronización inteligente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Button 1: Google Iniciar Sesion
                            Button(
                                onClick = { showInlineAccountChooser = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f).height(40.dp).testTag("inline_google_login"),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Google", style = MaterialTheme.typography.labelMedium)
                            }

                            // Button 2: Gmail Registrarse
                            Button(
                                onClick = { showInlineRegisterChooser = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier.weight(1f).height(40.dp).testTag("inline_google_register"),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Gmail", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                // Dialog implementations in the Settings view
                if (showInlineAccountChooser) {
                    GoogleAccountChooserDialog(
                        viewModel = viewModel,
                        onDismiss = { showInlineAccountChooser = false },
                        onAccountSelected = { email, name, avatarColor ->
                            showInlineAccountChooser = false
                            viewModel.logInOnlyIfRegistered(email, name, avatarColor) {}
                        }
                    )
                }

                if (showInlineRegisterChooser) {
                    CustomGmailRegisterDialog(
                        onDismiss = { showInlineRegisterChooser = false },
                        onRegisterCompleted = { email, name, username, avatarId, avatarColor ->
                            showInlineRegisterChooser = false
                            viewModel.signInWithGoogle(email, name, avatarColor, username, avatarId)
                        }
                    )
                }
            }

            // --- COMMUNITY & FRIENDS SECTION ---
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.People,
                                contentDescription = "Friends",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Mis Amigos / Comunidad",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Button(
                            onClick = { showAddFriendDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp).testTag("settings_add_friend_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Agregar", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Compara tus puntos de experiencia (XP) acumulados resolviendo trivias y desafíos matemáticos de física.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (friendsList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No tienes amigos agregados aún.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            friendsList.forEach { friend ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Friend Avatar Circle
                                        val friendColorHex = if (friend.avatarColor.startsWith("#")) friend.avatarColor else "#3D5A80"
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(Color(android.graphics.Color.parseColor(friendColorHex))),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = getAvatarEmoji(friend.avatarId),
                                                fontSize = 20.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = friend.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "@" + friend.username.replace("@", ""),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        // Friend XP block
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = "XP",
                                                tint = Color(0xFFF1C40F),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "${friend.xp} XP",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        // Challenge Button
                                        Button(
                                            onClick = { duelFriendTarget = friend },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                                            contentPadding = PaddingValues(horizontal = 8.dp),
                                            modifier = Modifier.height(28.dp).testTag("challenge_friend_${friend.id}")
                                        ) {
                                            Text("Duelo", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        // Delete friend action icon
                                        IconButton(
                                            onClick = { viewModel.removeFriend(friend.id) },
                                            modifier = Modifier.size(24.dp).testTag("delete_friend_${friend.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Eliminar amigo",
                                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // PVP Challenge History Timeline
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("⚔️", fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Duelos de Física Recientes (PVP)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (duelsHistory.isNotEmpty()) {
                                    IconButton(
                                        onClick = { viewModel.clearChallengeHistory() },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteSweep,
                                            contentDescription = "Limpiar historial",
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (duelsHistory.isEmpty()) {
                                Text(
                                    text = "Ningún duelo registrado todavía. ¡Reta a un compañero arriba!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    duelsHistory.take(5).forEach { duel ->
                                        Card(
                                            shape = RoundedCornerShape(8.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Duelo de ${duel.topicName}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "vs ${duel.friendName}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = "Tú: ${duel.yourScore}/3 (${duel.yourTimeSeconds}s) | Rival: ${duel.friendScore}/3 (${duel.friendTimeSeconds}s)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.outline,
                                                        fontSize = 11.sp
                                                    )
                                                }

                                                val badgeColor = when (duel.winnerName) {
                                                    "Tú" -> Color(0xFF2A9D8F)
                                                    "Empate" -> Color(0xFFE9C46A)
                                                    else -> Color(0xFFE76F51)
                                                }
                                                val badgeText = when (duel.winnerName) {
                                                    "Tú" -> "Victoria 🏆"
                                                    "Empate" -> "Empate ⚖️"
                                                    else -> "Derrota 🎯"
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(badgeColor.copy(alpha = 0.12f))
                                                        .border(1.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = badgeText,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = badgeColor,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tema de Visualización (Modo Claro/Oscuro) para fatiga visual
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Brightness4,
                            contentDescription = "Tema de Pantalla",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tema de Visualización",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Elige un tema visual cómodo para reducir la fatiga visual durante tus largas sesiones de estudio nocturno o diurno.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val themeOptions = listOf(
                            Triple("Claro", "Modo Claro ☀️", Icons.Default.LightMode),
                            Triple("Oscuro", "Modo Oscuro 🌙", Icons.Default.DarkMode),
                            Triple("Sistema", "Sistema 💻", Icons.Default.Settings)
                        )

                        themeOptions.forEach { (mode, label, icon) ->
                            val isSelected = themeSelection == mode
                            FilterChip(
                                selected = isSelected,
                                onClick = { 
                                    themeSelection = mode
                                    // Update instantly so they see the result immediately
                                    viewModel.updateSettings(
                                        level = levelSelection,
                                        pace = paceSelection,
                                        notes = settings?.customNotes ?: "",
                                        themeMode = mode,
                                        skipChatMessage = true,
                                        language = languageSelection
                                    )
                                },
                                label = { Text(label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("chip_theme_$mode")
                            )
                        }
                    }
                }
            }

            // Optimización de Consumo de IA para reducir la necesidad de usar la IA
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.OfflineBolt,
                            contentDescription = "Optimización de IA",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Optimización de Consumo de IA",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Optimiza las llamadas a la API de Gemini para un aprendizaje híbrido, ultra rápido y de bajo consumo de IA. El modo optimizado prioriza resolver tus dudas de forma 100% local e interactiva utilizando bibliotecas pedagógicas pre-entrenadas offline, reduciendo la necesidad de usar la IA externa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val optimizationOptions = listOf(
                            Triple("Optimizado", "Inteligencia Híbrida 🧠 (Local + IA)", Icons.Default.OfflineBolt),
                            Triple("Directo", "Modo Online 🌐 (Solo IA)", Icons.Default.Cloud)
                        )

                        optimizationOptions.forEach { (mode, label, icon) ->
                            val isSelected = apiOptimizedSelection == mode
                            FilterChip(
                                selected = isSelected,
                                onClick = { 
                                    apiOptimizedSelection = mode
                                    // Update instantly so they see the result immediately
                                    viewModel.updateSettings(
                                        level = levelSelection,
                                        pace = paceSelection,
                                        notes = settings?.customNotes ?: "",
                                        themeMode = themeSelection,
                                        apiOptimizationMode = mode,
                                        skipChatMessage = true,
                                        language = languageSelection
                                    )
                                },
                                label = { Text(label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("chip_api_$mode")
                            )
                        }
                    }
                }
            }

            // Section 1: Nivel de Estudio
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = "Level",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Nivel de Estudio".t(languageSelection),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Afecta la complejidad de los problemas, explicaciones matemáticas y el rigor de los conceptos.".t(languageSelection),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Básico", "Intermedio", "Avanzado").forEach { level ->
                            val isSelected = levelSelection == level
                            FilterChip(
                                selected = isSelected,
                                onClick = { 
                                    levelSelection = level
                                    viewModel.updateSettings(
                                        level = level,
                                        pace = paceSelection,
                                        notes = settings?.customNotes ?: "",
                                        themeMode = themeSelection,
                                        apiOptimizationMode = apiOptimizedSelection,
                                        skipChatMessage = true,
                                        language = languageSelection
                                    )
                                },
                                label = { Text(level) },
                                leadingIcon = if (isSelected) {
                                    { Icon(imageVector = Icons.Default.Check, contentDescription = "Selected", modifier = Modifier.size(16.dp)) }
                                } else null,
                                modifier = Modifier.testTag("chip_level_$level")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when(levelSelection) {
                            "Básico" -> "📚 Primaria / Secundaria Básica. Fórmulas sencillas, conceptos explicados con analogías de animales, juguetes y naturaleza."
                            "Intermedio" -> "🏫 Preparatoria / Bachillerato. Álgebra simple, ecuaciones de cinemática (v=d/t, F=ma), vectores básicos explicados paso a paso."
                            else -> "⚡ Universitario / Superior. Análisis dimensional, vectores completos, deducciones analíticas de energía y explicaciones rigurosas."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Section 2: Ritmo de Estudio
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "Pace",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ritmo de Explicación".t(languageSelection),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Elige la velocidad del diálogo y el detalle con el que Fisiquín desglosará los temas:".t(languageSelection),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Lento", "Normal", "Rápido").forEach { pace ->
                            val isSelected = paceSelection == pace
                            FilterChip(
                                selected = isSelected,
                                onClick = { 
                                    paceSelection = pace
                                    viewModel.updateSettings(
                                        level = levelSelection,
                                        pace = pace,
                                        notes = settings?.customNotes ?: "",
                                        themeMode = themeSelection,
                                        apiOptimizationMode = apiOptimizedSelection,
                                        skipChatMessage = true,
                                        language = languageSelection
                                    )
                                },
                                label = { Text(pace) },
                                leadingIcon = if (isSelected) {
                                    { Icon(imageVector = Icons.Default.Check, contentDescription = "Selected", modifier = Modifier.size(16.dp)) }
                                } else null,
                                modifier = Modifier.testTag("chip_pace_$pace")
                            )
                        }
                    }
                }
            }

            // Section 3: Idioma del Asistente
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Idioma",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Idioma del Asistente",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Selecciona el idioma en el que deseas resolver tus dudas, responder cuestionarios y recibir explicaciones de Fisiquín:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Español", "English", "Português", "Français", "Deutsch").forEach { lang ->
                            val isSelected = languageSelection == lang
                            FilterChip(
                                selected = isSelected,
                                onClick = { 
                                    languageSelection = lang
                                    viewModel.updateSettings(
                                        level = levelSelection,
                                        pace = paceSelection,
                                        notes = settings?.customNotes ?: "",
                                        themeMode = themeSelection,
                                        apiOptimizationMode = apiOptimizedSelection,
                                        skipChatMessage = true,
                                        language = lang
                                    )
                                },
                                label = { Text(lang) },
                                leadingIcon = if (isSelected) {
                                    { Icon(imageVector = Icons.Default.Check, contentDescription = "Selected", modifier = Modifier.size(16.dp)) }
                                } else null,
                                modifier = Modifier.testTag("chip_lang_$lang")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when(languageSelection) {
                            "English" -> "🇺🇸 English mode activated! Chat, answers checking, and quizzes will be generated in English."
                            "Português" -> "🇧🇷 Modo Português ativado! Bate-papo, correção e questionários em português."
                            "Français" -> "🇫🇷 Mode Français activé ! Chat, corrections et quiz en français."
                            "Deutsch" -> "🇩🇪 Deutsch-Modus aktiviert! Chat, Korrekturen und Quiz auf Deutsch."
                            else -> "🇪🇸 ¡Modo Español activo! Chat, correcciones y cuestionarios en español."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Save settings action trigger button
            Button(
                onClick = {
                    viewModel.updateSettings(levelSelection, paceSelection, settings?.customNotes ?: "", themeMode = themeSelection, apiOptimizationMode = apiOptimizedSelection, customApiKey = "", language = languageSelection)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_save_button")
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = "Guardar".t(languageSelection))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardar Configuración Personalizada".t(languageSelection))
            }

            Spacer(modifier = Modifier.height(10.dp))
            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    if (showEditProfileDialog && settings?.isLoggedIn == true) {
        val avatarColorString = if (settings?.userPhotoUrl?.startsWith("#") == true) settings?.userPhotoUrl!! else "#3D5A80"
        EditProfileDialog(
            currentName = settings?.userName ?: "",
            currentUsername = settings?.customUsername ?: "",
            currentAvatarId = settings?.avatarId ?: "einstein",
            currentColorHex = avatarColorString,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, username, avatarId, colorHex ->
                showEditProfileDialog = false
                viewModel.updateProfile(name, username, avatarId, colorHex)
            }
        )
    }

    if (showAddFriendDialog) {
        AddFriendDialog(
            registeredUsers = registeredUsers,
            friendsList = friendsList,
            onDismiss = { showAddFriendDialog = false },
            onAdd = { name, username, avatarId, colorHex, xp ->
                showAddFriendDialog = false
                viewModel.addFriend(name, username, avatarId, colorHex, xp)
            }
        )
    }

    // --- Dynamic Challenge / Duel Dialog Overlays ---

    // 1. Topic Challenge Selection Picker Dialog
    if (duelFriendTarget != null) {
        AlertDialog(
            onDismissRequest = { duelFriendTarget = null },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { duelFriendTarget = null }) {
                    Text("Cancelar")
                }
            },
            title = {
                Text(
                    text = "Lanzar Desafío PVP ⚔️",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Selecciona el tema de física para batirte en duelo rápido contra ${duelFriendTarget!!.name}. Se te presentarán 3 preguntas de opción múltiple.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val topics = listOf(
                        "Cinemática y Movimiento",
                        "Fuerzas y Dinámica",
                        "Energía y Trabajo",
                        "Termodinámica"
                    )

                    topics.forEach { topic ->
                        Button(
                            onClick = {
                                viewModel.selectDuelTopicAndQuestions(duelFriendTarget!!, topic)
                                duelFriendTarget = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("select_topic_${topic.replace(" ", "_")}")
                        ) {
                            Text(
                                text = topic,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        )
    }

    // 2. Active Duel Gameplay UI Overlay
    if (viewModel.isDuelActive) {
        AlertDialog(
            onDismissRequest = { /* No-op to prevent exiting/cheating */ },
            confirmButton = {},
            dismissButton = {},
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Duelo de Física: ${viewModel.activeDuelTopic}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "vs ${viewModel.activeDuelFriend?.name ?: "Compañero"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "⏱️ ${viewModel.duelQuestionTimer}s",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            },
            text = {
                val currentQuestion = viewModel.activeDuelQuestions.getOrNull(viewModel.currentDuelIndex)
                if (currentQuestion != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { (viewModel.currentDuelIndex + 1) / 3f },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Pregunta ${viewModel.currentDuelIndex + 1} de 3",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = currentQuestion.question,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            currentQuestion.options.forEachIndexed { idx, option ->
                                Card(
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.submitDuelAnswer(idx)
                                        }
                                        .testTag("duel_question_option_${idx}")
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Cargando preguntas del Duelo...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        )
    }

    // 3. Duel Results Summary Card Dialog (PVP)
    if (viewModel.showDuelSummaryDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showDuelSummaryDialog = false },
            confirmButton = {
                Button(
                    onClick = { viewModel.showDuelSummaryDialog = false },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("De Acuerdo 👍")
                }
            },
            title = {
                Text(
                    text = "Resultado del Duelo PVP 🏆",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val lastDuel = viewModel.lastCompletedDuelDetails
                    if (lastDuel != null) {
                        val youWon = lastDuel.winnerName == "Tú"
                        val isDraw = lastDuel.winnerName == "Empate"

                        val statusIcon = if (youWon) "🎉" else if (isDraw) "⚖️" else "🎯"
                        val statusTitle = if (youWon) "¡GANASTE EL DESAFÍO!" else if (isDraw) "¡EMPATE!" else "¡PERDISTE EL DESAFÍO!"
                        val statusColor = if (youWon) Color(0xFF2A9D8F) else if (isDraw) Color(0xFFE9C46A) else Color(0xFFE76F51)

                        Text(statusIcon, fontSize = 48.sp)

                        Text(
                            text = statusTitle,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium,
                            color = statusColor
                        )

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Duelo de ${lastDuel.topicName} vs ${lastDuel.friendName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("TU ACCURACY", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            text = "${lastDuel.yourScore}/3",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(
                                            text = "${lastDuel.yourTimeSeconds} segs",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("RIVAL ACCURACY", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            text = "${lastDuel.friendScore}/3",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(
                                            text = "${lastDuel.friendTimeSeconds} segs",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }

                        val rewardText = if (youWon) {
                            "¡Excelente desempeño! Has completado el cuestionario más rápido y con mayor precisión que ${lastDuel.friendName}. Obtienes +100 de XP de física de recompensa."
                        } else if (isDraw) {
                            "Ambos obtuvieron idénticas respuestas sintonizadas y marcas de tiempo sumamente balanceadas. ¡Gran duelo intelectual!"
                        } else {
                            "Camarada ${lastDuel.friendName} resolvió el cuestionario más rápido o con mejor precisión. Repasa las leyes físicas y pídele la revancha."
                        }

                        Text(
                            text = rewardText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text("Procesando datos finales del duelo...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        )
    }
}

fun getAvatarEmoji(avatarId: String?): String {
    return when(avatarId) {
        "einstein" -> "🌌"
        "curie" -> "🧪"
        "newton" -> "🍎"
        "tesla" -> "⚡"
        "galileo" -> "🔭"
        "hawking" -> "🧠"
        else -> "🎓"
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileDialog(
    currentName: String,
    currentUsername: String,
    currentAvatarId: String,
    currentColorHex: String,
    onDismiss: () -> Unit,
    onSave: (name: String, username: String, avatarId: String, colorHex: String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var username by remember { mutableStateOf(currentUsername) }
    var avatarId by remember { mutableStateOf(currentAvatarId) }
    var colorHex by remember { mutableStateOf(currentColorHex) }

    val avatarPresets = listOf(
        AvatarPreset("einstein", "🌌 Einstein"),
        AvatarPreset("curie", "🧪 Curie"),
        AvatarPreset("newton", "🍎 Newton"),
        AvatarPreset("tesla", "⚡ Tesla"),
        AvatarPreset("galileo", "🔭 Galileo"),
        AvatarPreset("hawking", "🧠 Hawking")
    )
    val colorPresets = listOf(
        "#E07A5F", "#3D5A80", "#457B9D", "#E9C46A", "#2A9D8F", "#E76F51", "#8338EC"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && username.isNotBlank()) {
                         onSave(name.trim(), username.trim().replace("@", ""), avatarId, colorHex)
                    }
                },
                enabled = name.isNotBlank() && username.isNotBlank()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        title = {
            Text("Personalizar Perfil", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre Completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Nombre de Usuario") },
                    placeholder = { Text("username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Selecciona tu Avatar:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    avatarPresets.forEach { preset ->
                        val isSelected = avatarId == preset.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { avatarId = preset.id },
                            label = { Text(preset.displayName) }
                        )
                    }
                }

                Text("Color de Fondo del Perfil:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colorPresets.forEach { color ->
                        val isSelected = colorHex == color
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(color)))
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                                    shape = CircleShape
                                )
                                .clickable { colorHex = color }
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun AddFriendDialog(
    registeredUsers: List<com.example.data.local.RegisteredUserEntity>,
    friendsList: List<com.example.data.local.FriendEntity>,
    onDismiss: () -> Unit,
    onAdd: (name: String, username: String, avatarId: String, colorHex: String, xp: Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredUsers = registeredUsers.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
        it.username.contains(searchQuery, ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Listo")
            }
        },
        title = {
            Text("Agregar Amigo Registrado", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Busca y agrega a compañeros registrados en la plataforma. No puedes inventar amigos nuevos sin registro.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Buscar estudiante...") },
                    placeholder = { Text("Ej: Camila Paredes o camila_quarks") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null)
                    }
                )

                if (filteredUsers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Ningún estudiante registrado coincide.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filteredUsers.forEach { user ->
                            val isAlreadyFriend = friendsList.any { friend ->
                                friend.username.replace("@", "").lowercase() == user.username.lowercase()
                            }

                            Card(
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val userColor = if (user.avatarColor.startsWith("#")) user.avatarColor else "#3D5A80"
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(android.graphics.Color.parseColor(userColor))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(getAvatarEmoji(user.avatarId), fontSize = 16.sp)
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = user.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "@${user.username} • ${user.xp} XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (isAlreadyFriend) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFF2A9D8F).copy(alpha = 0.15f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "Amigo ✔️",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF2A9D8F),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else {
                                        IconButton(
                                            onClick = {
                                                onAdd(user.name, "@" + user.username, user.avatarId, user.avatarColor, user.xp)
                                            },
                                            modifier = Modifier.size(28.dp).testTag("dialog_add_friend_${user.username}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AddCircle,
                                                contentDescription = "Agregar amigo",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}
