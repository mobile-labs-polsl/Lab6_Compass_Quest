package pl.polsl.mt.compass.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.polsl.mt.compass.geo.Destination
import pl.polsl.mt.compass.geo.GeoMath
import pl.polsl.mt.compass.geo.LockTracker
import pl.polsl.mt.compass.location.LocationProvider

/** A destination to point at. [timeMs] is set when the player has found it. */
data class Mission(val destination: Destination, val timeMs: Long? = null) {
    val done: Boolean get() = timeMs != null
}

enum class LocationSource { NONE, DEVICE, DEFAULT }

data class QuestUiState(
    val lat: Double? = null,
    val lon: Double? = null,
    val accuracyM: Float? = null,
    val locationSource: LocationSource = LocationSource.NONE,
    val declination: Float = 0f,
    /** True heading (magnetic heading corrected by the declination), 0..360. */
    val heading: Float? = null,
    val compassUnreliable: Boolean = false,
    val missions: List<Mission> = listOf(Mission(GeoMath.NORTH_POLE)),
    val selected: Int = 0,
    val distanceKm: Double? = null,
    val bearing: Float? = null,
    /** How far to turn: bearing - heading in (-180, 180]. */
    val relative: Float? = null,
    val lockProgress: Float = 0f,
) {
    val target: Mission get() = missions[selected]
}

sealed interface QuestEvent {
    data class Added(val name: String) : QuestEvent
    data class Duplicate(val name: String) : QuestEvent
    data class Invalid(val raw: String) : QuestEvent
    data class Found(val mission: Mission, val distanceKm: Double?) : QuestEvent
    data class AllFound(val count: Int, val totalKm: Double) : QuestEvent
}

class QuestViewModel(app: Application) : AndroidViewModel(app) {

    private val locationProvider = LocationProvider(app)
    private val lock = LockTracker(toleranceDeg = 10f, holdMs = 1500L)
    private var missionStartedAt = SystemClock.elapsedRealtime()

    private val _state = MutableStateFlow(QuestUiState())
    val state: StateFlow<QuestUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<QuestEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<QuestEvent> = _events.asSharedFlow()

    /** Asks the Fused Location Provider; without permission or fix falls back to the classroom. */
    fun refreshLocation() {
        viewModelScope.launch {
            val location = locationProvider.current()
            if (location != null) {
                setLocation(location.latitude, location.longitude, location.accuracy, location.altitude, LocationSource.DEVICE)
            } else if (_state.value.locationSource != LocationSource.DEVICE) {
                useDefaultLocation()
            }
        }
    }

    fun useDefaultLocation() =
        setLocation(DEFAULT_LAT, DEFAULT_LON, null, 250.0, LocationSource.DEFAULT)

    private fun setLocation(lat: Double, lon: Double, accuracy: Float?, altitude: Double, source: LocationSource) {
        // TODO Part 9: magnetic declination (true north)
        val declination = 0f
        _state.update {
            it.copy(lat = lat, lon = lon, accuracyM = accuracy, locationSource = source, declination = declination)
        }
        recompute()
    }

    /** Called by the compass sensor with the MAGNETIC heading. */
    fun onHeading(magneticHeading: Float, lowAccuracy: Boolean) {
        _state.update {
            it.copy(heading = GeoMath.normalize360(magneticHeading + it.declination), compassUnreliable = lowAccuracy)
        }
        recompute()
    }

    /**
     * Raw text from a QR code. Emits [QuestEvent.Added], [QuestEvent.Duplicate] (and selects the
     * existing mission) or [QuestEvent.Invalid].
     */
    fun onScanned(@Suppress("UNUSED_PARAMETER") raw: String) {
        // TODO Part 6
    }

    fun select(index: Int) {
        if (index !in _state.value.missions.indices) return
        lock.reset()
        missionStartedAt = SystemClock.elapsedRealtime()
        _state.update { it.copy(selected = index, lockProgress = 0f) }
        recompute()
    }

    /** Called after every change of location, heading or target. */
    private fun recompute() {
        // TODO Part 5: distance, bearing and relative (how far to turn) to the selected target
        // TODO Part 6: lock-on progress; when it reaches 1 the selected mission is found
        //              (Found event; AllFound when every mission is done)
    }

    fun resetProgress() {
        _state.update { s -> s.copy(missions = s.missions.map { it.copy(timeMs = null) }) }
        select(0)
    }

    companion object {
        /** Classroom fallback: Faculty of Automatic Control, Electronics and Computer Science, Gliwice. */
        const val DEFAULT_LAT = 50.2887
        const val DEFAULT_LON = 18.6776
    }
}
