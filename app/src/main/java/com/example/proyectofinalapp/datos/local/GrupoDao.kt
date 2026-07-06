package com.example.proyectofinalapp.datos.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyectofinalapp.datos.modelos.Grupo

@Dao
interface GrupoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarGrupos(grupos: List<Grupo>)

    @Query("SELECT * FROM grupos")
    suspend fun obtenerGrupos(): List<Grupo>

    @Query("DELETE FROM grupos")
    suspend fun eliminarTodos()
}