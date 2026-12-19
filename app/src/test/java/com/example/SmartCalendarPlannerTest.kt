package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.ai.ZariAiService
import com.example.core.ZariRateLimitRegistry
import com.example.data.model.CityWeatherSnapshot
import com.example.data.model.CulturalRegion
import com.example.data.model.DailyWeatherForecast
import com.example.data.model.FestiveCalendarEvent
import com.example.data.model.FestiveEventCategory
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.UserProfile
import com.example.data.model.WearStyleCategory
import com.example.data.model.WeatherCondition
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.GeocodingLocation
import com.example.data.repository.GuestWardrobeDataSource
import com.example.data.repository.OpenMeteoWeatherRepository
import com.example.data.repository.WeatherForecastRepository
import com.example.domain.SmartCalendarPlannerEngine
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.screens.PlannerScreen
import com.example.ui.theme.ZariTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class SmartCalendarPlannerTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `parseGeocodingJson and parseForecastJson parse valid Open-Meteo payloads and reject malformed data`() {
        val geoJson = """
            {
              "results": [
                {
                  "name": "Bengaluru",
                  "admin1": "Karnataka",
                  "country": "India",
                  "latitude": 12.9716,
                  "longitude": 77.5946
                }
              ]
            }
        """.trimIndent()

        val geo = OpenMeteoWeatherRepository.parseGeocodingJson(geoJson, "Bengaluru")
        assertNotNull(geo)
        assertEquals("Bengaluru, Karnataka", geo!!.regionLabel)
        assertEquals(12.9716, geo.latitude, 0.001)

        assertNull(OpenMeteoWeatherRepository.parseGeocodingJson("""{"results":[]}""", "Nowhere"))
        assertNull(OpenMeteoWeatherRepository.parseGeocodingJson("not-json", "Bengaluru"))

        val forecastJson = """
            {
              "timezone": "Asia/Kolkata",
              "daily": {
                "time": ["2026-12-19", "2026-12-20"],
                "weather_code": [0, 63],
                "temperature_2m_max": [28.4, 24.1],
                "temperature_2m_min": [17.2, 18.6],
                "precipitation_probability_max": [10, 75],
                "relative_humidity_2m_mean": [58, 86],
                "wind_speed_10m_max": [14.2, 22.8]
              }
            }
        """.trimIndent()

        val snapshot = OpenMeteoWeatherRepository.parseForecastJson(
            rawJson = forecastJson,
            queryCity = "Bengaluru",
            location = geo,
            fetchedAtEpochMs = 123456L
        )
        assertEquals(2, snapshot.dailyForecasts.size)
        assertEquals(WeatherCondition.CLEAR, snapshot.dailyForecasts[0].condition)
        assertFalse(snapshot.dailyForecasts[0].needsRainGear)
        assertEquals(WeatherCondition.RAIN, snapshot.dailyForecasts[1].condition)
        assertTrue(snapshot.dailyForecasts[1].needsRainGear)
        assertTrue(snapshot.dailyForecasts[1].isHighHumidity)
    }

    @Test
    fun `cultural region mapping prioritizes regional festivals for user city`() {
        assertEquals(CulturalRegion.SOUTH_INDIA, CulturalRegion.fromCity("Bengaluru"))
        assertEquals(CulturalRegion.WEST_INDIA, CulturalRegion.fromCity("Mumbai"))
        assertEquals(CulturalRegion.NORTH_INDIA, CulturalRegion.fromCity("Jaipur"))
        assertEquals(CulturalRegion.EAST_INDIA, CulturalRegion.fromCity("Kolkata"))

        val sameDate = "2026-12-25"
        val northEvent = FestiveCalendarEvent(
            id = "e_north",
            title = "Lohri Gathering",
            subtitle = "",
            category = FestiveEventCategory.CULTURAL_FESTIVAL,
            dateKey = sameDate,
            monthDayLabel = "25 Dec",
            regionOrTradition = "North",
            dressCodeLabel = "Warm Silk",
            craftSuggestion = "Bandhgala",
            recommendedColors = emptyList(),
            preferredWearStyle = WearStyleCategory.ETHNIC,
            keywordHints = listOf("bandhgala"),
            suggestedProductIds = emptyList(),
            stylingTip = "",
            culturalRegion = CulturalRegion.NORTH_INDIA
        )
        val southEvent = northEvent.copy(
            id = "e_south",
            title = "Ugadi Morning",
            regionOrTradition = "South",
            culturalRegion = CulturalRegion.SOUTH_INDIA
        )

        val prioritized = SmartCalendarPlannerEngine.prioritizeEventsForCity(
            events = listOf(northEvent, southEvent),
            city = "Chennai"
        )
        assertEquals("e_south", prioritized.first().id)

        val (picked, isRegional) = SmartCalendarPlannerEngine.pickPrimaryEventForDate(
            events = listOf(northEvent, southEvent),
            dateKey = sameDate,
            city = "Bengaluru"
        )
        assertEquals("e_south", picked?.id)
        assertTrue(isRegional)
    }

    @Test
    fun `engine adapts daily recommendation for hot humid vs cool vs rainy vs festival and skips laundry`() {
        val cottonShirt = Garment(
            id = "g_cotton",
            name = "White Linen Shirt",
            category = GarmentCategory.TOPS.label,
            color = "Off-White",
            fabric = "Pure Linen Cotton",
            occasions = listOf("Everyday", "Office")
        )
        val velvetKurta = Garment(
            id = "g_velvet",
            name = "Heavy Velvet Kurta",
            category = GarmentCategory.ETHNIC.label,
            color = "Maroon",
            fabric = "Velvet Brocade",
            occasions = listOf("Wedding", "Festive")
        )
        val woolJacket = Garment(
            id = "g_wool",
            name = "Charcoal Wool Bandhgala",
            category = GarmentCategory.OUTERWEAR.label,
            color = "Charcoal",
            fabric = "Merino Wool",
            occasions = listOf("Office", "Formal", "Festive")
        )
        val darkTrouser = Garment(
            id = "g_dark_pant",
            name = "Indigo Cotton Trouser",
            category = GarmentCategory.BOTTOMS.label,
            color = "Indigo Navy",
            fabric = "Cotton Twill",
            occasions = listOf("Office", "Everyday")
        )
        val whiteTrouser = Garment(
            id = "g_white_pant",
            name = "Ivory Silk Trouser",
            category = GarmentCategory.BOTTOMS.label,
            color = "Ivory",
            fabric = "Pure Silk",
            occasions = listOf("Festive")
        )
        val loafer = Garment(
            id = "g_loafer",
            name = "Tan Leather Loafer",
            category = GarmentCategory.FOOTWEAR.label,
            color = "Brown",
            fabric = "Leather",
            occasions = listOf("Office", "Everyday")
        )
        val laundryKurta = Garment(
            id = "g_laundry_kurta",
            name = "Chanderi Festive Kurta",
            category = GarmentCategory.ETHNIC.label,
            color = "Ivory",
            fabric = "Chanderi Cotton Silk",
            occasions = listOf("Festive", "Puja"),
            inLaundry = true
        )
        val wardrobe = listOf(cottonShirt, velvetKurta, woolJacket, darkTrouser, whiteTrouser, loafer, laundryKurta)
        val profile = UserProfile(climateCity = "Bengaluru", occasions = listOf("Office", "Festive"))

        val hotDay = DailyWeatherForecast(
            dateKey = "2026-12-20",
            tempMaxC = 36.5,
            tempMinC = 25.0,
            precipitationProbPct = 5,
            humidityPct = 78,
            windKmh = 10.0,
            weatherCode = 0
        )
        val hotRec = SmartCalendarPlannerEngine.recommendDailyWearForDate(
            dateKey = hotDay.dateKey,
            city = "Chennai",
            wardrobe = wardrobe,
            profile = profile,
            weather = hotDay,
            culturalEvents = emptyList()
        )!!
        assertTrue(hotRec.garments.any { it.id == cottonShirt.id })
        assertFalse(hotRec.garments.any { it.id == woolJacket.id })
        assertNotNull(hotRec.weatherAlertText)

        val coolDay = DailyWeatherForecast(
            dateKey = "2026-12-21",
            tempMaxC = 18.0,
            tempMinC = 9.5,
            precipitationProbPct = 0,
            humidityPct = 42,
            windKmh = 12.0,
            weatherCode = 1
        )
        val coolRec = SmartCalendarPlannerEngine.recommendDailyWearForDate(
            dateKey = coolDay.dateKey,
            city = "Delhi",
            wardrobe = wardrobe,
            profile = profile,
            weather = coolDay,
            culturalEvents = emptyList()
        )!!
        assertTrue(coolRec.garments.any { it.id == woolJacket.id })
        assertNotNull(coolRec.weatherAlertText)

        val rainyDay = DailyWeatherForecast(
            dateKey = "2026-12-22",
            tempMaxC = 26.0,
            tempMinC = 22.0,
            precipitationProbPct = 85,
            humidityPct = 90,
            windKmh = 26.0,
            weatherCode = 65
        )
        val rainRec = SmartCalendarPlannerEngine.recommendDailyWearForDate(
            dateKey = rainyDay.dateKey,
            city = "Mumbai",
            wardrobe = wardrobe,
            profile = profile,
            weather = rainyDay,
            culturalEvents = emptyList()
        )!!
        assertTrue(rainRec.garments.any { it.id == darkTrouser.id })
        assertFalse(rainRec.garments.any { it.id == whiteTrouser.id })
        assertTrue(rainRec.weatherAlertText!!.contains("85%"))

        val festival = FestiveCalendarEvent(
            id = "fest_ugadi_test",
            title = "Ugadi Morning Puja",
            subtitle = "Deccan spring new year",
            category = FestiveEventCategory.CULTURAL_FESTIVAL,
            dateKey = "2026-12-23",
            monthDayLabel = "23 Dec",
            regionOrTradition = "Karnataka",
            dressCodeLabel = "Chanderi & Silk",
            craftSuggestion = "Chanderi Kurta",
            recommendedColors = listOf("Ivory" to 0xFFF7F5F0L),
            preferredWearStyle = WearStyleCategory.ETHNIC,
            keywordHints = listOf("kurta", "chanderi", "puja"),
            suggestedProductIds = emptyList(),
            stylingTip = "Wear handloom",
            culturalRegion = CulturalRegion.SOUTH_INDIA
        )
        val festRec = SmartCalendarPlannerEngine.recommendDailyWearForDate(
            dateKey = "2026-12-23",
            city = "Bengaluru",
            wardrobe = wardrobe,
            profile = profile,
            weather = hotDay.copy(dateKey = "2026-12-23", tempMaxC = 29.0),
            culturalEvents = listOf(festival)
        )!!
        assertTrue(festRec.isRegionalEventMatch)
        assertFalse(festRec.garments.any { it.id == laundryKurta.id })
        assertTrue(festRec.laundryWarnings.any { it.contains("Chanderi Festive Kurta") })
    }

    @Test
    fun `PlannerScreen displays live weather strip, handles error retry, switches forecast day, and schedules smart outfit`() {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayKey = fmt.format(Date())
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowKey = fmt.format(cal.time)

        var attempts = 0
        val fakeRepo = object : WeatherForecastRepository {
            override suspend fun fetchForecastForCity(
                city: String,
                forceRefresh: Boolean
            ): Result<CityWeatherSnapshot> {
                attempts++
                if (attempts == 1) {
                    return Result.failure(IOException("No internet connection"))
                }
                return Result.success(
                    CityWeatherSnapshot(
                        queryCity = city,
                        resolvedLabel = "$city, India",
                        latitude = 12.97,
                        longitude = 77.59,
                        timezone = "Asia/Kolkata",
                        fetchedAtEpochMs = System.currentTimeMillis(),
                        dailyForecasts = listOf(
                            DailyWeatherForecast(
                                dateKey = todayKey,
                                tempMaxC = 29.0,
                                tempMinC = 19.0,
                                precipitationProbPct = 10,
                                humidityPct = 55,
                                windKmh = 12.0,
                                weatherCode = 0
                            ),
                            DailyWeatherForecast(
                                dateKey = tomorrowKey,
                                tempMaxC = 25.0,
                                tempMinC = 20.0,
                                precipitationProbPct = 80,
                                humidityPct = 88,
                                windKmh = 20.0,
                                weatherCode = 63
                            )
                        )
                    )
                )
            }
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        var nowMs = 500_000L
        val vm = MainViewModel(
            dataSource = GuestWardrobeDataSource(),
            prefsStore = UserPreferencesStore(context),
            aiService = ZariAiService(),
            currentUserId = "guest",
            rateLimits = ZariRateLimitRegistry(clockMs = { nowMs }),
            weatherRepository = fakeRepo
        )

        composeRule.setContent {
            ZariTheme {
                PlannerScreen(
                    viewModel = vm,
                    onBack = {}
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 5000L) {
            vm.garmentsState.value is UiState.Success &&
                vm.weatherState.value is UiState.Error &&
                composeRule.onAllNodesWithTag("planner_weather_error").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("planner_weather_error").assertIsDisplayed()

        // Retry succeeds and loads live weather strip
        nowMs += 3_000L
        composeRule.onNodeWithTag("planner_weather_retry_btn").performClick()

        composeRule.waitUntil(timeoutMillis = 5000L) {
            vm.weatherState.value is UiState.Success &&
                composeRule.onAllNodesWithTag("planner_weather_strip").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("planner_weather_strip").assertIsDisplayed()

        // Select tomorrow (rainy day) and verify rain alert updates recommendation card
        composeRule.onNodeWithTag("planner_forecast_day_$tomorrowKey").performClick()
        composeRule.onNodeWithTag("planner_calendar_scroll")
            .performScrollToNode(hasTestTag("smart_daily_recommendation_card"))
        composeRule.onNodeWithTag("smart_daily_recommendation_card").assertIsDisplayed()
        composeRule.onNodeWithText("High rain chance (80%)", substring = true).assertIsDisplayed()

        // Schedule the recommended outfit in 1 tap
        composeRule.onNodeWithTag("planner_calendar_scroll")
            .performScrollToNode(hasTestTag("smart_daily_schedule_btn"))
        composeRule.onNodeWithTag("smart_daily_schedule_btn").performClick()

        composeRule.waitUntil(timeoutMillis = 5000L) {
            val entries = (vm.plannerState.value as? UiState.Success)?.data.orEmpty()
            entries.any { it.dateKey == tomorrowKey }
        }
        val scheduled = (vm.plannerState.value as UiState.Success).data.first { it.dateKey == tomorrowKey }
        assertTrue(scheduled.notes.contains("80% rain"))
    }
}
