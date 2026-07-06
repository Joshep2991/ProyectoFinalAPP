package com.example.proyectofinalapp.ui.pantallas.principal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.proyectofinalapp.ui.componentes.MensajeError
import com.example.proyectofinalapp.ui.viewmodels.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrincipalScreen(
    navController: NavController,
    mainViewModel: MainViewModel,
    currentRoute: String
) {
    val uiState by mainViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        mainViewModel.cargarDatosIniciales()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    "⚽ Mundial 2026",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        )

        Column(modifier = Modifier.padding(16.dp)) {
            if (uiState.error?.contains("datos locales") == true) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = "⚠️ " + uiState.error,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            } else {
                MensajeError(uiState.error)
            }

            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            } else {
                Text(
                    "🏆 ¡Bienvenido, ${uiState.perfil?.nombre ?: "Usuario"}!",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("📋 Tus grupos", style = MaterialTheme.typography.titleMedium)
                LazyColumn {
                    items(uiState.grupos) { grupo ->
                        val posicion = uiState.posicionesGrupos[grupo.id]
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            onClick = { navController.navigate("grupo/${grupo.id}") }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row {
                                    Text(
                                        text = grupo.nombre,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (posicion != null) {
                                        Text(
                                            text = "🏅 #$posicion",
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                                Text("👥 Participantes: ${grupo.participantes}")
                                Text("⭐ Tu puntaje: ${grupo.puntajeUsuario}")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("⚡ Proximos partidos", style = MaterialTheme.typography.titleMedium)
                LazyColumn {
                    items(uiState.proximosPartidos) { partido ->
                        val pronostico = uiState.pronosticos.find { it.partidoId == partido.id }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            onClick = { navController.navigate("partido/${partido.id}") }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("⚽ ${partido.equipoLocal} vs ${partido.equipoVisitante}")
                                Text("📅 ${partido.fecha}")
                                Text("🏟️ ${partido.estadioNombre}")
                                if (pronostico != null) {
                                    Text(
                                        "🔮 Tu pronostico: ${pronostico.golesLocal} - ${pronostico.golesVisitante}",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text("❓ Sin pronostico", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}