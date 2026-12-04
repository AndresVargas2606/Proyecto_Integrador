package com.example.proyecto.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto.viewmodel.PostUiState
import com.example.proyecto.viewmodel.PostViewModel

@Composable
fun ReportesScreen(viewModel: PostViewModel = viewModel()) {
    val estado by viewModel.uiState.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    var titulo by rememberSaveable { mutableStateOf("") }
    var cuerpo by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Reportes en la nube", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it; viewModel.limpiarMensaje() },
            label = { Text("Título del reporte") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = cuerpo,
            onValueChange = { cuerpo = it; viewModel.limpiarMensaje() },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    viewModel.publicarReporte(titulo, cuerpo)
                    if (titulo.isNotBlank() && cuerpo.isNotBlank()) {
                        titulo = ""; cuerpo = ""
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Publicar (POST)") }
            OutlinedButton(
                onClick = { viewModel.cargarPublicaciones() },
                modifier = Modifier.weight(1f)
            ) { Text("Recargar (GET)") }
        }

        mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (val s = estado) {
                is PostUiState.Cargando -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator()
                    Text("Cargando ⏳")
                }

                is PostUiState.Error -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("❌ ${s.mensaje}", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.cargarPublicaciones() }) { Text("Reintentar") }
                }

                is PostUiState.Exito -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(s.posts, key = { it.id ?: it.hashCode() }) { post ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text("#${post.id} · ${post.title}", style = MaterialTheme.typography.titleSmall)
                                Text(post.body, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}