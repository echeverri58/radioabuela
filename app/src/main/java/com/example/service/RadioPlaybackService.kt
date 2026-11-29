package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.model.RadioStation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class PlaybackStatus {
    IDLE,
    BUFFERING,
    PLAYING,
    PAUSED,
    ERROR
}

data class PlaybackState(
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val currentStation: RadioStation? = null,
    val errorMessage: String? = null,
    val sleepTimerActive: Boolean = false,
    val sleepTimerTotalMinutes: Int = 0,
    val sleepTimerRemainingSeconds: Long = 0L,
    val volume: Float = 1.0f
) {
    val formattedRemainingTime: String
        get() {
            if (!sleepTimerActive || sleepTimerRemainingSeconds <= 0) return ""
            val m = sleepTimerRemainingSeconds / 60
            val s = sleepTimerRemainingSeconds % 60
            return String.format("%02d:%02d", m, s)
        }
}

object RadioPlaybackController {
    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    fun updateState(transform: (PlaybackState) -> PlaybackState) {
        _playbackState.value = transform(_playbackState.value)
    }

    fun playStation(context: Context, station: RadioStation, autoOffMinutes: Int = 0) {
        val intent = Intent(context, RadioPlaybackService::class.java).apply {
            action = RadioPlaybackService.ACTION_PLAY
            putExtra(RadioPlaybackService.EXTRA_STATION_ID, station.id)
            putExtra(RadioPlaybackService.EXTRA_STATION_NAME, station.name)
            putExtra(RadioPlaybackService.EXTRA_STATION_URL, station.streamUrl)
            putExtra(RadioPlaybackService.EXTRA_STATION_FREQ, station.frequency)
            putExtra(RadioPlaybackService.EXTRA_STATION_CITY, station.city)
            putExtra(RadioPlaybackService.EXTRA_AUTO_OFF_MINUTES, autoOffMinutes)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun pausePlayback(context: Context) {
        val intent = Intent(context, RadioPlaybackService::class.java).apply {
            action = RadioPlaybackService.ACTION_PAUSE
        }
        context.startService(intent)
    }

    fun resumePlayback(context: Context) {
        val intent = Intent(context, RadioPlaybackService::class.java).apply {
            action = RadioPlaybackService.ACTION_RESUME
        }
        context.startService(intent)
    }

    fun stopPlayback(context: Context) {
        val intent = Intent(context, RadioPlaybackService::class.java).apply {
            action = RadioPlaybackService.ACTION_STOP
        }
        context.startService(intent)
    }

    fun setSleepTimer(context: Context, minutes: Int) {
        val intent = Intent(context, RadioPlaybackService::class.java).apply {
            action = RadioPlaybackService.ACTION_SET_SLEEP_TIMER
            putExtra(RadioPlaybackService.EXTRA_AUTO_OFF_MINUTES, minutes)
        }
        context.startService(intent)
    }

    fun cancelSleepTimer(context: Context) {
        val intent = Intent(context, RadioPlaybackService::class.java).apply {
            action = RadioPlaybackService.ACTION_CANCEL_SLEEP_TIMER
        }
        context.startService(intent)
    }
}

class RadioPlaybackService : Service(), MediaPlayer.OnPreparedListener,
    MediaPlayer.OnErrorListener, MediaPlayer.OnCompletionListener {

    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private var audioManager: AudioManager? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)
    private var sleepTimerJob: Job? = null

    private var currentStation: RadioStation? = null
    private var currentVolume = 1.0f

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        initLocks()
        createNotificationChannel()
    }

    private fun initLocks() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
        wakeLock = powerManager?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "RadioAlarma:PlaybackWakeLock"
        )

        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        wifiLock = wifiManager?.createWifiLock(
            WifiManager.WIFI_MODE_FULL_HIGH_PERF,
            "RadioAlarma:PlaybackWifiLock"
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY -> {
                val stationId = intent.getStringExtra(EXTRA_STATION_ID) ?: ""
                val name = intent.getStringExtra(EXTRA_STATION_NAME) ?: "Radio"
                val url = intent.getStringExtra(EXTRA_STATION_URL) ?: ""
                val freq = intent.getStringExtra(EXTRA_STATION_FREQ) ?: ""
                val city = intent.getStringExtra(EXTRA_STATION_CITY) ?: ""
                val autoOff = intent.getIntExtra(EXTRA_AUTO_OFF_MINUTES, 0)

                val station = RadioStation(
                    id = stationId,
                    name = name,
                    streamUrl = url,
                    frequency = freq,
                    city = city
                )
                startStreaming(station, autoOff)
            }
            ACTION_PAUSE -> pauseStreaming()
            ACTION_RESUME -> resumeStreaming()
            ACTION_STOP -> stopStreamingAndSelf()
            ACTION_SET_SLEEP_TIMER -> {
                val minutes = intent.getIntExtra(EXTRA_AUTO_OFF_MINUTES, 0)
                startSleepTimer(minutes)
            }
            ACTION_CANCEL_SLEEP_TIMER -> cancelSleepTimer()
        }
        return START_NOT_STICKY
    }

    private fun startStreaming(station: RadioStation, autoOffMinutes: Int) {
        currentStation = station
        RadioPlaybackController.updateState {
            it.copy(
                status = PlaybackStatus.BUFFERING,
                currentStation = station,
                errorMessage = null
            )
        }

        startForeground(NOTIFICATION_ID, buildNotification("Conectando con ${station.name}..."))
        acquireLocks()

        requestAudioFocus()

        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(station.streamUrl)
                setOnPreparedListener(this@RadioPlaybackService)
                setOnErrorListener(this@RadioPlaybackService)
                setOnCompletionListener(this@RadioPlaybackService)
                currentVolume = 1.0f
                setVolume(1.0f, 1.0f)
                prepareAsync()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            RadioPlaybackController.updateState {
                it.copy(
                    status = PlaybackStatus.ERROR,
                    errorMessage = "Error al conectar con la emisora: ${e.localizedMessage ?: "URL inaccesible"}"
                )
            }
        }

        if (autoOffMinutes > 0) {
            startSleepTimer(autoOffMinutes)
        }
    }

    override fun onPrepared(mp: MediaPlayer?) {
        try {
            mp?.start()
            RadioPlaybackController.updateState {
                it.copy(status = PlaybackStatus.PLAYING, errorMessage = null)
            }
            updateNotification()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun pauseStreaming() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
                RadioPlaybackController.updateState {
                    it.copy(status = PlaybackStatus.PAUSED)
                }
                updateNotification()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun resumeStreaming() {
        try {
            requestAudioFocus()
            mediaPlayer?.start()
            RadioPlaybackController.updateState {
                it.copy(status = PlaybackStatus.PLAYING)
            }
            updateNotification()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopStreamingAndSelf() {
        cancelSleepTimer()
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.stop()
            }
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
        abandonAudioFocus()
        releaseLocks()

        RadioPlaybackController.updateState {
            it.copy(
                status = PlaybackStatus.IDLE,
                sleepTimerActive = false,
                sleepTimerRemainingSeconds = 0L
            )
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            cancelSleepTimer()
            return
        }

        val totalSeconds = minutes * 60L
        RadioPlaybackController.updateState {
            it.copy(
                sleepTimerActive = true,
                sleepTimerTotalMinutes = minutes,
                sleepTimerRemainingSeconds = totalSeconds
            )
        }
        updateNotification()

        sleepTimerJob = serviceScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining--
                val remCopy = remaining
                RadioPlaybackController.updateState {
                    it.copy(sleepTimerRemainingSeconds = remCopy)
                }

                // Smooth fade-out in final 30 seconds
                if (remaining <= 30) {
                    val fadeFactor = (remaining / 30f).coerceIn(0.05f, 1.0f)
                    try {
                        mediaPlayer?.setVolume(fadeFactor, fadeFactor)
                    } catch (ignored: Exception) {}
                }
            }

            // Timer completed: stop playback smoothly!
            stopStreamingAndSelf()
        }
    }

    private fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        RadioPlaybackController.updateState {
            it.copy(
                sleepTimerActive = false,
                sleepTimerTotalMinutes = 0,
                sleepTimerRemainingSeconds = 0L
            )
        }
        try {
            mediaPlayer?.setVolume(1.0f, 1.0f)
        } catch (ignored: Exception) {}
        updateNotification()
    }

    override fun onError(mp: MediaPlayer?, what: Int, extra: Int): Boolean {
        RadioPlaybackController.updateState {
            it.copy(
                status = PlaybackStatus.ERROR,
                errorMessage = "Señal interrumpida o formato no soportado (código: $what/$extra)"
            )
        }
        updateNotification()
        return true
    }

    override fun onCompletion(mp: MediaPlayer?) {
        // Streams normally don't complete unless server closed connection
        RadioPlaybackController.updateState {
            it.copy(status = PlaybackStatus.IDLE)
        }
    }

    private fun requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                .setOnAudioFocusChangeListener { focusChange ->
                    when (focusChange) {
                        AudioManager.AUDIOFOCUS_LOSS -> stopStreamingAndSelf()
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pauseStreaming()
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                            mediaPlayer?.setVolume(0.2f, 0.2f)
                        }
                        AudioManager.AUDIOFOCUS_GAIN -> {
                            mediaPlayer?.setVolume(1.0f, 1.0f)
                            if (RadioPlaybackController.playbackState.value.status == PlaybackStatus.PAUSED) {
                                resumeStreaming()
                            }
                        }
                    }
                }
                .build()
            audioFocusRequest?.let { audioManager?.requestAudioFocus(it) }
        } else {
            @Suppress("DEPRECATION")
            audioManager?.requestAudioFocus(
                null,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { audioManager?.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            audioManager?.abandonAudioFocus(null)
        }
    }

    private fun acquireLocks() {
        try {
            if (wakeLock?.isHeld == false) wakeLock?.acquire(24 * 60 * 60 * 1000L)
            if (wifiLock?.isHeld == false) wifiLock?.acquire()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun releaseLocks() {
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
            if (wifiLock?.isHeld == true) wifiLock?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Reproducción de Radio",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Controles de reproducción de radio"
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private var lastNotifiedStatus: PlaybackStatus? = null
    private var lastNotifiedStationId: String? = null

    private fun updateNotification(force: Boolean = false) {
        val station = currentStation ?: return
        val state = RadioPlaybackController.playbackState.value

        if (!force && state.status == lastNotifiedStatus && station.id == lastNotifiedStationId) {
            return
        }
        lastNotifiedStatus = state.status
        lastNotifiedStationId = station.id

        val subtitle = buildString {
            if (station.frequency.isNotBlank()) append(station.frequency).append(" • ")
            when (state.status) {
                PlaybackStatus.BUFFERING -> append("Sintonizando...")
                PlaybackStatus.PLAYING -> append("En vivo")
                PlaybackStatus.PAUSED -> append("En pausa")
                PlaybackStatus.ERROR -> append("Reconectando...")
                else -> append("Detenido")
            }
        }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(subtitle))
    }

    private fun buildNotification(subtitle: String): Notification {
        val station = currentStation
        val state = RadioPlaybackController.playbackState.value

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, RadioPlaybackService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPauseIntent = Intent(this, RadioPlaybackService::class.java).apply {
            action = if (state.status == PlaybackStatus.PLAYING) ACTION_PAUSE else ACTION_RESUME
        }
        val playPausePendingIntent = PendingIntent.getService(
            this,
            2,
            playPauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(station?.name ?: "Radio Alarma")
            .setContentText(subtitle)
            .setOngoing(state.status == PlaybackStatus.PLAYING || state.status == PlaybackStatus.BUFFERING)
            .setContentIntent(contentPendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOnlyAlertOnce(true)
            .setSilent(true)

        if (state.status == PlaybackStatus.PLAYING) {
            builder.addAction(android.R.drawable.ic_media_pause, "Pausar", playPausePendingIntent)
        } else {
            builder.addAction(android.R.drawable.ic_media_play, "Reproducir", playPausePendingIntent)
        }
        builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "Detener", stopPendingIntent)

        return builder.build()
    }

    override fun onDestroy() {
        stopStreamingAndSelf()
        serviceJob.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_ID = "radio_playback_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_PLAY = "com.example.radio.ACTION_PLAY"
        const val ACTION_PAUSE = "com.example.radio.ACTION_PAUSE"
        const val ACTION_RESUME = "com.example.radio.ACTION_RESUME"
        const val ACTION_STOP = "com.example.radio.ACTION_STOP"
        const val ACTION_SET_SLEEP_TIMER = "com.example.radio.ACTION_SET_SLEEP_TIMER"
        const val ACTION_CANCEL_SLEEP_TIMER = "com.example.radio.ACTION_CANCEL_SLEEP_TIMER"

        const val EXTRA_STATION_ID = "extra_station_id"
        const val EXTRA_STATION_NAME = "extra_station_name"
        const val EXTRA_STATION_URL = "extra_station_url"
        const val EXTRA_STATION_FREQ = "extra_station_freq"
        const val EXTRA_STATION_CITY = "extra_station_city"
        const val EXTRA_AUTO_OFF_MINUTES = "extra_auto_off_minutes"
    }
}
