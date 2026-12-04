package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val region: String,
    val country: String
)

class LocationTracker(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    fun hasLocationPermission(): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): ResolvedLocation? {
        if (!hasLocationPermission()) return null

        val location: android.location.Location? = withTimeoutOrNull(8000L) {
            suspendCancellableCoroutine<android.location.Location?> { cont ->
                val cancellationSource = CancellationTokenSource()
                cont.invokeOnCancellation { cancellationSource.cancel() }

                fusedClient.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cancellationSource.token
                ).addOnSuccessListener { currentLoc ->
                    if (currentLoc != null) {
                        cont.resume(currentLoc)
                    } else {
                        fusedClient.lastLocation
                            .addOnSuccessListener { lastLoc -> cont.resume(lastLoc) }
                            .addOnFailureListener { cont.resume(null) }
                    }
                }.addOnFailureListener {
                    fusedClient.lastLocation
                        .addOnSuccessListener { lastLoc -> cont.resume(lastLoc) }
                        .addOnFailureListener { cont.resume(null) }
                }
            }
        } ?: return null

        val loc = location ?: return null
        return reverseGeocode(loc.latitude, loc.longitude)
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocode(lat: Double, lon: Double): ResolvedLocation =
        withContext(Dispatchers.IO) {
            try {
                if (!Geocoder.isPresent()) {
                    return@withContext ResolvedLocation(
                        latitude = lat,
                        longitude = lon,
                        cityName = String.format(Locale.US, "%.2f, %.2f", lat, lon),
                        region = "",
                        country = "Current Location"
                    )
                }
                val geocoder = Geocoder(context, Locale.ENGLISH)
                val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lon, 1) { list ->
                            cont.resume(list)
                        }
                    }
                } else {
                    geocoder.getFromLocation(lat, lon, 1)
                }
                val first = addresses?.firstOrNull()
                val city = first?.locality
                    ?: first?.subAdminArea
                    ?: first?.adminArea
                    ?: String.format(Locale.US, "%.2f, %.2f", lat, lon)
                val region = first?.adminArea.orEmpty()
                val country = first?.countryName.orEmpty()
                ResolvedLocation(
                    latitude = lat,
                    longitude = lon,
                    cityName = city,
                    region = region,
                    country = country
                )
            } catch (_: Exception) {
                ResolvedLocation(
                    latitude = lat,
                    longitude = lon,
                    cityName = String.format(Locale.US, "%.2f, %.2f", lat, lon),
                    region = "",
                    country = "GPS"
                )
            }
        }
}
