package com.example.proyectofinalapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinalapp.datos.modelos.*
import com.example.proyectofinalapp.datos.repositorio.MainRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MainUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val perfil: Usuario? = null,
    val grupos: List<Grupo> = emptyList(),
    val posicionesGrupos: Map<Int, Int> = emptyMap(),
    val proximosPartidos: List<Partido> = emptyList(),
    val todosPartidos: List<Partido> = emptyList(),
    val estadios: List<Estadio> = emptyList(),
    val clasificacion: List<Participante> = emptyList(),
    val pronosticos: List<Pronostico> = emptyList(),
    val partidoSeleccionado: Partido? = null,
    val estadioSeleccionado: Estadio? = null,
    val partidosEstadio: List<Partido> = emptyList()
)

class MainViewModel(private val repo: MainRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun cargarDatosIniciales() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                repo.sincronizarTodo()
                val perfil = repo.obtenerPerfil()
                val grupos = repo.obtenerGruposLocales()
                val proximos = repo.obtenerProximosPartidosLocales()
                val estadios = repo.obtenerEstadiosLocales()
                val pronosticos = repo.obtenerMisPronosticos() ?: emptyList()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    perfil = perfil,
                    grupos = grupos,
                    proximosPartidos = proximos,
                    estadios = estadios,
                    pronosticos = pronosticos
                )
                cargarPosicionesGrupos()
            } catch (e: Exception) {
                val grupos = repo.obtenerGruposLocales()
                val proximos = repo.obtenerProximosPartidosLocales()
                val estadios = repo.obtenerEstadiosLocales()
                val pronosticos = repo.obtenerMisPronosticos() ?: emptyList()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Usando datos locales",
                    grupos = grupos,
                    proximosPartidos = proximos,
                    estadios = estadios,
                    pronosticos = pronosticos
                )
            }
        }
    }

    private fun cargarPosicionesGrupos() {
        viewModelScope.launch {
            val grupos = _uiState.value.grupos
            val perfil = _uiState.value.perfil
            if (grupos.isEmpty() || perfil == null) return@launch
            val posiciones = mutableMapOf<Int, Int>()
            for (grupo in grupos) {
                try {
                    val clasificacion = repo.obtenerClasificacion(grupo.id)
                    val pos = clasificacion?.indexOfFirst { it.nombre == perfil.nombre }?.plus(1)
                    if (pos != null && pos > 0) {
                        posiciones[grupo.id] = pos
                    }
                } catch (_: Exception) { /* ignore */ }
            }
            _uiState.value = _uiState.value.copy(posicionesGrupos = posiciones)
        }
    }

    fun cargarTodosPartidos(fase: String? = null, estado: String? = null) {
        viewModelScope.launch {
            try {
                repo.sincronizarPartidos(false, fase)
                val partidos = repo.obtenerTodosPartidosLocales()
                val filtrados = if (estado != null) partidos.filter { it.estado == estado } else partidos
                _uiState.value = _uiState.value.copy(todosPartidos = filtrados)
            } catch (e: Exception) {
                val partidos = repo.obtenerTodosPartidosLocales()
                _uiState.value = _uiState.value.copy(todosPartidos = partidos)
            }
        }
    }

    fun recargarPartidos() {
        cargarTodosPartidos()
    }

    fun cargarDetallePartido(partidoId: Int) {
        viewModelScope.launch {
            try {
                val partido = repo.obtenerPartidoPorId(partidoId)
                val pronosticos = repo.obtenerMisPronosticos() ?: emptyList()
                _uiState.value = _uiState.value.copy(
                    partidoSeleccionado = partido,
                    pronosticos = pronosticos
                )
            } catch (e: Exception) { /* local */ }
        }
    }

    fun cargarClasificacion(grupoId: Int) {
        viewModelScope.launch {
            val clasificacion = repo.obtenerClasificacion(grupoId)
            if (clasificacion != null) {
                _uiState.value = _uiState.value.copy(clasificacion = clasificacion)
            }
        }
    }

    fun crearGrupo(nombre: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repo.crearGrupo(nombre)
            if (result.isSuccess) {
                cargarDatosIniciales()
                onSuccess()
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Error al crear grupo"
                )
            }
        }
    }

    fun unirseGrupo(codigo: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repo.unirseGrupo(codigo)
            if (result.isSuccess) {
                cargarDatosIniciales()
                onSuccess()
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Error al unirse"
                )
            }
        }
    }

    // CORREGIDO: maneja el mensaje de éxito
    fun registrarPronostico(partidoId: Int, golesLocal: Int, golesVisitante: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repo.registrarPronostico(partidoId, golesLocal, golesVisitante)
            if (result.isSuccess) {
                val mensaje = result.getOrNull() ?: "Pronóstico registrado"
                val pronosticos = repo.obtenerMisPronosticos() ?: emptyList()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    pronosticos = pronosticos,
                    error = null  // Limpiar error
                )
                onSuccess()
                // Opcional: mostrar mensaje de éxito en la UI
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Error al registrar pronóstico"
                )
            }
        }
    }

    fun cargarEstadioDetalle(estadioId: Int) {
        viewModelScope.launch {
            try {
                val estadio = repo.obtenerEstadioPorId(estadioId)
                val partidos = repo.obtenerPartidosPorEstadio(estadioId)
                _uiState.value = _uiState.value.copy(
                    estadioSeleccionado = estadio,
                    partidosEstadio = partidos ?: emptyList()
                )
            } catch (e: Exception) { /* local */ }
        }
    }

    fun actualizarPerfil() {
        viewModelScope.launch {
            val perfil = repo.obtenerPerfil()
            if (perfil != null) {
                _uiState.value = _uiState.value.copy(perfil = perfil)
            }
        }
    }

    fun limpiarError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}