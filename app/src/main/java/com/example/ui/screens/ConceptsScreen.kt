package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.PhysicsViewModel

data class PhysicsConcept(
    val title: String,
    val category: String,
    val formula: String,
    val variables: String,
    val relationship: String,
    val utilityConditions: String,
    val color: Color,
    val variants: List<String> = emptyList()
)

val conceptsList = listOf(
    PhysicsConcept(
        title = "Velocidad en M.R.U.",
        category = "Cinemática",
        formula = "v = d / t",
        variables = "v = velocidad (m/s)\nd = distancia recorrida (m)\nt = tiempo transcurrido (s)",
        relationship = "La velocidad es directamente proporcional a la distancia e inversamente proporcional al tiempo. A mayor distancia recorrida en un mismo lapso, mayor velocidad.",
        utilityConditions = "Válido solo cuando no hay acelaración (a = 0) y la trayectoria es recta. No aplica si el móvil gira o cambia su rapidez.",
        color = Color(0xFF10B981),
        variants = listOf(
            "d = v · t  (Distancia recorrida)",
            "t = d / v  (Tiempo transcurrido)"
        )
    ),
    PhysicsConcept(
        title = "Aceleración M.R.U.A.",
        category = "Cinemática",
        formula = "a = (v_f - v_i) / t",
        variables = "a = aceleración (m/s²)\nv_f = velocidad final (m/s)\nv_i = velocidad inicial (m/s)\nt = intervalo de tiempo (s)",
        relationship = "La aceleración mide el cambio en la velocidad con respecto al tiempo transcurrido. Si la velocidad final es menor que la inicial, el cuerpo decelera (a < 0).",
        utilityConditions = "Válido para trayectorias rectilíneas con cambios uniformes de rapidez. No es útil si el ritmo de cambio de velocidad varía en el tiempo.",
        color = Color(0xFF10B981),
        variants = listOf(
            "v_f = v_i + a · t  (Velocidad final)",
            "d = v_i · t + ½ · a · t²  (Distancia recorrida)",
            "v_f² = v_i² + 2 · a · d  (Velocidad final sin tiempo)",
            "t = (v_f - v_i) / a  (Tiempo de aceleración)"
        )
    ),
    PhysicsConcept(
        title = "Caída Libre (Velocidad Final)",
        category = "Cinemática",
        formula = "v_f = g · t",
        variables = "v_f = velocidad final en caída libre (m/s)\ng = gravedad aproximada (9.8 m/s²)\nt = tiempo transcurrido (s)",
        relationship = "La velocidad aumenta de manera perfectamente lineal con el tiempo continuo de caída, acelerando a una tasa constante determinada por la gravedad local.",
        utilityConditions = "Aplica para caídas verticales libres en el vacío o bajas velocidades donde el rozamiento de arrastre del aire se considera despreciable.",
        color = Color(0xFF10B981),
        variants = listOf(
            "h = ½ · g · t²  (Altura de caída libre)",
            "v_f = √(2 · g · h)  (Velocidad final por altura)",
            "t = √(2 · h / g)  (Tiempo total de caída)",
            "v_f = v_i + g · t  (Con velocidad inicial)"
        )
    ),
    PhysicsConcept(
        title = "Segunda Ley de Newton",
        category = "Dinámica",
        formula = "F = m · a",
        variables = "F = fuerza neta total (N, Newtons)\nm = masa del cuerpo (kg)\na = aceleración lograda (m/s²)",
        relationship = "La aceleración producida es directamente proporcional a la fuerza neta aplicada e inversamente proporcional a la masa del cuerpo (que actúa como inercia).",
        utilityConditions = "Útil en mecánica clásica (velocidades mucho menores que la luz) para masas constantes. Falla si el cuerpo viaja a velocidades relativistas.",
        color = Color(0xFFF59E0B),
        variants = listOf(
            "a = F / m  (Aceleración producida)",
            "m = F / a  (Masa inercial equivalente)",
            "F · t = m · Δv  (Teorema del impulso)"
        )
    ),
    PhysicsConcept(
        title = "Fuerza de Rozamiento (Fricción)",
        category = "Dinámica",
        formula = "f_r = μ · N",
        variables = "f_r = fuerza de fricción (N)\nμ = coeficiente de fricción (adimensional)\nN = fuerza normal de compresión (N)",
        relationship = "La resistencia friccional al deslizamiento es directamente proporcional a la fuerza normal que une a las dos superficies. No depende del área de contacto visible.",
        utilityConditions = "Aplica a fricción seca entre superficies sólidas rígidas. Falla al analizar rozamientos viscosos (fricción de fluidos) o de alta adhesión molecular.",
        color = Color(0xFFF59E0B),
        variants = listOf(
            "μ = f_r / N  (Coeficiente de fricción estática o cinética)",
            "N = f_r / μ  (Fuerza normal de soporte)",
            "N = m · g · cos(θ)  (Fuerza normal en plano inclinado)"
        )
    ),
    PhysicsConcept(
        title = "Fuerza Centrípeta en Giros",
        category = "Dinámica",
        formula = "F_c = m · v² / r",
        variables = "F_c = fuerza centrípeta (N)\nm = masa del cuerpo móvil (kg)\nv = velocidad tangencial (m/s)\nr = radio de curvatura circular (m)",
        relationship = "Representa la fuerza neta requerida dirigida radialmente al centro para curvar el camino. Crece cuadráticamente con la velocidad y disminuye para curvas amplias.",
        utilityConditions = "Aplica a cualquier cuerpo describiendo trayectorias curvilíneas. Válida de forma continua para círculos perfectos o instantánea para curvas elípticas.",
        color = Color(0xFFF59E0B),
        variants = listOf(
            "v = √(F_c · r / m)  (Velocidad tangencial segura)",
            "r = m · v² / F_c  (Radio de curvatura mínimo)",
            "a_c = v² / r  (Aceleración centrípeta lineal)",
            "F_c = m · ω² · r  (Fuerza por velocidad angular ω)"
        )
    ),
    PhysicsConcept(
        title = "Trabajo Mecánico",
        category = "Energía",
        formula = "W = F · d · cos(θ)",
        variables = "W = trabajo realizado (J, Joules)\nF = magnitud de la fuerza aplicada (N)\nd = distancia recorrida (m)\nθ = ángulo entre la fuerza y el movimiento",
        relationship = "Mide la transferencia activa de energía útil al cuerpo. El trabajo es mecánico máximo si el empuje es paralelo al camino, y nulo si actúa a noventa grados.",
        utilityConditions = "Válido para fuerzas rígidas constantes sobre una distancia lineal definida. Si la fuerza fluctúa libremente, se requiere integración diferencial.",
        color = Color(0xFFEF4444),
        variants = listOf(
            "F = W / (d · cos(θ))  (Fuerza requerida aplicada)",
            "d = W / (F · cos(θ))  (Distancia recorrida útil)",
            "W = ΔE_c  (Teorema Trabajo-Energía Cinética)"
        )
    ),
    PhysicsConcept(
        title = "Energía Cinética traslacional",
        category = "Energía",
        formula = "E_c = ½ · m · v²",
        variables = "E_c = energía del movimiento (J, Joules)\nm = masa del cuerpo (kg)\nv = rapidez lineal del móvil (m/s)",
        relationship = "Energía asociada a la rapidez del cuerpo. Como crece al cuadrado de la velocidad, duplicar el viaje cuadruplica la energía y la distancia necesaria para frenarlo.",
        utilityConditions = "Aplicable a cuerpos rígidos sin rotación en mecánica clásica. Es impreciso a escala cuántica subatómica o hiperveloz (mecánica cuántica y relativista).",
        color = Color(0xFFEF4444),
        variants = listOf(
            "v = √(2 · E_c / m)  (Rapidez en función de energía)",
            "m = 2 · E_c / v²  (Masa en función de rapidez)",
            "E_c = p² / (2 · m)  (Energía mediante momento p)"
        )
    ),
    PhysicsConcept(
        title = "Energía Potencial Gravitatoria",
        category = "Energía",
        formula = "E_p = m · g · h",
        variables = "E_p = energía potencial gravitatoria (J)\nm = masa del objeto (kg)\ng = aceleración de gravedad (m/s²)\nh = nivel de altura vertical (m)",
        relationship = "Energía asociada a la posición o altura del objeto en relación a un plano de referencia. Depende linealmente del peso del cuerpo y de la distancia ascendida.",
        utilityConditions = "Válido estrictamente para puntos relativos cercanos de la Tierra donde g es uniforme. Inadecuado para satélites en distancias variables o viajes cósmicos.",
        color = Color(0xFFEF4444),
        variants = listOf(
            "h = E_p / (m · g)  (Altura alcanzada)",
            "m = E_p / (g · h)  (Masa del objeto)",
            "g = E_p / (m · h)  (Gravedad local equivalente)"
        )
    ),
    PhysicsConcept(
        title = "Ley de Gravitación Universal",
        category = "Gravedad",
        formula = "F_g = G · (m₁ · m₂) / r²",
        variables = "F_g = fuerza gravitacional atractiva (N)\nG = constante cósmica (6.674×10⁻¹¹ N·m²/kg²)\nm₁, m₂ = masas de los cuerpos (kg)\nr = distancia entre centros (m)",
        relationship = "La atracción es de rango infinito. Aumenta con masas masivas y decrece velozmente con el cuadrado de la separación espacial entre los objetos cósmicos.",
        utilityConditions = "Apto para satélites, órbitas u objetos macroscópicos separados. No explica la precesión exacta de Mercurio ni lentes gravitacionales de fotones.",
        color = Color(0xFF3B82F6),
        variants = listOf(
            "r = √(G · m₁ · m₂ / F_g)  (Distancia orbital entre centros)",
            "g = G · M / R²  (Aceleración gravitatoria planetaria)",
            "G = F_g · r² / (m₁ · m₂)  (Constante de gravitación)"
        )
    ),
    PhysicsConcept(
        title = "Velocidad de Escape Planetaria",
        category = "Gravedad",
        formula = "v_e = √(2 · G · M / R)",
        variables = "v_e = velocidad de escape requerida (m/s)\nG = constante de gravitación universal\nM = masa del planeta o cuerpo central (kg)\nR = radio del astro desde su centro (m)",
        relationship = "Velocidad teórica mínima para que un móvil libre se desvincule perpetuamente de la atracción planetaria. No depende del ángulo ni del peso del cohete.",
        utilityConditions = "Válido para planetas o satélites esféricos en vacío. Aumenta sustancialmente si el astromóvil atraviesa atmósferas reales densas por fricción térmica.",
        color = Color(0xFF3B82F6),
        variants = listOf(
            "M = v_e² · R / (2 · G)  (Masa mínima del astro central)",
            "R = 2 · G · M / v_e²  (Radio límite del astro central)",
            "v_orb = √(G · M / R)  (Velocidad orbital circular)"
        )
    ),
    PhysicsConcept(
        title = "Ley de Coulomb Electroestática",
        category = "Electricidad",
        formula = "F_e = K · |q₁ · q₂| / r²",
        variables = "F_e = fuerza electroestática atractiva o repulsiva (N)\nK = constante eléctrica de vacío (9×10⁹ N·m²/C²)\nq₁, q₂ = magnitudes de las cargas (C)\nr = distancia entre las cargas puntuales (m)",
        relationship = "Simular una estructura geométrica igual a la gravedad, pero con una intensidad colosal. Cargas de igual signo se repelen y de signos opuestos se atraen.",
        utilityConditions = "Apto para cargas puntuales estacionarias en el vacío (electrostática). Requiere modificaciones complejas si las cargas efectúan movimientos veloces.",
        color = Color(0xFF8B5CF6),
        variants = listOf(
            "r = √(K · |q₁ · q₂| / F_e)  (Distancia eléctrica requerida)",
            "|q₁ · q₂| = F_e · r² / K  (Producto neto de cargas)",
            "E = K · q / r²  (Intensidad de campo eléctrico)"
        )
    ),
    PhysicsConcept(
        title = "Ley de Ohm para Circuitos",
        category = "Electricidad",
        formula = "V = I · R",
        variables = "V = diferencia de potencial (Voltios)\nI = intensidad de corriente (Amperios)\nR = resistencia eléctrica (Ohmios, Ω)",
        relationship = "El flujo eléctrico que recorre un conductor es linealmente proporcional a la fuerza impulsora de tensión externa y se frena con la resistencia física interna.",
        utilityConditions = "Apto para materiales conductores homogéneos (óhmicos) y temperaturas estables. No rige diodos, transistores semiconductores ni descarga en gases.",
        color = Color(0xFF8B5CF6),
        variants = listOf(
            "I = V / R  (Intensidad de corriente)",
            "R = V / I  (Resistencia equivalente)",
            "P = V · I  (Potencia eléctrica disipada)",
            "P = I² · R  (Efecto Joule calórico)"
        )
    ),
    PhysicsConcept(
        title = "Presión Hidrostática",
        category = "Fluidos",
        formula = "P = ρ · g · h",
        variables = "P = presión hidrostática (Pa, Pascales)\nρ = densidad del fluido (kg/m³)\ng = gravedad aproximada (9.8 m/s²)\nh = profundidad o altura del fluido (m)",
        relationship = "La presión en un de líquido estático aumenta de forma perfectamente lineal con la profundidad y con la densidad del fluido. No depende de la forma ni del ancho del recipiente.",
        utilityConditions = "Válido para fluidos incompresibles en reposo estático. Para gases a grandes alturas, la densidad varía y se debe usar otra relación de barometría.",
        color = Color(0xFF06B6D4),
        variants = listOf(
            "h = P / (ρ · g)  (Profundidad equivalente)",
            "ρ = P / (g · h)  (Densidad del líquido)",
            "P_total = P_atm + ρ · g · h  (Presión absoluta real)"
        )
    ),
    PhysicsConcept(
        title = "Principio de Arquímedes (Empuje)",
        category = "Fluidos",
        formula = "E = ρ · g · V_sub",
        variables = "E = empuje de flotación (N, Newtons)\nρ = densidad del fluido (kg/m³)\ng = gravedad (9.8 m/s²)\nV_sub = volumen sumergido del cuerpo (m³)",
        relationship = "Todo cuerpo sumergido en un fluido experimenta una fuerza de empuje vertical hacia arriba exactamente igual al peso del volumen del fluido desalojado por el objeto.",
        utilityConditions = "Válido para cuerpos parcial o totalmente sumergidos en fluidos estáticos bajo gravedad constante.",
        color = Color(0xFF06B6D4),
        variants = listOf(
            "V_sub = E / (ρ · g)  (Volumen sumergido útil)",
            "ρ = E / (g · V_sub)  (Densidad de la sustancia liquida)",
            "W_aparente = W_real - E  (Peso aparente sumergido)"
        )
    ),
    PhysicsConcept(
        title = "Ecuación de Gases Ideales",
        category = "Termodinámica",
        formula = "P · V = n · R · T",
        variables = "P = presión del gas (atm o Pa)\nV = volumen ocupado (L o m³)\nn = número de moles de gas\nR = constante universal de los gases (0.082 atm·L/mol·K o 8.314 J/mol·K)\nT = temperatura absoluta (K, Kelvin)",
        relationship = "Establece la relación directa de la temperatura sobre el choque y esparcimiento molecular. Presión y volumen son proporcionales al número de moles y temperatura.",
        utilityConditions = "Se asume que las fuerzas intermoleculares y el volumen propio de las moléculas son despreciables. Falla a presiones muy altas o temperaturas muy bajas.",
        color = Color(0xFFF97316),
        variants = listOf(
            "P = n · R · T / V  (Presión del gas ideal)",
            "V = n · R · T / P  (Volumen ocupado por el gas)",
            "n = (P · V) / (R · T)  (Cantidad de moles)",
            "T = (P · V) / (n · R)  (Temperatura absoluta)"
        )
    ),
    PhysicsConcept(
        title = "Calor Sensible (Calorimetría)",
        category = "Termodinámica",
        formula = "Q = m · c · ΔT",
        variables = "Q = energía calórica transferida (J o cal)\nm = masa de la sustancia (kg o g)\nc = calor específico de la sustancia (J/kg·K o cal/g·°C)\nΔT = variación de temperatura (T_f - T_i) (°C o K)",
        relationship = "El calor necesario para alterar la temperatura de un cuerpo es directamente proporcional a su masa y a la variación térmica. Sustancias con alto calor específico retienen más calor.",
        utilityConditions = "Aplica únicamente dentro de un mismo estado de la materia. Durante transiciones de fase (como ebullición o fusión) la temperatura se mantiene constante y no aplica esta ecuación.",
        color = Color(0xFFF97316),
        variants = listOf(
            "m = Q / (c · ΔT)  (Masa térmica equivalente)",
            "c = Q / (m · ΔT)  (Calor específico de la muestra)",
            "ΔT = Q / (m · c)  (Cambio absoluto de temperatura)",
            "Q_fase = m · L  (Calor latente de cambio de estado)"
        )
    ),
    PhysicsConcept(
        title = "Ley de Hooke (Fuerza Elástica)",
        category = "Dinámica",
        formula = "F_s = -k · x",
        variables = "F_s = fuerza de restitución elástica (N)\nk = constante elástica del resorte (N/m)\nx = elongación o compresión del resorte desde su posición relajada (m)",
        relationship = "La fuerza generada por un componente elástico es directamente proporcional a su estiramiento o compresión, y actúa siempre en dirección opuesta intentando restaurar la posición neutra.",
        utilityConditions = "Rige estrictamente dentro de la región o límite proporcional elástico del material. Si el objeto se deforma plásticamente, la ecuación deja de ser válida.",
        color = Color(0xFFF59E0B),
        variants = listOf(
            "x = -F_s / k  (Elongación o estiramiento total)",
            "k = -F_s / x  (Constante elástica de restitución)",
            "E_pe = ½ · k · x²  (Energía potencial acumulada)"
        )
    ),
    PhysicsConcept(
        title = "Velocidad de Propagación de Onda",
        category = "Ondas",
        formula = "v = λ · f",
        variables = "v = velocidad de fase de la onda (m/s)\nλ = longitud de onda (m)\nf = frecuencia de oscilación (Hz, Hertz)",
        relationship = "La velocidad depende de las características físicas del medio. Para una onda periódica continua, la frecuencia y la longitud de onda son mutuamente inversas si la velocidad se mantiene fija.",
        utilityConditions = "Apto para ondas continuas periódicas transmitiéndose por medios idelaes lineales y homogéneos libres de dispersión.",
        color = Color(0xFFEC4899),
        variants = listOf(
            "λ = v / f  (Longitud de onda en el medio)",
            "f = v / λ  (Frecuencia de oscilación natural)",
            "f = 1 / T  (Relación inversa con el período T)"
        )
    ),
    PhysicsConcept(
        title = "Equivalencia Masa-Energía de Einstein",
        category = "Física Moderna",
        formula = "E = m · c²",
        variables = "E = energía equivalente total en reposo (J, Joules)\nm = masa inercial propia en reposo (kg)\nc = velocidad de la luz en el vacío (aprox. 3×10⁸ m/s)",
        relationship = "La masa inercial y la energía térmica o nuclear son facetas equivalentes. Una masa diminuta destruida libera cantidades astronómicas de energía pura producto del enorme factor multiplicador de la velocidad de la luz.",
        utilityConditions = "Válido para partículas o cuerpos en reposo relativo. Para cuerpos moviéndose a alta velocidad, se debe complementar con el término de momento lineal relativista.",
        color = Color(0xFF6366F1),
        variants = listOf(
            "m = E / c²  (Masa propia equivalente liberada)",
            "E_total = γ · m · c²  (Energía total relativista)",
            "p = γ · m · v  (Momento lineal relativista de alta velocidad)"
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConceptsScreen(viewModel: PhysicsViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todos") }
    val categories = listOf("Todos", "Cinemática", "Dinámica", "Energía", "Gravedad", "Electricidad", "Fluidos", "Termodinámica", "Ondas", "Física Moderna")
    val focusManager = LocalFocusManager.current

    // Filter concepts based on search query and category
    val filteredConcepts = remember(searchQuery, selectedCategory) {
        conceptsList.filter { concept ->
            val matchesCategory = selectedCategory == "Todos" || concept.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() || 
                    concept.title.contains(searchQuery, ignoreCase = true) ||
                    concept.formula.contains(searchQuery, ignoreCase = true) ||
                    concept.relationship.contains(searchQuery, ignoreCase = true) ||
                    concept.utilityConditions.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 8.dp)
            ) {
                Text(
                    text = "Biblioteca de Fórmulas y Conceptos 📚",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("concepts_screen_title")
                )
                Text(
                    text = "Explora las ecuaciones clave del universo, sus relaciones físicas fundamentales y condiciones de aplicación real.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("concepts_search_field"),
                    placeholder = { Text("Buscar concepto o fórmula...", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Category Tabs
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { category ->
                        val isSelected = selectedCategory == category
                        val categoryColor = remember(category) {
                            when (category) {
                                "Cinemática" -> Color(0xFF10B981)
                                "Dinámica" -> Color(0xFFF59E0B)
                                "Energía" -> Color(0xFFEF4444)
                                "Gravedad" -> Color(0xFF3B82F6)
                                "Electricidad" -> Color(0xFF8B5CF6)
                                "Fluidos" -> Color(0xFF06B6D4)
                                "Termodinámica" -> Color(0xFFF97316)
                                "Ondas" -> Color(0xFFEC4899)
                                "Física Moderna" -> Color(0xFF6366F1)
                                else -> Color.Gray
                            }
                        }

                        val chipBgColor = if (isSelected) {
                            if (category == "Todos") MaterialTheme.colorScheme.primaryContainer else categoryColor.copy(alpha = 0.15f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        }

                        val chipTextColor = if (isSelected) {
                            if (category == "Todos") MaterialTheme.colorScheme.onPrimaryContainer else categoryColor
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        val strokeModifier = if (isSelected && category != "Todos") {
                            Modifier.border(2.dp, categoryColor, RoundedCornerShape(20.dp))
                        } else Modifier

                        Box(
                            modifier = Modifier
                                .then(strokeModifier)
                                .clip(RoundedCornerShape(20.dp))
                                .background(chipBgColor)
                                .clickable { selectedCategory = category }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("category_chip_$category"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (category != "Todos") {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(categoryColor)
                                    )
                                }
                                Text(
                                    text = category,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = chipTextColor
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (filteredConcepts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "No se encontraron conceptos",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "No se encontraron fórmulas",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Intenta buscar una combinación de palabras diferente o cambia de categoría.",
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredConcepts) { concept ->
                    ConceptFormulaCard(concept = concept)
                }
            }
        }
    }
}

@Composable
fun ConceptFormulaCard(concept: PhysicsConcept) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isExpanded) 2.dp else 1.dp,
                color = if (isExpanded) concept.color else concept.color.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { isExpanded = !isExpanded }
            .testTag("concept_card_${concept.title.replace(" ", "_")}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Category Badge & Title & Expand/Collapse Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(concept.color.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = concept.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = concept.color
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Colapsar" else "Expandir",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Concept Title
            Text(
                text = concept.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            // The Formula visual chalkboard box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF1E293B), // slate-800
                                Color(0xFF0F172A)  // slate-900
                            )
                        )
                    )
                    .padding(vertical = 16.dp, horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatPhysicsFormulas("`" + concept.formula + "`", concept.color),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = concept.color,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tap prompt
            if (!isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Toca para ver explicación y casos de uso",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Expanded detail section
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(animationSpec = spring()),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )

                    // Variable declarations
                    Text(
                        text = "Donde:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    Text(
                        text = formatPhysicsFormulas(concept.variables),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    // Relationship explanation (Relación física)
                    Text(
                        text = "Relación Física:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = concept.color
                    )
                    Text(
                        text = formatPhysicsFormulas(concept.relationship),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    // Variants / Derived Formulas section
                    if (concept.variants.isNotEmpty()) {
                        Text(
                            text = "Variantes e Incógnitas Despejadas:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = concept.color
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            concept.variants.forEach { variant ->
                                val parts = variant.split("  ")
                                val formulaPart = parts.getOrNull(0) ?: ""
                                val labelPart = parts.getOrNull(1) ?: ""
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = 0.5.dp,
                                        color = concept.color.copy(alpha = 0.15f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = formatPhysicsFormulas("`" + formulaPart + "`", concept.color),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = concept.color
                                        )
                                        if (labelPart.isNotEmpty()) {
                                            Text(
                                                text = labelPart,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Medium,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.padding(start = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Utility conditions (Condiciones útiles / cuándo falla)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(concept.color.copy(alpha = 0.05f))
                            .border(1.dp, concept.color.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Uso",
                                tint = concept.color,
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Condiciones y límites de utilidad:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = concept.color
                                )
                                Text(
                                    text = concept.utilityConditions,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
