package com.example.data.repository

import com.example.core.isSafeExternalHttpsUrl
import com.example.core.sanitizeAiPromptInput
import com.example.data.model.CityWeatherSnapshot
import com.example.data.model.DailyWeatherForecast
import com.example.data.model.WeatherCondition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import javax.net.ssl.HttpsURLConnection

interface WeatherForecastRepository {
    suspend fun fetchForecastForCity(
        city: String,
        forceRefresh: Boolean = false
    ): Result<CityWeatherSnapshot>
}

data class GeocodingLocation(
    val name: String,
    val regionLabel: String,
    val latitude: Double,
    val longitude: Double
)

class OpenMeteoWeatherRepository(
    private val clockMs: () -> Long = { System.currentTimeMillis() },
    private val cacheTtlMs: Long = 30 * 60 * 1000L
) : WeatherForecastRepository {

    private val cache = ConcurrentHashMap<String, CityWeatherSnapshot>()

    override suspend fun fetchForecastForCity(
        city: String,
        forceRefresh: Boolean
    ): Result<CityWeatherSnapshot> = withContext(Dispatchers.IO) {
        val cleanCity = sanitizeAiPromptInput(city, maxLen = 60).ifBlank { "Bengaluru" }
        val cacheKey = cleanCity.lowercase()
        val existing = cache[cacheKey]
        val now = clockMs()
        if (!forceRefresh && existing != null && (now - existing.fetchedAtEpochMs) in 0L until cacheTtlMs) {
            return@withContext Result.success(existing.copy(isCachedFallback = false))
        }

        try {
            val encodedCity = URLEncoder.encode(cleanCity, "UTF-8")
            val geocodeUrl = "https://geocoding-api.open-meteo.com/v1/search?name=$encodedCity&count=1&format=json&language=en"
            val geoJson = fetchHttpsJson(geocodeUrl)
            val location = parseGeocodingJson(geoJson, cleanCity)
                ?: return@withContext Result.failure(
                    IllegalArgumentException("City \"$cleanCity\" not found. Try a nearby major city.")
                )

            val forecastUrl = buildString {
                append("https://api.open-meteo.com/v1/forecast")
                append("?latitude=").append(location.latitude)
                append("&longitude=").append(location.longitude)
                append("&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,relative_humidity_2m_mean,wind_speed_10m_max")
                append("&timezone=auto&forecast_days=14")
            }
            val forecastJson = fetchHttpsJson(forecastUrl)
            val snapshot = parseForecastJson(
                rawJson = forecastJson,
                queryCity = cleanCity,
                location = location,
                fetchedAtEpochMs = clockMs()
            )
            cache[cacheKey] = snapshot
            Result.success(snapshot)
        } catch (e: Exception) {
            if (existing != null) {
                Result.success(existing.copy(isCachedFallback = true))
            } else {
                Result.failure(e)
            }
        }
    }

    private fun fetchHttpsJson(urlString: String): String {
        if (!isSafeExternalHttpsUrl(urlString)) {
            throw SecurityException("Blocked unsafe weather endpoint URL.")
        }
        val conn = (URL(urlString).openConnection() as HttpsURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "ZariWardrobeApp/1.0")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IOException("Weather service returned HTTP $code.")
            }
            conn.inputStream.use { input ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(4096)
                var total = 0
                while (true) {
                    val read = input.read(buf)
                    if (read == -1) break
                    total += read
                    if (total > MAX_RESPONSE_BYTES) {
                        throw IOException("Weather response exceeded size limit.")
                    }
                    out.write(buf, 0, read)
                }
                out.toString(Charsets.UTF_8.name())
            }
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private const val CONNECT_TIMEOUT_MS = 8_000
        private const val READ_TIMEOUT_MS = 8_000
        private const val MAX_RESPONSE_BYTES = 512 * 1024

        fun parseGeocodingJson(rawJson: String, fallbackName: String): GeocodingLocation? {
            if (rawJson.isBlank()) return null
            val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return null
            val results = root.optJSONArray("results") ?: return null
            if (results.length() == 0) return null
            val first = results.optJSONObject(0) ?: return null
            val lat = first.optDouble("latitude", Double.NaN)
            val lon = first.optDouble("longitude", Double.NaN)
            if (!lat.isFinite() || !lon.isFinite() || lat !in -90.0..90.0 || lon !in -180.0..180.0) {
                return null
            }
            val name = first.optString("name", fallbackName).trim().ifBlank { fallbackName }
            val admin = first.optString("admin1", "").trim()
            val country = first.optString("country", "").trim()
            val labelParts = listOf(name, admin.ifBlank { country }).filter { it.isNotBlank() }.distinct()
            return GeocodingLocation(
                name = name,
                regionLabel = labelParts.joinToString(", ").ifBlank { fallbackName },
                latitude = lat,
                longitude = lon
            )
        }

        fun parseForecastJson(
            rawJson: String,
            queryCity: String,
            location: GeocodingLocation,
            fetchedAtEpochMs: Long
        ): CityWeatherSnapshot {
            val root = JSONObject(rawJson)
            val daily = root.optJSONObject("daily")
                ?: throw IOException("Forecast response missing daily weather block.")
            val times = daily.optJSONArray("time")
                ?: throw IOException("Forecast response missing dates.")
            val maxArr = daily.optJSONArray("temperature_2m_max")
            val minArr = daily.optJSONArray("temperature_2m_min")
            val precipArr = daily.optJSONArray("precipitation_probability_max")
            val humidArr = daily.optJSONArray("relative_humidity_2m_mean")
            val windArr = daily.optJSONArray("wind_speed_10m_max")
            val codeArr = daily.optJSONArray("weather_code")

            val count = times.length().coerceAtMost(14)
            val forecasts = buildList {
                for (i in 0 until count) {
                    val dateKey = times.optString(i, "").trim()
                    if (!DATE_KEY_REGEX.matches(dateKey)) continue
                    val rawMax = maxArr?.optDouble(i, Double.NaN) ?: Double.NaN
                    val rawMin = minArr?.optDouble(i, Double.NaN) ?: Double.NaN
                    if (!rawMax.isFinite() || !rawMin.isFinite()) continue
                    val precip = (precipArr?.optInt(i, 0) ?: 0).coerceIn(0, 100)
                    val humidity = (humidArr?.optInt(i, 55) ?: 55).coerceIn(0, 100)
                    val rawWind = windArr?.optDouble(i, 0.0) ?: 0.0
                    val wind = if (rawWind.isFinite() && rawWind >= 0.0) rawWind else 0.0
                    val wmoCode = codeArr?.optInt(i, 0) ?: 0
                    add(
                        DailyWeatherForecast(
                            dateKey = dateKey,
                            tempMaxC = rawMax.coerceIn(-40.0, 58.0),
                            tempMinC = rawMin.coerceIn(-50.0, 52.0),
                            precipitationProbPct = precip,
                            humidityPct = humidity,
                            windKmh = wind.coerceIn(0.0, 180.0),
                            weatherCode = wmoCode,
                            condition = WeatherCondition.fromWmoCode(wmoCode)
                        )
                    )
                }
            }
            if (forecasts.isEmpty()) {
                throw IOException("Forecast response contained no valid daily entries.")
            }

            return CityWeatherSnapshot(
                queryCity = queryCity,
                resolvedLabel = location.regionLabel,
                latitude = location.latitude,
                longitude = location.longitude,
                timezone = root.optString("timezone", "Asia/Kolkata").ifBlank { "Asia/Kolkata" },
                fetchedAtEpochMs = fetchedAtEpochMs,
                dailyForecasts = forecasts,
                isCachedFallback = false
            )
        }

        private val DATE_KEY_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    }
}
