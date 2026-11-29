package com.example.data

import com.example.model.RadioStation
import com.example.network.RadioBrowserApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RadioStationRepository(
    private val preferencesRepository: RadioPreferencesRepository,
    private val api: RadioBrowserApi = RadioBrowserApi.create()
) {
    suspend fun getFeaturedStations(): List<RadioStation> {
        val favorites = preferencesRepository.favoritesFlow.value
        val custom = preferencesRepository.customStationsFlow.value

        val all = mutableListOf<RadioStation>()
        // Add custom stations first
        all.addAll(custom)
        // Add default stations (Radio Autentica Medellin is first)
        RadioStation.DEFAULT_STATIONS.forEach { defaultStation ->
            if (all.none { it.id == defaultStation.id }) {
                all.add(defaultStation)
            }
        }

        return all.map { station ->
            station.copy(isFavorite = favorites.contains(station.id))
        }
    }

    suspend fun searchStations(query: String): List<RadioStation> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        val localMatches = getFeaturedStations().filter {
            it.name.contains(trimmed, ignoreCase = true) ||
            it.tags.contains(trimmed, ignoreCase = true) ||
            it.city.contains(trimmed, ignoreCase = true) ||
            it.country.contains(trimmed, ignoreCase = true)
        }

        if (trimmed.length < 2) {
            return@withContext localMatches
        }

        try {
            val remoteResults = api.searchStations(name = trimmed, limit = 30)
            val mapped = remoteResults
                .filter { !it.name.isNullOrBlank() && (!it.urlResolved.isNullOrBlank() || !it.url.isNullOrBlank()) }
                .map { dto ->
                    val streamUrl = (dto.urlResolved ?: dto.url ?: "").trim()
                    RadioStation(
                        id = dto.stationUuid ?: "uuid_${dto.name.hashCode()}",
                        name = dto.name?.trim().orEmpty(),
                        streamUrl = streamUrl,
                        frequency = if (!dto.codec.isNullOrBlank()) "${dto.codec.uppercase()} ${dto.bitrate ?: ""}k" else "En vivo",
                        country = dto.country?.trim() ?: "Mundial",
                        city = dto.state?.trim() ?: "",
                        favicon = dto.favicon?.trim() ?: "",
                        tags = dto.tags?.trim() ?: "",
                        isFavorite = preferencesRepository.isFavorite(dto.stationUuid ?: "")
                    )
                }

            // Merge local and remote avoiding duplicates by stream URL or name
            val merged = (localMatches + mapped).distinctBy { it.streamUrl }
            merged
        } catch (e: Exception) {
            localMatches
        }
    }

    suspend fun getColombiaStations(): List<RadioStation> = withContext(Dispatchers.IO) {
        try {
            val remote = api.getColombiaStations(limit = 35)
            val mapped = remote
                .filter { !it.name.isNullOrBlank() && (!it.urlResolved.isNullOrBlank() || !it.url.isNullOrBlank()) }
                .map { dto ->
                    RadioStation(
                        id = dto.stationUuid ?: "uuid_${dto.name.hashCode()}",
                        name = dto.name?.trim().orEmpty(),
                        streamUrl = (dto.urlResolved ?: dto.url ?: "").trim(),
                        frequency = if (!dto.codec.isNullOrBlank()) "${dto.codec.uppercase()}" else "Colombia",
                        country = "Colombia",
                        city = dto.state?.trim() ?: "Colombia",
                        favicon = dto.favicon?.trim() ?: "",
                        tags = dto.tags?.trim() ?: "",
                        isFavorite = preferencesRepository.isFavorite(dto.stationUuid ?: "")
                    )
                }

            val defaultColombia = getFeaturedStations().filter { it.country.equals("Colombia", ignoreCase = true) }
            (defaultColombia + mapped).distinctBy { it.streamUrl }
        } catch (e: Exception) {
            getFeaturedStations().filter { it.country.equals("Colombia", ignoreCase = true) }
        }
    }
}
