package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Affirmation::class], version = 1, exportSchema = false)
abstract class AffirmationDatabase : RoomDatabase() {
    abstract fun affirmationDao(): AffirmationDao

    companion object {
        @Volatile
        private var INSTANCE: AffirmationDatabase? = null

        fun getDatabase(context: Context): AffirmationDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AffirmationDatabase::class.java,
                    "subliminal_affirmations_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
