package com.example.a211794_srehari_norizal_project2.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AcousticSessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AcousticDatabase : RoomDatabase() {

    abstract fun acousticSessionDao(): AcousticSessionDao

    companion object {
        private const val DATABASE_NAME = "acoustic_wellness_project2.db"

        @Volatile
        private var INSTANCE: AcousticDatabase? = null

        fun getDatabase(context: Context): AcousticDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AcousticDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
