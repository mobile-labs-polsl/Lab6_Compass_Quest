package pl.polsl.mt.compass.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices

/**
 * One-shot location from the Fused Location Provider.
 * Indoors GPS usually does not work - BALANCED_POWER_ACCURACY uses Wi-Fi / cell towers,
 * which is accurate to tens of metres and more than enough for directions to other cities.
 */
class LocationProvider(private val context: Context) {

    @Suppress("unused") private val client = LocationServices.getFusedLocationProviderClient(context)

    fun hasPermission(): Boolean =
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

    /** Returns null when there is no permission or no fix could be obtained. */
    suspend fun current(): Location? {
        // TODO Part 2
        return null
    }
}
