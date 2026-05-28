package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ChatMessage
import com.example.data.model.Episode
import com.example.data.model.UserProfile
import com.example.data.model.UserAccount
import com.example.data.model.Comment

@Database(
    entities = [Episode::class, ChatMessage::class, UserProfile::class, UserAccount::class, Comment::class],
    version = 3,
    exportSchema = false
)

abstract class HorrorDatabase : RoomDatabase() {
    abstract fun horrorDao(): HorrorDao

    companion object {
        @Volatile
        private var INSTANCE: HorrorDatabase? = null

        fun getDatabase(context: Context): HorrorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HorrorDatabase::class.java,
                    "midnight_horror_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
