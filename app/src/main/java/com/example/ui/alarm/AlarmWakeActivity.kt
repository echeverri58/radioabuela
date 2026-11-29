package com.example.ui.alarm

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainActivity
import com.example.model.RadioAlarm
import com.example.alarm.RadioAlarmScheduler
import com.example.service.PlaybackStatus
import com.example.service.RadioPlaybackController
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RadioAmber
import com.example.ui.theme.RadioCyan
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AlarmWakeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wakeScreenAndUnlock()
        enableEdgeToEdge()

        val label = intent.getStringExtra(EXTRA_ALARM_LABEL) ?: "Alarma de Radio"
        val stationName = intent.getStringExtra(EXTRA_STATION_NAME) ?: "Radio Auténtica Medellín"
        val autoOffMinutes = intent.getIntExtra(EXTRA_AUTO_OFF_MINUTES, 60)

        setContent {
            MyApplicationTheme(darkTheme = true) {
                AlarmWakeScreen(
                    alarmLabel = label,
                    stationName = stationName,
                    autoOffMinutes = autoOffMinutes,
                    onDismiss = {
                        RadioPlaybackController.stopPlayback(this)
                        finish()
                    },
                    onSnooze = {
                        snoozeAlarm(autoOffMinutes, stationName)
                        finish()
                    },
                    onOpenApp = {
                        val mainIntent = Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(mainIntent)
                        finish()
                    }
                )
            }
        }
    }

    private fun snoozeAlarm(autoOffMinutes: Int, stationName: String) {
        RadioPlaybackController.stopPlayback(this)
        val cal = Calendar.getInstance().apply {
            add(Calendar.MINUTE, 10)
        }
        val snoozeAlarm = RadioAlarm(
            id = "snooze_${System.currentTimeMillis()}",
            label = "Posponer (10 min)",
            hour = cal.get(Calendar.HOUR_OF_DAY),
            minute = cal.get(Calendar.MINUTE),
            daysOfWeek = emptySet(),
            stationName = stationName,
            autoOffMinutes = autoOffMinutes,
            isEnabled = true
        )
        RadioAlarmScheduler(this).scheduleAlarm(snoozeAlarm)
    }

    private fun wakeScreenAndUnlock() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            km?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    companion object {
        const val EXTRA_ALARM_ID = "wake_alarm_id"
        const val EXTRA_ALARM_LABEL = "wake_alarm_label"
        const val EXTRA_STATION_NAME = "wake_station_name"
        const val EXTRA_AUTO_OFF_MINUTES = "wake_auto_off_minutes"
    }
}

@Composable
fun AlarmWakeScreen(
    alarmLabel: String,
    stationName: String,
    autoOffMinutes: Int,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit,
    onOpenApp: () -> Unit
) {
    val playbackState by RadioPlaybackController.playbackState.collectAsState()
    var currentTimeString by remember { mutableStateOf("") }
    var currentDateString by remember { mutableStateOf("") }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    LaunchedEffect(Unit) {
        val timeFmt = SimpleDateFormat("hh:mm", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "CO"))
        while (true) {
            val now = Date()
            currentTimeString = timeFmt.format(now)
            currentDateString = dateFmt.format(now).replaceFirstChar { it.uppercase() }
            delay(1000L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1E1005),
                        DarkBackground,
                        Color(0xFF090B10)
                    )
                )
            )
            .padding(24.dp)
            .testTag("alarm_wake_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Alarm Badge
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RadioAmber.copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(1.dp, RadioAmber.copy(alpha = 0.4f)),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Default.Alarm,
                        contentDescription = null,
                        tint = RadioAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = alarmLabel,
                        color = RadioAmber,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }

            // Big Clock
            Text(
                text = currentTimeString.ifEmpty { "06:00" },
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                letterSpacing = 2.sp,
                modifier = Modifier.testTag("alarm_wake_clock")
            )

            Text(
                text = currentDateString,
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Station Card with Pulse Visualizer
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1F1F2A),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF333344)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .scale(if (playbackState.status == PlaybackStatus.PLAYING) pulseScale else 1f)
                            .background(RadioAmber.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Radio,
                            contentDescription = null,
                            tint = RadioAmber,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = stationName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(6.dp))

                    val statusText = when (playbackState.status) {
                        PlaybackStatus.BUFFERING -> "Conectando señal en vivo..."
                        PlaybackStatus.PLAYING -> "● Transmitiendo en directo"
                        PlaybackStatus.PAUSED -> "Pausado"
                        PlaybackStatus.ERROR -> "Error de conexión con la emisora"
                        else -> "Iniciando audio..."
                    }

                    Text(
                        text = statusText,
                        fontSize = 13.sp,
                        color = if (playbackState.status == PlaybackStatus.PLAYING) RadioCyan else Color(0xFFFFB74D),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(Modifier.height(12.dp))

                    // Auto-off status
                    val autoOffNotice = if (playbackState.sleepTimerActive && playbackState.sleepTimerRemainingSeconds > 0) {
                        "Se apagará sola en ${playbackState.formattedRemainingTime}"
                    } else if (autoOffMinutes > 0) {
                        "Programado para apagarse en $autoOffMinutes min"
                    } else {
                        "Reproducción continua"
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.06f)
                    ) {
                        Text(
                            text = "⏱ $autoOffNotice",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(36.dp))

            // Action Buttons
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("alarm_dismiss_button")
            ) {
                Icon(Icons.Default.PowerSettingsNew, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Apagar Radio",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onSnooze,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("alarm_snooze_button")
                ) {
                    Icon(Icons.Default.Snooze, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text("Posponer 10m", color = Color.White, fontSize = 13.sp)
                }

                Button(
                    onClick = onOpenApp,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF282836)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("alarm_open_app_button")
                ) {
                    Text("Abrir App", color = Color.White, fontSize = 13.sp)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
                }
            }
        }
    }
}
