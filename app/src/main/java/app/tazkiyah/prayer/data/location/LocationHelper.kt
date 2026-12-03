package app.tazkiyah.prayer.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

/**
 * Shared GPS / Network location fetcher using FusedLocationProviderClient with
 * native Android LocationManager fallback so GPS works reliably on all devices.
 */
object LocationHelper {

    fun isLocationEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ||
            runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    fun fetchCurrentCoordinates(
        context: Context,
        onSuccess: (lat: Double, lng: Double) -> Unit,
        onGpsDisabled: () -> Unit,
        onFailure: () -> Unit
    ) {
        if (!isLocationEnabled(context)) {
            onGpsDisabled()
            return
        }

        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.lastLocation
                .addOnSuccessListener { cached ->
                    if (cached != null) {
                        onSuccess(cached.latitude, cached.longitude)
                    }
                    val cts = CancellationTokenSource()
                    client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                        .addOnSuccessListener { live ->
                            if (live != null) {
                                onSuccess(live.latitude, live.longitude)
                            } else if (cached == null) {
                                fallbackLocationManager(context, onSuccess, onFailure)
                            }
                        }
                        .addOnFailureListener {
                            if (cached == null) fallbackLocationManager(context, onSuccess, onFailure)
                        }
                }
                .addOnFailureListener {
                    fallbackLocationManager(context, onSuccess, onFailure)
                }
        } catch (_: Exception) {
            fallbackLocationManager(context, onSuccess, onFailure)
        }
    }

    @SuppressLint("MissingPermission")
    private fun fallbackLocationManager(
        context: Context,
        onSuccess: (Double, Double) -> Unit,
        onFailure: () -> Unit
    ) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (lm == null) {
            onFailure()
            return
        }
        val bestLast = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }

        if (bestLast != null) {
            onSuccess(bestLast.latitude, bestLast.longitude)
            return
        }

        val gpsOn = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val provider = if (gpsOn) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                onSuccess(location.latitude, location.longitude)
                runCatching { lm.removeUpdates(this) }
            }
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }
        try {
            @Suppress("DEPRECATION")
            lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        } catch (_: Exception) {
            onFailure()
        }
    }
}
