package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.PhysicsViewModel
import com.example.ui.viewmodel.SimType
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulatorScreen(viewModel: PhysicsViewModel) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Core Tab Select Header
        Surface(
            tonalElevation = 4.dp,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Text(
                    text = "Laboratorio de Simulaciones",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp)
                )
                Text(
                    text = "Elige un experimento interactivo para comprobar las leyes de la física",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                )

                TabRow(
                    selectedTabIndex = when(viewModel.currentSim) {
                        SimType.FreeFall -> 0
                        SimType.FrictionBlock -> 1
                        SimType.Waves -> 2
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = viewModel.currentSim == SimType.FreeFall,
                        onClick = {
                            viewModel.currentSim = SimType.FreeFall
                            viewModel.resetSimulation()
                        },
                        text = { Text("Caída Libre", maxLines = 1) }
                    )
                    Tab(
                        selected = viewModel.currentSim == SimType.FrictionBlock,
                        onClick = {
                            viewModel.currentSim = SimType.FrictionBlock
                            viewModel.resetSimulation()
                        },
                        text = { Text("Fuerzas", maxLines = 1) }
                    )
                    Tab(
                        selected = viewModel.currentSim == SimType.Waves,
                        onClick = {
                            viewModel.currentSim = SimType.Waves
                            viewModel.resetSimulation()
                        },
                        text = { Text("Ondas", maxLines = 1) }
                    )
                }
            }
        }

        // Contents
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen 1: Canvas Visualizer Box (takes direct values from simulation loops)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131824)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(24.dp))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when(viewModel.currentSim) {
                        SimType.FreeFall -> FreeFallCanvas(viewModel)
                        SimType.FrictionBlock -> FrictionBlockCanvas(viewModel)
                        SimType.Waves -> WavesCanvas(viewModel)
                    }
                }
            }

            // Realtime Output Values Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when(viewModel.currentSim) {
                    SimType.FreeFall -> {
                        OutputValueBadge(title = "Altura", amt = String.format("%.1f", viewModel.ffCurrentHeight) + " m", modifier = Modifier.weight(1f))
                        OutputValueBadge(title = "Velocidad", amt = String.format("%.1f", viewModel.ffCurrentVelocity) + " m/s", modifier = Modifier.weight(1f))
                        OutputValueBadge(title = "Tiempo", amt = String.format("%.2f", viewModel.ffElapsedTime) + " s", modifier = Modifier.weight(1f))
                    }
                    SimType.FrictionBlock -> {
                        val isMoving = viewModel.fbCurrentVelocity > 0.05f
                        OutputValueBadge(title = "Acel.", amt = String.format("%.2f", viewModel.fbAcceleration) + " m/s²", modifier = Modifier.weight(1f))
                        OutputValueBadge(title = "Estado", amt = if (isMoving) "Moviéndose" else "Estático", modifier = Modifier.weight(1f))
                        OutputValueBadge(title = "F. Fricción", amt = String.format("%.1f", viewModel.fbFrictionForce) + " N", modifier = Modifier.weight(1f))
                    }
                    SimType.Waves -> {
                        val waveLength = viewModel.waveSpeed / viewModel.waveFrequency
                        OutputValueBadge(title = "Frec.", amt = "${viewModel.waveFrequency} Hz", modifier = Modifier.weight(1f))
                        OutputValueBadge(title = "Amplitud", amt = "${viewModel.waveAmplitude.toInt()} dp", modifier = Modifier.weight(1f))
                        OutputValueBadge(title = "Longitud λ", amt = String.format("%.1f", waveLength) + " px", modifier = Modifier.weight(1f))
                    }
                }
            }

            // Action Control Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (viewModel.isSimRunning) {
                            viewModel.stopSimulation()
                        } else {
                            viewModel.startSimulation()
                        }
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp)
                        .testTag("sim_toggle_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (viewModel.isSimRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = if (viewModel.isSimRunning) Icons.Default.Refresh else Icons.Default.PlayArrow,
                        contentDescription = "Simulate action"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = if (viewModel.isSimRunning) "Pausar" else "¡Iniciar Simulación!")
                }

                FilledTonalButton(
                    onClick = { viewModel.resetSimulation() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sim_reset_button")
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reiniciar")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Reiniciar")
                }
            }

            // Interactive scrubber for Free Fall
            if (viewModel.currentSim == SimType.FreeFall) {
                val tMax = kotlin.math.sqrt(2f * viewModel.ffHeight / viewModel.ffGravity)
                val percentage = if (tMax > 0f) (viewModel.ffElapsedTime / tMax) * 100f else 0f
                ElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ajuste Instantáneo de la Caída",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = "Por solicitud de la cátedra de laboratorios de física, el ajuste del lapse ya NO se controla con una barra/slider. Escribe abajo el instante exacto en segundos para posicionar y observar el objeto.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Límite máximo de caída: ${String.format("%.2f", tMax)} s",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Instante: ${String.format("%.2f", viewModel.ffElapsedTime)} s",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        var writtenLapse by remember(viewModel.ffElapsedTime) {
                            mutableStateOf(String.format("%.2f", viewModel.ffElapsedTime).replace(",", "."))
                        }
                        var isInputError by remember { mutableStateOf(false) }

                        OutlinedTextField(
                            value = writtenLapse,
                            onValueChange = { input ->
                                writtenLapse = input
                                val parsed = input.replace(",", ".").toFloatOrNull()
                                if (parsed != null && parsed >= 0f && parsed <= tMax) {
                                    isInputError = false
                                    viewModel.adjustFreeFallTime(parsed)
                                } else {
                                    isInputError = true
                                }
                            },
                            label = { Text("Escribe instante de caída (segundos)") },
                            isError = isInputError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("freefall_lapse_input"),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                            ),
                            supportingText = {
                                if (isInputError) {
                                    Text("Error: Rango válido: 0 a ${String.format("%.2f", tMax)} segundos", color = MaterialTheme.colorScheme.error)
                                } else {
                                    Text("Posiciona el objeto escribiendo el valor (Ej: 1.5 o 2.3)")
                                }
                            },
                            singleLine = true
                        )
                    }
                }
            }

            // Interactive Sliders Box
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ajustar Parámetros de la Naturaleza",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    when(viewModel.currentSim) {
                        SimType.FreeFall -> {
                            // Slider Height
                            Text(
                                text = "Altura de Lanzamiento: ${viewModel.ffHeight.toInt()} metros",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = viewModel.ffHeight,
                                onValueChange = {
                                    viewModel.ffHeight = it
                                    viewModel.resetSimulation()
                                },
                                valueRange = 10f..100f,
                                modifier = Modifier.testTag("slider_height")
                            )

                            // Slider Gravity selection
                            var gLabel = "Tierra (9.81)"
                            if (viewModel.ffGravity < 3f) gLabel = "Luna (1.6)"
                            if (viewModel.ffGravity > 20f) gLabel = "Júpiter (24.8)"

                            Text(
                                text = "Gravedad ($gLabel m/s²): ${String.format("%.2f", viewModel.ffGravity)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = viewModel.ffGravity,
                                onValueChange = {
                                    viewModel.ffGravity = it
                                    viewModel.resetSimulation()
                                },
                                valueRange = 1.0f..30.0f,
                                modifier = Modifier.testTag("slider_gravity")
                            )

                            // Presets de Ambiente Row/Group
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Ambiente del Experimento:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val envs = listOf("Tierra", "Luna", "Marte", "Júpiter")
                                envs.forEach { env ->
                                    val isSelected = viewModel.ffEnvironmentName == env
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.ffEnvironmentName = env
                                            // auto adjust gravity depending on environment
                                            when(env) {
                                                "Tierra" -> viewModel.ffGravity = 9.81f
                                                "Luna" -> viewModel.ffGravity = 1.62f
                                                "Marte" -> viewModel.ffGravity = 3.71f
                                                "Júpiter" -> viewModel.ffGravity = 24.79f
                                            }
                                            viewModel.resetSimulation()
                                        },
                                        label = { Text(env) }
                                    )
                                }
                            }

                            // Object type selection
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Objeto a Dejar Caer Presets:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val objs = listOf("Esfera", "Balón", "Pluma", "Manzana", "OVNI")
                                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(objs.size) { i ->
                                        val obj = objs[i]
                                        val isSelected = viewModel.ffObjectType == obj
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                viewModel.ffObjectType = obj
                                                // adjust drag coefficients based on shape presets
                                                when(obj) {
                                                    "Esfera" -> viewModel.ffDragCoefficient = 0.05f
                                                    "Balón" -> viewModel.ffDragCoefficient = 0.25f
                                                    "Pluma" -> viewModel.ffDragCoefficient = 0.85f
                                                    "Manzana" -> viewModel.ffDragCoefficient = 0.15f
                                                    "OVNI" -> viewModel.ffDragCoefficient = 0.01f
                                                }
                                                viewModel.resetSimulation()
                                            },
                                            label = { Text(obj) }
                                        )
                                    }
                                }
                            }

                            // Wind resistance (coeficiente de arrastre) Slider
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Coeficiente de Arrastre (Fricción AI/Aire): ${String.format("%.2f", viewModel.ffDragCoefficient)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = viewModel.ffDragCoefficient,
                                onValueChange = {
                                    viewModel.ffDragCoefficient = it
                                    viewModel.resetSimulation()
                                },
                                valueRange = 0.0f..1.2f,
                                modifier = Modifier.testTag("slider_drag")
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Slider Mass
                            Text(
                                text = "Masa de Prueba: ${viewModel.ffMass.toInt()} kg (Se asocia visualmente)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = viewModel.ffMass,
                                onValueChange = {
                                    viewModel.ffMass = it
                                    viewModel.resetSimulation()
                                },
                                valueRange = 1f..20f,
                                modifier = Modifier.testTag("slider_mass")
                            )
                        }

                        SimType.FrictionBlock -> {
                            // Slider Applied Force
                            Text(
                                text = "Fuerza Aplicada: ${viewModel.fbForce.toInt()} N",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = viewModel.fbForce,
                                onValueChange = {
                                    viewModel.fbForce = it
                                    viewModel.resetSimulation()
                                },
                                valueRange = 0f..100f,
                                modifier = Modifier.testTag("slider_force")
                            )

                            // Slider Block Mass
                            Text(
                                text = "Masa del Bloque: ${viewModel.fbMass.toInt()} kg",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = viewModel.fbMass,
                                onValueChange = {
                                    viewModel.fbMass = it
                                    viewModel.resetSimulation()
                                },
                                valueRange = 5f..50f,
                                modifier = Modifier.testTag("slider_mass_block")
                            )

                            // Force Angle slider
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ángulo de Tracción (Fuerza Tiro): ${viewModel.fbForceAngle.toInt()}°",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = viewModel.fbForceAngle,
                                onValueChange = {
                                    viewModel.fbForceAngle = it
                                    viewModel.resetSimulation()
                                },
                                valueRange = -45.0f..45.0f,
                                modifier = Modifier.testTag("slider_fb_angle")
                            )

                            // Block Material Presets row
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Preset de Material y Suelo:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val mats = listOf("Madera", "Hielo", "Asfalto", "Personalizado")
                                mats.forEach { mat ->
                                    val isSelected = viewModel.fbMaterialPreset == mat
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.fbMaterialPreset = mat
                                            // preset coefficients
                                            when(mat) {
                                                "Madera" -> viewModel.fbFrictionCoefficient = 0.4f
                                                "Hielo" -> viewModel.fbFrictionCoefficient = 0.05f
                                                "Asfalto" -> viewModel.fbFrictionCoefficient = 0.7f
                                            }
                                            viewModel.resetSimulation()
                                        },
                                        label = { Text(mat) }
                                    )
                                }
                            }

                            // Slider Friction Coefficient
                            val muPercent = (viewModel.fbFrictionCoefficient * 100).toInt()
                            Text(
                                text = "Coeficiente de Fricción (μ): 0.${muPercent} (${if (muPercent < 10) "Muy liso" else "Rugoso"})",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = viewModel.fbFrictionCoefficient,
                                onValueChange = {
                                    viewModel.fbFrictionCoefficient = it
                                    viewModel.fbMaterialPreset = "Personalizado"
                                    viewModel.resetSimulation()
                                },
                                valueRange = 0.0f..0.8f,
                                modifier = Modifier.testTag("slider_friction")
                            )

                            // Show components switch
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Graficar Fuerza en Componentes (F_x, F_y)",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Switch(
                                    checked = viewModel.fbShowComponentVectors,
                                    onCheckedChange = { viewModel.fbShowComponentVectors = it },
                                    modifier = Modifier.testTag("switch_vectors")
                                )
                            }
                        }

                        SimType.Waves -> {
                            // Frequency
                            Text(
                                text = "Frecuencia Ondulatoria: ${viewModel.waveFrequency} Hz",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = viewModel.waveFrequency,
                                onValueChange = {
                                    viewModel.waveFrequency = it
                                    viewModel.resetSimulation()
                                },
                                valueRange = 0.5f..5.0f,
                                modifier = Modifier.testTag("slider_freq")
                            )

                            // Amplitude
                            Text(
                                text = "Amplitud máxima: ${viewModel.waveAmplitude.toInt()} dp",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = viewModel.waveAmplitude,
                                onValueChange = {
                                    viewModel.waveAmplitude = it
                                    viewModel.resetSimulation()
                                },
                                valueRange = 10f..60f,
                                modifier = Modifier.testTag("slider_amp")
                            )

                            // Wave types selection chips
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tipo de Onda Propagación:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val types = listOf("Transversal", "Longitudinal", "Pulso")
                                types.forEach { t ->
                                    val isSelected = viewModel.waveType == t
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.waveType = t
                                            viewModel.resetSimulation()
                                        },
                                        label = { Text(t) }
                                    )
                                }
                            }

                            // Amortiguamiento (Damping) Slider
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Amortiguamiento (Decaimiento): ${String.format("%.2f", viewModel.waveDamping)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = viewModel.waveDamping,
                                onValueChange = {
                                    viewModel.waveDamping = it
                                    viewModel.resetSimulation()
                                },
                                valueRange = 0.0f..1.5f,
                                modifier = Modifier.testTag("slider_damping")
                            )

                            // Wave Visual Themes selection Chips
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Espectro Temático de Color:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            androidx.compose.foundation.lazy.LazyRow(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val themes = listOf("Neón Celeste", "Fuego Rojo", "Verde Radiactivo", "Morado Eléctrico")
                                items(themes.size) { i ->
                                    val th = themes[i]
                                    val isSelected = viewModel.waveVisualTheme == th
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.waveVisualTheme = th
                                            viewModel.resetSimulation()
                                        },
                                        label = { Text(th) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Didactic physics explanation with equations
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Explanation",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Concepto Didáctico de Física",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    when(viewModel.currentSim) {
                        SimType.FreeFall -> {
                            Text(
                                text = "Teorema de Caída Libre: Demostración de Galileo",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatPhysicsFormulas("Ajusta la masa a 1 kg, inicia la simulación y anota el tiempo de caída. Luego auméntala a 20 kg e inicia de nuevo. ¡El tiempo es idéntico! \n\nEn ausencia de resistencia del aire, la gravedad acelera todos los cuerpos (maderas, metales, frutas) exactamente igual. \nFórmula útil: `h(t) = h_0 - 1/2 * g * t^2`"),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Justify
                            )
                        }

                        SimType.FrictionBlock -> {
                            Text(
                                text = "Segunda ley de Newton e Inercia de Fricción",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatPhysicsFormulas("La fricción máxima estática es `F_f = mu * m * g`.\nSi aplicas una fuerza menor, la fuerza de acción es cancelada por la fricción estática, de modo que la aceleración neta es cero y el bloque NO se moverá (Equilibrio).\n\nPara que el bloque acelere, tu fuerza aplicada debe superar la fricción del suelo. ¡Pruébalo aumentando la fuerza o rebajando `mu`!"),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Justify
                            )
                        }

                        SimType.Waves -> {
                            Text(
                                text = "Ondas: Transferencia de energía, no materia",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatPhysicsFormulas("La distancia entre una cresta y otra se llama Longitud de Onda (`lambda`). Cuanto mayor es la frecuencia (las veces que oscila la onda por segundo), menor el espacio entre picos, lo cual obedece la fórmula: \n`lambda = Velocidad / Frecuencia`.\nObserva cómo las partículas suben y bajan pero se mantienen fijas en su distancia horizontal."),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Justify
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun FreeFallCanvas(viewModel: PhysicsViewModel) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Background sky based on environmentName
        val skyColors = when (viewModel.ffEnvironmentName) {
            "Luna" -> listOf(Color(0xFF030712), Color(0xFF111827))
            "Marte" -> listOf(Color(0xFF451A03), Color(0xFF1C0A00))
            "Júpiter" -> listOf(Color(0xFF78350F), Color(0xFF2D1500))
            else -> listOf(Color(0xFF0F172A), Color(0xFF1E293B)) // Tierra
        }

        drawRect(
            brush = Brush.verticalGradient(colors = skyColors),
            topLeft = Offset.Zero,
            size = size
        )

        // Draw stars for Luna / Marte
        if (viewModel.ffEnvironmentName == "Luna" || viewModel.ffEnvironmentName == "Marte") {
            val starPositions = listOf(
                Offset(width * 0.15f, height * 0.2f),
                Offset(width * 0.35f, height * 0.12f),
                Offset(width * 0.55f, height * 0.25f),
                Offset(width * 0.75f, height * 0.15f),
                Offset(width * 0.9f, height * 0.3f),
                Offset(width * 0.08f, height * 0.55f),
                Offset(width * 0.28f, height * 0.65f),
                Offset(width * 0.48f, height * 0.6f),
                Offset(width * 0.68f, height * 0.75f),
                Offset(width * 0.88f, height * 0.5f)
            )
            val starColor = if (viewModel.ffEnvironmentName == "Luna") Color.White.copy(alpha = 0.6f) else Color(0xFFFFD8A8).copy(alpha = 0.5f)
            starPositions.forEach { pos ->
                drawCircle(color = starColor, radius = 1.2.dp.toPx(), center = pos)
            }
        }

        val rulerX = 40.dp.toPx()
        drawLine(
            color = Color(0xFF475569),
            start = Offset(rulerX, 20.dp.toPx()),
            end = Offset(rulerX, height - 20.dp.toPx()),
            strokeWidth = 2.dp.toPx()
        )

        val tickCount = 10
        val drawHeightArea = height - 40.dp.toPx()
        for (i in 0..tickCount) {
            val yPos = 20.dp.toPx() + (drawHeightArea / tickCount) * i
            drawLine(
                color = if (i % 2 == 0) Color.White else Color(0xFF94A3B8),
                start = Offset(rulerX - 5.dp.toPx(), yPos),
                end = Offset(rulerX, yPos),
                strokeWidth = if (i % 2 == 0) 3.dp.toPx() else 1.5.dp.toPx()
            )
        }

        drawRect(
            color = Color(0xFF334155),
            topLeft = Offset(rulerX, 10.dp.toPx()),
            size = Size(width - rulerX - 30.dp.toPx(), 10.dp.toPx())
        )

        // Ground color
        val groundColor = when (viewModel.ffEnvironmentName) {
            "Luna" -> Color(0xFF64748B)
            "Marte" -> Color(0xFFB45309) // rust red
            "Júpiter" -> Color(0xFFD97706) // orange clouds
            else -> Color(0xFF475569) // Tierra grey
        }
        drawRect(
            color = groundColor,
            topLeft = Offset(0f, height - 20.dp.toPx()),
            size = Size(width, 20.dp.toPx())
        )

        // Drop calculations
        val currentPercent = viewModel.ffCurrentHeight / viewModel.ffHeight
        val ballRadius = (12f + (viewModel.ffMass * 0.8f)).dp.toPx()
        val ballCenterX = width / 2f + 30.dp.toPx()
        val pathStart = 20.dp.toPx() + ballRadius
        val pathEnd = height - 20.dp.toPx() - ballRadius
        val drawablePathLength = pathEnd - pathStart
        val ballCenterY = pathEnd - (drawablePathLength * currentPercent)

        // Trace line
        drawLine(
            color = Color(0x3338BDF8),
            start = Offset(ballCenterX, pathStart),
            end = Offset(ballCenterX, ballCenterY),
            strokeWidth = 2.dp.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        )

        // Air drag wind streams
        if (viewModel.ffDragCoefficient > 0f && viewModel.ffCurrentVelocity > 2f && viewModel.ffCurrentHeight > 0.5f) {
            val dragIntensity = (viewModel.ffDragCoefficient * 10f).coerceIn(1f, 5f).toInt()
            val streamHeight = (10.dp.toPx() + (viewModel.ffCurrentVelocity * 0.8f).coerceIn(0f, 60f))
            for (w in 0..dragIntensity) {
                val lineX = ballCenterX + (w - dragIntensity / 2f) * (ballRadius * 0.5f)
                val lineYStart = ballCenterY - ballRadius - 4.dp.toPx()
                val lineYEnd = lineYStart - streamHeight
                drawLine(
                    color = Color.White.copy(alpha = 0.4f),
                    start = Offset(lineX, lineYStart),
                    end = Offset(lineX, lineYEnd),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        if (viewModel.ffCurrentHeight < 0.1f) {
            drawCircle(
                color = Color(0x7738BDF8),
                radius = ballRadius * 1.8f,
                center = Offset(ballCenterX, pathEnd),
                style = Stroke(width = 3.dp.toPx())
            )
        }

        // Render themed shapes
        when (viewModel.ffObjectType) {
            "Balón" -> { // Basketball
                drawCircle(Color(0xFFEA580C), ballRadius, Offset(ballCenterX, ballCenterY))
                drawCircle(Color.Black, ballRadius, Offset(ballCenterX, ballCenterY), style = Stroke(width = 1.5.dp.toPx()))
                drawLine(Color.Black, Offset(ballCenterX - ballRadius, ballCenterY), Offset(ballCenterX + ballRadius, ballCenterY), strokeWidth = 1.5.dp.toPx())
                drawLine(Color.Black, Offset(ballCenterX, ballCenterY - ballRadius), Offset(ballCenterX, ballCenterY + ballRadius), strokeWidth = 1.5.dp.toPx())
            }
            "Pluma" -> { // White feather
                val featherPath = Path().apply {
                    moveTo(ballCenterX, ballCenterY - ballRadius)
                    quadraticTo(ballCenterX + ballRadius * 0.7f, ballCenterY, ballCenterX, ballCenterY + ballRadius)
                    quadraticTo(ballCenterX - ballRadius * 0.7f, ballCenterY, ballCenterX, ballCenterY - ballRadius)
                }
                drawPath(featherPath, Color(0xFFE2E8F0))
                drawLine(Color(0xFF94A3B8), Offset(ballCenterX, ballCenterY - ballRadius * 0.9f), Offset(ballCenterX, ballCenterY + ballRadius * 0.9f), strokeWidth = 2.dp.toPx())
            }
            "Manzana" -> { // Red Apple with leaf
                drawCircle(Color(0xFFDC2626), ballRadius * 0.95f, Offset(ballCenterX - ballRadius * 0.1f, ballCenterY + ballRadius * 0.1f))
                drawCircle(Color(0xFFDC2626), ballRadius * 0.95f, Offset(ballCenterX + ballRadius * 0.1f, ballCenterY + ballRadius * 0.1f))
                drawLine(Color(0xFF78350F), Offset(ballCenterX, ballCenterY - ballRadius * 0.2f), Offset(ballCenterX + ballRadius * 0.2f, ballCenterY - ballRadius * 1.1f), strokeWidth = 2.5.dp.toPx())
                val leafPath = Path().apply {
                    moveTo(ballCenterX + ballRadius * 0.1f, ballCenterY - ballRadius * 0.7f)
                    quadraticTo(ballCenterX - ballRadius * 0.4f, ballCenterY - ballRadius * 1.2f, ballCenterX - ballRadius * 0.8f, ballCenterY - ballRadius * 0.8f)
                    quadraticTo(ballCenterX - ballRadius * 0.3f, ballCenterY - ballRadius * 0.6f, ballCenterX + ballRadius * 0.1f, ballCenterY - ballRadius * 0.7f)
                }
                drawPath(leafPath, Color(0xFF16A34A))
            }
            "OVNI" -> { // Saucer
                val ufoBody = Path().apply {
                    moveTo(ballCenterX - ballRadius * 1.4f, ballCenterY)
                    quadraticTo(ballCenterX, ballCenterY - ballRadius * 0.6f, ballCenterX + ballRadius * 1.4f, ballCenterY)
                    quadraticTo(ballCenterX, ballCenterY + ballRadius * 0.6f, ballCenterX - ballRadius * 1.4f, ballCenterY)
                }
                drawPath(ufoBody, Color(0xFF64748B))
                drawCircle(Color(0xFF38BDF8).copy(alpha = 0.75f), ballRadius * 0.5f, Offset(ballCenterX, ballCenterY - ballRadius * 0.2f))
                drawCircle(Color(0xFF22C55E), 2.dp.toPx(), Offset(ballCenterX - ballRadius * 0.8f, ballCenterY))
                drawCircle(Color(0xFF22C55E), 2.dp.toPx(), Offset(ballCenterX, ballCenterY + ballRadius * 0.1f))
                drawCircle(Color(0xFF22C55E), 2.dp.toPx(), Offset(ballCenterX + ballRadius * 0.8f, ballCenterY))
            }
            else -> { // Classic Sphere with nice shading
                val ballColor = when {
                    viewModel.ffGravity < 3f -> Color(0xFFA5F3FC) // Luna
                    viewModel.ffGravity > 20f -> Color(0xFFF43F5E) // Jup
                    else -> Color(0xFF22C55E) // Tierra
                }
                drawCircle(ballColor, ballRadius, Offset(ballCenterX, ballCenterY))
                drawCircle(Color.White.copy(alpha = 0.5f), ballRadius * 0.35f, Offset(ballCenterX - ballRadius * 0.3f, ballCenterY - ballRadius * 0.3f))
            }
        }
    }
}

@Composable
fun FrictionBlockCanvas(viewModel: PhysicsViewModel) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Dark laboratory background
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0B0F19), Color(0xFF1B2332))
            ),
            topLeft = Offset.Zero,
            size = size
        )

        // Draw road based on material preset
        val roadY = height * 0.7f
        val concreteColor = when (viewModel.fbMaterialPreset) {
            "Hielo" -> Color(0xFF7DD3FC)
            "Asfalto" -> Color(0xFF1E293B)
            else -> Color(0xFF64748B) // Madera / Custom
        }

        drawLine(
            color = concreteColor,
            start = Offset(0f, roadY),
            end = Offset(width, roadY),
            strokeWidth = 6.dp.toPx()
        )

        // Road dash markings or gravel grain
        if (viewModel.fbMaterialPreset == "Asfalto") {
            for (i in 0..width.toInt() step 30) {
                drawCircle(Color(0x33FFFFFF), 1.5.dp.toPx(), Offset(i.toFloat(), roadY + 6.dp.toPx()))
                drawCircle(Color(0x22FFFFFF), 1.dp.toPx(), Offset(i.toFloat() + 15f, roadY + 12.dp.toPx()))
            }
        } else {
            for (i in 0..width.toInt() step 60) {
                drawLine(
                    color = Color(0x4494A3B8),
                    start = Offset(i.toFloat(), roadY + 8.dp.toPx()),
                    end = Offset(i.toFloat() + 30f, roadY + 8.dp.toPx()),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }

        // Block specs
        val blockWidth = 90.dp.toPx()
        val blockHeight = 55.dp.toPx()
        val startX = (width / 2f) - (blockWidth / 2f) + viewModel.fbPositionX
        val blockY = roadY - blockHeight

        val wheelRadius = 8.dp.toPx()
        val wheelY = roadY - wheelRadius
        val wheelLeftX = startX + blockWidth * 0.25f
        val wheelRightX = startX + blockWidth * 0.75f

        // Wheeled block
        drawCircle(Color(0xFF0F172A), wheelRadius, Offset(wheelLeftX, wheelY))
        drawCircle(Color(0xFF0F172A), wheelRadius, Offset(wheelRightX, wheelY))
        drawCircle(Color(0xFF94A3B8), wheelRadius * 0.5f, Offset(wheelLeftX, wheelY))
        drawCircle(Color(0xFF94A3B8), wheelRadius * 0.5f, Offset(wheelRightX, wheelY))

        // Crate style/coloring
        when (viewModel.fbMaterialPreset) {
            "Hielo" -> { // Ice block - light cyan translucent container
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFF7DD3FC))),
                    topLeft = Offset(startX, blockY - wheelRadius * 0.5f),
                    size = Size(blockWidth, blockHeight - wheelRadius * 0.5f)
                )
                // Ice cracks
                drawLine(Color(0x77FFFFFF), Offset(startX + 10f, blockY + 10f), Offset(startX + 40f, blockY + 30f), strokeWidth = 2.dp.toPx())
                drawLine(Color(0x77FFFFFF), Offset(startX + 60f, blockY + 20f), Offset(startX + 80f, blockY + 45f), strokeWidth = 2.dp.toPx())
            }
            "Asfalto" -> { // Heavy rough grey block
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))),
                    topLeft = Offset(startX, blockY - wheelRadius * 0.5f),
                    size = Size(blockWidth, blockHeight - wheelRadius * 0.5f)
                )
                drawRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(startX, blockY - wheelRadius * 0.5f),
                    size = Size(blockWidth, blockHeight - wheelRadius * 0.5f),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            else -> { // Classic wooden block crate
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFD97706), Color(0xFFB45309))),
                    topLeft = Offset(startX, blockY - wheelRadius * 0.5f),
                    size = Size(blockWidth, blockHeight - wheelRadius * 0.5f)
                )
                drawLine(
                    color = Color(0xFF78350F),
                    start = Offset(startX + 10f, blockY + 10f),
                    end = Offset(startX + blockWidth - 10f, blockY + blockHeight - 15f),
                    strokeWidth = 4.dp.toPx()
                )
            }
        }

        // Mass caption
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 12.dp.toPx()
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            textAlign = android.graphics.Paint.Align.CENTER
        }
        drawContext.canvas.nativeCanvas.drawText(
            "${viewModel.fbMass.toInt()} kg",
            startX + blockWidth / 2f,
            blockY + blockHeight / 2f + 4.dp.toPx(),
            paint
        )

        // VECTOR FORCES DECOMPOSITION
        val arrowY = blockY + blockHeight / 2f
        val centerOfBlock = startX + blockWidth / 2f

        // 1. APPLIED FORCE DECOMPOSED VECTOR
        if (viewModel.fbForce > 0f) {
            val forceScale = (viewModel.fbForce * 1.5f).coerceIn(15f, 150f)
            val angleRad = Math.toRadians(viewModel.fbForceAngle.toDouble())
            val dx = forceScale * Math.cos(angleRad).toFloat()
            val dy = -forceScale * Math.sin(angleRad).toFloat() // up in canvas is negative Y

            val startPoint = Offset(startX + blockWidth, arrowY)
            val endPoint = Offset(startX + blockWidth + dx, arrowY + dy)

            // Vector line
            drawLine(
                color = Color(0xFF22C55E),
                start = startPoint,
                end = endPoint,
                strokeWidth = 4.dp.toPx()
            )

            // Arrow head
            val len = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
            if (len > 0.1f) {
                val ux = dx / len
                val uy = dy / len
                val px = -uy
                val py = ux
                val arrowHeadPath = Path().apply {
                    moveTo(endPoint.x, endPoint.y)
                    lineTo(endPoint.x - ux * 15f + px * 8f, endPoint.y - uy * 15f + py * 8f)
                    lineTo(endPoint.x - ux * 15f - px * 8f, endPoint.y - uy * 15f - py * 8f)
                    close()
                }
                drawPath(arrowHeadPath, Color(0xFF22C55E))
            }

            // Draw co-vectors components if toggled
            if (viewModel.fbShowComponentVectors && Math.abs(viewModel.fbForceAngle) > 2f) {
                // Horizontal pull F_ap,x
                drawLine(
                    color = Color(0xAA4ADE80),
                    start = startPoint,
                    end = Offset(startPoint.x + dx, startPoint.y),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
                // Vertical pull F_ap,y
                drawLine(
                    color = Color(0xAA4ADE80),
                    start = Offset(startPoint.x + dx, startPoint.y),
                    end = endPoint,
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
            }
        }

        // 2. FRICTION EXERTED VECTOR
        if (viewModel.fbFrictionForce > 0f) {
            val frictionScale = (viewModel.fbFrictionForce * 1.5f).coerceIn(15f, 150f)
            val startPoint = Offset(startX, arrowY)
            val endPoint = Offset(startX - frictionScale, arrowY)

            drawLine(
                color = Color(0xFFF97316),
                start = startPoint,
                end = endPoint,
                strokeWidth = 4.dp.toPx()
            )
            val arrowPathLeft = Path().apply {
                moveTo(endPoint.x, endPoint.y)
                lineTo(endPoint.x + 15f, endPoint.y - 10f)
                lineTo(endPoint.x + 15f, endPoint.y + 10f)
                close()
            }
            drawPath(path = arrowPathLeft, color = Color(0xFFF97316))
        }

        // 3. GRAVITY WEIGHT VECTOR (Red pointing down)
        val weightEnd = blockY + blockHeight + 40.dp.toPx()
        drawLine(
            color = Color(0xFFEF4444),
            start = Offset(centerOfBlock, blockY + blockHeight / 2f),
            end = Offset(centerOfBlock, weightEnd),
            strokeWidth = 2.5.dp.toPx()
        )
        val capWeight = Path().apply {
            moveTo(centerOfBlock, weightEnd)
            lineTo(centerOfBlock - 8f, weightEnd - 10f)
            lineTo(centerOfBlock + 8f, weightEnd - 10f)
            close()
        }
        drawPath(path = capWeight, color = Color(0xFFEF4444))

        // 4. NORMAL FORCE VECTOR (Blue pointing up)
        val maxNormScale = 60.dp.toPx()
        val g = 9.8f
        val angleRad = Math.toRadians(viewModel.fbForceAngle.toDouble())
        val fAppliedY = viewModel.fbForce * Math.sin(angleRad).toFloat()
        val normalForceVal = (viewModel.fbMass * g - fAppliedY).coerceAtLeast(0f)
        val maxPossibleNormal = viewModel.fbMass * g
        val normScalePercent = if (maxPossibleNormal > 0f) normalForceVal / maxPossibleNormal else 0f
        val normalEnd = blockY - (maxNormScale * normScalePercent)

        drawLine(
            color = Color(0xFF38BDF8),
            start = Offset(centerOfBlock, blockY + 5.dp.toPx()),
            end = Offset(centerOfBlock, normalEnd),
            strokeWidth = 2.5.dp.toPx()
        )
        val capNormal = Path().apply {
            moveTo(centerOfBlock, normalEnd)
            lineTo(centerOfBlock - 8f, normalEnd + 10f)
            lineTo(centerOfBlock + 8f, normalEnd + 10f)
            close()
        }
        drawPath(path = capNormal, color = Color(0xFF38BDF8))

        // Vector labels
        val labelPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 9.dp.toPx()
        }
        drawContext.canvas.nativeCanvas.drawText("F_ap", startX + blockWidth + 15f, arrowY - 14f, labelPaint)
        drawContext.canvas.nativeCanvas.drawText("F_fr", startX - 35f, arrowY - 14f, labelPaint)
        drawContext.canvas.nativeCanvas.drawText("W=mg", centerOfBlock + 10f, weightEnd, labelPaint)
        drawContext.canvas.nativeCanvas.drawText("F_Normal", centerOfBlock + 10f, normalEnd + 12f, labelPaint)
    }
}

@Composable
fun WavesCanvas(viewModel: PhysicsViewModel) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Ocean cosmic space background
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF040D1A), Color(0xFF0F1E36))
            ),
            topLeft = Offset.Zero,
            size = size
        )

        val centerY = height / 2f
        drawLine(
            color = Color(0xFF1E293B),
            start = Offset(0f, centerY),
            end = Offset(width, centerY),
            strokeWidth = 1.dp.toPx()
        )

        val waveColor = when (viewModel.waveVisualTheme) {
            "Fuego Rojo" -> Color(0xFFF97316)
            "Verde Radiactivo" -> Color(0xFF84CC16)
            "Morado Eléctrico" -> Color(0xFFA855F7)
            else -> Color(0xFF38BDF8) // Neón Celeste
        }

        val waveLength = viewModel.waveSpeed / viewModel.waveFrequency

        if (viewModel.waveType == "Longitudinal") {
            // Render longitudinal compression-rarefaction medium particles!
            // Instead of vertical waves, columns of dots compress and expand horizontally.
            val dotRows = 5
            val pointsCount = 75
            val xStride = width / pointsCount

            for (i in 0..pointsCount) {
                val baseX = i * xStride
                // Damping factor
                val expDamping = Math.exp(- (viewModel.waveDamping * baseX / width).toDouble()).toFloat()

                val angle = 2 * Math.PI * (baseX / waveLength) - (viewModel.waveTimeOffset * 0.05f)
                val displacement = (viewModel.waveAmplitude.dp.toPx() * 0.45f) * sin(angle).toFloat() * expDamping
                val finalX = baseX + displacement

                // Draw dots vertically to fill the column
                for (r in 0 until dotRows) {
                    val dotY = centerY - 40.dp.toPx() + r * 20.dp.toPx()
                    drawCircle(
                        color = waveColor.copy(alpha = if (expDamping < 0.2f) 0.3f else 0.85f),
                        radius = 2.5.dp.toPx(),
                        center = Offset(finalX, dotY)
                    )
                }
            }

            // Render a larger highlighted particles to track horizontal displacement
            val guideSpacing = width / 5f
            for (i in 1..4) {
                val baseXNode = i * guideSpacing
                val expDampingNode = Math.exp(- (viewModel.waveDamping * baseXNode / width).toDouble()).toFloat()
                val angle = 2 * Math.PI * (baseXNode / waveLength) - (viewModel.waveTimeOffset * 0.05f)
                val displacementNode = (viewModel.waveAmplitude.dp.toPx() * 0.45f) * sin(angle).toFloat() * expDampingNode
                val nodeX = baseXNode + displacementNode

                // Draw horizontal guide reference line representing equilibrium center
                drawLine(
                    color = Color(0x33FBBF24),
                    start = Offset(baseXNode - 15.dp.toPx(), centerY),
                    end = Offset(baseXNode + 15.dp.toPx(), centerY),
                    strokeWidth = 1.dp.toPx()
                )

                drawCircle(
                    color = Color(0xFFFBBF24),
                    radius = 6.dp.toPx(),
                    center = Offset(nodeX, centerY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.dp.toPx(),
                    center = Offset(nodeX, centerY)
                )
            }
        } else {
            // Render Transversal or Pulse continuous visualizer paths
            val wavePath = Path()
            val totalPoints = width.toInt()

            for (x in 0..totalPoints step 2) {
                val expDamping = Math.exp(- (viewModel.waveDamping * x / width).toDouble()).toFloat()
                
                val angle = 2 * Math.PI * (x.toFloat() / waveLength) - (viewModel.waveTimeOffset * 0.05f)

                val magnitude = if (viewModel.waveType == "Pulso") {
                    // Cosine-squared wave packet propagating across screen
                    val pulseCenter = (viewModel.waveTimeOffset * 2.5f) % (width + 300f) - 150f
                    val dist = Math.abs(x.toFloat() - pulseCenter)
                    val pulseEnvelope = Math.max(0.0, Math.exp(- (dist * dist / (50f * 50f)).toDouble())).toFloat()
                    viewModel.waveAmplitude.dp.toPx() * pulseEnvelope
                } else {
                    // Regular Transversal
                    viewModel.waveAmplitude.dp.toPx()
                }

                val yValue = centerY + magnitude * sin(angle).toFloat() * expDamping

                if (x == 0) {
                    wavePath.moveTo(0f, yValue)
                } else {
                    wavePath.lineTo(x.toFloat(), yValue)
                }
            }

            drawPath(
                path = wavePath,
                color = waveColor,
                style = Stroke(width = 3.5.dp.toPx())
            )

            // Dynamic tracking medium nodes
            val particleSpacing = width / 5f
            for (i in 1..4) {
                val nodeX = i * particleSpacing
                val expDampingNode = Math.exp(- (viewModel.waveDamping * nodeX / width).toDouble()).toFloat()
                val angle = 2 * Math.PI * (nodeX / waveLength) - (viewModel.waveTimeOffset * 0.05f)

                val magnitude = if (viewModel.waveType == "Pulso") {
                    val pulseCenter = (viewModel.waveTimeOffset * 2.5f) % (width + 300f) - 150f
                    val dist = Math.abs(nodeX - pulseCenter)
                    val pulseEnvelope = Math.max(0.0, Math.exp(- (dist * dist / (50f * 50f)).toDouble())).toFloat()
                    viewModel.waveAmplitude.dp.toPx() * pulseEnvelope
                } else {
                    viewModel.waveAmplitude.dp.toPx()
                }

                val nodeY = centerY + magnitude * sin(angle).toFloat() * expDampingNode

                drawLine(
                    color = Color(0x33FBBF24),
                    start = Offset(nodeX, centerY - magnitude),
                    end = Offset(nodeX, centerY + magnitude),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
                )

                drawCircle(
                    color = Color(0xFFFBBF24),
                    radius = 7.dp.toPx(),
                    center = Offset(nodeX, nodeY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.5.dp.toPx(),
                    center = Offset(nodeX, nodeY)
                )
            }
        }
    }
}

@Composable
fun OutputValueBadge(title: String, amt: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = amt,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1
            )
        }
    }
}
