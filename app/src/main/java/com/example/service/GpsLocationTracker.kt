package com.example.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

data class GpsTelemetrySample(
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Int,
    val deltaDistanceKm: Double,
    val headingDegrees: Float,
    val altitude: Double?,
    val timestampMs: Long,
    val streetName: String? = null
)

class GpsLocationTracker(private val context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context.applicationContext)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var locationCallback: LocationCallback? = null
    private var previousLocation: Location? = null
    private var lastBearing: Float = 0f
    private var lastGeocodeTimeMs: Long = 0L
    private var lastResolvedStreet: String? = null
    private var isTracking = false

    fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    @SuppressLint("MissingPermission")
    fun startTracking(
        onSample: (GpsTelemetrySample) -> Unit,
        onPermissionMissing: () -> Unit = {}
    ) {
        if (!hasLocationPermission()) {
            onPermissionMissing()
            return
        }
        if (isTracking) return

        previousLocation = null
        lastBearing = 0f
        lastGeocodeTimeMs = 0L
        lastResolvedStreet = null
        isTracking = true

        // Emit immediate initial fix if cached location is recent
        fusedClient.lastLocation
            .addOnSuccessListener { cachedLocation ->
                if (isTracking && cachedLocation != null) {
                    val ageMs = System.currentTimeMillis() - cachedLocation.time
                    if (ageMs in 0..120_000L) {
                        processLocation(cachedLocation, onSample)
                    }
                }
            }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
            .setMinUpdateIntervalMillis(500L)
            .setMinUpdateDistanceMeters(0f)
            .setWaitForAccurateLocation(false)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                if (!isTracking) return
                for (location in result.locations) {
                    processLocation(location, onSample)
                }
            }
        }
        locationCallback = callback

        try {
            fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            isTracking = false
            onPermissionMissing()
        } catch (_: Exception) {
            isTracking = false
        }
    }

    fun stopTracking() {
        isTracking = false
        locationCallback?.let { callback ->
            runCatching { fusedClient.removeLocationUpdates(callback) }
        }
        locationCallback = null
        previousLocation = null
    }

    private fun processLocation(
        location: Location,
        onSample: (GpsTelemetrySample) -> Unit
    ) {
        val prev = previousLocation
        val nowMs = System.currentTimeMillis()

        val distanceMeters = if (prev != null) prev.distanceTo(location) else 0f
        val deltaTimeSec = if (prev != null) {
            ((location.time - prev.time).coerceAtLeast(1L)) / 1000.0
        } else {
            0.0
        }

        // Compute real speed from hardware GPS Doppler or distance/time delta
        val rawSpeedKmh = when {
            location.hasSpeed() && location.speed >= 0f -> (location.speed * 3.6f)
            prev != null && deltaTimeSec >= 0.5 && distanceMeters >= 1.5f -> {
                ((distanceMeters / deltaTimeSec) * 3.6).toFloat()
            }
            else -> 0f
        }
        // Filter stationary GPS jitter below 2 km/h
        val cleanSpeedKmh = if (rawSpeedKmh < 2.0f) 0 else rawSpeedKmh.roundToInt().coerceAtMost(299)

        // Ignore unrealistic single-tick GPS jumps (> 200m/sec) or noisy indoor drift (< 1.5m)
        val validDeltaKm = if (
            prev != null &&
            distanceMeters >= 1.5f &&
            location.accuracy <= 65f &&
            (deltaTimeSec <= 0.0 || distanceMeters / deltaTimeSec < 95.0)
        ) {
            distanceMeters / 1000.0
        } else {
            0.0
        }

        val bearing = when {
            location.hasBearing() && cleanSpeedKmh > 2 -> location.bearing
            prev != null && distanceMeters >= 2.0f -> {
                val b = prev.bearingTo(location)
                if (b < 0f) b + 360f else b
            }
            else -> lastBearing
        }
        lastBearing = bearing
        previousLocation = location

        val fallbackCoords = String.format(Locale.US, "%.4f, %.4f", location.latitude, location.longitude)
        onSample(
            GpsTelemetrySample(
                latitude = location.latitude,
                longitude = location.longitude,
                speedKmh = cleanSpeedKmh,
                deltaDistanceKm = validDeltaKm,
                headingDegrees = bearing,
                altitude = if (location.hasAltitude()) location.altitude else null,
                timestampMs = nowMs,
                streetName = lastResolvedStreet ?: fallbackCoords
            )
        )

        // Periodically resolve human-readable street name without blocking GPS updates
        if (nowMs - lastGeocodeTimeMs > 15_000L) {
            lastGeocodeTimeMs = nowMs
            resolveStreetNameAsync(location.latitude, location.longitude)
        }
    }

    private fun resolveStreetNameAsync(lat: Double, lon: Double) {
        if (!Geocoder.isPresent()) return
        scope.launch {
            try {
                val geocoder = Geocoder(context.applicationContext, Locale.forLanguageTag("es-MX"))
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    geocoder.getFromLocation(lat, lon, 1) { addresses ->
                        val addr = addresses.firstOrNull()
                        val street = listOfNotNull(
                            addr?.thoroughfare,
                            addr?.subLocality ?: addr?.locality
                        ).joinToString(", ").ifBlank { null }
                        if (street != null) {
                            lastResolvedStreet = street
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addr = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                    val street = listOfNotNull(
                        addr?.thoroughfare,
                        addr?.subLocality ?: addr?.locality
                    ).joinToString(", ").ifBlank { null }
                    if (street != null) {
                        lastResolvedStreet = street
                    }
                }
            } catch (_: Exception) {
            }
        }
    }
}
