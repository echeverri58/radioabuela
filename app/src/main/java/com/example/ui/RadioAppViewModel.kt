package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.RadioAlarmScheduler
import com.example.data.RadioPreferencesRepository
import com.example.data.RadioStationRepository
import com.example.model.RadioAlarm
import com.example.model.RadioStation
import com.example.service.PlaybackState
import com.example.service.PlaybackStatus
import com.example.service.RadioPlaybackController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RadioAppViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = RadioPreferencesRepository(application)
    private val stationRepo = RadioStationRepository(prefsRepo)
    private val alarmScheduler = RadioAlarmScheduler(application)

    val playbackState: StateFlow<PlaybackState> = RadioPlaybackController.playbackState
    val alarms: StateFlow<List<RadioAlarm>> = prefsRepo.alarmsFlow
    val favorites: StateFlow<Set<String>> = prefsRepo.favoritesFlow
    val settings = prefsRepo.settingsFlow

    private val _currentStation = MutableStateFlow(RadioStation.RADIO_AUTENTICA_MEDELLIN)
    val currentStation: StateFlow<RadioStation> = _currentStation.asStateFlow()

    private val _featuredStations = MutableStateFlow<List<RadioStation>>(emptyList())
    val featuredStations: StateFlow<List<RadioStation>> = _featuredStations.asStateFlow()

    private val _colombiaStations = MutableStateFlow<List<RadioStation>>(emptyList())
    val colombiaStations: StateFlow<List<RadioStation>> = _colombiaStations.asStateFlow()

    private val _searchResults = MutableStateFlow<List<RadioStation>>(emptyList())
    val searchResults: StateFlow<List<RadioStation>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var searchJob: Job? = null

    init {
        // Load initial station from preferences or fallback to Radio Autentica Medellin
        viewModelScope.launch {
            val last = prefsRepo.lastStationFlow.value
            _currentStation.value = if (last.streamUrl.isNotBlank()) last else RadioStation.RADIO_AUTENTICA_MEDELLIN
            loadStations()
        }
    }

    fun loadStations() {
        viewModelScope.launch {
            _featuredStations.value = stationRepo.getFeaturedStations()
            _colombiaStations.value = stationRepo.getColombiaStations()
        }
    }

    fun selectAndPlayStation(station: RadioStation, autoOffMinutes: Int = 0) {
        _currentStation.value = station
        prefsRepo.saveLastStation(station)
        RadioPlaybackController.playStation(getApplication(), station, autoOffMinutes)
    }

    fun togglePlayPause() {
        val state = playbackState.value
        val station = _currentStation.value
        when (state.status) {
            PlaybackStatus.PLAYING -> RadioPlaybackController.pausePlayback(getApplication())
            PlaybackStatus.PAUSED -> RadioPlaybackController.resumePlayback(getApplication())
            else -> RadioPlaybackController.playStation(getApplication(), station)
        }
    }

    fun stopPlayback() {
        RadioPlaybackController.stopPlayback(getApplication())
    }

    fun setSleepTimer(minutes: Int) {
        RadioPlaybackController.setSleepTimer(getApplication(), minutes)
    }

    fun cancelSleepTimer() {
        RadioPlaybackController.cancelSleepTimer(getApplication())
    }

    fun toggleFavorite(stationId: String) {
        prefsRepo.toggleFavorite(stationId)
        viewModelScope.launch {
            _featuredStations.value = stationRepo.getFeaturedStations()
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }

        searchJob = viewModelScope.launch {
            _isSearching.value = true
            delay(400L) // Debounce
            val results = stationRepo.searchStations(query)
            _searchResults.value = results
            _isSearching.value = false
        }
    }

    fun saveAlarm(alarm: RadioAlarm) {
        prefsRepo.addOrUpdateAlarm(alarm)
        if (alarm.isEnabled) {
            alarmScheduler.scheduleAlarm(alarm)
        } else {
            alarmScheduler.cancelAlarm(alarm)
        }
    }

    fun toggleAlarm(alarmId: String) {
        val alarm = alarms.value.find { it.id == alarmId } ?: return
        val updated = alarm.copy(isEnabled = !alarm.isEnabled)
        saveAlarm(updated)
    }

    fun deleteAlarm(alarmId: String) {
        val alarm = alarms.value.find { it.id == alarmId }
        alarm?.let { alarmScheduler.cancelAlarm(it) }
        prefsRepo.deleteAlarm(alarmId)
    }

    fun addCustomStation(name: String, streamUrl: String, frequency: String = "Personalizada", city: String = "Medellín") {
        if (name.isBlank() || streamUrl.isBlank()) return
        val newStation = RadioStation(
            id = "custom_${System.currentTimeMillis()}",
            name = name.trim(),
            streamUrl = streamUrl.trim(),
            frequency = frequency.ifBlank { "Personalizada" },
            country = "Colombia",
            city = city.ifBlank { "Medellín" },
            isFavorite = true
        )
        prefsRepo.addCustomStation(newStation)
        viewModelScope.launch {
            _featuredStations.value = stationRepo.getFeaturedStations()
        }
        selectAndPlayStation(newStation)
    }

    fun updateSettings(newSettings: com.example.data.AppSettings) {
        prefsRepo.updateSettings(newSettings)
    }

    fun scheduleTestAlarm(delaySeconds: Int = 10, station: RadioStation? = null, autoOffMinutes: Int = 5) {
        val targetStation = station ?: _currentStation.value
        alarmScheduler.scheduleTestAlarm(delaySeconds, targetStation, autoOffMinutes)
    }
}
