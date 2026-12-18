package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.R

@Immutable
data class ArtisanLookbookSpread(
    val id: String,
    val spreadNumber: String,
    val chapterEyebrow: String,
    val title: String,
    val subtitle: String,
    val artisanGuild: String,
    val craftRegion: String,
    val weaveHours: String,
    val editorialStory: String,
    val craftMaterials: List<String>,
    @DrawableRes val imageRes: Int,
    val collectionId: String,
    val featuredProductIds: List<String>,
    val suggestedOccasion: String
)

object LookbookData {

    val spreads: List<ArtisanLookbookSpread> = listOf(
        ArtisanLookbookSpread(
            id = "spread_chanderi",
            spreadNumber = "01",
            chapterEyebrow = "CHANDERI SILK & ZARI",
            title = "Sunlit Looms of Chanderi",
            subtitle = "Translucent mulberry silk-cotton spun with antique metallic zari selvedges.",
            artisanGuild = "Anavila Loom Collective",
            craftRegion = "Chanderi, Madhya Pradesh",
            weaveHours = "140+ Loom Hours",
            editorialStory = "Woven on traditional pit looms using unbleached silk warps and hand-spun cotton weft, each Chanderi drape diffuses morning heat while holding a crisp architectural sheen.",
            craftMaterials = listOf("Chanderi Silk-Cotton", "Tested Spun Zari", "Botanical Ivory Dye"),
            imageRes = R.drawable.img_lookbook_chanderi,
            collectionId = "col_festive_heritage",
            featuredProductIds = listOf("prod_chanderi_kurta", "prod_zari_jutti"),
            suggestedOccasion = "Festive & Puja"
        ),
        ArtisanLookbookSpread(
            id = "spread_banarasi",
            spreadNumber = "02",
            chapterEyebrow = "BANARASI KATAN BROCADE",
            title = "Crimson & Kadwa Gold Drapes",
            subtitle = "Heirloom Varanasi katan silk brocaded motif by motif without floating back threads.",
            artisanGuild = "Ekaya Varanasi Guild",
            craftRegion = "Madanpura, Varanasi",
            weaveHours = "180+ Master Hours",
            editorialStory = "Each shikargah floral vine is interlocked on the loom using the centuries-old kadwa technique, giving the vermilion katan ground supple fluidity across evening sandstone steps.",
            craftMaterials = listOf("Pure Katan Silk", "Kadwa Gold Zari", "Natural Lac Vermilion"),
            imageRes = R.drawable.img_lookbook_banarasi,
            collectionId = "col_festive_heritage",
            featuredProductIds = listOf("prod_bridal_saree", "prod_zari_jutti", "prod_bandhgala_ivory"),
            suggestedOccasion = "Wedding & Sangeet"
        ),
        ArtisanLookbookSpread(
            id = "spread_jodhpur",
            spreadNumber = "03",
            chapterEyebrow = "JODHPUR TAILORING",
            title = "Architectural Ivory Bandhgala",
            subtitle = "Structured Rajasthani court silhouettes balanced for contemporary evening wear.",
            artisanGuild = "Raghavendra Studio",
            craftRegion = "Jodhpur, Rajasthan",
            weaveHours = "48 Hand-Finished Hours",
            editorialStory = "Cut from heavyweight unbleached Tussar raw silk and finished with concealed Bemberg cupro lining, the high-collar bandhgala bridges heritage ceremony and minimalist tailoring.",
            craftMaterials = listOf("Tussar Raw Silk", "Bemberg Cupro", "Hand-Pressed Horn Buttons"),
            imageRes = R.drawable.img_welcome_editorial,
            collectionId = "col_modern_office",
            featuredProductIds = listOf("prod_bandhgala_ivory", "prod_linen_blazer", "prod_mandarin_shirt"),
            suggestedOccasion = "Indo-Western"
        ),
        ArtisanLookbookSpread(
            id = "spread_khadi",
            spreadNumber = "04",
            chapterEyebrow = "KHADI & KALA COTTON",
            title = "Slow-Spun Indigo Craft",
            subtitle = "Rain-fed handspun khadi layered with vegetable-tanned leather and mojari craft.",
            artisanGuild = "Andamen & Artisan Clusters",
            craftRegion = "Kutch & Sabarmati",
            weaveHours = "95 Handspun Hours",
            editorialStory = "Dyed in fermented natural indigo vats, textured khadi weaves breathe effortlessly through humid Indian afternoons while pairing sharply with saddle-stitched leather staples.",
            craftMaterials = listOf("Handspun Khadi", "Organic Kala Cotton", "Natural Indigo Vat"),
            imageRes = R.drawable.img_lookbook_khadi_craft,
            collectionId = "col_artisan_d2c",
            featuredProductIds = listOf("prod_khadi_overshirt", "prod_crossbody_tan", "prod_comet_suede"),
            suggestedOccasion = "Casual & Campus"
        ),
        ArtisanLookbookSpread(
            id = "spread_atelier",
            spreadNumber = "05",
            chapterEyebrow = "ATELIER FINISHING",
            title = "Threadwork, Brass & Mojari",
            subtitle = "Tactile studio studies of raw silk bolts, metallic zari bobbins, and Patiala embroidery.",
            artisanGuild = "Zari Craft Collective",
            craftRegion = "Patiala & Jaipur",
            weaveHours = "65 Artisan Hours",
            editorialStory = "From spun metallic zari bobbins to hand-beaten brass shears and dabka-stitched leather, every finishing detail transforms daily dressing into deliberate archival craft.",
            craftMaterials = listOf("Spun Metallic Zari", "Vegetable-Tanned Hide", "Dabka Embroidery"),
            imageRes = R.drawable.img_zari_atelier,
            collectionId = "col_indian_street",
            featuredProductIds = listOf("prod_zari_jutti", "prod_penny_loafer", "prod_chronograph_steel"),
            suggestedOccasion = "Office & Interview"
        )
    )

    fun indexForId(spreadId: String?): Int {
        if (spreadId.isNullOrBlank()) return 0
        return spreads.indexOfFirst { it.id == spreadId }.takeIf { it >= 0 } ?: 0
    }

    fun buildShareCaption(
        spread: ArtisanLookbookSpread,
        featuredProducts: List<CanonicalProduct>
    ): String = buildString {
        appendLine("ZARI MONOGRAPH · SPREAD ${spread.spreadNumber}")
        appendLine("${spread.title} — ${spread.chapterEyebrow}")
        appendLine("${spread.artisanGuild} (${spread.craftRegion} · ${spread.weaveHours})")
        appendLine()
        appendLine(spread.editorialStory)
        if (featuredProducts.isNotEmpty()) {
            appendLine()
            appendLine("Featured Artisan Pieces:")
            featuredProducts.forEach { prod ->
                appendLine("• ${prod.name} by ${prod.brand} (${prod.craftOrigin.ifBlank { prod.material }})")
            }
        }
    }
}
