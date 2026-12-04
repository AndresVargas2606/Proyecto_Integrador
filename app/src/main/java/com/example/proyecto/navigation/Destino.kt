package com.example.proyecto.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Destino(val ruta: String, val titulo: String, val icono: ImageVector) {
    data object Sensores : Destino("sensores", "Monitoreo", Icons.Default.Settings)
    data object Pacientes : Destino("pacientes", "Pacientes", Icons.Default.Person)
    data object Reportes : Destino("reportes", "Reportes", Icons.Default.Email)
}

val destinos = listOf(Destino.Sensores, Destino.Pacientes, Destino.Reportes)