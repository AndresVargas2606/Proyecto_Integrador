package com.example.proyecto.view

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto.viewmodel.SensorViewModel

@Composable
fun SensorScreen(viewModel: SensorViewModel = viewModel()) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val lectura by viewModel.lectura.collectAsState()

    DisposableEffect(lifecycleOwner) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        viewModel.setDisponible(acelerometro != null)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                viewModel.actualizar(event.values[0], event.values[1], event.values[2])
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        var registrado = false

        fun iniciar() {
            if (!registrado && acelerometro != null) {
                registrado = sensorManager.registerListener(
                    listener, acelerometro, SensorManager.SENSOR_DELAY_UI
                )
                viewModel.setEscuchando(registrado)
            }
        }

        fun detener() {
            if (registrado) {
                sensorManager.unregisterListener(listener)
                registrado = false
            }
            viewModel.setEscuchando(false)
        }

        // Escucha solo en RESUMED: al minimizar (ON_PAUSE) o cambiar de pestaña se libera.
        val observer = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> iniciar()
                Lifecycle.Event.ON_PAUSE -> detener()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            detener()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Monitoreo físico", style = MaterialTheme.typography.headlineMedium)
        Text("Acelerómetro (m/s²)", style = MaterialTheme.typography.titleMedium)

        if (!lectura.disponible) {
            Text(
                "Este dispositivo no tiene acelerómetro.",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            Text(
                if (lectura.escuchando) "🟢 Escuchando en tiempo real" else "⏸️ Sensor en pausa",
                style = MaterialTheme.typography.bodyLarge
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EjeSensor("X", lectura.x)
                    EjeSensor("Y", lectura.y)
                    EjeSensor("Z", lectura.z)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Magnitud: %.2f m/s²".format(lectura.magnitud),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun EjeSensor(nombre: String, valor: Float) {
    // Rango visual de -20 a +20 m/s² mapeado a 0..1
    val progreso = ((valor + 20f) / 40f).coerceIn(0f, 1f)
    Column {
        Text("$nombre: %.2f".format(valor))
        LinearProgressIndicator(progress = { progreso }, modifier = Modifier.fillMaxWidth())
    }
}