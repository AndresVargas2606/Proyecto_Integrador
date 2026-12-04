package com.example.proyecto.navigation


import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.proyecto.view.PacientesScreen
import com.example.proyecto.view.ReportesScreen
import com.example.proyecto.view.SensorScreen

@Composable
fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Destino.Sensores.ruta,
        modifier = modifier
    ) {
        composable(Destino.Sensores.ruta) { SensorScreen() }
        composable(Destino.Pacientes.ruta) { PacientesScreen() }
        composable(Destino.Reportes.ruta) { ReportesScreen() }
    }
}