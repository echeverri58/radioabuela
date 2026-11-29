package com.example.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.RadioAmber

@Composable
fun AddCustomStationDialog(
    onDismiss: () -> Unit,
    onAddStation: (name: String, url: String, frequency: String, city: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var streamUrl by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("Online") }
    var city by remember { mutableStateOf("Medellín") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("add_custom_station_dialog"),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Radio, contentDescription = null, tint = RadioAmber)
                Spacer(Modifier.width(8.dp))
                Text("Añadir Emisora Personalizada", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Nombre de la emisora") },
                    placeholder = { Text("ej. Mi Emisora") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_station_name")
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = streamUrl,
                    onValueChange = { streamUrl = it; error = null },
                    label = { Text("URL de transmisión (Stream)") },
                    placeholder = { Text("http:// o https://...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_station_url")
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = frequency,
                    onValueChange = { frequency = it },
                    label = { Text("Frecuencia o tipo (opcional)") },
                    placeholder = { Text("ej. 104.5 FM / Web") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Ciudad / País (opcional)") },
                    placeholder = { Text("ej. Medellín, Colombia") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(text = error!!, color = Color(0xFFFF5252), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || streamUrl.isBlank()) {
                        error = "Por favor ingresa nombre y URL del stream"
                    } else if (!streamUrl.startsWith("http://") && !streamUrl.startsWith("https://")) {
                        error = "La URL debe iniciar con http:// o https://"
                    } else {
                        onAddStation(name, streamUrl, frequency, city)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RadioAmber),
                modifier = Modifier.testTag("custom_station_save_button")
            ) {
                Text("Guardar y Sintonizar", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
