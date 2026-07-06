package com.example.proyectofinalapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinalapp.datos.repositorio.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

data class AuthState(
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val nombre: String? = null,
    val email: String? = null
)

class AuthViewModel(private val authRepo: AuthRepository) : ViewModel() {
    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepo.getTokenFlow().collect { token ->
                if (token != null) {
                    val nombre = authRepo.getNombreFlow().firstOrNull()
                    val email = authRepo.getEmailFlow().firstOrNull()
                    _authState.value = _authState.value.copy(
                        isLoggedIn = true,
                        nombre = nombre,
                        email = email
                    )
                } else {
                    _authState.value = _authState.value.copy(isLoggedIn = false)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            val result = authRepo.login(email, password)
            if (result.isSuccess) {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    isLoggedIn = true,
                    nombre = result.getOrNull()?.nombre,
                    email = result.getOrNull()?.email
                )
            } else {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Error de conexión"
                )
            }
        }
    }

    fun register(nombre: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            val result = authRepo.register(nombre, email, password)
            if (result.isSuccess) {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    isLoggedIn = true,
                    nombre = result.getOrNull()?.nombre,
                    email = result.getOrNull()?.email
                )
            } else {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Error al registrar"
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepo.logout()
            _authState.value = AuthState()
        }
    }
}