package com.example.proyectofinalapp.datos.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("auth_prefs")

class DataStoreManager(private val context: Context) {
    companion object {
        private val TOKEN_KEY = stringPreferencesKey("auth_token")
        private val NOMBRE_KEY = stringPreferencesKey("user_nombre")
        private val EMAIL_KEY = stringPreferencesKey("user_email")
    }

    suspend fun guardarSesion(token: String, nombre: String, email: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[NOMBRE_KEY] = nombre
            prefs[EMAIL_KEY] = email
        }
    }

    suspend fun limpiarSesion() {
        context.dataStore.edit { it.clear() }
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[TOKEN_KEY] }
    val nombreFlow: Flow<String?> = context.dataStore.data.map { it[NOMBRE_KEY] }
    val emailFlow: Flow<String?> = context.dataStore.data.map { it[EMAIL_KEY] }

    suspend fun obtenerToken(): String? = context.dataStore.data.map { it[TOKEN_KEY] }.firstOrNull()
}