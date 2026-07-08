package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import com.example.ui.viewmodel.PhysicsViewModel
import com.example.ui.viewmodel.QuizQuestion

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun QuizzesScreen(viewModel: PhysicsViewModel) {
    val quizProgress by viewModel.quizProgressState.collectAsState()
    val settings by viewModel.settingsState.collectAsState()
    var selectedScreenTab by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Safe drawing top bar
        Surface(
            tonalElevation = 4.dp,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ejercicios Interactivos",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    val streak = settings?.streakCount ?: 0
                    if (streak > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFF3CD),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFBBF24)),
                            modifier = Modifier.testTag("quizzes_streak_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("🔥", fontSize = 16.sp)
                                Text(
                                    text = "$streak ${if (streak == 1) "día" else "días"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD97706)
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "Pon a prueba tus conocimientos de física y diviértete con desafíos cotidianos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val isTab0 = selectedScreenTab == 0
                    Surface(
                        onClick = { 
                            selectedScreenTab = 0 
                            viewModel.resetExercise()
                            viewModel.quizReset()
                        },
                        shape = RoundedCornerShape(24.dp),
                        color = if (isTab0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp)
                            .testTag("tab_challenges"),
                        tonalElevation = if (isTab0) 0.dp else 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isTab0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Senda Desafíos",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isTab0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val isTab1 = selectedScreenTab == 1
                    Surface(
                        onClick = { 
                            selectedScreenTab = 1 
                            viewModel.quizReset()
                        },
                        shape = RoundedCornerShape(24.dp),
                        color = if (isTab1) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 4.dp)
                            .testTag("tab_worksheet_challenges"),
                        tonalElevation = if (isTab1) 0.dp else 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isTab1) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Desafíos de Ficha iA",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isTab1) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Handle Active Quiz Screen vs. Selection List or Free Response Tab
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            if (viewModel.activeChallengeNodeId != null) {
                // ACTIVE DYNAMIC ROADMAP CHALLENGE LAYER (REPLACES STANDALONE QUIZIIZ)
                ActiveChallengePathSessionView(viewModel)
            } else if (viewModel.quizTopicSelected != null) {
                // ACTIVE BUILT-IN QUIZ LAYOUT
                ActiveQuizView(viewModel)
            } else if (viewModel.aiGeneratedQuiz != null) {
                // ACTIVE DYNAMIC AI-GENERATED QUIZ LAYOUT
                ActiveAiQuizView(viewModel)
            } else {
                when (selectedScreenTab) {
                    0 -> ChallengePathView(viewModel, quizProgress)
                    1 -> FichaWorksheetExercisesView(viewModel)
                }
            }
        }
    }

    if (viewModel.showStreakCelebration) {
        StreakCelebrationDialog(
            streakCount = viewModel.celebrationStreakCount,
            onDismiss = {
                viewModel.showStreakCelebration = false
                viewModel.exitChallengeSession()
            }
        )
    }
}

@Composable
fun StreakCelebrationDialog(
    streakCount: Int,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("streak_dismiss_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF59E0B) // Amber gold for high visual heat
                )
            ) {
                Text(
                    text = "¡Entendido, a seguir aprendiendo!",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        },
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large styled Flame indicator
                Text(
                    text = "🔥",
                    fontSize = 72.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Text(
                    text = "¡Portal Conquistado!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Racha de Estudio Activa:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFFF3CD), // Amber-tinted background card
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "🔥",
                            fontSize = 24.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = if (streakCount == 1) "1 Día" else "$streakCount Días",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFD97706) // Deep amber color for text
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "Has desbloqueado este portal del día y sumado +100 de XP. ¡Estudia cada día en la app para mantener encendido tu fuego del conocimiento!",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@Composable
fun FichaWorksheetExercisesView(viewModel: PhysicsViewModel) {
    var worksheetInputText by remember { mutableStateOf("") }
    var fileNameSelected by remember { mutableStateOf<String?>(null) }
    val isGenerating = viewModel.isGeneratingAiQuiz
    val context = LocalContext.current

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { inputStream ->
                    val text = inputStream.bufferedReader().use { reader -> reader.readText() }
                    if (text.isNotBlank()) {
                        worksheetInputText = text
                        fileNameSelected = "Ficha_Cargada.txt"
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    if (isGenerating) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Fisiquín está analizando las ecuaciones y enunciados de tu ficha académica para esculpir un desafío interactivo de opción múltiple a tu medida...",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 42.dp)
        ) {
            // Header Info Card
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = "Upload",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Generar Desafíos desde tu Ficha Académica",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Carga tu hoja de trabajo escolar, los apuntes o enunciados de tu clase de física y Fisiquín diseñará una trivia interactiva con problemas prácticos similares.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // File Upload Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )

                        Text(
                            text = fileNameSelected ?: "Ningún archivo cargado todavía",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (fileNameSelected != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { filePickerLauncher.launch("text/*") },
                                modifier = Modifier.testTag("upload_file_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Icon(imageVector = Icons.Default.AttachFile, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cargar Documento (.txt)")
                            }

                            if (fileNameSelected != null) {
                                IconButton(
                                    onClick = {
                                        worksheetInputText = ""
                                        fileNameSelected = null
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = "Limpiar archivo",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Manual Text Input / Editor Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Contenido / Ejercicios de la Ficha:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        OutlinedTextField(
                            value = worksheetInputText,
                            onValueChange = { worksheetInputText = it },
                            placeholder = { Text("Escribe, edita o pega los ejercicios de física de tu ficha aquí...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .testTag("worksheet_text_input"),
                            maxLines = 15
                        )
                    }
                }
            }

            // Preset Sheets Title
            item {
                Text(
                    text = "Prueba con una Ficha de Ejemplo:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
            }

            // Preset Sheets cards
            val presetFichas = listOf(
                PresetFicha(
                    title = "MRUV y Caída Libre (Escolar)",
                    desc = "Ecuaciones de velocidad, tiempos de encuentro y manzanas gravitacionales.",
                    color = Color(0xFF10B981),
                    icon = Icons.AutoMirrored.Filled.DirectionsRun,
                    content = """
                        FICHA ACADÉMICA - MOVIMIENTO RECTILÍNEO UNIFORMEMENTE VARIADO Y GRAVEDAD
                        Pregunta 1: Un ciclista parte del reposo y acelera a una tasa constante de 3 m/s² durante 6 segundos. Calcule su velocidad final y la distancia recorrida en ese lapso.
                        Pregunta 2: Se suelta horizontalmente una piedra desde un puente alto de 45 metros. Encuentre el tiempo en segundos que demora la piedra en impactar con el río. (Usa aceleración gravitacional g = 10 m/s²).
                    """.trimIndent()
                ),
                PresetFicha(
                    title = "Dinámica de Poleas y Rozamiento",
                    desc = "Estudio formal de fricción estática, masas acopladas y aceleraciones de cuerdas.",
                    color = Color(0xFFF59E0B),
                    icon = Icons.Default.FitnessCenter,
                    content = """
                        FICHA DE ESTUDIO - LEYES DINÁMICAS DE NEWTON Y ROZAMIENTO INTERNO
                        Problema 1: Un cuerpo de masa M = 8 kg reposa sobre un plano inclinado 30°. Si el coeficiente de fricción estático μ es 0.4, determine la fuerza necesaria para iniciar el movimiento ascendente.
                        Problema 2: Una piñata es colgada equilibradamente por dos cables metálicos iguales formando un ángulo recto perfecto en el nodo central. Sabiendo que la piñata pesa 100 Newtons, calcule la tensión de cada cuerda.
                    """.trimIndent()
                ),
                PresetFicha(
                    title = "Trabajo Mecánico y Conservación",
                    desc = "Energías potenciales gravitatorias completas con pérdidas por arrastre.",
                    color = Color(0xFFEF4444),
                    icon = Icons.Default.Bolt,
                    content = """
                        HOJA DE DEBERES - CONSERVACIÓN DE ENERGÍA Y TRABAJO NO CONSERVATIVO
                        Enunciado 1: Un bloque de 10 kg se desliza sobre una rampa desde una altura inicial de 15 metros, alcanzando el plano inferior con una rapidez de 12 m/s. Estime el trabajo neto desarrollado por la fuerza de fricción disipativa.
                        Enunciado 2: Un resorte helicoidal suspendido se estira un valor x = 0.2 metros cuando ejerce una fuerza elástica de retención de 50 Newtons. Obtenga la energía potencial mecánica acumulada.
                    """.trimIndent()
                )
            )

            items(presetFichas) { ficha ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            worksheetInputText = ficha.content
                            fileNameSelected = "Ejemplo_${ficha.title.replace(" ", "_")}.txt"
                        }
                        .testTag("preset_ficha_${ficha.title.lowercase().replace(" ", "_")}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ficha.color.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = ficha.icon,
                                contentDescription = null,
                                tint = ficha.color,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ficha.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = ficha.desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Cargar ejemplo",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Generate Button Action
            item {
                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (worksheetInputText.isNotBlank()) {
                            viewModel.generateQuizFromWorksheet(worksheetInputText)
                        }
                    },
                    enabled = worksheetInputText.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("generate_worksheet_quiz_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Generar")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Generar Desafío con IA",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

data class PresetFicha(
    val title: String,
    val desc: String,
    val color: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val content: String
)

@Composable
fun ActiveQuizView(viewModel: PhysicsViewModel) {
    if (viewModel.quizCompleted) {
        // QUIZ RESOLUTION RESULT CARD
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Event",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "¡Desafío Temático Superado!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tu puntuación final es:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "${viewModel.quizScore} de ${viewModel.currentQuizQuestions.size} aciertos",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            val congratsMessage = when {
                viewModel.quizScore == viewModel.currentQuizQuestions.size -> "¡Excelente trabajo! Has comprendido todos los conceptos físicos a la perfección. 🌟"
                viewModel.quizScore >= viewModel.currentQuizQuestions.size / 2 -> "¡Muy bien! Tienes un gran dominio pero hay pequeños detalles que Fisiquín puede explicarte en el chat. 👍"
                else -> "¡Buen esfuerzo! La física elemental es un camino de constancia. Haz simulaciones en el laboratorio y vuelve a intentarlo. 💪"
            }

            Text(
                text = congratsMessage,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.quizReset() },
                modifier = Modifier.testTag("quiz_finish_button")
            ) {
                Text("Cerrar Trivia")
            }
        }
    } else {
        // MAIN ACTIVE QUESTION FLOW
        val question = viewModel.currentQuizQuestions[viewModel.currentQuestionIndex]

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Header: Status
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pregunta ${viewModel.currentQuestionIndex + 1} de ${viewModel.currentQuizQuestions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    IconButton(onClick = { viewModel.quizReset() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Salir")
                    }
                }
                LinearProgressIndicator(
                    progress = { (viewModel.currentQuestionIndex + 1).toFloat() / viewModel.currentQuizQuestions.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            // Question Text
            item {
                Text(
                    text = formatPhysicsFormulas(question.question),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // Option Alternatives list
            items(question.options.size) { index ->
                val optionText = question.options[index]
                val isSelected = viewModel.selectedOptionIndex == index
                val isConfirmed = viewModel.isAnswerConfirmed

                val cardColor = when {
                    isConfirmed && index == question.correctIndex -> Color(0xFFD1FAE5) // Correct highlight
                    isConfirmed && isSelected && index != question.correctIndex -> Color(0xFFFEE2E2) // Incorrect highlight
                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surface
                }

                val borderStroke = when {
                    isConfirmed && index == question.correctIndex -> androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF10B981))
                    isConfirmed && isSelected && index != question.correctIndex -> androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFEF4444))
                    isSelected -> androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    else -> androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                }

                val fontColor = when {
                    isConfirmed && index == question.correctIndex -> Color(0xFF065F46)
                    isConfirmed && isSelected && index != question.correctIndex -> Color(0xFF991B1B)
                    isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isConfirmed) {
                            viewModel.handleOptionSelected(index)
                        }
                        .testTag("quiz_option_$index"),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = borderStroke
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { if (!isConfirmed) viewModel.handleOptionSelected(index) },
                            enabled = !isConfirmed
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = formatPhysicsFormulas(optionText, fontColor),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = fontColor
                        )
                    }
                }
            }

            // Explanation & Confirm button triggers
            item {
                Spacer(modifier = Modifier.height(12.dp))

                if (!viewModel.isAnswerConfirmed) {
                    Button(
                        onClick = { viewModel.confirmQuizAnswer() },
                        enabled = viewModel.selectedOptionIndex != -1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("quiz_confirm_button")
                    ) {
                        Text("Confirmar Respuesta")
                    }
                } else {
                    // EXPLANATION SECTION DISCLOSED
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val isCorrect = viewModel.selectedOptionIndex == question.correctIndex
                                Icon(
                                    imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Error,
                                    contentDescription = "Result Icon",
                                    tint = if (isCorrect) Color(0xFF10B981) else Color(0xFFEF4444)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isCorrect) "¡Excelente, correcto!" else "¡Sigue aprendiendo!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) Color(0xFF047857) else Color(0xFFB91C1C)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Ejemplo Cotidiano:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatPhysicsFormulas(question.everydayExample),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Text(
                                text = "Explicación Científica:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatPhysicsFormulas(question.explanation),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.nextQuizQuestion() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("quiz_next_button")
                    ) {
                        val isLast = viewModel.currentQuestionIndex + 1 == viewModel.currentQuizQuestions.size
                        Text(if (isLast) "Ver Calificación" else "Siguiente Pregunta")
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveAiQuizView(viewModel: PhysicsViewModel) {
    val quiz = viewModel.aiGeneratedQuiz ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pregunta Generada por IA",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                IconButton(onClick = { viewModel.resetAiQuiz() }) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar")
                }
            }
            HorizontalDivider()
        }

        // Question text
        item {
            Text(
                text = formatPhysicsFormulas(quiz.question),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        // Quiz options
        items(quiz.options.size) { index ->
            val optionText = quiz.options[index]
            val isSelected = viewModel.aiQuizAnswerSelectedOption == index
            val isConfirmed = viewModel.aiQuizAnswerConfirmed

            val cardColor = when {
                isConfirmed && index == quiz.correctOptionIndex -> Color(0xFFD1FAE5) // Correct highlight
                isConfirmed && isSelected && index != quiz.correctOptionIndex -> Color(0xFFFEE2E2) // Incorrect highlight
                isSelected -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.colorScheme.surface
            }

            val borderStroke = when {
                isConfirmed && index == quiz.correctOptionIndex -> androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF10B981))
                isConfirmed && isSelected && index != quiz.correctOptionIndex -> androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFEF4444))
                isSelected -> androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.secondary)
                else -> androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            }

            val fontColor = when {
                isConfirmed && index == quiz.correctOptionIndex -> Color(0xFF065F46)
                isConfirmed && isSelected && index != quiz.correctOptionIndex -> Color(0xFF991B1B)
                isSelected -> MaterialTheme.colorScheme.onSecondaryContainer
                else -> MaterialTheme.colorScheme.onSurface
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isConfirmed) {
                        viewModel.handleAiQuizOptionSelected(index)
                    }
                    .testTag("ai_quiz_option_$index"),
                colors = CardDefaults.cardColors(containerColor = cardColor),
                border = borderStroke
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { if (!isConfirmed) viewModel.handleAiQuizOptionSelected(index) },
                        enabled = !isConfirmed
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = formatPhysicsFormulas(optionText, fontColor),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = fontColor
                    )
                }
            }
        }

        // Confirm / explanation
        item {
            Spacer(modifier = Modifier.height(12.dp))

            if (!viewModel.aiQuizAnswerConfirmed) {
                Button(
                    onClick = { viewModel.confirmAiQuizAnswer() },
                    enabled = viewModel.aiQuizAnswerSelectedOption != -1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ai_quiz_confirm_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("Confirmar Respuesta de IA")
                }
            } else {
                // EXPLANATION
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val isCorrect = viewModel.aiQuizAnswerSelectedOption == quiz.correctOptionIndex
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Error,
                                contentDescription = "Result",
                                tint = if (isCorrect) Color(0xFF10B981) else Color(0xFFEF4444)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isCorrect) "¡Excelente deducción!" else "¡Analicemos el caso!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isCorrect) Color(0xFF047857) else Color(0xFFB91C1C)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "En la práctica cotidiana:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatPhysicsFormulas(quiz.everydayExample),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Text(
                            text = "Fisiquín te explica:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatPhysicsFormulas(quiz.explanation),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.resetAiQuiz() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ai_quiz_close_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("Generar Otra Pregunta")
                }
            }
        }
    }
}

@Composable
fun QuizTopicCard(
    title: String,
    desc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("quiz_topic_${title.lowercase().replace(" ","_")}"),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}

data class ChallengePathNode(
    val id: String,
    val title: String,
    val description: String,
    val targetConcepts: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val badgeEmoji: String,
    val badgeName: String,
    val levelNumber: Int,
    val color: Color
)

data class Sendero(
    val id: String,
    val title: String,
    val subject: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color,
    val emoji: String,
    val concepts: List<String>,
    val badgeName: String
)

@Composable
fun ChallengePathView(viewModel: PhysicsViewModel, quizProgress: List<com.example.data.local.QuizProgressEntity>) {
    val senderos = remember {
        listOf(
            Sendero(
                id = "desafio_1_cinematica",
                title = "Sendero de Cinemática 🏃‍♂️",
                subject = "Cinemática",
                icon = Icons.AutoMirrored.Filled.DirectionsRun,
                color = Color(0xFF10B981),
                emoji = "🏅",
                concepts = listOf(
                    "Velocidad constante (M.R.U)",
                    "Aceleración uniforme (M.R.U.A)",
                    "Caída libre en el vacío y Galileo",
                    "Móviles al encuentro y tiempo de cruce",
                    "Movimiento relativo y de marcos inerciales",
                    "Gráficos de posición versus tiempo",
                    "Velocidad promedio y velocidad instantánea"
                ),
                badgeName = "Insignia Veloz de Galileo"
            ),
            Sendero(
                id = "desafio_2_dinamica",
                title = "Sendero de Dinámica 🏋️‍♂️",
                subject = "Dinámica",
                icon = Icons.Default.FitnessCenter,
                color = Color(0xFFF59E0B),
                emoji = "🛡️",
                concepts = listOf(
                    "Inercia y Primera Ley de Newton",
                    "Fuerza, masa y aceleración (F=m*a)",
                    "Principio de Acción y Reacción",
                    "Fuerzas de rozamiento estático y dinámico",
                    "Tensión en cuerdas y poleas ideales",
                    "Estática de cuerpos rígidos y equilibrio",
                    "Fuerza centrípeta en trayectorias curvas"
                ),
                badgeName = "Escudo de Fuerza de Newton"
            ),
            Sendero(
                id = "desafio_3_energia",
                title = "Sendero de Energía 🔮",
                subject = "Energía",
                icon = Icons.Default.Bolt,
                color = Color(0xFFEF4444),
                emoji = "🔮",
                concepts = listOf(
                    "Trabajo mecánico por fuerza constante",
                    "Energía cinética de traslación",
                    "Energía potencial gravitatoria",
                    "Conservación de la energía mecánica total",
                    "Potencia mecánica y eficiencia de máquinas",
                    "Fuerzas no conservativas y disipación de calor",
                    "Choques elásticos e inelásticos"
                ),
                badgeName = "Cristal del Sol de la Conservación"
            ),
            Sendero(
                id = "desafio_4_gravedad",
                title = "Sendero de Gravedad 🪐",
                subject = "Gravedad",
                icon = Icons.Default.Language,
                color = Color(0xFF3B82F6),
                emoji = "⭐",
                concepts = listOf(
                    "Ley de Gravitación Universal de Newton",
                    "Velocidad orbital en círculos perfectos",
                    "Leyes de Kepler y movimiento planetario",
                    "Variación de la aceleración g con la altura",
                    "Velocidad de escape de superficies esféricas",
                    "Energía potencial gravitacional celeste",
                    "Fuerza de mareas e interacciones gravitacionales"
                ),
                badgeName = "Estrella de Viaje Espacio-Temporal"
            ),
            Sendero(
                id = "desafio_5_electricidad",
                title = "Sendero de Electricidad ⚡",
                subject = "Electricidad",
                icon = Icons.Default.Lightbulb,
                color = Color(0xFF8B5CF6),
                emoji = "⚡",
                concepts = listOf(
                    "Estructura atómica y carga eléctrica",
                    "Ley de Coulomb para fuerzas electrostáticas",
                    "Diferencia de potencial e intensidad",
                    "Ley de Ohm en circuitos de corriente continua",
                    "Resistencias conectadas en serie y paralelo",
                    "Ley de Joule y disipación térmica en resistores",
                    "Efectos galvánicos y circuitos domésticos"
                ),
                badgeName = "Relámpago de Gran Creador Eléctrico"
            )
        )
    }

    val settings by viewModel.settingsState.collectAsState()
    val totalXp = settings?.xp ?: 0
    val userLevel = (totalXp / 500) + 1
    val localXp = totalXp % 500

    val rankTitle = when {
        totalXp < 500 -> "Físico Novato 🌌"
        totalXp < 1500 -> "Estudiante de Newton 🛡️"
        totalXp < 3000 -> "Explorador del Cosmos 🔮"
        totalXp < 5000 -> "Tutor de la Energía ⚡"
        else -> "Maestro de las Constelaciones 💫"
    }

    var selectedSenderoIndex by remember { mutableStateOf(0) }

    val progress1 = settings?.pathProgress1 ?: 1
    val progress2 = settings?.pathProgress2 ?: 1
    val progress3 = settings?.pathProgress3 ?: 1
    val progress4 = settings?.pathProgress4 ?: 1
    val progress5 = settings?.pathProgress5 ?: 1

    val currentProgress = when (selectedSenderoIndex) {
        0 -> progress1
        1 -> progress2
        2 -> progress3
        3 -> progress4
        4 -> progress5
        else -> 1
    }

    val selSendero = senderos[selectedSenderoIndex]

    // Active range pagination state - auto focus on the page containing their current progress
    var activeRangeStart by remember(currentProgress, selectedSenderoIndex) {
        val progressGroup = ((currentProgress - 1) / 10) * 10
        mutableStateOf((progressGroup + 1).coerceIn(1, 991))
    }
    val rangeLimit = (activeRangeStart + 9).coerceAtMost(1000)

    var selectedPortalNumber by remember(selectedSenderoIndex, currentProgress) {
        mutableStateOf(currentProgress)
    }

    val selNode = remember(selectedPortalNumber, selectedSenderoIndex) {
        val n = selectedPortalNumber
        val concept = selSendero.concepts[(n - 1) % selSendero.concepts.size]
        ChallengePathNode(
            id = selSendero.id,
            title = "Portal $n: $concept",
            description = "Portal de desafío científico. Domina la situación práctica resolviendo un grupo secuencial de 3 problemas físicos diseñados para tu progreso.",
            targetConcepts = concept,
            icon = selSendero.icon,
            badgeEmoji = selSendero.emoji,
            badgeName = "${selSendero.badgeName} Nivel $n",
            levelNumber = n,
            color = selSendero.color
        )
    }

    // Identify unlocked/passed states
    val selUnlocked = selectedPortalNumber <= currentProgress
    val selPassed = selectedPortalNumber < currentProgress

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ROADMAP HEADER BAR & EXPERIENCE CARD (DUOLINGO LOOK)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                ),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Nivel $userLevel: $rankTitle",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "¡Progresa libremente y de forma paralela!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        // Beautiful dynamic fire/score counter
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFFFFF3C4), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("🔥", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$totalXp XP",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD97706)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Progress bar representing XP progress within level
                    val pct = (localXp / 500f).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Senderos Activos en Paralelo",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$localXp / 500 XP",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // CUTE TUTOR PHRASE
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(selSendero.color.copy(alpha = 0.12f), RoundedCornerShape(27.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = selSendero.emoji, fontSize = 28.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Fisiquín aconseja:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = selSendero.color
                    )
                    Text(
                        text = "Cada portal de desafío tiene exactamente 3 problemas de opción múltiple interactivos. ¡Resuélvelos sin prisa y avanza en cualquier sendero de forma paralela!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // SENDEROS SELECTOR BAR (ELEGIR SENDERO ACÁ)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ELIGE TU SENDERO TEMÁTICO:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    letterSpacing = 1.sp
                )
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    senderos.forEachIndexed { sIdx, s ->
                        val isSSelected = selectedSenderoIndex == sIdx
                        val sProgress = when (sIdx) {
                            0 -> progress1
                            1 -> progress2
                            2 -> progress3
                            3 -> progress4
                            4 -> progress5
                            else -> 1
                        }
                        
                        Card(
                            modifier = Modifier
                                .width(150.dp)
                                .clickable {
                                    selectedSenderoIndex = sIdx
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSSelected) s.color.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isSSelected) 2.5.dp else 1.dp,
                                color = if (isSSelected) s.color else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = s.icon,
                                        contentDescription = null,
                                        tint = s.color,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = s.subject,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSSelected) s.color else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Progreso:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "Portal $sProgress / 1000",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = s.color
                                )
                            }
                        }
                    }
                }
            }
        }

        // ROADMAP VIEW CONTAINING PORTALS MAP
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Pagination controllers with styled visual range
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { activeRangeStart = (activeRangeStart - 10).coerceAtLeast(1) },
                            enabled = activeRangeStart > 1
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Rango Anterior",
                                tint = if (activeRangeStart > 1) selSendero.color else MaterialTheme.colorScheme.outline
                            )
                        }
                        
                        Text(
                            text = "Portales $activeRangeStart - $rangeLimit de 1000",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = selSendero.color,
                            letterSpacing = 0.5.sp
                        )
                        
                        IconButton(
                            onClick = { activeRangeStart = (activeRangeStart + 10).coerceAtMost(991) },
                            enabled = activeRangeStart < 991
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Rango Siguiente",
                                tint = if (activeRangeStart < 991) selSendero.color else MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), modifier = Modifier.padding(bottom = 16.dp))

                    // Generating dynamically list of 10 nodes for the current range page
                    val portalRange = (activeRangeStart..rangeLimit).toList()
                    
                    portalRange.forEachIndexed { index, portalNum ->
                        val isPortalPassed = portalNum < currentProgress
                        val isPortalUnlocked = portalNum <= currentProgress

                        // Winding line connecting current node to NEXT node inside range
                        if (index > 0) {
                            val prevXRatio = when ((index - 1) % 4) {
                                0 -> 0f      // Center
                                1 -> 0.75f   // Right
                                2 -> 0f      // Center
                                3 -> -0.75f  // Left
                                else -> 0f
                            }
                            val currXRatio = when (index % 4) {
                                0 -> 0f      // Center
                                1 -> 0.75f   // Right
                                2 -> 0f      // Center
                                3 -> -0.75f  // Left
                                else -> 0f
                            }

                            val lineActive = isPortalUnlocked
                            androidx.compose.foundation.Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(55.dp)
                            ) {
                                val startX = size.width / 2 + prevXRatio * 80.dp.toPx()
                                val endX = size.width / 2 + currXRatio * 80.dp.toPx()
                                val lineColor = if (lineActive) selSendero.color.copy(alpha = 0.6f) else Color(0xFFCBD5E1)
                                drawLine(
                                    color = lineColor,
                                    start = androidx.compose.ui.geometry.Offset(startX, 0f),
                                    end = androidx.compose.ui.geometry.Offset(endX, size.height),
                                    strokeWidth = 6.dp.toPx(),
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(20f, 15f), 0f)
                                )
                            }
                        }

                        val xOffset = when (index % 4) {
                            0 -> 0.dp        // Center
                            1 -> 80.dp       // Shift to right
                            2 -> 0.dp        // Center
                            3 -> (-80.dp)    // Shift to left
                            else -> 0.dp
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .offset(x = xOffset)
                                .padding(vertical = 4.dp)
                        ) {
                            // Active pointer banner
                            if (portalNum == currentProgress) {
                                Box(
                                    modifier = Modifier
                                        .offset(y = (-4).dp)
                                        .background(Color(0xFFFFB000), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "¡RETAR! 🔥",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black,
                                        fontSize = 9.sp
                                    )
                                }
                            }

                            // Circular Portal Button
                            val buttonColor = when {
                                isPortalPassed -> Color(0xFFFFD700) // Beautiful bright gold
                                isPortalUnlocked -> selSendero.color
                                else -> Color(0xFFE2E8F0)     // Soft slate light-gray
                            }
                            val buttonBorderColor = when {
                                isPortalPassed -> Color(0xFFF59E0B) // Amber gold border
                                isPortalUnlocked -> Color.White.copy(alpha = 0.4f)
                                else -> Color(0xFF94A3B8).copy(alpha = 0.3f)
                            }
                            val shadowColor = when {
                                isPortalPassed -> Color(0xFFB45309) // Terracotta brown shadow
                                isPortalUnlocked -> selSendero.color.copy(alpha = 0.75f)
                                else -> Color(0xFF94A3B8)
                            }

                            val isThisSelected = selectedPortalNumber == portalNum

                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .testTag("challenge_circle_node_portal_$portalNum")
                                    .clickable {
                                        selectedPortalNumber = portalNum
                                        if (isPortalUnlocked) {
                                            viewModel.startChallengePathSession(selSendero.id, portalNum)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isThisSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(86.dp)
                                            .border(width = 3.dp, color = selSendero.color, shape = RoundedCornerShape(43.dp))
                                    )
                                }

                                // 3D Bottom perspective shadow layer
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .offset(y = 6.dp)
                                        .clip(RoundedCornerShape(36.dp))
                                        .background(shadowColor)
                                )

                                // Main high-elevation interactive circle
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(36.dp))
                                        .background(buttonColor)
                                        .border(width = 2.dp, color = buttonBorderColor, shape = RoundedCornerShape(36.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isPortalPassed) {
                                        Text(text = "👑", fontSize = 28.sp)
                                    } else if (isPortalUnlocked) {
                                        Icon(
                                            imageVector = selSendero.icon,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "🔒",
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Portal $portalNum",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isPortalUnlocked) selSendero.color else Color.Gray,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // DETAILED ACTION CARD INTEGRATING SELECTED NODE
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("selected_node_detail_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selUnlocked) selNode.color.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.5.dp,
                    color = if (selUnlocked) selNode.color.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(selNode.color.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(selNode.badgeEmoji, fontSize = 28.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selNode.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selUnlocked) selNode.color else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Recompensa: ${selNode.badgeName}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = selNode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "CONCEPTO POR DOMINAR EN EL PORTAL:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .background(selNode.color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .border(1.dp, selNode.color.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = selNode.targetConcepts,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selUnlocked) selNode.color else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (selUnlocked) {
                        Button(
                            onClick = { viewModel.startChallengePathSession(selNode.id, selNode.levelNumber) },
                            colors = ButtonDefaults.buttonColors(containerColor = selNode.color),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("action_start_selected_challenge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (selPassed) "VOLVER A REPASAR EL PORTAL" else "¡ABRIR PORTAL! (3 problemas)",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Portal Bloqueado: Avanza y supera el portal anterior en este sendero para desbloquear el acceso.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveChallengePathSessionView(viewModel: PhysicsViewModel) {
    val exercise = viewModel.currentChallengeExercise
    val isLoading = viewModel.isGeneratingChallengeExercise
    val settings by viewModel.settingsState.collectAsState()

    val currentLevelProgress = viewModel.activeChallengeLevelNumber

    val levelTitle = when (viewModel.activeChallengeNodeId) {
        "desafio_1_cinematica" -> "Portal de Cinemática"
        "desafio_2_dinamica" -> "Portal de Dinámica"
        "desafio_3_energia" -> "Portal de Energía"
        "desafio_4_gravedad" -> "Portal de Gravedad"
        "desafio_5_electricidad" -> "Portal de Electricidad"
        else -> "Portal Científico"
    }

    val levelThemeColor = when (viewModel.activeChallengeNodeId) {
        "desafio_1_cinematica" -> Color(0xFF10B981) // Emerald green
        "desafio_2_dinamica" -> Color(0xFFF59E0B)  // Warm Amber
        "desafio_3_energia" -> Color(0xFFEF4444)   // Red
        "desafio_4_gravedad" -> Color(0xFF3B82F6)  // Blue
        "desafio_5_electricidad" -> Color(0xFF8B5CF6) // Purple
        else -> MaterialTheme.colorScheme.primary
    }

    val levelDescription = when (viewModel.activeChallengeNodeId) {
        "desafio_1_cinematica" -> "Análisis de movimientos ordinarios"
        "desafio_2_dinamica" -> "Fuerzas elementales y Leyes de Newton"
        "desafio_3_energia" -> "Leyes de conservación y cinética"
        "desafio_4_gravedad" -> "Física orbital y gravedad universal"
        "desafio_5_electricidad" -> "Electrodinámica y Ley de Ohm"
        else -> "Conceptos físicos y matemáticos"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp)
    ) {
        item {
            // Elegant Glassmorphic Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = levelThemeColor.copy(alpha = 0.08f)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.5.dp,
                    color = levelThemeColor.copy(alpha = 0.25f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Glowing Portal Token badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = levelThemeColor,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = "PORTAL EN CURSO",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        IconButton(
                            onClick = { viewModel.exitChallengeSession() },
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = androidx.compose.foundation.shape.CircleShape
                                )
                                .testTag("close_challenge_session")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Salir del Reto",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "$levelTitle • Nivel $currentLevelProgress",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = levelDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    
                    // Connected Beads indicator with beautiful styled tracks
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Progreso del Portal: ${viewModel.currentPortalCorrectAnswers} de 3 desafíos superados",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = levelThemeColor,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 1..3) {
                                    val isDone = viewModel.currentPortalCorrectAnswers >= i
                                    val isActive = (viewModel.currentPortalCorrectAnswers + 1) == i && !viewModel.isChallengeAnswerConfirmed

                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(androidx.compose.foundation.shape.CircleShape)
                                            .background(
                                                when {
                                                    isDone -> levelThemeColor
                                                    isActive -> levelThemeColor.copy(alpha = 0.18f)
                                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                                }
                                            )
                                            .border(
                                                width = if (isActive) 2.dp else 1.dp,
                                                color = if (isActive || isDone) levelThemeColor else MaterialTheme.colorScheme.outlineVariant,
                                                shape = androidx.compose.foundation.shape.CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isDone) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Correcto",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else {
                                            Text(
                                                text = i.toString(),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isActive) levelThemeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    if (i < 3) {
                                        // Animated Connector line between beads
                                        Box(
                                            modifier = Modifier
                                                .width(40.dp)
                                                .height(4.dp)
                                                .background(
                                                    color = if (viewModel.currentPortalCorrectAnswers >= i + 1) levelThemeColor else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isLoading) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            color = levelThemeColor,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(54.dp)
                        )
                        
                        Text(
                            text = "Fisiquín está calculando el próximo reto...",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        
                        Text(
                            text = if (viewModel.lastFailedConcepts != null) {
                                "Reforzando con un ejercicio especial sobre \"${viewModel.lastFailedConcepts}\" para corregir y asegurar comprensión."
                            } else {
                                "Adaptando las constantes gravitacionales y cinemáticas al nivel de estudio '${settings?.studyLevel ?: "Básico"}'..."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }
        } else if (exercise == null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "¡Ops! Ocurrió un inconveniente al generar el reto.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Asegúrate de que cuentas con una API Key de Gemini configurada o conexión activa a Internet para habilitar la generación dinámica de física.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { viewModel.startChallengePathSession(viewModel.activeChallengeNodeId ?: "", viewModel.activeChallengeLevelNumber) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Reintentar Generar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Remediation active custom notification banner
            if (viewModel.lastFailedConcepts != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.tertiary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Remediación",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Senda de Refuerzo Personalizada",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "Este ejercicio adaptado se enfoca exactamente en: \"${viewModel.lastFailedConcepts}\". ¡Adelante!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }

            // Beautiful Statement / Question Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.HelpOutline, 
                                    contentDescription = null, 
                                    tint = levelThemeColor, 
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "ANÁLISIS TEÓRICO",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = levelThemeColor,
                                    letterSpacing = 1.sp
                                )
                            }

                            // Concept badge
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = levelThemeColor.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = exercise.conceptsTested,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = levelThemeColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = formatPhysicsFormulas(exercise.question, levelThemeColor),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            // Interactive Options List using circular letter badges (A, B, C, D) instead of system radios
            items(exercise.options.size) { index ->
                val optionText = exercise.options[index]
                val isSelected = viewModel.selectedChallengeOptionIndex == index
                val isConfirmed = viewModel.isChallengeAnswerConfirmed

                val cardColor = when {
                    isConfirmed && index == exercise.correctOptionIndex -> Color(0xFFD1FAE5) // Success soft green
                    isConfirmed && isSelected && index != exercise.correctOptionIndex -> Color(0xFFFEE2E2) // Error soft red
                    isSelected -> levelThemeColor.copy(alpha = 0.08f)
                    else -> MaterialTheme.colorScheme.surface
                }

                val borderStroke = when {
                    isConfirmed && index == exercise.correctOptionIndex -> androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF10B981))
                    isConfirmed && isSelected && index != exercise.correctOptionIndex -> androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFEF4444))
                    isSelected -> androidx.compose.foundation.BorderStroke(2.dp, levelThemeColor)
                    else -> androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                }

                val fontColor = when {
                    isConfirmed && index == exercise.correctOptionIndex -> Color(0xFF065F46)
                    isConfirmed && isSelected && index != exercise.correctOptionIndex -> Color(0xFF991B1B)
                    isSelected -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurface
                }

                val letterColor = when {
                    isConfirmed && index == exercise.correctOptionIndex -> Color(0xFF047857)
                    isConfirmed && isSelected && index != exercise.correctOptionIndex -> Color(0xFFB91C1C)
                    isSelected -> Color.White
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                val letterBg = when {
                    isConfirmed && index == exercise.correctOptionIndex -> Color(0xFFA7F3D0)
                    isConfirmed && isSelected && index != exercise.correctOptionIndex -> Color(0xFFFCA5A5)
                    isSelected -> levelThemeColor
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isConfirmed) {
                            viewModel.handleChallengeOptionSelected(index)
                        }
                        .testTag("challenge_option_$index"),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    shape = RoundedCornerShape(16.dp),
                    border = borderStroke,
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isSelected && !isConfirmed) 2.dp else 0.dp
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Letter badge (A, B, C, D)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(letterBg)
                                .border(
                                    width = if (isSelected) 0.dp else 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = androidx.compose.foundation.shape.CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when {
                                    isConfirmed && index == exercise.correctOptionIndex -> "✓"
                                    isConfirmed && isSelected && index != exercise.correctOptionIndex -> "✗"
                                    else -> when(index) { 0 -> "A" 1 -> "B" 2 -> "C" 3 -> "D" else -> "E" }
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = letterColor
                            )
                        }

                        Text(
                            text = formatPhysicsFormulas(optionText, fontColor),
                            style = MaterialTheme.typography.bodyMedium,
                            color = fontColor,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Action / Explanation / Next section
            item {
                val isConfirmed = viewModel.isChallengeAnswerConfirmed
                val isOptionSelected = viewModel.selectedChallengeOptionIndex != -1

                if (!isConfirmed) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.confirmChallengeAnswer() },
                        enabled = isOptionSelected,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("confirm_challenge_answer"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = levelThemeColor,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp), 
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check, 
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("Confirmar Respuesta", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                } else {
                    val isCorrect = viewModel.isCorrectChallengeAnswer
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Gamified validation card with soft glows
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCorrect) Color(0xFFECFDF5) else Color(0xFFFFFBEB)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.dp,
                                color = if (isCorrect) Color(0xFF10B981) else Color(0xFFF59E0B)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isCorrect) Color(0xFF10B981) else Color(0xFFF59E0B)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = if (isCorrect) "¡LOGRO CIENTÍFICO EN LA RUTA! 🎉 (+100 XP)" else "NUEVA OPORTUNIDAD CIENTÍFICA 💡",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Black,
                                        color = if (isCorrect) Color(0xFF065F46) else Color(0xFF92400E)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isCorrect) {
                                            "Felicitaciones por tu deducción analítica. Has sumado 100 puntos de experiencia (XP) para alimentar tu energía física en la senda escolar."
                                        } else {
                                            "¡Gran intento! Los errores son las mayores pistas para los científicos experimentales. El sendero ha capturado la duda para entregarte un reto remediador."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isCorrect) Color(0xFF047857) else Color(0xFF78350F),
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }

                        // Beautiful Tutor Card ("🎓 FISIQUÍN DICE:")
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.padding(end = 4.dp)
                                    ) {
                                        Text(
                                            text = "🎓 TUTOR FISIQUÍN",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = formatPhysicsFormulas(exercise.explanation, levelThemeColor),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 17.sp
                                )
                                
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = levelThemeColor,
                                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Ejemplo Real Cotidiano:",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = levelThemeColor
                                        )
                                        Text(
                                            text = formatPhysicsFormulas(exercise.everydayExample, levelThemeColor),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Next exercise button with prominent styling and standard target size
                        Button(
                            onClick = { viewModel.loadNextChallengeExercise() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("challenge_next_exercise"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = levelThemeColor)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp), 
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when {
                                        viewModel.currentPortalCorrectAnswers >= 3 -> "Terminar y Conquistar Portal 🏆"
                                        !isCorrect -> "Siguiente Pregunta (Refuerzo adaptado)"
                                        else -> "Siguiente Pregunta de Física"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Icon(
                                    imageVector = if (viewModel.currentPortalCorrectAnswers >= 3) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
