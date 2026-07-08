package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserSettingsEntity::class,
        ConversationEntity::class,
        ChatMessageEntity::class,
        QuizProgressEntity::class,
        FriendEntity::class,
        SeenQuestionEntity::class,
        RegisteredUserEntity::class,
        ChallengeDuelEntity::class
    ],
    version = 14,
    exportSchema = false
)
abstract class PhysicsDatabase : RoomDatabase() {
    abstract fun physicsDao(): PhysicsDao

    companion object {
        @Volatile
        private var INSTANCE: PhysicsDatabase? = null

        fun getDatabase(context: Context): PhysicsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PhysicsDatabase::class.java,
                    "physics_learning_db"
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
