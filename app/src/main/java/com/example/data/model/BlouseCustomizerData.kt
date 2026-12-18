package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class BlouseTextureStyle {
    RAW_SLUB,
    KATAN_LUSTRE,
    CHANDERI_SHEER,
    BROCADE_JACQUARD,
    KHUN_GEOMETRIC,
    HANDLOOM_WEAVE
}

enum class EmbroideryMotifStyle {
    ZARDOZI_COIL,
    AARI_MAGGAM,
    KASUTI_GEOMETRIC,
    KANTHA_STITCH,
    GOTA_PATTI,
    MINIMAL_SELVEDGE
}

enum class HandloomBorderPattern {
    TEMPLE_GOPURAM,
    PEACOCK_LOTUS,
    DUAL_TISSUE_STRIPE,
    KALKA_PAISLEY,
    MEENAKARI_FLORAL,
    CONCEALED_PIPING
}

enum class BlouseCutStyle(
    val id: String,
    val label: String,
    val sleeveLabel: String,
    val backNote: String
) {
    ELBOW_PRINCESS(
        id = "cut_elbow_princess",
        label = "Elbow Princess",
        sleeveLabel = "10.5\" Elbow Sleeve",
        backNote = "Structured princess seams with deep U back"
    ),
    BOAT_THREE_QUARTER(
        id = "cut_boat_three_quarter",
        label = "Boat Neck 3/4th",
        sleeveLabel = "15\" Three-Quarter Sleeve",
        backNote = "Architectural boat neckline with teardrop keyhole"
    ),
    SWEETHEART_DORI(
        id = "cut_sweetheart_dori",
        label = "Sweetheart Dori",
        sleeveLabel = "9\" Fitted Cap-Elbow",
        backNote = "Classic sweetheart front with silk latkan tie-back"
    ),
    HIGH_COLLAR(
        id = "cut_high_collar",
        label = "Bandhgala Collar",
        sleeveLabel = "11\" Tailored Sleeve",
        backNote = "Mandarin stand collar echoing menswear heritage"
    ),
    SLEEVELESS_MODERN(
        id = "cut_sleeveless",
        label = "Sculpted Sleeveless",
        sleeveLabel = "Sleeveless Wide Strap",
        backNote = "Clean square neckline tailored for breezy summer drapes"
    );

    companion object {
        fun fromId(id: String?): BlouseCutStyle =
            entries.firstOrNull { it.id == id } ?: ELBOW_PRINCESS
    }
}

data class RegionalSareeWeave(
    val id: String,
    val name: String,
    val region: String,
    val stateCluster: String,
    val weaveCraftSummary: String,
    val primaryColorHex: Long,
    val zariAccentHex: Long,
    @DrawableRes val imageRes: Int,
    val idealFabricIds: List<String>,
    val idealBorderIds: List<String>,
    val idealEmbroideryIds: List<String>,
    val recommendedColorIds: List<String>,
    val defaultCutId: String,
    val linkedDrapeStyleId: String? = null
)

data class BlouseFabricOption(
    val id: String,
    val name: String,
    val weaveOrigin: String,
    val breathabilityNote: String,
    val baseCostInr: Long,
    val craftDays: Int,
    val textureStyle: BlouseTextureStyle,
    val isHandloom: Boolean
)

data class BlouseColorSwatch(
    val id: String,
    val name: String,
    val hex: Long,
    val toneLabel: String
)

data class BlouseEmbroideryOption(
    val id: String,
    val name: String,
    val craftRegion: String,
    val motifSummary: String,
    val addOnCostInr: Long,
    val addOnDays: Int,
    val motifStyle: EmbroideryMotifStyle
)

data class HandloomBorderOption(
    val id: String,
    val name: String,
    val loomCluster: String,
    val borderDetail: String,
    val addOnCostInr: Long,
    val pattern: HandloomBorderPattern,
    val borderToneHex: Long
)

data class BlouseAtelierSelection(
    val weave: RegionalSareeWeave,
    val fabric: BlouseFabricOption,
    val color: BlouseColorSwatch,
    val embroidery: BlouseEmbroideryOption,
    val border: HandloomBorderOption,
    val cut: BlouseCutStyle
) {
    val estimatedCostInr: Long
        get() = fabric.baseCostInr + embroidery.addOnCostInr + border.addOnCostInr

    val estimatedArtisanDays: Int
        get() = (fabric.craftDays + embroidery.addOnDays).coerceAtLeast(3)

    val isHandloomBorderMatch: Boolean
        get() = border.id in weave.idealBorderIds

    val isFabricMatch: Boolean
        get() = fabric.id in weave.idealFabricIds

    val isEmbroideryMatch: Boolean
        get() = embroidery.id in weave.idealEmbroideryIds

    val harmonyScore: Int
        get() {
            var score = 68
            if (isFabricMatch) score += 10
            if (isHandloomBorderMatch) score += 12
            if (isEmbroideryMatch) score += 6
            if (color.id in weave.recommendedColorIds) score += 4
            return score.coerceIn(68, 99)
        }
}

object BlouseCustomizerCatalog {

    val sareeWeaves: List<RegionalSareeWeave> = listOf(
        RegionalSareeWeave(
            id = "weave_kanjeevaram",
            name = "Kanjeevaram Korvai Silk",
            region = "Kanchipuram, Tamil Nadu",
            stateCluster = "South India",
            weaveCraftSummary = "Heavy three-shuttle mulberry silk with contrast temple gopuram zari borders.",
            primaryColorHex = 0xFF8B1E2DL,
            zariAccentHex = 0xFFC8A24CL,
            imageRes = R.drawable.img_drape_nivi_1797583394164,
            idealFabricIds = listOf("fab_katan_silk", "fab_kanjeevaram_brocade", "fab_raw_silk"),
            idealBorderIds = listOf("bor_temple_gopuram", "bor_meenakari_floral"),
            idealEmbroideryIds = listOf("emb_aari_maggam", "emb_zardozi", "emb_plain_selvedge"),
            recommendedColorIds = listOf("col_emerald", "col_temple_gold", "col_ivory", "col_peacock_teal"),
            defaultCutId = BlouseCutStyle.ELBOW_PRINCESS.id,
            linkedDrapeStyleId = "drape_nivi"
        ),
        RegionalSareeWeave(
            id = "weave_banarasi",
            name = "Banarasi Kadwa Brocade",
            region = "Varanasi, Uttar Pradesh",
            stateCluster = "North India",
            weaveCraftSummary = "Pure katan silk interlaced with intricate kadwa floral jangla & tested gold zari.",
            primaryColorHex = 0xFFB83A2DL,
            zariAccentHex = 0xFFD4AF37L,
            imageRes = R.drawable.img_lookbook_banarasi,
            idealFabricIds = listOf("fab_raw_silk", "fab_katan_silk"),
            idealBorderIds = listOf("bor_meenakari_floral", "bor_concealed_piping"),
            idealEmbroideryIds = listOf("emb_zardozi", "emb_gota_patti", "emb_plain_selvedge"),
            recommendedColorIds = listOf("col_ivory", "col_sindoor", "col_maroon_wine", "col_temple_gold"),
            defaultCutId = BlouseCutStyle.SWEETHEART_DORI.id,
            linkedDrapeStyleId = "drape_nivi"
        ),
        RegionalSareeWeave(
            id = "weave_paithani",
            name = "Paithani Yeola Silk",
            region = "Yeola, Maharashtra",
            stateCluster = "West India",
            weaveCraftSummary = "Hand-tapped tapestry weave renowned for muniya parrots, lotus vines & bangadi-mor borders.",
            primaryColorHex = 0xFF174A38L,
            zariAccentHex = 0xFFE0B44CL,
            imageRes = R.drawable.img_drape_nauvari_1797583393142,
            idealFabricIds = listOf("fab_khun_cotton", "fab_raw_silk", "fab_katan_silk"),
            idealBorderIds = listOf("bor_peacock_lotus", "bor_temple_gopuram"),
            idealEmbroideryIds = listOf("emb_kasuti", "emb_aari_maggam", "emb_plain_selvedge"),
            recommendedColorIds = listOf("col_maroon_wine", "col_sindoor", "col_emerald", "col_peacock_teal"),
            defaultCutId = BlouseCutStyle.ELBOW_PRINCESS.id,
            linkedDrapeStyleId = "drape_nauvari"
        ),
        RegionalSareeWeave(
            id = "weave_bengali_garad",
            name = "Bengali Garad & Jamdani",
            region = "Murshidabad & Dhakai, Bengal",
            stateCluster = "East India",
            weaveCraftSummary = "Undyed mulberry silk or crisp muslin accented with bold vermilion kalka border motifs.",
            primaryColorHex = 0xFFF5EFE6L,
            zariAccentHex = 0xFFB83A2DL,
            imageRes = R.drawable.img_drape_bengali_1797583392553,
            idealFabricIds = listOf("fab_mangalgiri_handloom", "fab_chanderi_tissue", "fab_raw_silk"),
            idealBorderIds = listOf("bor_kalka_paisley", "bor_concealed_piping"),
            idealEmbroideryIds = listOf("emb_kantha", "emb_plain_selvedge"),
            recommendedColorIds = listOf("col_sindoor", "col_ivory", "col_obsidian", "col_emerald"),
            defaultCutId = BlouseCutStyle.BOAT_THREE_QUARTER.id,
            linkedDrapeStyleId = "drape_bengali"
        ),
        RegionalSareeWeave(
            id = "weave_patola",
            name = "Patan Double Ikat Patola",
            region = "Patan, Gujarat",
            stateCluster = "West India",
            weaveCraftSummary = "Precision resist-dyed warp & weft silk creating razor-sharp Navratna geometry.",
            primaryColorHex = 0xFF6B1D2FL,
            zariAccentHex = 0xFFD98B2BL,
            imageRes = R.drawable.img_drape_gujarati_1797583392599,
            idealFabricIds = listOf("fab_raw_silk", "fab_katan_silk", "fab_mangalgiri_handloom"),
            idealBorderIds = listOf("bor_dual_tissue", "bor_meenakari_floral"),
            idealEmbroideryIds = listOf("emb_gota_patti", "emb_zardozi", "emb_plain_selvedge"),
            recommendedColorIds = listOf("col_temple_gold", "col_indigo_cobalt", "col_ivory", "col_maroon_wine"),
            defaultCutId = BlouseCutStyle.HIGH_COLLAR.id,
            linkedDrapeStyleId = "drape_gujarati"
        ),
        RegionalSareeWeave(
            id = "weave_chanderi",
            name = "Chanderi Asharfi Silk-Cotton",
            region = "Chanderi, Madhya Pradesh",
            stateCluster = "Central India",
            weaveCraftSummary = "Translucent handwoven silk-cotton with luminous coin buttis & delicate zari selvedge.",
            primaryColorHex = 0xFF567365L,
            zariAccentHex = 0xFFC8A24CL,
            imageRes = R.drawable.img_lookbook_chanderi,
            idealFabricIds = listOf("fab_chanderi_tissue", "fab_mangalgiri_handloom", "fab_raw_silk"),
            idealBorderIds = listOf("bor_dual_tissue", "bor_concealed_piping"),
            idealEmbroideryIds = listOf("emb_kantha", "emb_kasuti", "emb_plain_selvedge"),
            recommendedColorIds = listOf("col_ivory", "col_temple_gold", "col_peacock_teal", "col_emerald"),
            defaultCutId = BlouseCutStyle.BOAT_THREE_QUARTER.id,
            linkedDrapeStyleId = "drape_nivi"
        ),
        RegionalSareeWeave(
            id = "weave_kasavu",
            name = "Balaramapuram Kasavu",
            region = "Thiruvananthapuram, Kerala",
            stateCluster = "South India",
            weaveCraftSummary = "Unbleached organic cotton anchored with radiant 24K kara gold tissue border bands.",
            primaryColorHex = 0xFFFAF6EEL,
            zariAccentHex = 0xFFD4A83BL,
            imageRes = R.drawable.img_prod_kurta_ivory,
            idealFabricIds = listOf("fab_mangalgiri_handloom", "fab_chanderi_tissue", "fab_raw_silk"),
            idealBorderIds = listOf("bor_dual_tissue", "bor_temple_gopuram"),
            idealEmbroideryIds = listOf("emb_kasuti", "emb_aari_maggam", "emb_plain_selvedge"),
            recommendedColorIds = listOf("col_emerald", "col_temple_gold", "col_indigo_cobalt", "col_sindoor"),
            defaultCutId = BlouseCutStyle.SLEEVELESS_MODERN.id,
            linkedDrapeStyleId = "drape_nivi"
        )
    )

    val fabrics: List<BlouseFabricOption> = listOf(
        BlouseFabricOption(
            id = "fab_raw_silk",
            name = "Matka Raw Silk",
            weaveOrigin = "Bhagalpur & Murshidabad",
            breathabilityNote = "Crisp organic slub texture that holds heavy zardozi cleanly",
            baseCostInr = 2800L,
            craftDays = 4,
            textureStyle = BlouseTextureStyle.RAW_SLUB,
            isHandloom = true
        ),
        BlouseFabricOption(
            id = "fab_katan_silk",
            name = "Katan Mulberry Silk",
            weaveOrigin = "Varanasi Loom Cluster",
            breathabilityNote = "Lustrous two-ply pure silk for heirloom bridal finishes",
            baseCostInr = 3600L,
            craftDays = 4,
            textureStyle = BlouseTextureStyle.KATAN_LUSTRE,
            isHandloom = true
        ),
        BlouseFabricOption(
            id = "fab_chanderi_tissue",
            name = "Chanderi Silk-Cotton",
            weaveOrigin = "Chanderi, Madhya Pradesh",
            breathabilityNote = "Featherlight sheer warmth ideal for humid daytime rituals",
            baseCostInr = 2600L,
            craftDays = 3,
            textureStyle = BlouseTextureStyle.CHANDERI_SHEER,
            isHandloom = true
        ),
        BlouseFabricOption(
            id = "fab_kanjeevaram_brocade",
            name = "Korvai Silk Brocade",
            weaveOrigin = "Kanchipuram Guild",
            breathabilityNote = "Rich self-jacquard silk mirroring temple zari weight",
            baseCostInr = 4400L,
            craftDays = 5,
            textureStyle = BlouseTextureStyle.BROCADE_JACQUARD,
            isHandloom = true
        ),
        BlouseFabricOption(
            id = "fab_khun_cotton",
            name = "Ilkal Khun Handloom",
            weaveOrigin = "Bagalkot, North Karnataka",
            breathabilityNote = "Iconic geometric check cotton-silk built for Nauvari poise",
            baseCostInr = 2200L,
            craftDays = 3,
            textureStyle = BlouseTextureStyle.KHUN_GEOMETRIC,
            isHandloom = true
        ),
        BlouseFabricOption(
            id = "fab_mangalgiri_handloom",
            name = "Mangalgiri Cotton-Silk",
            weaveOrigin = "Guntur Handloom",
            breathabilityNote = "Airy handspun comfort suited for Bengali & Kasavu weaves",
            baseCostInr = 2100L,
            craftDays = 3,
            textureStyle = BlouseTextureStyle.HANDLOOM_WEAVE,
            isHandloom = true
        )
    )

    val colorSwatches: List<BlouseColorSwatch> = listOf(
        BlouseColorSwatch("col_emerald", "Paithani Emerald", 0xFF174A38L, "Jewel Contrast"),
        BlouseColorSwatch("col_sindoor", "Sindoor Vermilion", 0xFFB83A2DL, "Ceremonial Red"),
        BlouseColorSwatch("col_temple_gold", "Antique Zari Gold", 0xFFC8A24CL, "Luminous Metallic"),
        BlouseColorSwatch("col_ivory", "Warm Tussar Ivory", 0xFFF3ECE0L, "Quiet Heritage"),
        BlouseColorSwatch("col_maroon_wine", "Patan Wine Maroon", 0xFF641D2CL, "Deep Regal"),
        BlouseColorSwatch("col_indigo_cobalt", "Royal Indigo", 0xFF1E3A6EL, "Artisan Blue"),
        BlouseColorSwatch("col_peacock_teal", "Kanchipuram Teal", 0xFF1B5B5EL, "Temple Accent"),
        BlouseColorSwatch("col_obsidian", "Charcoal Obsidian", 0xFF1F1E24L, "Editorial Dark")
    )

    val embroideryOptions: List<BlouseEmbroideryOption> = listOf(
        BlouseEmbroideryOption(
            id = "emb_aari_maggam",
            name = "Aari & Temple Maggam",
            craftRegion = "Kanchipuram & Hyderabad",
            motifSummary = "Fine chain-stitch kasab, pearl seed clusters & temple kalash along sleeves",
            addOnCostInr = 3400L,
            addOnDays = 5,
            motifStyle = EmbroideryMotifStyle.AARI_MAGGAM
        ),
        BlouseEmbroideryOption(
            id = "emb_zardozi",
            name = "Zardozi & Dabka",
            craftRegion = "Lucknow & Varanasi",
            motifSummary = "Coiled gold bullion thread & antique nakshi framing deep neckline",
            addOnCostInr = 4200L,
            addOnDays = 6,
            motifStyle = EmbroideryMotifStyle.ZARDOZI_COIL
        ),
        BlouseEmbroideryOption(
            id = "emb_kasuti",
            name = "Kasuti Geometric Stitch",
            craftRegion = "Dharwad, Karnataka",
            motifSummary = "Reversible hand-counted folk geometry with lotus & gopura diamonds",
            addOnCostInr = 1900L,
            addOnDays = 4,
            motifStyle = EmbroideryMotifStyle.KASUTI_GEOMETRIC
        ),
        BlouseEmbroideryOption(
            id = "emb_kantha",
            name = "Kantha Running Floral",
            craftRegion = "Shantiniketan, Bengal",
            motifSummary = "Delicate rippling hand-stitch motifs echoing jamdani heirloom stories",
            addOnCostInr = 1750L,
            addOnDays = 4,
            motifStyle = EmbroideryMotifStyle.KANTHA_STITCH
        ),
        BlouseEmbroideryOption(
            id = "emb_gota_patti",
            name = "Gota Patti & Marori",
            craftRegion = "Jaipur & Patan",
            motifSummary = "Hand-cut metallic ribbon petals shimmering cleanly over raw silk",
            addOnCostInr = 2600L,
            addOnDays = 4,
            motifStyle = EmbroideryMotifStyle.GOTA_PATTI
        ),
        BlouseEmbroideryOption(
            id = "emb_plain_selvedge",
            name = "Clean Unembellished Weave",
            craftRegion = "Tailored Atelier Seam",
            motifSummary = "Zero surface work—lets your saree weave & handloom cuff border command attention",
            addOnCostInr = 0L,
            addOnDays = 0,
            motifStyle = EmbroideryMotifStyle.MINIMAL_SELVEDGE
        )
    )

    val borderOptions: List<HandloomBorderOption> = listOf(
        HandloomBorderOption(
            id = "bor_temple_gopuram",
            name = "Temple Gopuram Zari",
            loomCluster = "Kanchipuram Korvai",
            borderDetail = "Serrated gold temple spire band stitched neatly on elbow cuffs",
            addOnCostInr = 1400L,
            pattern = HandloomBorderPattern.TEMPLE_GOPURAM,
            borderToneHex = 0xFFD4AF37L
        ),
        HandloomBorderOption(
            id = "bor_peacock_lotus",
            name = "Paithani Bangadi-Mor",
            loomCluster = "Yeola Handloom",
            borderDetail = "Oblique woven peacock & lotus medallion band on sleeve & waist",
            addOnCostInr = 1800L,
            pattern = HandloomBorderPattern.PEACOCK_LOTUS,
            borderToneHex = 0xFFE0B44CL
        ),
        HandloomBorderOption(
            id = "bor_meenakari_floral",
            name = "Banarasi Meenakari Kadwa",
            loomCluster = "Varanasi Guild",
            borderDetail = "Jewel-toned silk floral vine framed by antique zari borders",
            addOnCostInr = 1650L,
            pattern = HandloomBorderPattern.MEENAKARI_FLORAL,
            borderToneHex = 0xFFD4AF37L
        ),
        HandloomBorderOption(
            id = "bor_kalka_paisley",
            name = "Garad Kalka Paisley",
            loomCluster = "Murshidabad Bengal",
            borderDetail = "Crisp crimson-gold paisley selvedge framing cuff & collar edge",
            addOnCostInr = 1150L,
            pattern = HandloomBorderPattern.KALKA_PAISLEY,
            borderToneHex = 0xFFB83A2DL
        ),
        HandloomBorderOption(
            id = "bor_dual_tissue",
            name = "Kasavu Dual Tissue Band",
            loomCluster = "Balaramapuram & Chanderi",
            borderDetail = "Twin parallel 24K zari tissue bands for luminous understated elegance",
            addOnCostInr = 950L,
            pattern = HandloomBorderPattern.DUAL_TISSUE_STRIPE,
            borderToneHex = 0xFFD9AE48L
        ),
        HandloomBorderOption(
            id = "bor_concealed_piping",
            name = "Hand-Rolled Contrast Piping",
            loomCluster = "Bespoke Atelier Finish",
            borderDetail = "Slender silk cord piping with handcrafted zari tassel dori",
            addOnCostInr = 550L,
            pattern = HandloomBorderPattern.CONCEALED_PIPING,
            borderToneHex = 0xFFC8A24CL
        )
    )

    fun defaultSelectionForWeave(weaveId: String = sareeWeaves.first().id): BlouseAtelierSelection {
        val weave = sareeWeaves.firstOrNull { it.id == weaveId } ?: sareeWeaves.first()
        val fabric = fabrics.firstOrNull { it.id == weave.idealFabricIds.firstOrNull() } ?: fabrics.first()
        val color = colorSwatches.firstOrNull { it.id == weave.recommendedColorIds.firstOrNull() } ?: colorSwatches.first()
        val embroidery = embroideryOptions.firstOrNull { it.id == weave.idealEmbroideryIds.firstOrNull() } ?: embroideryOptions.first()
        val border = borderOptions.firstOrNull { it.id == weave.idealBorderIds.firstOrNull() } ?: borderOptions.first()
        val cut = BlouseCutStyle.fromId(weave.defaultCutId)
        return BlouseAtelierSelection(
            weave = weave,
            fabric = fabric,
            color = color,
            embroidery = embroidery,
            border = border,
            cut = cut
        )
    }

    fun matchWeaveForGarment(garment: Garment): RegionalSareeWeave {
        val hay = "${garment.name} ${garment.subcategory} ${garment.fabric} ${garment.pattern}".lowercase()
        return when {
            hay.contains("kanjeevaram") || hay.contains("kanchi") || hay.contains("korvai") ->
                sareeWeaves.first { it.id == "weave_kanjeevaram" }
            hay.contains("banarasi") || hay.contains("kadwa") || hay.contains("katan") ->
                sareeWeaves.first { it.id == "weave_banarasi" }
            hay.contains("paithani") || hay.contains("nauvari") || hay.contains("ilkal") || hay.contains("khun") ->
                sareeWeaves.first { it.id == "weave_paithani" }
            hay.contains("garad") || hay.contains("jamdani") || hay.contains("bengali") || hay.contains("baluchari") || hay.contains("tant") ->
                sareeWeaves.first { it.id == "weave_bengali_garad" }
            hay.contains("patola") || hay.contains("bandhani") || hay.contains("gharchola") ->
                sareeWeaves.first { it.id == "weave_patola" }
            hay.contains("kasavu") || hay.contains("kerala") ->
                sareeWeaves.first { it.id == "weave_kasavu" }
            hay.contains("chanderi") ->
                sareeWeaves.first { it.id == "weave_chanderi" }
            else -> sareeWeaves.first()
        }
    }

    fun buildTailorSpecShareText(
        selection: BlouseAtelierSelection,
        aiDesignTitle: String? = null,
        aiCraftNote: String? = null
    ): String = buildString {
        appendLine("ZARI BESPOKE BLOUSE SPECIFICATION")
        if (!aiDesignTitle.isNullOrBlank()) {
            appendLine("Atelier Concept: $aiDesignTitle")
        }
        appendLine("Paired Saree Weave: ${selection.weave.name} (${selection.weave.region})")
        appendLine("Base Fabric: ${selection.fabric.name} — ${selection.fabric.weaveOrigin}")
        appendLine("Dye Shade: ${selection.color.name} (${selection.color.toneLabel})")
        appendLine("Handloom Border: ${selection.border.name} (${selection.border.loomCluster})")
        appendLine("Embroidery Craft: ${selection.embroidery.name} (${selection.embroidery.craftRegion})")
        appendLine("Silhouette Cut: ${selection.cut.label} · ${selection.cut.sleeveLabel}")
        appendLine("Tailoring Estimate: ₹${selection.estimatedCostInr} · ${selection.estimatedArtisanDays} artisan days")
        if (!aiCraftNote.isNullOrBlank()) {
            appendLine("AI Master Stylist Note: $aiCraftNote")
        }
    }
}
