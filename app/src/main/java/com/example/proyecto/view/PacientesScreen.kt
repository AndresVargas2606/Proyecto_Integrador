package com.example.proyecto.view



import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto.viewmodel.PacienteViewModel

@Composable
fun PacientesScreen(viewModel: PacienteViewModel = viewModel()) {
    val pacientes by viewModel.pacientes.collectAsState()

    var nombre by rememberSaveable { mutableStateOf("") }
    var edad by rememberSaveable { mutableStateOf("") }
    var documento by rememberSaveable { mutableStateOf("") }
    var diagnostico by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Gestión de pacientes", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre completo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = edad,
                onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) edad = it },
                label = { Text("Edad") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = documento,
                onValueChange = { documento = it },
                label = { Text("Documento") },
                singleLine = true,
                modifier = Modifier.weight(2f)
            )
        }
        OutlinedTextField(
            value = diagnostico,
            onValueChange = { diagnostico = it },
            label = { Text("Diagnóstico / observación (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = {
                error = viewModel.guardar(nombre, edad, documento, diagnostico)
                if (error == null) {
                    nombre = ""; edad = ""; documento = ""; diagnostico = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar paciente") }

        HorizontalDivider()
        Text("Registros guardados (${pacientes.size})", style = MaterialTheme.typography.titleMedium)

        if (pacientes.isEmpty()) {
            Text("Aún no hay pacientes registrados.")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(pacientes, key = { it.id }) { paciente ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(paciente.nombre, style = MaterialTheme.typography.titleMedium)
                            Text("Edad: ${paciente.edad} · Doc: ${paciente.documento}")
                            if (paciente.diagnostico.isNotBlank()) Text(paciente.diagnostico)
                        }
                        IconButton(onClick = { viewModel.eliminar(paciente) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Eliminar a ${paciente.nombre}",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}