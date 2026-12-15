package pl.polsl.mt.compass.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Magnetic heading (azimuth) of the phone held FLAT, 0..360 degrees, 0 = magnetic north.
 * MainActivity already adds this object as a lifecycle observer.
 */
class CompassSensor(
    context: Context,
    @Suppress("unused") private val onHeading: (magneticHeading: Float, lowAccuracy: Boolean) -> Unit,
) : SensorEventListener, DefaultLifecycleObserver {

    private val sensorManager = context.getSystemService(SensorManager::class.java)

    /** The system fuses accelerometer, magnetometer and gyroscope for us. */
    private val sensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    val isAvailable: Boolean get() = sensor != null

    override fun onResume(owner: LifecycleOwner) {
        // TODO Part 4
    }

    override fun onPause(owner: LifecycleOwner) {
        // TODO Part 4
    }

    override fun onSensorChanged(event: SensorEvent) {
        // TODO Part 4: heading 0..360° -> onHeading(...)
        // TODO Part 9: report low accuracy
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
