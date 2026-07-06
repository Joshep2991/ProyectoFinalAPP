package com.example.proyectofinalapp.datos.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.proyectofinalapp.datos.modelos.Estadio
import com.example.proyectofinalapp.datos.modelos.Grupo
import com.example.proyectofinalapp.datos.modelos.Partido

@Database(entities = [Grupo::class, Partido::class, Estadio::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun grupoDao(): GrupoDao
    abstract fun partidoDao(): PartidoDao
    abstract fun estadioDao(): EstadioDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "quiniela.db"
                )
                    .fallbackToDestructiveMigration() // Permite recrear la base si hay cambios de esquema (solo desarrollo)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}