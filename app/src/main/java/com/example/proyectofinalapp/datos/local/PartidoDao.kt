package com.example.proyectofinalapp.datos.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyectofinalapp.datos.modelos.Partido

@Dao
interface PartidoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarPartidos(partidos: List<Partido>)

    @Query("SELECT * FROM partidos WHERE estado = 'pendiente' ORDER BY fecha ASC LIMIT 10")
    suspend fun obtenerProximosPartidos(): List<Partido>

    @Query("SELECT * FROM partidos ORDER BY fecha ASC")
    suspend fun obtenerTodosPartidos(): List<Partido>

    @Query("SELECT * FROM partidos WHERE id = :id")
    suspend fun obtenerPartidoPorId(id: Int): Partido?

    @Query("DELETE FROM partidos")
    suspend fun eliminarTodos()
}