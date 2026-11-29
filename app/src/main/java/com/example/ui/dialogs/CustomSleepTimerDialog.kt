package com.example.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.RadioAmber
import com.example.ui.theme.RadioCyan

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomSleepTimerDialog(
    currentMinutesRemaining: Long,
    isTimerActive: Boolean,
    onDismiss: () -> Unit,
    onSetTimer: (Int) -> Unit,
    onCancelTimer: () -> Unit
) {
    var selectedMinutes by remember { mutableStateOf(60) } // Default 1 hour
    var customMinutesInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("custom_sleep_timer_dialog"),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.HourglassBottom,
                    contentDescription = null,
                    tint = RadioCyan,
                    modifier = Modifier.width(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Apagado Automático (Sleep)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (isTimerActive && currentMinutesRemaining > 0) {
                    val mins = currentMinutesRemaining / 60
                    val secs = currentMinutesRemaining % 60
                    Text(
                        text = "⏳ Temporizador activo: apaga en ${String.format("%02d:%02d", mins, secs)} min",
                        color = RadioCyan,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(12.dp))
                } else {
                    Text(
                        text = "Elige cuándo deseas que la radio se apague sola para ahorrar batería:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                }

                // Presets (1h, 2h prominently)
                Text(
                    text = "Opciones rápidas:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val presets = listOf(
                        60 to "1 Hora (60 min)",
                        120 to "2 Horas (120 min)",
                        30 to "30 minutos",
                        45 to "45 minutos",
                        90 to "90 minutos",
                        180 to "3 Horas"
                    )
                    presets.forEach { (mins, label) ->
                        FilterChip(
                            selected = selectedMinutes == mins && customMinutesInput.isEmpty(),
                            onClick = {
                                selectedMinutes = mins
                                customMinutesInput = ""
                            },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RadioCyan.copy(alpha = 0.25f),
                                selectedLabelColor = RadioCyan
                            )
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Custom input
                OutlinedTextField(
                    value = customMinutesInput,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            customMinutesInput = input
                            input.toIntOrNull()?.let { selectedMinutes = it }
                        }
                    },
                    label = { Text("O escribe minutos personalizados") },
                    placeholder = { Text("ej. 75") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sleep_timer_custom_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalMinutes = customMinutesInput.toIntOrNull() ?: selectedMinutes
                    if (finalMinutes > 0) {
                        onSetTimer(finalMinutes)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RadioCyan),
                modifier = Modifier.testTag("sleep_timer_start_button")
            ) {
                Text(
                    text = "Iniciar (${customMinutesInput.toIntOrNull() ?: selectedMinutes} min)",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            Row {
                if (isTimerActive) {
                    TextButton(
                        onClick = onCancelTimer,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF5252))
                    ) {
                        Text("Desactivar")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cerrar")
                }
            }
        }
    )
}
