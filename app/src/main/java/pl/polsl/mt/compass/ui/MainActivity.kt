package pl.polsl.mt.compass.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import pl.polsl.mt.compass.notify.MissionNotifier
import pl.polsl.mt.compass.sensor.CompassSensor

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val notifier = MissionNotifier(this, MainActivity::class.java)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                QuestApp(
                    notifier = notifier,
                    createCompass = { onHeading -> CompassSensor(this, onHeading).also { lifecycle.addObserver(it) } },
                )
            }
        }
    }
}
