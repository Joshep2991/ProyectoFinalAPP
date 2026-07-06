package com.example.proyectofinalapp.datos.repositorio

import com.example.proyectofinalapp.datos.datastore.DataStoreManager
import com.example.proyectofinalapp.datos.modelos.AuthResponse
import com.example.proyectofinalapp.datos.modelos.LoginRequest
import com.example.proyectofinalapp.datos.modelos.RegisterRequest
import com.example.proyectofinalapp.datos.remoto.ApiService
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

class AuthRepository(
    private val api: ApiService,
    val dataStore: DataStoreManager
) {
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val body = response.body()!!
                dataStore.guardarSesion(body.token, body.nombre, body.email)
                Result.success(body)
            } else {
                val errorMsg = try {
                    response.errorBody()?.string() ?: "Error al iniciar sesión (${response.code()})"
                } catch (_: Exception) {
                    "Error al iniciar sesión (${response.code()})"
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

    suspend fun register(nombre: String, email: String, password: String): Result<AuthResponse> {
        return try {
            val response = api.register(
                RegisterRequest(
                    name = nombre,
                    email = email,
                    password = password,
                    password_confirmation = password
                )
            )
            if (response.isSuccessful) {
                val body = response.body()!!
                dataStore.guardarSesion(body.token, body.nombre, body.email)
                Result.success(body)
            } else {
                val errorMsg = try {
                    response.errorBody()?.string() ?: "Error al registrar (${response.code()})"
                } catch (_: Exception) {
                    "Error al registrar (${response.code()})"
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

    suspend fun logout() {
        dataStore.limpiarSesion()
    }

    fun getTokenFlow(): Flow<String?> = dataStore.tokenFlow
    fun getNombreFlow(): Flow<String?> = dataStore.nombreFlow
    fun getEmailFlow(): Flow<String?> = dataStore.emailFlow

    suspend fun getToken(): String? = dataStore.obtenerToken()
}