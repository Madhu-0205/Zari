package com.example.domain

import com.example.data.model.CanonicalProduct
import com.example.data.model.CatalogData
import com.example.data.model.FestiveCalendarEvent
import com.example.data.model.FestiveEventCategory
import com.example.data.model.FestiveWardrobeSuggestion
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.InspiredOutfitPiece
import com.example.data.model.InspiredTraditionOutfit
import com.example.data.model.OutfitSource
import com.example.data.model.SavedOutfit
import com.example.data.model.SmartBuyAnalysis
import com.example.data.model.SmartBuyVerdict
import com.example.data.model.UserProfile
import com.example.data.model.WearStyleCategory
import kotlin.math.roundToInt

data class CategoryWearFestiveMetric(
    val category: String,
    val shortLabel: String,
    val itemCount: Int,
    val totalWears: Long,
    val averageWears: Float,
    val wearFrequencyIndex: Int,
    val festiveSuitabilityScore: Int,
    val festiveReadyCount: Int,
    val festiveWears: Long,
    val everydayWears: Long,
    val unwornCount: Int,
    val wearTierLabel: String,
    val festiveTierLabel: String,
    val highlightPieceName: String?
)

data class WardrobeAnalyticsSummary(
    val totalGarments: Int,
    val readyToWearCount: Int,
    val inLaundryCount: Int,
    val archivedCount: Int,
    val totalWardrobeValueInr: Long,
    val averageCostPerWearInr: Long,
    val categoryBreakdown: Map<String, Int>,
    val categoryWearFestiveMetrics: List<CategoryWearFestiveMetric> = emptyList(),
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

enum class GapPriority { ESSENTIAL, RECOMMENDED }

data class WardrobeGapItem(
    val category: GarmentCategory,
    val title: String,
    val reason: String,
    val suggestedExamples: String,
    val priority: GapPriority,
    val laundryBlockedOnly: Boolean = false,
    val suggestedProductId: String? = null
)

data class WardrobeGapReport(
    val readyCount: Int,
    val laundryBlockedCount: Int,
    val coveredCategories: List<GarmentCategory>,
    val missingItems: List<WardrobeGapItem>,
    val coveragePercent: Int,
    val headline: String
)

data class InspiredOutfitWardrobeMatch(
    val outfit: InspiredTraditionOutfit,
    val matchedGarmentsByRole: Map<String, Garment>,
    val missingPieces: List<InspiredOutfitPiece>,
    val matchPercent: Int
)

enum class AccessorySlotType(
    val label: String,
    val eyebrow: String,
    val targetCategory: GarmentCategory
) {
    JHUMKAS("Jhumkas", "EAR STATEMENT", GarmentCategory.ACCESSORIES),
    POTLI("Potli Bag", "HANDHELD CRAFT", GarmentCategory.ACCESSORIES),
    MOJRIS("Mojris", "ARTISAN FOOTWEAR", GarmentCategory.FOOTWEAR)
}

data class AccessoryMatchRecommendation(
    val slotType: AccessorySlotType,
    val recommendedTitle: String,
    val finishBadge: String,
    val craftReason: String,
    val compatibilityScore: Int,
    val ownedGarment: Garment?,
    val catalogProduct: CanonicalProduct
)

data class OutfitAccessoryPairingPlan(
    val outfitId: String,
    val outfitTitle: String,
    val occasion: String,
    val wearStyleLabel: String,
    val baseGarments: List<Garment>,
    val jhumkaMatch: AccessoryMatchRecommendation,
    val potliMatch: AccessoryMatchRecommendation,
    val mojriMatch: AccessoryMatchRecommendation,
    val harmonyScore: Int
) {
    val allRecommendations: List<AccessoryMatchRecommendation>
        get() = listOf(jhumkaMatch, potliMatch, mojriMatch)
}

data class PieceProvenanceDetail(
    val garment: Garment,
    val estimatedCostInr: Long,
    val costSource: CostEstimateSource,
    val costSourceBadge: String,
    val craftOrigin: String,
    val materialCraftLabel: String,
    val makerLabel: String,
    val isArtisanCraft: Boolean,
    val isDirectToConsumer: Boolean,
    val ecoScore: Int,
    val ecoBadgeText: String,
    val matchedProduct: CanonicalProduct?
)

data class OutfitProvenanceAndCostSummary(
    val costEstimate: StudioOutfitCostEstimate,
    val pieceDetails: List<PieceProvenanceDetail>,
    val ownedValueInr: Long,
    val projectedCostPerWear10xInr: Long,
    val artisanPieceCount: Int,
    val directToConsumerCount: Int,
    val artisanSharePercent: Int,
    val averageEcoScore: Int,
    val craftRegions: List<String>,
    val heritageMaterials: List<String>,
    val provenanceHeadline: String,
    val provenanceNarrative: String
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
            (profile?.occasions?.ifEmpty { listOf("Festive", "Wedding", "Work", "Everyday") }
                ?: listOf("Festive", "Wedding", "Work", "Everyday"))

        val results = mutableListOf<SavedOutfit>()
        val usedSignatures = mutableSetOf<String>()

        // 1. Indian Ethnic & Indo-Western Layered Edit (First Priority)
        val ethnicTop = available.firstOrNull { it.category == GarmentCategory.ETHNIC.label }
        if (ethnicTop != null) {
            val layer = layers.firstOrNull {
                it.occasions.any { o -> o.equals("Wedding", true) || o.equals("Festive", true) }
            } ?: layers.firstOrNull()
            val bottom = bottoms.firstOrNull()
            val shoe = footwear.firstOrNull()
            val acc = accessories.firstOrNull()
            val ids = listOfNotNull(ethnicTop.id, layer?.id, bottom?.id, shoe?.id, acc?.id).distinct()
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
                    styleNotes = "Indian heritage lead silhouette; add a dupatta, stole, or minimal timepiece to finish.",
                    source = OutfitSource.TODAY_ENGINE.wireValue
                )
            }
        }

        // 2. Indian Dresses, Sarees, Lehengas & Sets (Second Priority)
        val altSet = sets.firstOrNull { it.wearStyleCategory() != WearStyleCategory.WESTERN } ?: sets.firstOrNull()
        if (altSet != null) {
            val layer = layers.firstOrNull()
            val shoe = footwear.firstOrNull()
            val acc = accessories.firstOrNull()
            val ids = listOfNotNull(altSet.id, layer?.id, shoe?.id, acc?.id).distinct()
            val sig = ids.sorted().joinToString("+")
            if (usedSignatures.add(sig)) {
                results += SavedOutfit(
                    id = "today_set",
                    title = "${altSet.color} Silk Edit",
                    occasion = altSet.occasions.firstOrNull() ?: "Festive & Occasion",
                    garmentIds = ids,
                    explanation = "A single-piece focal silhouette paired with ${shoe?.name ?: "minimal footwear"}.",
                    styleNotes = "Add contrast texture with an understated clutch, jhumkas, or brass cuff.",
                    source = OutfitSource.TODAY_ENGINE.wireValue
                )
            }
        }

        // 3. Work / Tailored Indo-Western & Contemporary Edit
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
                    occasion = targetOccasions.firstOrNull { !it.equals("Festive", true) } ?: "Work",
                    garmentIds = ids,
                    explanation = "Breathable ${workTop.fabric} keeps comfort high while ${workBottom?.name ?: "clean tailoring"} anchors sharp proportions.",
                    styleNotes = "Prioritizes clean, un-laundered items with balanced wear rotation.",
                    source = OutfitSource.TODAY_ENGINE.wireValue
                )
            }
        }

        // 4. Relaxed Weekend / Alternative
        if (sets.isEmpty() && (tops.size > 1 || layers.size > 1)) {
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
                "You already own ${similarExisting?.let { it.name } ?: "a similar color & category"} with comparable styling versatility."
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

    private val festiveOccasionTokens = setOf(
        "festive", "wedding", "sangeet", "mehendi", "haldi", "puja",
        "diwali", "navratri", "eid", "baraat", "reception", "pheras", "ethnic"
    )
    private val celebrationAdjacentTokens = setOf(
        "formal", "dinner", "evening", "indo-western", "indowestern", "party", "celebration"
    )
    private val festiveCraftKeywords = listOf(
        "silk", "chanderi", "banarasi", "zari", "tussar", "kanjeevaram",
        "brocade", "velvet", "organza", "embroidered", "zardozi", "gotapatti",
        "bandhgala", "lehenga", "saree", "sari", "kurta", "kurti",
        "sherwani", "mojari", "jutti", "potli", "jhumka", "dupatta", "patola"
    )

    fun garmentFestiveSuitabilityScore(garment: Garment): Int {
        val occasionsLower = garment.occasions.map { it.trim().lowercase() }
        val occasionScore = when {
            occasionsLower.any { tok -> festiveOccasionTokens.any { tok.contains(it) } } -> 55
            occasionsLower.any { tok -> celebrationAdjacentTokens.any { tok.contains(it) } } -> 25
            else -> 5
        }
        val styleScore = when (WearStyleCategory.classify(garment)) {
            WearStyleCategory.ETHNIC -> 30
            WearStyleCategory.FUSION -> 20
            WearStyleCategory.WESTERN -> 5
        }
        val craftSearch = listOf(
            garment.name,
            garment.subcategory,
            garment.fabric,
            garment.pattern
        ).joinToString(" ").lowercase()
        val craftScore = if (festiveCraftKeywords.any { craftSearch.contains(it) }) 15 else 0
        return (occasionScore + styleScore + craftScore).coerceIn(0, 100)
    }

    private fun shortCategoryLabel(category: String): String = when {
        category.equals(GarmentCategory.ETHNIC.label, ignoreCase = true) -> "Ethnic"
        category.equals(GarmentCategory.SETS.label, ignoreCase = true) -> "Sets"
        category.equals(GarmentCategory.TOPS.label, ignoreCase = true) -> "Tops"
        category.equals(GarmentCategory.BOTTOMS.label, ignoreCase = true) -> "Bottoms"
        category.equals(GarmentCategory.OUTERWEAR.label, ignoreCase = true) -> "Layers"
        category.equals(GarmentCategory.FOOTWEAR.label, ignoreCase = true) -> "Footwear"
        category.equals(GarmentCategory.ACCESSORIES.label, ignoreCase = true) -> "Acc."
        else -> category.take(8)
    }

    fun computeCategoryWearFestiveMetrics(garments: List<Garment>): List<CategoryWearFestiveMetric> {
        val active = garments.filter { !it.archived }
        if (active.isEmpty()) return emptyList()

        val canonicalOrder = GarmentCategory.entries.mapIndexed { idx, cat -> cat.label.lowercase() to idx }.toMap()
        val grouped = active.groupBy { it.category.ifBlank { GarmentCategory.TOPS.label } }

        val rawStats = grouped.entries.map { (catName, items) ->
            val totalWears = items.sumOf { it.wearCount.coerceAtLeast(0L) }
            val avgWears = totalWears.toFloat() / items.size.toFloat()
            val scored = items.map { it to garmentFestiveSuitabilityScore(it) }
            val avgFestive = scored.map { it.second }.average().roundToInt().coerceIn(0, 100)
            val festiveReadyItems = scored.filter { it.second >= 55 }.map { it.first }
            val festiveWears = festiveReadyItems.sumOf { it.wearCount.coerceAtLeast(0L) }
            val everydayWears = (totalWears - festiveWears).coerceAtLeast(0L)
            val unwornCount = items.count { it.wearCount == 0L }
            val topPiece = items.maxWithOrNull(
                compareBy<Garment> { it.wearCount }.thenBy { garmentFestiveSuitabilityScore(it) }
            )
            Triple(catName, items, Triple(totalWears, avgWears, Triple(avgFestive, festiveReadyItems.size, Pair(festiveWears, everydayWears)) to Pair(unwornCount, topPiece?.name)))
        }

        val maxAvgWears = rawStats.maxOfOrNull { it.third.second }?.coerceAtLeast(1f) ?: 1f

        return rawStats.map { (catName, items, stats) ->
            val totalWears = stats.first
            val avgWears = stats.second
            val festiveTriple = stats.third.first
            val avgFestive = festiveTriple.first
            val festiveReadyCount = festiveTriple.second
            val (festiveWears, everydayWears) = festiveTriple.third
            val (unwornCount, topPieceName) = stats.third.second

            val wearIndex = if (totalWears == 0L) {
                0
            } else {
                ((avgWears / maxAvgWears) * 100f).roundToInt().coerceIn(8, 100)
            }
            val wearTier = when {
                totalWears == 0L -> "Unworn"
                wearIndex >= 70 -> "High Rotation"
                wearIndex >= 35 -> "Steady Wear"
                else -> "Light Rotation"
            }
            val festiveTier = when {
                avgFestive >= 70 -> "Celebration Ready"
                avgFestive >= 45 -> "Festive Blend"
                else -> "Everyday Core"
            }
            CategoryWearFestiveMetric(
                category = catName,
                shortLabel = shortCategoryLabel(catName),
                itemCount = items.size,
                totalWears = totalWears,
                averageWears = avgWears,
                wearFrequencyIndex = wearIndex,
                festiveSuitabilityScore = avgFestive,
                festiveReadyCount = festiveReadyCount,
                festiveWears = festiveWears,
                everydayWears = everydayWears,
                unwornCount = unwornCount,
                wearTierLabel = wearTier,
                festiveTierLabel = festiveTier,
                highlightPieceName = topPieceName
            )
        }.sortedWith(
            compareBy<CategoryWearFestiveMetric> { canonicalOrder[it.category.lowercase()] ?: Int.MAX_VALUE }
                .thenByDescending { it.totalWears }
        )
    }

    fun computeAnalytics(garments: List<Garment>): WardrobeAnalyticsSummary {
        val active = garments.filter { !it.archived }
        val totalValue = active.sumOf { it.priceInr }
        val totalWears = active.sumOf { it.wearCount }.coerceAtLeast(1L)
        val avgCpw = if (totalValue > 0) (totalValue.toDouble() / totalWears.toDouble()).roundToInt().toLong() else 0L
        val breakdown = active.groupingBy { it.category }.eachCount()
        val wearFestiveMetrics = computeCategoryWearFestiveMetrics(garments)
        return WardrobeAnalyticsSummary(
            totalGarments = garments.size,
            readyToWearCount = active.count { !it.inLaundry },
            inLaundryCount = active.count { it.inLaundry },
            archivedCount = garments.count { it.archived },
            totalWardrobeValueInr = totalValue,
            averageCostPerWearInr = avgCpw,
            categoryBreakdown = breakdown,
            categoryWearFestiveMetrics = wearFestiveMetrics,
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

    /**
     * Evaluates organized wardrobe completeness with Indian-first priority so Zari AI
     * and the Wardrobe shelf can surface what is clean and ready vs. what is missing.
     */
    fun computeWardrobeGaps(wardrobe: List<Garment>): WardrobeGapReport {
        val active = wardrobe.filter { !it.archived }
        val clean = active.filter { !it.inLaundry }
        val laundry = active.filter { it.inLaundry }

        val cleanByCat = GarmentCategory.entries.associateWith { cat ->
            clean.filter { it.category.equals(cat.label, ignoreCase = true) }
        }
        val laundryByCat = GarmentCategory.entries.associateWith { cat ->
            laundry.filter { it.category.equals(cat.label, ignoreCase = true) }
        }

        val covered = GarmentCategory.entries.filter { cleanByCat[it].orEmpty().isNotEmpty() }
        val missing = mutableListOf<WardrobeGapItem>()

        fun addIfMissing(
            category: GarmentCategory,
            title: String,
            reason: String,
            examples: String,
            priority: GapPriority,
            productId: String?
        ) {
            if (cleanByCat[category].orEmpty().isEmpty()) {
                val onlyInLaundry = laundryByCat[category].orEmpty().isNotEmpty()
                val laundryNote = if (onlyInLaundry) {
                    " (You have pieces here in laundry — wash/mark clean or add a backup.)"
                } else {
                    ""
                }
                missing += WardrobeGapItem(
                    category = category,
                    title = title,
                    reason = reason + laundryNote,
                    suggestedExamples = examples,
                    priority = priority,
                    laundryBlockedOnly = onlyInLaundry,
                    suggestedProductId = productId
                )
            }
        }

        val hasEthnicOrSet = cleanByCat[GarmentCategory.ETHNIC].orEmpty().isNotEmpty() ||
            cleanByCat[GarmentCategory.SETS].orEmpty().isNotEmpty()

        addIfMissing(
            category = GarmentCategory.ETHNIC,
            title = "Indian Ethnic Anchor",
            reason = "No clean Kurta, Sherwani, or Heritage top ready for Puja, festive, or Indo-Western looks.",
            examples = "Chanderi Kurta, Handloom Kurti, Silk Kurta",
            priority = if (!hasEthnicOrSet) GapPriority.ESSENTIAL else GapPriority.RECOMMENDED,
            productId = "prod_chanderi_kurta"
        )
        addIfMissing(
            category = GarmentCategory.SETS,
            title = "Dresses, Sarees & Lehengas",
            reason = "Missing one-piece dresses, draped sarees, or festive co-ord sets for effortless celebration looks.",
            examples = "Banarasi / Kanjeevaram Saree, Anarkali, Lehenga, Midi Dress",
            priority = if (!hasEthnicOrSet) GapPriority.ESSENTIAL else GapPriority.RECOMMENDED,
            productId = "prod_bridal_saree"
        )
        addIfMissing(
            category = GarmentCategory.TOPS,
            title = "Tops & Everyday Shirts",
            reason = "Missing clean everyday shirts, kurtis, or blouses to rotate under layers and trousers.",
            examples = "Mandarin Collar Shirt, Poplin Shirt, Blouse",
            priority = GapPriority.RECOMMENDED,
            productId = "prod_mandarin_shirt"
        )
        addIfMissing(
            category = GarmentCategory.BOTTOMS,
            title = "Bottoms & Drapes",
            reason = "Missing Churidars, Palazzos, Salwars, or tailored trousers to anchor tops and kurtas.",
            examples = "Churidar, Palazzo, Patiala Salwar, Tailored Trousers",
            priority = GapPriority.ESSENTIAL,
            productId = null
        )
        addIfMissing(
            category = GarmentCategory.OUTERWEAR,
            title = "Bandhgala, Dupatta & Layers",
            reason = "Missing structured third-piece layers such as Bandhgalas, Nehru jackets, or Dupattas.",
            examples = "Raw Silk Bandhgala, Phulkari Dupatta, Khadi Overshirt",
            priority = GapPriority.RECOMMENDED,
            productId = "prod_bandhgala_ivory"
        )
        addIfMissing(
            category = GarmentCategory.FOOTWEAR,
            title = "Indian & Everyday Footwear",
            reason = "Missing clean Juttis, Kolhapuris, Loafers, or Sneakers to finish outfits.",
            examples = "Zari Jutti, Kolhapuri, Penny Loafers, Court Sneakers",
            priority = GapPriority.ESSENTIAL,
            productId = "prod_zari_jutti"
        )
        addIfMissing(
            category = GarmentCategory.ACCESSORIES,
            title = "Accessories & Jewelry",
            reason = "Missing Accessories such as Jhumkas, Watches, Stoles, or Clutches to complete the silhouette.",
            examples = "Jhumkas, Silk Potli, Dress Watch, Crossbody Bag",
            priority = GapPriority.RECOMMENDED,
            productId = "prod_chronograph_steel"
        )

        val totalPillars = GarmentCategory.entries.size.coerceAtLeast(1)
        val coveragePercent = ((covered.size * 100.0) / totalPillars).roundToInt().coerceIn(0, 100)
        val headline = when {
            clean.isEmpty() -> "Add your dresses, tops, bottoms, footwear & accessories to unlock outfits."
            missing.isEmpty() -> "Complete Indian & contemporary archive — all 7 categories ready."
            else -> "${covered.size}/$totalPillars categories ready · Missing: ${missing.take(3).joinToString(", ") { it.category.label }}"
        }

        return WardrobeGapReport(
            readyCount = clean.size,
            laundryBlockedCount = laundry.size,
            coveredCategories = covered,
            missingItems = missing,
            coveragePercent = coveragePercent,
            headline = headline
        )
    }

    /**
     * Matches a curated Tradition / Community outfit against the user's clean wardrobe
     * to compute exact piece coverage and identify missing categories before copying.
     */
    fun matchInspiredOutfitToWardrobe(
        outfit: InspiredTraditionOutfit,
        wardrobe: List<Garment>
    ): InspiredOutfitWardrobeMatch {
        val clean = wardrobe.filter { !it.archived && !it.inLaundry }
        val usedIds = mutableSetOf<String>()
        val matched = linkedMapOf<String, Garment>()
        val missing = mutableListOf<InspiredOutfitPiece>()

        outfit.pieces.forEach { piece ->
            val pieceTokens = tokenizeCostKeywords(
                "${piece.itemName} ${piece.roleLabel} ${outfit.occasion} ${outfit.traditionTag}"
            )
            val candidates = clean
                .filter { g -> g.category.equals(piece.category.label, ignoreCase = true) }
                .sortedByDescending { g ->
                    var score = if (g.id !in usedIds) 30 else 0
                    if (g.wearStyleCategory() == outfit.wearStyle) score += 20
                    val gTokens = tokenizeCostKeywords("${g.name} ${g.subcategory} ${g.fabric} ${g.occasions.joinToString(" ")}")
                    score += gTokens.intersect(pieceTokens).size * 12
                    if (g.favorite) score += 5
                    score
                }

            val best = candidates.firstOrNull { it.id !in usedIds } ?: candidates.firstOrNull()
            if (best != null) {
                usedIds += best.id
                matched[piece.roleLabel] = best
            } else {
                missing += piece
            }
        }

        val total = outfit.pieces.size.coerceAtLeast(1)
        val pct = ((matched.size * 100.0) / total).roundToInt().coerceIn(0, 100)
        return InspiredOutfitWardrobeMatch(
            outfit = outfit,
            matchedGarmentsByRole = matched,
            missingPieces = missing,
            matchPercent = pct
        )
    }

    /**
     * Recommends coordinated Jhumkas, Potli bags, and Mojris tailored to an outfit's
     * textile warmth, palette, occasion, and wear style—pairing owned clean pieces first
     * alongside artisan Zari catalog recommendations.
     */
    fun recommendAccessoriesForOutfit(
        outfitId: String,
        outfitTitle: String,
        occasion: String,
        baseGarments: List<Garment>,
        wardrobe: List<Garment>,
        catalog: List<CanonicalProduct> = CatalogData.products
    ): OutfitAccessoryPairingPlan {
        val cleanWardrobe = wardrobe.filter { !it.archived && !it.inLaundry }
        val nonAccessoryPieces = baseGarments.filter {
            it.category != GarmentCategory.ACCESSORIES.label && it.category != GarmentCategory.FOOTWEAR.label
        }.ifEmpty { baseGarments }

        val wearStyle = nonAccessoryPieces.firstOrNull {
            it.wearStyleCategory() == WearStyleCategory.ETHNIC
        }?.wearStyleCategory()
            ?: nonAccessoryPieces.firstOrNull { it.wearStyleCategory() == WearStyleCategory.FUSION }?.wearStyleCategory()
            ?: WearStyleCategory.WESTERN

        val combinedText = (nonAccessoryPieces.joinToString(" ") {
            "${it.name} ${it.color} ${it.fabric} ${it.subcategory}"
        } + " $outfitTitle $occasion").lowercase()

        val isCoolIndigoPalette = ("indigo" in combinedText || "navy" in combinedText || "cobalt" in combinedText ||
            "charcoal" in combinedText || "denim" in combinedText) &&
            "crimson" !in combinedText && "vermilion" !in combinedText && "gold" !in combinedText
        val isFestiveOrBridal = wearStyle == WearStyleCategory.ETHNIC ||
            "festive" in combinedText || "wedding" in combinedText || "puja" in combinedText ||
            "sangeet" in combinedText || "saree" in combinedText || "kurta" in combinedText ||
            "anarkali" in combinedText || "lehenga" in combinedText || "bandhgala" in combinedText

        val heroPieceName = nonAccessoryPieces.firstOrNull()?.name ?: outfitTitle
        val heroFabric = nonAccessoryPieces.firstOrNull()?.fabric?.takeIf { it.isNotBlank() } ?: "weave"
        val heroColor = nonAccessoryPieces.firstOrNull()?.color?.takeIf { it.isNotBlank() } ?: "signature"

        val ownedAccessories = cleanWardrobe.filter { it.category == GarmentCategory.ACCESSORIES.label }
        val ownedFootwear = cleanWardrobe.filter { it.category == GarmentCategory.FOOTWEAR.label }

        // 1. Jhumkas Match
        val jhumkaProd = catalog.firstOrNull { it.id == "prod_kundan_jhumka" } ?: catalog.first()
        val ownedJhumka = ownedAccessories.firstOrNull { g ->
            val t = "${g.name} ${g.subcategory}".lowercase()
            "jhumka" in t || "earring" in t || "chandbali" in t || "kundan" in t || "jewelry" in t
        }
        val (jhumkaTitle, jhumkaFinish, jhumkaScore, jhumkaReason) = when {
            isCoolIndigoPalette -> QuadValue(
                "Oxidized Silver & Pearl Temple Jhumkas",
                "Antiqued Silver · Pearl Drop",
                94,
                "Cool silver filigree echoes your $heroColor $heroFabric without overpowering the neckline for $occasion."
            )
            isFestiveOrBridal -> QuadValue(
                "22k Kundan Polki & Pearl Drop Jhumkas",
                "Kundan Gold · Polki Finish",
                97,
                "Warm antique gold and fresh pearls illuminate your $heroPieceName and anchor the festive $occasion silhouette."
            )
            else -> QuadValue(
                "Brushed Gold Mini Bell Jhumka Studs",
                "Matte Gold · Everyday Craft",
                91,
                "Architectural mini jhumka geometry adds subtle Indian craft warmth to your $heroPieceName."
            )
        }

        // 2. Potli Bag Match
        val potliProd = catalog.firstOrNull { it.id == "prod_zari_potli" }
            ?: catalog.firstOrNull { it.id == "prod_crossbody_tan" }
            ?: catalog.first()
        val ownedPotli = ownedAccessories.firstOrNull { g ->
            val t = "${g.name} ${g.subcategory}".lowercase()
            "potli" in t || "clutch" in t || "batua" in t || "bag" in t || "sling" in t
        }
        val isCrimsonLook = "crimson" in combinedText || "vermilion" in combinedText || "red" in combinedText
        val (potliTitle, potliFinish, potliScore, potliReason) = when {
            isCrimsonLook -> QuadValue(
                "Emerald Velvet & Zardozi Gold Potli",
                "Regal Contrast · Pearl Tassel",
                98,
                "Deep emerald velvet creates a jewel-box complement against rich $heroColor tones in $heroPieceName."
            )
            isFestiveOrBridal -> QuadValue(
                "Zardozi Silk Emerald & Ivory Potli",
                "Handloom Velvet · Dabka Work",
                96,
                "Hand-embroidered dabka gold work mirrors your $heroFabric sheen while holding celebration essentials comfortably."
            )
            else -> QuadValue(
                "Ivory Raw Silk & Brass Batua Potli",
                "Indo-Western Satin · Brass Clasp",
                92,
                "Clean structured silk potli bridges your tailored $heroPieceName into evening dinners and $occasion."
            )
        }

        // 3. Mojris Match
        val mojriProd = if (isCoolIndigoPalette && !isFestiveOrBridal) {
            catalog.firstOrNull { it.id == "prod_zari_jutti" }
                ?: catalog.firstOrNull { it.id == "prod_marori_mojri" }
                ?: catalog.first()
        } else {
            catalog.firstOrNull { it.id == "prod_marori_mojri" }
                ?: catalog.firstOrNull { it.id == "prod_zari_jutti" }
                ?: catalog.first()
        }
        val ownedMojri = ownedFootwear.firstOrNull { g ->
            val t = "${g.name} ${g.subcategory}".lowercase()
            "mojri" in t || "jutti" in t || "kolhapuri" in t || "mojari" in t
        } ?: ownedFootwear.firstOrNull { it.wearStyleCategory() != WearStyleCategory.WESTERN }

        val (mojriTitle, mojriFinish, mojriScore, mojriReason) = when {
            isFestiveOrBridal -> QuadValue(
                "Jodhpur Marori Gold Curved-Toe Mojris",
                "Burnished Cognac · Marori Zari",
                97,
                "Hand-stitched cognac leather and curved marori gold trim elongate the stance beneath your $heroPieceName."
            )
            wearStyle == WearStyleCategory.FUSION -> QuadValue(
                "Antique Gold & Ivory Embroidered Mojris",
                "Soft Suede · Cushioned Sole",
                94,
                "Grounded Indian craftsmanship balances contemporary proportions in $heroPieceName for long events."
            )
            else -> QuadValue(
                "Minimalist Burnished Leather Mojri Slip-Ons",
                "Artisan Leather · Subtle Zari",
                90,
                "Sleek sculpted mojris add tactile Indian heritage polish to clean modern tailoring."
            )
        }

        val overall = ((jhumkaScore + potliScore + mojriScore) / 3.0).roundToInt()
        return OutfitAccessoryPairingPlan(
            outfitId = outfitId,
            outfitTitle = outfitTitle,
            occasion = occasion,
            wearStyleLabel = wearStyle.label,
            baseGarments = baseGarments,
            jhumkaMatch = AccessoryMatchRecommendation(
                slotType = AccessorySlotType.JHUMKAS,
                recommendedTitle = jhumkaTitle,
                finishBadge = jhumkaFinish,
                craftReason = jhumkaReason,
                compatibilityScore = jhumkaScore,
                ownedGarment = ownedJhumka,
                catalogProduct = jhumkaProd
            ),
            potliMatch = AccessoryMatchRecommendation(
                slotType = AccessorySlotType.POTLI,
                recommendedTitle = potliTitle,
                finishBadge = potliFinish,
                craftReason = potliReason,
                compatibilityScore = potliScore,
                ownedGarment = ownedPotli,
                catalogProduct = potliProd
            ),
            mojriMatch = AccessoryMatchRecommendation(
                slotType = AccessorySlotType.MOJRIS,
                recommendedTitle = mojriTitle,
                finishBadge = mojriFinish,
                craftReason = mojriReason,
                compatibilityScore = mojriScore,
                ownedGarment = ownedMojri,
                catalogProduct = mojriProd
            ),
            harmonyScore = overall
        )
    }

    /**
     * Builds Indian-first accessory pairing plans across saved outfits, today edits,
     * and hero garments so users can match Jhumkas, Potli bags, and Mojris effortlessly.
     */
    fun buildAccessoryPairingPlans(
        savedOutfits: List<SavedOutfit>,
        dailyRecommendations: List<SavedOutfit>,
        wardrobe: List<Garment>,
        catalog: List<CanonicalProduct> = CatalogData.products
    ): List<OutfitAccessoryPairingPlan> {
        val garmentById = wardrobe.associateBy { it.id }
        val cleanGarments = wardrobe.filter { !it.archived && !it.inLaundry }
        val seenIds = mutableSetOf<String>()
        val combinedOutfits = (savedOutfits + dailyRecommendations).filter { outfit ->
            outfit.garmentIds.isNotEmpty() && seenIds.add(outfit.title.lowercase())
        }

        val outfitPlans = combinedOutfits.mapNotNull { outfit ->
            val pieces = outfit.garmentIds.mapNotNull { garmentById[it] }
            if (pieces.isEmpty()) return@mapNotNull null
            recommendAccessoriesForOutfit(
                outfitId = outfit.id,
                outfitTitle = outfit.title,
                occasion = outfit.occasion.ifBlank { "Festive & Occasion" },
                baseGarments = pieces,
                wardrobe = wardrobe,
                catalog = catalog
            )
        }

        val heroGarmentPlans = if (outfitPlans.size < 3) {
            cleanGarments
                .filter {
                    it.category == GarmentCategory.ETHNIC.label ||
                        it.category == GarmentCategory.SETS.label ||
                        it.category == GarmentCategory.OUTERWEAR.label ||
                        it.category == GarmentCategory.TOPS.label
                }
                .take(4)
                .map { hero ->
                    val pairedBottom = if (hero.category != GarmentCategory.SETS.label) {
                        cleanGarments.firstOrNull { it.category == GarmentCategory.BOTTOMS.label }
                    } else null
                    val bundle = listOfNotNull(hero, pairedBottom)
                    recommendAccessoriesForOutfit(
                        outfitId = "hero_${hero.id}",
                        outfitTitle = hero.name,
                        occasion = hero.occasions.firstOrNull() ?: "Festive & Occasion",
                        baseGarments = bundle,
                        wardrobe = wardrobe,
                        catalog = catalog
                    )
                }
        } else {
            emptyList()
        }

        return (outfitPlans + heroGarmentPlans)
            .distinctBy { it.outfitId }
            .sortedByDescending { plan ->
                when (plan.wearStyleLabel) {
                    WearStyleCategory.ETHNIC.label -> 2
                    WearStyleCategory.FUSION.label -> 1
                    else -> 0
                }
            }
    }

    /**
     * Combines detailed look cost valuation (catalog offers, wardrobe values, and category benchmarks)
     * with regional artisan craft provenance, D2C atelier traceability, and SustainabilityEngine eco scores.
     */
    fun analyzeOutfitCostAndProvenance(
        garments: List<Garment>,
        catalog: List<CanonicalProduct> = CatalogData.products
    ): OutfitProvenanceAndCostSummary {
        val costEstimate = estimateOutfitMarketplaceCost(garments, catalog)
        if (garments.isEmpty()) {
            return OutfitProvenanceAndCostSummary(
                costEstimate = costEstimate,
                pieceDetails = emptyList(),
                ownedValueInr = 0L,
                projectedCostPerWear10xInr = 0L,
                artisanPieceCount = 0,
                directToConsumerCount = 0,
                artisanSharePercent = 0,
                averageEcoScore = 0,
                craftRegions = emptyList(),
                heritageMaterials = emptyList(),
                provenanceHeadline = "Awaiting Outfit Pieces",
                provenanceNarrative = "Select garments to unlock cost valuation and artisan weave traceability."
            )
        }

        val estimateByGarmentId = costEstimate.pieceEstimates.associateBy { it.garment.id }
        val pieceDetails = garments.map { garment ->
            val pieceEst = estimateByGarmentId[garment.id]
            val matched = pieceEst?.matchedProduct
            val ecoRating = SustainabilityEngine.evaluateGarment(garment)
            val combinedText = "${garment.name} ${garment.brand} ${garment.fabric} ${garment.subcategory}".lowercase()

            val inferredOrigin = when {
                matched != null && matched.craftOrigin.isNotBlank() -> matched.craftOrigin
                "chanderi" in combinedText -> "Chanderi Loom, MP"
                "banarasi" in combinedText || "kadwa" in combinedText || "varanasi" in combinedText -> "Varanasi Weaving Cluster"
                "kanjeevaram" in combinedText || "kanchi" in combinedText -> "Kanchipuram Silk Guild"
                "khadi" in combinedText || "kala cotton" in combinedText || "kutch" in combinedText -> "Kutch Khadi Collective"
                "patiala" in combinedText || "jutti" in combinedText -> "Patiala & Delhi Karigars"
                "jodhpur" in combinedText || "mojri" in combinedText || "marori" in combinedText -> "Jodhpur Mojari Karigars"
                "jhumka" in combinedText || "kundan" in combinedText || "jaipur" in combinedText -> "Jaipur Jewellery Craft"
                "bandhgala" in combinedText || "nehru" in combinedText -> "Jodhpur Tailoring"
                "anavila" in combinedText || "raw mango" in combinedText || "11.11" in combinedText ||
                    "needledust" in combinedText || "nappa dori" in combinedText || "fabindia" in combinedText -> "Indian Artisan Atelier"
                garment.brand.isNotBlank() -> "${garment.brand} Studio"
                else -> "Regional Studio Archive"
            }

            val isArtisan = (matched?.isSustainable == true) ||
                ecoRating.score >= 70 ||
                listOf(
                    "chanderi", "banarasi", "kanjeevaram", "khadi", "handloom", "handwoven",
                    "handspun", "tussar", "kundan", "zardozi", "marori", "jutti", "mojri", "potli"
                ).any { it in combinedText }

            val isD2c = (matched?.isDirectToConsumer == true) ||
                listOf(
                    "anavila", "11.11", "raw mango", "needledust", "nappa dori",
                    "andamen", "comet", "raghavendra", "tribe amrapali"
                ).any { it in combinedText }

            val costSource = pieceEst?.source ?: CostEstimateSource.WARDROBE_VALUATION
            val sourceBadge = when (costSource) {
                CostEstimateSource.MARKETPLACE_MATCH -> "Live Catalog Offer"
                CostEstimateSource.WARDROBE_VALUATION -> "Logged Closet Value"
                CostEstimateSource.CATEGORY_BENCHMARK -> "Category Benchmark"
            }
            val estimatedInr = pieceEst?.estimatedInr ?: garment.priceInr.takeIf { it > 0L } ?: 0L

            PieceProvenanceDetail(
                garment = garment,
                estimatedCostInr = estimatedInr,
                costSource = costSource,
                costSourceBadge = sourceBadge,
                craftOrigin = inferredOrigin,
                materialCraftLabel = garment.fabric.ifBlank { matched?.material ?: garment.category },
                makerLabel = garment.brand.ifBlank { matched?.brand ?: "Personal Archive" },
                isArtisanCraft = isArtisan,
                isDirectToConsumer = isD2c,
                ecoScore = ecoRating.score,
                ecoBadgeText = ecoRating.compactPillText,
                matchedProduct = matched
            )
        }

        val totalEstimated = costEstimate.totalEstimatedInr
        val ownedLoggedTotal = garments.sumOf { g ->
            g.priceInr.takeIf { it > 0L } ?: estimateByGarmentId[g.id]?.estimatedInr ?: 0L
        }
        val cpw10x = if (totalEstimated > 0L) (totalEstimated / 10L).coerceAtLeast(1L) else 0L
        val artisanCount = pieceDetails.count { it.isArtisanCraft }
        val d2cCount = pieceDetails.count { it.isDirectToConsumer }
        val artisanShare = ((artisanCount * 100.0) / pieceDetails.size.toDouble()).roundToInt().coerceIn(0, 100)
        val avgEco = (pieceDetails.sumOf { it.ecoScore }.toDouble() / pieceDetails.size.toDouble()).roundToInt()

        val craftRegions = pieceDetails.map { it.craftOrigin }
            .filter { it.isNotBlank() }
            .distinct()
            .take(5)
        val heritageMaterials = pieceDetails.map { it.materialCraftLabel }
            .filter { it.isNotBlank() }
            .distinct()
            .take(4)

        val headline = when {
            artisanShare >= 67 -> "Heirloom Craft & Traceable Atelier"
            artisanCount >= 1 || d2cCount >= 1 -> "Artisan Craft & Modern D2C Blend"
            else -> "Contemporary Studio Capsule"
        }

        val primaryRegionsText = craftRegions.take(2).joinToString(" & ")
        val narrative = buildString {
            append("$artisanCount of ${pieceDetails.size} pieces trace to artisan clusters")
            if (primaryRegionsText.isNotBlank()) append(" ($primaryRegionsText)")
            append(", averaging $avgEco/100 Eco Index")
            if (d2cCount > 0) append(" with $d2cCount Indian D2C studio maker${if (d2cCount > 1) "s" else ""}")
            append(".")
        }

        return OutfitProvenanceAndCostSummary(
            costEstimate = costEstimate,
            pieceDetails = pieceDetails,
            ownedValueInr = ownedLoggedTotal,
            projectedCostPerWear10xInr = cpw10x,
            artisanPieceCount = artisanCount,
            directToConsumerCount = d2cCount,
            artisanSharePercent = artisanShare,
            averageEcoScore = avgEco,
            craftRegions = craftRegions,
            heritageMaterials = heritageMaterials,
            provenanceHeadline = headline,
            provenanceNarrative = narrative
        )
    }

    /**
     * Curates a celebration-ready wardrobe suggestion for an upcoming Indian wedding function
     * or cultural festival, highlighting clean closet matches, laundry blockers, and artisan pieces
     * from Zari catalog to complete the silhouette.
     */
    private data class IndexedFestiveGarment(
        val garment: Garment,
        val wearStyle: WearStyleCategory,
        val searchHaystack: String
    )

    fun suggestWardrobeForFestiveEvent(
        event: FestiveCalendarEvent,
        wardrobe: List<Garment>,
        catalog: List<CanonicalProduct> = CatalogData.products
    ): FestiveWardrobeSuggestion {
        val groupedByCategory = buildFestiveGarmentIndex(wardrobe)
        val catalogById = catalog.associateBy { it.id }
        return suggestWardrobeForFestiveEventIndexed(
            event = event,
            groupedByCategory = groupedByCategory,
            catalog = catalog,
            catalogById = catalogById
        )
    }

    fun buildFestiveSuggestions(
        events: List<FestiveCalendarEvent>,
        wardrobe: List<Garment>,
        catalog: List<CanonicalProduct> = CatalogData.products
    ): List<FestiveWardrobeSuggestion> {
        if (events.isEmpty()) return emptyList()
        val groupedByCategory = buildFestiveGarmentIndex(wardrobe)
        val catalogById = catalog.associateBy { it.id }
        return events.map { event ->
            suggestWardrobeForFestiveEventIndexed(
                event = event,
                groupedByCategory = groupedByCategory,
                catalog = catalog,
                catalogById = catalogById
            )
        }
    }

    private fun buildFestiveGarmentIndex(wardrobe: List<Garment>): Map<String, List<IndexedFestiveGarment>> {
        return wardrobe
            .asSequence()
            .filter { !it.archived }
            .map { garment ->
                val haystack = buildString {
                    append(garment.name).append(' ')
                    append(garment.subcategory).append(' ')
                    append(garment.fabric).append(' ')
                    append(garment.color).append(' ')
                    append(garment.brand).append(' ')
                    garment.occasions.forEach { append(it).append(' ') }
                }.lowercase()
                IndexedFestiveGarment(
                    garment = garment,
                    wearStyle = garment.wearStyleCategory(),
                    searchHaystack = haystack
                )
            }
            .groupBy { it.garment.category }
    }

    private fun suggestWardrobeForFestiveEventIndexed(
        event: FestiveCalendarEvent,
        groupedByCategory: Map<String, List<IndexedFestiveGarment>>,
        catalog: List<CanonicalProduct>,
        catalogById: Map<String, CanonicalProduct>
    ): FestiveWardrobeSuggestion {
        val targetColorHexes = event.recommendedColors.map { it.second }
        val normalizedHints = event.keywordHints.map { it.lowercase() }

        fun scoreIndexed(item: IndexedFestiveGarment): Int {
            val garment = item.garment
            var score = 0
            if (!garment.inLaundry) score += 40
            if (item.wearStyle == event.preferredWearStyle) {
                score += 28
            } else if (item.wearStyle == WearStyleCategory.ETHNIC || item.wearStyle == WearStyleCategory.FUSION) {
                score += 14
            }
            normalizedHints.forEach { hint ->
                if (hint in item.searchHaystack) score += 12
            }
            if (targetColorHexes.any { isColorCompatible(garment.colorHex, it) }) {
                score += 8
            }
            if (garment.favorite) score += 5
            return score
        }

        fun pickForCategories(categories: Set<String>, excludeIds: Set<String> = emptySet()): Garment? {
            var best: Garment? = null
            var bestScore = Int.MIN_VALUE
            categories.forEach { cat ->
                groupedByCategory[cat]?.forEach { indexed ->
                    if (indexed.garment.id !in excludeIds) {
                        val s = scoreIndexed(indexed)
                        if (s > bestScore) {
                            bestScore = s
                            best = indexed.garment
                        }
                    }
                }
            }
            return best
        }

        val anchor = pickForCategories(
            setOf(GarmentCategory.ETHNIC.label, GarmentCategory.SETS.label, GarmentCategory.TOPS.label)
        )
        val anchorIsOnePiece = anchor?.category == GarmentCategory.SETS.label
        val layer = pickForCategories(
            setOf(GarmentCategory.OUTERWEAR.label),
            excludeIds = listOfNotNull(anchor?.id).toSet()
        )
        val bottom = if (!anchorIsOnePiece) {
            pickForCategories(
                setOf(GarmentCategory.BOTTOMS.label),
                excludeIds = listOfNotNull(anchor?.id, layer?.id).toSet()
            )
        } else {
            null
        }
        val footwear = pickForCategories(
            setOf(GarmentCategory.FOOTWEAR.label),
            excludeIds = listOfNotNull(anchor?.id, layer?.id, bottom?.id).toSet()
        )
        val accessory = pickForCategories(
            setOf(GarmentCategory.ACCESSORIES.label),
            excludeIds = listOfNotNull(anchor?.id, layer?.id, bottom?.id, footwear?.id).toSet()
        )

        val rawSelected = listOfNotNull(anchor, layer, bottom, footwear, accessory).distinctBy { it.id }
        val readyPieces = rawSelected.filter { !it.inLaundry }
        val laundryPieces = rawSelected.filter { it.inLaundry }

        val missingCats = buildList {
            if (anchor == null) add(GarmentCategory.ETHNIC)
            if (layer == null) add(GarmentCategory.OUTERWEAR)
            if (!anchorIsOnePiece && bottom == null) add(GarmentCategory.BOTTOMS)
            if (footwear == null) add(GarmentCategory.FOOTWEAR)
            if (accessory == null) add(GarmentCategory.ACCESSORIES)
        }

        val prioritizedCatalog = event.suggestedProductIds
            .mapNotNull { catalogById[it] }
            .sortedByDescending { prod ->
                if (prod.garmentCategoryMapping in missingCats) 1 else 0
            }
            .ifEmpty {
                catalog.filter {
                    it.garmentCategoryMapping in missingCats &&
                        (it.isSustainable || it.occasions.any { occ ->
                            occ.equals("Festive", true) || occ.equals("Wedding", true)
                        })
                }.take(3)
            }

        val totalCoreSlots = if (anchorIsOnePiece) 4 else 5
        val readyCoreSlots = readyPieces.size.coerceAtMost(totalCoreSlots)
        val readiness = ((readyCoreSlots * 100.0) / totalCoreSlots.toDouble()).roundToInt().coerceIn(0, 100)

        val curatedTitle = if (readyPieces.isNotEmpty()) {
            val lead = readyPieces.first()
            "${event.title.substringBefore(" &").substringBefore("·").trim()} · ${lead.color} Edit"
        } else {
            "${event.title} Capsule Edit"
        }

        val explanation = buildString {
            if (readyPieces.isNotEmpty()) {
                append("Styled from your archive: ${readyPieces.joinToString(" + ") { it.name }}.")
            } else {
                append("Curate your wardrobe pieces for ${event.dressCodeLabel}.")
            }
            if (laundryPieces.isNotEmpty()) {
                append(" Laundry needed for ${laundryPieces.joinToString { it.name }}.")
            }
            if (missingCats.isNotEmpty()) {
                append(" Suggested completion: ${missingCats.take(2).joinToString(" & ") { it.label }}.")
            }
        }

        val occasionTag = when (event.category) {
            FestiveEventCategory.WEDDING_FUNCTION -> "Wedding · ${event.title}"
            FestiveEventCategory.CULTURAL_FESTIVAL -> "Festival · ${event.title}"
        }.take(50)

        val outfit = SavedOutfit(
            id = "festive_look_${event.id}",
            title = curatedTitle,
            occasion = occasionTag,
            garmentIds = rawSelected.map { it.id },
            explanation = explanation,
            styleNotes = event.stylingTip,
            source = OutfitSource.TODAY_ENGINE.wireValue
        )

        return FestiveWardrobeSuggestion(
            event = event,
            matchedGarments = readyPieces,
            laundryBlockedMatches = laundryPieces,
            missingCategories = missingCats,
            recommendedCatalogPieces = prioritizedCatalog.take(3),
            readinessPercent = readiness,
            curatedTitle = curatedTitle,
            curatedExplanation = explanation,
            curatedOutfit = outfit
        )
    }

    private data class QuadValue(
        val first: String,
        val second: String,
        val third: Int,
        val fourth: String
    )
}


