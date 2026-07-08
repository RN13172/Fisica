package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val studyLevel: String = "Básico", // Básico (Primaria/Midu), Intermedio (Secundaria), Avanzado (Universitario)
    val studyPace: String = "Normal",  // Lento, Normal, Rápido
    val themeMode: String = "Sistema",   // Claro, Oscuro, Sistema (reducción fatiga visual)
    val apiOptimizationMode: String = "Optimizado", // Optimizado (prioriza local/híbrido para ahorrar IA), Directo (siempre solicita online)
    val customNotes: String = "",       // Documentos cargados por el usuario
    val uploadedFileName: String = "",  // Nombre del archivo cargado
    val uploadedFileSize: String = "",   // Tamaño del archivo cargado
    val isLoggedIn: Boolean = false,
    val userEmail: String = "",
    val userName: String = "",
    val customUsername: String = "",           // Added customUsername for user personalization to avoid SQLite collision with userName
    val avatarId: String = "einstein",   // Added avatar selection identifier (einstein, curie, newton, etc.)
    val userPhotoUrl: String = "",
    val language: String = "Español",    // Selected language: Español, English, Português, Français, Deutsch
    val xp: Int = 0,                        // Accumulated experience points (XP)
    val pathProgress1: Int = 1,             // Progress in Level 1 (out of 1000)
    val pathProgress2: Int = 1,             // Progress in Level 2 (out of 1000)
    val pathProgress3: Int = 1,             // Progress in Level 3 (out of 1000)
    val pathProgress4: Int = 1,             // Progress in Level 4 (out of 1000)
    val pathProgress5: Int = 1,             // Progress in Level 5 (out of 1000)
    val streakCount: Int = 0,               // Consecutive days practicing physics
    val lastStreakTimestamp: Long = 0L,     // Milliseconds of last completed portal
    val bestStreakCount: Int = 0            // All-time best practice streak
)

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val username: String,
    val avatarId: String, // e.g. "einstein", "curie", "newton", "tesla", "galileo", "hawking"
    val avatarColor: String, // Custom color in Hex code
    val xp: Int = 120, // Accumulate hypothetical XP
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: String = "default_chat", // Can be used to organize chats by threads
    val role: String, // "user" or "model"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_progress")
data class QuizProgressEntity(
    @PrimaryKey val topicId: String,
    val topicName: String,
    val score: Int,
    val totalQuestions: Int,
    val completed: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "seen_questions")
data class SeenQuestionEntity(
    @PrimaryKey val questionId: String,
    val topicId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "registered_users")
data class RegisteredUserEntity(
    @PrimaryKey val username: String, // e.g. "camila_quarks" (without @)
    val name: String,
    val avatarId: String,
    val avatarColor: String,
    val xp: Int,
    val schoolLevel: String = "Intermedio"
)

@Entity(tableName = "challenge_duels")
data class ChallengeDuelEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val friendUsername: String,
    val friendName: String,
    val topicName: String,
    val status: String, // "Terminado", "Pendiente"
    val yourScore: Int,
    val yourTimeSeconds: Int,
    val friendScore: Int,
    val friendTimeSeconds: Int,
    val winnerName: String, // e.g. "Tú", friendName, or "Empate"
    val timestamp: Long = System.currentTimeMillis()
)
