package com.example.proyectofinalapp.navegacion

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.proyectofinalapp.ui.componentes.BottomNavigationBar
import com.example.proyectofinalapp.ui.pantallas.grupos.DetalleGrupoScreen
import com.example.proyectofinalapp.ui.pantallas.grupos.GruposScreen
import com.example.proyectofinalapp.ui.pantallas.login.LoginScreen
import com.example.proyectofinalapp.ui.pantallas.login.RegisterScreen
import com.example.proyectofinalapp.ui.pantallas.mapa.DetalleEstadioScreen
import com.example.proyectofinalapp.ui.pantallas.mapa.MapaScreen
import com.example.proyectofinalapp.ui.pantallas.partidos.DetallePartidoScreen
import com.example.proyectofinalapp.ui.pantallas.partidos.PartidosScreen
import com.example.proyectofinalapp.ui.pantallas.perfil.PerfilScreen
import com.example.proyectofinalapp.ui.pantallas.principal.PrincipalScreen
import com.example.proyectofinalapp.ui.pantallas.splash.SplashScreen
import com.example.proyectofinalapp.ui.viewmodels.AuthViewModel
import com.example.proyectofinalapp.ui.viewmodels.MainViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    mainViewModel: MainViewModel
) {
    val authState by authViewModel.authState.collectAsState()
    val startDestination = if (authState.isLoggedIn) "principal" else "splash"

    // Ruta actual para mostrar/ocultar la barra inferior
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "splash"
    val showBottomBar = currentRoute in listOf(
        "principal", "grupos", "partidos", "mapa", "perfil"
    )

    // Animaciones de transición
    val enterTransition = slideInHorizontally(
        animationSpec = tween(300),
        initialOffsetX = { it }
    ) + fadeIn(animationSpec = tween(300))

    val exitTransition = slideOutHorizontally(
        animationSpec = tween(300),
        targetOffsetX = { -it }
    ) + fadeOut(animationSpec = tween(300))

    val popEnterTransition = slideInHorizontally(
        animationSpec = tween(300),
        initialOffsetX = { -it }
    ) + fadeIn(animationSpec = tween(300))

    val popExitTransition = slideOutHorizontally(
        animationSpec = tween(300),
        targetOffsetX = { it }
    ) + fadeOut(animationSpec = tween(300))

    Column(modifier = Modifier.fillMaxSize()) {
        // Contenido principal (ocupa todo el espacio excepto la barra inferior)
        Box(modifier = Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = { enterTransition },
                exitTransition = { exitTransition },
                popEnterTransition = { popEnterTransition },
                popExitTransition = { popExitTransition }
            ) {
                // Splash
                composable("splash") {
                    SplashScreen(navController)
                }

                // Login / Registro
                composable("login") {
                    LoginScreen(navController, authViewModel)
                }
                composable("register") {
                    RegisterScreen(navController, authViewModel)
                }

                // Pantallas principales (con barra inferior)
                composable("principal") {
                    PrincipalScreen(navController, mainViewModel, currentRoute)
                }
                composable("grupos") {
                    GruposScreen(navController, mainViewModel, currentRoute)
                }
                composable("partidos") {
                    PartidosScreen(navController, mainViewModel, currentRoute)
                }
                composable("mapa") {
                    MapaScreen(navController, mainViewModel, currentRoute)
                }
                composable("perfil") {
                    PerfilScreen(navController, authViewModel, mainViewModel, currentRoute)
                }

                // Detalles (sin barra inferior)
                composable("grupo/{grupoId}") { backStackEntry ->
                    val grupoId = backStackEntry.arguments?.getString("grupoId")?.toIntOrNull() ?: 0
                    DetalleGrupoScreen(navController, mainViewModel, grupoId)
                }
                composable("partido/{partidoId}") { backStackEntry ->
                    val partidoId = backStackEntry.arguments?.getString("partidoId")?.toIntOrNull() ?: 0
                    DetallePartidoScreen(navController, mainViewModel, partidoId)
                }
                composable("estadio/{estadioId}") { backStackEntry ->
                    val estadioId = backStackEntry.arguments?.getString("estadioId")?.toIntOrNull() ?: 0
                    DetalleEstadioScreen(navController, mainViewModel, estadioId)
                }
            }
        }

        // Barra de navegación inferior (solo en pantallas principales)
        if (showBottomBar) {
            BottomNavigationBar(navController, currentRoute)
        }
    }
}