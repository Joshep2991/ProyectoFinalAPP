package com.example.proyectofinalapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.proyectofinalapp.datos.datastore.DataStoreManager
import com.example.proyectofinalapp.datos.local.AppDatabase
import com.example.proyectofinalapp.datos.remoto.RetrofitClient
import com.example.proyectofinalapp.datos.repositorio.AuthRepository
import com.example.proyectofinalapp.datos.repositorio.MainRepository
import com.example.proyectofinalapp.navegacion.NavGraph
import com.example.proyectofinalapp.theme.ProyectoFinalAPPTheme
import com.example.proyectofinalapp.ui.viewmodels.AuthViewModel
import com.example.proyectofinalapp.ui.viewmodels.MainViewModel
import com.example.proyectofinalapp.ui.viewmodels.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dataStoreManager = DataStoreManager(this)
        val apiService = RetrofitClient.apiService
        val database = AppDatabase.getInstance(this)

        val authRepository = AuthRepository(apiService, dataStoreManager)
        val mainRepository = MainRepository(apiService, database, dataStoreManager)

        setContent {
            ProyectoFinalAPPTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val factory = ViewModelFactory(authRepository, mainRepository)
                    val authViewModel: AuthViewModel = viewModel(factory = factory)
                    val mainViewModel: MainViewModel = viewModel(factory = factory)
                    NavGraph(navController = navController, authViewModel = authViewModel, mainViewModel = mainViewModel)
                }
            }
        }
    }
}