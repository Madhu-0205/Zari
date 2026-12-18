package com.example.domain

import com.example.data.model.CanonicalProduct
import com.example.data.model.Garment
import com.example.data.model.ProductCondition

enum class SustainabilityTier(
    val badgeLabel: String,
    val compactCode: String,
    val headline: String
) {
    GOLD_ARTISAN(
        badgeLabel = "ECO GOLD",
        compactCode = "ECO A+",
        headline = "Artisan & Low-Impact Heritage"
    ),
    CONSCIOUS_CRAFT(
        badgeLabel = "ECO CRAFT",
        compactCode = "ECO B+",
        headline = "Conscious Natural & Durable Make"
    ),
    MINDFUL_BLEND(
        badgeLabel = "MINDFUL",
        compactCode = "ECO B",
        headline = "Balanced Care & Versatility"
    ),
    CONVENTIONAL(
        badgeLabel = "STANDARD",
        compactCode = "STD",
        headline = "Extend Wear Cycles to Boost Impact"
    )
}

data class SustainabilityPillar(
    val label: String,
    val earnedPoints: Int,
    val maxPoints: Int,
    val note: String
) {
    val ratio: Float get() = if (maxPoints <= 0) 0f else (earnedPoints.toFloat() / maxPoints.toFloat()).coerceIn(0f, 1f)
}

data class SustainabilityRating(
    val score: Int,
    val tier: SustainabilityTier,
    val pillText: String,
    val compactPillText: String,
    val isEcoCertified: Boolean,
    val pillars: List<SustainabilityPillar>,
    val highlights: List<String>,
    val improvementTip: String
)

data class WardrobeEcoProfile(
    val averageEcoScore: Int,
    val overallTier: SustainabilityTier,
    val ecoRatedCount: Int,
    val goldArtisanCount: Int,
    val totalEvaluated: Int,
    val naturalFiberPercent: Int,
    val topEcoGarment: Garment?
)

object SustainabilityEngine {

    private val highEcoFibers = listOf(
        "khadi", "kala cotton", "handspun", "handloom", "handwoven",
        "organic", "hemp", "linen", "tencel", "lyocell", "bamboo",
        "modal", "chanderi", "banarasi", "kanjeevaram", "patola",
        "tussar", "raw silk", "mulberry", "natural indigo"
    )

    private val naturalDurableFibers = listOf(
        "giza cotton", "cotton", "merino", "wool", "cashmere", "silk",
        "vegetable-tanned", "full-grain leather", "leather", "suede",
        "jute", "natural rubber", "brass"
    )

    private val blendedFibers = listOf(
        "blend", "viscose", "rayon", "cupro", "satin", "organza", "316l", "steel"
    )

    private val syntheticFibers = listOf(
        "polyester", "nylon", "acrylic", "spandex", "elastane",
        "polyurethane", "faux leather", "faux", "pvc", "synthetic"
    )

    private val heritageArtisanBrands = listOf(
        "fabindia", "anavila", "11.11", "eleven eleven", "nicobar",
        "raw mango", "needledust", "nappa dori", "jaypore", "bridlen",
        "good earth", "pero", "okhai", "khadi", "artisan"
    )

    private val durableContemporaryBrands = listOf(
        "andamen", "raghavendra", "comet", "titan", "raymond"
    )

    fun evaluateGarment(garment: Garment): SustainabilityRating {
        val fabricLower = garment.fabric.lowercase()
        val combinedText = buildString {
            append(garment.brand).append(' ')
            append(garment.name).append(' ')
            append(garment.subcategory).append(' ')
            append(garment.fabric)
        }.lowercase()

        val hasSynthetic = syntheticFibers.any { it in fabricLower }

        // 1. Material & Fiber Impact (40 pts)
        val (materialPts, materialNote, isNaturalMaterial) = when {
            !hasSynthetic && highEcoFibers.any { it in fabricLower } -> Triple(
                39,
                "Low-impact handloom / organic weave (${garment.fabric.ifBlank { "Natural" }})",
                true
            )
            !hasSynthetic && naturalDurableFibers.any { it in fabricLower } -> Triple(
                31,
                "Breathable / durable natural material (${garment.fabric})",
                true
            )
            blendedFibers.any { it in fabricLower } || (hasSynthetic && naturalDurableFibers.any { it in fabricLower }) -> Triple(
                21,
                "Semi-synthetic / blended textile (${garment.fabric})",
                false
            )
            hasSynthetic -> Triple(
                11,
                "Synthetic petroleum-derived fiber (${garment.fabric})",
                false
            )
            else -> Triple(
                19,
                if (garment.fabric.isBlank()) "Fiber unspecified — add weave details" else "Standard weave (${garment.fabric})",
                false
            )
        }

        // 2. Craft & Maker Provenance (20 pts)
        val (provenancePts, provenanceNote) = when {
            heritageArtisanBrands.any { it in combinedText } ||
                highEcoFibers.any { it in garment.name.lowercase() } ->
                18 to "Indian heritage / slow-craft maker provenance"
            durableContemporaryBrands.any { it in combinedText } ->
                13 to "Homegrown contemporary craft label"
            garment.brand.isNotBlank() ->
                8 to "Tracked studio brand (${garment.brand})"
            else ->
                4 to "Unverified maker origin"
        }

        // 3. Circular Longevity & Wear Velocity (25 pts)
        val wearPts = when {
            garment.wearCount >= 15L -> 18
            garment.wearCount >= 10L -> 15
            garment.wearCount >= 5L -> 11
            garment.wearCount >= 1L -> 7
            else -> 2
        }
        val condLower = garment.condition.lowercase()
        val conditionPts = when {
            "mint" in condLower || "excellent" in condLower -> 7
            "great" in condLower || "good" in condLower -> 5
            else -> 3
        }
        val longevityPts = (wearPts + conditionPts).coerceAtMost(25)
        val longevityNote = "${garment.wearCount} wears logged · ${garment.condition.ifBlank { "Standard" }} condition"

        // 4. Care & Multi-Season Footprint (15 pts)
        val careLower = garment.careInstructions.lowercase()
        val baseCarePts = when {
            "cold" in careLower || "hand wash" in careLower || "gentle" in careLower ||
                "air" in careLower || "cedar" in careLower || "wipe" in careLower -> 13
            "machine" in careLower || "steam" in careLower -> 10
            "dry clean" in careLower -> 6
            else -> 9
        }
        val multiSeasonBonus = if (garment.seasons.any { it.equals("All-Season", ignoreCase = true) } || garment.seasons.size >= 2) 2 else 0
        val carePts = (baseCarePts + multiSeasonBonus).coerceAtMost(15)
        val careNote = garment.careInstructions.ifBlank { "Standard maintenance" }

        val totalScore = (materialPts + provenancePts + longevityPts + carePts).coerceIn(10, 100)
        val tier = tierForScore(totalScore)

        val highlights = buildList {
            if (isNaturalMaterial) add("Natural / breathable fiber base")
            if (provenancePts >= 13) add("Regional Indian craft / traceable atelier")
            if (garment.wearCount >= 8L) add("Active circular rotation (${garment.wearCount}× worn)")
            if (carePts >= 12) add("Low-energy care routine")
        }.ifEmpty { listOf("Regular wardrobe piece") }

        val tip = when {
            garment.wearCount < 5L -> "Wear this piece 5+ times or style it in Studio to maximize garment longevity."
            !isNaturalMaterial -> "Use a microfiber laundry bag and cold gentle wash to extend fiber life."
            "dry clean" in careLower -> "Steam and air out between wears to reduce solvent dry-cleaning cycles."
            else -> "Well-maintained eco staple — rotate seasonally to preserve weave longevity."
        }

        return SustainabilityRating(
            score = totalScore,
            tier = tier,
            pillText = "${tier.badgeLabel} · $totalScore",
            compactPillText = "${tier.compactCode} · $totalScore",
            isEcoCertified = totalScore >= 62,
            pillars = listOf(
                SustainabilityPillar("Material Impact", materialPts, 40, materialNote),
                SustainabilityPillar("Craft & Maker", provenancePts, 20, provenanceNote),
                SustainabilityPillar("Wear Longevity", longevityPts, 25, longevityNote),
                SustainabilityPillar("Care & Footprint", carePts, 15, careNote)
            ),
            highlights = highlights,
            improvementTip = tip
        )
    }

    fun evaluateProduct(product: CanonicalProduct): SustainabilityRating {
        val matLower = product.material.lowercase()
        val combined = "${product.brand} ${product.name} ${product.material} ${product.craftOrigin}".lowercase()

        val hasSynthetic = syntheticFibers.any { it in matLower }

        // 1. Material & Textile Impact (40 pts)
        val (materialPts, materialNote, isNatural) = when {
            !hasSynthetic && highEcoFibers.any { it in matLower } -> Triple(
                40,
                "Artisan handloom / low-impact fiber (${product.material})",
                true
            )
            !hasSynthetic && naturalDurableFibers.any { it in matLower } -> Triple(
                32,
                "Durable natural craft material (${product.material})",
                true
            )
            blendedFibers.any { it in matLower } || (hasSynthetic && naturalDurableFibers.any { it in matLower }) -> Triple(
                22,
                "Blended construction (${product.material})",
                false
            )
            hasSynthetic -> Triple(
                12,
                "Synthetic composition (${product.material})",
                false
            )
            else -> Triple(20, product.material, false)
        }

        // 2. Artisan Craft & D2C Traceability (35 pts)
        val artisanPts = if (product.isSustainable) 18 else if (heritageArtisanBrands.any { it in combined }) 12 else 4
        val originPts = if (product.craftOrigin.isNotBlank()) 8 else 0
        val d2cPts = if (product.isDirectToConsumer) 6 else 0
        val verifiedPts = if (product.verifiedBrand) 3 else 0
        val traceabilityPts = (artisanPts + originPts + d2cPts + verifiedPts).coerceAtMost(35)
        val traceabilityNote = buildList {
            if (product.craftOrigin.isNotBlank()) add(product.craftOrigin)
            if (product.isDirectToConsumer) add("Direct-to-Consumer atelier")
            if (product.isSustainable) add("Verified sustainable craft")
        }.joinToString(" · ").ifBlank { "Standard retail supply chain" }

        // 3. Circular Versatility & Repairability (25 pts)
        val seasonPts = when {
            product.seasons.any { it.equals("All-Season", ignoreCase = true) } -> 10
            product.seasons.size >= 2 -> 8
            else -> 4
        }
        val occasionPts = when {
            product.occasions.size >= 4 -> 8
            product.occasions.size >= 2 -> 6
            else -> 3
        }
        val hasCircularVariant = product.variants.any {
            it.condition == ProductCondition.PRE_OWNED || it.condition == ProductCondition.DEADSTOCK
        }
        val repairableMake = "goodyear" in matLower || "vegetable-tanned" in matLower || "handwoven" in matLower || "handspun" in matLower
        val constructionPts = when {
            hasCircularVariant || repairableMake -> 7
            product.verifiedBrand -> 4
            else -> 2
        }
        val versatilityPts = (seasonPts + occasionPts + constructionPts).coerceAtMost(25)
        val versatilityNote = "${product.seasons.size} season tag(s) · ${product.occasions.size} occasions" +
            if (repairableMake) " · Repairable heirloom build" else ""

        val totalScore = (materialPts + traceabilityPts + versatilityPts).coerceIn(15, 100)
        val tier = tierForScore(totalScore)

        val highlights = buildList {
            if (isNatural) add("Natural / handspun textile base")
            if (product.craftOrigin.isNotBlank()) add("Origin: ${product.craftOrigin}")
            if (product.isDirectToConsumer) add("Short-chain Indian D2C studio")
            if (repairableMake) add("Built for long-term repair & re-sole")
        }.ifEmpty { listOf("Multi-occasion wardrobe versatile piece") }

        val tip = when {
            totalScore >= 80 -> "Top-tier sustainable investment with traceable craft & low-impact materials."
            totalScore >= 62 -> "Conscious purchase — check Smart Buy compatibility so every piece earns 15+ wears."
            else -> "Pair with existing staples before buying to keep cost-per-wear and footprint low."
        }

        return SustainabilityRating(
            score = totalScore,
            tier = tier,
            pillText = "${tier.badgeLabel} · $totalScore",
            compactPillText = "${tier.compactCode} · $totalScore",
            isEcoCertified = totalScore >= 62,
            pillars = listOf(
                SustainabilityPillar("Material & Fiber", materialPts, 40, materialNote),
                SustainabilityPillar("Craft & Traceability", traceabilityPts, 35, traceabilityNote),
                SustainabilityPillar("Circular Durability", versatilityPts, 25, versatilityNote)
            ),
            highlights = highlights,
            improvementTip = tip
        )
    }

    fun computeWardrobeEcoProfile(garments: List<Garment>): WardrobeEcoProfile {
        val active = garments.filter { !it.archived }
        if (active.isEmpty()) {
            return WardrobeEcoProfile(
                averageEcoScore = 0,
                overallTier = SustainabilityTier.CONVENTIONAL,
                ecoRatedCount = 0,
                goldArtisanCount = 0,
                totalEvaluated = 0,
                naturalFiberPercent = 0,
                topEcoGarment = null
            )
        }
        val evaluated = active.map { it to evaluateGarment(it) }
        val avg = (evaluated.sumOf { it.second.score }.toDouble() / evaluated.size.toDouble()).toInt()
        val naturalCount = active.count { g ->
            val lower = g.fabric.lowercase()
            highEcoFibers.any { it in lower } || naturalDurableFibers.any { it in lower }
        }
        return WardrobeEcoProfile(
            averageEcoScore = avg,
            overallTier = tierForScore(avg),
            ecoRatedCount = evaluated.count { it.second.isEcoCertified },
            goldArtisanCount = evaluated.count { it.second.tier == SustainabilityTier.GOLD_ARTISAN },
            totalEvaluated = evaluated.size,
            naturalFiberPercent = ((naturalCount * 100.0) / evaluated.size.toDouble()).toInt(),
            topEcoGarment = evaluated.maxByOrNull { it.second.score }?.first
        )
    }

    fun tierForScore(score: Int): SustainabilityTier = when {
        score >= 80 -> SustainabilityTier.GOLD_ARTISAN
        score >= 62 -> SustainabilityTier.CONSCIOUS_CRAFT
        score >= 42 -> SustainabilityTier.MINDFUL_BLEND
        else -> SustainabilityTier.CONVENTIONAL
    }
}
