package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.RadioAlarm
import com.example.model.RadioStation
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RadioPreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("radio_app_prefs", Context.MODE_PRIVATE)

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val alarmsType = Types.newParameterizedType(List::class.java, RadioAlarmDto::class.java)
    private val alarmsAdapter = moshi.adapter<List<RadioAlarmDto>>(alarmsType)

    private val customStationsType = Types.newParameterizedType(List::class.java, RadioStationDto::class.java)
    private val customStationsAdapter = moshi.adapter<List<RadioStationDto>>(customStationsType)

    private val _alarmsFlow = MutableStateFlow<List<RadioAlarm>>(emptyList())
    val alarmsFlow: StateFlow<List<RadioAlarm>> = _alarmsFlow.asStateFlow()

    private val _favoritesFlow = MutableStateFlow<Set<String>>(emptySet())
    val favoritesFlow: StateFlow<Set<String>> = _favoritesFlow.asStateFlow()

    private val _lastStationFlow = MutableStateFlow(RadioStation.RADIO_AUTENTICA_MEDELLIN)
    val lastStationFlow: StateFlow<RadioStation> = _lastStationFlow.asStateFlow()

    private val _customStationsFlow = MutableStateFlow<List<RadioStation>>(emptyList())
    val customStationsFlow: StateFlow<List<RadioStation>> = _customStationsFlow.asStateFlow()

    private val _settingsFlow = MutableStateFlow(AppSettings())
    val settingsFlow: StateFlow<AppSettings> = _settingsFlow.asStateFlow()

    init {
        loadFavorites()
        loadCustomStations()
        loadAlarms()
        loadLastStation()
        loadSettings()
    }

    private fun loadFavorites() {
        val favs = prefs.getStringSet(KEY_FAVORITES, setOf(RadioStation.RADIO_AUTENTICA_MEDELLIN.id)) ?: setOf(RadioStation.RADIO_AUTENTICA_MEDELLIN.id)
        _favoritesFlow.value = favs
    }

    fun toggleFavorite(stationId: String) {
        val current = _favoritesFlow.value.toMutableSet()
        if (current.contains(stationId)) {
            current.remove(stationId)
        } else {
            current.add(stationId)
        }
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
        _favoritesFlow.value = current
    }

    fun isFavorite(stationId: String): Boolean {
        return _favoritesFlow.value.contains(stationId)
    }

    private fun loadAlarms() {
        val json = prefs.getString(KEY_ALARMS, null)
        if (json.isNullOrBlank()) {
            // Default initial alarm at 06:00 AM with Radio Autentica Medellin and 1 hour auto-off
            val defaultAlarm = RadioAlarm(
                id = "default_alarm_autentica",
                label = "Devocional con Radio Auténtica",
                hour = 6,
                minute = 0,
                daysOfWeek = setOf(1, 2, 3, 4, 5, 6, 7),
                stationId = RadioStation.RADIO_AUTENTICA_MEDELLIN.id,
                stationName = RadioStation.RADIO_AUTENTICA_MEDELLIN.name,
                streamUrl = RadioStation.RADIO_AUTENTICA_MEDELLIN.streamUrl,
                isEnabled = false,
                autoOffMinutes = 60
            )
            saveAlarms(listOf(defaultAlarm))
        } else {
            try {
                val dtos = alarmsAdapter.fromJson(json) ?: emptyList()
                val updatedModels = dtos.map { dto ->
                    val model = dto.toModel()
                    if (model.streamUrl.contains("real2.streaming-co.com") || model.stationId == RadioStation.RADIO_AUTENTICA_MEDELLIN.id) {
                        model.copy(streamUrl = RadioStation.RADIO_AUTENTICA_MEDELLIN.streamUrl)
                    } else {
                        model
                    }
                }
                _alarmsFlow.value = updatedModels
            } catch (e: Exception) {
                _alarmsFlow.value = emptyList()
            }
        }
    }

    fun saveAlarms(alarms: List<RadioAlarm>) {
        _alarmsFlow.value = alarms
        try {
            val dtos = alarms.map { RadioAlarmDto.fromModel(it) }
            val json = alarmsAdapter.toJson(dtos)
            prefs.edit().putString(KEY_ALARMS, json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAlarms(): List<RadioAlarm> = _alarmsFlow.value

    fun getAlarmById(id: String): RadioAlarm? = _alarmsFlow.value.find { it.id == id }

    fun addOrUpdateAlarm(alarm: RadioAlarm) {
        val list = _alarmsFlow.value.toMutableList()
        val index = list.indexOfFirst { it.id == alarm.id }
        if (index >= 0) {
            list[index] = alarm
        } else {
            list.add(alarm)
        }
        saveAlarms(list)
    }

    fun deleteAlarm(alarmId: String) {
        val list = _alarmsFlow.value.filterNot { it.id == alarmId }
        saveAlarms(list)
    }

    private fun loadCustomStations() {
        val json = prefs.getString(KEY_CUSTOM_STATIONS, null)
        if (!json.isNullOrBlank()) {
            try {
                val dtos = customStationsAdapter.fromJson(json) ?: emptyList()
                _customStationsFlow.value = dtos.map { it.toModel() }
            } catch (e: Exception) {
                _customStationsFlow.value = emptyList()
            }
        }
    }

    fun addCustomStation(station: RadioStation) {
        val list = _customStationsFlow.value.toMutableList()
        list.removeAll { it.id == station.id || it.streamUrl == station.streamUrl }
        list.add(0, station)
        _customStationsFlow.value = list
        try {
            val dtos = list.map { RadioStationDto.fromModel(it) }
            val json = customStationsAdapter.toJson(dtos)
            prefs.edit().putString(KEY_CUSTOM_STATIONS, json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadLastStation() {
        val name = prefs.getString(KEY_LAST_STATION_NAME, RadioStation.RADIO_AUTENTICA_MEDELLIN.name) ?: RadioStation.RADIO_AUTENTICA_MEDELLIN.name
        var url = prefs.getString(KEY_LAST_STATION_URL, RadioStation.RADIO_AUTENTICA_MEDELLIN.streamUrl) ?: RadioStation.RADIO_AUTENTICA_MEDELLIN.streamUrl
        if (url.contains("real2.streaming-co.com") || name.contains("Auténtica", ignoreCase = true)) {
            url = RadioStation.RADIO_AUTENTICA_MEDELLIN.streamUrl
        }
        val freq = prefs.getString(KEY_LAST_STATION_FREQ, RadioStation.RADIO_AUTENTICA_MEDELLIN.frequency) ?: RadioStation.RADIO_AUTENTICA_MEDELLIN.frequency
        val city = prefs.getString(KEY_LAST_STATION_CITY, RadioStation.RADIO_AUTENTICA_MEDELLIN.city) ?: RadioStation.RADIO_AUTENTICA_MEDELLIN.city

        _lastStationFlow.value = RadioStation(
            id = "last_played",
            name = name,
            streamUrl = url,
            frequency = freq,
            city = city,
            country = "Colombia"
        )
    }

    fun saveLastStation(station: RadioStation) {
        _lastStationFlow.value = station
        prefs.edit()
            .putString(KEY_LAST_STATION_NAME, station.name)
            .putString(KEY_LAST_STATION_URL, station.streamUrl)
            .putString(KEY_LAST_STATION_FREQ, station.frequency)
            .putString(KEY_LAST_STATION_CITY, station.city)
            .apply()
    }

    private fun loadSettings() {
        val autoOff = prefs.getInt(KEY_DEFAULT_AUTO_OFF, 60)
        val wake = prefs.getBoolean(KEY_DEFAULT_WAKE, true)
        val fadeIn = prefs.getBoolean(KEY_DEFAULT_FADE_IN, true)
        val vol = prefs.getFloat(KEY_DEFAULT_VOLUME, 0.9f)
        val stId = prefs.getString(KEY_DEFAULT_STATION_ID, RadioStation.RADIO_AUTENTICA_MEDELLIN.id) ?: RadioStation.RADIO_AUTENTICA_MEDELLIN.id

        _settingsFlow.value = AppSettings(
            defaultAutoOffMinutes = autoOff,
            wakeScreenOnAlarm = wake,
            fadeInVolume = fadeIn,
            alarmVolume = vol,
            defaultStationId = stId
        )
    }

    fun updateSettings(settings: AppSettings) {
        _settingsFlow.value = settings
        prefs.edit()
            .putInt(KEY_DEFAULT_AUTO_OFF, settings.defaultAutoOffMinutes)
            .putBoolean(KEY_DEFAULT_WAKE, settings.wakeScreenOnAlarm)
            .putBoolean(KEY_DEFAULT_FADE_IN, settings.fadeInVolume)
            .putFloat(KEY_DEFAULT_VOLUME, settings.alarmVolume)
            .putString(KEY_DEFAULT_STATION_ID, settings.defaultStationId)
            .apply()
    }

    companion object {
        private const val KEY_FAVORITES = "pref_favorites"
        private const val KEY_ALARMS = "pref_alarms"
        private const val KEY_CUSTOM_STATIONS = "pref_custom_stations"
        private const val KEY_LAST_STATION_NAME = "pref_last_station_name"
        private const val KEY_LAST_STATION_URL = "pref_last_station_url"
        private const val KEY_LAST_STATION_FREQ = "pref_last_station_freq"
        private const val KEY_LAST_STATION_CITY = "pref_last_station_city"
        private const val KEY_DEFAULT_AUTO_OFF = "pref_default_auto_off"
        private const val KEY_DEFAULT_WAKE = "pref_default_wake"
        private const val KEY_DEFAULT_FADE_IN = "pref_default_fade_in"
        private const val KEY_DEFAULT_VOLUME = "pref_default_volume"
        private const val KEY_DEFAULT_STATION_ID = "pref_default_station_id"
    }
}

data class AppSettings(
    val defaultAutoOffMinutes: Int = 60,
    val wakeScreenOnAlarm: Boolean = true,
    val fadeInVolume: Boolean = true,
    val alarmVolume: Float = 0.9f,
    val defaultStationId: String = RadioStation.RADIO_AUTENTICA_MEDELLIN.id
)

data class RadioAlarmDto(
    val id: String,
    val label: String,
    val hour: Int,
    val minute: Int,
    val daysOfWeek: List<Int>,
    val stationId: String,
    val stationName: String,
    val streamUrl: String,
    val isEnabled: Boolean,
    val autoOffMinutes: Int,
    val wakeScreen: Boolean,
    val volume: Float
) {
    fun toModel() = RadioAlarm(
        id = id,
        label = label,
        hour = hour,
        minute = minute,
        daysOfWeek = daysOfWeek.toSet(),
        stationId = stationId,
        stationName = stationName,
        streamUrl = streamUrl,
        isEnabled = isEnabled,
        autoOffMinutes = autoOffMinutes,
        wakeScreen = wakeScreen,
        volume = volume
    )

    companion object {
        fun fromModel(m: RadioAlarm) = RadioAlarmDto(
            id = m.id,
            label = m.label,
            hour = m.hour,
            minute = m.minute,
            daysOfWeek = m.daysOfWeek.toList(),
            stationId = m.stationId,
            stationName = m.stationName,
            streamUrl = m.streamUrl,
            isEnabled = m.isEnabled,
            autoOffMinutes = m.autoOffMinutes,
            wakeScreen = m.wakeScreen,
            volume = m.volume
        )
    }
}

data class RadioStationDto(
    val id: String,
    val name: String,
    val streamUrl: String,
    val frequency: String,
    val country: String,
    val city: String,
    val description: String,
    val favicon: String,
    val tags: String
) {
    fun toModel() = RadioStation(
        id = id,
        name = name,
        streamUrl = streamUrl,
        frequency = frequency,
        country = country,
        city = city,
        description = description,
        favicon = favicon,
        tags = tags
    )

    companion object {
        fun fromModel(m: RadioStation) = RadioStationDto(
            id = m.id,
            name = m.name,
            streamUrl = m.streamUrl,
            frequency = m.frequency,
            country = m.country,
            city = m.city,
            description = m.description,
            favicon = m.favicon,
            tags = m.tags
        )
    }
}
