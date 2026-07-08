package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.GeneratedQuiz
import com.example.data.local.*
import com.example.data.repository.PhysicsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream

enum class Screen {
    Chat,       // Asistente IA
    Simulator,  // Simulaciones de Física
    Quizzes,    // Lecciones y Quizzes
    Concepts,   // Fórmulas y Conceptos
    Settings    // Personalización y Apuntes
}

enum class SimType {
    FreeFall,     // Caída libre
    FrictionBlock, // Leyes de Newton & Fricción
    Waves         // Movimiento Ondulatorio
}

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val everydayExample: String
)

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PhysicsDatabase.getDatabase(application)
    val securePrefs = SecurePreferencesManager(application)
    private val repository = PhysicsRepository(database.physicsDao(), securePrefs)

    // UI state variables
    var currentScreen by mutableStateOf(Screen.Chat)
    var currentSim by mutableStateOf(SimType.FreeFall)
    var hasSkippedAuth by mutableStateOf(false)

    // DB flows
    val settingsState: StateFlow<UserSettingsEntity?> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettingsEntity())

    val friendsState: StateFlow<List<FriendEntity>> = repository.allFriendsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val registeredUsersState: StateFlow<List<RegisteredUserEntity>> = repository.allRegisteredUsersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val duelsState: StateFlow<List<ChallengeDuelEntity>> = repository.allDuelsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Physics Duel Active Game states ---
    var isDuelActive by mutableStateOf(false)
    var activeDuelFriend by mutableStateOf<FriendEntity?>(null)
    var activeDuelTopic by mutableStateOf("")
    var activeDuelQuestions by mutableStateOf<List<DuelQuestion>>(emptyList())
    var currentDuelIndex by mutableStateOf(0)
    var yourDuelCorrectAnswers by mutableStateOf(0)
    var yourDuelTotalTime by mutableStateOf(0)
    var duelQuestionTimer by mutableStateOf(0)
    var showDuelSummaryDialog by mutableStateOf(false)
    var lastCompletedDuelDetails by mutableStateOf<ChallengeDuelEntity?>(null)

    val conversationsState: StateFlow<List<ConversationEntity>> = repository.conversationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeConversationId = MutableStateFlow("")
    var activeConversationId by mutableStateOf("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val chatMessagesState: StateFlow<List<ChatMessageEntity>> = _activeConversationId
        .flatMapLatest { id ->
            if (id.isBlank()) {
                flowOf(emptyList())
            } else {
                repository.getMessagesForConversation(id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizProgressState: StateFlow<List<QuizProgressEntity>> = repository.allQuizProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Chat state variables ---
    var chatInputText by mutableStateOf("")
    var isChatLoading by mutableStateOf(false)
    var isDiagramModeActive by mutableStateOf(false)
    var isDclModeActive by mutableStateOf(false)

    // Chat image attachment states
    var attachedImageBitmap by mutableStateOf<Bitmap?>(null)
    var attachedImageBase64 by mutableStateOf<String?>(null)
    var attachedImageMimeType by mutableStateOf<String?>(null)

    // Chat document/file attachment states
    var attachedFileName by mutableStateOf("")
    var attachedFileSize by mutableStateOf("")
    var attachedFileContentText by mutableStateOf("")
    var isReadingAttachedFile by mutableStateOf(false)

    // Document Upload process states
    var uploadStatusMessage by mutableStateOf<String?>(null)
    var isUploadingDoc by mutableStateOf(false)

    // --- Settings input states ---
    var studyLevelInput by mutableStateOf("Básico")
    var studyPaceInput by mutableStateOf("Normal")
    var customNotesInput by mutableStateOf("")

    // Initialize inputs from loaded settings
    init {
        viewModelScope.launch {
            settingsState.collect { settings ->
                settings?.let {
                    studyLevelInput = it.studyLevel
                    studyPaceInput = it.studyPace
                    customNotesInput = it.customNotes
                }
            }
        }

        // Populate default registered users if DB has none, and set up default friends
        viewModelScope.launch {
            try {
                val currentRegistered = repository.getAllRegisteredUsersDirect()
                if (currentRegistered.isEmpty()) {
                    repository.insertRegisteredUser(
                        RegisteredUserEntity(
                            username = "einstein_jr",
                            name = "Albert Einstein",
                            avatarId = "einstein",
                            avatarColor = "#3D5A80",
                            xp = 1250,
                            schoolLevel = "Avanzado"
                        )
                    )
                    repository.insertRegisteredUser(
                        RegisteredUserEntity(
                            username = "curie_expert",
                            name = "Marie Curie",
                            avatarId = "curie",
                            avatarColor = "#E07A5F",
                            xp = 1420,
                            schoolLevel = "Avanzado"
                        )
                    )
                    repository.insertRegisteredUser(
                        RegisteredUserEntity(
                            username = "newton_gravity",
                            name = "Isaac Newton",
                            avatarId = "newton",
                            avatarColor = "#E9C46A",
                            xp = 1100,
                            schoolLevel = "Avanzado"
                        )
                    )
                    repository.insertRegisteredUser(
                        RegisteredUserEntity(
                            username = "andres_fisica",
                            name = "Andrés Robles",
                            avatarId = "newton",
                            avatarColor = "#457B9D",
                            xp = 850,
                            schoolLevel = "Intermedio"
                        )
                    )
                    repository.insertRegisteredUser(
                        RegisteredUserEntity(
                            username = "camila_quarks",
                            name = "Camila Paredes",
                            avatarId = "curie",
                            avatarColor = "#2A9D8F",
                            xp = 1420,
                            schoolLevel = "Intermedio"
                        )
                    )
                    repository.insertRegisteredUser(
                        RegisteredUserEntity(
                            username = "mateo_optica",
                            name = "Mateo Delgado",
                            avatarId = "tesla",
                            avatarColor = "#8338EC",
                            xp = 620,
                            schoolLevel = "Básico"
                        )
                    )
                    repository.insertRegisteredUser(
                        RegisteredUserEntity(
                            username = "sofia_termo",
                            name = "Sofía Vargas",
                            avatarId = "einstein",
                            avatarColor = "#E07A5F",
                            xp = 980,
                            schoolLevel = "Avanzado"
                        )
                    )
                    repository.insertRegisteredUser(
                        RegisteredUserEntity(
                            username = "diego_relativity",
                            name = "Diego Ortega",
                            avatarId = "hawking",
                            avatarColor = "#E9C46A",
                            xp = 1450,
                            schoolLevel = "Avanzado"
                        )
                    )
                    repository.insertRegisteredUser(
                        RegisteredUserEntity(
                            username = "elena_galileo",
                            name = "Elena Mendoza",
                            avatarId = "galileo",
                            avatarColor = "#E76F51",
                            xp = 710,
                            schoolLevel = "Intermedio"
                        )
                    )
                }

                val currentFriends = repository.allFriendsFlow.first()
                if (currentFriends.isEmpty()) {
                    repository.insertFriend(
                        FriendEntity(
                            name = "Albert Einstein",
                            username = "@einstein_jr",
                            avatarId = "einstein",
                            avatarColor = "#3D5A80",
                            xp = 1250
                        )
                    )
                    repository.insertFriend(
                        FriendEntity(
                            name = "Marie Curie",
                            username = "@curie_expert",
                            avatarId = "curie",
                            avatarColor = "#E07A5F",
                            xp = 1420
                        )
                    )
                    repository.insertFriend(
                        FriendEntity(
                            name = "Isaac Newton",
                            username = "@newton_gravity",
                            avatarId = "newton",
                            avatarColor = "#E9C46A",
                            xp = 1100
                        )
                    )
                }
            } catch (e: Exception) {
                // Avoid breaking if database is empty on compile
            }
        }

        // Ensure we always have at least one active conversation in history
        viewModelScope.launch {
            val dbConversations = database.physicsDao().getConversationsDirect()
            val defaultId = "default_chat"
            if (dbConversations.isEmpty()) {
                repository.insertConversation(
                    ConversationEntity(
                        id = defaultId,
                        title = "Charla de Física ✨"
                    )
                )
                // Insert introductory onboarding message ONLY if not already present
                val existingMessages = database.physicsDao().getMessagesForConversationDirect(defaultId)
                if (existingMessages.isEmpty()) {
                    repository.insertMessage(
                        ChatMessageEntity(
                            conversationId = defaultId,
                            role = "model",
                            content = "¡Hola! Soy **Fisiquín**, tu tutor experto en física elemental. Estoy aquí para explicarte todos los secretos del universo físico con ejemplos que ves diariamente en casa o el colegio. ¿De qué tema de física (movimiento, fuerzas, energía, luz, circuitos...) te gustaría aprender de manera divertida hoy? 😊"
                        )
                    )
                }
                if (activeConversationId.isBlank()) {
                    activeConversationId = defaultId
                    _activeConversationId.value = defaultId
                }
            } else {
                if (activeConversationId.isBlank()) {
                    val firstId = dbConversations.first().id
                    activeConversationId = firstId
                    _activeConversationId.value = firstId
                }
            }

            // Sync conversation flows reactively without re-inserting default entries
            conversationsState.collect { list ->
                if (list.isNotEmpty()) {
                    if (activeConversationId.isBlank() || list.none { it.id == activeConversationId }) {
                        val firstId = list.first().id
                        activeConversationId = firstId
                        _activeConversationId.value = firstId
                    }
                }
            }
        }
    }

    // --- Simulation States ---
    // Universal simulation state
    var isSimRunning by mutableStateOf(false)
    private var simJob: Job? = null

    // 1. Caída Libre (Free Fall) parameters & state
    var ffHeight by mutableStateOf(50f)       // de 10 a 100 metros
    var ffGravity by mutableStateOf(9.81f)      // Tierra (9.81), Luna (1.6), Júpiter (24.8)
    var ffMass by mutableStateOf(2f)           // Masa de 1kg a 20kg (para demostrar que la masa no altera la velocidad de caída libre)
    var ffDragCoefficient by mutableStateOf(0.0f) // Resistencia del aire (0.0 sin fricción, a 0.5 aire denso)
    var ffObjectType by mutableStateOf("Esfera")  // "Esfera", "Balón", "Pluma", "Manzana", "OVNI"
    var ffEnvironmentName by mutableStateOf("Tierra") // "Tierra", "Luna", "Marte", "Júpiter"
    
    // Changing outputs for Free Fall Animation
    var ffElapsedTime by mutableStateOf(0f)
    var ffCurrentHeight by mutableStateOf(50f)
    var ffCurrentVelocity by mutableStateOf(0f)
    var ffKineticEnergy by mutableStateOf(0f)
    var ffPotentialEnergy by mutableStateOf(0f)

    // 2. Fuerzas & Fricción parameters & state
    var fbForce by mutableStateOf(40f)         // Fuerza aplicada en Newtons (0 a 120)
    var fbMass by mutableStateOf(10f)          // Masa del bloque en kg (1 a 50)
    var fbFrictionCoefficient by mutableStateOf(0.25f) // Coeficiente de fricción (0.0 a 0.8)
    var fbMaterialPreset by mutableStateOf("Madera") // "Madera", "Hielo", "Asfalto", "Personalizado"
    var fbForceAngle by mutableStateOf(0f)       // Ángulo de la fuerza (-45 a 45 grados)
    var fbShowComponentVectors by mutableStateOf(true) // Mostrar vectores de componentes en el plano

    // Output values for Block Animation
    var fbPositionX by mutableStateOf(0f)      // Avance visual
    var fbElapsedTime by mutableStateOf(0f)
    var fbCurrentVelocity by mutableStateOf(0f)
    var fbFrictionForce by mutableStateOf(0f)
    var fbNetForce by mutableStateOf(0f)
    var fbAcceleration by mutableStateOf(0f)
    var fbFrictionLimitExceeded by mutableStateOf(false)

    // 3. Simulación de Ondas (Waves) parameters & state
    var waveFrequency by mutableStateOf(2f)   // Hz (0.5 a 5hz)
    var waveAmplitude by mutableStateOf(30f)   // px (10 a 60dp)
    var waveSpeed by mutableStateOf(150f)      // px/seg
    var waveTimeOffset by mutableStateOf(0f)   // Avanza continuamente con el simulador
    var waveType by mutableStateOf("Transversal") // "Transversal", "Longitudinal", "Pulso"
    var waveDamping by mutableStateOf(0.0f)       // 0.0 sin amortiguamiento, a 0.08 alta atenuación
    var waveVisualTheme by mutableStateOf("Neón Celeste") // "Neón Celeste", "Fuego Rojo", "Verde Radiactivo", "Morado Eléctrico"

    // --- Quiz States ---
    var quizTopicSelected by mutableStateOf<String?>(null)
    var currentQuizQuestions = listOf<QuizQuestion>()
    var currentQuestionIndex by mutableStateOf(0)
    var selectedOptionIndex by mutableStateOf(-1)
    var isAnswerConfirmed by mutableStateOf(false)
    var quizScore by mutableStateOf(0)
    var quizCompleted by mutableStateOf(false)

    // Dynamic AI Quiz generated via Gemini state
    var isGeneratingAiQuiz by mutableStateOf(false)
    var aiGeneratedQuiz by mutableStateOf<GeneratedQuiz?>(null)
    var aiQuizAnswerSelectedOption by mutableStateOf(-1)
    var aiQuizAnswerConfirmed by mutableStateOf(false)

    // Interactive Free-text exercises
    var isGeneratingExercise by mutableStateOf(false)
    var generatedExercise by mutableStateOf<com.example.data.api.GeneratedPhysicsExercise?>(null)
    var userExerciseResponse by mutableStateOf("")
    var isEvaluatingResponse by mutableStateOf(false)
    var evaluationFeedback by mutableStateOf<String?>(null)
    var activeExerciseTopic by mutableStateOf("Fuerza y Movimiento")

    // Senda Desafios dynamic state properties
    var activeChallengeNodeId by mutableStateOf<String?>(null)
    var activeChallengeLevelNumber by mutableStateOf(1)
    var currentChallengeExercise by mutableStateOf<com.example.data.api.GeneratedChallengeExercise?>(null)
    var isGeneratingChallengeExercise by mutableStateOf(false)
    var lastFailedConcepts by mutableStateOf<String?>(null)
    var selectedChallengeOptionIndex by mutableStateOf(-1)
    var isChallengeAnswerConfirmed by mutableStateOf(false)
    var isCorrectChallengeAnswer by mutableStateOf(false)
    var currentPortalCorrectAnswers by mutableStateOf(0)
    var showStreakCelebration by mutableStateOf(false)
    var celebrationStreakCount by mutableStateOf(0)

    // Static pre-built quizzes matching M3 levels
    val builtInQuizzes = mapOf(
        "cinematica" to listOf(
            QuizQuestion(
                question = "¿Cuál de estas afirmaciones describe mejor el concept de 'Aceleración'?",
                options = listOf(
                    "Es la distancia total recorrida dividida entre el tiempo transcurrido.",
                    "Es el cambio en la velocidad de un objeto por unidad de tiempo.",
                    "Es la fuerza invisible que jala todos los objetos hacia el centro de la Tierra.",
                    "Es la cantidad de materia de un cuerpo medida en kilogramos."
                ),
                correctIndex = 1,
                explanation = "La aceleración mide qué tan rápido cambia la velocidad de un objeto (sea aumentando, disminuyendo o cambiando de dirección).",
                everydayExample = "Al pisar el acelerador de un auto en un semáforo verde, sientes cómo tu velocidad aumenta de 0 a 60 km/h: eso es aceleración."
            ),
            QuizQuestion(
                question = "Si dejas caer simultáneamente un martillo y una pluma en el vacío total (sin aire), ¿cuál tocará el suelo primero?",
                options = listOf(
                    "El martillo, debido a que tiene muchísima más masa y peso.",
                    "La pluma, porque la gravedad la beneficia por su ligereza.",
                    "Ambos tocarán el suelo exactamente al mismo tiempo.",
                    "Ninguno caerá ya que no hay aire en el vacío."
                ),
                correctIndex = 2,
                explanation = "En el vacío no hay resistencia del aire. Como demostró Galileo Galilei y más tarde los astronautas en la Luna, la aceleración de gravedad actúa igual sobre toda la materia libre, sin importar su masa.",
                everydayExample = "En la Tierra, el aire frena las plumas al flotar. Pero si arrugas un papel haciéndolo bola apretada para quitar resistencia al viento, caerá casi a la par de una moneda."
            ),
            QuizQuestion(
                question = "Un ciclista viaja con una velocidad uniforme de 5 m/s durante 10 segundos continuos. ¿Qué distancia total habrá recorrido?",
                options = listOf(
                    "50 metros",
                    "15 metros",
                    "2 metros",
                    "0.5 metros"
                ),
                correctIndex = 0,
                explanation = "En el Movimiento Rectilíneo Uniforme (sin acelerar), la distancia es multiplicar velocidad por tiempo (d = v * t). Entonces: d = 5 m/s * 10 s = 50 metros.",
                everydayExample = "Si caminas dando dos pasos de 1 metro cada segundo estables (2 m/s), en un lapso de 10 segundos habrás avanzado 20 metros."
            )
        ),
        "dinamica" to listOf(
            QuizQuestion(
                question = "Según la Primera Ley de Newton (Inercia), si un bloque viaja a velocidad constante por el espacio exterior sin ninguna fuerza externa interactuando con él, el bloque...",
                options = listOf(
                    "Poco a poco perderá velocidad hasta detenerse.",
                    "Continuará moviéndose indefinidamente en línea recta a la misma velocidad.",
                    "Girará en círculos de forma automática.",
                    "Se desintegrará debido a la falta de atmósfera."
                ),
                correctIndex = 1,
                explanation = "La ley de Inercia estipula que un cuerpo persistirá en reposo o con movimiento rectilíneo uniforme a menos que otra fuerza (como la gravedad o la fricción) lo obligue a cambiar su estado.",
                everydayExample = "En el hielo resbaladizo, si empujas un disco de hockey, avanza un trayecto muy largo antes de detenerse porque hay poquísima fricción que actúe sobre él."
            ),
            QuizQuestion(
                question = "¿Qué sucede con la aceleración de un objeto si duplicamos la fuerza aplicada sobre él, manteniendo su masa intacta?",
                options = listOf(
                    "La aceleración se reduce a la mitad.",
                    "La aceleración permanece exactamente igual.",
                    "La aceleración se cuadruplica.",
                    "La aceleración se duplica."
                ),
                correctIndex = 3,
                explanation = "La Segunda Ley de Newton nos dice que Fuerza = Masa * Aceleración (F = m*a). Al duplicar la fuerza neta aplicada, la aceleración aumenta proporcionalmente al doble.",
                everydayExample = "Si empujas un carrito de supermercado vacío con fuerza suave, acelera lento. Si lo empujas con el doble de fuerza, verás que saldrá disparado el doble de rápido."
            ),
            QuizQuestion(
                question = "Cuando empujas una pared con tus manos ejerciendo una fuerza de 50 Newtons, ¿cuánta fuerza ejerce la pared de vuelta sobre ti?",
                options = listOf(
                    "0 Newtons, porque las paredes son objetos inertes y no pueden empujar.",
                    "Exactamente 50 Newtons de fuerza en dirección opuesta.",
                    "25 Newtons solamente, debido a la compresión del ladrillo.",
                    "100 Newtons, devolviendo el doble de fuerza."
                ),
                correctIndex = 1,
                explanation = "La Tercera Ley de Newton (Acción y Reacción) postula que para cada acción se produce una reacción igual en magnitud pero en dirección opuesta.",
                everydayExample = "Al saltar de una lancha al muelle, empujas la lancha con tus pies hacia atrás (Acción) y de vuelta la lancha te empuja adelante haciéndote avanzar hacia el muelle (Reacción)."
            )
        ),
        "energia" to listOf(
            QuizQuestion(
                question = "¿Cómo se denomina la energía asociada con la altura y posición de un cuerpo bajo el efecto de la gravedad?",
                options = listOf(
                    "Energía Cinética",
                    "Energía Potencial Gravitatoria",
                    "Energía Térmica",
                    "Energía Lumínica"
                ),
                correctIndex = 1,
                explanation = "La Energía Potencial Gravitatoria depende de la posición (altura) de un objeto (Ep = m*g*h). Al caer, esta energía acumulada se transforma al 100% en Energía Cinética (movimiento).",
                everydayExample = "Un vagón de montaña rusa en lo más alto de la subida tiene el nivel máximo de energía potencial. Al bajar la bajada empinada, esa altura acumulada se convierte en vertiginosa velocidad."
            ),
            QuizQuestion(
                question = "La ley de 'Conservación de la Energía' afirma categóricamente que en el universo la energía...",
                options = listOf(
                    "Se desgasta con el tiempo hasta desaparecer del todo.",
                    "Se puede crear de la nada mediante inventos magnéticos.",
                    "No se crea ni se destruye, únicamente se transforma de una forma a otra.",
                    "Está limitada únicamente al sentido del calor doméstico."
                ),
                correctIndex = 2,
                explanation = "La conservación de la energía sostiene que la suma total de energía de un sistema aislado permanece siempre constante. El total de energía cinética + potencial más calor antes de un proceso es idéntico al de después.",
                everydayExample = "La energía eléctrica del enchufe no desaparece en tu licuadora, se transforma en cinética (el motor girando las aspas), calor (calentamiento del motor) y energía acústica (ruido)."
            )
        ),
        "desafio_1_cinematica" to listOf(
            QuizQuestion(
                question = "Si dejas caer dos esferas de igual forma pero una tiene el triple de masa que la otra en el aire libre (con viento), ¿cuál toca el suelo primero?",
                options = listOf(
                    "Ambas exactamente al mismo tiempo.",
                    "La más pesada caerá ligeramente antes porque vence mejor la fricción del aire.",
                    "La más ligera descenderá flotando más rápido.",
                    "Las fuerzas gravitacionales repelen el objeto pesado."
                ),
                correctIndex = 1,
                explanation = "Aunque en el vacío ideal caen al mismo tiempo, en el aire real de la Tierra, el objeto con mayor densidad o masa vence mejor la resistencia o fricción del aire, logrando descender con menor resistencia aerodinámica relativa.",
                everydayExample = "Si dejas caer una hoja de papel extendida y una moneda, el aire frena mucho la hoja. Si arrugas el papel formando una bola compacta, ambos caen casi sincronizados."
            ),
            QuizQuestion(
                question = "Un auto de juguete avanza a velocidad constante de 3 m/s. ¿Cuál es su aceleración en ese de trayecto?",
                options = listOf(
                    "3 m/s²",
                    "9 m/s²",
                    "0 m/s², porque su velocidad no está cambiando.",
                    "-3 m/s²"
                ),
                correctIndex = 2,
                explanation = "La aceleración es la tasa de cambio de la velocidad. Si la velocidad es perfectamente constante (Uniforme), no hay variación, por ende la aceleración es exactamente cero.",
                everydayExample = "Cuando viajas en carretera recta a 100 km/h estables con el control de crucero encendido, tu cuerpo no se siente empujado contra el asiento: tu aceleración es cero."
            ),
            QuizQuestion(
                question = "¿Cuál es el valor aproximado de la gravedad de la Tierra (g) que usamos para calcular la caída libre de los cuerpos?",
                options = listOf(
                    "1.62 m/s²",
                    "9.81 m/s²",
                    "24.79 m/s²",
                    "300,000 km/s"
                ),
                correctIndex = 1,
                explanation = "La gravedad de la Tierra es de 9.81 m/s² de aceleración promedio. Por cada segundo que un objeto cae libremente, su velocidad aumenta unos 9.81 metros por segundo.",
                everydayExample = "Si dejas caer una piedra desde un puente alto, tras 1 segundo viaja a 9.81 m/s, tras 2 segundos viaja a 19.62 m/s, y así sucesivamente."
            )
        ),
        "desafio_2_dinamica" to listOf(
            QuizQuestion(
                question = "¿Qué ley de Newton explica por qué salimos despedidos hacia adelante al frenar bruscamente en un auto?",
                options = listOf(
                    "La Primera Ley (Inercia).",
                    "La Segunda Ley (F = m*a).",
                    "La Tercera Ley (Acción/Reacción).",
                    "La Ley de Gravitación Universal."
                ),
                correctIndex = 0,
                explanation = "La ley de Inercia de Newton dictamina que nuestro cuerpo viaja a la misma velocidad que el auto y tiende a conservar ese movimiento rectilíneo hacia adelante cuando el vehículo se detiene súbitamente.",
                everydayExample = "Al sacudir un mantel con un movimiento rápido, los platos en reposo se quedan casi en su sitio gracias a la inercia."
            ),
            QuizQuestion(
                question = "Si empujas hacia atrás el agua con tus pies o brazos en una alberca para nadar hacia adelante, ¿cuál de las leyes describe la fuerza que el agua hace contra ti?",
                options = listOf(
                    "Primera ley (Fricción estática).",
                    "Segunda ley (Disipación masiva).",
                    "Tercera ley de Newton (Acción y Reacción).",
                    "La ley térmica de Joule."
                ),
                correctIndex = 2,
                explanation = "La ley de Acción y Reacción demuestra que si aplicas una fuerza sobre el agua hacia atrás (Acción), el agua responde instantáneamente con una fuerza idéntica y opuesta que te propulsa adelante (Reacción).",
                everydayExample = "El despegue de los cohetes espaciales funciona igual: expulsan gas caliente hacia abajo con gran fuerza y la reacción empuja el cohete con fuerza idéntica hacia el cielo."
            ),
            QuizQuestion(
                question = "Si aplicamos una fuerza neta constante sobre un carrito, ¿qué pasará si colocamos el doble de carga (duplicar la masa) manteniendo la fuerza igual?",
                options = listOf(
                    "La aceleración se duplica.",
                    "La aceleración se reduce a la mitad.",
                    "El carrito viaja instantáneamente a la velocidad de la luz.",
                    "La resistencia de rozamiento desaparece por completo."
                ),
                correctIndex = 1,
                explanation = "De acuerdo con la Segunda Ley de Newton, la aceleración es inversamente proporcional a la masa (a = F/m). Al haber el doble de masa opuesta a la misma fuerza, la aceleración se reduce justo a la mitad.",
                everydayExample = "Empujar un coche de bebé cargado de bolsas pesadas requiere mucho más esfuerzo para acelerar que cuando está vacío."
            )
        ),
        "desafio_3_energia" to listOf(
            QuizQuestion(
                question = "Un clavadista de 60 kg parado en la cima de un trampolín de 10 metros posee principalmente...",
                options = listOf(
                    "Energía cinética debida a su alto movimiento de caída.",
                    "Energía potencial gravitatoria por su posición elevada.",
                    "Energía calorífica neta por fricción con el piso.",
                    "Energía magnética estática por alineación de polos."
                ),
                correctIndex = 1,
                explanation = "La altura del clavadista le concede una acumulación de energía gravitatoria latente (potencial) proporcional a su masa, gravedad y la altura respecto al agua (m*g*h).",
                everydayExample = "Un muelle comprimido o un arco estirado antes de soltar la flecha conservan energía potencial elástica, lista para transformarse."
            ),
            QuizQuestion(
                question = "¿Qué ocurre con la energía mecánica combinada (Cinética + Potencial) de un péndulo u objeto ideal si despreciamos el roce con el aire?",
                options = listOf(
                    "Se reduce continuamente hasta ser cero en todos los extremos.",
                    "Permanece perfectamente constante durante todo el vaivén.",
                    "Varía de manera caótica según el material del hilo del péndulo.",
                    "Crece infinitamente rompiendo las barreras energéticas locales."
                ),
                correctIndex = 1,
                explanation = "La energía mecánica de un sistema ideal sin fricción se conserva constante. En los extremos altos todo es energía potencial; al pasar por el centro bajo, toda esa energía potencial es ahora cinética.",
                everydayExample = "En una rampa de patinaje de monopatín (halfpipe), el patinador baja y sube transformando velocidad en altura y viceversa de manera rítmica."
            ),
            QuizQuestion(
                question = "Si un automóvil duplica su velocidad, ¿cuántas veces aumenta su energía cinética de movimiento (Ec = 0.5 * m * v²)?",
                options = listOf(
                    "Se duplica (aumenta 2 veces).",
                    "Permanece constante.",
                    "Se cuadruplica (aumenta 4 veces) debido a la velocidad al cuadrado.",
                    "Se triplica justamente."
                ),
                correctIndex = 2,
                explanation = "La fórmula de energía cinética incluye la velocidad elevada al cuadrado (v²). Al duplicar la velocidad (v -> 2v), el cuadrado aumenta por un factor de 4 (2² = 4).",
                everydayExample = "Esto explica científicamente por qué la distancia de frenado de un coche en carretera a 100 km/h es unas 4 veces mayor que a 50 km/h: ¡tienes 4 veces más energía cinética que disipar!"
            )
        ),
        "desafio_4_gravedad" to listOf(
            QuizQuestion(
                question = "¿Por qué la Luna no cae en colisión directa sobre la Tierra a pesar de la atracción gravitatoria masiva?",
                options = listOf(
                    "Porque no hay gravedad en el espacio interestelar.",
                    "La Luna está hecha de helio ligero y flota.",
                    "Porque viaja con velocidad lateral (tangencial) alta que balancea la caída creando una trayectoria orbital circular.",
                    "Por la fuerza de repulsión de las mareas."
                ),
                correctIndex = 2,
                explanation = "La Luna está cayendo constantemente bajo la gravedad de la Tierra, pero como viaja muy rápido de forma perpendicular (lateralmente a ~1 km/s), la superficie terrestre se curva bajo ella a la misma velocidad. Cae continuamente 'alrededor' de la Tierra.",
                everydayExample = "Si lanzas una pelota de béisbol suave, cae cerca. Si pudieras lanzarla a una velocidad colosal de 28,000 km/h de lado, la curvatura terrestre caería debajo de ella y nunca tocaría el suelo, entrando en órbita."
            ),
            QuizQuestion(
                question = "De acuerdo con Newton, ¿cómo cambia la atracción gravitacional entre dos cuerpos si los alejamos al doble de su distancia inicial?",
                options = listOf(
                    "Se reduce a la cuarta parte (1/4) por la ley de la inversa del cuadrado.",
                    "Se reduce a la mitad de su fuerza.",
                    "Aumenta exponencialmente al doble de intensidad espacial.",
                    "Se anula repentinamente a cero absoluto."
                ),
                correctIndex = 0,
                explanation = "La gravedad sigue la ley de la inversa del cuadrado de la distancia (F ∝ 1/r²). Si duplicas la distancia (r -> 2r), la atracción disminuye por un factor de 4 (2² = 4).",
                everydayExample = "Los astronautas en órbitas bajas (~400 km de altura) sienten poca gravedad comparada con la de la superficie, pero si viajáramos al espacio profundo lejano, la fuerza sería sumamente minúscula."
            ),
            QuizQuestion(
                question = "¿Quién formuló por primera vez las tres leyes del movimiento planetario que demostraron que las órbitas son elipses y no círculos perfectos?",
                options = listOf(
                    "Galileo Galilei",
                    "Johannes Kepler",
                    "Isaac Newton",
                    "Albert Einstein"
                ),
                correctIndex = 1,
                explanation = "Johannes Kepler derivó matemáticamente las órbitas elípticas de los planetas a partir de observaciones meticulosas, sentando las bases astronómicas que permitieron a Newton formular su Gravitación.",
                everydayExample = "Por esto, los satélites de telecomunicaciones o el telescopio Hubble tienen órbitas con puntos más cercanos (perigeo) y más lejanos (apogeo)."
            )
        ),
        "desafio_5_electricidad" to listOf(
            QuizQuestion(
                question = "La Ley de Ohm (V = I * R) relaciona tres magnitudes fundamentales en un circuito eléctrico. ¿Cuál de ellas describe la dificultad u oposición que opone un material al paso de los electrones?",
                options = listOf(
                    "El Voltaje o Tensión (V).",
                    "La Intensidad de Corriente (I).",
                    "La Resistencia Eléctrica (R).",
                    "La Potencia Lumínica."
                ),
                correctIndex = 2,
                explanation = "La Resistencia Eléctrica medida en Ohmios (Ω) determina la dificultad que encuentran los electrones al fluir a través de un filamento o cable delgado conductor.",
                everydayExample = "Piensa en el agua en una manguera: el voltaje es la presión de agua, la corriente es la cantidad de agua fluyendo, y la resistencia es el pie que pisa la manguera frenando el flujo."
            ),
            QuizQuestion(
                question = "¿Qué tipo de corriente eléctrica se caracteriza por alternar constantemente su dirección y magnitud en el tiempo, siendo la que llega a los enchufes de nuestros hogares?",
                options = listOf(
                    "Corriente Directa o Continua (CD).",
                    "Corriente Alterna (CA).",
                    "Corriente Electromagnética Estática.",
                    "Corriente Gravitacional Activa."
                ),
                correctIndex = 1,
                explanation = "La Corriente Alterna cambia periódicamente de sentido en ciclos estables (normalmente 50 o 60 hercios). Es más eficiente de transportar a largas distancias desde las centrales generadoras.",
                everydayExample = "Las baterías y pilas de juguetes entregan corriente continua (el flujo va en un solo sentido), mientras que los electrodomésticos grandes de pared usan corriente alterna."
            ),
            QuizQuestion(
                question = "¿Qué ocurre en un circuito eléctrico si accidentalmente unimos el cable positivo con el neutro sin ninguna carga ni resistencia intermedia (Cortocircuito)?",
                options = listOf(
                    "La corriente disminuye a cero y se conserva la energía en reposo.",
                    "La resistencia se vuelve infinita y apaga instantáneamente los generadores.",
                    "La corriente se dispara a niveles extremadamente altos, produciendo un calor peligroso o chispas.",
                    "El magnetismo atrae los metales lejanos."
                ),
                correctIndex = 2,
                explanation = "Al no haber resistencia (R ≈ 0), la corriente (I = V / R) tiende a volverse masiva e instantánea. Este alto nivel de electrones fluyendo calienta el material por efecto Joule, fundiendo los cables o haciendo saltar los fusibles de protección.",
                everydayExample = "Los fusibles y pastillas termomagnéticas del tablero de tu casa están para apagar la red si detectan este flujo excesivo por cortocircuitos antes de que cause incendios."
            )
        )
    )

    // --- Action functions ---
    
    // Google Sign-In / Register Actions
    fun signInWithGoogle(
        email: String, 
        name: String, 
        profilePicUrl: String, 
        username: String = "", 
        avatarId: String = "einstein"
    ) {
        viewModelScope.launch {
            val current = database.physicsDao().getSettingsDirect() ?: UserSettingsEntity()
            val finalUsername = if (username.isBlank()) {
                name.lowercase().replace(" ", "_").replace("[^a-z0-9_]".toRegex(), "")
            } else {
                username.lowercase().replace(" ", "_").trim().replace("@", "")
            }
            val updated = current.copy(
                isLoggedIn = true,
                userEmail = email,
                userName = name,
                customUsername = finalUsername,
                avatarId = avatarId,
                userPhotoUrl = profilePicUrl
            )
            repository.saveSettings(updated)

            // Register in the registered classmates table
            repository.insertRegisteredUser(
                RegisteredUserEntity(
                    username = finalUsername,
                    name = name,
                    avatarId = avatarId,
                    avatarColor = profilePicUrl.ifBlank { "#3D5A80" },
                    xp = current.xp,
                    schoolLevel = current.studyLevel
                )
            )
            
            // Welcome message in assistant conversation
            repository.insertMessage(
                ChatMessageEntity(
                    conversationId = activeConversationId, 
                    role = "model", 
                    content = "¡Hola **$name** (@$finalUsername)! 👋 Me alegra mucho que te hayas registrado e iniciado sesión de forma personalizada. Personaliza tu avatar escolar, supera desafíos para ganar XP y agrega amigos de estudio en Ajustes. 😊✨"
                )
            )
        }
    }

    var loginErrorMessage = androidx.compose.runtime.mutableStateOf<String?>(null)

    fun logInOnlyIfRegistered(
        email: String,
        name: String,
        avatarColor: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val registeredList = repository.getAllRegisteredUsersDirect()
            val emailPrefix = email.substringBefore("@").lowercase().replace(".", "").replace("_", "")
            
            // Try to find matching user in the DB by username or name
            val existingUser = registeredList.find {
                it.username.lowercase().replace("_", "").replace(".", "") == emailPrefix ||
                it.name.equals(name, ignoreCase = true) ||
                it.username.equals(name.lowercase().replace(" ", "_").replace("[^a-z0-9_]".toRegex(), ""), ignoreCase = true)
            }

            if (existingUser != null) {
                // Account exists! Log them in
                val current = database.physicsDao().getSettingsDirect() ?: UserSettingsEntity()
                val updated = current.copy(
                    isLoggedIn = true,
                    userEmail = email,
                    userName = existingUser.name,
                    customUsername = existingUser.username,
                    avatarId = existingUser.avatarId,
                    userPhotoUrl = existingUser.avatarColor, // use their existing color
                    studyLevel = existingUser.schoolLevel,
                    xp = existingUser.xp
                )
                repository.saveSettings(updated)
                
                // Welcome message
                repository.insertMessage(
                    ChatMessageEntity(
                        conversationId = activeConversationId, 
                        role = "model", 
                        content = "¡Qué bueno verte de nuevo, **${existingUser.name}** (@${existingUser.username})! 👋 Has iniciado sesión de forma segura y recuperado tu nivel '${existingUser.schoolLevel}' y tus ${existingUser.xp} XP. 😊✨"
                    )
                )
                
                loginErrorMessage.value = null
                onSuccess()
            } else {
                // Deny login since it is not registered
                loginErrorMessage.value = "La cuenta '$email' no está registrada en el Aula de Física de Fisiquín. Por favor, usa la opción 'Registrar nueva cuenta Gmail' primero."
            }
        }
    }

    fun updateProfile(name: String, username: String, avatarId: String, avatarColorHex: String) {
        viewModelScope.launch {
            val current = database.physicsDao().getSettingsDirect() ?: UserSettingsEntity()
            val cleanUsername = username.lowercase().replace(" ", "_").replace("@", "").trim()
            val updated = current.copy(
                userName = name,
                customUsername = cleanUsername,
                avatarId = avatarId,
                userPhotoUrl = avatarColorHex
            )
            repository.saveSettings(updated)

            // Update registered classmates system record
            repository.insertRegisteredUser(
                RegisteredUserEntity(
                    username = cleanUsername,
                    name = name,
                    avatarId = avatarId,
                    avatarColor = avatarColorHex,
                    xp = current.xp,
                    schoolLevel = current.studyLevel
                )
            )
        }
    }

    fun addFriend(name: String, username: String, avatarId: String, avatarColor: String, xp: Int = 100) {
        viewModelScope.launch {
            val cleanUsername = if (username.startsWith("@")) username else "@$username"
            repository.insertFriend(
                FriendEntity(
                    name = name,
                    username = cleanUsername,
                    avatarId = avatarId,
                    avatarColor = avatarColor,
                    xp = xp
                )
            )
        }
    }

    fun removeFriend(id: Int) {
        viewModelScope.launch {
            repository.deleteFriendById(id)
        }
    }

    // --- Physics Duel Game Engine and Questions Pool ---
    private var timerJob: kotlinx.coroutines.Job? = null

    fun startDuelTimer() {
        timerJob?.cancel()
        duelQuestionTimer = 0
        timerJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.Main) {
            while (isDuelActive) {
                kotlinx.coroutines.delay(1000)
                duelQuestionTimer++
            }
        }
    }

    fun stopDuelTimerAndAccumulate() {
        timerJob?.cancel()
        yourDuelTotalTime += duelQuestionTimer
    }

    fun selectDuelTopicAndQuestions(friend: FriendEntity, topic: String) {
        activeDuelFriend = friend
        activeDuelTopic = topic
        val pool = duelQuestionsPool[topic] ?: duelQuestionsPool["Cinemática y Movimiento"]!!
        // Pick 3 random questions from the pool
        activeDuelQuestions = pool.shuffled().take(3)
        currentDuelIndex = 0
        yourDuelCorrectAnswers = 0
        yourDuelTotalTime = 0
        isDuelActive = true
        startDuelTimer()
    }

    fun submitDuelAnswer(optionIndex: Int) {
        val q = activeDuelQuestions.getOrNull(currentDuelIndex) ?: return
        
        stopDuelTimerAndAccumulate()
        
        if (optionIndex == q.correctAnswerIndex) {
            yourDuelCorrectAnswers++
        }
        
        if (currentDuelIndex < 2) {
            currentDuelIndex++
            startDuelTimer()
        } else {
            // Duel questions completed! Let's finish the game and calculate outcomes
            isDuelActive = false
            triggerRivalDuelOutcome()
        }
    }

    fun triggerRivalDuelOutcome() {
        val friend = activeDuelFriend ?: return
        val topic = activeDuelTopic
        
        // Let's decide rival accuracy based on their XP!
        // Greater XP means better accuracy and faster time.
        val accuracyMultiplier = when {
            friend.xp > 1300 -> 0.85
            friend.xp > 900 -> 0.70
            else -> 0.55
        }
        
        var friendScore = 0
        for (i in 1..3) {
            if (java.util.Random().nextDouble() < accuracyMultiplier) {
                friendScore++
            }
        }
        
        // Classmate time resolution simulation (average speed ~ 10-22 seconds per question)
        val baseSpeedSeconds = when {
            friend.xp > 1300 -> 10 // 10s per question
            friend.xp > 900 -> 15
            else -> 22
        }
        
        val friendTotalTime = (1..3).map { 
            baseSpeedSeconds + (java.util.Random().nextInt(6) - 3) 
        }.sum().coerceAtLeast(15) // minimum total time is 15s

        // Apply rules:
        // "el que resuelva mas problemas mas rapido gana"
        val winnerName: String
        var userWon = false
        
        if (yourDuelCorrectAnswers > friendScore) {
            winnerName = "Tú"
            userWon = true
        } else if (friendScore > yourDuelCorrectAnswers) {
            winnerName = friend.name
        } else {
            // Equal correct answers! Compare time
            if (yourDuelTotalTime < friendTotalTime) {
                winnerName = "Tú"
                userWon = true
            } else if (friendTotalTime < yourDuelTotalTime) {
                winnerName = friend.name
            } else {
                winnerName = "Empate"
            }
        }
        
        // Grant XP rewards if user won!
        viewModelScope.launch {
            if (userWon) {
                val current = database.physicsDao().getSettingsDirect() ?: UserSettingsEntity()
                val upgradedXp = current.xp + 100
                repository.saveSettings(current.copy(xp = upgradedXp))
                
                // Welcome notification
                repository.insertMessage(
                    ChatMessageEntity(
                        conversationId = activeConversationId,
                        role = "model",
                        content = "💥 **¡FELICIDADES!** Le ganaste un duelo de física a **${friend.name}** en *$topic*. Obtuviste **${yourDuelCorrectAnswers}/3** en **${yourDuelTotalTime}s** vs **$friendScore/3** en **${friendTotalTime}s**. ¡Has ganado **+100 XP**! 🏆🔥"
                    )
                )
            } else if (winnerName == "Empate") {
                val current = database.physicsDao().getSettingsDirect() ?: UserSettingsEntity()
                val upgradedXp = current.xp + 40
                repository.saveSettings(current.copy(xp = upgradedXp))
                
                // Tie notification
                repository.insertMessage(
                    ChatMessageEntity(
                        conversationId = activeConversationId,
                        role = "model",
                        content = "⚖️ **¡Empate!** Quedaste parejo con **${friend.name}** en *$topic* con **$yourDuelCorrectAnswers aciertos**. ¡Has ganado **+40 XP** de consolación! ¡Sigue practicando para resolver más veloz! ⚡"
                    )
                )
            } else {
                // User lost
                repository.insertMessage(
                    ChatMessageEntity(
                        conversationId = activeConversationId,
                        role = "model",
                        content = "🎯 **Buen intento.** **${friend.name}** ganó este duelo con **$friendScore/3 aciertos** en **${friendTotalTime}s** frente a tus **$yourDuelCorrectAnswers aciertos** en **${yourDuelTotalTime}s** en *$topic*. ¡Estudia más fórmulas en Laboratorio para ganarle a la próxima! 💪"
                    )
                )
            }
            
            // Record duel in History Table
            val newDuel = ChallengeDuelEntity(
                friendUsername = friend.username,
                friendName = friend.name,
                topicName = topic,
                status = "Terminado",
                yourScore = yourDuelCorrectAnswers,
                yourTimeSeconds = yourDuelTotalTime,
                friendScore = friendScore,
                friendTimeSeconds = friendTotalTime,
                winnerName = winnerName
            )
            repository.insertDuel(newDuel)
            
            lastCompletedDuelDetails = newDuel
            showDuelSummaryDialog = true
        }
    }

    fun clearChallengeHistory() {
        viewModelScope.launch {
            repository.clearAllDuels()
        }
    }

    fun signOut() {
        hasSkippedAuth = false
        viewModelScope.launch {
            val current = database.physicsDao().getSettingsDirect() ?: UserSettingsEntity()
            val updated = current.copy(
                isLoggedIn = false,
                userEmail = "",
                userName = "",
                userPhotoUrl = ""
            )
            repository.saveSettings(updated)
            
            repository.insertMessage(
                ChatMessageEntity(
                    conversationId = activeConversationId, 
                    role = "model", 
                    content = "Has cerrado tu sesión de Google correctamente. Tu progreso local y configuraciones de física se mantendrán."
                )
            )
        }
    }

    // Save Settings
    fun updateSettings(level: String, pace: String, notes: String, fileName: String? = null, fileSize: String? = null, themeMode: String? = null, apiOptimizationMode: String? = null, customApiKey: String? = null, skipChatMessage: Boolean = false, language: String? = null) {
        viewModelScope.launch {
            val current = database.physicsDao().getSettingsDirect() ?: UserSettingsEntity()
            val finalFileName = if (fileName == null) current.uploadedFileName else fileName
            val finalFileSize = if (fileSize == null) current.uploadedFileSize else fileSize
            val finalThemeMode = if (themeMode == null) current.themeMode else themeMode
            val finalApiOptimizationMode = if (apiOptimizationMode == null) current.apiOptimizationMode else apiOptimizationMode
            val finalLanguage = if (language == null) current.language else language
            
            if (customApiKey != null) {
                securePrefs.saveCustomApiKey(customApiKey)
            }
            
            repository.saveSettings(
                current.copy(
                    studyLevel = level, 
                    studyPace = pace, 
                    themeMode = finalThemeMode,
                    apiOptimizationMode = finalApiOptimizationMode,
                    customNotes = notes,
                    uploadedFileName = finalFileName,
                    uploadedFileSize = finalFileSize,
                    language = finalLanguage
                )
            )
            // Add a friendly welcome/instructions message from AI after settings update, unless requested to skip
            if (!skipChatMessage) {
                val customMsg = when (finalLanguage) {
                    "English" -> {
                        if (fileName != null && fileName.isNotBlank()) {
                            "I have processed and loaded the class file **$fileName** ($fileSize)! I will now guide our learning based on this document. Ask me any questions!"
                        } else if (notes.isNotBlank()) {
                            "I have customized our virtual classroom based on your **$level** level (**$pace** pace) and the study notes you shared! Let's study together."
                        } else {
                            "Learning settings updated successfully! I will now teach you at **$level** level with an explanation speed of **$pace**."
                        }
                    }
                    "Português" -> {
                        if (fileName != null && fileName.isNotBlank()) {
                            "Processei e carreguei o arquivo de aula **$fileName** ($fileSize)! Agora vou orientar nosso aprendizado com base neste documento. Tire suas dúvidas!"
                        } else if (notes.isNotBlank()) {
                            "Personalizei nossa sala de aula virtual com base no seu nível **$level** (ritmo **$pace**) e nas notas de estudo que você compartilhou! Vamos estudar juntos."
                        } else {
                            "Configurações de aprendizado atualizadas com sucesso! Agora vou te ensinar no nível **$level** com ritmo de explicação **$pace**."
                        }
                    }
                    "Français" -> {
                        if (fileName != null && fileName.isNotBlank()) {
                            "J'ai traité et chargé le fichier de cours **$fileName** ($fileSize) ! Je vais maintenant guider notre apprentissage sur la base de ce document. N'hésite pas à poser tes questions !"
                        } else if (notes.isNotBlank()) {
                            "J'ai personnalisé notre classe virtuelle en fonction de ton niveau **$level** (rythme **$pace**) et des notes d'étude que tu as partagées ! Étudions ensemble."
                        } else {
                            "Paramètres d'apprentissage mis à jour avec succès ! Je vais maintenant t'enseigner au niveau **$level** avec un rythme d'explication de vitesse **$pace**."
                        }
                    }
                    "Deutsch" -> {
                        if (fileName != null && fileName.isNotBlank()) {
                            "Ich habe die Kursdatei **$fileName** ($fileSize) verarbeitet und geladen! Ich werde nun unseren Unterricht auf der Grundlage dieses Dokuments gestalten. Frag mich alles!"
                        } else if (notes.isNotBlank()) {
                            "Ich habe unser virtuelles Klassenzimmer an dein Niveau **$level** (Tempo **$pace**) und die von dir geteilten Lernnotizen angepasst! Lass uns zusammen lernen."
                        } else {
                            "Lerneinstellungen erfolgreich aktualisiert! Ich werde dich nun auf dem Niveau **$level** mit einem Erklärungsgeschwindigkeit von **$pace** unterrichten."
                        }
                    }
                    else -> { // Español
                        if (fileName != null && fileName.isNotBlank()) {
                            "¡He procesado y cargado el archivo de clases **$fileName** ($fileSize)! Ahora guiaré nuestra enseñanza en base a este documento. ¡Pregúntame cualquier duda!"
                        } else if (notes.isNotBlank()) {
                            "¡He personalizado nuestro aula virtual en base a tu nivel **$level** (ritmo **$pace**) y los apuntes de estudio que has compartido! Estudiemos juntos."
                        } else {
                            "¡Ajustes de aprendizaje actualizados con éxito! Ahora te enseñaré en nivel **$level** con un ritmo de explicación de velocidad **$pace**."
                        }
                    }
                }
                repository.insertMessage(ChatMessageEntity(conversationId = activeConversationId, role = "model", content = customMsg))
            }
        }
    }

    var isVerifyingApiKey by mutableStateOf(false)
    var apiKeyValidationResult by mutableStateOf<String?>(null) // "valid", "invalid", null

    fun verifyCustomApiKey(key: String) {
        if (key.trim().isBlank()) {
            apiKeyValidationResult = "invalid"
            return
        }
        isVerifyingApiKey = true
        apiKeyValidationResult = null
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val pingRequest = com.example.data.api.GeminiRequest(
                    contents = listOf(
                        com.example.data.api.GeminiContent(
                            role = "user",
                            parts = listOf(
                                com.example.data.api.GeminiPart(text = "Hola")
                            )
                        )
                    ),
                    generationConfig = com.example.data.api.GeminiGenerationConfig(
                        maxOutputTokens = 10
                    )
                )
                val response = com.example.data.api.RetrofitClient.geminiService.generateContent(key.trim(), pingRequest)
                withContext(Dispatchers.Main) {
                    if (response.candidates != null) {
                        apiKeyValidationResult = "valid"
                        // Procede a guardarla de inmediato en el almacenamiento encriptado para UX directa
                        securePrefs.saveCustomApiKey(key.trim())
                    } else {
                        apiKeyValidationResult = "invalid"
                    }
                }
            } catch (e: retrofit2.HttpException) {
                val errorBody = e.response()?.errorBody()?.string() ?: ""
                android.util.Log.e("KeyValidation", "Validation failed 400: $errorBody", e)
                withContext(Dispatchers.Main) {
                    apiKeyValidationResult = "invalid_$errorBody"
                }
            } catch (e: Exception) {
                android.util.Log.e("KeyValidation", "Validation failed", e)
                withContext(Dispatchers.Main) {
                    apiKeyValidationResult = "invalid"
                }
            } finally {
                withContext(Dispatchers.Main) {
                    isVerifyingApiKey = false
                }
            }
        }
    }

    // Helper to clear custom notes and uploaded documents
    fun removeUploadedDocument() {
        viewModelScope.launch {
            val current = database.physicsDao().getSettingsDirect() ?: UserSettingsEntity()
            updateSettings(
                level = current.studyLevel,
                pace = current.studyPace,
                notes = "",
                fileName = "",
                fileSize = ""
            )
        }
    }

    // Document picker & OCR converter logic
    fun handleDocumentUpload(context: android.content.Context, uri: android.net.Uri) {
        isUploadingDoc = true
        uploadStatusMessage = "Procesando archivo..."
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val currentSettings = database.physicsDao().getSettingsDirect() ?: UserSettingsEntity()
                val cr = context.contentResolver
                val mimeType = cr.getType(uri) ?: ""
                val name = getFileName(context, uri)
                val sizeText = getFileSizeFormatted(context, uri)
                var contentText = ""

                if (mimeType.startsWith("image/") || name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")) {
                    cr.openInputStream(uri)?.use { stream ->
                        val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                        val bitmap = BitmapFactory.decodeStream(stream, null, options)
                        if (bitmap != null) {
                            val scaled = scaleBitmapDown(bitmap, 800)
                            val base64Img = scaled.toBase64()
                            val key = securePrefs.getCustomApiKey().takeIf { it.isNotBlank() } ?: BuildConfig.GEMINI_API_KEY
                            if (key.isNotEmpty() && key != "MY_GEMINI_API_KEY") {
                                val activeLang = settingsState.value?.language ?: "Español"
                                val systemPrompt = "Eres un transcriptor científico de imágenes de física. Transcribe o describe en texto estructurado con todas sus fórmulas y apuntes la imagen que te envía el estudiante. IMPORTANTE: Genera la transcripción enteramente en el idioma seleccionado: $activeLang."
                                val request = com.example.data.api.GeminiRequest(
                                    contents = listOf(
                                        com.example.data.api.GeminiContent(
                                            role = "user",
                                            parts = listOf(
                                                com.example.data.api.GeminiPart(text = "Transcribe y desglosa completamente las fórmulas y temas de física de estos apuntes para que sirvan de contexto de estudio en el idioma: $activeLang."),
                                                com.example.data.api.GeminiPart(inlineData = com.example.data.api.GeminiInlineData(mimeType = "image/jpeg", data = base64Img))
                                            )
                                        )
                                    ),
                                    systemInstruction = com.example.data.api.GeminiContent(parts = listOf(com.example.data.api.GeminiPart(text = systemPrompt))),
                                    generationConfig = com.example.data.api.GeminiGenerationConfig(temperature = 0.3)
                                )
                                try {
                                    val response = com.example.data.api.RetrofitClient.geminiService.generateContent(key, request)
                                    val extracted = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                                    if (!extracted.isNullOrBlank()) {
                                        contentText = "[Transcripción de Imagen '$name']:\n$extracted"
                                    } else {
                                        contentText = "[Imagen cargada: $name ($sizeText)]"
                                    }
                                } catch (e: Exception) {
                                    contentText = "[Apuntes en imagen '$name' cargados. Error de transcripción: ${e.localizedMessage}]"
                                }
                            } else {
                                contentText = "[Imagen de apuntes '$name' cargada. Configura la API key de Gemini para transcribirla automáticamente.]"
                            }
                        } else {
                            contentText = "[No se pudo decodificar la imagen '$name']"
                        }
                    }
                } else if (mimeType == "application/pdf" || name.endsWith(".pdf")) {
                    val pdfBytes = cr.openInputStream(uri)?.use { it.readBytes() }
                    val base64Pdf = pdfBytes?.let { Base64.encodeToString(it, Base64.NO_WRAP) }
                    val key = securePrefs.getCustomApiKey().takeIf { it.isNotBlank() } ?: BuildConfig.GEMINI_API_KEY
                    if (key.isNotEmpty() && key != "MY_GEMINI_API_KEY" && base64Pdf != null) {
                        try {
                            contentText = transcribePdfWithRetry(key, base64Pdf, name, sizeText)
                        } catch (e: Exception) {
                            contentText = "[Documento PDF '$name' cargado. Error de transcripción de IA tras múltiples intentos: ${e.localizedMessage}]"
                        }
                    } else {
                        cr.openInputStream(uri)?.use { stream ->
                            contentText = extractAsciiFromInputStream(stream, 15000)
                        }
                        if (contentText.isBlank()) {
                            contentText = "Archivo PDF cargado: $name. No se pudo extraer texto legible del binario sin API Key de Gemini."
                        }
                    }
                } else if (mimeType.contains("plain") || name.endsWith(".txt")) {
                    cr.openInputStream(uri)?.use { stream ->
                        contentText = stream.bufferedReader().use { it.readText() }
                    }
                } else {
                    cr.openInputStream(uri)?.use { stream ->
                        contentText = extractAsciiFromInputStream(stream, 15000)
                    }
                    if (contentText.isBlank()) {
                        contentText = "Cargado archivo formato binario: $name ($sizeText)."
                    }
                }

                val formattedDocsContext = "--- DOCUMENTO CARGADO ---\nNombre: $name\nTamaño: $sizeText\nMimeType: $mimeType\n\nContenido/Apuntes:\n$contentText\n---------------------------"
                val current = database.physicsDao().getSettingsDirect() ?: UserSettingsEntity()

                withContext(Dispatchers.Main) {
                    updateSettings(
                        level = current.studyLevel,
                        pace = current.studyPace,
                        notes = formattedDocsContext,
                        fileName = name,
                        fileSize = sizeText
                    )
                    uploadStatusMessage = "Archivo '$name' ($sizeText) cargado e integrado con éxito."
                    isUploadingDoc = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uploadStatusMessage = "Error al procesar archivo: ${e.localizedMessage}"
                    isUploadingDoc = false
                }
            }
        }
    }

    // Helper functions for files
    private fun getFileName(context: android.content.Context, uri: android.net.Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (index != -1) {
                        result = cursor.getString(index)
                    }
                }
            } finally {
                cursor?.close()
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if (cut != -1) {
                result = result!!.substring(cut + 1)
            }
        }
        return result ?: "documento_estudio"
    }

    private fun getFileSizeFormatted(context: android.content.Context, uri: android.net.Uri): String {
        var size: Long = 0
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
                    if (index != -1) {
                        size = cursor.getLong(index)
                    }
                }
            }
        }
        if (size <= 0) return "Desconocido"
        val kb = size / 1024.0
        return if (kb > 1024) String.format("%.1f MB", kb / 1024.0) else String.format("%.1f KB", kb)
    }

    private fun extractAsciiFromInputStream(inputStream: java.io.InputStream, limit: Int = 12000): String {
        val bytes = inputStream.readBytes()
        val sb = java.lang.StringBuilder()
        var consecutiveLetterCount = 0
        val currentWord = java.lang.StringBuilder()
        
        for (b in bytes) {
            val char = b.toInt().toChar()
            if (char.isLetterOrDigit() || char in " ,.:;!?()-\n\r\táéíóúüñÁÉÍÓÚÜÑ_") {
                currentWord.append(char)
                consecutiveLetterCount++
            } else {
                if (consecutiveLetterCount >= 3) {
                    sb.append(currentWord).append(" ")
                }
                currentWord.clear()
                consecutiveLetterCount = 0
            }
            if (sb.length > limit) break
        }
        return sb.toString().trim().replace(Regex("\\s+"), " ")
    }

    private suspend fun transcribePdfWithRetry(
        key: String,
        base64Pdf: String,
        name: String,
        sizeText: String
    ): String {
        val activeLang = settingsState.value?.language ?: "Español"
        val systemPrompt = "Eres un transcriptor científico de documentos de física. Transcribe o describe en texto estructurado con todas sus fórmulas, apuntes y enunciados de ejercicio el PDF que te envía el estudiante. IMPORTANTE: Genera la transcripción enteramente en el idioma seleccionado: $activeLang."
        val request = com.example.data.api.GeminiRequest(
            contents = listOf(
                com.example.data.api.GeminiContent(
                    role = "user",
                    parts = listOf(
                        com.example.data.api.GeminiPart(text = "Transcribe y desglosa completamente los enunciados de ejercicios, fórmulas y temas de física de este documento PDF para que sirvan de contexto de estudio en el idioma: $activeLang."),
                        com.example.data.api.GeminiPart(inlineData = com.example.data.api.GeminiInlineData(mimeType = "application/pdf", data = base64Pdf))
                    )
                )
            ),
            systemInstruction = com.example.data.api.GeminiContent(parts = listOf(com.example.data.api.GeminiPart(text = systemPrompt))),
            generationConfig = com.example.data.api.GeminiGenerationConfig(temperature = 0.3)
        )

        val modelsToTry = listOf("gemini-2.5-flash")
        var lastException: Exception? = null

        for (model in modelsToTry) {
            var attempt = 1
            val maxAttempts = if (model == "gemini-2.5-flash") 3 else 1
            var delayMs = 1500L

            while (attempt <= maxAttempts) {
                try {
                    val response = com.example.data.api.RetrofitClient.geminiService.generateContentWithModel(model, key, request)
                    val extracted = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    if (!extracted.isNullOrBlank()) {
                        return "[Transcripción de PDF '$name' (${model})]:\n$extracted"
                    }
                } catch (e: Exception) {
                    lastException = e
                    val isTransient = e is java.io.IOException || 
                                     (e is retrofit2.HttpException && (e.code() == 503 || e.code() == 504 || e.code() == 429))
                    
                    if (isTransient) {
                        if (e is retrofit2.HttpException && e.code() == 429) {
                            break
                        }
                    }

                    if (isTransient && attempt < maxAttempts) {
                        try {
                            kotlinx.coroutines.delay(delayMs)
                        } catch (cancelled: Exception) {
                            // ignore or rethrow if job is cancelled
                        }
                        delayMs *= 2
                        attempt++
                    } else {
                        break
                    }
                }
            }
            if (lastException is retrofit2.HttpException && (lastException as retrofit2.HttpException).code() == 429) {
                throw lastException
            }
        }

        val errorMsg = lastException?.localizedMessage ?: "Respuesta de IA vacía"
        throw Exception("Error de red o de API: $errorMsg")
    }

    // Chat image attachments
    fun handleImageAttachment(context: android.content.Context, uri: android.net.Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val cr = context.contentResolver
                cr.openInputStream(uri)?.use { stream ->
                    val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                    val bitmap = BitmapFactory.decodeStream(stream, null, options)
                    if (bitmap != null) {
                        val scaled = scaleBitmapDown(bitmap, 800)
                        attachedImageBitmap = scaled
                        attachedImageBase64 = scaled.toBase64()
                        attachedImageMimeType = cr.getType(uri) ?: "image/jpeg"
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun clearAttachedImage() {
        attachedImageBitmap = null
        attachedImageBase64 = null
        attachedImageMimeType = null
    }

    fun clearAttachedFile() {
        attachedFileName = ""
        attachedFileSize = ""
        attachedFileContentText = ""
    }

    fun handleChatFileAttachment(context: android.content.Context, uri: android.net.Uri) {
        isReadingAttachedFile = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val cr = context.contentResolver
                val mimeType = cr.getType(uri) ?: ""
                val name = getFileName(context, uri)
                val sizeText = getFileSizeFormatted(context, uri)
                var contentText = ""

                if (mimeType.startsWith("image/") || name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")) {
                    withContext(Dispatchers.Main) {
                        handleImageAttachment(context, uri)
                        isReadingAttachedFile = false
                    }
                    return@launch
                } else if (mimeType == "application/pdf" || name.endsWith(".pdf")) {
                    val pdfBytes = cr.openInputStream(uri)?.use { it.readBytes() }
                    val base64Pdf = pdfBytes?.let { Base64.encodeToString(it, Base64.NO_WRAP) }
                    val key = securePrefs.getCustomApiKey().takeIf { it.isNotBlank() } ?: BuildConfig.GEMINI_API_KEY
                    if (key.isNotEmpty() && key != "MY_GEMINI_API_KEY" && base64Pdf != null) {
                        try {
                            contentText = transcribePdfWithRetry(key, base64Pdf, name, sizeText)
                        } catch (e: Exception) {
                            contentText = "[Documento PDF '$name' cargado. Error de transcripción de IA tras múltiples intentos: ${e.localizedMessage}]"
                        }
                    } else {
                        cr.openInputStream(uri)?.use { stream ->
                            contentText = extractAsciiFromInputStream(stream, 15000)
                        }
                        if (contentText.isBlank()) {
                            contentText = "Archivo PDF cargado: $name. No se pudo extraer texto legible del binario sin API Key de Gemini."
                        }
                    }
                    withContext(Dispatchers.Main) {
                        attachedImageBase64 = null
                        attachedImageMimeType = null
                    }
                } else if (mimeType.contains("plain") || name.endsWith(".txt")) {
                    cr.openInputStream(uri)?.use { stream ->
                        contentText = stream.bufferedReader().use { it.readText() }
                    }
                } else {
                    cr.openInputStream(uri)?.use { stream ->
                        contentText = extractAsciiFromInputStream(stream, 15000)
                    }
                    if (contentText.isBlank()) {
                        contentText = "Cargado archivo formato binario: $name ($sizeText)."
                    }
                }

                withContext(Dispatchers.Main) {
                    attachedFileName = name
                    attachedFileSize = sizeText
                    attachedFileContentText = contentText
                    isReadingAttachedFile = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    isReadingAttachedFile = false
                }
            }
        }
    }

    fun Bitmap.toBase64(): String {
        val outputStream = ByteArrayOutputStream()
        compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val originalWidth = bitmap.width
        val originalHeight = bitmap.height
        var newWidth = originalWidth
        var newHeight = originalHeight

        if (originalWidth > originalHeight) {
            if (originalWidth > maxDimension) {
                newWidth = maxDimension
                newHeight = (originalHeight * (maxDimension.toFloat() / originalWidth.toFloat())).toInt()
            }
        } else if (originalHeight > originalWidth) {
            if (originalHeight > maxDimension) {
                newHeight = maxDimension
                newWidth = (originalWidth * (maxDimension.toFloat() / originalHeight.toFloat())).toInt()
            }
        } else {
            if (originalHeight > maxDimension) {
                newHeight = maxDimension
                newWidth = maxDimension
            }
        }
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    // Chat clear and sending
    fun clearChatText() {
        chatInputText = ""
    }

    fun selectConversation(id: String) {
        if (id.isNotBlank()) {
            activeConversationId = id
            _activeConversationId.value = id
        }
    }

    fun startNewConversation(title: String = "") {
        viewModelScope.launch {
            val convId = "conv_${System.currentTimeMillis()}"
            val convTitle = if (title.isBlank()) "Conversación Nueva ⚡" else title
            repository.insertConversation(
                ConversationEntity(
                    id = convId,
                    title = convTitle
                )
            )
            selectConversation(convId)

            val settings = database.physicsDao().getSettingsDirect()
            val welcomeContent = if (settings?.isLoggedIn == true) {
                "¡Hola **${settings.userName}**! 👋 He creado esta nueva conversación sobre física. ¿Qué tema o problema te gustaría resolver hoy? 😊"
            } else {
                "¡Hola! He creado esta nueva conversación sobre física. ¿Qué tema o problema te gustaría resolver hoy? 😊"
            }

            repository.insertMessage(
                ChatMessageEntity(
                    conversationId = convId,
                    role = "model",
                    content = welcomeContent
                )
            )
        }
    }

    fun deleteConversation(id: String) {
        viewModelScope.launch {
            repository.deleteConversation(id)
            if (activeConversationId == id) {
                activeConversationId = ""
                _activeConversationId.value = ""
            }
        }
    }

    fun renameConversation(id: String, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            repository.insertConversation(
                ConversationEntity(
                    id = id,
                    title = newTitle
                )
            )
        }
    }

    fun clearActiveChatHistory() {
        if (activeConversationId.isNotBlank()) {
            viewModelScope.launch {
                repository.clearChatHistoryForConversation(activeConversationId)
                repository.insertMessage(
                    ChatMessageEntity(
                        conversationId = activeConversationId,
                        role = "model",
                        content = "¡Se ha reiniciado el historial de este chat! ¿De qué tema de física te gustaría aprender de manera divertida ahora? 😊"
                    )
                )
            }
        }
    }

    fun sendMessage() {
        val userPrompt = chatInputText.trim()
        if (userPrompt.isBlank() && attachedImageBitmap == null && attachedFileName.isBlank()) return

        chatInputText = ""
        isChatLoading = true

        viewModelScope.launch {
            val displayPrompt = if (attachedImageBitmap != null) {
                "📷 *[Imagen de Apuntes Adjunta]*\n\n$userPrompt"
            } else if (attachedFileName.isNotBlank()) {
                "📄 *[Archivo Adjunto: $attachedFileName ($attachedFileSize)]*\n\n$userPrompt"
            } else {
                userPrompt
            }
            repository.insertMessage(ChatMessageEntity(conversationId = activeConversationId, role = "user", content = displayPrompt))

            // Auto-rename conversation on first question to make history readable
            val currentConv = conversationsState.value.find { it.id == activeConversationId }
            if (currentConv != null && (currentConv.title == "Conversación Nueva ⚡" || currentConv.title == "Charla de Física ✨")) {
                val briefTitle = if (userPrompt.length > 22) userPrompt.take(20) + "..." else userPrompt
                renameConversation(activeConversationId, briefTitle)
            }

            val finalPrompt = if (isDclModeActive) {
                userPrompt + "\n\nPor favor, responde obligatoriamente incluyendo un DIAGRAMA DE CUERPO LIBRE (DCL) didáctico. Al final de tu explicación verbal breve, debes incluir obligatoriamente un bloque de código markdown conteniendo un objeto JSON exacto dentro de la etiqueta ```dcl-json :\n" +
                "```dcl-json\n" +
                "{\n" +
                "  \"objectName\": \"Nombre del objeto (ej: Bloque de madera, Coche en rampa, Esfera suspendida)\",\n" +
                "  \"inclinationAngle\": 0,\n" +
                "  \"forces\": [\n" +
                "    {\n" +
                "      \"name\": \"Símbolo de la fuerza (ej: W, N, fr, T, F_e)\",\n" +
                "      \"angle\": 270,\n" +
                "      \"magnitude\": \"Fórmula o magnitud (ej: m · g, μ · N, T, 100 N)\",\n" +
                "      \"description\": \"Por qué actúa esta fuerza en este sentido\"\n" +
                "    }\n" +
                "  ],\n" +
                "  \"dclSummary\": \"Explicación didáctica resumida de la sumatoria de fuerzas (F_neta, ecuaciones de equilibrio o aceleración) en este diagrama de cuerpo libre\"\n" +
                "}\n" +
                "```"
            } else if (isDiagramModeActive) {
                userPrompt + "\n\nPor favor, responde obligatoriamente en forma de DIAGRAMA DE PASOS CRONOLÓGICO. Al final de tu explicación verbal breve, debes incluir obligatoriamente un bloque de código markdown conteniendo un objeto JSON exacto dentro de la etiqueta ```diagram-json :\n" +
                "```diagram-json\n" +
                "{\n" +
                "  \"title\": \"Título del proceso físico\",\n" +
                "  \"steps\": [\n" +
                "    {\n" +
                "      \"num\": 1,\n" +
                "      \"title\": \"Nombre paso 1\",\n" +
                "      \"subtitle\": \"Fórmula o magnitud clave de este paso (ej: t=0s, v0=0)\",\n" +
                "      \"explanation\": \"Explicación sencilla comprimida de este paso\",\n" +
                "      \"icon\": \"nombre de icono corto entre: scale, speed, force, energy, wave, drop, time, bolt, light\"\n" +
                "    }\n" +
                "  ],\n" +
                "  \"chronologySummary\": \"Explicación global resumida de la cronología paso a paso para un aprendizaje de nivel escalonado\"\n" +
                "}\n" +
                "```"
            } else {
                userPrompt
            }

            // Append attached file contents context if present
            val finalWithFileContext = if (attachedFileName.isNotBlank() && attachedFileContentText.isNotBlank()) {
                "--- CONTEXTO DE ARCHIVO ADJUNTO ($attachedFileName) ---\n" +
                attachedFileContentText + "\n" +
                "-----------------------------------------\n\n" +
                "PREGUNTA O CONSULTA DEL USUARIO SOBRE ESTE ARCHIVO:\n" +
                finalPrompt
            } else {
                finalPrompt
            }

            val history = chatMessagesState.value
            val aiResponse = repository.getGeminiResponse(
                userPrompt = finalWithFileContext,
                conversationalHistory = history,
                attachedImageBase64 = attachedImageBase64,
                attachedImageMimeType = attachedImageMimeType
            )

            clearAttachedImage()
            clearAttachedFile()
            repository.insertMessage(ChatMessageEntity(conversationId = activeConversationId, role = "model", content = aiResponse))
            isChatLoading = false
        }
    }

    // --- Simulation Controls ---
    fun startSimulation() {
        stopSimulation()
        isSimRunning = true

        simJob = viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            var lastTime = startTime

            when (currentSim) {
                SimType.FreeFall -> {
                    // Reset Free Fall state
                    ffElapsedTime = 0f
                    ffCurrentHeight = ffHeight
                    ffCurrentVelocity = 0f
                    updateFreeFallCalculations()

                    while (isSimRunning && ffCurrentHeight > 0f) {
                        delay(16) // ~60fps
                        val now = System.currentTimeMillis()
                        val dt = (now - lastTime) / 1000f
                        lastTime = now

                        // Cap dt to prevent huge jumps if thread is delayed
                        val cappedDt = dt.coerceIn(0.001f, 0.1f)
                        ffElapsedTime += cappedDt

                        // Newton's 2nd Law with drag force: F_net = m * g - 0.5 * C_d * v^2
                        // Acceleration: a = g - (0.5 * C_d * v^2) / m
                        val dragForce = 0.5f * ffDragCoefficient * ffCurrentVelocity * ffCurrentVelocity
                        val netAcceleration = (ffGravity - (dragForce / ffMass)).coerceAtLeast(0f)

                        ffCurrentVelocity += netAcceleration * cappedDt
                        ffCurrentHeight = (ffCurrentHeight - ffCurrentVelocity * cappedDt).coerceAtLeast(0f)

                        updateFreeFallCalculations()

                        if (ffCurrentHeight <= 0f) {
                            ffCurrentHeight = 0f
                            // Ball has landed! Keep velocity but set height to zero
                            isSimRunning = false
                        }
                    }
                }
                SimType.FrictionBlock -> {
                    // Reset Block state
                    fbPositionX = 0f
                    fbElapsedTime = 0f
                    fbCurrentVelocity = 0f

                    while (isSimRunning) {
                        delay(16)
                        val now = System.currentTimeMillis()
                        val dt = (now - lastTime) / 1000f
                        lastTime = now
                        val cappedDt = dt.coerceIn(0.001f, 0.1f)

                        fbElapsedTime += cappedDt

                        // Dynamic calculation based on physical angle decomposition
                        val g = 9.8f
                        val angleRad = Math.toRadians(fbForceAngle.toDouble()).toFloat()
                        val fAppliedX = fbForce * Math.cos(angleRad.toDouble()).toFloat()
                        val fAppliedY = fbForce * Math.sin(angleRad.toDouble()).toFloat() // upward component

                        // Normal force: must not let the block fly if pulled too hard
                        val fNormal = (fbMass * g - fAppliedY).coerceAtLeast(0f)

                        // Maximum static friction threshold
                        val maxFriction = fbFrictionCoefficient * fNormal

                        if (Math.abs(fAppliedX) > maxFriction) {
                            fbFrictionLimitExceeded = true
                            // Kinetic friction opposes motion direction
                            val frictionForce = maxFriction * Math.signum(fAppliedX)
                            fbFrictionForce = Math.abs(frictionForce)
                            fbNetForce = fAppliedX - frictionForce
                            fbAcceleration = fbNetForce / fbMass

                            // Intersect velocity with time step
                            fbCurrentVelocity += fbAcceleration * cappedDt
                            
                            // Visual horizontal movement with scale factor
                            fbPositionX += fbCurrentVelocity * cappedDt * 50f

                            // Loop wrap-around so it moves infinitely across the lab runway
                            if (fbPositionX > 1000f) {
                                fbPositionX = -200f // reappear from left
                            }
                        } else {
                            fbFrictionLimitExceeded = false
                            fbFrictionForce = Math.abs(fAppliedX)
                            fbNetForce = 0f
                            fbAcceleration = 0f
                            fbCurrentVelocity = 0f
                            // We don't stop simulation completely so that users can dynamically increase force
                            // live during simulation to break the equilibrium! Extremely cool and interactive.
                        }
                    }
                }
                SimType.Waves -> {
                    while (isSimRunning) {
                        delay(16)
                        // Time offset controls wave travel speed horizontally
                        waveTimeOffset += (waveSpeed / 60f)
                    }
                }
            }
        }
    }

    private fun updateFreeFallCalculations() {
        // Ep = m * g * h
        ffPotentialEnergy = ffMass * ffGravity * ffCurrentHeight
        // Ek = 0.5 * m * v^2
        ffKineticEnergy = 0.5f * ffMass * ffCurrentVelocity * ffCurrentVelocity
    }

    fun adjustFreeFallTime(t: Float) {
        stopSimulation()
        
        // Find tMax by numerical simulation to handle air resistance properly
        var tempHeight = ffHeight
        var tempVel = 0f
        var tempElapsed = 0f
        val maxSimSteps = 1500
        val numericDt = 0.01f
        var stepCount = 0

        while (tempHeight > 0f && stepCount < maxSimSteps) {
            val dragForce = 0.5f * ffDragCoefficient * tempVel * tempVel
            val accel = (ffGravity - (dragForce / ffMass)).coerceAtLeast(0f)
            tempVel += accel * numericDt
            tempHeight -= tempVel * numericDt
            tempElapsed += numericDt
            stepCount++
        }
        val estimatedTMax = tempElapsed
        val targetT = t.coerceIn(0f, estimatedTMax)

        // Integrate up to exact targetT
        ffCurrentHeight = ffHeight
        ffCurrentVelocity = 0f
        ffElapsedTime = targetT

        var currentT = 0f
        val integrationStep = 0.01f
        while (currentT < targetT) {
            val dragForce = 0.5f * ffDragCoefficient * ffCurrentVelocity * ffCurrentVelocity
            val accel = (ffGravity - (dragForce / ffMass)).coerceAtLeast(0f)
            ffCurrentVelocity += accel * integrationStep
            ffCurrentHeight = (ffCurrentHeight - ffCurrentVelocity * integrationStep).coerceAtLeast(0f)
            currentT += integrationStep
        }

        if (ffCurrentHeight <= 0f) {
            ffCurrentHeight = 0f
        }
        updateFreeFallCalculations()
    }

    fun stopSimulation() {
        isSimRunning = false
        simJob?.cancel()
        simJob = null
    }

    fun resetSimulation() {
        stopSimulation()
        ffElapsedTime = 0f
        ffCurrentHeight = ffHeight
        ffCurrentVelocity = 0f
        ffKineticEnergy = 0f
        ffPotentialEnergy = ffMass * ffGravity * ffHeight

        fbPositionX = 0f
        fbElapsedTime = 0f
        fbCurrentVelocity = 0f
        fbAcceleration = 0f
        fbNetForce = 0f
        fbFrictionForce = 0f
        fbFrictionLimitExceeded = false

        waveTimeOffset = 0f
    }

    override fun onCleared() {
        super.onCleared()
        stopSimulation()
    }

    // --- Quiz Actions ---
    fun selectTopicToStartQuiz(topicKey: String) {
        val questions = builtInQuizzes[topicKey]
        if (questions != null) {
            quizTopicSelected = topicKey
            currentQuizQuestions = questions
            currentQuestionIndex = 0
            selectedOptionIndex = -1
            isAnswerConfirmed = false
            quizScore = 0
            quizCompleted = false
            aiGeneratedQuiz = null // Clear any AI Quiz when entering a topic
        }
    }

    fun handleOptionSelected(index: Int) {
        if (!isAnswerConfirmed) {
            selectedOptionIndex = index
        }
    }

    fun confirmQuizAnswer() {
        if (selectedOptionIndex == -1 || isAnswerConfirmed) return
        isAnswerConfirmed = true
        val activeQuestion = currentQuizQuestions[currentQuestionIndex]
        if (selectedOptionIndex == activeQuestion.correctIndex) {
            quizScore++
        }
    }

    fun nextQuizQuestion() {
        if (currentQuestionIndex + 1 < currentQuizQuestions.size) {
            currentQuestionIndex++
            selectedOptionIndex = -1
            isAnswerConfirmed = false
        } else {
            quizCompleted = true
            // Save progress to database
            viewModelScope.launch {
                val topicName = when(quizTopicSelected) {
                    "cinematica" -> "Cinemática Elemental"
                    "dinamica" -> "Dinámica & Leyes de Newton"
                    "energia" -> "Energía & Conservación"
                    "desafio_1_cinematica" -> "Desafío Senda 1: Cinemática Galileo"
                    "desafio_2_dinamica" -> "Desafío Senda 2: Fuerzas y Newton"
                    "desafio_3_energia" -> "Desafío Senda 3: Energía y Conservación"
                    "desafio_4_gravedad" -> "Desafío Senda 4: Gravedad Cósmica"
                    "desafio_5_electricidad" -> "Desafío Senda 5: Circuitos Eléctricos"
                    else -> "Clase de Física"
                }
                repository.saveQuizProgress(
                    QuizProgressEntity(
                        topicId = quizTopicSelected ?: "generic",
                        topicName = topicName,
                        score = quizScore,
                        totalQuestions = currentQuizQuestions.size
                    )
                )
            }
        }
    }

    fun quizReset() {
        quizTopicSelected = null
        currentQuizQuestions = emptyList()
        currentQuestionIndex = 0
        selectedOptionIndex = -1
        isAnswerConfirmed = false
        quizScore = 0
        quizCompleted = false
    }

    // --- AI Quiz Actions ---
    fun generateAiQuizForTopic(topic: String) {
        isGeneratingAiQuiz = true
        aiGeneratedQuiz = null
        aiQuizAnswerSelectedOption = -1
        aiQuizAnswerConfirmed = false

        viewModelScope.launch {
            val generated = repository.generateCustomQuiz(topic)
            if (generated != null) {
                // Succeeded!
                aiGeneratedQuiz = generated
            } else {
                // Failed, we will show a localized error in UI or fallback
            }
            isGeneratingAiQuiz = false
        }
    }

    fun generateQuizFromWorksheet(worksheetText: String) {
        isGeneratingAiQuiz = true
        aiGeneratedQuiz = null
        aiQuizAnswerSelectedOption = -1
        aiQuizAnswerConfirmed = false

        viewModelScope.launch {
            val generated = repository.generateQuizFromWorksheet(worksheetText)
            if (generated != null) {
                aiGeneratedQuiz = generated
            } else {
                // If it fails, generate custom quiz as a fallback
                val fallbackText = if (worksheetText.isBlank()) "fuerzas" else worksheetText.take(30)
                aiGeneratedQuiz = repository.generateCustomQuiz(fallbackText)
            }
            isGeneratingAiQuiz = false
        }
    }

    fun handleAiQuizOptionSelected(index: Int) {
        if (!aiQuizAnswerConfirmed) {
            aiQuizAnswerSelectedOption = index
        }
    }

    fun confirmAiQuizAnswer() {
        if (aiQuizAnswerSelectedOption == -1 || aiQuizAnswerConfirmed) return
        aiQuizAnswerConfirmed = true
        val quiz = aiGeneratedQuiz ?: return
        if (aiQuizAnswerSelectedOption == quiz.correctOptionIndex) {
            // Save simple progress for completing AI Quiz
            viewModelScope.launch {
                repository.saveQuizProgress(
                    QuizProgressEntity(
                        topicId = "ai_${System.currentTimeMillis()}",
                        topicName = "Quiz IA: " + quiz.question.take(20) + "...",
                        score = 1,
                        totalQuestions = 1
                    )
                )
            }
        }
    }

    fun resetAiQuiz() {
        aiGeneratedQuiz = null
        aiQuizAnswerSelectedOption = -1
        aiQuizAnswerConfirmed = false
    }

    // --- Interactive Free-text Exercise Actions ---
    fun generateInteractiveExercise(topic: String) {
        isGeneratingExercise = true
        generatedExercise = null
        userExerciseResponse = ""
        evaluationFeedback = null
        activeExerciseTopic = topic.trim()

        viewModelScope.launch {
            val result = repository.generatePhysicsExercise(activeExerciseTopic)
            if (result != null) {
                generatedExercise = result
            } else {
                evaluationFeedback = "No se pudo conectar con la red o procesar el ejercicio de física sobre '$activeExerciseTopic'. Por favor verifica tu API Key de Gemini."
            }
            isGeneratingExercise = false
        }
    }

    fun submitExerciseResponse() {
        val exercise = generatedExercise ?: return
        val responseText = userExerciseResponse.trim()
        if (responseText.isBlank()) return

        isEvaluatingResponse = true
        evaluationFeedback = null

        viewModelScope.launch {
            val fb = repository.evaluateExerciseResponse(exercise, responseText)
            evaluationFeedback = fb
            isEvaluatingResponse = false
            
            // Save simple progress for completing a Free-response Exercise
            repository.saveQuizProgress(
                QuizProgressEntity(
                    topicId = "exercise_${System.currentTimeMillis()}",
                    topicName = "Ejercicio Libre: $activeExerciseTopic",
                    score = 1,
                    totalQuestions = 1
                )
            )
        }
    }

    fun resetExercise() {
        generatedExercise = null
        userExerciseResponse = ""
        evaluationFeedback = null
    }

    fun clearSavedQuizzes() {
        viewModelScope.launch {
            repository.clearQuizProgress()
        }
    }

    // --- Senda Desafíos Control Actions ---
    fun startChallengePathSession(nodeId: String, levelNumber: Int) {
        activeChallengeNodeId = nodeId
        activeChallengeLevelNumber = levelNumber
        currentChallengeExercise = null
        isGeneratingChallengeExercise = true
        lastFailedConcepts = null
        selectedChallengeOptionIndex = -1
        isChallengeAnswerConfirmed = false
        isCorrectChallengeAnswer = false
        currentPortalCorrectAnswers = 0
        
        viewModelScope.launch {
            val result = repository.generateChallengeExercise(nodeId, levelNumber, null, questionIndex = 0)
            if (result != null) {
                currentChallengeExercise = result
            }
            isGeneratingChallengeExercise = false
        }
    }

    fun loadNextChallengeExercise() {
        if (currentPortalCorrectAnswers >= 3) {
            exitChallengeSession()
            return
        }
        val nodeId = activeChallengeNodeId ?: return
        val levelNumber = activeChallengeLevelNumber
        val failed = lastFailedConcepts
        
        currentChallengeExercise = null
        isGeneratingChallengeExercise = true
        selectedChallengeOptionIndex = -1
        isChallengeAnswerConfirmed = false
        isCorrectChallengeAnswer = false
        
        viewModelScope.launch {
            val result = repository.generateChallengeExercise(
                topicId = nodeId,
                targetLevelNumber = levelNumber,
                failedConcept = failed,
                questionIndex = currentPortalCorrectAnswers
            )
            if (result != null) {
                currentChallengeExercise = result
            }
            isGeneratingChallengeExercise = false
        }
    }

    fun handleChallengeOptionSelected(index: Int) {
        if (!isChallengeAnswerConfirmed) {
            selectedChallengeOptionIndex = index
        }
    }

    fun confirmChallengeAnswer() {
        val exercise = currentChallengeExercise ?: return
        if (selectedChallengeOptionIndex == -1 || isChallengeAnswerConfirmed) return
        
        isChallengeAnswerConfirmed = true
        
        if (selectedChallengeOptionIndex == exercise.correctOptionIndex) {
            isCorrectChallengeAnswer = true
            currentPortalCorrectAnswers++
            // Award XP & advance position!
            viewModelScope.launch {
                val currentSettings = settingsState.value ?: UserSettingsEntity()
                val updatedXp = currentSettings.xp + 100
                val updatedSettings = if (currentPortalCorrectAnswers >= 3) {
                    val currentMillis = System.currentTimeMillis()
                    val todayDayIndex = currentMillis / (24L * 60L * 60L * 1000L)
                    val lastDayIndex = currentSettings.lastStreakTimestamp / (24L * 60L * 60L * 1000L)

                    val isSameDay = (todayDayIndex == lastDayIndex) && currentSettings.lastStreakTimestamp != 0L
                    val isNextDay = (todayDayIndex == lastDayIndex + 1)

                    val finalStreak = when {
                        isSameDay -> currentSettings.streakCount
                        isNextDay -> currentSettings.streakCount + 1
                        else -> 1 // Streak broken or first ever portal completed
                    }
                    val finalBest = maxOf(finalStreak, currentSettings.bestStreakCount)

                    // Update local UI state for the daily streak celebration dialog
                    celebrationStreakCount = finalStreak
                    showStreakCelebration = true

                    val settingsWithStreak = currentSettings.copy(
                        streakCount = finalStreak,
                        lastStreakTimestamp = currentMillis,
                        bestStreakCount = finalBest
                    )

                    when (activeChallengeNodeId) {
                        "desafio_1_cinematica" -> settingsWithStreak.copy(xp = updatedXp, pathProgress1 = (settingsWithStreak.pathProgress1 + 1).coerceAtMost(1000))
                        "desafio_2_dinamica" -> settingsWithStreak.copy(xp = updatedXp, pathProgress2 = (settingsWithStreak.pathProgress2 + 1).coerceAtMost(1000))
                        "desafio_3_energia" -> settingsWithStreak.copy(xp = updatedXp, pathProgress3 = (settingsWithStreak.pathProgress3 + 1).coerceAtMost(1000))
                        "desafio_4_gravedad" -> settingsWithStreak.copy(xp = updatedXp, pathProgress4 = (settingsWithStreak.pathProgress4 + 1).coerceAtMost(1000))
                        "desafio_5_electricidad" -> settingsWithStreak.copy(xp = updatedXp, pathProgress5 = (settingsWithStreak.pathProgress5 + 1).coerceAtMost(1000))
                        else -> settingsWithStreak.copy(xp = updatedXp)
                    }
                } else {
                    currentSettings.copy(xp = updatedXp)
                }
                repository.saveSettings(updatedSettings)
                lastFailedConcepts = null // Clear remedial requirement on correctness
            }
        } else {
            isCorrectChallengeAnswer = false
            // Mark for remediation!
            lastFailedConcepts = exercise.conceptsTested
        }
    }

    fun exitChallengeSession() {
        activeChallengeNodeId = null
        currentChallengeExercise = null
        isGeneratingChallengeExercise = false
        lastFailedConcepts = null
        selectedChallengeOptionIndex = -1
        isChallengeAnswerConfirmed = false
        isCorrectChallengeAnswer = false
    }
}

data class DuelQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

val duelQuestionsPool = mapOf(
    "Cinemática y Movimiento" to listOf(
        DuelQuestion(1, "¿Qué describe el MRU (Movimiento Rectilíneo Uniforme)?", listOf("Velocidad constante y aceleración nula", "Velocidad constante y trayectoria circular", "Velocidad continuamente variable", "Aceleración constante positiva"), 0, "En el MRU, la velocidad permanece constante y no hay cambio de dirección ni de aceleración."),
        DuelQuestion(2, "Si un coche avanza a 20 m/s constante por 5 segundos, ¿cuántos metros recorre?", listOf("4 metros", "100 metros", "80 metros", "15 metros"), 1, "Distancia = velocidad * tiempo. 20 * 5 = 100 metros."),
        DuelQuestion(3, "En el tiro parabólico, ¿cuál aceleración actúa verticalmente?", listOf("La aceleración centrípeta", "Aceleración de rozamiento de aire", "La gravedad (-9.8 m/s²)", "Aceleración tangencial"), 2, "La aceleración de la gravedad actúa únicamente en sentido vertical."),
        DuelQuestion(4, "¿Cuál es la unidad de velocidad en el Sistema Internacional?", listOf("km/h", "m/s²", "m/s", "cm/s"), 2, "La unidad básica de velocidad en el SI es metros por segundo (m/s)."),
        DuelQuestion(5, "Si un objeto frena hasta detenerse, su aceleración es:", listOf("Positiva", "Nula", "Negativa (desaceleración)", "Infinitamente grande"), 2, "Frenar implica disminuir la rapidez, por lo que la aceleración tiene sentido contrario a la velocidad (negativa).")
    ),
    "Fuerzas y Dinámica" to listOf(
        DuelQuestion(6, "De acuerdo a la segunda ley de Newton, Fuerza es igual a:", listOf("Masa por Aceleración (F=m*a)", "Energía por Tiempo", "Masa dividida por Gravedad", "Trabajo por Distancia"), 0, "La Segunda Ley de Newton establece formalmente que Fuerza = masa * aceleración."),
        DuelQuestion(7, "La fuerza que se opone al deslizamiento de una superficie sobre otra se llama:", listOf("Fuerza Normal", "Fuerza de Tensión", "Fuerza Centrípeta", "Fuerza de Rozamiento (Fricción)"), 3, "La fuerza de fricción o rozamiento actúa de forma opuesta al deslizamiento."),
        DuelQuestion(8, "¿Cuál de los siguientes científicos formuló las tres leyes fundamentales del movimiento?", listOf("Albert Einstein", "Marie Curie", "Isaac Newton", "Galileo Galilei"), 2, "Sir Isaac Newton publicó las tres leyes fundamentales en sus Principia."),
        DuelQuestion(9, "Si la fuerza neta que actúa sobre un cuerpo es cero, el cuerpo estará en:", listOf("Movimiento Circular Uniforme", "Caída Libre vertical", "Reposo o velocidad constante (Equilibrio)", "Aceleración Máxima"), 2, "De acuerdo al principio de inercia (1ª ley), reposo o MRU."),
        DuelQuestion(10, "El peso de un objeto de 10 kg en la Tierra (gravedad = 9.8 m/s²) es aproximadamente:", listOf("98 Newtons", "10 Newtons", "9.8 Newtons", "100 Newtons"), 0, "Peso = masa * gravedad = 10 * 9.8 = 98 N.")
    ),
    "Energía y Trabajo" to listOf(
        DuelQuestion(11, "¿En qué unidad del SI se mide el Trabajo y la Energía?", listOf("Watts (W)", "Newtons (N)", "Joules (J)", "Pascal (Pa)"), 2, "Tanto el trabajo como la energía mecánica se miden formalmente en Joules."),
        DuelQuestion(12, "Un cuerpo de 2 kg que está a 5 m de altura posee una Energía Potencial de (g = 10 m/s²):", listOf("10 Joules", "100 Joules", "50 Joules", "20 Joules"), 1, "Energía Potencial = m * g * h = 2 * 10 * 5 = 100 J."),
        DuelQuestion(13, "La energía asociada al estado de movimiento de un cuerpo se llama:", listOf("Energía Potencial Gravitatoria", "Energía Cinética", "Energía Interna Térmica", "Energía Elástica"), 1, "La Energía Cinética se deriva directamente del movimiento y velocidad: Ec = 0.5 * m * v²."),
        DuelQuestion(14, "¿Qué principio establece que la energía no se crea ni se destruye, solo se transforma?", listOf("Principio de Pascal", "Ley de Newton de Acción-Reacción", "Ley de Conservación de la Energía", "Teorema de Arquímedes"), 2, "La Ley de Conservación de la Energía indica que la energía permanece constante."),
        DuelQuestion(15, "El trabajo mecánico es positivo cuando la fuerza aplicada y el desplazamiento van en:", listOf("Direcciones contrarias", "Misma dirección y sentido", "Direcciones perpendiculares (90°)", "Trayectorias curvas distintas"), 1, "El trabajo es positivo si la fuerza aplicada favorece el movimiento en la misma dirección.")
    ),
    "Termodinámica" to listOf(
        DuelQuestion(16, "¿Qué ley termodinámica establece que el calor fluye de forma espontánea de un cuerpo más caliente a uno más frío?", listOf("La ley cero", "La primera ley", "La segunda ley", "La tercera ley"), 2, "La Segunda Ley prohíbe el paso espontáneo de calor de frío a caliente."),
        DuelQuestion(17, "Unidad de temperatura absoluta en el Sistema Internacional:", listOf("Grados Celsius (°C)", "Kelvin (K)", "Grados Fahrenheit (°F)", "Grados Réaumur"), 1, "La temperatura absoluta se expresa directamente en Kelvin (K)."),
        DuelQuestion(18, "¿Cómo se llama la transferencia de calor por movimiento macroscópico de masas de fluidos?", listOf("Conducción cuántica", "Radiación térmica", "Convección", "Aislación estática"), 2, "La convección se produce típicamente en líquidos y gases al calentarse y moverse."),
        DuelQuestion(19, "El punto de congelación oficial del agua pura en grados Kelvin es aproximadamente:", listOf("0 K", "100 K", "273 K", "373 K"), 2, "0°C equivale exactamente a unos 273.15 Kelvin."),
        DuelQuestion(20, "Si un gas se expande realizando un trabajo sin intercambiar calor con el exterior, el proceso es:", listOf("Isotérmico", "Isobárico", "Isocórico", "Adiabático"), 3, "Un proceso adiabático ocurre sin que haya transferencia neta de calor (Q = 0).")
    )
)
