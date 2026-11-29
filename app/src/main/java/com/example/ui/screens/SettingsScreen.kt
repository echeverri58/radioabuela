package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSettings
import com.example.model.RadioStation
import com.example.ui.dialogs.StationPickerDialog
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceHighlight
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.RadioAmber
import com.example.ui.theme.RadioCyan
import com.example.util.PermissionUtils
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    availableStations: List<RadioStation>,
    onUpdateSettings: (AppSettings) -> Unit,
    onTestAlarm: (delaySeconds: Int, station: RadioStation, autoOffMinutes: Int) -> Unit
) {
    val context = LocalContext.current

    // Permission states
    var hasExactAlarm by remember { mutableStateOf(PermissionUtils.hasExactAlarmPermission(context)) }
    var hasOverlay by remember { mutableStateOf(PermissionUtils.hasOverlayPermission(context)) }
    var isBatteryIgnored by remember { mutableStateOf(PermissionUtils.isIgnoringBatteryOptimizations(context)) }
    var hasNotification by remember { mutableStateOf(PermissionUtils.hasNotificationPermission(context)) }

    var showStationPicker by remember { mutableStateOf(false) }
    var testCountdown by remember { mutableStateOf<Int?>(null) }

    // Periodically refresh permission states
    LaunchedEffect(Unit) {
        while (true) {
            hasExactAlarm = PermissionUtils.hasExactAlarmPermission(context)
            hasOverlay = PermissionUtils.hasOverlayPermission(context)
            isBatteryIgnored = PermissionUtils.isIgnoringBatteryOptimizations(context)
            hasNotification = PermissionUtils.hasNotificationPermission(context)
            delay(1500L)
        }
    }

    val selectedDefaultStation = availableStations.find { it.id == settings.defaultStationId }
        ?: RadioStation.RADIO_AUTENTICA_MEDELLIN

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp)
            .testTag("settings_screen"),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Configuración",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Desbloqueo, permisos y preferencias de alarma",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(RadioAmber.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = null,
                        tint = RadioAmber,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Section: Test Alarm in 10 seconds
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF1E1A10)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, RadioAmber.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(RadioAmber, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Alarm, contentDescription = null, tint = Color.Black)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Probar Encendido de Pantalla",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Prueba real en 10 segundos con pantalla apagada",
                                fontSize = 12.sp,
                                color = RadioAmber
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Al presionar el botón, tendrás 10 segundos para bloquear tu celular. Comprobarás que la pantalla se enciende sola sobre el bloqueo y comenzará a sonar ${selectedDefaultStation.name}.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    if (testCountdown != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RadioAmber.copy(alpha = 0.2f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⏳ ¡Bloquea tu pantalla ahora! Sonará en $testCountdown s",
                                color = RadioAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                onTestAlarm(10, selectedDefaultStation, 2)
                                testCountdown = 10
                                Toast.makeText(
                                    context,
                                    "¡Alarma programada! Bloquea tu teléfono ahora para probar",
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RadioAmber),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_test_alarm_10s")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                            Spacer(Modifier.width(8.dp))
                            Text("Iniciar Prueba de 10 Segundos", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Section: Permisos y Desbloqueo de Pantalla
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = DarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkSurfaceHighlight, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LockOpen, contentDescription = null, tint = RadioCyan)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Permisos de Desbloqueo y Alarma",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Para que la radio se active puntualmente y encienda la pantalla aún estando el teléfono bloqueado o en reposo, activa los siguientes permisos:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    // 1. Alarmas exactas
                    PermissionRowItem(
                        title = "Alarmas Exactas",
                        subtitle = "Permite sonar al minuto exacto superando el modo reposo",
                        isGranted = hasExactAlarm,
                        icon = Icons.Default.Alarm,
                        onAction = { PermissionUtils.requestExactAlarmPermission(context) }
                    )

                    Spacer(Modifier.height(10.dp))

                    // 2. Mostrar sobre pantalla bloqueada / overlay
                    PermissionRowItem(
                        title = "Mostrar sobre Pantalla Bloqueada",
                        subtitle = "Enciende la pantalla y muestra los controles de apagado",
                        isGranted = hasOverlay,
                        icon = Icons.Default.ScreenLockPortrait,
                        onAction = { PermissionUtils.requestOverlayPermission(context) }
                    )

                    Spacer(Modifier.height(10.dp))

                    // 3. Ignorar ahorro de batería
                    PermissionRowItem(
                        title = "Optimización de Batería",
                        subtitle = "Evita que el sistema cierre la radio durante la noche",
                        isGranted = isBatteryIgnored,
                        icon = Icons.Default.BatteryAlert,
                        onAction = { PermissionUtils.requestIgnoreBatteryOptimizations(context) }
                    )

                    Spacer(Modifier.height(10.dp))

                    // 4. Notificaciones
                    PermissionRowItem(
                        title = "Notificaciones de Alarma",
                        subtitle = "Muestra la alerta y controles en la pantalla de bloqueo",
                        isGranted = hasNotification,
                        icon = Icons.Default.Notifications,
                        onAction = { PermissionUtils.openNotificationSettings(context) }
                    )

                    Spacer(Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = { PermissionUtils.openAppSettings(context) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Abrir Ajustes de la Aplicación", color = Color.White)
                    }
                }
            }
        }

        // Section: Configuración General de Alarmas
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = DarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkSurfaceHighlight, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Preferencias de Alarma",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(Modifier.height(14.dp))

                    // Wake Screen Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Encender pantalla al sonar",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Despierta el dispositivo automáticamente",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.wakeScreenOnAlarm,
                            onCheckedChange = {
                                onUpdateSettings(settings.copy(wakeScreenOnAlarm = it))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = RadioAmber
                            )
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Fade in volume toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Volumen gradual (Fade-In)",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Comienza suave y aumenta en 30 segundos",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.fadeInVolume,
                            onCheckedChange = {
                                onUpdateSettings(settings.copy(fadeInVolume = it))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = RadioAmber
                            )
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    // Auto-off default duration (1h, 2h prominently)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = RadioCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Apagado automático por defecto:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val autoOffOptions = listOf(
                            60 to "1 Hora (60 min)",
                            120 to "2 Horas (120 min)",
                            30 to "30 minutos",
                            15 to "15 minutos",
                            0 to "Sin apagado"
                        )
                        autoOffOptions.forEach { (mins, label) ->
                            FilterChip(
                                selected = settings.defaultAutoOffMinutes == mins,
                                onClick = {
                                    onUpdateSettings(settings.copy(defaultAutoOffMinutes = mins))
                                },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RadioCyan.copy(alpha = 0.25f),
                                    selectedLabelColor = RadioCyan
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Default Station for alarms
                    Text(
                        text = "Emisora predeterminada para alarmas:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )

                    Spacer(Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceHighlight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showStationPicker = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Radio, contentDescription = null, tint = RadioAmber)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedDefaultStation.name,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${selectedDefaultStation.frequency} • ${selectedDefaultStation.city}",
                                    fontSize = 11.sp,
                                    color = RadioAmber
                                )
                            }
                            Text("Cambiar", color = RadioCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Alarm Volume Slider
                    Text(
                        text = "Volumen de la alarma: ${(settings.alarmVolume * 100).toInt()}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )

                    Slider(
                        value = settings.alarmVolume,
                        onValueChange = {
                            onUpdateSettings(settings.copy(alarmVolume = it))
                        },
                        valueRange = 0.2f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = RadioAmber,
                            activeTrackColor = RadioAmber,
                            inactiveTrackColor = DarkSurfaceHighlight
                        )
                    )
                }
            }
        }

        // Section: Información de Emisora Principal
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceHighlight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Radio Auténtica de Medellín",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "HJDA 1260 AM - Cadena Radial Auténtica. Transmisión continua para Medellín, Antioquia y el mundo a través de internet.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }

    if (showStationPicker) {
        StationPickerDialog(
            availableStations = availableStations,
            selectedStation = selectedDefaultStation,
            onDismiss = { showStationPicker = false },
            onStationSelected = { station ->
                onUpdateSettings(settings.copy(defaultStationId = station.id))
                showStationPicker = false
            }
        )
    }
}

@Composable
fun PermissionRowItem(
    title: String,
    subtitle: String,
    isGranted: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isGranted) Color(0xFF2E7D32).copy(alpha = 0.5f) else Color(0xFFF57C00).copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (isGranted) Color(0xFF4CAF50) else Color(0xFFFF9800),
                modifier = Modifier.size(24.dp)
            )

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 13.sp
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.width(8.dp))

            if (isGranted) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1B5E20)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Activo",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Activar", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
