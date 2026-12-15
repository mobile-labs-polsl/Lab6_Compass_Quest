package pl.polsl.mt.compass.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import pl.polsl.mt.compass.notify.MissionNotifier
import pl.polsl.mt.compass.sensor.CompassSensor

/**
 * Root composable: owns the permission requests and switches between the compass screen
 * and the scanner screen (two screens are simple enough without Navigation Compose).
 */
@Composable
fun QuestApp(
    notifier: MissionNotifier,
    createCompass: (onHeading: (Float, Boolean) -> Unit) -> CompassSensor,
    viewModel: QuestViewModel = viewModel(),
) {
    var scanning by rememberSaveable { mutableStateOf(false) }

    // Sensor is created once and observes the Activity lifecycle (on in onResume, off in onPause).
    val compass = remember { createCompass { heading, low -> viewModel.onHeading(heading, low) } }

    // TODO Part 2: ask for the location permissions, then call viewModel.refreshLocation()
    // TODO Part 8: ask for the notification permission too
    LaunchedEffect(Unit) {
        viewModel.refreshLocation() // without permission this falls back to the classroom position
    }

    if (scanning) {
        BackHandler { scanning = false }
        ScannerScreen(
            onResult = { raw ->
                scanning = false
                viewModel.onScanned(raw)
            },
            onClose = { scanning = false },
        )
    } else {
        CompassScreen(
            viewModel = viewModel,
            notifier = notifier,
            compassAvailable = compass.isAvailable,
            onScan = { scanning = true },
        )
    }
}
