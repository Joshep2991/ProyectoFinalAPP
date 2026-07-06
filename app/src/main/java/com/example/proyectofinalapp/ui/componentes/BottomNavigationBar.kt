package com.example.proyectofinalapp.ui.componentes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun BottomNavigationBar(navController: NavController, currentRoute: String) {
    NavigationBar {
        val items = listOf(
            "principal" to Icons.Default.Home,
            "grupos" to Icons.Default.Group,
            "partidos" to Icons.Default.Event,
            "mapa" to Icons.Default.Map,
            "perfil" to Icons.Default.Person
        )
        items.forEach { (route, icon) ->
            NavigationBarItem(
                icon = { Icon(icon, contentDescription = route) },
                selected = currentRoute == route,
                onClick = {
                    navController.navigate(route) {
                        popUpTo(route) { inclusive = false }
                    }
                }
            )
        }
    }
}