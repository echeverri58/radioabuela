package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AlarmAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RadioStation
import com.example.service.PlaybackState
import com.example.service.PlaybackStatus
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceHighlight
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.RadioAmber
import com.example.ui.theme.RadioCyan

@Composable
fun ExploreScreen(
    featuredStations: List<RadioStation>,
    colombiaStations: List<RadioStation>,
    searchResults: List<RadioStation>,
    searchQuery: String,
    isSearching: Boolean,
    currentPlayingStation: RadioStation?,
    playbackState: PlaybackState,
    onSearchQueryChange: (String) -> Unit,
    onPlayStation: (RadioStation) -> Unit,
    onScheduleAlarmForStation: (RadioStation) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenAddCustomStationDialog: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("Todas") }

    val filterChips = listOf("Todas", "Colombia & Medellín", "Cristianas", "Noticias", "Favoritas")

    val displayList = when {
        searchQuery.isNotBlank() -> searchResults
        selectedFilter == "Colombia & Medellín" -> {
            (featuredStations + colombiaStations).filter {
                it.country.contains("Colombia", ignoreCase = true) || it.city.contains("Medellín", ignoreCase = true)
            }.distinctBy { it.streamUrl }
        }
        selectedFilter == "Cristianas" -> {
            featuredStations.filter {
                it.tags.contains("cristiana", ignoreCase = true) ||
                it.name.contains("autentica", ignoreCase = true) ||
                it.name.contains("bendicion", ignoreCase = true)
            }
        }
        selectedFilter == "Noticias" -> {
            (featuredStations + colombiaStations).filter {
                it.tags.contains("noticias", ignoreCase = true) || it.tags.contains("news", ignoreCase = true)
            }.distinctBy { it.streamUrl }
        }
        selectedFilter == "Favoritas" -> {
            (featuredStations + colombiaStations).filter { it.isFavorite }.distinctBy { it.streamUrl }
        }
        else -> (featuredStations + colombiaStations).distinctBy { it.streamUrl }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp)
            .testTag("explore_screen"),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        text = "Emisoras del Mundo",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Busca miles de estaciones globales y locales",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(RadioCyan.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Public,
                        contentDescription = null,
                        tint = RadioCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Buscar por nombre, ciudad o país...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = RadioAmber)
                },
                trailingIcon = {
                    if (isSearching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = RadioAmber,
                            strokeWidth = 2.dp
                        )
                    } else if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar", tint = Color.Gray)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RadioAmber,
                    unfocusedBorderColor = DarkSurfaceHighlight,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("station_search_input")
            )
        }

        // Add Custom Station Button
        item {
            OutlinedButton(
                onClick = onOpenAddCustomStationDialog,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_custom_station_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = RadioAmber)
                Spacer(Modifier.width(8.dp))
                Text("Añadir mi propia emisora con URL", color = RadioAmber, fontSize = 13.sp)
            }
        }

        // Quick Filter Chips (when not actively searching)
        if (searchQuery.isEmpty()) {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filterChips) { chip ->
                        FilterChip(
                            selected = selectedFilter == chip,
                            onClick = { selectedFilter = chip },
                            label = { Text(chip, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RadioAmber,
                                selectedLabelColor = Color.Black
                            )
                        )
                    }
                }
            }
        }

        // Station Count Indicator
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (searchQuery.isNotEmpty())
                        "Resultados de búsqueda (${displayList.size})"
                    else
                        "Estaciones encontradas (${displayList.size})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Station List
        if (displayList.isEmpty() && !isSearching) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Radio,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "No se encontraron emisoras",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Intenta buscar por otro nombre o país",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(displayList, key = { it.id + it.streamUrl }) { station ->
                val isCurrentlyPlaying = currentPlayingStation?.id == station.id &&
                        playbackState.status == PlaybackStatus.PLAYING

                ExploreStationItem(
                    station = station,
                    isPlaying = isCurrentlyPlaying,
                    onPlay = { onPlayStation(station) },
                    onScheduleAlarm = { onScheduleAlarmForStation(station) },
                    onToggleFavorite = { onToggleFavorite(station.id) }
                )
            }
        }
    }
}

@Composable
fun ExploreStationItem(
    station: RadioStation,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onScheduleAlarm: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.CardDefaults.elevatedCardColors(
            containerColor = DarkSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isPlaying) RadioAmber else DarkSurfaceHighlight,
                RoundedCornerShape(16.dp)
            )
            .clickable { onPlay() }
            .testTag("station_card_${station.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Play / Pause Icon badge
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        if (isPlaying) RadioAmber else DarkSurfaceVariant,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isPlaying) Icons.Default.Radio else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Reproduciendo" else "Reproducir",
                    tint = if (isPlaying) Color.Black else Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            // Station Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = station.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = "${station.city.ifEmpty { station.country }} • ${station.frequency.ifEmpty { "En vivo" }}",
                    fontSize = 12.sp,
                    color = if (isPlaying) RadioAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Action buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RadioCyan.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RadioCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable { onScheduleAlarm() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Default.AlarmAdd,
                            contentDescription = "Poner como Alarma",
                            tint = RadioCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Alarma",
                            color = RadioCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        if (station.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (station.isFavorite) Color(0xFFFF5252) else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
