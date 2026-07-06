package com.example.proyectofinalapp.datos.remoto

import com.example.proyectofinalapp.datos.modelos.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("api/profile")
    suspend fun obtenerPerfil(@Header("Authorization") token: String): Response<Usuario>

    @GET("api/groups")
    suspend fun obtenerGrupos(@Header("Authorization") token: String): Response<List<Grupo>>

    @GET("api/matches")
    suspend fun obtenerPartidos(
        @Header("Authorization") token: String,
        @Query("next") next: Boolean? = null,
        @Query("fase") fase: String? = null,
        @Query("fecha") fecha: String? = null,
        @Query("estado") estado: String? = null
    ): Response<List<PartidoNetwork>>

    @GET("api/matches/updates")
    suspend fun obtenerActualizacionesPartidos(@Header("Authorization") token: String): Response<List<PartidoNetwork>>

    @GET("api/matches/{id}")
    suspend fun obtenerPartidoPorId(@Header("Authorization") token: String, @Path("id") id: Int): Response<PartidoNetwork>

    @POST("api/groups")
    suspend fun crearGrupo(@Header("Authorization") token: String, @Body request: CrearGrupoRequest): Response<CrearGrupoResponse>

    @POST("api/groups/join")
    suspend fun unirseGrupo(@Header("Authorization") token: String, @Body request: UnirseGrupoRequest): Response<UnirseGrupoResponse>

    @GET("api/groups/{id}")
    suspend fun obtenerDetalleGrupo(@Header("Authorization") token: String, @Path("id") id: Int): Response<Grupo>

    @GET("api/groups/{id}/leaderboard")
    suspend fun obtenerClasificacion(@Header("Authorization") token: String, @Path("id") id: Int): Response<List<Participante>>

    // CAMBIADO: devuelve RespuestaPronostico
    @POST("api/predictions")
    suspend fun registrarPronostico(
        @Header("Authorization") token: String,
        @Body solicitud: SolicitudPronostico
    ): Response<RespuestaPronostico>

    @GET("api/predictions/me")
    suspend fun obtenerMisPronosticos(@Header("Authorization") token: String): Response<List<Pronostico>>

    @GET("api/stadiums")
    suspend fun obtenerEstadios(@Header("Authorization") token: String): Response<List<Estadio>>

    @GET("api/stadiums/{id}")
    suspend fun obtenerEstadioPorId(@Header("Authorization") token: String, @Path("id") id: Int): Response<Estadio>

    @GET("api/stadiums/{id}/matches")
    suspend fun obtenerPartidosPorEstadio(@Header("Authorization") token: String, @Path("id") id: Int): Response<List<PartidoNetwork>>
}