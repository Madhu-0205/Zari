package com.example.domain

import com.example.data.model.CulturalRegion
import com.example.data.model.DailyWeatherForecast
import com.example.data.model.FestiveCalendarEvent
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.OutfitSource
import com.example.data.model.SavedOutfit
import com.example.data.model.SmartDailyOutfitRecommendation
import com.example.data.model.ThermalComfortBand
import com.example.data.model.UserProfile
import com.example.data.model.WearStyleCategory

object SmartCalendarPlannerEngine {

    private val breathableFabrics = listOf("cotton", "linen", "khadi", "mulmul", "chanderi", "kota", "rayon", "handloom", "chambray", "poplin", "voile")
    private val warmLayerFabrics = listOf("wool", "cashmere", "velvet", "brocade", "raw silk", "tussar", "tweed", "fleece", "denim", "knit", "jacquard")
    private val rainSensitiveTokens = listOf("suede", "velvet", "silk", "banarasi", "zari", "brocade", "organza", "chiffon")
    private val darkSafeColors = listOf("navy", "indigo", "black", "charcoal", "emerald", "maroon", "burgundy", "olive", "brown", "slate", "plum", "teal", "wine", "forest")
    private val lightColors = listOf("ivory", "white", "cream", "off-white", "beige", "pastel", "ecru", "sand")

    fun prioritizeEventsForCity(
        events: List<FestiveCalendarEvent>,
        city: String
    ): List<FestiveCalendarEvent> {
        val cityRegion = CulturalRegion.fromCity(city)
        return events.sortedWith(
            compareBy<FestiveCalendarEvent> { it.dateKey }
                .thenByDescending { ev ->
                    when {
                        cityRegion != CulturalRegion.PAN_INDIA && ev.culturalRegion == cityRegion -> 2
                        ev.culturalRegion == CulturalRegion.PAN_INDIA -> 1
                        else -> 0
                    }
                }
        )
    }

    fun pickPrimaryEventForDate(
        events: List<FestiveCalendarEvent>,
        dateKey: String,
        city: String
    ): Pair<FestiveCalendarEvent?, Boolean> {
        val dayEvents = events.filter { it.dateKey == dateKey }
        if (dayEvents.isEmpty()) return null to false
        val region = CulturalRegion.fromCity(city)
        val regionalMatch = dayEvents.firstOrNull {
            region != CulturalRegion.PAN_INDIA && it.culturalRegion == region
        }
        return if (regionalMatch != null) {
            regionalMatch to true
        } else {
            dayEvents.first() to false
        }
    }

    fun recommendDailyWearForDate(
        dateKey: String,
        city: String,
        wardrobe: List<Garment>,
        profile: UserProfile?,
        weather: DailyWeatherForecast?,
        culturalEvents: List<FestiveCalendarEvent>,
        recentlyPlannedGarmentIds: Set<String> = emptySet()
    ): SmartDailyOutfitRecommendation? {
        val active = wardrobe.filter { !it.archived }
        val clean = active.filter { !it.inLaundry }
        if (clean.isEmpty()) return null

        val (primaryEvent, isRegionalMatch) = pickPrimaryEventForDate(culturalEvents, dateKey, city)
        val effectiveRegion = CulturalRegion.fromCity(city)
        val isEventDay = primaryEvent != null
        val isRainy = weather?.needsRainGear == true
        val isHotOrWarm = weather?.thermalBand == ThermalComfortBand.HOT || weather?.thermalBand == ThermalComfortBand.WARM
        val isCool = weather?.thermalBand == ThermalComfortBand.COOL
        val isHumid = weather?.isHighHumidity == true

        fun scoreGarment(garment: Garment): Int {
            var score = 40
            val fabricLower = garment.fabric.lowercase()
            val nameLower = garment.name.lowercase()
            val colorLower = garment.color.lowercase()
            val subLower = garment.subcategory.lowercase()
            val haystack = "$nameLower $subLower $fabricLower $colorLower ${garment.occasions.joinToString(" ").lowercase()}"

            // Thermal & fabric breathability scoring
            if (isHotOrWarm || isHumid) {
                if (breathableFabrics.any { it in fabricLower || it in nameLower }) score += 26
                if (warmLayerFabrics.any { it in fabricLower || it in nameLower }) score -= 24
                if (lightColors.any { it in colorLower }) score += 8
            } else if (isCool) {
                if (warmLayerFabrics.any { it in fabricLower || it in nameLower }) score += 24
                if (garment.category == GarmentCategory.OUTERWEAR.label) score += 22
            } else {
                // Mild / pleasant weather
                if (breathableFabrics.any { it in fabricLower }) score += 8
            }

            // Rain / monsoon protection scoring
            if (isRainy) {
                if (rainSensitiveTokens.any { it in haystack }) score -= 22
                if (darkSafeColors.any { it in colorLower }) score += 16
                if (garment.category == GarmentCategory.BOTTOMS.label && lightColors.any { it in colorLower }) score -= 20
                if (garment.category == GarmentCategory.FOOTWEAR.label &&
                    (nameLower.contains("loafer") || nameLower.contains("sneaker") || nameLower.contains("boot") || nameLower.contains("kolhapuri"))
                ) {
                    score += 18
                }
            }

            // Cultural event scoring
            if (primaryEvent != null) {
                if (garment.wearStyleCategory() == primaryEvent.preferredWearStyle) score += 28
                if (primaryEvent.preferredWearStyle == WearStyleCategory.ETHNIC &&
                    garment.wearStyleCategory() == WearStyleCategory.FUSION
                ) score += 12
                val kwHits = primaryEvent.keywordHints.count { kw -> haystack.contains(kw.lowercase()) }
                score += (kwHits * 12).coerceAtMost(36)
                val colorHit = primaryEvent.recommendedColors.any { (cName, _) ->
                    cName.lowercase().split(" ").any { tok -> tok.length >= 4 && tok in colorLower }
                }
                if (colorHit) score += 14
            } else {
                // Everyday smart-casual rotation for work/daily wear
                val preferredOccasions = profile?.occasions.orEmpty().map { it.lowercase() }
                if (garment.occasions.any { it.lowercase() in listOf("office", "everyday", "casual", "work", "travel") }) {
                    score += 14
                }
                if (garment.occasions.any { o -> preferredOccasions.any { o.equals(it, true) } }) {
                    score += 8
                }
            }

            // Rotation & anti-repeat
            score -= (garment.wearCount.toInt().coerceAtMost(15))
            if (garment.id in recentlyPlannedGarmentIds) score -= 20
            if (garment.favorite) score += 4

            return score
        }

        val rankedSets = clean.filter { it.category == GarmentCategory.SETS.label }.sortedByDescending(::scoreGarment)
        val rankedTops = clean.filter {
            it.category == GarmentCategory.TOPS.label || it.category == GarmentCategory.ETHNIC.label
        }.sortedByDescending(::scoreGarment)
        val rankedBottoms = clean.filter { it.category == GarmentCategory.BOTTOMS.label }.sortedByDescending(::scoreGarment)
        val rankedLayers = clean.filter { it.category == GarmentCategory.OUTERWEAR.label }.sortedByDescending(::scoreGarment)
        val rankedFootwear = clean.filter { it.category == GarmentCategory.FOOTWEAR.label }.sortedByDescending(::scoreGarment)
        val rankedAccessories = clean.filter { it.category == GarmentCategory.ACCESSORIES.label }.sortedByDescending(::scoreGarment)

        val picked = mutableListOf<Garment>()
        val topSet = rankedSets.firstOrNull()
        val topItem = rankedTops.firstOrNull()

        val preferSet = topSet != null && (
            topItem == null ||
                (isEventDay && scoreGarment(topSet) >= scoreGarment(topItem) + 4)
            )

        if (preferSet) {
            picked += topSet
        } else {
            if (topItem != null) picked += topItem
            rankedBottoms.firstOrNull()?.let { picked += it }
        }

        // Layering decision based on temperature + event formality
        val shouldLayer = when {
            isCool -> rankedLayers.isNotEmpty()
            isEventDay && !isHotOrWarm -> rankedLayers.isNotEmpty()
            isHotOrWarm && !isEventDay -> false
            isHumid && isRainy -> false
            else -> rankedLayers.firstOrNull()?.let {
                breathableFabrics.any { fab -> fab in it.fabric.lowercase() }
            } == true
        }
        if (shouldLayer) {
            rankedLayers.firstOrNull()?.let { picked += it }
        }

        rankedFootwear.firstOrNull()?.let { picked += it }
        if (isEventDay || !isHotOrWarm) {
            rankedAccessories.firstOrNull()?.let { picked += it }
        }

        val finalGarments = picked.distinctBy { it.id }
        if (finalGarments.isEmpty()) return null

        // Check if ideal cultural/weather pieces are blocked in laundry
        val laundryWarnings = active.filter { it.inLaundry }.filter { g ->
            when {
                primaryEvent != null -> primaryEvent.keywordHints.any { kw ->
                    g.name.contains(kw, true) || g.fabric.contains(kw, true)
                }
                isCool -> g.category == GarmentCategory.OUTERWEAR.label
                isHotOrWarm -> breathableFabrics.any { it in g.fabric.lowercase() }
                else -> false
            }
        }.take(2).map { "${it.name} is in laundry" }

        val weatherBadge = buildWeatherBadgeLabel(weather)
        val fabricAdvisory = buildFabricAdvisory(weather, primaryEvent)
        val layeringTip = buildLayeringTip(weather, primaryEvent, shouldLayer, finalGarments)
        val weatherAlert = buildWeatherAlert(weather)
        val outfitTitle = buildOutfitTitle(weather, primaryEvent, finalGarments)
        val occasionLabel = when {
            primaryEvent != null -> primaryEvent.title.take(48)
            isRainy -> "Monsoon Daily Wear"
            isCool -> "Cool Weather Daily Edit"
            isHotOrWarm -> "Breathable Daily Wear"
            else -> "Smart Daily Wear"
        }

        val rationale = buildString {
            if (primaryEvent != null) {
                val regionPrefix = if (isRegionalMatch) "${effectiveRegion.label} pick for " else "Curated for "
                append(regionPrefix).append(primaryEvent.title)
                if (weather != null) {
                    append(" in ${weather.roundedMaxC}°C ${weather.condition.label.lowercase()}.")
                } else {
                    append(".")
                }
            } else if (weather != null) {
                append("Matched for $city: ${weather.tempRangeLabel}, ${weather.condition.label.lowercase()}")
                if (isRainy) append(" (${weather.precipitationProbPct}% rain)")
                else if (isHumid) append(" (${weather.humidityPct}% humidity)")
                append(".")
            } else {
                append("Clean, low-rotation daily wear selected from your $city wardrobe.")
            }
            if (recentlyPlannedGarmentIds.isNotEmpty() && finalGarments.none { it.id in recentlyPlannedGarmentIds }) {
                append(" Fresh rotation—no repeats from adjacent days.")
            }
        }

        val readiness = calculateReadinessScore(
            finalGarments = finalGarments,
            primaryEvent = primaryEvent,
            weather = weather,
            isRainy = isRainy,
            isHotOrWarm = isHotOrWarm,
            isCool = isCool
        )

        val outfit = SavedOutfit(
            id = "smart_day_${dateKey}_${primaryEvent?.id ?: "daily"}",
            title = outfitTitle,
            occasion = occasionLabel,
            garmentIds = finalGarments.map { it.id },
            explanation = rationale,
            styleNotes = "$fabricAdvisory $layeringTip".trim().take(280),
            source = OutfitSource.TODAY_ENGINE.wireValue
        )

        return SmartDailyOutfitRecommendation(
            dateKey = dateKey,
            city = city,
            weather = weather,
            culturalEvent = primaryEvent,
            outfit = outfit,
            garments = finalGarments,
            readinessScore = readiness,
            weatherBadgeLabel = weatherBadge,
            fabricAdvisory = fabricAdvisory,
            layeringTip = layeringTip,
            weatherAlertText = weatherAlert,
            laundryWarnings = laundryWarnings,
            rationale = rationale,
            isRegionalEventMatch = isRegionalMatch
        )
    }

    private fun buildWeatherBadgeLabel(weather: DailyWeatherForecast?): String {
        if (weather == null) return "Closet Match"
        return buildString {
            append(weather.tempRangeLabel)
            append(" · ")
            append(weather.condition.label)
            if (weather.precipitationProbPct >= 25) {
                append(" · ${weather.precipitationProbPct}% rain")
            }
        }
    }

    private fun buildFabricAdvisory(
        weather: DailyWeatherForecast?,
        event: FestiveCalendarEvent?
    ): String = when {
        weather == null && event != null -> event.craftSuggestion
        weather == null -> "Balanced cotton, linen, or handloom blends from your clean closet."
        weather.needsRainGear ->
            "Rain-safe picks favored: darker tones, quick-dry cotton/blends, and practical footwear over delicate zari or suede."
        weather.thermalBand == ThermalComfortBand.HOT || weather.isHighHumidity ->
            "Breathable cotton, linen, khadi, or Chanderi weaves prioritized for heat & ${weather.humidityPct}% humidity."
        weather.thermalBand == ThermalComfortBand.COOL ->
            "Structured silk, woven layers, or warmer textures prioritized for ${weather.roundedMinC}°C lows."
        else ->
            "Mild weather lets you wear effortless handlooms, tailored shirts, or smart fusion layers comfortably."
    }

    private fun buildLayeringTip(
        weather: DailyWeatherForecast?,
        event: FestiveCalendarEvent?,
        didLayer: Boolean,
        garments: List<Garment>
    ): String {
        val layerName = garments.firstOrNull { it.category == GarmentCategory.OUTERWEAR.label }?.name
        return when {
            weather?.needsRainGear == true ->
                "Skip floor-grazing hems and carry a compact umbrella; tuck delicate stoles inside a water-resistant bag."
            weather?.thermalBand == ThermalComfortBand.COOL && layerName != null ->
                "Keep $layerName on hand for evening drops around ${weather.roundedMinC}°C."
            weather?.thermalBand == ThermalComfortBand.COOL ->
                "Consider adding a shawl, Nehru jacket, or denim layer if heading out after dusk."
            weather?.thermalBand == ThermalComfortBand.HOT && !didLayer ->
                "Kept unlayered to maximize airflow during peak afternoon warmth (${weather.roundedMaxC}°C)."
            event != null && layerName != null ->
                "Finished with $layerName for ceremony polish."
            else ->
                "Clean single-layer balance with easy day-to-evening comfort."
        }
    }

    private fun buildWeatherAlert(weather: DailyWeatherForecast?): String? {
        if (weather == null) return null
        return when {
            weather.condition.isStormy ->
                "Thunderstorm alert (${weather.precipitationProbPct}% chance) — avoid heirloom silk & delicate juttis."
            weather.precipitationProbPct >= 60 ->
                "High rain chance (${weather.precipitationProbPct}%) — opt for dark, quick-dry hemlines & grippy footwear."
            weather.tempMaxC >= 36.0 ->
                "Heat advisory (${weather.roundedMaxC}°C) — stick to loose ivory cotton, linen, or mulmul."
            weather.tempMinC <= 11.0 ->
                "Chilly evening (${weather.roundedMinC}°C low) — add a warm outer layer or pashmina."
            weather.windKmh >= 32.0 ->
                "Breezy gusts (${weather.windKmh.toInt()} km/h) — secure dupattas and light scarves."
            else -> null
        }
    }

    private fun buildOutfitTitle(
        weather: DailyWeatherForecast?,
        event: FestiveCalendarEvent?,
        garments: List<Garment>
    ): String {
        val lead = garments.firstOrNull()
        return when {
            event != null -> "${event.title.substringBefore(" ·").take(20)} Edit"
            weather?.needsRainGear == true -> "Monsoon-Smart ${lead?.color ?: "Indigo"} Edit"
            weather?.thermalBand == ThermalComfortBand.COOL -> "Layered ${lead?.color ?: "Heritage"} Edit"
            weather?.thermalBand == ThermalComfortBand.HOT -> "Airy ${lead?.color ?: "Cotton"} Edit"
            else -> "${lead?.color ?: "Daily"} ${lead?.fabric?.takeIf { it.isNotBlank() }?.split(" ")?.firstOrNull() ?: "Atelier"} Edit"
        }.take(42)
    }

    private fun calculateReadinessScore(
        finalGarments: List<Garment>,
        primaryEvent: FestiveCalendarEvent?,
        weather: DailyWeatherForecast?,
        isRainy: Boolean,
        isHotOrWarm: Boolean,
        isCool: Boolean
    ): Int {
        var score = 55
        if (finalGarments.size >= 3) score += 15 else if (finalGarments.size == 2) score += 8
        val allFabrics = finalGarments.joinToString(" ") { "${it.fabric} ${it.name}" }.lowercase()
        val hasOuter = finalGarments.any { it.category == GarmentCategory.OUTERWEAR.label }
        if (weather != null) {
            if (isHotOrWarm && breathableFabrics.any { it in allFabrics }) score += 14
            if (isCool && hasOuter) score += 14
            if (isRainy && rainSensitiveTokens.none { it in allFabrics }) score += 12
        } else {
            score += 6
        }
        if (primaryEvent != null) {
            val matchesStyle = finalGarments.any { it.wearStyleCategory() == primaryEvent.preferredWearStyle }
            if (matchesStyle) score += 12
        } else {
            score += 6
        }
        return score.coerceIn(45, 99)
    }
}
