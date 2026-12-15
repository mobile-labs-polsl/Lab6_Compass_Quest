package pl.polsl.mt.compass.geo

import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt

/** A place on Earth. Latitude/longitude in degrees (WGS84). */
data class Destination(val name: String, val lat: Double, val lon: Double)

/** Pure Kotlin geography helpers - no Android classes, unit-tested on the JVM. */
object GeoMath {

    private const val EARTH_RADIUS_KM = 6371.0088

    val NORTH_POLE = Destination("North Pole", 90.0, 0.0)

    private fun Double.rad() = this * PI / 180.0
    private fun Double.deg() = this * 180.0 / PI

    /** Great-circle distance in km (haversine formula). */
    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        // TODO Part 3
        return 0.0
    }

    /** Initial bearing (direction at the start of the great-circle route), 0..360, 0 = true north. */
    fun initialBearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        // TODO Part 3
        return 0f
    }

    fun normalize360(angle: Float): Float = ((angle % 360f) + 360f) % 360f

    /** Signed difference target - current in (-180, 180]: how far (and which way) to turn. */
    fun signedDiff(target: Float, current: Float): Float {
        // TODO Part 3
        return 0f
    }

    /**
     * For smooth rotation: returns an angle equal to [newAngle] modulo 360
     * but as close as possible to [previous] (so 350° -> 10° turns 20°, not -340°).
     */
    fun unwrap(previous: Float, newAngle: Float): Float {
        // TODO Part 3
        return newAngle
    }

    /**
     * Parses a geo URI (RFC 5870 style, as used by Android maps intents), e.g.
     * `geo:48.8584,2.2945?q=Eiffel%20Tower` -> Destination("Eiffel Tower", 48.8584, 2.2945).
     * Returns null for anything that is not a valid geo URI.
     */
    fun parseGeoUri(@Suppress("UNUSED_PARAMETER") raw: String): Destination? {
        // TODO Part 6
        return null
    }

    /** 850 m, 12.3 km, 1 234 km */
    fun formatDistance(km: Double): String = when {
        km < 1.0 -> "${(km * 1000).roundToInt()} m"
        km < 100.0 -> String.format(Locale.US, "%.1f km", km)
        else -> String.format(Locale.US, "%,d km", km.roundToInt()).replace(',', ' ')
    }

    /** 8-point compass name for a bearing (N, NE, E, ...). */
    fun cardinal(bearing: Float): String {
        val names = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        return names[((normalize360(bearing) + 22.5f) / 45f).toInt() % 8]
    }

    fun isClose(a: Destination, b: Destination): Boolean =
        abs(a.lat - b.lat) < 1e-4 && abs(a.lon - b.lon) < 1e-4
}
