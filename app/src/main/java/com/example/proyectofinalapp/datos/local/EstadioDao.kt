package com.example.proyectofinalapp.datos.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyectofinalapp.datos.modelos.Estadio

@Dao
interface EstadioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarEstadios(estadios: List<Estadio>)

    @Query("SELECT * FROM estadios")
    suspend fun obtenerEstadios(): List<Estadio>

    @Query("SELECT * FROM estadios WHERE id = :id")
    suspend fun obtenerEstadioPorId(id: Int): Estadio?
}