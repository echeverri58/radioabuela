package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmAdd
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RadioStation
import com.example.service.PlaybackState
import com.example.service.PlaybackStatus
import com.example.ui.components.AudioWaveVisualizer
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceHighlight
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.RadioAmber
import com.example.ui.theme.RadioCyan

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainPlayerScreen(
    currentStation: RadioStation,
    playbackState: PlaybackState,
    featuredStations: List<RadioStation>,
    onTogglePlayPause: () -> Unit,
    onStopPlayback: () -> Unit,
    onSelectStation: (RadioStation) -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onCancelSleepTimer: () -> Unit,
    onOpenCustomSleepDialog: () -> Unit,
    onScheduleAlarmForStation: (RadioStation) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenSettings: () -> Unit = {}
) {
    val isPlaying = playbackState.status == PlaybackStatus.PLAYING
    val isBuffering = playbackState.status == PlaybackStatus.BUFFERING
    val isAutenticaSelected = currentStation.id == RadioStation.RADIO_AUTENTICA_MEDELLIN.id

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp)
            .testTag("main_player_screen"),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Header / Status
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Radio Alarma Mundial",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Sintonizador & Despertador Inteligente",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isPlaying) RadioAmber.copy(alpha = 0.2f) else DarkSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isPlaying) RadioAmber else Color.Transparent
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (isPlaying) RadioAmber else if (isBuffering) RadioCyan else Color.Gray,
                                        CircleShape
                                    )
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPlaying) "EN VIVO" else if (isBuffering) "CONECTANDO" else "EN ESPERA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPlaying) RadioAmber else if (isBuffering) RadioCyan else Color.Gray
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(38.dp)
                            .background(DarkSurfaceVariant, CircleShape)
                            .testTag("btn_header_settings")
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Configuración",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }


        // Quick Tune: Radio Auténtica Medellín Banner (if not already playing it)
        if (!isAutenticaSelected) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RadioAmber.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RadioAmber.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectStation(RadioStation.RADIO_AUTENTICA_MEDELLIN) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(RadioAmber, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Radio, contentDescription = null, tint = Color.Black)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Radio Auténtica Medellín (1260 AM)",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Toque aquí para sintonizar en vivo",
                                color = RadioAmber,
                                fontSize = 12.sp
                            )
                        }
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = RadioAmber)
                    }
                }
            }
        }

        // Hero Main Player Card
        item {
            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                colors = androidx.compose.material3.CardDefaults.elevatedCardColors(
                    containerColor = DarkSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkSurfaceHighlight, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Card Header (City / Country / Favorite)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DarkSurfaceVariant
                        ) {
                            Text(
                                text = "${currentStation.country} • ${currentStation.city.ifEmpty { "En vivo" }}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        IconButton(
                            onClick = { onToggleFavorite(currentStation.id) },
                            modifier = Modifier.testTag("toggle_favorite_button")
                        ) {
                            Icon(
                                if (currentStation.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorito",
                                tint = if (currentStation.isFavorite) Color(0xFFFF5252) else Color.Gray
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Station Name & Frequency
                    Text(
                        text = currentStation.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (currentStation.frequency.isNotBlank()) {
                        Text(
                            text = currentStation.frequency,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = RadioAmber,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    if (currentStation.description.isNotBlank()) {
                        Text(
                            text = currentStation.description,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 6.dp, start = 8.dp, end = 8.dp),
                            maxLines = 2
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Live Audio Wave Visualizer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .background(DarkSurfaceVariant, RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBuffering) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = RadioAmber,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "Conectando stream de audio...",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            AudioWaveVisualizer(
                                isPlaying = isPlaying,
                                barCount = 20,
                                maxHeight = 44.dp,
                                barColor = RadioAmber
                            )
                        }
                    }

                    // Error indicator if any
                    if (playbackState.status == PlaybackStatus.ERROR && playbackState.errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0x33FF5252),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Text(
                                text = "⚠️ ${playbackState.errorMessage}",
                                fontSize = 12.sp,
                                color = Color(0xFFFF8A80),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // Player Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Stop button
                        IconButton(
                            onClick = onStopPlayback,
                            modifier = Modifier
                                .size(48.dp)
                                .background(DarkSurfaceVariant, CircleShape)
                                .testTag("player_stop_button")
                        ) {
                            Icon(
                                Icons.Default.Stop,
                                contentDescription = "Detener",
                                tint = Color.White
                            )
                        }

                        Spacer(Modifier.width(24.dp))

                        // Large Play/Pause Toggle
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(RadioAmber, Color(0xFFF57C00))
                                    )
                                )
                                .clickable { onTogglePlayPause() }
                                .testTag("player_play_pause_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(32.dp),
                                    color = Color.Black,
                                    strokeWidth = 3.dp
                                )
                            } else {
                                Icon(
                                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                                    tint = Color.Black,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(24.dp))

                        // Direct alarm shortcut for current station
                        IconButton(
                            onClick = { onScheduleAlarmForStation(currentStation) },
                            modifier = Modifier
                                .size(48.dp)
                                .background(DarkSurfaceVariant, CircleShape)
                                .testTag("schedule_alarm_shortcut_button")
                        ) {
                            Icon(
                                Icons.Default.AlarmAdd,
                                contentDescription = "Programar alarma",
                                tint = RadioCyan
                            )
                        }
                    }
                }
            }
        }

        // Sleep Timer Card (1h, 2h, Custom, Cancel)
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = androidx.compose.material3.CardDefaults.elevatedCardColors(
                    containerColor = DarkSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkSurfaceHighlight, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.HourglassBottom,
                                contentDescription = null,
                                tint = RadioCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Apagado Automático (Sleep Timer)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        if (playbackState.sleepTimerActive) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = RadioCyan.copy(alpha = 0.2f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, RadioCyan)
                            ) {
                                Text(
                                    text = playbackState.formattedRemainingTime,
                                    color = RadioCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = if (playbackState.sleepTimerActive)
                            "La emisora se apagará sola al terminar el tiempo para ahorrar batería y datos."
                        else
                            "Programa el apagado automático con un toque para dormir o escuchar por tiempo límite:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(14.dp))

                    // Buttons row: 1h, 2h, Personalizado
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onSetSleepTimer(60) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (playbackState.sleepTimerActive && playbackState.sleepTimerTotalMinutes == 60)
                                    RadioCyan
                                else DarkSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("sleep_timer_1h_button")
                        ) {
                            Text(
                                text = "1 Hora",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (playbackState.sleepTimerActive && playbackState.sleepTimerTotalMinutes == 60)
                                    Color.Black
                                else Color.White
                            )
                        }

                        Button(
                            onClick = { onSetSleepTimer(120) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (playbackState.sleepTimerActive && playbackState.sleepTimerTotalMinutes == 120)
                                    RadioCyan
                                else DarkSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("sleep_timer_2h_button")
                        ) {
                            Text(
                                text = "2 Horas",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (playbackState.sleepTimerActive && playbackState.sleepTimerTotalMinutes == 120)
                                    Color.Black
                                else Color.White
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenCustomSleepDialog,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .height(46.dp)
                                .testTag("sleep_timer_custom_button")
                        ) {
                            Text("Más...", color = RadioCyan, fontSize = 13.sp)
                        }
                    }

                    if (playbackState.sleepTimerActive) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "Cancelar temporizador",
                                color = Color(0xFFFF5252),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clickable { onCancelSleepTimer() }
                                    .padding(vertical = 4.dp)
                                    .testTag("cancel_sleep_timer_text")
                            )
                        }
                    }
                }
            }
        }

        // Program Alarm Direct Action
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceHighlight),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onScheduleAlarmForStation(currentStation) }
                    .testTag("schedule_alarm_cta_button")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(RadioAmber.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Alarm,
                            contentDescription = null,
                            tint = RadioAmber,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Programar Alarma Despertador",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Despertar con ${currentStation.name} y auto-apagar",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        Icons.Default.Tune,
                        contentDescription = null,
                        tint = RadioAmber
                    )
                }
            }
        }

        // Quick Station Carousel
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Emisoras Rápidas",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(featuredStations) { station ->
                        val isSelected = station.id == currentStation.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) RadioAmber.copy(alpha = 0.2f) else DarkSurface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) RadioAmber else DarkSurfaceHighlight
                            ),
                            modifier = Modifier
                                .width(160.dp)
                                .clickable { onSelectStation(station) }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(
                                                if (isSelected) RadioAmber else DarkSurfaceVariant,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Radio,
                                            contentDescription = null,
                                            tint = if (isSelected) Color.Black else Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    if (station.isFavorite) {
                                        Icon(
                                            Icons.Default.Favorite,
                                            contentDescription = null,
                                            tint = Color(0xFFFF5252),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = station.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = station.frequency.ifEmpty { station.city },
                                    fontSize = 11.sp,
                                    color = if (isSelected) RadioAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
