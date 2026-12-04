package com.example.proyecto.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.data.remote.RetrofitInstance
import com.example.proyecto.model.Post
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface PostUiState {
    data object Cargando : PostUiState
    data class Exito(val posts: List<Post>) : PostUiState
    data class Error(val mensaje: String) : PostUiState
}

class PostViewModel : ViewModel() {

    private val api = RetrofitInstance.api

    private val _uiState = MutableStateFlow<PostUiState>(PostUiState.Cargando)
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private var listaActual: List<Post> = emptyList()

    init {
        cargarPublicaciones()
    }

    fun cargarPublicaciones() {
        viewModelScope.launch {
            _uiState.value = PostUiState.Cargando
            try {
                listaActual = api.obtenerPublicaciones()
                _uiState.value = PostUiState.Exito(listaActual)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = PostUiState.Error(textoDeError(e))
            }
        }
    }

    fun publicarReporte(titulo: String, cuerpo: String) {
        if (titulo.isBlank() || cuerpo.isBlank()) {
            _mensaje.value = "Completa el título y la descripción"
            return
        }
        viewModelScope.launch {
            _uiState.value = PostUiState.Cargando
            try {
                val creado = api.crearPublicacion(Post(userId = 1, title = titulo.trim(), body = cuerpo.trim()))
                listaActual = listOf(creado) + listaActual
                _uiState.value = PostUiState.Exito(listaActual)
                _mensaje.value = "✅ Reporte publicado (id ${creado.id})"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = PostUiState.Error(textoDeError(e))
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    private fun textoDeError(e: Exception): String = when (e) {
        is IOException -> "Sin conexión a internet o servidor inalcanzable"
        is HttpException -> "Error del servidor (código ${e.code()})"
        else -> e.localizedMessage ?: "Error desconocido"
    }
}