package com.example.proyectofinalapp.datos.repositorio

import com.example.proyectofinalapp.datos.datastore.DataStoreManager
import com.example.proyectofinalapp.datos.local.AppDatabase
import com.example.proyectofinalapp.datos.modelos.*
import com.example.proyectofinalapp.datos.remoto.ApiService
import retrofit2.HttpException
import java.io.IOException

class MainRepository(
    private val api: ApiService,
    private val db: AppDatabase,
    private val dataStore: DataStoreManager
) {
    private suspend fun getToken(): String = dataStore.obtenerToken() ?: ""

    suspend fun obtenerPerfil(): Usuario? {
        return try {
            val token = getToken()
            val response = api.obtenerPerfil("Bearer $token")
            if (response.isSuccessful) response.body() else null
        } catch (_: Exception) { null }
    }

    suspend fun sincronizarGrupos() {
        try {
            val token = getToken()
            val response = api.obtenerGrupos("Bearer $token")
            if (response.isSuccessful) {
                response.body()?.let { db.grupoDao().insertarGrupos(it) }
            }
        } catch (_: Exception) { /* falla silenciosa */ }
    }

    suspend fun obtenerGruposLocales(): List<Grupo> = db.grupoDao().obtenerGrupos()

    private fun mapPartidoNetworkToPartido(network: PartidoNetwork): Partido {
        return Partido(
            id = network.id,
            equipoLocal = network.homeTeam,
            equipoVisitante = network.awayTeam,
            fecha = network.matchDate,
            fase = network.phase,
            grupoNombre = network.groupName,
            estado = network.status,
            resultadoLocal = network.homeScore,
            resultadoVisitante = network.awayScore,
            estadioId = network.stadium.id,
            estadioNombre = network.stadium.nombre,
            estadioCiudad = network.stadium.ciudad
        )
    }

    suspend fun sincronizarPartidos(next: Boolean = false, fase: String? = null) {
        try {
            val token = getToken()
            val response = api.obtenerPartidos("Bearer $token", next, fase)
            if (response.isSuccessful) {
                response.body()?.let { networks ->
                    val partidos = networks.map { mapPartidoNetworkToPartido(it) }
                    db.partidoDao().insertarPartidos(partidos)
                }
            }
        } catch (_: Exception) { /* falla */ }
    }

    suspend fun sincronizarActualizaciones() {
        try {
            val token = getToken()
            val response = api.obtenerActualizacionesPartidos("Bearer $token")
            if (response.isSuccessful) {
                response.body()?.let { networks ->
                    val partidos = networks.map { mapPartidoNetworkToPartido(it) }
                    db.partidoDao().insertarPartidos(partidos)
                }
            }
        } catch (_: Exception) { /* falla */ }
    }

    suspend fun obtenerProximosPartidosLocales(): List<Partido> = db.partidoDao().obtenerProximosPartidos()
    suspend fun obtenerTodosPartidosLocales(): List<Partido> = db.partidoDao().obtenerTodosPartidos()
    suspend fun obtenerPartidoPorId(id: Int): Partido? = db.partidoDao().obtenerPartidoPorId(id)

    suspend fun sincronizarEstadios() {
        try {
            val token = getToken()
            val response = api.obtenerEstadios("Bearer $token")
            if (response.isSuccessful) {
                response.body()?.let { db.estadioDao().insertarEstadios(it) }
            }
        } catch (_: Exception) { /* falla */ }
    }

    suspend fun obtenerEstadiosLocales(): List<Estadio> = db.estadioDao().obtenerEstadios()
    suspend fun obtenerEstadioPorId(id: Int): Estadio? = db.estadioDao().obtenerEstadioPorId(id)

    suspend fun obtenerDetalleGrupo(grupoId: Int): Grupo? {
        return try {
            val token = getToken()
            val response = api.obtenerDetalleGrupo("Bearer $token", grupoId)
            if (response.isSuccessful) response.body() else null
        } catch (_: Exception) { null }
    }

    suspend fun obtenerClasificacion(grupoId: Int): List<Participante>? {
        return try {
            val token = getToken()
            val response = api.obtenerClasificacion("Bearer $token", grupoId)
            if (response.isSuccessful) response.body() else null
        } catch (_: Exception) { null }
    }

    suspend fun crearGrupo(nombre: String): Result<CrearGrupoResponse> {
        return try {
            val token = getToken()
            val response = api.crearGrupo("Bearer $token", CrearGrupoRequest(nombre))
            if (response.isSuccessful) {
                response.body()?.let {
                    sincronizarGrupos()
                    Result.success(it)
                } ?: Result.failure(Exception("Respuesta vacía del servidor"))
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Error al crear grupo (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        } catch (e: HttpException) {
            Result.failure(Exception("Error del servidor: ${e.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unirseGrupo(codigo: String): Result<UnirseGrupoResponse> {
        return try {
            val token = getToken()
            val response = api.unirseGrupo("Bearer $token", UnirseGrupoRequest(codigo))
            if (response.isSuccessful) {
                response.body()?.let {
                    sincronizarGrupos()
                    Result.success(it)
                } ?: Result.failure(Exception("Respuesta vacía del servidor"))
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Error al unirse al grupo (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        } catch (e: HttpException) {
            Result.failure(Exception("Error del servidor: ${e.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // CORREGIDO: usa RespuestaPronostico
    suspend fun registrarPronostico(partidoId: Int, golesLocal: Int, golesVisitante: Int): Result<String> {
        return try {
            val token = getToken()
            val solicitud = SolicitudPronostico(partidoId, golesLocal, golesVisitante)
            val response = api.registrarPronostico("Bearer $token", solicitud)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it.message)
                } ?: Result.failure(Exception("Respuesta vacía del servidor"))
            } else {
                val errorMsg = try {
                    response.errorBody()?.string() ?: "Error al registrar pronóstico (${response.code()})"
                } catch (_: Exception) {
                    "Error al registrar pronóstico (${response.code()})"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        } catch (e: HttpException) {
            Result.failure(Exception("Error del servidor: ${e.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerMisPronosticos(): List<Pronostico>? {
        return try {
            val token = getToken()
            val response = api.obtenerMisPronosticos("Bearer $token")
            if (response.isSuccessful) response.body() else null
        } catch (_: Exception) { null }
    }

    suspend fun obtenerPartidosPorEstadio(estadioId: Int): List<Partido>? {
        return try {
            val token = getToken()
            val response = api.obtenerPartidosPorEstadio("Bearer $token", estadioId)
            if (response.isSuccessful) {
                response.body()?.map { mapPartidoNetworkToPartido(it) }
            } else null
        } catch (_: Exception) { null }
    }

    suspend fun sincronizarTodo() {
        sincronizarGrupos()
        sincronizarPartidos()
        sincronizarEstadios()
        sincronizarActualizaciones()
    }
}