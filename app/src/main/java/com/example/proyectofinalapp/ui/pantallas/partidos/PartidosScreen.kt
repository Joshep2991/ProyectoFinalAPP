package com.example.proyectofinalapp.ui.pantallas.partidos

import android.app.DatePickerDialog
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.proyectofinalapp.ui.componentes.MensajeError
import com.example.proyectofinalapp.ui.viewmodels.MainViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartidosScreen(
    navController: NavController,
    mainViewModel: MainViewModel,
    currentRoute: String
) {
    val uiState by mainViewModel.uiState.collectAsState()
    var filtroFase by remember { mutableStateOf<String?>(null) }
    var filtroEstado by remember { mutableStateOf<String?>(null) }
    var filtroFecha by remember { mutableStateOf("") }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        mainViewModel.cargarTodosPartidos()
    }

    val calendar = remember { Calendar.getInstance() }
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, month, dayOfMonth)
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                filtroFecha = sdf.format(selectedDate.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val partidosFiltrados = remember(uiState.todosPartidos, filtroFase, filtroEstado, filtroFecha) {
        uiState.todosPartidos.filter { partido ->
            val coincideFase = filtroFase == null || partido.fase == filtroFase
            val coincideEstado = filtroEstado == null || partido.estado == filtroEstado
            val coincideFecha = filtroFecha.isEmpty() || partido.fecha.contains(filtroFecha)
            coincideFase && coincideEstado && coincideFecha
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("⚽ Partidos", color = MaterialTheme.colorScheme.onPrimary) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atras", tint = MaterialTheme.colorScheme.onPrimary)
                }
            },
            actions = {
                IconButton(onClick = { mainViewModel.recargarPartidos() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Recargar", tint = MaterialTheme.colorScheme.onPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        )

        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                OutlinedButton(
                    onClick = { filtroFase = "group"; filtroEstado = null },
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Fase grupos") }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { filtroFase = "round_of_32"; filtroEstado = null },
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Ronda 32") }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { filtroEstado = "finished"; filtroFase = null },
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Finalizados") }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { filtroFase = null; filtroEstado = null; filtroFecha = "" },
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Todos") }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { filtroFase = "round_of_16"; filtroEstado = null },
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Octavos") }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { filtroFase = "quarter"; filtroEstado = null },
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Cuartos") }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { filtroFase = "semi"; filtroEstado = null },
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Semis") }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { filtroFase = "final"; filtroEstado = null },
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Final") }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = filtroFecha,
                    onValueChange = { filtroFecha = it },
                    label = { Text("📅 Filtrar por fecha") },
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { datePickerDialog.show() }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Seleccionar fecha")
                        }
                    }
                )
                if (filtroFecha.isNotEmpty()) {
                    TextButton(onClick = { filtroFecha = "" }) {
                        Text("Limpiar")
                    }
                }
            }

            MensajeError(uiState.error)

            LazyColumn {
                items(partidosFiltrados) { partido ->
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
                        Row(modifier = Modifier.padding(16.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("⚽ ${partido.equipoLocal} vs ${partido.equipoVisitante}")
                                Text("📅 ${partido.fecha}")
                                Text("🏟️ ${partido.estadioNombre}")
                                Text("📌 ${partido.estado}")
                                if (partido.resultadoLocal != null && partido.resultadoVisitante != null) {
                                    Text("🏆 Resultado: ${partido.resultadoLocal} - ${partido.resultadoVisitante}")
                                }
                                if (pronostico != null) {
                                    Text(
                                        "🔮 Tu pronóstico: ${pronostico.golesLocal} - ${pronostico.golesVisitante}",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text("❓ Sin pronóstico", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (pronostico != null) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Pronosticado",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}