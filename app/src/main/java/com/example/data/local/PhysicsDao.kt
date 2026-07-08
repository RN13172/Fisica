package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PhysicsDao {
    // --- Settings queries ---
    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    fun getSettingsFlow(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsDirect(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: UserSettingsEntity)

    // --- Conversations queries ---
    @Query("SELECT * FROM conversations ORDER BY timestamp DESC")
    fun getAllConversationsFlow(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations ORDER BY timestamp DESC")
    suspend fun getConversationsDirect(): List<ConversationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity)

    @Query("DELETE FROM conversations WHERE id = :id")
    suspend fun deleteConversationById(id: String)

    @Query("DELETE FROM conversations")
    suspend fun clearConversations()

    // --- Chat messages queries ---
    @Query("SELECT * FROM chat_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getMessagesForConversationFlow(conversationId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    suspend fun getMessagesForConversationDirect(conversationId: String): List<ChatMessageEntity>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessagesFlow(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE conversationId = :conversationId")
    suspend fun clearChatHistoryForConversation(conversationId: String)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()

    // --- Quiz progress queries ---
    @Query("SELECT * FROM quiz_progress ORDER BY timestamp DESC")
    fun getAllQuizProgressFlow(): Flow<List<QuizProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizProgress(progress: QuizProgressEntity)

    @Query("DELETE FROM quiz_progress")
    suspend fun clearQuizProgress()

    // --- Friends queries ---
    @Query("SELECT * FROM friends ORDER BY timestamp DESC")
    fun getAllFriendsFlow(): Flow<List<FriendEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriend(friend: FriendEntity)

    @Query("DELETE FROM friends WHERE id = :id")
    suspend fun deleteFriendById(id: Int)

    @Query("DELETE FROM friends")
    suspend fun clearFriends()

    // --- Seen questions queries ---
    @Query("SELECT questionId FROM seen_questions WHERE topicId = :topicId")
    suspend fun getSeenQuestionIdsForTopic(topicId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeenQuestion(seenQuestion: SeenQuestionEntity)

    @Query("DELETE FROM seen_questions")
    suspend fun clearSeenQuestions()

    // --- Registered Users queries ---
    @Query("SELECT * FROM registered_users ORDER BY xp DESC")
    fun getAllRegisteredUsersFlow(): Flow<List<RegisteredUserEntity>>

    @Query("SELECT * FROM registered_users ORDER BY xp DESC")
    suspend fun getAllRegisteredUsersDirect(): List<RegisteredUserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegisteredUser(user: RegisteredUserEntity)

    @Query("SELECT * FROM registered_users WHERE username = :username LIMIT 1")
    suspend fun getRegisteredUserByUsername(username: String): RegisteredUserEntity?

    // --- Challenge Duels queries ---
    @Query("SELECT * FROM challenge_duels ORDER BY timestamp DESC")
    fun getAllDuelsFlow(): Flow<List<ChallengeDuelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDuel(duel: ChallengeDuelEntity)

    @Query("DELETE FROM challenge_duels")
    suspend fun clearAllDuels()
}
