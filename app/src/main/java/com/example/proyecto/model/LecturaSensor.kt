package com.example.proyecto.model
import kotlin.math.sqrt

data class LecturaSensor(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val disponible: Boolean = true,
    val escuchando: Boolean = false
) {
    val magnitud: Float get() = sqrt(x * x + y * y + z * z)
}