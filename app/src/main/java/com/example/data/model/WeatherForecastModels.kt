package com.example.data.model

enum class CulturalRegion(val label: String) {
    PAN_INDIA("Pan-India"),
    NORTH_INDIA("North India"),
    SOUTH_INDIA("South India"),
    WEST_INDIA("West India"),
    EAST_INDIA("East India");

    companion object {
        fun fromCity(city: String): CulturalRegion {
            val normalized = city.trim().lowercase()
            return when {
                normalized.contains("bengaluru") || normalized.contains("bangalore") ||
                    normalized.contains("chennai") || normalized.contains("hyderabad") ||
                    normalized.contains("kochi") || normalized.contains("cochin") ||
                    normalized.contains("thiruvananthapuram") || normalized.contains("trivandrum") ||
                    normalized.contains("coimbatore") || normalized.contains("madurai") ||
                    normalized.contains("mysuru") || normalized.contains("mysore") ||
                    normalized.contains("visakhapatnam") -> SOUTH_INDIA
                normalized.contains("mumbai") || normalized.contains("pune") ||
                    normalized.contains("ahmedabad") || normalized.contains("surat") ||
                    normalized.contains("goa") || normalized.contains("panaji") ||
                    normalized.contains("nagpur") || normalized.contains("vadodara") ||
                    normalized.contains("rajkot") || normalized.contains("nashik") -> WEST_INDIA
                normalized.contains("kolkata") || normalized.contains("calcutta") ||
                    normalized.contains("bhubaneswar") || normalized.contains("guwahati") ||
                    normalized.contains("patna") || normalized.contains("ranchi") ||
                    normalized.contains("darjeeling") || normalized.contains("siliguri") -> EAST_INDIA
                normalized.contains("delhi") || normalized.contains("new delhi") ||
                    normalized.contains("noida") || normalized.contains("gurgaon") ||
                    normalized.contains("gurugram") || normalized.contains("jaipur") ||
                    normalized.contains("udaipur") || normalized.contains("jodhpur") ||
                    normalized.contains("lucknow") || normalized.contains("chandigarh") ||
                    normalized.contains("amritsar") || normalized.contains("varanasi") ||
                    normalized.contains("shimla") || normalized.contains("dehradun") ||
                    normalized.contains("agra") || normalized.contains("indore") ||
                    normalized.contains("bhopal") -> NORTH_INDIA
                else -> PAN_INDIA
            }
        }
    }
}

enum class WeatherCondition(
    val label: String,
    val isRainy: Boolean = false,
    val isStormy: Boolean = false
) {
    CLEAR("Clear Sky"),
    PARTLY_CLOUDY("Partly Cloudy"),
    CLOUDY("Overcast"),
    FOG("Misty / Fog"),
    DRIZZLE("Light Drizzle", isRainy = true),
    RAIN("Rain Showers", isRainy = true),
    HEAVY_RAIN("Heavy Rain", isRainy = true),
    THUNDERSTORM("Thunderstorm", isRainy = true, isStormy = true),
    SNOW("Snow / Crisp Cold"),
    UNKNOWN("Variable");

    companion object {
        fun fromWmoCode(code: Int): WeatherCondition = when (code) {
            0 -> CLEAR
            1, 2 -> PARTLY_CLOUDY
            3 -> CLOUDY
            45, 48 -> FOG
            51, 53, 55, 56, 57 -> DRIZZLE
            61, 63, 80, 81 -> RAIN
            65, 66, 67, 82 -> HEAVY_RAIN
            71, 73, 75, 77, 85, 86 -> SNOW
            95, 96, 99 -> THUNDERSTORM
            else -> UNKNOWN
        }
    }
}

enum class ThermalComfortBand(val label: String) {
    COOL("Cool"),
    PLEASANT("Mild"),
    WARM("Warm"),
    HOT("Hot")
}

data class DailyWeatherForecast(
    val dateKey: String,
    val tempMaxC: Double,
    val tempMinC: Double,
    val precipitationProbPct: Int,
    val humidityPct: Int,
    val windKmh: Double,
    val weatherCode: Int,
    val condition: WeatherCondition = WeatherCondition.fromWmoCode(weatherCode)
) {
    val thermalBand: ThermalComfortBand
        get() = when {
            tempMaxC >= 32.0 -> ThermalComfortBand.HOT
            tempMaxC >= 27.0 -> ThermalComfortBand.WARM
            tempMaxC <= 21.0 || tempMinC <= 14.0 -> ThermalComfortBand.COOL
            else -> ThermalComfortBand.PLEASANT
        }

    val needsRainGear: Boolean
        get() = condition.isRainy || precipitationProbPct >= 45

    val isHighHumidity: Boolean
        get() = humidityPct >= 72

    val roundedMaxC: Int get() = kotlin.math.round(tempMaxC).toInt()
    val roundedMinC: Int get() = kotlin.math.round(tempMinC).toInt()

    val tempRangeLabel: String get() = "${roundedMinC}°–${roundedMaxC}°C"
    val shortTempLabel: String get() = "${roundedMaxC}°"
}

data class CityWeatherSnapshot(
    val queryCity: String,
    val resolvedLabel: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val fetchedAtEpochMs: Long,
    val dailyForecasts: List<DailyWeatherForecast>,
    val isCachedFallback: Boolean = false
) {
    fun forecastForDate(dateKey: String): DailyWeatherForecast? =
        dailyForecasts.firstOrNull { it.dateKey == dateKey }

    val forecastByDate: Map<String, DailyWeatherForecast>
        get() = dailyForecasts.associateBy { it.dateKey }
}

data class SmartDailyOutfitRecommendation(
    val dateKey: String,
    val city: String,
    val weather: DailyWeatherForecast?,
    val culturalEvent: FestiveCalendarEvent?,
    val outfit: SavedOutfit,
    val garments: List<Garment>,
    val readinessScore: Int,
    val weatherBadgeLabel: String,
    val fabricAdvisory: String,
    val layeringTip: String,
    val weatherAlertText: String?,
    val laundryWarnings: List<String>,
    val rationale: String,
    val isRegionalEventMatch: Boolean = false
)

val POPULAR_INDIAN_WEATHER_CITIES = listOf(
    "Bengaluru",
    "Mumbai",
    "Delhi",
    "Jaipur",
    "Chennai",
    "Kolkata",
    "Hyderabad",
    "Kochi",
    "Pune",
    "Ahmedabad"
)
