package com.example.proyectofinalapp.datos.modelos

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

// ---------- ENTIDADES PARA ROOM ----------
@Entity(tableName = "grupos")
data class Grupo(
    @PrimaryKey val id: Int,
    @SerializedName("name") val nombre: String,
    @SerializedName("participants_count") val participantes: Int,
    @SerializedName("user_score") val puntajeUsuario: Int,
    @SerializedName("invite_code") val codigoInvitacion: String? = null,
    val fechaCreacion: String? = null
)

@Entity(tableName = "estadios")
data class Estadio(
    @PrimaryKey val id: Int,
    @SerializedName("name") val nombre: String,
    @SerializedName("city") val ciudad: String,
    @SerializedName("country") val pais: String,
    @SerializedName("capacity") val capacidad: Int,
    @SerializedName("latitude") val latitud: String,
    @SerializedName("longitude") val longitud: String
)

@Entity(tableName = "partidos")
data class Partido(
    @PrimaryKey val id: Int,
    @SerializedName("home_team") val equipoLocal: String,
    @SerializedName("away_team") val equipoVisitante: String,
    @SerializedName("match_date") val fecha: String,
    @SerializedName("phase") val fase: String? = null,
    @SerializedName("group_name") val grupoNombre: String? = null,
    @SerializedName("status") val estado: String,
    @SerializedName("home_score") val resultadoLocal: Int? = null,
    @SerializedName("away_score") val resultadoVisitante: Int? = null,
    val estadioId: Int,
    val estadioNombre: String,
    val estadioCiudad: String
) {
    val hora: String
        get() = if (fecha.contains("T")) {
            fecha.substringAfter("T").substringBefore("Z").take(5)
        } else ""
}

// ---------- CLASES PARA RESPUESTA DE API ----------
data class StadiumInfo(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val nombre: String,
    @SerializedName("city") val ciudad: String
)

data class PartidoNetwork(
    @SerializedName("id") val id: Int,
    @SerializedName("home_team") val homeTeam: String,
    @SerializedName("away_team") val awayTeam: String,
    @SerializedName("match_date") val matchDate: String,
    @SerializedName("phase") val phase: String? = null,
    @SerializedName("group_name") val groupName: String? = null,
    @SerializedName("status") val status: String,
    @SerializedName("home_score") val homeScore: Int? = null,
    @SerializedName("away_score") val awayScore: Int? = null,
    @SerializedName("stadium") val stadium: StadiumInfo
)

// ---------- OTROS MODELOS ----------
data class Usuario(
    @SerializedName("name") val nombre: String,
    @SerializedName("email") val email: String,
    @SerializedName("total_score") val puntajeAcumulado: Int = 0,
    @SerializedName("groups_count") val cantidadGrupos: Int = 0,
    @SerializedName("predictions_count") val cantidadPronosticos: Int = 0
)

data class AuthResponse(
    @SerializedName("token") val token: String,
    @SerializedName("name") val nombre: String,
    @SerializedName("email") val email: String
)

data class Participante(
    @SerializedName("name") val nombre: String,
    @SerializedName("score") val puntaje: Int,
    @SerializedName("position") val posicion: Int
)

// Pronóstico para recibir del servidor (respuesta)
data class Pronostico(
    @SerializedName("match_id") val partidoId: Int,
    @SerializedName("home_score") val golesLocal: Int,
    @SerializedName("away_score") val golesVisitante: Int,
    @SerializedName("points_earned") val puntajeObtenido: Int? = null,
    val estado: String = "pendiente"
)

// NUEVA CLASE PARA LA RESPUESTA DEL POST /api/predictions
data class RespuestaPronostico(
    val message: String,
    val prediction: Prediction
)

data class Prediction(
    val id: Int,
    @SerializedName("match_id") val matchId: Int,
    @SerializedName("home_score") val homeScore: Int,
    @SerializedName("away_score") val awayScore: Int,
    val status: String
)

// Solicitud de pronóstico
data class SolicitudPronostico(
    @SerializedName("match_id") val matchId: Int,
    @SerializedName("home_score") val homeScore: Int,
    @SerializedName("away_score") val awayScore: Int
)

// ============ REQUESTS ============
data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val password_confirmation: String
)

data class CrearGrupoRequest(@SerializedName("name") val nombre: String)
data class CrearGrupoResponse(
    val id: Int,
    @SerializedName("invite_code") val codigoInvitacion: String,
    val fechaCreacion: String
)
data class UnirseGrupoRequest(@SerializedName("invite_code") val codigoInvitacion: String)
data class UnirseGrupoResponse(val confirmacion: String, val grupo: Grupo)

data class EstadioDetalle(
    val id: Int,
    val nombre: String,
    val ciudad: String,
    val pais: String,
    val capacidad: Int,
    val latitud: String,
    val longitud: String,
    val partidos: List<Partido> = emptyList()
)