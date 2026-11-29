package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.Settings
import com.example.ui.screens.SettingsScreen
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.RadioAlarm
import com.example.model.RadioStation
import com.example.ui.RadioAppViewModel
import com.example.ui.components.MiniPlayerBar
import com.example.ui.dialogs.AddCustomStationDialog
import com.example.ui.dialogs.AlarmEditDialog
import com.example.ui.dialogs.CustomSleepTimerDialog
import com.example.ui.screens.AlarmsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.MainPlayerScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RadioAmber
import com.example.ui.theme.RadioCyan

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme(darkTheme = true) {
                RadioAppMain()
            }
        }
    }
}

@Composable
fun RadioAppMain(viewModel: RadioAppViewModel = viewModel()) {
    val context = LocalContext.current

    // Request notification permission on Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // State from ViewModel
    val currentStation by viewModel.currentStation.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val alarms by viewModel.alarms.collectAsState()
    val featuredStations by viewModel.featuredStations.collectAsState()
    val colombiaStations by viewModel.colombiaStations.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val settings by viewModel.settings.collectAsState()

    // Dialog states
    var showAlarmEditDialog by remember { mutableStateOf(false) }
    var alarmBeingEdited by remember { mutableStateOf<RadioAlarm?>(null) }
    var showCustomSleepDialog by remember { mutableStateOf(false) }
    var showAddCustomStationDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBackground,
        bottomBar = {
            Column(
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Mini Player Bar when outside Player tab
                MiniPlayerBar(
                    station = currentStation,
                    playbackState = playbackState,
                    visible = selectedTab != 0,
                    onBarClick = { selectedTab = 0 },
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onStop = { viewModel.stopPlayback() }
                )

                NavigationBar(
                    containerColor = DarkSurface,
                    contentColor = Color.White
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = {
                            Icon(
                                if (selectedTab == 0) Icons.Default.Radio else Icons.Outlined.Radio,
                                contentDescription = "Sintonizador"
                            )
                        },
                        label = { Text("Radio") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = RadioAmber,
                            indicatorColor = RadioAmber,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        ),
                        modifier = Modifier.testTag("nav_tab_radio")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = {
                            Icon(
                                if (selectedTab == 1) Icons.Default.Alarm else Icons.Outlined.Alarm,
                                contentDescription = "Alarmas"
                            )
                        },
                        label = { Text("Alarmas") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = RadioAmber,
                            indicatorColor = RadioAmber,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        ),
                        modifier = Modifier.testTag("nav_tab_alarms")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = {
                            Icon(
                                if (selectedTab == 2) Icons.Default.Public else Icons.Outlined.Public,
                                contentDescription = "Explorar"
                            )
                        },
                        label = { Text("Explorar") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = RadioAmber,
                            indicatorColor = RadioAmber,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        ),
                        modifier = Modifier.testTag("nav_tab_explore")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = {
                            Icon(
                                if (selectedTab == 3) Icons.Default.Settings else Icons.Outlined.Settings,
                                contentDescription = "Ajustes"
                            )
                        },
                        label = { Text("Ajustes") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = RadioAmber,
                            indicatorColor = RadioAmber,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        ),
                        modifier = Modifier.testTag("nav_tab_settings")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = selectedTab, label = "tab_crossfade") { tab ->
                when (tab) {
                    0 -> MainPlayerScreen(
                        currentStation = currentStation,
                        playbackState = playbackState,
                        featuredStations = featuredStations,
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onStopPlayback = { viewModel.stopPlayback() },
                        onSelectStation = { station -> viewModel.selectAndPlayStation(station) },
                        onSetSleepTimer = { minutes -> viewModel.setSleepTimer(minutes) },
                        onCancelSleepTimer = { viewModel.cancelSleepTimer() },
                        onOpenCustomSleepDialog = { showCustomSleepDialog = true },
                        onScheduleAlarmForStation = { station ->
                            alarmBeingEdited = RadioAlarm(
                                label = "Alarma ${station.name}",
                                hour = 6,
                                minute = 0,
                                stationId = station.id,
                                stationName = station.name,
                                streamUrl = station.streamUrl,
                                autoOffMinutes = 60
                            )
                            showAlarmEditDialog = true
                        },
                        onToggleFavorite = { stationId -> viewModel.toggleFavorite(stationId) },
                        onOpenSettings = { selectedTab = 3 }
                    )
                    1 -> AlarmsScreen(
                        alarms = alarms,
                        onToggleAlarm = { alarmId -> viewModel.toggleAlarm(alarmId) },
                        onEditAlarm = { alarm ->
                            alarmBeingEdited = alarm
                            showAlarmEditDialog = true
                        },
                        onDeleteAlarm = { alarmId -> viewModel.deleteAlarm(alarmId) },
                        onAddNewAlarm = {
                            alarmBeingEdited = null
                            showAlarmEditDialog = true
                        },
                        onOpenSettings = { selectedTab = 3 }
                    )
                    2 -> ExploreScreen(
                        featuredStations = featuredStations,
                        colombiaStations = colombiaStations,
                        searchResults = searchResults,
                        searchQuery = searchQuery,
                        isSearching = isSearching,
                        currentPlayingStation = currentStation,
                        playbackState = playbackState,
                        onSearchQueryChange = { query -> viewModel.onSearchQueryChanged(query) },
                        onPlayStation = { station ->
                            viewModel.selectAndPlayStation(station)
                            selectedTab = 0 // Switch to player to see live stream
                        },
                        onScheduleAlarmForStation = { station ->
                            alarmBeingEdited = RadioAlarm(
                                label = "Alarma ${station.name}",
                                hour = 6,
                                minute = 0,
                                stationId = station.id,
                                stationName = station.name,
                                streamUrl = station.streamUrl,
                                autoOffMinutes = 60
                            )
                            showAlarmEditDialog = true
                        },
                        onToggleFavorite = { stationId -> viewModel.toggleFavorite(stationId) },
                        onOpenAddCustomStationDialog = { showAddCustomStationDialog = true }
                    )
                    3 -> SettingsScreen(
                        settings = settings,
                        availableStations = (featuredStations + colombiaStations).distinctBy { it.id },
                        onUpdateSettings = { newSettings -> viewModel.updateSettings(newSettings) },
                        onTestAlarm = { delay, station, autoOff ->
                            viewModel.scheduleTestAlarm(delay, station, autoOff)
                        }
                    )
                }
            }
        }
    }

    // Dialogs
    if (showAlarmEditDialog) {
        AlarmEditDialog(
            initialAlarm = alarmBeingEdited,
            availableStations = (featuredStations + colombiaStations).distinctBy { it.id },
            onDismiss = {
                showAlarmEditDialog = false
                alarmBeingEdited = null
            },
            onSave = { alarm ->
                viewModel.saveAlarm(alarm)
                showAlarmEditDialog = false
                alarmBeingEdited = null
            }
        )
    }

    if (showCustomSleepDialog) {
        CustomSleepTimerDialog(
            currentMinutesRemaining = playbackState.sleepTimerRemainingSeconds,
            isTimerActive = playbackState.sleepTimerActive,
            onDismiss = { showCustomSleepDialog = false },
            onSetTimer = { minutes ->
                viewModel.setSleepTimer(minutes)
                showCustomSleepDialog = false
            },
            onCancelTimer = {
                viewModel.cancelSleepTimer()
                showCustomSleepDialog = false
            }
        )
    }

    if (showAddCustomStationDialog) {
        AddCustomStationDialog(
            onDismiss = { showAddCustomStationDialog = false },
            onAddStation = { name, url, frequency, city ->
                viewModel.addCustomStation(name, url, frequency, city)
                showAddCustomStationDialog = false
                selectedTab = 0
            }
        )
    }
}
