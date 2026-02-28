package com.example.connector.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AppConfig::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun configDao(): ConfigDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "connector_database"
                )
                .fallbackToDestructiveMigration() // Esto evita el crash al cambiar la estructura de la base de datos
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
