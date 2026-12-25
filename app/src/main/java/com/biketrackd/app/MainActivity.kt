package com.biketrackd.app

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.biketrackd.app.data.AppDatabase
import com.biketrackd.app.R
import com.biketrackd.app.data.BurnInPreferences
import com.biketrackd.app.data.FontSizePreferences
import com.biketrackd.app.data.HeadunitPreferences
import com.biketrackd.app.data.LanguagePreferences
import com.biketrackd.app.data.OrientationPreferences
import com.biketrackd.app.data.PedalSession
import com.biketrackd.app.data.SidebarPreferences
import com.biketrackd.app.data.ThemePreferences
import com.biketrackd.app.data.DeviceControlsPreferences
import com.biketrackd.app.headunit.DeviceControls
import com.biketrackd.app.headunit.HeadunitManager
import com.biketrackd.app.location.DeviceThermalManager
import com.biketrackd.app.location.LocationRepository
import com.biketrackd.app.location.LocationService
import com.biketrackd.app.location.SessionSummary
import com.biketrackd.app.ui.LocalFontScale
import com.biketrackd.app.ui.LocalSetFontScale
import com.biketrackd.app.ui.components.Screen
import com.biketrackd.app.ui.components.Sidebar
import com.biketrackd.app.ui.components.StatusBar
import com.biketrackd.app.ui.screens.BikesScreen
import com.biketrackd.app.ui.screens.GpsScreen
import com.biketrackd.app.ui.screens.LandingScreen
import com.biketrackd.app.ui.screens.MaintenanceScreen
import com.biketrackd.app.ui.screens.SettingsScreen
import com.biketrackd.app.ui.screens.SpeedometerScreen
import com.biketrackd.app.ui.screens.AboutScreen
import com.biketrackd.app.ui.screens.AppsScreen
import com.biketrackd.app.ui.screens.StatsScreen
import com.biketrackd.app.ui.theme.GpsOssTheme
import com.biketrackd.app.weather.WeatherRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.maplibre.android.MapLibre

class MainActivity : ComponentActivity() {

    private var pendingGpxUri by mutableStateOf<Uri?>(null)

    override fun attachBaseContext(newBase: Context) {
        val lang = LanguagePreferences.get(newBase)
        val context = if (lang.isNotEmpty()) {
            val locale = java.util.Locale(lang)
            val config = android.content.res.Configuration(newBase.resources.configuration)
            config.setLocale(locale)
            newBase.createConfigurationContext(config)
        } else {
            newBase
        }
        super.attachBaseContext(context)
    }

    private var batteryLevel by mutableIntStateOf(-1)
    private var isBatteryCharging by mutableStateOf(false)

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            batteryLevel = if (level >= 0 && scale > 0)
                (level * 100f / scale).toInt() else -1
            isBatteryCharging = intent.getIntExtra(
                BatteryManager.EXTRA_STATUS, -1
            ) == BatteryManager.BATTERY_STATUS_CHARGING
            DeviceThermalManager.onBatteryChanged(intent)
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.all { it }) {
            // Permissão concedida — onStart() iniciará o service
        } else {
            Toast.makeText(this, getString(R.string.toast_gps_permission), Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingGpxUri = gpxUriFromIntent(intent)

        MapLibre.getInstance(this)

        LocationRepository.init(this)
        DeviceThermalManager.init(this)

        DeviceControls.applyKeepScreenOn(this, DeviceControlsPreferences.isKeepScreenOn(this))
        DeviceControls.applyWindowBrightness(this, DeviceControlsPreferences.getBrightness(this))

        if (HeadunitPreferences.isKioskEnabled(this)) {
            HeadunitManager.enterKiosk(this)
        }

        val orientation = OrientationPreferences.get(this)
        requestedOrientation = when (orientation) {
            OrientationPreferences.Orientation.AUTOMATIC ->
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER
            OrientationPreferences.Orientation.PORTRAIT ->
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            OrientationPreferences.Orientation.LANDSCAPE ->
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }

        setContent {
            val burnInPrefsEnabled = BurnInPreferences.isEnabled(this@MainActivity)
            val burnInDimText = BurnInPreferences.isDimTextEnabled(this@MainActivity)
            var fontScaleState by remember { mutableStateOf(FontSizePreferences.getFontScale(this@MainActivity)) }
            val setFontScale: (Float) -> Unit = remember { {
                FontSizePreferences.setFontScale(this@MainActivity, it)
                fontScaleState = it
            } }
            CompositionLocalProvider(
                LocalFontScale provides fontScaleState,
                LocalSetFontScale provides setFontScale,
            ) {
                GpsOssTheme(
                    themeMode = ThemePreferences.get(this@MainActivity),
                    burnInEnabled = burnInPrefsEnabled && burnInDimText,
                ) {
                val lastBikeId = androidx.compose.runtime.remember {
                    HeadunitPreferences.getLastBikeId(this@MainActivity)
                }
                var currentScreen by androidx.compose.runtime.remember {
                    androidx.compose.runtime.mutableStateOf(
                        if (lastBikeId != null) Screen.SPEEDOMETER else Screen.LANDING
                    )
                }
                var pendingSession by androidx.compose.runtime.remember {
                    mutableStateOf<SessionSummary?>(null)
                }
                var selectedBikeId by androidx.compose.runtime.remember {
                    mutableStateOf<Long?>(lastBikeId)
                }
                var sidebarAlwaysVisible by androidx.compose.runtime.remember {
                    mutableStateOf(SidebarPreferences.isAlwaysVisible(this@MainActivity))
                }
                var showSidebar by androidx.compose.runtime.remember {
                    mutableStateOf(false)
                }
                var showMiniSpeedometer by androidx.compose.runtime.remember {
                    mutableStateOf(false)
                }
                val scope = rememberCoroutineScope()
                val bikeDao = remember {
                    AppDatabase.getInstance(this@MainActivity).bikeDao()
                }
                val bikesState by bikeDao.getAllFlow().collectAsState(initial = null)
                val bikes = bikesState ?: emptyList()
                val partDao = remember {
                    AppDatabase.getInstance(this@MainActivity).maintenancePartDao()
                }
                val wornCount by partDao.getWornCountFlow().collectAsState(initial = 0)
                val wornCritical by partDao.getWornCriticalFlow().collectAsState(initial = 0)
                val locationState by LocationRepository.state.collectAsState()
                LaunchedEffect(pendingGpxUri, locationState.isSessionActive) {
                    if (pendingGpxUri != null) {
                        currentScreen = if (locationState.isSessionActive && selectedBikeId != null) {
                            Screen.STATISTICS
                        } else {
                            Screen.LANDING
                        }
                    }
                }
                var lastSessionActive by remember { mutableStateOf(locationState.isSessionActive) }
                LaunchedEffect(locationState.isSessionActive) {
                    if (locationState.isSessionActive != lastSessionActive) {
                        lastSessionActive = locationState.isSessionActive
                        if (DeviceControlsPreferences.isAutoDndOnSession(this@MainActivity) &&
                            DeviceControls.hasDndAccess(this@MainActivity)
                        ) {
                            DeviceControls.setDnd(this@MainActivity, locationState.isSessionActive)
                        }
                    }
                }
                LaunchedEffect(bikesState, selectedBikeId) {
                    if (bikesState != null && selectedBikeId != null && bikes.none { it.id == selectedBikeId }) {
                        selectedBikeId = null
                        HeadunitPreferences.setLastBikeId(this@MainActivity, null)
                        if (currentScreen in setOf(Screen.GPS, Screen.SPEEDOMETER, Screen.MAINTENANCE, Screen.STATISTICS)) {
                            currentScreen = Screen.LANDING
                        }
                    }
                }
                val burnInDimmingEnabled = BurnInPreferences.isDimmingEnabled(this@MainActivity)
                val burnInActive = burnInPrefsEnabled && burnInDimmingEnabled
                var lastInteractionMs by remember { mutableStateOf(System.currentTimeMillis()) }
                var burnInDimmed by remember { mutableStateOf(false) }
                LaunchedEffect(burnInActive, locationState.isSessionActive) {
                    if (!burnInActive || !locationState.isSessionActive) {
                        burnInDimmed = false
                        return@LaunchedEffect
                    }
                    lastInteractionMs = System.currentTimeMillis()
                    while (true) {
                        delay(1000)
                        val elapsed = System.currentTimeMillis() - lastInteractionMs
                        burnInDimmed = elapsed > 10_000L
                    }
                }

                Box(modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .pointerInput(burnInActive) {
                        if (!burnInActive) return@pointerInput
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                                lastInteractionMs = System.currentTimeMillis()
                                burnInDimmed = false
                            }
                        }
                    }) {
                    val menuClick: (() -> Unit)? = if (!sidebarAlwaysVisible) {
                        { showSidebar = true }
                    } else {
                        null
                    }
                    val onScreenSelected: (Screen) -> Unit = { screen ->
                        val bikeRequired = screen in setOf(
                            Screen.GPS,
                            Screen.SPEEDOMETER,
                            Screen.MAINTENANCE,
                            Screen.STATISTICS,
                        )
                        when {
                            screen == Screen.LANDING && locationState.isSessionActive -> {
                                Toast.makeText(
                                    this@MainActivity,
                                    R.string.toast_end_session_before_switch,
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                            bikeRequired && selectedBikeId == null -> {
                                Toast.makeText(
                                    this@MainActivity,
                                    R.string.toast_select_bike_required,
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                            else -> {
                                currentScreen = screen
                                showSidebar = false
                            }
                        }
                    }
                    val screenContent: @Composable (Modifier) -> Unit = { boxModifier ->
                        Box(modifier = boxModifier) {
                            when (currentScreen) {
                                Screen.LANDING -> LandingScreen(
                                    bikes = bikes,
                                    onBikeSelected = { bike ->
                                        if (locationState.isSessionActive) {
                                            Toast.makeText(
                                                this@MainActivity,
                                                R.string.toast_end_session_before_switch,
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                        } else {
                                            selectedBikeId = bike.id
                                            HeadunitPreferences.setLastBikeId(this@MainActivity, bike.id)
                                            currentScreen = if (pendingGpxUri != null) {
                                                Screen.STATISTICS
                                            } else {
                                                Screen.GPS
                                            }
                                        }
                                    },
                                    onAddBike = { currentScreen = Screen.BIKES },
                                    onOpenSettings = { currentScreen = Screen.SETTINGS },
                                    onMenuClick = menuClick,
                                )
                                Screen.GPS -> GpsScreen(
                                    onMenuClick = menuClick,
                                    showMiniSpeedometer = showMiniSpeedometer,
                                    burnInDimmed = burnInDimmed,
                                    batteryLevel = batteryLevel,
                                    isBatteryCharging = isBatteryCharging,
                                )
                                Screen.SPEEDOMETER -> SpeedometerScreen(
                                    onMenuClick = menuClick,
                                    batteryLevel = batteryLevel,
                                    isBatteryCharging = isBatteryCharging,
                                    wornCritical = wornCritical,
                                )
                                Screen.APPS -> AppsScreen(onMenuClick = menuClick)
                                Screen.BIKES -> BikesScreen(onMenuClick = menuClick)
                                Screen.MAINTENANCE -> MaintenanceScreen(onMenuClick = menuClick)
                                Screen.STATISTICS -> StatsScreen(
                                    externalGpxUri = pendingGpxUri,
                                    onExternalGpxHandled = { pendingGpxUri = null },
                                    onMenuClick = menuClick,
                                )
                                Screen.ABOUT -> AboutScreen(onMenuClick = menuClick)
                                Screen.SETTINGS -> SettingsScreen(
                                    onMenuClick = menuClick,
                                    onSidebarModeChanged = { sidebarAlwaysVisible = it },
                                )
                            }
                        }
                    }
                    val statusBarContent: @Composable () -> Unit = {
                        if (currentScreen == Screen.GPS) {
                            StatusBar(
                                batteryLevel = batteryLevel,
                                isBatteryCharging = isBatteryCharging,
                                onStartSession = { if (selectedBikeId != null) LocationRepository.startSession() },
                                onStopSession = {
                                    pendingSession = LocationRepository.stopSession()
                                },
                                showMiniSpeedometer = showMiniSpeedometer,
                                onToggleSplit = { showMiniSpeedometer = !showMiniSpeedometer },
                                burnInDimmed = burnInDimmed,
                            )
                        }
                    }
                    if (sidebarAlwaysVisible) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Sidebar(
                                currentScreen = currentScreen,
                                wornCount = wornCount,
                                onScreenSelected = onScreenSelected,
                                burnInDimmed = burnInDimmed,
                            )

                            VerticalDivider(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxHeight(),
                            )

                            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                screenContent(Modifier.weight(1f).fillMaxWidth())
                                statusBarContent()
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                screenContent(Modifier.weight(1f).fillMaxWidth())
                                statusBarContent()
                            }
                            if (showSidebar) {
                                BackHandler { showSidebar = false }
                            }
                            AnimatedVisibility(
                                visible = showSidebar,
                                enter = slideInHorizontally { -it },
                                exit = slideOutHorizontally { -it },
                            ) {
                                Row(modifier = Modifier.fillMaxSize()) {
                                    Sidebar(
                                        currentScreen = currentScreen,
                                        wornCount = wornCount,
                                        onScreenSelected = onScreenSelected,
                                        burnInDimmed = burnInDimmed,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .background(Color.Black.copy(alpha = 0.4f))
                                            .clickable { showSidebar = false },
                                    )
                                }
                            }
                        }
                    }
                }

                pendingSession?.let { summary ->
                    AlertDialog(
                        onDismissRequest = {
                            pendingSession = null
                        },
                        title = { Text(stringResource(R.string.dialog_save_title)) },
                        text = {
                            val km = summary.totalDistance / 1000f
                            val minutes = summary.durationSeconds / 60
                            Text(
                                stringResource(R.string.dialog_save_message, km, summary.avgSpeed, summary.maxSpeed, minutes)
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                    scope.launch {
                                        val db = AppDatabase.getInstance(this@MainActivity)
                                        db.pedalSessionDao().insert(
                                            PedalSession(
                                                timestamp = System.currentTimeMillis(),
                                                totalDistance = summary.totalDistance,
                                                maxSpeed = summary.maxSpeed,
                                                avgSpeed = summary.avgSpeed,
                                                durationSeconds = summary.durationSeconds,
                                                trailData = LocationRepository.trailToJson(),
                                                bikeId = selectedBikeId,
                                                elevationGain = summary.elevationGain,
                                                elevationLoss = summary.elevationLoss,
                                                movingSeconds = summary.movingSeconds,
                                            )
                                        )
                                        selectedBikeId?.let { bikeId ->
                                            val km = summary.totalDistance / 1000f
                                            db.maintenancePartDao().addKmToBikeParts(bikeId, km)
                                        }
                                        LocationRepository.addToTotalOdometer(summary.totalDistance)
                                        LocationRepository.resetSession()
                                        pendingSession = null
                                    }
                            }) { Text(stringResource(R.string.btn_save)) }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                LocationRepository.resetSession()
                                pendingSession = null
                            }) { Text(stringResource(R.string.btn_discard)) }
                        },
                    )
                }
                }
            }
        }

        enableImmersiveMode()
        requestPermissions()
        observeLocationForWeather()
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun onStart() {
        super.onStart()
        if (hasLocationPermission()) {
            startGpsService()
        }
    }

    override fun onResume() {
        super.onResume()
        if (HeadunitPreferences.isKioskEnabled(this) &&
            HeadunitManager.isDeviceOwner(this) &&
            !HeadunitManager.isKioskActive(this)
        ) {
            HeadunitManager.enterKiosk(this)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingGpxUri = gpxUriFromIntent(intent)
    }

    override fun onStop() {
        super.onStop()
        LocationService.stop(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(batteryReceiver)
        DeviceThermalManager.stop()
    }

    private fun enableImmersiveMode() {
        val decorView = window.decorView
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.apply {
                hide(
                    WindowInsets.Type.statusBars()
                        or WindowInsets.Type.navigationBars()
                )
                systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )

            @Suppress("DEPRECATION")
            decorView.setOnSystemUiVisibilityChangeListener { visibility ->
                if (visibility and View.SYSTEM_UI_FLAG_FULLSCREEN == 0) {
                    decorView.postDelayed({
                        @Suppress("DEPRECATION")
                        decorView.systemUiVisibility = (
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        )
                    }, 100)
                }
            }
        }
    }

    private fun requestPermissions() {
        val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            requestPermissionLauncher.launch(missing.toTypedArray())
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun gpxUriFromIntent(intent: Intent?): Uri? =
        intent?.takeIf { it.action == Intent.ACTION_VIEW }?.data

    private fun startGpsService() {
        LocationService.start(this)
        DeviceThermalManager.start()
    }

    private fun observeLocationForWeather() {
        lifecycleScope.launch {
            LocationRepository.state.collect { state ->
                if (state.hasFix) {
                    WeatherRepository.refresh(
                        state.latitude, state.longitude,
                        state.totalDistanceMeters / 1000f
                    )
                }
            }
        }
    }
}
