package com.example.proyecto.viewmodel

import androidx.lifecycle.ViewModel
import com.example.proyecto.model.LecturaSensor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SensorViewModel : ViewModel() {

    private val _lectura = MutableStateFlow(LecturaSensor())
    val lectura: StateFlow<LecturaSensor> = _lectura.asStateFlow()

    fun actualizar(x: Float, y: Float, z: Float) = _lectura.update { it.copy(x = x, y = y, z = z) }
    fun setDisponible(valor: Boolean) = _lectura.update { it.copy(disponible = valor) }
    fun setEscuchando(valor: Boolean) = _lectura.update { it.copy(escuchando = valor) }
}