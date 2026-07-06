package com.example.proyectofinalapp.ui.pantallas.perfil

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.proyectofinalapp.ui.componentes.MensajeError
import com.example.proyectofinalapp.ui.viewmodels.AuthViewModel
import com.example.proyectofinalapp.ui.viewmodels.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    mainViewModel: MainViewModel,
    currentRoute: String
) {
    val uiState by mainViewModel.uiState.collectAsState()
    val authState by authViewModel.authState.collectAsState()
    var mostrarDialogoEliminar by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        mainViewModel.actualizarPerfil()
    }

    LaunchedEffect(authState.isLoggedIn) {
        if (!authState.isLoggedIn) {
            navController.navigate("login") {
                popUpTo("principal") { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("👤 Perfil", color = MaterialTheme.colorScheme.onPrimary) },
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
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            val perfil = uiState.perfil
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (perfil != null) {
                        Text("Nombre: ${perfil.nombre}", style = MaterialTheme.typography.titleLarge)
                        Text("📧 Email: ${perfil.email}")
                        Text("⭐ Puntaje acumulado: ${perfil.puntajeAcumulado}")
                        Text("👥 Cantidad de grupos: ${perfil.cantidadGrupos}")
                        Text("🔮 Pronósticos realizados: ${perfil.cantidadPronosticos}")
                    } else {
                        Text("Cargando perfil...")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { authViewModel.logout() },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("🚪 Cerrar sesión")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón Eliminar cuenta (informativo)
            Button(
                onClick = { mostrarDialogoEliminar = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
            ) {
                Text("🗑️ Eliminar cuenta")
            }

            MensajeError(authState.error)
        }
    }

    // Diálogo informativo
    if (mostrarDialogoEliminar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoEliminar = false },
            title = { Text("⚠️ Eliminar cuenta") },
            text = {
                Text(
                    "Esta funcionalidad no está disponible en el servidor.\n\n" +
                            "El endpoint de eliminación de cuenta no está implementado.\n" +
                            "Por favor, contacta con el administrador."
                )
            },
            confirmButton = {
                Button(
                    onClick = { mostrarDialogoEliminar = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Entendido")
                }
            }
        )
    }
}