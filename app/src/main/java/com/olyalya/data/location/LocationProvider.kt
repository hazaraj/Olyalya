package com.olyalya.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.annotation.RequiresApi
import com.olyalya.data.api.ApiConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.Executor
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

data class UserLocation(val latitude: Double, val longitude: Double, val cityName: String)

@Singleton
class LocationProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient
) {
    suspend fun getLocation(): UserLocation = withContext(Dispatchers.IO) {
        val device = deviceLocation()
        if (device != null) {
            val city = reverseGeocode(device.first, device.second)
            return@withContext UserLocation(device.first, device.second, city)
        }
        ipLocation() ?: UserLocation(ApiConstants.ROSTOV_LAT, ApiConstants.ROSTOV_LON, "Ростов-на-Дону")
    }

    private fun hasLocationPermission(): Boolean {
        val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    private suspend fun deviceLocation(): Pair<Double, Double>? {
        if (!hasLocationPermission()) return null
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            ).filter { p -> runCatching { lm.isProviderEnabled(p) }.getOrDefault(false) }

            val lastKnown = providers
                .mapNotNull { p -> runCatching { lm.getLastKnownLocation(p) }.getOrNull() }
                .maxByOrNull { it.time }

            if (lastKnown != null && System.currentTimeMillis() - lastKnown.time < 10 * 60 * 1000L) {
                return lastKnown.latitude to lastKnown.longitude
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                for (p in providers) {
                    val fresh = withTimeoutOrNull(6000) { currentLocation(lm, p) }
                    if (fresh != null) return fresh.latitude to fresh.longitude
                }
            }
            lastKnown?.let { it.latitude to it.longitude }
        } catch (e: Exception) {
            null
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private suspend fun currentLocation(lm: LocationManager, provider: String): Location? =
        suspendCancellableCoroutine { cont ->
            try {
                val executor = Executor { it.run() }
                lm.getCurrentLocation(provider, null, executor) { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
            } catch (e: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        }

    private fun reverseGeocode(lat: Double, lon: Double): String {
        return try {
            val url = "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=$lat&longitude=$lon&localityLanguage=ru"
            okHttpClient.newCall(Request.Builder().url(url).build()).execute().use { resp ->
                val body = resp.body?.string()
                if (body.isNullOrBlank()) return "Моё местоположение"
                val json = JSONObject(body)
                val raw = listOf("city", "locality", "principalSubdivision")
                    .mapNotNull { k -> json.optString(k).takeIf { it.isNotBlank() } }
                    .firstOrNull() ?: return "Моё местоположение"
                cleanCityName(raw)
            }
        } catch (e: Exception) {
            "Моё местоположение"
        }
    }

    // "Муниципальное образование «город Ростов-на-Дону»" -> "Ростов-на-Дону"
    private fun cleanCityName(raw: String): String {
        val quoted = Regex("«([^»]+)»").find(raw)?.groupValues?.get(1) ?: raw
        val name = quoted.trim()
            .removePrefix("город ")
            .removePrefix("городской округ ")
            .removePrefix("City of ")
            .trim()
        return name.ifBlank { raw }
    }

    private fun ipLocation(): UserLocation? {
        return try {
            okHttpClient.newCall(Request.Builder().url("https://ipwho.is/").build()).execute().use { resp ->
                val body = resp.body?.string()
                if (body.isNullOrBlank()) return null
                val json = JSONObject(body)
                if (!json.optBoolean("success", false)) return null
                val lat = json.optDouble("latitude", Double.NaN)
                val lon = json.optDouble("longitude", Double.NaN)
                if (lat.isNaN() || lon.isNaN()) return null
                val city = json.optString("city").ifBlank { "Моё местоположение" }
                UserLocation(lat, lon, cleanCityName(city))
            }
        } catch (e: Exception) {
            null
        }
    }
}
