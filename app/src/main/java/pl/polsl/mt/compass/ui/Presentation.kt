package pl.polsl.mt.compass.ui

import android.content.Context
import pl.polsl.mt.compass.R
import pl.polsl.mt.compass.geo.GeoMath
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** One row of the missions list, with everything already formatted. */
data class MissionRow(
    val index: Int,
    val name: String,
    val distance: String,
    val status: String,
    val done: Boolean,
    val selected: Boolean,
)

fun QuestUiState.rows(context: Context): List<MissionRow> = missions.mapIndexed { i, m ->
    val km = if (lat != null && lon != null) GeoMath.distanceKm(lat, lon, m.destination.lat, m.destination.lon) else null
    MissionRow(
        index = i,
        name = m.destination.name,
        distance = km?.let { GeoMath.formatDistance(it) } ?: "",
        status = m.timeMs?.let { context.getString(R.string.found_in, seconds(it)) } ?: context.getString(R.string.to_find),
        done = m.done,
        selected = i == selected,
    )
}

/** "Turn left 34°", "On target - hold steady", ... */
fun QuestUiState.hint(context: Context): String {
    val rel = relative
    return when {
        target.done -> context.getString(R.string.hint_done, seconds(target.timeMs ?: 0L))
        lat == null -> context.getString(R.string.hint_no_location)
        rel == null -> context.getString(R.string.hint_no_compass)
        abs(rel) <= 10f -> context.getString(R.string.hint_on_target)
        rel > 0 -> context.getString(R.string.hint_turn_right, rel.roundToInt())
        else -> context.getString(R.string.hint_turn_left, (-rel).roundToInt())
    }
}

fun QuestUiState.directions(context: Context): String {
    val b = bearing ?: return ""
    val h = heading
    val bearingText = context.getString(R.string.bearing_value, b.roundToInt(), GeoMath.cardinal(b))
    return if (h == null) bearingText else bearingText + " · " + context.getString(R.string.heading_value, h.roundToInt())
}

fun QuestUiState.locationText(context: Context): String {
    if (lat == null || lon == null) return context.getString(R.string.location_unknown)
    val coords = String.format(Locale.US, "%.4f, %.4f", lat, lon)
    return when (locationSource) {
        LocationSource.DEFAULT -> context.getString(R.string.location_default, coords)
        else -> context.getString(R.string.location_device, coords, accuracyM?.roundToInt() ?: 0)
    }
}

fun seconds(ms: Long): String = String.format(Locale.US, "%.1f", ms / 1000.0)
