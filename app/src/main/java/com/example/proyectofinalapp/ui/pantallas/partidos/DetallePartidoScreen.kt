package com.example.proyectofinalapp.ui.pantallas.partidos

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.proyectofinalapp.ui.componentes.MensajeError
import com.example.proyectofinalapp.ui.viewmodels.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePartidoScreen(navController: NavController, mainViewModel: MainViewModel, partidoId: Int) {
    val uiState by mainViewModel.uiState.collectAsState()
    val context = LocalContext.current
    var golesLocal by remember { mutableStateOf("") }
    var golesVisitante by remember { mutableStateOf("") }
    var pronosticado by remember { mutableStateOf(false) }

    LaunchedEffect(partidoId) {
        mainViewModel.cargarDetallePartido(partidoId)
    }

    // Mostrar Toast cuando hay un error
    LaunchedEffect(uiState.error) {
        if (!uiState.error.isNullOrEmpty()) {
            Toast.makeText(context, uiState.error, Toast.LENGTH_LONG).show()
        }
    }

    // Mostrar Toast cuando se registra correctamente
    LaunchedEffect(pronosticado) {
        if (pronosticado) {
            Toast.makeText(context, "Pronóstico registrado correctamente", Toast.LENGTH_SHORT).show()
        }
    }

    val partido = uiState.partidoSeleccionado
    val pronosticoExistente = uiState.pronosticos.find { it.partidoId == partidoId }

    LaunchedEffect(pronosticoExistente) {
        if (pronosticoExistente != null) {
            golesLocal = pronosticoExistente.golesLocal.toString()
            golesVisitante = pronosticoExistente.golesVisitante.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle Partido") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atras")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            if (partido != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "${partido.equipoLocal} vs ${partido.equipoVisitante}",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text("Fecha: ${partido.fecha}")
                        Text("Estadio: ${partido.estadioNombre}")
                        Text("Estado: ${partido.estado}")
                        if (partido.resultadoLocal != null && partido.resultadoVisitante != null) {
                            Text("Resultado: ${partido.resultadoLocal} - ${partido.resultadoVisitante}")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (pronosticoExistente != null && partido.estado == "finished") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Tu pronóstico: ${pronosticoExistente.golesLocal} - ${pronosticoExistente.golesVisitante}"
                            )
                            if (pronosticoExistente.puntajeObtenido != null) {
                                Text(
                                    "Puntaje obtenido: ${pronosticoExistente.puntajeObtenido} pts",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                if (partido.estado == "scheduled" || partido.estado == "pending") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                if (pronosticoExistente != null) "Modificar pronóstico" else "Registrar pronóstico",
                                style = MaterialTheme.typography.titleMedium
                            )
                            OutlinedTextField(
                                value = golesLocal,
                                onValueChange = { golesLocal = it },
                                label = { Text("Goles local") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = golesVisitante,
                                onValueChange = { golesVisitante = it },
                                label = { Text("Goles visitante") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val local = golesLocal.toIntOrNull()
                                    val visit = golesVisitante.toIntOrNull()
                                    if (local != null && visit != null) {
                                        mainViewModel.registrarPronostico(partidoId, local, visit) {
                                            pronosticado = true
                                        }
                                    } else {
                                        Toast.makeText(context, "Ingresa números válidos", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                enabled = !uiState.isLoading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                } else {
                                    Text(if (pronosticoExistente != null) "Actualizar pronóstico" else "Guardar pronóstico")
                                }
                            }
                            // Mensaje de error visible
                            MensajeError(uiState.error)
                            if (pronosticado) {
                                Text("Pronóstico registrado correctamente", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                } else if (partido.estado == "finished") {
                    Text("Partido finalizado, no se puede pronosticar", modifier = Modifier.padding(16.dp))
                } else {
                    Text("Partido en curso, no se puede pronosticar", modifier = Modifier.padding(16.dp))
                }
            } else {
                Text("Cargando...", modifier = Modifier.padding(16.dp))
            }
        }
    }
}