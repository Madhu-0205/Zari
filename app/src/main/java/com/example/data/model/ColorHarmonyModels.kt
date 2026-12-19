package com.example.data.model

/**
 * Respectful, inclusive Indian skin-tone depth and undertone options used by Zari's
 * AI Color Harmony Analyzer to evaluate flattering top-and-bottom garment pairings.
 */
enum class IndianSkinToneProfile(
    val id: String,
    val displayLabel: String,
    val shortLabel: String,
    val undertoneDescription: String,
    val swatchHex: Long
) {
    FAIR_COOL(
        id = "fair_cool",
        displayLabel = "Fair · Cool / Rose",
        shortLabel = "Fair Cool",
        undertoneDescription = "Cool rosy-pink undertone",
        swatchHex = 0xFFF2D2C6
    ),
    LIGHT_WARM(
        id = "light_warm",
        displayLabel = "Light · Golden",
        shortLabel = "Light Warm",
        undertoneDescription = "Warm ivory and soft peach undertone",
        swatchHex = 0xFFE6C09A
    ),
    WHEATISH_NEUTRAL(
        id = "wheatish_neutral",
        displayLabel = "Wheatish · Neutral",
        shortLabel = "Wheatish",
        undertoneDescription = "Balanced golden-olive neutral undertone",
        swatchHex = 0xFFD2A478
    ),
    OLIVE_WARM(
        id = "olive_warm",
        displayLabel = "Olive · Warm",
        shortLabel = "Olive Warm",
        undertoneDescription = "Warm honey-olive undertone",
        swatchHex = 0xFFBC8A5E
    ),
    DUSKY_GOLDEN(
        id = "dusky_golden",
        displayLabel = "Dusky · Golden",
        shortLabel = "Dusky Gold",
        undertoneDescription = "Luminous bronze and warm golden undertone",
        swatchHex = 0xFF9A6642
    ),
    DEEP_RICH(
        id = "deep_rich",
        displayLabel = "Deep · Espresso",
        shortLabel = "Deep Rich",
        undertoneDescription = "Rich mahogany and deep radiant undertone",
        swatchHex = 0xFF673E26
    );

    companion object {
        fun fromId(id: String?): IndianSkinToneProfile =
            entries.firstOrNull { it.id == id } ?: WHEATISH_NEUTRAL
    }
}

/**
 * Curated seasonal color palettes adapted for Indian light, textiles, and festive occasions.
 */
enum class SeasonalColorPalette(
    val id: String,
    val displayLabel: String,
    val shortLabel: String,
    val moodSummary: String,
    val swatchHexes: List<Long>
) {
    SPRING_MARIGOLD(
        id = "spring_marigold",
        displayLabel = "Spring · Marigold",
        shortLabel = "Spring",
        moodSummary = "Warm, sunlit pastels & marigold brights",
        swatchHexes = listOf(0xFFF6EFE4, 0xFFE8A328, 0xFFE27D60, 0xFFA8C69F)
    ),
    SUMMER_LOTUS(
        id = "summer_lotus",
        displayLabel = "Summer · Lotus",
        shortLabel = "Summer",
        moodSummary = "Airy cool pastels, rosewater & pearl tones",
        swatchHexes = listOf(0xFFE7BFC7, 0xFF8FB0C9, 0xFFF2F0EC, 0xFF9EB1A2)
    ),
    AUTUMN_SPICE(
        id = "autumn_spice",
        displayLabel = "Autumn · Spice",
        shortLabel = "Autumn",
        moodSummary = "Earthy terracotta, turmeric, olive & rust",
        swatchHexes = listOf(0xFFB85C38, 0xFFC89D28, 0xFF556B45, 0xFF6E352C)
    ),
    WINTER_ROYAL(
        id = "winter_royal",
        displayLabel = "Winter · Royal",
        shortLabel = "Winter",
        moodSummary = "Deep cobalt, emerald, wine & crisp silver",
        swatchHexes = listOf(0xFF1F3C88, 0xFF1E5F4E, 0xFF6D1E3A, 0xFFD9DDE4)
    ),
    FESTIVE_JEWEL(
        id = "festive_jewel",
        displayLabel = "Festive · Jewel",
        shortLabel = "Festive",
        moodSummary = "High-contrast silk jewel tones & antique gold",
        swatchHexes = listOf(0xFFB8255F, 0xFF0E6C73, 0xFFC8A049, 0xFF8F1D2C)
    );

    companion object {
        fun fromId(id: String?): SeasonalColorPalette =
            entries.firstOrNull { it.id == id } ?: FESTIVE_JEWEL
    }
}

/**
 * Structured response from Zari's AI Color Harmony Analyzer.
 */
data class ColorHarmonyResult(
    val harmonyScore: Int,
    val verdict: String,
    val topToBottomAnalysis: String,
    val skinToneHarmony: String,
    val seasonalAlignment: String,
    val bridgeAccentTip: String,
    val bestMetalFinish: String,
    val occasionFit: String,
    val recommendedSwapColors: List<String>
)
