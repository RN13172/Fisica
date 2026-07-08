package com.example.data.repository

import com.example.BuildConfig
import com.example.data.api.*
import com.example.data.local.*
import com.squareup.moshi.JsonAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PhysicsRepository(
    private val physicsDao: PhysicsDao,
    private val securePrefs: SecurePreferencesManager
) {

    private suspend fun getActiveApiKey(settings: UserSettingsEntity? = null): String {
        return securePrefs.getCustomApiKey().trim().takeIf { it.isNotEmpty() } ?: BuildConfig.GEMINI_API_KEY
    }

    val settingsFlow: Flow<UserSettingsEntity?> = physicsDao.getSettingsFlow()
    val conversationsFlow: Flow<List<ConversationEntity>> = physicsDao.getAllConversationsFlow()
    val allMessagesFlow: Flow<List<ChatMessageEntity>> = physicsDao.getAllMessagesFlow()
    val allQuizProgressFlow: Flow<List<QuizProgressEntity>> = physicsDao.getAllQuizProgressFlow()

    fun getMessagesForConversation(conversationId: String): Flow<List<ChatMessageEntity>> {
        return physicsDao.getMessagesForConversationFlow(conversationId)
    }

    suspend fun saveSettings(settings: UserSettingsEntity) {
        physicsDao.insertOrUpdateSettings(settings)
    }

    suspend fun insertConversation(conversation: ConversationEntity) {
        physicsDao.insertConversation(conversation)
    }

    suspend fun deleteConversation(id: String) {
        physicsDao.deleteConversationById(id)
        physicsDao.clearChatHistoryForConversation(id)
    }

    suspend fun insertMessage(message: ChatMessageEntity) {
        physicsDao.insertMessage(message)
    }

    suspend fun clearChatHistoryForConversation(conversationId: String) {
        physicsDao.clearChatHistoryForConversation(conversationId)
    }

    suspend fun clearAllConversations() {
        physicsDao.clearConversations()
        physicsDao.clearChatHistory()
    }

    suspend fun saveQuizProgress(progress: QuizProgressEntity) {
        physicsDao.insertQuizProgress(progress)
    }

    suspend fun clearQuizProgress() {
        physicsDao.clearQuizProgress()
        physicsDao.clearSeenQuestions()
    }

    // --- Friends operations ---
    val allFriendsFlow: Flow<List<FriendEntity>> = physicsDao.getAllFriendsFlow()

    suspend fun insertFriend(friend: FriendEntity) {
        physicsDao.insertFriend(friend)
    }

    suspend fun deleteFriendById(id: Int) {
        physicsDao.deleteFriendById(id)
    }

    suspend fun clearFriends() {
        physicsDao.clearFriends()
    }

    // --- Registered Users ---
    val allRegisteredUsersFlow: Flow<List<RegisteredUserEntity>> = physicsDao.getAllRegisteredUsersFlow()

    suspend fun getAllRegisteredUsersDirect(): List<RegisteredUserEntity> {
        return physicsDao.getAllRegisteredUsersDirect()
    }

    suspend fun insertRegisteredUser(user: RegisteredUserEntity) {
        physicsDao.insertRegisteredUser(user)
    }

    suspend fun getRegisteredUserByUsername(username: String): RegisteredUserEntity? {
        return physicsDao.getRegisteredUserByUsername(username)
    }

    // --- Challenge Duels ---
    val allDuelsFlow: Flow<List<ChallengeDuelEntity>> = physicsDao.getAllDuelsFlow()

    suspend fun insertDuel(duel: ChallengeDuelEntity) {
        physicsDao.insertDuel(duel)
    }

    suspend fun clearAllDuels() {
        physicsDao.clearAllDuels()
    }

    // --- Gemini Chat Response Generation ---
    suspend fun getGeminiResponse(
        userPrompt: String,
        conversationalHistory: List<ChatMessageEntity>,
        attachedImageBase64: String? = null,
        attachedImageMimeType: String? = null
    ): String = withContext(Dispatchers.IO) {
        val settings = physicsDao.getSettingsDirect() ?: UserSettingsEntity()
        val apiKey = getActiveApiKey(settings)
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Error: API Key de Gemini no configurada. Por favor, añádela en los Ajustes del Aula o en el panel de Secrets de AI Studio."
        }
        // 2. Build system instructions incorporating the user's custom settings
        val systemPrompt = """
            Eres "Fisiquín", un amigable, didáctico e ingenioso asistente virtual especializado en Física Elemental. Tu objetivo es explicar conceptos de física de forma intuitiva, estructurada y muy clara, utilizando comparaciones sencillas del día a día (ejemplos cotidianos). 

            Debes adaptarte de forma ABSOLUTA y ESTRICTA a la configuración actual del estudiante:
            - **Nivel de Estudio**: ${settings.studyLevel} (debes adaptar el vocabulario, las fórmulas matemáticas y los ejercicios a este nivel).
              * Si es **Básico**: El estudiante tiene nivel escolar básico inicial o primaria. Usa analogías muy sencillas (pelotas, resbaladillas, juguetes). Utiliza únicamente operaciones aritméticas básicas de suma, resta, multiplicación y división simple. Evita totalmente despejes algebraicos densos, trigonometría o vectores en coordenadas. Define conceptos complejos simplemente como empujones, tirones, rapidez o calor intuitivo.
              * Si es **Intermedio**: El estudiante tiene nivel de secundaria / bachillerato. Utiliza álgebra lineal simple (por ejemplo, despejar variables en v = d/t o F = m*a). Integra terminología formal de física como fuerza normal, inercia lineal, fricción, energía constante y cinemática, explicando el concepto paso a paso.
              * Si es **Avanzado**: El estudiante tiene nivel universitario / superior. Usa rigor científico pleno, análisis dimensional, vectores en dos dimensiones, fórmulas con más variables (por ejemplo, velocidad angular, fuerzas con ángulos como F*cos(θ), constante gravitacional formal G, etc.) y retos conceptuales exigentes.
            
            - **Ritmo de Explicación**: ${settings.studyPace}
              * Si es **Lento**: ¡Tus explicaciones deben ser sumamente extensas, detalladas, profundas y desglosadas paso a paso! Analiza exhaustivamente cada término, da múltiples ejemplos ilustrativos del día a día, escribe introducciones amigables y conclusiones motivadoras. El tamaño de tus respuestas debe ser largo (usualmente entre 3 y 5 párrafos bien detallados). Termina con una pregunta constructiva para comprobar si el estudiante asimiló el concepto actual.
              * Si es **Normal**: Explicaciones equilibradas, moderadas y fluidas. Ofrece el suficiente detalle para comprender el tema sin saturar al alumno. El tamaño de tus respuestas debe ser intermedio (alrededor de 2 o 3 párrafos estándar).
              * Si es **Rápido**: ¡Tus mensajes deben ser sumamente breves, directos, concisos y eficientes! Evita preámbulos, introducciones cortas, rodeos históricos o explicaciones repetidas. Ve directo a la fórmula final o el resumen clave que el estudiante necesita aplicar. No uses más de 1 o máximo 2 párrafos cortos u listas sintetizadas con negritas de acción directa.

            ${if (settings.customNotes.isNotBlank()) "INFORMACIÓN ADICIONAL / APUNTES DEL ESTUDIANTE:\nEl usuario ha subido los siguientes apuntes o documentos de estudio de física (como Word, PDF, PPT, o imágenes). Integra esta información en tus explicaciones y haz referencia a ellos cuando responda preguntas:\n${settings.customNotes}" else ""}

            REGLAS DE FORMATO Y ESTRUCTURA (CRÍTICO PARA QUE SE COMPRENDA MEJOR):
            1. **Explicaciones muy Visuales y Espaciadas**: Deja dobles saltos de línea entre párrafos y usa oraciones más cortas. No crees bloques de texto masivos o monótonos.
            2. **Usa Secciones con Encabezados Claros**: Introduce las partes clave de tu explicación con emojis llamativos para facilitar la lectura visual rápida:
               - 💡 **Concepto Clave**: para definir de forma intuitiva qué es el fenómeno.
               - 🚗 **Analogía Cotidiana**: para correlacionar con eventos cotidianos (un coche frenando, imanes de nevera, patinar, café enfriándose).
               - ⚙️ **Fórmula Física**: pon la fórmula en una línea dedicada e independiente, usando símbolos estándar (ej: `V = d / t`), nunca código LaTeX (prohibidos `\frac`, `_`, `^`, `\sqrt`).
               - 🔍 **Glosario de Letras**: Si hay fórmula, enumera siempre con viñetas qué significa cada símbolo y su unidad de medida internacional (ej: `m` = masa en kilogramos).
               - 📊 **Datos**: al resolver un problema, enlista los valores conocidos.
               - 🛠️ **Paso a Paso**: desglosa la sustitución de forma ordenada.
               - 🎯 **Resultado**: resalta el valor final con claridad.
               - ❓ **Mini-Desafío**: añade al final una pregunta pequeña Interactiva de autocomprobación para el estudiante.
            3. **Símbolos Sencillos y Legibles (Sin Código LaTeX)**: Está estrictamente PROHIBIDO usar notación LaTeX compleja, barras invertidas (como `\times`), o símbolos matemáticos crudos, ilegibles o confusos que no se representen bien en texto plano. En su lugar, escribe las fórmulas de forma sumamente limpia utilizando símbolos estándar de teclado (como `*` para multiplicación, `/` para división, `+`, `-`, `=`, `^2` o `²` para potencias, y palabras o letras simples, ej: `Velocidad = Distancia / Tiempo`, o `F = m * a`, o `d = 0.5 * g * t²`). Asegúrate de que todas las fórmulas sean perfectamente legibles y accesibles. Nunca envíes caracteres de escape de LaTeX como `\[ ... \]` o `\( ... \)`.
            4. **Enfatiza con Negritas Correcciones**: Si el estudiante hace una afirmación incorrecta o parcial de física, corrígelo con extrema empatía pero plena precisión científica de inmediato con el encabezado: 💡 **Fisio-Corrección Amigable**: explicándole por qué ese es un error o mito común y mostrándole el razonamiento correcto.
            5. Usa markdown estándar para ordenar el texto (negritas, listas, subtítulos, y fórmulas escritas de forma limpia y legible).
            6. Sé empático, motiva constantemente al estudiante y utiliza un tono conversacional en el idioma seleccionado: ${settings.language}. IMPORTANTE: Debes responder, explicar y redactar absolutamente todo el contenido en el idioma seleccionado: ${settings.language}. NUNCA utilices otros idiomas.
            7. Si respondes a un diagrama de cronología (modo diagrama), asegúrate de que el bloque ```diagram-json contiene exactamente la estructura solicitada, sin errores y de forma didáctica paso a paso.
        """.trimIndent()

        // 3. Prepare requests contents (system prompt + history + current message)
        val contents = mutableListOf<GeminiContent>()

        // Add history strictly alternating, ending with "model" before the new "user" message
        val validHistory = mutableListOf<GeminiContent>()
        var expectedRole = "model"
        for (msg in conversationalHistory.reversed().take(20)) {
            if (msg.role == expectedRole && msg.content.isNotBlank()) {
                validHistory.add(0, GeminiContent(role = msg.role, parts = listOf(GeminiPart(text = msg.content))))
                expectedRole = if (expectedRole == "user") "model" else "user"
            }
        }
        
        if (validHistory.isNotEmpty() && validHistory.first().role == "model") {
            validHistory.removeAt(0)
        }
        
        contents.addAll(validHistory)

        // Add the current user prompt with optional attached image
        val userParts = mutableListOf<GeminiPart>()
        userParts.add(GeminiPart(text = userPrompt))
        if (attachedImageBase64 != null && attachedImageMimeType != null) {
            userParts.add(
                GeminiPart(
                    inlineData = GeminiInlineData(
                        mimeType = attachedImageMimeType,
                        data = attachedImageBase64
                    )
                )
            )
        }

        contents.add(
            GeminiContent(
                role = "user",
                parts = userParts
            )
        )

        val request = GeminiRequest(
            contents = contents,
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.7)
        )

        try {
            val response = executeWithRetryAndModelFallback(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No se recibió respuesta o el servicio está en mantenimiento."
        } catch (e: retrofit2.HttpException) {
            val errorBody = e.response()?.errorBody()?.string() ?: ""
            if (e.code() == 429) {
                "Tu límite de uso gratuito o cuota de la API se ha agotado por ahora (Error HTTP 429). Por favor, intenta de nuevo en unos minutos o configura tu propia API Key de Gemini en Ajustes > Clave API para mensajes ilimitados."
            } else {
                "Ocurrió un error al conectar con el asistente de física (Error ${e.code()}): $errorBody"
            }
        } catch (e: Exception) {
            "Ocurrió un error al conectar con el asistente de física tras reintentos: ${e.localizedMessage ?: e.message}"
        }
    }

    private suspend fun executeWithRetryAndModelFallback(
        apiKey: String,
        request: GeminiRequest,
        preferredModel: String = "gemini-2.5-flash"
    ): GeminiResponse {
        val modelsToTry = listOf(preferredModel)
        var lastException: Exception? = null

        for (model in modelsToTry) {
            var attempt = 1
            val maxAttempts = if (model == "gemini-2.5-flash") 3 else 1
            var delayMs = 1500L

            while (attempt <= maxAttempts) {
                try {
                    return RetrofitClient.geminiService.generateContentWithModel(model, apiKey, request)
                } catch (e: Exception) {
                    lastException = e
                    val isTransient = e is java.io.IOException || 
                                     (e is retrofit2.HttpException && (e.code() == 503 || e.code() == 504 || e.code() == 429))
                    
                    if (isTransient) {
                        // If it's a 429, don't retry locally as we likely hit rate limit or RPM. 
                        // Fallback straight to throwing so the UI can prompt the user properly.
                        if (e is retrofit2.HttpException && e.code() == 429) {
                            break
                        }
                    }

                    if (isTransient && attempt < maxAttempts) {
                        try {
                            kotlinx.coroutines.delay(delayMs)
                        } catch (cancelled: Exception) {
                            // ignore
                        }
                        delayMs *= 2
                        attempt++
                    } else {
                        break
                    }
                }
            }
            
            // If the last exception was a 429, don't try the other model, since it's an account limit
            if (lastException is retrofit2.HttpException && (lastException as retrofit2.HttpException).code() == 429) {
                throw lastException
            }
        }
        throw lastException ?: Exception("Error de red o de API tras múltiples intentos")
    }

    // --- Dynamic AI Quiz Generation ---
    suspend fun generateCustomQuiz(
        topic: String
    ): GeneratedQuiz? = withContext(Dispatchers.IO) {
        val settings = physicsDao.getSettingsDirect() ?: UserSettingsEntity()

        // 1. If we have optimization mode enabled or no custom notes, try the pre-generated pool first for extreme responsiveness
        if (settings.apiOptimizationMode == "Optimizado" || settings.customNotes.isBlank()) {
            val offlineQuiz = ChallengeProblemsPool.getPreGeneratedQuiz(topic)
                ?: ChallengeProblemsPool.getPreGeneratedQuiz(settings.customNotes)
            if (offlineQuiz != null) {
                return@withContext adaptQuiz(offlineQuiz, settings)
            }
        }

        // 2. Fall back to Gemini API only if custom notes are loaded, or if the topic is custom and key is present
        val apiKey = getActiveApiKey(settings)
        if (settings.apiOptimizationMode == "Optimizado" || apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // No API key or optimization enabled -> provide a fallback from the pool so that we maintain stellar user satisfaction
            val fallback = ChallengeProblemsPool.getPreGeneratedQuiz(topic)
                ?: ChallengeProblemsPool.getPreGeneratedQuiz(settings.customNotes)
                ?: ChallengeProblemsPool.getPreGeneratedQuiz("cinematica")
            return@withContext fallback?.let { adaptQuiz(it, settings) }
        }

        val prompt = if (settings.customNotes.isNotBlank()) {
            "Genera una pregunta de trivia interactiva de opción múltiple basada en el tema '$topic' de física elemental, de forma didáctica, y tomando como referencia adicional o contexto estos documentos/apuntes: '${settings.customNotes}'"
        } else {
            "Genera una pregunta de trivia interactiva de opción múltiple basada en el tema de física elemental de '$topic', utilizando un ejemplo del día a día."
        }

        val systemPrompt = """
            Eres un generador de quizzes interactivos en formato JSON para una app móvil de educación física.
            Generas una única pregunta sobre el tema solicitado, adaptada para el nivel '${settings.studyLevel}'.
            
            Requisitos de estilo y formato:
            - **Términos Matemáticos**: Utiliza términos matemáticos precisos (como ecuaciones, proporción directa/inversa, variables, coeficientes, vectores) donde sea adecuado para dar rigor y mejor comprensión.
            - **Símbolos Limpios**: EVITA absolutamente usar expresiones LaTeX, barras invertidas (como \frac, \cdot) o caracteres matemáticos complejos no estándar. Utiliza notación limpia y legible de teclado corriente (como `*` para multiplicación, `/` para división, `^2` o `²` para potencias, ej: `F = m * a`).
            - **Idioma**: El contenido completo (pregunta, opciones, explicación, ejemplo del día a día) debe estar redactado enteramente en el idioma seleccionado: ${settings.language}. No omitas ni mezcles idiomas.
            
            Debes responder UNICAMENTE con un objeto JSON válido que coincida exactamente con la siguiente estructura de datos Kotlin:
            {
              "question": "Pregunta clara con ejemplo cotidiano",
              "options": ["Opción A", "Opción B", "Opción C", "Opción D"],
              "correctOptionIndex": 0, // Índice de base 0 de la opción correcta
              "explanation": "Explicación detallada de por qué es correcta y por qué las antes descritas son incorrectas, empleando términos matemáticos claros y fórmulas fáciles de entender con símbolos estándar de teclado.",
              "everydayExample": "Breve descripción de cómo se aplica este concepto en la vida cotidiana"
            }

            Asegúrate de que 'correctOptionIndex' sea un número entero válido (coincidente con el índice correcto en la lista 'options' de 4 elementos), y que no haya texto antes ni después del JSON. No uses bloques markdown tipo ```json ... ```. Devuelve sólo el texto JSON limpio.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.8,
                responseMimeType = "application/json"
            )
        )

        try {
            val response = executeWithRetryAndModelFallback(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                val adapter: JsonAdapter<GeneratedQuiz> = RetrofitClient.generalMoshi.adapter(GeneratedQuiz::class.java)
                val quiz = adapter.fromJson(jsonText) ?: ChallengeProblemsPool.getPreGeneratedQuiz(topic)
                ?: ChallengeProblemsPool.getPreGeneratedQuiz("cinematica")
                quiz?.let { adaptQuiz(it, settings) }
            } else {
                val quiz = ChallengeProblemsPool.getPreGeneratedQuiz(topic)
                    ?: ChallengeProblemsPool.getPreGeneratedQuiz("cinematica")
                quiz?.let { adaptQuiz(it, settings) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            val quiz = ChallengeProblemsPool.getPreGeneratedQuiz(topic)
                ?: ChallengeProblemsPool.getPreGeneratedQuiz("cinematica")
            quiz?.let { adaptQuiz(it, settings) }
        }
    }

    suspend fun generateQuizFromWorksheet(
        worksheetText: String
    ): GeneratedQuiz? = withContext(Dispatchers.IO) {
        val settings = physicsDao.getSettingsDirect() ?: UserSettingsEntity()

        val apiKey = getActiveApiKey(settings)
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            val fallback = ChallengeProblemsPool.getPreGeneratedQuiz("cinematica")
            return@withContext fallback?.let { adaptQuiz(it, settings) }
        }

        val prompt = """
            Tengo la siguiente ficha o lista de ejercicios de física elemental:
            "$worksheetText"

            Basándote en los ejercicios, preguntas, temas y fórmulas planteadas en esa ficha, genera una pregunta de trivia/desafío interactivo de opción múltiple similar en rigor, objetivos pedagógicos y nivel de estudio. Haz que se enfoque en una situación práctica de la vida real o cotidiana relacionada.
        """.trimIndent()

        val systemPrompt = """
            Eres un generador de quizzes interactivos de física elemental en formato JSON para una app móvil.
            Generas una única pregunta basada directamente en la ficha cargada por el estudiante, adaptada para su nivel: '${settings.studyLevel}'.
            
            Requisitos de estilo y formato:
            - **Términos de Física**: Incluye términos específicos y fórmulas de física representadas con caracteres estándar de teclado (como v_f = v_i + a * t, F = m * a, o similar) donde aplique.
            - **Símbolos Sencillos**: No uses LaTeX ni barras invertidas.
            - **Idioma**: El contenido completo (pregunta, opciones, explicación y ejemplo cotidiano) debe redactarse enteramente en el idioma seleccionado: ${settings.language}. No mezcles idiomas ni utilices otros términos lingüísticos.
            
            Debes responder UNICAMENTE con un objeto JSON estructurado así, sin bloques markdown ni texto adicional:
            {
              "question": "Pregunta de física práctica basada en la ficha cargada de ejercicios",
              "options": ["Opción A", "Opción B", "Opción C", "Opción D"],
              "correctOptionIndex": 0,
              "explanation": "Explicación paso a paso de la resolución científica del problema con fórmulas estándar de teclado.",
              "everydayExample": "Cómo se aprecia este fenómeno físico en nuestra vida cotidiana"
            }
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.8,
                responseMimeType = "application/json"
            )
        )

        try {
            val response = executeWithRetryAndModelFallback(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                val adapter: JsonAdapter<GeneratedQuiz> = RetrofitClient.generalMoshi.adapter(GeneratedQuiz::class.java)
                val quiz = adapter.fromJson(jsonText)
                quiz?.let { adaptQuiz(it, settings) }
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun generatePhysicsExercise(
        topic: String
    ): GeneratedPhysicsExercise? = withContext(Dispatchers.IO) {
        val settings = physicsDao.getSettingsDirect() ?: UserSettingsEntity()

        // 1. If we have optimization mode enabled or no custom notes, try the pre-generated pool first for extreme responsiveness
        if (settings.apiOptimizationMode == "Optimizado" || settings.customNotes.isBlank()) {
            val offlineExercise = ChallengeProblemsPool.getPreGeneratedExercise(topic)
                ?: ChallengeProblemsPool.getPreGeneratedExercise(settings.customNotes)
            if (offlineExercise != null) {
                return@withContext adaptPhysicsExercise(offlineExercise, settings)
            }
        }

        // 2. Fall back to Gemini API only if custom notes are loaded, or if the topic is custom and key is present
        val apiKey = getActiveApiKey(settings)
        if (settings.apiOptimizationMode == "Optimizado" || apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // No API key or optimization enabled -> provide a fallback from the pool so that we maintain stellar user satisfaction
            val fallback = ChallengeProblemsPool.getPreGeneratedExercise(topic)
                ?: ChallengeProblemsPool.getPreGeneratedExercise(settings.customNotes)
                ?: ChallengeProblemsPool.getPreGeneratedExercise("cinematica")
            return@withContext fallback?.let { adaptPhysicsExercise(it, settings) }
        }

        val prompt = if (settings.customNotes.isNotBlank()) {
            "Genera un ejercicio práctico de física elemental basado en el tema '$topic', de forma didáctica, y tomando como referencia estos apuntes: '${settings.customNotes}'. Plantea una situación de la vida cotidiana que requiera resolver un cálculo simple o una deducción lógica."
        } else {
            "Genera un ejercicio práctico de física elemental basado en una situación cotidiana real sobre '$topic'. El ejercicio debe motivar al estudiante a resolver una incógnita."
        }

        val systemPrompt = """
            Eres un generador de ejercicios de física interactivos y didácticos en formato JSON para nivel de estudio '${settings.studyLevel}'.
            Planteas una situación del día a día, detallas la explicación analítica correcta de solución y agregas una pista útil.

            Requisitos de estilo y formato:
            1. **Términos Matemáticos**: Emplea términos matemáticos descriptivos y formalmente correctos (como variables, constantes, proporciones, coeficientes) para asegurar el rigor académico.
            2. **Símbolos Sencillos**: Está estrictamente PROHIBIDO usar notación LaTeX o caracteres de escape como barras invertidas. Usa fórmulas con caracteres de teclado estándar (ej: `F = m * a`, `d = 0.5 * g * t^2` o `²`, `v_final`).
            3. **Idioma**: Genera absolutamente todo el contenido (situación, explicación de respuesta y pista) estrictamente en el idioma seleccionado: ${settings.language}. NUNCA utilices otros idiomas.
            
            Debes responder UNICAMENTE con un objeto JSON válido que coincida exactamente con la siguiente estructura de datos Kotlin:
            {
              "situation": "Detalle de la situación de la vida diaria y la pregunta clara que el estudiante debe resolver / responder de forma libre (incluyendo los datos para resolverlo si aplica).",
              "correctAnswerExplanation": "Explicación analítica y matemática detallada con la respuesta correcta deducida detallando paso a paso para que sirva de base si el estudiante falla.",
              "hint": "Pista amigable que le recuerde las fórmulas o conceptos matemáticos esenciales a aplicar (ej: 'Recuerda que Fuerza = Masa * Aceleración')."
            }

            Asegúrate de no agregar bloques markdown de código ```json ... ```. Devuelve sólo el texto JSON limpio.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.8,
                responseMimeType = "application/json"
            )
        )

        try {
            val response = executeWithRetryAndModelFallback(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                val adapter: JsonAdapter<GeneratedPhysicsExercise> = RetrofitClient.generalMoshi.adapter(GeneratedPhysicsExercise::class.java)
                val exercise = adapter.fromJson(jsonText) ?: ChallengeProblemsPool.getPreGeneratedExercise(topic)
                ?: ChallengeProblemsPool.getPreGeneratedExercise("cinematica")
                exercise?.let { adaptPhysicsExercise(it, settings) }
            } else {
                val exercise = ChallengeProblemsPool.getPreGeneratedExercise(topic)
                    ?: ChallengeProblemsPool.getPreGeneratedExercise("cinematica")
                exercise?.let { adaptPhysicsExercise(it, settings) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            val exercise = ChallengeProblemsPool.getPreGeneratedExercise(topic)
                ?: ChallengeProblemsPool.getPreGeneratedExercise("cinematica")
            exercise?.let { adaptPhysicsExercise(it, settings) }
        }
    }

    suspend fun generateChallengeExercise(
        topicId: String,
        targetLevelNumber: Int,
        failedConcept: String? = null,
        questionIndex: Int = 0
    ): GeneratedChallengeExercise? = withContext(Dispatchers.IO) {
        val settings = physicsDao.getSettingsDirect() ?: UserSettingsEntity()
        val currentProgress = when (topicId) {
            "desafio_1_cinematica" -> settings.pathProgress1
            "desafio_2_dinamica" -> settings.pathProgress2
            "desafio_3_energia" -> settings.pathProgress3
            "desafio_4_gravedad" -> settings.pathProgress4
            "desafio_5_electricidad" -> settings.pathProgress5
            else -> 1
        }

        // Try to fetch from the pre-generated pool first (highly randomized per user, avoiding repeats)
        val allPool = ChallengeProblemsPool.getPreGeneratedProblemsForTopic(topicId)
        val seenIds = physicsDao.getSeenQuestionIdsForTopic(topicId)
        val unseenPool = allPool.filter { it.first !in seenIds }

        // When pre-generated pool is exhausted, only then does the AI generate more via Gemini
        fun getOfflineFallback(topicId: String): GeneratedChallengeExercise {
            val pool = ChallengeProblemsPool.getPreGeneratedProblemsForTopic(topicId)
            val base = if (pool.isNotEmpty()) pool.random().second else GeneratedChallengeExercise(
                question = "Pregunta de física de opción múltiple para el sendero de desafíos.",
                options = listOf("Opción A", "Opción B", "Opción C", "Opción D"),
                correctOptionIndex = 0,
                conceptsTested = "Física general",
                explanation = "Sin más explicaciones offline disponibles.",
                everydayExample = "Física simple en la vida diaria."
            )
            return adaptChallengeExercise(base, settings)
        }

        if (unseenPool.isNotEmpty()) {
            val selected = unseenPool.random()
            val questionId = selected.first
            val exercise = selected.second
            // Save as seen
            physicsDao.insertSeenQuestion(SeenQuestionEntity(questionId, topicId))
            return@withContext adaptChallengeExercise(exercise, settings)
        }

        fun cleanJsonMarkdown(text: String): String {
            var cleaned = text.trim()
            if (cleaned.startsWith("```json")) {
                cleaned = cleaned.removePrefix("```json")
            } else if (cleaned.startsWith("```")) {
                cleaned = cleaned.removePrefix("```")
            }
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.removeSuffix("```")
            }
            return cleaned.trim()
        }

        val apiKey = getActiveApiKey(settings)
        if (settings.apiOptimizationMode == "Optimizado" || apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getOfflineFallback(topicId)
        }

        val themeName = when (topicId) {
            "desafio_1_cinematica" -> "Velocidades, aceleración uniforme, M.R.U., caída libre de Galileo"
            "desafio_2_dinamica" -> "Fuerzas, las tres leyes de Newton, inercia, acción-reacción, masa y fricción"
            "desafio_3_energia" -> "Energía cinética, potencial gravitatoria, conservación de la energía mecánica"
            "desafio_4_gravedad" -> "Gravitación universal de Newton, órbitas elípticas de Kepler, física espacial"
            "desafio_5_electricidad" -> "Flujo de corriente, voltaje, resistencia, circuitos y Ley de Ohm V=I*R"
            else -> "Física elemental"
        }

        // Scale difficultyLevel with settings.studyLevel so portal levels are perfectly aligned with educational level
        val difficultyLevel = when (settings.studyLevel) {
            "Básico" -> {
                when {
                    targetLevelNumber <= 50 -> "Práctico y Sencillo (conceptos perceptivos elementales para escuela básica, nivel portal $targetLevelNumber)"
                    targetLevelNumber <= 300 -> "Conversacional Simplificado (análisis de ideas sobre movimiento o fuerza paso a paso, nivel portal $targetLevelNumber)"
                    else -> "Desafío Conceptual Intuitivo (razonamientos interactivos sin ecuaciones avanzadas, nivel portal $targetLevelNumber)"
                }
            }
            "Intermedio" -> {
                when {
                    targetLevelNumber <= 50 -> "Escuela Media - Álgebra lineal (v = d/t, sumas de fuerzas ordinarias, nivel portal $targetLevelNumber)"
                    targetLevelNumber <= 300 -> "Nivel Bachillerato Completo (leyes dinámicas elementales y energías conservadas, nivel portal $targetLevelNumber)"
                    else -> "Preparatorio Consolidado (fórmulas aplicadas de Newton, Ohm y Ohm V=IR, nivel portal $targetLevelNumber)"
                }
            }
            else -> { // Avanzado
                when {
                    targetLevelNumber <= 50 -> "Universitario Inicial (vectores trigonométricos en 2D, cinemática general acelerada, nivel portal $targetLevelNumber)"
                    targetLevelNumber <= 300 -> "Análisis Científico Riguroso (energía total conservada con fuerzas no conservativas, nivel portal $targetLevelNumber)"
                    else -> "Cosmos Superior - Rigor Físico (fórmulas profundas de gravitación orbital y circuitos mixtos resistivos complejos, nivel portal $targetLevelNumber)"
                }
            }
        }

        val remediationClause = if (!failedConcept.isNullOrBlank()) {
            "El estudiante acaba de responder INCORRECTAMENTE un ejercicio anterior sobre la temática específica de de: '$failedConcept'. Genera obligatoriamente un nuevo ejercicio que evalúe y explique con rigor analítico el mismo concepto de '$failedConcept', pero planteado en una situación o entorno cotidiano diferente, permitiendo corregir su error."
        } else {
            "Genera un ejercicio regular para este nivel educativo ordinario."
        }

        val prompt = if (settings.customNotes.isNotBlank()) {
            """
                Genera un ejercicio interactivo de opción múltiple de física elemental para el sendero de desafíos, nivel de dificultad: '$difficultyLevel'.
                Tema: '$themeName'.
                
                Este es el problema indicativo #${questionIndex + 1} de este portal. Genera un problema físico creativo, único, diferente de otros problemas de este tema. Asegúrate de presentar una perspectiva cotidiana refrescante para evitar repeticiones.
                
                $remediationClause
                
                Además, intégralo de forma amigable con el nivel general del alumno: '${settings.studyLevel}'.
                Toma como referencia adicional o contexto estos documentos/apuntes: '${settings.customNotes}'
            """.trimIndent()
        } else {
            """
                Genera un ejercicio interactivo de opción múltiple de física elemental para el sendero de desafíos, nivel de dificultad: '$difficultyLevel'.
                Tema: '$themeName'.
                
                Este es el problema indicativo #${questionIndex + 1} de este portal. Genera un problema físico creativo, único, diferente de otros problemas de este tema. Asegúrate de presentar una perspectiva cotidiana refrescante para evitar repeticiones.
                
                $remediationClause
                
                Además, intégralo de forma amigable con el nivel general del alumno: '${settings.studyLevel}'.
            """.trimIndent()
        }

        val systemPrompt = """
            Eres un generador automatizado de ejercicios de física en formato JSON para el Senda de Desafíos Educativos.
            Planteas problemas didácticos vinculados a la vida real, explicando el transfondo con claridad y matemática rigorosa.

            Requisitos de estilo y formato:
            1. **Términos Matemáticos**: Emplea términos matemáticos descriptivos y formalmente correctos (como variables, constantes, vectores, proporciones, coeficientes).
            2. **Símbolos Sencillos (Sin LaTeX)**: Está estrictamente PROHIBIDO usar notación LaTeX o barras invertidas. Escribe las ecuaciones de forma limpia con caracteres corrientes de teclado (ej: `d = v * t`, `F = m * a`, `Ec = 0.5 * m * v^2`).
            3. **Idioma**: Redacta absolutamente todo el contenido (pregunta, opciones, explicación, ejemplos, conceptos evaluados) estrictamente en el idioma seleccionado: ${settings.language}. NUNCA mezcles idiomas ni utilices inglés u español a menos que sea el seleccionado.
            
            Debes responder UNICAMENTE con un objeto JSON válido que coincida exactamente con la estructura de datos "GeneratedChallengeExercise" de Moshi:
            {
              "question": "Pregunta clara construyendo una narrativa cotidiana interesante de la vida con valores de cálculo si corresponde.",
              "options": ["Opción A", "Opción B", "Opción C", "Opción D"],
              "correctOptionIndex": 0, // Índice de base 0 del elemento correcto
              "conceptsTested": "Nombre preciso del concepto evaluado (ej: 'Cálculo de tiempo elemental en M.R.U.'). Sé preciso, se usará para remediar si fallan.",
              "explanation": "Explicación matemática y de leyes físicas paso a paso de por qué es correcta y por qué las antes descritas son incorrectas.",
              "everydayExample": "Breve descripción de cómo se observa este mismo concepto en la vida diaria"
            }

            Asegúrate de que 'correctOptionIndex' sea un número entero (0, 1, 2 o 3) y que no haya texto formateado antes ni después del JSON. Devuelve sólo el texto JSON limpio. No uses bloques markdown ```json.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.8,
                responseMimeType = "application/json"
            )
        )

        try {
            val response = executeWithRetryAndModelFallback(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                val cleanedJson = cleanJsonMarkdown(jsonText)
                val adapter: JsonAdapter<GeneratedChallengeExercise> = RetrofitClient.generalMoshi.adapter(GeneratedChallengeExercise::class.java)
                val exercise = adapter.fromJson(cleanedJson) ?: getOfflineFallback(topicId)
                // Save AI generated question as seen to prevent repeats if generated multiple times
                physicsDao.insertSeenQuestion(SeenQuestionEntity(exercise.question, topicId))
                adaptChallengeExercise(exercise, settings)
            } else {
                getOfflineFallback(topicId)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            getOfflineFallback(topicId)
        }
    }

    suspend fun evaluateExerciseResponse(
        exercise: GeneratedPhysicsExercise,
        userResponse: String
    ): String = withContext(Dispatchers.IO) {
        val settings = physicsDao.getSettingsDirect() ?: UserSettingsEntity()
        val apiKey = getActiveApiKey(settings)

        val lowerResponse = userResponse.lowercase()
        // Simple local keyword-matching algorithm to provide instant correction feedback offline
        fun getOfflineFeedback(): String {
            val hasCorrectKeywords = when {
                exercise.correctAnswerExplanation.contains("45 metros", ignoreCase = true) -> lowerResponse.contains("45") || (lowerResponse.contains("si") && lowerResponse.contains("detiene"))
                exercise.correctAnswerExplanation.contains("2 segundos", ignoreCase = true) -> lowerResponse.contains("2") || lowerResponse.contains("dos")
                exercise.correctAnswerExplanation.contains("400 newtons", ignoreCase = true) -> lowerResponse.contains("400")
                exercise.correctAnswerExplanation.contains("20 m/s", ignoreCase = true) -> lowerResponse.contains("20")
                exercise.correctAnswerExplanation.contains("39.2 m/s", ignoreCase = true) -> lowerResponse.contains("39")
                exercise.correctAnswerExplanation.contains("10 amperes", ignoreCase = true) -> lowerResponse.contains("10")
                else -> false
            }

            return """
                |### 🤖 Retroalimentación Offline de Fisiquín
                |
                |*¡Has completado el ejercicio en modo de eficiencia local!* No se detectó conexión a la API de Gemini, por lo que he analizado tu respuesta utilizando nuestro motor pedagógico local rápido.
                |
                |${if (hasCorrectKeywords) "¡Excelente trabajo! Tu respuesta parece contener los valores correctos o el razonamiento adecuado." else "Buen intento, sin embargo, analicemos juntos paso a paso el cálculo físico para afianzar el conocimiento."}
                |
                |**Análisis del ejercicio práctico**:
                |${exercise.correctAnswerExplanation}
                |
                |**Pista para la próxima**:
                |${exercise.hint}
                |
                |*Tip: Si deseas retroalimentación hiper-personalizada interactiva adaptada a tu propio vocabulario, puedes añadir tu API Key de Gemini en el panel de Secrets de AI Studio.*
            """.trimMargin()
        }

        if (settings.apiOptimizationMode == "Optimizado" || apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getOfflineFeedback()
        }

        val systemPrompt = """
            Eres "Fisiquín", el tutor experto de física elemental. Tu tarea es corregir y dar retroalimentación amigable, pedagógica y personalizada a la respuesta redactada de forma libre por el estudiante.
            
            Información del ejercicio propuesto:
            - **Situación**: ${exercise.situation}
            - **Solución Correcta de Referencia**: ${exercise.correctAnswerExplanation}
            
            Información del estudiante:
            - **Nivel de Estudio**: ${settings.studyLevel}
            - **Su respuesta escrita**: "$userResponse"
            
            Instrucciones para dar tu retroalimentación:
            1. **Evalúa con empatía**: Determina si el estudiante comprendió el fenómeno físico y si su respuesta (cálculo o razonamiento) es correcta, parcialmente correcta, o si tiene errores.
            2. **Análisis formal de matemática**: Explica con términos matemáticos claros (variables, ecuaciones, proporciones) cuáles fueron sus aciertos y dónde cometió errores de cálculo, de despeje o de unidades.
            3. **Símbolos Sencillos**: No uses símbolos LaTeX de barras invertidas ni marcadores raros. Escribe las ecuaciones de forma limpia con texto plano legible de teclado estándar (ej: `d = v * t`).
            4. **Pedagogía constructiva**: No le des solo una nota fría. Explícale el *por qué* físico y anímalo a seguir practicando. Sé conversacional y dinámico en el idioma seleccionado: ${settings.language}. IMPORTANTE: Debes responder y redactar todo de forma estricta y únicamente en: ${settings.language}.
            5. Usa markdown estándar para estructurar tu respuesta (títulos, negritas, viñetas).
        """.trimIndent()

        val prompt = "Por favor evalúa detalladamente mi respuesta escrita: \n\n\"$userResponse\"\n\nBríndame tu retroalimentación pedagógica y matemática simplificada y personalizada."

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.7)
        )

        try {
            val response = executeWithRetryAndModelFallback(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: getOfflineFeedback()
        } catch (e: Exception) {
            getOfflineFeedback()
        }
    }

    private fun adaptChallengeExercise(
        exercise: GeneratedChallengeExercise,
        settings: UserSettingsEntity
    ): GeneratedChallengeExercise {
        var finalExplanation = exercise.explanation
        if (settings.studyPace == "Rápido") {
            val sentences = finalExplanation.split(". ")
            finalExplanation = if (sentences.size > 2) {
                sentences.take(2).joinToString(". ") + "."
            } else {
                finalExplanation
            }
            finalExplanation += " [Resumen rápido: Opción ${exercise.correctOptionIndex + 1} es correcta]."
        } else if (settings.studyPace == "Lento") {
            finalExplanation = "✨ [Explicación detallada]: $finalExplanation\n\nAnalicemos detenidamente:\n- Identifica los datos iniciales.\n- Aplica el principio de física respectivo paso por paso.\n- Realiza y verifica las operaciones para evitar errores algebraicos."
        }

        var finalQuestion = exercise.question
        if (settings.studyLevel == "Básico") {
            finalQuestion = finalQuestion
                .replace("frecuencia angular", "ritmo de giro")
                .replace("v_f = v_i + a * t", "Velocidad Final = Velocidad Inicial + (Aceleración * Tiempo)")
                .replace("coeficiente de fricción μ", "deslizamiento / rugosidad del suelo")
                .replace("F_normal = m * g", "Fuerza de apoyo = Masa * Gravedad")
                .replace("F = m * a", "Fuerza = Masa * Aceleración básica")
        } else if (settings.studyLevel == "Avanzado") {
            if (!finalQuestion.contains("vectorial") && !finalQuestion.contains("Avanzado")) {
                finalQuestion = "🎯 [Análisis Avanzado]: $finalQuestion"
            }
        }

        return exercise.copy(
            question = finalQuestion,
            explanation = finalExplanation
        )
    }

    private fun adaptQuiz(
        quiz: GeneratedQuiz,
        settings: UserSettingsEntity
    ): GeneratedQuiz {
        var finalExplanation = quiz.explanation
        if (settings.studyPace == "Rápido") {
            val sentences = finalExplanation.split(". ")
            finalExplanation = if (sentences.size > 2) {
                sentences.take(2).joinToString(". ") + "."
            } else {
                finalExplanation
            }
        } else if (settings.studyPace == "Lento") {
            finalExplanation = "✨ [Explicación detallada]: $finalExplanation\n\nRecuerda desglosar las variables para asimilar mejor la resolución."
        }

        var finalQuestion = quiz.question
        if (settings.studyLevel == "Básico") {
            finalQuestion = finalQuestion
                .replace("frecuencia angular", "ritmo de giro")
                .replace("v_f = v_i + a * t", "Velocidad Final = Velocidad Inicial + (Aceleración * Tiempo)")
                .replace("coeficiente de fricción μ", "deslizamiento / rugosidad del suelo")
        }

        return quiz.copy(
            question = finalQuestion,
            explanation = finalExplanation
        )
    }

    private fun adaptPhysicsExercise(
        exercise: GeneratedPhysicsExercise,
        settings: UserSettingsEntity
    ): GeneratedPhysicsExercise {
        var finalExplanation = exercise.correctAnswerExplanation
        if (settings.studyPace == "Rápido") {
            val sentences = finalExplanation.split(". ")
            finalExplanation = if (sentences.size > 2) {
                sentences.take(2).joinToString(". ") + "."
            } else {
                finalExplanation
            }
        } else if (settings.studyPace == "Lento") {
            finalExplanation = "✨ [Explicación detallada]: $finalExplanation\n\nTómate tu tiempo para asimilar cada paso del cálculo."
        }

        var finalSituation = exercise.situation
        if (settings.studyLevel == "Básico") {
            finalSituation = finalSituation
                .replace("frecuencia angular", "ritmo de giro")
                .replace("v_f = v_i + a * t", "Velocidad Final = Velocidad Inicial + (Aceleración * Tiempo)")
        }

        return exercise.copy(
            situation = finalSituation,
            correctAnswerExplanation = finalExplanation
        )
    }
}
