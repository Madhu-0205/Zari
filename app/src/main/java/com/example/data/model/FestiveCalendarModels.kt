package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class FestiveEventCategory(val label: String, val eyebrow: String) {
    WEDDING_FUNCTION("Indian Weddings", "WEDDING CEREMONY"),
    CULTURAL_FESTIVAL("Cultural Festivals", "CULTURAL FESTIVAL")
}

data class FestiveCalendarEvent(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: FestiveEventCategory,
    val dateKey: String,
    val monthDayLabel: String,
    val regionOrTradition: String,
    val dressCodeLabel: String,
    val craftSuggestion: String,
    val recommendedColors: List<Pair<String, Long>>,
    val preferredWearStyle: WearStyleCategory,
    val keywordHints: List<String>,
    val suggestedProductIds: List<String>,
    val stylingTip: String,
    val culturalRegion: CulturalRegion = CulturalRegion.PAN_INDIA
)

data class FestiveWardrobeSuggestion(
    val event: FestiveCalendarEvent,
    val matchedGarments: List<Garment>,
    val laundryBlockedMatches: List<Garment>,
    val missingCategories: List<GarmentCategory>,
    val recommendedCatalogPieces: List<CanonicalProduct>,
    val readinessPercent: Int,
    val curatedTitle: String,
    val curatedExplanation: String,
    val curatedOutfit: SavedOutfit
)

object FestiveCalendarCatalog {

    private fun dateKeyOffsetDays(daysFromToday: Int, anchorDate: Date = Date()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance().apply {
            time = anchorDate
            add(Calendar.DAY_OF_YEAR, daysFromToday)
        }
        return fmt.format(cal.time)
    }

    private fun formatShortDayLabel(dateKey: String): String {
        val parsed = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey) }.getOrNull()
        return if (parsed != null) {
            SimpleDateFormat("dd MMM", Locale.US).format(parsed)
        } else {
            dateKey
        }
    }

    /**
     * Generates upcoming Indian wedding rituals & cultural festival dates anchored smoothly
     * from the current calendar date so upcoming celebrations appear on the monthly grid
     * alongside major seasonal festivals across the Indian year.
     */
    fun upcomingEvents(anchorDate: Date = Date()): List<FestiveCalendarEvent> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance().apply { time = anchorDate }
        val year = cal.get(Calendar.YEAR)

        fun futureOrNextYear(monthZeroBased: Int, dayOfMonth: Int): String {
            val candidate = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, monthZeroBased)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }
            val todayMidnight = Calendar.getInstance().apply {
                time = anchorDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }
            if (candidate.before(todayMidnight)) {
                candidate.add(Calendar.YEAR, 1)
            }
            return fmt.format(candidate.time)
        }

        val haldiDate = dateKeyOffsetDays(4, anchorDate)
        val sangeetDate = dateKeyOffsetDays(5, anchorDate)
        val baraatDate = dateKeyOffsetDays(6, anchorDate)
        val receptionDate = dateKeyOffsetDays(8, anchorDate)

        val sankrantiDate = futureOrNextYear(Calendar.JANUARY, 14)
        val lohriDate = futureOrNextYear(Calendar.JANUARY, 13)
        val vasantDate = futureOrNextYear(Calendar.JANUARY, 23)
        val holiDate = futureOrNextYear(Calendar.MARCH, 4)
        val eidDate = futureOrNextYear(Calendar.MARCH, 20)
        val ugadiDate = futureOrNextYear(Calendar.MARCH, 29)
        val gudiPadwaDate = futureOrNextYear(Calendar.MARCH, 30)
        val onamDate = futureOrNextYear(Calendar.AUGUST, 26)
        val ganeshDate = futureOrNextYear(Calendar.SEPTEMBER, 14)
        val navratriDate = futureOrNextYear(Calendar.OCTOBER, 12)
        val durgaPujaDate = futureOrNextYear(Calendar.OCTOBER, 18)
        val diwaliDate = futureOrNextYear(Calendar.NOVEMBER, 8)

        val raw = listOf(
            FestiveCalendarEvent(
                id = "fest_wedding_haldi",
                title = "Haldi Courtyard Morning",
                subtitle = "Sunlit turmeric & marigold ceremony",
                category = FestiveEventCategory.WEDDING_FUNCTION,
                dateKey = haldiDate,
                monthDayLabel = formatShortDayLabel(haldiDate),
                regionOrTradition = "Pan-Indian Wedding Ritual",
                dressCodeLabel = "Breathable Ivory & Haldi Gold",
                craftSuggestion = "Chanderi Cotton Silk Kurta or Handloom Dress with floral/pearl drops",
                recommendedColors = listOf("Warm Ivory" to 0xFFF7F5F0L, "Marigold Gold" to 0xFFC8A24CL),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("kurta", "chanderi", "ivory", "cotton", "haldi", "puja", "festive", "jutti"),
                suggestedProductIds = listOf("prod_chanderi_kurta", "prod_kundan_jhumka", "prod_zari_jutti"),
                stylingTip = "Choose airy natural handlooms like Chanderi or Kota cotton that wash effortlessly after haldi."
            ),
            FestiveCalendarEvent(
                id = "fest_wedding_sangeet",
                title = "Sangeet & Cocktail Evening",
                subtitle = "Starlit music, choreography & celebration",
                category = FestiveEventCategory.WEDDING_FUNCTION,
                dateKey = sangeetDate,
                monthDayLabel = formatShortDayLabel(sangeetDate),
                regionOrTradition = "Royal Rajasthani / Indo-Western",
                dressCodeLabel = "Indigo, Ivory Bandhgala & Zari Shine",
                craftSuggestion = "Tussar Raw Silk Bandhgala or Indigo Velvet silhouette with Zardozi Potli",
                recommendedColors = listOf("Midnight Navy" to 0xFF1F2D42L, "Zari Gold" to 0xFFC8A24CL),
                preferredWearStyle = WearStyleCategory.FUSION,
                keywordHints = listOf("bandhgala", "sangeet", "wedding", "indigo", "silk", "trouser", "potli", "mojri"),
                suggestedProductIds = listOf("prod_bandhgala_ivory", "prod_zari_potli", "prod_marori_mojri"),
                stylingTip = "Structured Bandhgalas paired with cushioned Jodhpur Mojris keep you sharp from cocktails to late-night garba."
            ),
            FestiveCalendarEvent(
                id = "fest_wedding_baraat",
                title = "Wedding Pheras & Baraat",
                subtitle = "Sacred daytime-to-dusk heritage ceremony",
                category = FestiveEventCategory.WEDDING_FUNCTION,
                dateKey = baraatDate,
                monthDayLabel = formatShortDayLabel(baraatDate),
                regionOrTradition = "Banarasi & Kanjeevaram Heritage",
                dressCodeLabel = "Heirloom Silk, Zari & Kundan Polki",
                craftSuggestion = "Handwoven Silk Saree, Sherwani or Layered Kurta-Bandhgala with Kundan Jhumkas",
                recommendedColors = listOf("Vermilion Red" to 0xFFB83A2DL, "Warm Ivory" to 0xFFF7F5F0L, "Antique Gold" to 0xFFC8A24CL),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("wedding", "banarasi", "saree", "kurta", "bandhgala", "festive", "jhumka", "mojri"),
                suggestedProductIds = listOf("prod_bridal_saree", "prod_kundan_jhumka", "prod_marori_mojri"),
                stylingTip = "Anchor heirloom silk weaves with one statement metal tone—22k Kundan Polki and marori leather."
            ),
            FestiveCalendarEvent(
                id = "fest_wedding_reception",
                title = "Grand Wedding Reception",
                subtitle = "Candlelit evening banquet & portraits",
                category = FestiveEventCategory.WEDDING_FUNCTION,
                dateKey = receptionDate,
                monthDayLabel = formatShortDayLabel(receptionDate),
                regionOrTradition = "Contemporary Indian Couture",
                dressCodeLabel = "Formal Black-Tie Indo-Western",
                craftSuggestion = "Tailored Bandhgala or Structured Blazer with Silk Trouser & Burnished Loafers/Mojris",
                recommendedColors = listOf("Charcoal Slate" to 0xFF363938L, "Emerald Silk" to 0xFF174A38L),
                preferredWearStyle = WearStyleCategory.FUSION,
                keywordHints = listOf("formal", "reception", "dinner", "bandhgala", "blazer", "trouser", "loafer", "potli"),
                suggestedProductIds = listOf("prod_bandhgala_ivory", "prod_penny_loafer", "prod_zari_potli"),
                stylingTip = "Keep lines architectural and let a textured Zardozi potli or brushed steel chronograph add quiet luxury."
            ),
            FestiveCalendarEvent(
                id = "fest_makar_sankranti",
                title = "Makar Sankranti & Pongal",
                subtitle = "Harvest sun, rooftop kites & morning aarti",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = sankrantiDate,
                monthDayLabel = formatShortDayLabel(sankrantiDate),
                regionOrTradition = "Gujarat, Maharashtra & Tamil Nadu",
                dressCodeLabel = "Sunlit Ivory, Saffron & Handloom Silk",
                craftSuggestion = "Handwoven Chanderi Kurta or Kasavu-style drape with Juttis",
                recommendedColors = listOf("Warm Ivory" to 0xFFF7F5F0L, "Harvest Gold" to 0xFFC8A24CL),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("kurta", "chanderi", "puja", "festive", "saree", "jutti", "ivory"),
                suggestedProductIds = listOf("prod_chanderi_kurta", "prod_zari_jutti", "prod_kundan_jhumka"),
                stylingTip = "Morning terrace celebrations call for breathable natural fibers and flat cushioned juttis."
            ),
            FestiveCalendarEvent(
                id = "fest_lohri_bonfire",
                title = "Lohri Evening Bonfire",
                subtitle = "Winter harvest warmth, dhol & folk music",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = lohriDate,
                monthDayLabel = formatShortDayLabel(lohriDate),
                regionOrTradition = "Punjab & North India",
                dressCodeLabel = "Warm Jewel Tones, Phulkari & Raw Silk",
                craftSuggestion = "Layered Kurta with Raw Silk Bandhgala or Phulkari Dupatta",
                recommendedColors = listOf("Vermilion Red" to 0xFFB83A2DL, "Antique Gold" to 0xFFC8A24CL),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("bandhgala", "velvet", "silk", "kurta", "festive", "dupatta", "mojri"),
                suggestedProductIds = listOf("prod_bandhgala_ivory", "prod_marori_mojri"),
                stylingTip = "Add a woven dupatta or structured wool/silk layer for crisp northern winter evenings.",
                culturalRegion = CulturalRegion.NORTH_INDIA
            ),
            FestiveCalendarEvent(
                id = "fest_vasant_panchami",
                title = "Vasant Panchami Puja",
                subtitle = "Spring Saraswati Vandana & music baithak",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = vasantDate,
                monthDayLabel = formatShortDayLabel(vasantDate),
                regionOrTradition = "Bengal & North Indian Tradition",
                dressCodeLabel = "Mustard, Warm Ivory & Zari Borders",
                craftSuggestion = "Ivory or Saffron Handloom Kurta with Temple Jhumkas",
                recommendedColors = listOf("Saffron Gold" to 0xFFD99B26L, "Warm Ivory" to 0xFFF7F5F0L),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("puja", "festive", "kurta", "chanderi", "saree", "jhumka"),
                suggestedProductIds = listOf("prod_chanderi_kurta", "prod_kundan_jhumka"),
                stylingTip = "Layer a woven stole or delicate pearl earrings to elevate simple cream handloom cotton-silk.",
                culturalRegion = CulturalRegion.EAST_INDIA
            ),
            FestiveCalendarEvent(
                id = "fest_holi_milan",
                title = "Holi Milan Courtyard",
                subtitle = "Phoolon ki Holi & festive afternoon feast",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = holiDate,
                monthDayLabel = formatShortDayLabel(holiDate),
                regionOrTradition = "Braj, Jaipur & Pan-India",
                dressCodeLabel = "Crisp White Khadi & Jewel Accents",
                craftSuggestion = "Giza Cotton Mandarin Shirt or Ivory Kurta with Indigo Khadi layer",
                recommendedColors = listOf("Off-White" to 0xFFFCFBF8L, "Natural Indigo" to 0xFF284366L),
                preferredWearStyle = WearStyleCategory.FUSION,
                keywordHints = listOf("shirt", "mandarin", "kurta", "khadi", "cotton", "indigo", "ivory"),
                suggestedProductIds = listOf("prod_mandarin_shirt", "prod_khadi_overshirt"),
                stylingTip = "Crisp breathable cotton-khadi resists heat while showcasing celebratory gulal and floral garlands."
            ),
            FestiveCalendarEvent(
                id = "fest_eid_dawat",
                title = "Eid-ul-Fitr Dawat",
                subtitle = "Moonlit hospitality & artisanal embroidery",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = eidDate,
                monthDayLabel = formatShortDayLabel(eidDate),
                regionOrTradition = "Lucknowi Chikankari & Zardozi",
                dressCodeLabel = "Ivory Chikankari & Emerald Velvet",
                craftSuggestion = "Tailored Ivory Kurta paired with Emerald Zardozi Potli & Marori Mojris",
                recommendedColors = listOf("Warm Ivory" to 0xFFF7F5F0L, "Emerald Silk" to 0xFF174A38L),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("kurta", "ivory", "festive", "potli", "mojri", "emerald", "bandhgala"),
                suggestedProductIds = listOf("prod_chanderi_kurta", "prod_zari_potli", "prod_marori_mojri"),
                stylingTip = "Pair tonal ivory embroidery with deep emerald velvet and burnished cognac leather for regal balance."
            ),
            FestiveCalendarEvent(
                id = "fest_ugadi_new_year",
                title = "Ugadi & Yugadi Morning",
                subtitle = "Deccan spring new year, mango torana & puja",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = ugadiDate,
                monthDayLabel = formatShortDayLabel(ugadiDate),
                regionOrTradition = "Karnataka, Telangana & Andhra Pradesh",
                dressCodeLabel = "Mysore Silk, Warm Gold & Breathable Cotton",
                craftSuggestion = "Handloom Silk Saree or Airy Chanderi Kurta with Antique Gold Jhumkas",
                recommendedColors = listOf("Warm Ivory" to 0xFFF7F5F0L, "Harvest Gold" to 0xFFC8A24CL),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("puja", "kurta", "saree", "silk", "chanderi", "cotton", "jhumka"),
                suggestedProductIds = listOf("prod_chanderi_kurta", "prod_kundan_jhumka"),
                stylingTip = "Choose light silk-cotton weaves to stay cool through sunlit morning rituals and family lunches.",
                culturalRegion = CulturalRegion.SOUTH_INDIA
            ),
            FestiveCalendarEvent(
                id = "fest_gudi_padwa",
                title = "Gudi Padwa Celebration",
                subtitle = "Maharashtrian new year & festive morning brunch",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = gudiPadwaDate,
                monthDayLabel = formatShortDayLabel(gudiPadwaDate),
                regionOrTradition = "Maharashtra & Konkan Heritage",
                dressCodeLabel = "Paithani Borders, Saffron & Crisp Kurta",
                craftSuggestion = "Silk Kurta or Festive Saree paired with Traditional Kolhapuri / Jutti",
                recommendedColors = listOf("Saffron Gold" to 0xFFD99B26L, "Emerald Silk" to 0xFF174A38L),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("saree", "kurta", "silk", "festive", "puja", "jutti", "emerald"),
                suggestedProductIds = listOf("prod_bridal_saree", "prod_zari_jutti"),
                stylingTip = "Rich jewel-toned borders shine in crisp morning light when anchored by warm ivory or saffron.",
                culturalRegion = CulturalRegion.WEST_INDIA
            ),
            FestiveCalendarEvent(
                id = "fest_onam_sadya",
                title = "Onam Sadya & Pookalam",
                subtitle = "Floral rangoli & Kerala Kasavu heritage",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = onamDate,
                monthDayLabel = formatShortDayLabel(onamDate),
                regionOrTradition = "Kerala Handloom Heritage",
                dressCodeLabel = "Unbleached Cream & Kasavu Gold",
                craftSuggestion = "Ivory Handloom Kurta or Kasavu-bordered ensemble with antique gold accents",
                recommendedColors = listOf("Kasavu Cream" to 0xFFF7F5F0L, "Antique Gold" to 0xFFC8A24CL),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("ivory", "cream", "kurta", "saree", "chanderi", "festive", "puja"),
                suggestedProductIds = listOf("prod_chanderi_kurta", "prod_kundan_jhumka"),
                stylingTip = "Keep accessories luminous and warm—temple gold jhumkas harmonize naturally with unbleached cotton.",
                culturalRegion = CulturalRegion.SOUTH_INDIA
            ),
            FestiveCalendarEvent(
                id = "fest_ganesh_chaturthi",
                title = "Ganesh Chaturthi Aarti",
                subtitle = "Coastal modak hospitality & community darshan",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = ganeshDate,
                monthDayLabel = formatShortDayLabel(ganeshDate),
                regionOrTradition = "Mumbai, Pune & West India",
                dressCodeLabel = "Monsoon-Safe Cotton-Silk & Festive Red",
                craftSuggestion = "Breathable Chanderi Kurta or Drape with easy-walk flats or juttis",
                recommendedColors = listOf("Vermilion Red" to 0xFFB83A2DL, "Marigold Gold" to 0xFFC8A24CL),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("puja", "festive", "kurta", "chanderi", "cotton", "saree", "jutti"),
                suggestedProductIds = listOf("prod_chanderi_kurta", "prod_zari_jutti"),
                stylingTip = "Late-monsoon humidity calls for airy weaves and practical footwear for pandal hopping.",
                culturalRegion = CulturalRegion.WEST_INDIA
            ),
            FestiveCalendarEvent(
                id = "fest_navratri_garba",
                title = "Navratri Garba Night",
                subtitle = "High-energy dandiya & mirror-work textiles",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = navratriDate,
                monthDayLabel = formatShortDayLabel(navratriDate),
                regionOrTradition = "Gujarat Bandhani & Kutch Craft",
                dressCodeLabel = "Kutch Indigo, Vermilion & Cushioned Juttis",
                craftSuggestion = "Handspun Kutch Khadi or Festive Ethnic silhouette with Zari Juttis",
                recommendedColors = listOf("Natural Indigo" to 0xFF284366L, "Vermilion" to 0xFFB83A2DL),
                preferredWearStyle = WearStyleCategory.FUSION,
                keywordHints = listOf("khadi", "indigo", "festive", "jutti", "mojri", "kurta", "potli"),
                suggestedProductIds = listOf("prod_khadi_overshirt", "prod_zari_jutti", "prod_zari_potli"),
                stylingTip = "Prioritize soft leather juttis or mojris and a hands-free drawstring potli so you can dance comfortably.",
                culturalRegion = CulturalRegion.WEST_INDIA
            ),
            FestiveCalendarEvent(
                id = "fest_durga_puja_ashtami",
                title = "Durga Puja Maha Ashtami",
                subtitle = "Pushpanjali morning, dhak & cultural adda",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = durgaPujaDate,
                monthDayLabel = formatShortDayLabel(durgaPujaDate),
                regionOrTradition = "Bengal Handloom & Jamdani",
                dressCodeLabel = "Lal-Paar Ivory, Crimson & Artisan Silk",
                craftSuggestion = "Ivory & Red Handloom Saree or Silk Kurta with Gold Jhumkas",
                recommendedColors = listOf("Warm Ivory" to 0xFFF7F5F0L, "Crimson Silk" to 0xFFB83A2DL),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("saree", "kurta", "silk", "puja", "festive", "ivory", "jhumka"),
                suggestedProductIds = listOf("prod_bridal_saree", "prod_kundan_jhumka"),
                stylingTip = "Red-bordered cream handlooms transition effortlessly from morning pushpanjali to evening pandal hopping.",
                culturalRegion = CulturalRegion.EAST_INDIA
            ),
            FestiveCalendarEvent(
                id = "fest_diwali_taash",
                title = "Diwali Puja & Taash Night",
                subtitle = "Lakshmi Aarti, diyas & festive hosting",
                category = FestiveEventCategory.CULTURAL_FESTIVAL,
                dateKey = diwaliDate,
                monthDayLabel = formatShortDayLabel(diwaliDate),
                regionOrTradition = "Varanasi Zari & Jaipur Craft",
                dressCodeLabel = "Silk Brocade, Raw Silk & Gold Jhumkas",
                craftSuggestion = "Raw Silk Bandhgala over Chanderi Kurta or Banarasi Drape with Kundan & Mojris",
                recommendedColors = listOf("Zari Gold" to 0xFFC8A24CL, "Crimson Silk" to 0xFFB83A2DL, "Midnight Navy" to 0xFF1F2D42L),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("diwali", "festive", "puja", "bandhgala", "kurta", "saree", "jhumka", "mojri", "potli"),
                suggestedProductIds = listOf("prod_bandhgala_ivory", "prod_bridal_saree", "prod_kundan_jhumka", "prod_marori_mojri"),
                stylingTip = "Combine rich silk textures for evening aarti with comfortable marori mojris for hosting late into the night."
            )
        )

        return raw.sortedBy { it.dateKey }
    }

    /**
     * Generates a coordinated 4-ritual Indian wedding schedule anchored on a user's wedding date
     * (Haldi -2d, Mehendi & Sangeet -1d, Wedding Pheras 0d, Reception +1d).
     */
    fun buildCustomWeddingSuiteEvents(
        celebrationTitle: String,
        weddingDateKey: String
    ): List<FestiveCalendarEvent> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val weddingDate = runCatching { fmt.parse(weddingDateKey) }.getOrNull() ?: Date()

        fun shifted(offset: Int): String {
            val cal = Calendar.getInstance().apply {
                time = weddingDate
                add(Calendar.DAY_OF_YEAR, offset)
            }
            return fmt.format(cal.time)
        }

        val cleanTitle = celebrationTitle.trim().ifBlank { "Family Wedding" }
        val haldiDate = shifted(-2)
        val sangeetDate = shifted(-1)
        val pherasDate = shifted(0)
        val receptionDate = shifted(1)

        return listOf(
            FestiveCalendarEvent(
                id = "custom_haldi_${pherasDate}",
                title = "$cleanTitle · Haldi",
                subtitle = "Morning turmeric & floral ceremony",
                category = FestiveEventCategory.WEDDING_FUNCTION,
                dateKey = haldiDate,
                monthDayLabel = formatShortDayLabel(haldiDate),
                regionOrTradition = "Custom Wedding Ceremony",
                dressCodeLabel = "Ivory & Marigold Handloom",
                craftSuggestion = "Chanderi Cotton Silk Kurta or Breezy Ethnic Set",
                recommendedColors = listOf("Warm Ivory" to 0xFFF7F5F0L, "Marigold" to 0xFFC8A24CL),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("kurta", "chanderi", "ivory", "festive", "puja"),
                suggestedProductIds = listOf("prod_chanderi_kurta", "prod_zari_jutti"),
                stylingTip = "Breathable Chanderi cotton-silk keeps you comfortable through morning outdoor rituals."
            ),
            FestiveCalendarEvent(
                id = "custom_sangeet_${pherasDate}",
                title = "$cleanTitle · Sangeet",
                subtitle = "Evening music, cocktails & dance",
                category = FestiveEventCategory.WEDDING_FUNCTION,
                dateKey = sangeetDate,
                monthDayLabel = formatShortDayLabel(sangeetDate),
                regionOrTradition = "Custom Wedding Ceremony",
                dressCodeLabel = "Indo-Western Velvet & Zari",
                craftSuggestion = "Bandhgala Jacket, Midnight Trousers & Zardozi Potli",
                recommendedColors = listOf("Midnight Navy" to 0xFF1F2D42L, "Emerald Silk" to 0xFF174A38L),
                preferredWearStyle = WearStyleCategory.FUSION,
                keywordHints = listOf("bandhgala", "sangeet", "wedding", "trouser", "potli", "mojri"),
                suggestedProductIds = listOf("prod_bandhgala_ivory", "prod_zari_potli"),
                stylingTip = "Statement third-piece layering adds camera-ready structure under stage lights."
            ),
            FestiveCalendarEvent(
                id = "custom_pheras_${pherasDate}",
                title = "$cleanTitle · Wedding Pheras",
                subtitle = "Main Baraat & sacred wedding ceremony",
                category = FestiveEventCategory.WEDDING_FUNCTION,
                dateKey = pherasDate,
                monthDayLabel = formatShortDayLabel(pherasDate),
                regionOrTradition = "Custom Wedding Ceremony",
                dressCodeLabel = "Heirloom Silk & Kundan Polki",
                craftSuggestion = "Full Heritage Ethnic Ensemble with Jhumkas & Marori Mojris",
                recommendedColors = listOf("Crimson" to 0xFFB83A2DL, "Antique Gold" to 0xFFC8A24CL),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("wedding", "bandhgala", "kurta", "saree", "jhumka", "mojri"),
                suggestedProductIds = listOf("prod_bridal_saree", "prod_kundan_jhumka", "prod_marori_mojri"),
                stylingTip = "Anchor the ceremony look with heritage weave + heirloom gold earrings & curved-toe mojris."
            ),
            FestiveCalendarEvent(
                id = "custom_reception_${pherasDate}",
                title = "$cleanTitle · Reception",
                subtitle = "Formal dinner & celebratory toast",
                category = FestiveEventCategory.WEDDING_FUNCTION,
                dateKey = receptionDate,
                monthDayLabel = formatShortDayLabel(receptionDate),
                regionOrTradition = "Custom Wedding Ceremony",
                dressCodeLabel = "Black-Tie Indian Tailoring",
                craftSuggestion = "Structured Blazer / Bandhgala, Tailored Trousers & Leather Footwear",
                recommendedColors = listOf("Charcoal" to 0xFF363938L, "Cognac" to 0xFF6B3E26L),
                preferredWearStyle = WearStyleCategory.FUSION,
                keywordHints = listOf("formal", "dinner", "wedding", "blazer", "bandhgala", "loafer"),
                suggestedProductIds = listOf("prod_linen_blazer", "prod_penny_loafer"),
                stylingTip = "Monochrome tailoring with burnished leather brings refined evening elegance."
            )
        )
    }
}
