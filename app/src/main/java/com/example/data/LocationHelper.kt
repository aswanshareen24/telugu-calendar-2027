package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.model.TeluguCity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

object LocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    fun isLocationEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                lm.isLocationEnabled
            } else {
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                        lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<ResolvedLocation> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("Permission missing"))
        }
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return Result.failure(IllegalStateException("Location unavailable"))

        if (!isLocationEnabled(context)) {
            return Result.failure(IllegalStateException("GPS_DISABLED"))
        }

        val location = getBestLastKnownLocation(lm)
            ?: withTimeoutOrNull(10_000L) { requestSingleFix(context, lm) }
            ?: return Result.failure(IllegalStateException("FIX_TIMEOUT"))

        val resolvedName = reverseGeocodeName(context, location.latitude, location.longitude)
            ?: "%.2f°N, %.2f°E".format(Locale.US, location.latitude, location.longitude)

        return Result.success(
            ResolvedLocation(
                name = resolvedName,
                latitude = location.latitude,
                longitude = location.longitude
            )
        )
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(lm: LocationManager): Location? {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        val candidates = providers.mapNotNull { provider ->
            runCatching {
                if (lm.isProviderEnabled(provider)) lm.getLastKnownLocation(provider) else null
            }.getOrNull()
        }
        // Only trust reasonably recent last-known fix (< 2 hours old)
        val now = System.currentTimeMillis()
        return candidates
            .filter { (now - it.time) < 2 * 60 * 60 * 1000L }
            .minByOrNull { it.accuracy }
            ?: candidates.maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleFix(context: Context, lm: LocationManager): Location? =
        suspendCancellableCoroutine { cont ->
            val provider = when {
                runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
                    LocationManager.NETWORK_PROVIDER
                runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
                    LocationManager.GPS_PROVIDER
                else -> {
                    cont.resume(null)
                    return@suspendCancellableCoroutine
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val cancellationSignal = android.os.CancellationSignal()
                cont.invokeOnCancellation { cancellationSignal.cancel() }
                runCatching {
                    lm.getCurrentLocation(
                        provider,
                        cancellationSignal,
                        ContextCompat.getMainExecutor(context)
                    ) { loc -> if (cont.isActive) cont.resume(loc) }
                }.onFailure {
                    if (cont.isActive) legacySingleUpdate(lm, provider, cont)
                }
            } else {
                legacySingleUpdate(lm, provider, cont)
            }
        }

    @SuppressLint("MissingPermission")
    private fun legacySingleUpdate(
        lm: LocationManager,
        provider: String,
        cont: kotlinx.coroutines.CancellableContinuation<Location?>
    ) {
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                runCatching { lm.removeUpdates(this) }
                if (cont.isActive) cont.resume(location)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }
        cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
        runCatching {
            lm.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
        }.onFailure {
            if (cont.isActive) cont.resume(null)
        }
    }

    private suspend fun reverseGeocodeName(
        context: Context,
        lat: Double,
        lon: Double
    ): String? {
        val fromAndroid = if (Geocoder.isPresent()) {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(3_500L) {
                    suspendCancellableCoroutine { cont ->
                        runCatching {
                            geocoder.getFromLocation(lat, lon, 1) { addresses ->
                                val label = addresses.firstOrNull()?.let { formatAddressName(it) }
                                if (cont.isActive) cont.resume(label)
                            }
                        }.onFailure {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                }
            } else {
                withContext(Dispatchers.IO) {
                    runCatching {
                        @Suppress("DEPRECATION")
                        geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()?.let { formatAddressName(it) }
                    }.getOrNull()
                }
            }
        } else null

        if (!fromAndroid.isNullOrBlank()) return fromAndroid
        return reverseGeocodeNominatim(lat, lon)
    }

    suspend fun searchPlaces(context: Context, query: String): List<TeluguCity> {
        val clean = query.trim()
        if (clean.length < 2) return emptyList()

        val androidResults = if (Geocoder.isPresent()) {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(4_000L) {
                    suspendCancellableCoroutine<List<Address>> { cont ->
                        runCatching {
                            geocoder.getFromLocationName("$clean, India", 5) { list ->
                                if (cont.isActive) cont.resume(list)
                            }
                        }.onFailure {
                            if (cont.isActive) cont.resume(emptyList())
                        }
                    }
                } ?: emptyList()
            } else {
                withContext(Dispatchers.IO) {
                    runCatching {
                        @Suppress("DEPRECATION")
                        geocoder.getFromLocationName("$clean, India", 5) ?: emptyList()
                    }.getOrDefault(emptyList())
                }
            }

            addresses.mapIndexedNotNull { idx, addr ->
                val label = formatAddressName(addr) ?: return@mapIndexedNotNull null
                TeluguCity(
                    id = "geo_${idx}_${addr.latitude}_${addr.longitude}",
                    nameEn = label,
                    nameTe = label,
                    latitude = addr.latitude,
                    longitude = addr.longitude
                )
            }.distinctBy { it.nameEn.lowercase(Locale.getDefault()) }
        } else emptyList()

        if (androidResults.isNotEmpty()) return androidResults

        // Fallback: OpenStreetMap Nominatim (works on emulators & resolves small Indian villages)
        return searchNominatim(clean)
    }

    private suspend fun searchNominatim(query: String): List<TeluguCity> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = URL("https://nominatim.openstreetmap.org/search?format=json&countrycodes=in&addressdetails=1&limit=6&q=$encoded")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 6_000
                readTimeout = 6_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Telugu2027Panchangam/1.0")
                setRequestProperty("Accept-Language", "en")
            }
            try {
                if (conn.responseCode != HttpURLConnection.HTTP_OK) return@runCatching emptyList()
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val arr = JSONArray(body)
                val out = mutableListOf<TeluguCity>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                    val lon = obj.optString("lon").toDoubleOrNull() ?: continue
                    val label = formatNominatimLabel(obj) ?: continue
                    out.add(
                        TeluguCity(
                            id = "nom_${i}_${lat}_${lon}",
                            nameEn = label,
                            nameTe = label,
                            latitude = lat,
                            longitude = lon
                        )
                    )
                }
                out.distinctBy { it.nameEn.lowercase(Locale.getDefault()) }
            } finally {
                conn.disconnect()
            }
        }.getOrDefault(emptyList())
    }

    private suspend fun reverseGeocodeNominatim(lat: Double, lon: Double): String? = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL("https://nominatim.openstreetmap.org/reverse?format=json&zoom=14&addressdetails=1&lat=$lat&lon=$lon")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5_000
                readTimeout = 5_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Telugu2027Panchangam/1.0")
                setRequestProperty("Accept-Language", "en")
            }
            try {
                if (conn.responseCode != HttpURLConnection.HTTP_OK) return@runCatching null
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                formatNominatimLabel(JSONObject(body))
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private fun formatNominatimLabel(obj: JSONObject): String? {
        val addr = obj.optJSONObject("address")
        val town = addr?.let {
            it.optString("village").takeIf { s -> s.isNotBlank() }
                ?: it.optString("town").takeIf { s -> s.isNotBlank() }
                ?: it.optString("city").takeIf { s -> s.isNotBlank() }
                ?: it.optString("suburb").takeIf { s -> s.isNotBlank() }
                ?: it.optString("county").takeIf { s -> s.isNotBlank() }
                ?: it.optString("state_district").takeIf { s -> s.isNotBlank() }
        } ?: obj.optString("name").takeIf { it.isNotBlank() }
        val state = addr?.optString("state")?.takeIf { it.isNotBlank() }
        return when {
            !town.isNullOrBlank() && !state.isNullOrBlank() -> "$town, $state"
            !town.isNullOrBlank() -> town
            !state.isNullOrBlank() -> state
            else -> obj.optString("display_name")
                .takeIf { it.isNotBlank() }
                ?.split(",")
                ?.take(2)
                ?.joinToString(",") { it.trim() }
        }
    }

    private fun formatAddressName(addr: Address): String? {
        val town = addr.locality ?: addr.subAdminArea ?: addr.featureName
        val state = addr.adminArea
        return when {
            !town.isNullOrBlank() && !state.isNullOrBlank() -> "$town, $state"
            !town.isNullOrBlank() -> town
            !state.isNullOrBlank() -> state
            else -> null
        }
    }
}
