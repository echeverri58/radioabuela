package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RadioAlarm
import com.example.model.RadioStation
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.RadioAmber
import com.example.ui.theme.RadioCyan

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmEditDialog(
    initialAlarm: RadioAlarm?,
    availableStations: List<RadioStation>,
    onDismiss: () -> Unit,
    onSave: (RadioAlarm) -> Unit
) {
    val initialHour = initialAlarm?.hour ?: 6
    val initialMinute = initialAlarm?.minute ?: 0
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )

    var label by remember { mutableStateOf(initialAlarm?.label ?: "Alarma Radio Auténtica") }
    var selectedDays by remember {
        mutableStateOf(initialAlarm?.daysOfWeek ?: setOf(1, 2, 3, 4, 5, 6, 7))
    }
    var selectedStation by remember {
        mutableStateOf(
            availableStations.find { it.id == initialAlarm?.stationId }
                ?: availableStations.find { it.id == RadioStation.RADIO_AUTENTICA_MEDELLIN.id }
                ?: RadioStation.RADIO_AUTENTICA_MEDELLIN
        )
    }
    var autoOffMinutes by remember {
        mutableIntStateOf(initialAlarm?.autoOffMinutes ?: 60)
    }
    var stationDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("alarm_edit_dialog"),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Alarm,
                    contentDescription = null,
                    tint = RadioAmber,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (initialAlarm == null) "Nueva Alarma de Radio" else "Editar Alarma",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Time Picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }

                Spacer(Modifier.height(8.dp))

                // Label field
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Nombre de la alarma") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("alarm_label_input")
                )

                Spacer(Modifier.height(16.dp))

                // Station Selection Card with direct picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Emisora a sintonizar:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TextButton(onClick = { stationDropdownExpanded = true }) {
                        Text("Cambiar emisora...", color = RadioAmber, fontSize = 12.sp)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, RadioAmber.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { stationDropdownExpanded = true }
                        .testTag("alarm_select_station_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(RadioAmber.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Radio,
                                contentDescription = null,
                                tint = RadioAmber,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedStation.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${selectedStation.frequency.ifEmpty { "En vivo" }} • ${selectedStation.city.ifEmpty { selectedStation.country }}",
                                fontSize = 12.sp,
                                color = RadioAmber
                            )
                        }
                    }
                }

                if (stationDropdownExpanded) {
                    StationPickerDialog(
                        availableStations = availableStations,
                        selectedStation = selectedStation,
                        onDismiss = { stationDropdownExpanded = false },
                        onStationSelected = { station ->
                            selectedStation = station
                            stationDropdownExpanded = false
                        }
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Repetition Days
                Text(
                    text = "Días de repetición:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                )

                val dayList = listOf(
                    1 to "L",
                    2 to "M",
                    3 to "M",
                    4 to "J",
                    5 to "V",
                    6 to "S",
                    7 to "D"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dayList.forEach { (dayNum, dayLabel) ->
                        val isSelected = selectedDays.contains(dayNum)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) RadioAmber else Color.White.copy(alpha = 0.08f))
                                .border(
                                    1.dp,
                                    if (isSelected) RadioAmber else Color.White.copy(alpha = 0.2f),
                                    CircleShape
                                )
                                .clickable {
                                    selectedDays = if (isSelected) {
                                        selectedDays - dayNum
                                    } else {
                                        selectedDays + dayNum
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayLabel,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Auto-off (Sleep timer)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        tint = RadioCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Apagado automático (Sleep Timer):",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val options = listOf(
                        60 to "1 hora (60m)",
                        120 to "2 horas (120m)",
                        30 to "30 min",
                        15 to "15 min",
                        0 to "Sin apagado"
                    )
                    options.forEach { (mins, text) ->
                        FilterChip(
                            selected = autoOffMinutes == mins,
                            onClick = { autoOffMinutes = mins },
                            label = { Text(text, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RadioCyan.copy(alpha = 0.25f),
                                selectedLabelColor = RadioCyan
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = (initialAlarm ?: RadioAlarm(
                        hour = timePickerState.hour,
                        minute = timePickerState.minute
                    )).copy(
                        label = label.ifBlank { "Alarma Radio" },
                        hour = timePickerState.hour,
                        minute = timePickerState.minute,
                        daysOfWeek = selectedDays,
                        stationId = selectedStation.id,
                        stationName = selectedStation.name,
                        streamUrl = selectedStation.streamUrl,
                        autoOffMinutes = autoOffMinutes,
                        isEnabled = true
                    )
                    onSave(updated)
                },
                colors = ButtonDefaults.buttonColors(containerColor = RadioAmber),
                modifier = Modifier.testTag("alarm_save_button")
            ) {
                Text("Guardar Alarma", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
