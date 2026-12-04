package com.example.proyecto.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.data.local.AppDatabase
import com.example.proyecto.data.local.PacienteEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PacienteViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).pacienteDao()

    /** Lista reactiva: Room emite de nuevo cada vez que la tabla cambia. */
    val pacientes: StateFlow<List<PacienteEntity>> = dao.obtenerTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Devuelve un mensaje de error si la validación falla, o null si guardó. */
    fun guardar(nombre: String, edadTexto: String, documento: String, diagnostico: String): String? {
        val edad = edadTexto.toIntOrNull()
        return when {
            nombre.isBlank() -> "El nombre es obligatorio"
            edad == null || edad !in 0..120 -> "Ingresa una edad válida (0-120)"
            documento.isBlank() -> "El documento es obligatorio"
            else -> {
                viewModelScope.launch {
                    dao.insertar(
                        PacienteEntity(
                            nombre = nombre.trim(),
                            edad = edad,
                            documento = documento.trim(),
                            diagnostico = diagnostico.trim()
                        )
                    )
                }
                null
            }
        }
    }

    fun eliminar(paciente: PacienteEntity) {
        viewModelScope.launch { dao.eliminar(paciente) }
    }
}