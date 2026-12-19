package com.example.ai

import com.example.data.model.CatalogData
import com.example.data.model.Garment
import com.example.data.model.UserProfile
import com.example.domain.OutfitEngine

data class ParsedAiStylistResponse(
    val cleanText: String,
    val suggestedGarmentIds: List<String>,
    val suggestedOutfitTitle: String?,
    val suggestedOccasion: String?,
    val compareProductId: String?,
    val missingPieces: List<String>,
    val suggestedFollowUps: List<String>
)

object ZariAiResponseParser {

    private val LIST_PREFIX_REGEX = Regex("^(?:[-*•]+|\\d+\\.)\\s*")
    private val DIRECTIVE_TAG_REGEX = Regex(
        "^(OUTFIT_IDS|MISSING_PIECES|COMPARE_PRODUCT|FOLLOW_UPS)\\s*:",
        RegexOption.IGNORE_CASE
    )
    private val STREAMING_PARTIAL_DIRECTIVE_REGEX = Regex(
        "^(?:OUTFIT(?:_I(?:DS?)?)?|MISSING(?:_P(?:IECES?)?)?|COMPARE(?:_P(?:RODUCT?)?)?|FOLLOW(?:_U(?:PS?)?)?)\\s*:?$",
        RegexOption.IGNORE_CASE
    )

    private fun normalizeDirectiveLine(rawLine: String): String {
        return rawLine.trim()
            .replace(LIST_PREFIX_REGEX, "")
            .trim()
            .trim('`', '*')
            .trim()
    }

    private fun cleanSegmentValue(raw: String): String {
        return raw.trim()
            .trim('`', '*', '"', '\'')
            .trim()
    }

    fun stripDirectivesForHistory(rawText: String): String {
        if (rawText.isBlank()) return ""
        return rawText.lines()
            .filterNot { line ->
                val norm = normalizeDirectiveLine(line)
                DIRECTIVE_TAG_REGEX.containsMatchIn(norm) || norm == "```"
            }
            .joinToString("\n")
            .trim()
    }

    fun parse(
        rawText: String,
        garments: List<Garment>,
        profile: UserProfile?,
        fallbackOccasion: String?,
        isFinal: Boolean,
        isError: Boolean
    ): ParsedAiStylistResponse {
        val cleanValidIdsSet = garments.filter { !it.archived && !it.inLaundry }.map { it.id }.toSet()
        val catalogById = CatalogData.products.associateBy { it.id }
        val lines = rawText.lines()

        var outfitLineIdx = -1
        var outfitNormalized: String? = null
        var missingLineIdx = -1
        var missingNormalized: String? = null
        var compareLineIdx = -1
        var compareNormalized: String? = null
        var followUpsLineIdx = -1
        var followUpsNormalized: String? = null

        val excludedIndices = mutableSetOf<Int>()

        if (!isError) {
            lines.forEachIndexed { idx, rawLine ->
                val norm = normalizeDirectiveLine(rawLine)
                val match = DIRECTIVE_TAG_REGEX.find(norm)
                if (match != null) {
                    excludedIndices += idx
                    when (match.groupValues[1].uppercase()) {
                        "OUTFIT_IDS" -> {
                            outfitLineIdx = idx
                            outfitNormalized = norm
                        }
                        "MISSING_PIECES" -> {
                            missingLineIdx = idx
                            missingNormalized = norm
                        }
                        "COMPARE_PRODUCT" -> {
                            compareLineIdx = idx
                            compareNormalized = norm
                        }
                        "FOLLOW_UPS" -> {
                            followUpsLineIdx = idx
                            followUpsNormalized = norm
                        }
                    }
                } else if (norm == "```") {
                    excludedIndices += idx
                }
            }

            if (!isFinal && lines.isNotEmpty()) {
                val lastIdx = lines.lastIndex
                val lastNorm = normalizeDirectiveLine(lines[lastIdx])
                if (STREAMING_PARTIAL_DIRECTIVE_REGEX.matches(lastNorm)) {
                    excludedIndices += lastIdx
                }
            }
        }

        val cleanText = lines.filterIndexed { idx, _ -> idx !in excludedIndices }
            .joinToString("\n")
            .trimEnd()
            .trimStart('\n', '\r')

        var parsedIds = emptyList<String>()
        var parsedTitle: String? = null
        var parsedOccasion: String? = null
        val outfitRaw = outfitNormalized
        if (outfitRaw != null) {
            outfitRaw.split("|").forEach { seg ->
                val normSeg = cleanSegmentValue(seg)
                val upper = normSeg.uppercase()
                when {
                    upper.startsWith("OUTFIT_IDS:") -> {
                        val afterColon = normSeg.substringAfter(":", "")
                        parsedIds = afterColon.split(",")
                            .map { cleanSegmentValue(it).trimEnd('.', ';') }
                            .filter { it in cleanValidIdsSet }
                            .distinct()
                            .take(15)
                    }
                    upper.startsWith("TITLE:") -> {
                        parsedTitle = cleanSegmentValue(normSeg.substringAfter(":", ""))
                            .takeIf { it.isNotBlank() }
                            ?.take(100)
                    }
                    upper.startsWith("OCCASION:") -> {
                        parsedOccasion = cleanSegmentValue(normSeg.substringAfter(":", ""))
                            .takeIf { it.isNotBlank() }
                            ?.take(50)
                    }
                }
            }
        }

        // Repair completed AI look when model referenced inLaundry/archived/invalid IDs or returned a single incomplete piece
        if (!isError && isFinal && (parsedIds.size == 1 || (outfitLineIdx >= 0 && parsedIds.isEmpty())) && cleanValidIdsSet.size >= 2) {
            val repaired = OutfitEngine.generateDailyRecommendations(
                garments = garments,
                profile = profile,
                occasionFilter = parsedOccasion ?: fallbackOccasion
            ).firstOrNull()
            if (repaired != null) {
                parsedIds = repaired.garmentIds.filter { it in cleanValidIdsSet }.distinct().take(15)
                if (parsedTitle.isNullOrBlank()) parsedTitle = repaired.title.take(100)
                if (parsedOccasion.isNullOrBlank()) parsedOccasion = repaired.occasion.take(50)
            }
        }

        if (parsedIds.isNotEmpty() && parsedTitle.isNullOrBlank()) {
            val occ = parsedOccasion ?: fallbackOccasion ?: "Zari"
            parsedTitle = "$occ Curated Edit".take(100)
        }

        val parsedMissing = missingNormalized
            ?.substringAfter(":", "")
            ?.split(";")
            ?.map { cleanSegmentValue(it) }
            ?.filter {
                it.isNotBlank() &&
                    !it.equals("None", ignoreCase = true) &&
                    !it.equals("N/A", ignoreCase = true)
            }
            ?.distinctBy { it.lowercase() }
            ?.take(6)
            ?.map { it.take(70) }
            .orEmpty()

        val rawCompareToken = compareNormalized
            ?.substringAfter(":", "")
            ?.let { cleanSegmentValue(it).trimEnd('.', ';') }
            .orEmpty()
        val parsedCompareId = when {
            rawCompareToken.isBlank() || compareLineIdx < 0 -> null
            rawCompareToken in catalogById -> rawCompareToken
            else -> CatalogData.products.firstOrNull {
                it.name.equals(rawCompareToken, ignoreCase = true)
            }?.id
        }

        val rawFollowUps = followUpsNormalized
            ?.substringAfter(":", "")
            ?.split(";")
            ?.map { cleanSegmentValue(it).replace(LIST_PREFIX_REGEX, "").trim() }
            ?.filter { it.isNotBlank() && it.length <= 72 }
            ?.distinctBy { it.lowercase() }
            ?.take(3)
            .orEmpty()

        val parsedFollowUps = if (rawFollowUps.isNotEmpty()) {
            rawFollowUps
        } else if (isFinal && !isError && followUpsLineIdx >= 0 || (isFinal && !isError)) {
            defaultFollowUpsForOccasion(parsedOccasion ?: fallbackOccasion)
        } else {
            emptyList()
        }

        return ParsedAiStylistResponse(
            cleanText = cleanText,
            suggestedGarmentIds = parsedIds,
            suggestedOutfitTitle = parsedTitle,
            suggestedOccasion = parsedOccasion,
            compareProductId = parsedCompareId,
            missingPieces = parsedMissing,
            suggestedFollowUps = parsedFollowUps
        )
    }

    private fun defaultFollowUpsForOccasion(occasion: String?): List<String> = when {
        occasion?.contains("Wedding", ignoreCase = true) == true ||
            occasion?.contains("Festive", ignoreCase = true) == true ->
            listOf("Pair heritage footwear", "Suggest festive jewelry", "What is missing?")
        occasion?.contains("Office", ignoreCase = true) == true ->
            listOf("Build a 3-day work capsule", "Swap to Indo-Western", "Check wardrobe gaps")
        occasion?.contains("Travel", ignoreCase = true) == true ->
            listOf("Pack a 3-day edit", "Monsoon breathable swap", "Check missing basics")
        else -> listOf("Make it more festive", "What is missing in my wardrobe?", "Swap footwear")
    }
}
