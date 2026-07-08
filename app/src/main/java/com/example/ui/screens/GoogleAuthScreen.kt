package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.viewmodel.PhysicsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GoogleAuthScreen(
    viewModel: PhysicsViewModel,
    onContinueAsGuest: () -> Unit
) {
    val registeredUsers by viewModel.registeredUsersState.collectAsState()
    var showAccountChooser by remember { mutableStateOf(false) }
    var showRegisterForm by remember { mutableStateOf(false) }
    var authSuccessName by remember { mutableStateOf<String?>(null) }
    var isAuthenticating by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        // Top Info & App Banner
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 40.dp)
            ) {
                // Outer Cosmos Ring Icon Glow
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Aprende Física con Fisiquín",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Tu tutor inteligente de física escolar. Registra tu perfil y Gmail para sincronizar tu nivel de estudio, guardar tus insignias de trivias y recibir correcciones personalizadas con gráficos matemáticos.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            }

            // Google/Gmail Action Board
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Button 1: Google login container simulating standard Google branded button
                Surface(
                    onClick = { showAccountChooser = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("google_login_button"),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        // Custom Google 'G' shape logo using text / color canvas
                        GoogleGLogoIcon()

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "Iniciar sesión con Google",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4285F4)
                        )
                    }
                }

                // Button 2: Register customized account
                Button(
                    onClick = { showRegisterForm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("google_register_button"),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Registrar nueva cuenta Gmail",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }

                // Guest option
                TextButton(
                    onClick = onContinueAsGuest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_guest_button")
                ) {
                    Text(
                        text = "Continuar como Estudiante Invitado",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }

        // 1. Account Selector Dialog Form
        if (showAccountChooser) {
            GoogleAccountChooserDialog(
                viewModel = viewModel,
                onDismiss = { showAccountChooser = false },
                onAccountSelected = { email, name, avatarColor ->
                    showAccountChooser = false
                    isAuthenticating = true
                    viewModel.logInOnlyIfRegistered(email, name, avatarColor) {
                        coroutineScope.launch {
                            delay(1200) // Simulate security check
                            isAuthenticating = false
                            authSuccessName = name
                            delay(1500)
                            authSuccessName = null
                            onContinueAsGuest()
                        }
                    }
                    coroutineScope.launch {
                        delay(1300)
                        if (viewModel.loginErrorMessage.value != null) {
                            isAuthenticating = false
                        }
                    }
                }
            )
        }

        // Login Restriction Warning Dialog
        val loginError by remember { viewModel.loginErrorMessage }
        if (loginError != null) {
            AlertDialog(
                onDismissRequest = { viewModel.loginErrorMessage.value = null },
                confirmButton = {
                    Button(
                        onClick = { 
                            viewModel.loginErrorMessage.value = null 
                            showRegisterForm = true 
                        }
                    ) {
                        Text("Registrarme")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.loginErrorMessage.value = null }) {
                        Text("Cancelar")
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alerta",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(28.dp)
                        )
                        Text("Acceso Restringido", fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Text(
                        text = loginError ?: "",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            )
        }

        // 2. Register Form Dialog
        if (showRegisterForm) {
            CustomGmailRegisterDialog(
                onDismiss = { showRegisterForm = false },
                onRegisterCompleted = { email, name, username, avatarId, avatarColor ->
                    showRegisterForm = false
                    isAuthenticating = true
                    coroutineScope.launch {
                        delay(1200)
                        isAuthenticating = false
                        authSuccessName = name
                        viewModel.signInWithGoogle(email, name, avatarColor, username, avatarId)
                        delay(1500)
                        authSuccessName = null
                        onContinueAsGuest()
                    }
                }
            )
        }

        // Loading spinner animation overlay
        if (isAuthenticating) {
            Dialog(
                onDismissRequest = {},
                properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
            ) {
                Card(
                    modifier = Modifier.width(280.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF4285F4),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Solicitando cuenta de Google...",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Verificando Credenciales de Gmail de un paso de forma segura.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Success welcome card overlay
        authSuccessName?.let { name ->
            Dialog(
                onDismissRequest = {},
                properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
            ) {
                Card(
                    modifier = Modifier.width(300.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Éxito",
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "¡Inicio de Sesión Exitoso!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Bienvenido, $name. Has registrado tu cuenta de física en tu dispositivo de forma segura.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleGLogoIcon() {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        // Simple elegant design simulating Google Colors
        Row {
            Box(modifier = Modifier.size(12.dp).background(Color(0xFFEA4335))) // Red
            Box(modifier = Modifier.size(12.dp).background(Color(0xFFFBBC05))) // Yellow
        }
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "G",
                color = Color(0xFF4285F4),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleAccountChooserDialog(
    viewModel: PhysicsViewModel,
    onDismiss: () -> Unit,
    onAccountSelected: (email: String, name: String, avatarHex: String) -> Unit
) {
    var emailInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (emailInput.isNotBlank()) {
                        onAccountSelected(emailInput.trim(), emailInput.trim(), "#3D5A80")
                    }
                }
            ) {
                Text("Iniciar Sesión")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        },
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    GoogleGLogoIcon()
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Iniciar Sesión",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Ingresa tu correo para continuar (Solo Cuentas Registradas)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            OutlinedTextField(
                value = emailInput,
                onValueChange = { emailInput = it },
                label = { Text("Correo Electrónico") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) }
            )
        },
        properties = DialogProperties(usePlatformDefaultWidth = true, dismissOnClickOutside = true)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomGmailRegisterDialog(
    onDismiss: () -> Unit,
    onRegisterCompleted: (email: String, name: String, username: String, avatarId: String, avatarColorHex: String) -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var usernameError by remember { mutableStateOf<String?>(null) }

    val avatarPresets = listOf(
        AvatarPreset("einstein", "🌌 Einstein"),
        AvatarPreset("curie", "🧪 Curie"),
        AvatarPreset("newton", "🍎 Newton"),
        AvatarPreset("tesla", "⚡ Tesla"),
        AvatarPreset("galileo", "🔭 Galileo"),
        AvatarPreset("hawking", "🧠 Hawking")
    )
    var selectedAvatar by remember { mutableStateOf("einstein") }

    val colorPresets = listOf(
        "#E07A5F", "#3D5A80", "#457B9D", "#E9C46A", "#2A9D8F", "#E76F51", "#8338EC"
    )
    var selectedColor by remember { mutableStateOf("#3D5A80") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    var hasErr = false
                    if (nameInput.trim().isBlank()) {
                        nameError = "El nombre no puede estar vacío."
                        hasErr = true
                    } else {
                        nameError = null
                    }

                    val trimEmail = emailInput.trim()
                    if (trimEmail.isBlank()) {
                        emailError = "El correo no puede estar vacío."
                        hasErr = true
                    } else if (!trimEmail.contains("@") || !trimEmail.endsWith(".com")) {
                        emailError = "Debes ingresar un correo Gmail o Google válido."
                        hasErr = true
                    } else {
                        emailError = null
                    }

                    val trimUser = usernameInput.trim().replace("@", "")
                    if (trimUser.isBlank()) {
                        usernameError = "El nombre de usuario no puede estar vacío."
                        hasErr = true
                    } else if (trimUser.length < 3) {
                        usernameError = "Debe tener al menos 3 caracteres."
                        hasErr = true
                    } else {
                        usernameError = null
                    }

                    if (!hasErr) {
                        onRegisterCompleted(trimEmail, nameInput.trim(), trimUser, selectedAvatar, selectedColor)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Registrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Crear Cuenta de Física",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Ingresa tus datos para registrar tu perfil de estudiante de física escolar y personalizar tu avatar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { 
                        nameInput = it
                        if (it.isNotBlank()) nameError = null
                    },
                    label = { Text("Nombre Completo") },
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth().testTag("register_name_input"),
                    singleLine = true,
                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) }
                )

                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { 
                        usernameInput = it
                        if (it.isNotBlank()) usernameError = null
                    },
                    label = { Text("Nombre de Usuario (ej: @fisico_99)") },
                    isError = usernameError != null,
                    placeholder = { Text("juan_fisica") },
                    supportingText = usernameError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth().testTag("register_username_input"),
                    singleLine = true,
                    leadingIcon = { Icon(imageVector = Icons.Default.AlternateEmail, contentDescription = null) }
                )

                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { 
                        emailInput = it
                        if (it.isNotBlank()) emailError = null
                    },
                    label = { Text("Dirección Gmail") },
                    placeholder = { Text("ejemplo@gmail.com") },
                    isError = emailError != null,
                    supportingText = emailError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth().testTag("register_email_input"),
                    singleLine = true,
                    leadingIcon = { Icon(imageVector = Icons.Default.AlternateEmail, contentDescription = null) }
                )

                Text(
                    text = "Selecciona tu Avatar Escolar:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    avatarPresets.forEach { preset ->
                        val isSelected = selectedAvatar == preset.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedAvatar = preset.id },
                            label = { Text(preset.displayName, style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.testTag("avatar_chip_${preset.id}")
                        )
                    }
                }

                Text(
                    text = "Elige Color de Fondo de tu Perfil:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    colorPresets.forEach { colorHex ->
                        val isSelected = selectedColor == colorHex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(colorHex)))
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = colorHex }
                                .testTag("color_picker_${colorHex.replace("#", "")}")
                        )
                    }
                }
            }
        }
    )
}

data class AvatarPreset(val id: String, val displayName: String)

data class GoogleAccountItem(
    val email: String,
    val name: String,
    val avatarHex: String
)
