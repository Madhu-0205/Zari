package com.example.domain

import com.example.data.model.CanonicalProduct
import com.example.data.model.CatalogData
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.OutfitSource
import com.example.data.model.SavedOutfit
import com.example.data.model.SmartBuyAnalysis
import com.example.data.model.SmartBuyVerdict
import com.example.data.model.UserProfile
import com.example.data.model.WearStyleCategory
import kotlin.math.roundToInt

data class WardrobeAnalyticsSummary(
    val totalGarments: Int,
    val readyToWearCount: Int,
    val inLaundryCount: Int,
    val archivedCount: Int,
    val totalWardrobeValueInr: Long,
    val averageCostPerWearInr: Long,
    val categoryBreakdown: Map<String, Int>,
    val mostWornGarment: Garment?,
    val unwornGemsCount: Int,
    val pricedGarmentsCount: Int = 0
)

enum class CostEstimateSource {
    MARKETPLACE_MATCH,
    CATEGORY_BENCHMARK,
    WARDROBE_VALUATION
}

data class StudioPieceCostEstimate(
    val garment: Garment,
    val estimatedInr: Long,
    val matchedProduct: CanonicalProduct?,
    val source: CostEstimateSource,
    val matchLabel: String
)

data class StudioOutfitCostEstimate(
    val totalEstimatedInr: Long,
    val marketplaceMatchedCount: Int,
    val pieceEstimates: List<StudioPieceCostEstimate>,
    val tierLabel: String
)

object OutfitEngine {

    fun generateDailyRecommendations(
        garments: List<Garment>,
        profile: UserProfile?,
        occasionFilter: String? = null
    ): List<SavedOutfit> {
        val available = garments.filter { !it.archived && !it.inLaundry }
        if (available.isEmpty()) return emptyList()

        val tops = available.filter {
            it.category == GarmentCategory.TOPS.label || it.category == GarmentCategory.ETHNIC.label
        }
        val bottoms = available.filter { it.category == GarmentCategory.BOTTOMS.label }
        val layers = available.filter { it.category == GarmentCategory.OUTERWEAR.label }
        val footwear = available.filter { it.category == GarmentCategory.FOOTWEAR.label }
        val sets = available.filter { it.category == GarmentCategory.SETS.label }
        val accessories = available.filter { it.category == GarmentCategory.ACCESSORIES.label }

        val targetOccasions = listOfNotNull(occasionFilter) +
            (profile?.occasions?.ifEmpty { listOf("Work", "Festive", "Everyday") }
                ?: listOf("Work", "Festive", "Everyday"))

        val results = mutableListOf<SavedOutfit>()
        val usedSignatures = mutableSetOf<String>()

        // 1. Ethnic / Indo-Western Layered Edit
        val ethnicTop = available.firstOrNull { it.category == GarmentCategory.ETHNIC.label }
        if (ethnicTop != null) {
            val layer = layers.firstOrNull {
                it.occasions.any { o -> o.equals("Wedding", true) || o.equals("Festive", true) }
            } ?: layers.firstOrNull()
            val bottom = bottoms.firstOrNull()
            val shoe = footwear.firstOrNull()
            val ids = listOfNotNull(ethnicTop.id, layer?.id, bottom?.id, shoe?.id).distinct()
            val sig = ids.sorted().joinToString("+")
            if (ids.isNotEmpty() && usedSignatures.add(sig)) {
                val city = profile?.climateCity?.ifBlank { "your city" } ?: "your city"
                val lookName = if (layer != null) "Heritage Ivory Edit" else "${ethnicTop.color} Craft Edit"
                results += SavedOutfit(
                    id = "today_ethnic",
                    title = lookName,
                    occasion = "Festive & Indo-Western",
                    garmentIds = ids,
                    explanation = "Pairs your ${ethnicTop.color.lowercase()} ${ethnicTop.fabric.lowercase()} piece" +
                        (if (layer != null) " layered with ${layer.name}" else "") +
                        " for balanced cultural polish in $city.",
                    styleNotes = "Roll cuffs lightly or add a minimalist timepiece to bridge traditional and modern silhouettes.",
                    source = OutfitSource.TODAY_ENGINE.wireValue
                )
            }
        }

        // 2. Work / Tailored Edit
        val workTop = tops.firstOrNull {
            it.category == GarmentCategory.TOPS.label &&
                it.occasions.any { o -> o.equals("Office", true) || o.equals("Interview", true) }
        } ?: tops.firstOrNull { it.category == GarmentCategory.TOPS.label } ?: tops.firstOrNull()
        val workBottom = bottoms.firstOrNull()
        if (workTop != null) {
            val blazerOrLayer = layers.firstOrNull {
                it.occasions.any { o -> o.equals("Office", true) || o.equals("Everyday", true) }
            } ?: layers.firstOrNull()
            val shoe = footwear.firstOrNull()
            val acc = accessories.firstOrNull()
            val ids = listOfNotNull(workTop.id, workBottom?.id, blazerOrLayer?.id, shoe?.id, acc?.id).distinct()
            val sig = ids.sorted().joinToString("+")
            if (ids.isNotEmpty() && usedSignatures.add(sig)) {
                results += SavedOutfit(
                    id = "today_tailored",
                    title = "Tailored Mandarin Edit",
                    occasion = targetOccasions.firstOrNull() ?: "Work",
                    garmentIds = ids,
                    explanation = "Breathable ${workTop.fabric} keeps comfort high while ${workBottom?.name ?: "clean tailoring"} anchors sharp proportions.",
                    styleNotes = "Prioritizes clean, un-laundered items with balanced wear rotation.",
                    source = OutfitSource.TODAY_ENGINE.wireValue
                )
            }
        }

        // 3. Sets or Relaxed Weekend Alternative
        val altSet = sets.firstOrNull()
        if (altSet != null) {
            val shoe = footwear.firstOrNull()
            val acc = accessories.firstOrNull()
            val ids = listOfNotNull(altSet.id, shoe?.id, acc?.id).distinct()
            val sig = ids.sorted().joinToString("+")
            if (usedSignatures.add(sig)) {
                results += SavedOutfit(
                    id = "today_set",
                    title = "${altSet.color} Silk Edit",
                    occasion = altSet.occasions.firstOrNull() ?: "Occasion",
                    garmentIds = ids,
                    explanation = "A single-piece focal silhouette paired with ${shoe?.name ?: "minimal footwear"}.",
                    styleNotes = "Add contrast texture with an understated clutch or brass cuff.",
                    source = OutfitSource.TODAY_ENGINE.wireValue
                )
            }
        } else if (tops.size > 1 || layers.size > 1) {
            val altTop = tops.lastOrNull() ?: tops.firstOrNull()
            val altLayer = layers.lastOrNull()
            val altBottom = bottoms.lastOrNull()
            val altShoe = footwear.lastOrNull()
            val ids = listOfNotNull(altTop?.id, altLayer?.id, altBottom?.id, altShoe?.id).distinct()
            val sig = ids.sorted().joinToString("+")
            if (ids.isNotEmpty() && usedSignatures.add(sig)) {
                results += SavedOutfit(
                    id = "today_casual",
                    title = "Relaxed Indigo Edit",
                    occasion = "Everyday & Travel",
                    garmentIds = ids,
                    explanation = "Combines effortless drape with breathable fabrics suited for transit and casual meetings.",
                    styleNotes = "Swap footwear between loafers and sneakers depending on walking distance.",
                    source = OutfitSource.TODAY_ENGINE.wireValue
                )
            }
        }

        return results
    }

    fun swapPieceInOutfit(
        outfit: SavedOutfit,
        pieceToReplace: Garment,
        wardrobe: List<Garment>
    ): SavedOutfit? {
        val clean = wardrobe.filter { !it.archived && !it.inLaundry && it.id !in outfit.garmentIds }
        if (clean.isEmpty()) return null

        val targetCat = pieceToReplace.category
        val replacement = clean.firstOrNull { it.category == targetCat }
            ?: if (targetCat == GarmentCategory.TOPS.label || targetCat == GarmentCategory.ETHNIC.label) {
                clean.firstOrNull {
                    it.category == GarmentCategory.TOPS.label || it.category == GarmentCategory.ETHNIC.label
                }
            } else {
                null
            }
            ?: return null

        val nextIds = outfit.garmentIds.map { id ->
            if (id == pieceToReplace.id) replacement.id else id
        }.distinct()

        return outfit.copy(
            garmentIds = nextIds,
            explanation = "Refreshed with ${replacement.color.lowercase()} ${replacement.name} (${replacement.fabric.lowercase()}) in place of ${pieceToReplace.name}."
        )
    }

    fun outfitsForGarment(
        targetGarment: Garment,
        allGarments: List<Garment>
    ): List<SavedOutfit> {
        val cleanOthers = allGarments.filter { !it.archived && !it.inLaundry && it.id != targetGarment.id }
        if (cleanOthers.isEmpty()) return emptyList()

        val tops = cleanOthers.filter { it.category == GarmentCategory.TOPS.label || it.category == GarmentCategory.ETHNIC.label }
        val bottoms = cleanOthers.filter { it.category == GarmentCategory.BOTTOMS.label }
        val layers = cleanOthers.filter { it.category == GarmentCategory.OUTERWEAR.label }
        val shoes = cleanOthers.filter { it.category == GarmentCategory.FOOTWEAR.label }
        val accessories = cleanOthers.filter { it.category == GarmentCategory.ACCESSORIES.label }

        val looks = mutableListOf<SavedOutfit>()
        val targetIsSet = targetGarment.category == GarmentCategory.SETS.label
        val targetIsTop = targetGarment.category == GarmentCategory.TOPS.label || targetGarment.category == GarmentCategory.ETHNIC.label
        val targetIsBottom = targetGarment.category == GarmentCategory.BOTTOMS.label
        val targetIsLayer = targetGarment.category == GarmentCategory.OUTERWEAR.label

        when {
            targetIsSet -> {
                val l = layers.firstOrNull()
                val s = shoes.firstOrNull()
                val a = accessories.firstOrNull()
                if (l != null || s != null || a != null) {
                    looks += SavedOutfit(
                        id = "garment_set_1",
                        title = "Styled ${targetGarment.name}",
                        occasion = targetGarment.occasions.firstOrNull() ?: "Evening & Occasion",
                        garmentIds = listOfNotNull(targetGarment.id, l?.id, s?.id, a?.id).distinct(),
                        explanation = "Frames your ${targetGarment.color.lowercase()} ${targetGarment.subcategory.ifBlank { "dress" }.lowercase()} cleanly with ${l?.name ?: s?.name ?: "curated accents"}."
                    )
                }
                if (s != null || a != null) {
                    looks += SavedOutfit(
                        id = "garment_set_2",
                        title = "Minimal ${targetGarment.name} Edit",
                        occasion = "Day to Evening",
                        garmentIds = listOfNotNull(targetGarment.id, shoes.lastOrNull()?.id ?: s?.id, a?.id).distinct(),
                        explanation = "Lets the silhouette and ${targetGarment.fabric.ifBlank { "fabric" }.lowercase()} drape stand as the focal point."
                    )
                }
            }
            targetIsTop -> {
                val b = bottoms.firstOrNull()
                val s = shoes.firstOrNull()
                val l = layers.firstOrNull()
                val a = accessories.firstOrNull()
                if (l != null || b != null || s != null) {
                    looks += SavedOutfit(
                        id = "garment_look_1",
                        title = "Layered ${targetGarment.name}",
                        occasion = targetGarment.occasions.firstOrNull() ?: "Smart Casual",
                        garmentIds = listOfNotNull(targetGarment.id, l?.id, b?.id, s?.id).distinct(),
                        explanation = "Builds on your ${targetGarment.color.lowercase()} focal piece with structured third-piece layering."
                    )
                }
                if (b != null || a != null) {
                    looks += SavedOutfit(
                        id = "garment_look_2",
                        title = "Clean Minimal ${targetGarment.name}",
                        occasion = "Work & Everyday",
                        garmentIds = listOfNotNull(targetGarment.id, b?.id, shoes.lastOrNull()?.id ?: s?.id, a?.id).distinct(),
                        explanation = "Lets the ${targetGarment.fabric.lowercase()} weave breathe cleanly without extra layers."
                    )
                }
            }
            targetIsBottom -> {
                tops.take(2).forEachIndexed { idx, top ->
                    val l = if (idx == 0) layers.firstOrNull() else layers.lastOrNull()
                    val s = shoes.firstOrNull()
                    looks += SavedOutfit(
                        id = "garment_bottom_$idx",
                        title = "${top.name} Pairing",
                        occasion = top.occasions.firstOrNull() ?: "Everyday",
                        garmentIds = listOfNotNull(top.id, targetGarment.id, l?.id, s?.id).distinct(),
                        explanation = "Anchors ${top.name} with your ${targetGarment.name}."
                    )
                }
            }
            targetIsLayer -> {
                tops.take(2).forEachIndexed { idx, top ->
                    val b = bottoms.firstOrNull()
                    val s = shoes.firstOrNull()
                    looks += SavedOutfit(
                        id = "garment_layer_$idx",
                        title = "${targetGarment.name} over ${top.subcategory.ifBlank { top.name }}",
                        occasion = targetGarment.occasions.firstOrNull() ?: "Layered Edit",
                        garmentIds = listOfNotNull(top.id, targetGarment.id, b?.id, s?.id).distinct(),
                        explanation = "Uses ${targetGarment.name} to elevate ${top.name}."
                    )
                }
            }
            else -> {
                val top = tops.firstOrNull()
                val b = bottoms.firstOrNull()
                val l = layers.firstOrNull()
                if (top != null || b != null) {
                    looks += SavedOutfit(
                        id = "garment_acc_1",
                        title = "Tailored Pairing",
                        occasion = targetGarment.occasions.firstOrNull() ?: "Everyday",
                        garmentIds = listOfNotNull(top?.id, l?.id, b?.id, targetGarment.id).distinct(),
                        explanation = "Integrates ${targetGarment.name} into a balanced multi-piece look."
                    )
                }
            }
        }
        return looks.filter { it.garmentIds.size >= 2 }.distinctBy { it.garmentIds.sorted() }.take(3)
    }

    fun remixStudioSelection(
        garments: List<Garment>,
        currentIds: Set<String>,
        preferredStyle: WearStyleCategory? = null,
        seedStep: Int = 0
    ): List<Garment> {
        val clean = garments.filter { !it.archived && !it.inLaundry }
        if (clean.isEmpty()) return emptyList()

        fun pickForCategories(categories: Set<String>, optional: Boolean = false): Garment? {
            val pool = clean.filter { it.category in categories }
            if (pool.isEmpty()) return null
            val styleMatched = if (preferredStyle != null) {
                pool.filter { it.wearStyleCategory() == preferredStyle }.ifEmpty { pool }
            } else {
                pool
            }
            val unseen = styleMatched.filter { it.id !in currentIds }
            val candidates = unseen.ifEmpty { styleMatched }
            if (optional && candidates.size == 1 && candidates.first().id in currentIds && seedStep % 2 == 1) {
                return null
            }
            return candidates[seedStep.mod(candidates.size)]
        }

        val topOrSet = pickForCategories(
            setOf(GarmentCategory.TOPS.label, GarmentCategory.ETHNIC.label, GarmentCategory.SETS.label)
        )
        val layer = pickForCategories(setOf(GarmentCategory.OUTERWEAR.label), optional = true)
        val bottom = pickForCategories(setOf(GarmentCategory.BOTTOMS.label))
        val footwear = pickForCategories(setOf(GarmentCategory.FOOTWEAR.label))
        val accessory = pickForCategories(setOf(GarmentCategory.ACCESSORIES.label), optional = true)

        return listOfNotNull(topOrSet, layer, bottom, footwear, accessory).distinctBy { it.id }
    }

    fun selectRelevantWardrobeSubset(
        prompt: String,
        wardrobe: List<Garment>,
        maxItems: Int = 18,
        selectedOccasion: String? = null
    ): List<Garment> {
        val active = wardrobe.filter { !it.archived }
        if (active.size <= maxItems) return active

        val combinedQuery = listOfNotNull(prompt, selectedOccasion).joinToString(" ").lowercase()
        val keywords = combinedQuery.split(Regex("[^a-z0-9]+")).filter { it.length >= 3 }.toSet()

        return active.sortedByDescending { garment ->
            var score = 0
            if (!garment.inLaundry) score += 20
            if (garment.favorite) score += 6
            val wearStyle = garment.wearStyleCategory().label.lowercase()
            if (wearStyle in combinedQuery) score += 16
            val hay = buildString {
                append(garment.name).append(' ')
                append(garment.category).append(' ')
                append(garment.subcategory).append(' ')
                append(wearStyle).append(' ')
                append(garment.color).append(' ')
                append(garment.fabric).append(' ')
                append(garment.occasions.joinToString(" "))
            }.lowercase()
            keywords.forEach { kw -> if (kw in hay) score += 12 }
            score += garment.wearCount.toInt().coerceAtMost(8)
            score
        }.take(maxItems)
    }

    fun analyzeSmartBuy(
        product: CanonicalProduct,
        wardrobe: List<Garment>,
        profile: UserProfile?
    ): SmartBuyAnalysis {
        val active = wardrobe.filter { !it.archived }
        val compatible = active.filter { garment ->
            garment.category != product.garmentCategoryMapping.label &&
                (garment.occasions.any { occ -> product.occasions.any { it.equals(occ, ignoreCase = true) } } ||
                    isColorCompatible(garment.colorHex, product.swatchColorHex))
        }

        val topsAndEthnic = compatible.filter {
            it.category == GarmentCategory.TOPS.label || it.category == GarmentCategory.ETHNIC.label
        }
        val bottoms = compatible.filter { it.category == GarmentCategory.BOTTOMS.label }
        val unlockedCount = when (product.garmentCategoryMapping) {
            GarmentCategory.FOOTWEAR, GarmentCategory.OUTERWEAR, GarmentCategory.ACCESSORIES -> {
                if (topsAndEthnic.isNotEmpty() && bottoms.isNotEmpty()) {
                    (topsAndEthnic.size * bottoms.size).coerceAtMost(8)
                } else {
                    compatible.size.coerceAtMost(5)
                }
            }
            GarmentCategory.TOPS, GarmentCategory.ETHNIC -> {
                bottoms.size.coerceAtLeast(1).coerceAtMost(compatible.size.coerceAtLeast(1))
            }
            GarmentCategory.BOTTOMS -> topsAndEthnic.size.coerceAtMost(6)
            GarmentCategory.SETS -> compatible.count {
                it.category == GarmentCategory.FOOTWEAR.label || it.category == GarmentCategory.ACCESSORIES.label
            }.coerceAtLeast(1)
        }.coerceAtLeast(if (compatible.isNotEmpty()) 1 else 0)

        val categoryCountInWardrobe = active.count { it.category == product.garmentCategoryMapping.label }
        val fillsGapMessage = when {
            categoryCountInWardrobe == 0 ->
                "Fills an identified ${product.garmentCategoryMapping.label.lowercase()} gap in your wardrobe."
            product.occasions.any { it.equals("Wedding", true) || it.equals("Festive", true) } &&
                active.none { g -> g.occasions.any { it.equals("Festive", true) } } ->
                "Adds festive versatility missing from your current rotation."
            else -> null
        }

        val similarExisting = active.firstOrNull { g ->
            g.category == product.garmentCategoryMapping.label &&
                (g.color.equals(product.colorName, ignoreCase = true) ||
                    isVerySimilarColor(g.colorHex, product.swatchColorHex))
        }
        val duplicateWarning = similarExisting?.let {
            "Similar to \"${it.name}\" (${it.color}) you already own."
        }

        val prefReasons = buildList {
            val matchedAesthetic = profile?.aesthetics?.firstOrNull { pref ->
                product.aesthetics.any { it.equals(pref, ignoreCase = true) }
            }
            if (matchedAesthetic != null) add("Matches your $matchedAesthetic style profile")
            if (compatible.isNotEmpty()) add("Pairs with ${compatible.size} items you already own")
            if (product.isSustainable) add("Crafted with artisanal / sustainable Indian textiles")
        }

        val rawScore = (compatible.size * 12) +
            (unlockedCount * 6) +
            (if (fillsGapMessage != null) 20 else 0) +
            (if (prefReasons.isNotEmpty()) 15 else 0) -
            (if (duplicateWarning != null) 28 else 0)

        val utilityScore = rawScore.coerceIn(18, 98)

        val (verdict, verdictHeadline, verdictDetail) = when {
            duplicateWarning != null && (unlockedCount <= 2 || utilityScore < 58) -> Triple(
                SmartBuyVerdict.SKIP_DUPLICATE,
                "Skip — Equivalent Owned",
                "You already own ${similarExisting?.name ?: "a similar color & category"} with comparable styling versatility."
            )
            duplicateWarning != null || utilityScore < 60 -> Triple(
                SmartBuyVerdict.CONSIDER_WAIT,
                "Compare Carefully",
                if (duplicateWarning != null) "$duplicateWarning Only buy if upgrading fabric or fit."
                else "Moderate compatibility; track price drop before committing."
            )
            else -> Triple(
                SmartBuyVerdict.WORTH_BUYING,
                "Worth Buying",
                fillsGapMessage ?: "High-utility addition unlocking $unlockedCount clean outfits from your archive."
            )
        }

        return SmartBuyAnalysis(
            product = product,
            compatibleGarments = compatible,
            unlockedOutfitsCount = unlockedCount,
            fillsGapMessage = fillsGapMessage,
            duplicateWarning = duplicateWarning,
            preferenceMatchReasons = prefReasons,
            utilityScore = utilityScore,
            verdict = verdict,
            verdictHeadline = verdictHeadline,
            verdictDetail = verdictDetail
        )
    }

    fun calculateColorHarmonyScore(selectedGarments: List<Garment>): Int {
        if (selectedGarments.size <= 1) return 80
        val distinctColors = selectedGarments.map { it.color.lowercase() }.distinct().size
        return when {
            distinctColors <= 3 -> 94
            distinctColors == 4 -> 86
            else -> 76
        }
    }

    fun computeAnalytics(garments: List<Garment>): WardrobeAnalyticsSummary {
        val active = garments.filter { !it.archived }
        val totalValue = active.sumOf { it.priceInr }
        val totalWears = active.sumOf { it.wearCount }.coerceAtLeast(1L)
        val avgCpw = if (totalValue > 0) (totalValue.toDouble() / totalWears.toDouble()).roundToInt().toLong() else 0L
        val breakdown = active.groupingBy { it.category }.eachCount()
        return WardrobeAnalyticsSummary(
            totalGarments = garments.size,
            readyToWearCount = active.count { !it.inLaundry },
            inLaundryCount = active.count { it.inLaundry },
            archivedCount = garments.count { it.archived },
            totalWardrobeValueInr = totalValue,
            averageCostPerWearInr = avgCpw,
            categoryBreakdown = breakdown,
            mostWornGarment = active.maxByOrNull { it.wearCount },
            unwornGemsCount = active.count { it.wearCount == 0L },
            pricedGarmentsCount = active.count { it.priceInr > 0L }
        )
    }

    fun estimateOutfitMarketplaceCost(
        selectedGarments: List<Garment>,
        catalog: List<CanonicalProduct> = CatalogData.products
    ): StudioOutfitCostEstimate {
        if (selectedGarments.isEmpty()) {
            return StudioOutfitCostEstimate(
                totalEstimatedInr = 0L,
                marketplaceMatchedCount = 0,
                pieceEstimates = emptyList(),
                tierLabel = "Empty Board"
            )
        }

        val pricedCatalog = catalog.mapNotNull { product ->
            val lowestInr = product.variants
                .mapNotNull { it.lowestPriceOffer?.totalPayableInr }
                .minOrNull()
            if (lowestInr != null && lowestInr > 0L) product to lowestInr else null
        }

        val estimates = selectedGarments.map { garment ->
            val garmentTokens = tokenizeCostKeywords(
                "${garment.name} ${garment.subcategory} ${garment.fabric} ${garment.brand}"
            )
            val candidates = pricedCatalog
                .filter { (product, _) ->
                    product.garmentCategoryMapping.label.equals(garment.category, ignoreCase = true)
                }
                .map { (product, lowestInr) ->
                    val productTokens = tokenizeCostKeywords(
                        "${product.name} ${product.material} ${product.brand}"
                    )
                    val brandMatch = garment.brand.isNotBlank() && (
                        product.brand.contains(garment.brand, ignoreCase = true) ||
                            garment.brand.contains(product.brand, ignoreCase = true)
                        )
                    val wordOverlap = garmentTokens.intersect(productTokens).size
                    val colorMatch = product.colorName.contains(garment.color, ignoreCase = true) ||
                        garment.color.contains(product.colorName, ignoreCase = true) ||
                        isVerySimilarColor(garment.colorHex, product.swatchColorHex)
                    val score = 50 +
                        (if (brandMatch) 40 else 0) +
                        (wordOverlap * 25) +
                        (if (colorMatch) 10 else 0)
                    Triple(product, lowestInr, score)
                }
                .sortedByDescending { it.third }

            val bestDirect = candidates.firstOrNull { it.third >= 70 }
            when {
                bestDirect != null -> {
                    StudioPieceCostEstimate(
                        garment = garment,
                        estimatedInr = bestDirect.second,
                        matchedProduct = bestDirect.first,
                        source = CostEstimateSource.MARKETPLACE_MATCH,
                        matchLabel = "${bestDirect.first.brand} · ${bestDirect.first.name}"
                    )
                }
                candidates.isNotEmpty() -> {
                    val prices = candidates.map { it.second }.sorted()
                    val medianInr = prices[prices.size / 2]
                    val closestProduct = candidates.minByOrNull { (_, price, _) ->
                        kotlin.math.abs(price - medianInr)
                    }?.first
                    StudioPieceCostEstimate(
                        garment = garment,
                        estimatedInr = medianInr,
                        matchedProduct = closestProduct,
                        source = CostEstimateSource.CATEGORY_BENCHMARK,
                        matchLabel = "Marketplace ${garment.category} benchmark"
                    )
                }
                garment.priceInr > 0L -> {
                    StudioPieceCostEstimate(
                        garment = garment,
                        estimatedInr = garment.priceInr,
                        matchedProduct = null,
                        source = CostEstimateSource.WARDROBE_VALUATION,
                        matchLabel = "Logged piece value"
                    )
                }
                else -> {
                    StudioPieceCostEstimate(
                        garment = garment,
                        estimatedInr = defaultCategoryBenchmarkInr(garment.category),
                        matchedProduct = null,
                        source = CostEstimateSource.CATEGORY_BENCHMARK,
                        matchLabel = "Estimated ${garment.category} average"
                    )
                }
            }
        }

        val total = estimates.sumOf { it.estimatedInr }
        val marketplaceMatchedCount = estimates.count {
            it.source == CostEstimateSource.MARKETPLACE_MATCH
        }
        val tier = when {
            total < 12_000L -> "Accessible Edit"
            total <= 25_000L -> "Signature Capsule"
            else -> "Occasion & Bespoke"
        }

        return StudioOutfitCostEstimate(
            totalEstimatedInr = total,
            marketplaceMatchedCount = marketplaceMatchedCount,
            pieceEstimates = estimates,
            tierLabel = tier
        )
    }

    private fun tokenizeCostKeywords(raw: String): Set<String> =
        raw.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 4 && it !in setOf("with", "craft", "wear", "tailored") }
            .toSet()

    private fun defaultCategoryBenchmarkInr(category: String): Long = when (category) {
        GarmentCategory.TOPS.label -> 3400L
        GarmentCategory.BOTTOMS.label -> 4500L
        GarmentCategory.ETHNIC.label -> 6500L
        GarmentCategory.OUTERWEAR.label -> 10800L
        GarmentCategory.FOOTWEAR.label -> 5500L
        GarmentCategory.SETS.label -> 15000L
        GarmentCategory.ACCESSORIES.label -> 7500L
        else -> 4000L
    }

    private fun isColorCompatible(hexA: Long, hexB: Long): Boolean {
        return isNeutralHex(hexA) || isNeutralHex(hexB) || !isVerySimilarColor(hexA, hexB)
    }

    private fun isNeutralHex(hex: Long): Boolean {
        val r = ((hex shr 16) and 0xFF).toInt()
        val g = ((hex shr 8) and 0xFF).toInt()
        val b = (hex and 0xFF).toInt()
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        return (max - min) < 42 || max < 65 || min > 210
    }

    private fun isVerySimilarColor(hexA: Long, hexB: Long): Boolean {
        val dr = ((hexA shr 16) and 0xFF) - ((hexB shr 16) and 0xFF)
        val dg = ((hexA shr 8) and 0xFF) - ((hexB shr 8) and 0xFF)
        val db = (hexA and 0xFF) - (hexB and 0xFF)
        return (dr * dr + dg * dg + db * db) < 1600
    }
}

