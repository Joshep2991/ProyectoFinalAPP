package com.example.proyectofinalapp.ui.pantallas.grupos

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.proyectofinalapp.ui.componentes.MensajeError
import com.example.proyectofinalapp.ui.viewmodels.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GruposScreen(
    navController: NavController,
    mainViewModel: MainViewModel,
    currentRoute: String
) {
    val uiState by mainViewModel.uiState.collectAsState()
    var mostrarDialogoCrear by remember { mutableStateOf(false) }
    var mostrarDialogoUnirse by remember { mutableStateOf(false) }
    var nuevoNombre by remember { mutableStateOf("") }
    var codigoInvitacion by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        mainViewModel.cargarDatosIniciales()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📋 Mis Grupos", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atras",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialogoCrear = true }) {
                Text("➕", fontSize = 24.sp)
            }
        }
    ) { innerPadding ->
        // Usamos un Column que ocupa todo el espacio disponible
        Column(modifier = Modifier.padding(innerPadding)) {
            MensajeError(uiState.error)

            // LazyColumn con peso 1 para ocupar todo el espacio disponible
            // y el botón debajo siempre visible
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(uiState.grupos) { grupo ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        onClick = { navController.navigate("grupo/${grupo.id}") }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = grupo.nombre,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "👥 Participantes: ${grupo.participantes}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "⭐ Puntaje: ${grupo.puntajeUsuario}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (grupo.codigoInvitacion != null) {
                                Text(
                                    text = "🔑 Código: ${grupo.codigoInvitacion}",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            // Botón de unirse a grupo (SIEMPRE visible al final)
            Button(
                onClick = { mostrarDialogoUnirse = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Text("🔗 Unirse a grupo con código")
            }
        }
    }

    // Diálogos (sin cambios)
    if (mostrarDialogoCrear) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoCrear = false },
            title = { Text("✨ Crear nuevo grupo") },
            text = {
                OutlinedTextField(
                    value = nuevoNombre,
                    onValueChange = { nuevoNombre = it },
                    label = { Text("Nombre del grupo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nuevoNombre.isNotBlank()) {
                            mainViewModel.crearGrupo(nuevoNombre) {
                                mostrarDialogoCrear = false
                                nuevoNombre = ""
                            }
                        }
                    }
                ) {
                    Text("Crear")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCrear = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoUnirse) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoUnirse = false },
            title = { Text("🔑 Unirse a grupo") },
            text = {
                OutlinedTextField(
                    value = codigoInvitacion,
                    onValueChange = { codigoInvitacion = it },
                    label = { Text("Código de invitación") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (codigoInvitacion.isNotBlank()) {
                            mainViewModel.unirseGrupo(codigoInvitacion) {
                                mostrarDialogoUnirse = false
                                codigoInvitacion = ""
                            }
                        }
                    }
                ) {
                    Text("Unirse")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoUnirse = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}