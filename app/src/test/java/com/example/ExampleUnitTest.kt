package com.example

import com.example.core.AppLanguage
import com.example.core.localizedCopy
import com.example.data.model.BlouseCustomizerCatalog
import com.example.data.model.BlouseCutStyle
import com.example.data.model.CatalogData
import com.example.data.model.DrapeVisualDiagramType
import com.example.data.model.FestiveCalendarCatalog
import com.example.data.model.FestiveEventCategory
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.LookbookData
import com.example.data.model.MarketplaceCategory
import com.example.data.model.SareeDrapeGuideData
import com.example.data.model.SmartBuyVerdict
import com.example.data.model.TraditionOutfitData
import com.example.data.model.TraditionRegionGroup
import com.example.data.model.UserProfile
import com.example.data.model.WearStyleCategory
import com.example.domain.OutfitEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.system.measureNanoTime

class ExampleUnitTest {

    @Test
    fun `daily recommendations exclude laundry and archived garments`() {
        val capsule = CatalogData.starterCapsuleGarments("u1").map { g ->
            if (g.category == GarmentCategory.ETHNIC.label) g.copy(inLaundry = true) else g
        }
        val profile = UserProfile(userId = "u1", preferredName = "Aarav", climateCity = "Bengaluru")
        val outfits = OutfitEngine.generateDailyRecommendations(capsule, profile)

        assertTrue("Expected at least one recommendation", outfits.isNotEmpty())
        val ethnicId = capsule.first { it.inLaundry }.id
        assertTrue(
            "Laundry item must not appear in recommended outfits",
            outfits.none { ethnicId in it.garmentIds }
        )
    }

    @Test
    fun `smart buy detects duplicate white shirt and rewards missing categories`() {
        val wardrobe = listOf(
            Garment(
                id = "g_shirt",
                name = "Crisp Off-White Mandarin Shirt",
                category = GarmentCategory.TOPS.label,
                color = "Off-White",
                colorHex = 0xFFFCFBF8L,
                occasions = listOf("Office", "Interview")
            ),
            Garment(
                id = "g_trouser",
                name = "Navy Tailored Trousers",
                category = GarmentCategory.BOTTOMS.label,
                color = "Navy",
                colorHex = 0xFF1F2D42L,
                occasions = listOf("Office", "Interview")
            )
        )
        val mandarinProduct = CatalogData.products.first { it.id == "prod_mandarin_shirt" }
        val loaferProduct = CatalogData.products.first { it.id == "prod_penny_loafer" }

        val dupAnalysis = OutfitEngine.analyzeSmartBuy(mandarinProduct, wardrobe, null)
        assertNotNull("Similar off-white top should trigger duplicate alert", dupAnalysis.duplicateWarning)

        val gapAnalysis = OutfitEngine.analyzeSmartBuy(loaferProduct, wardrobe, null)
        assertNull("Missing footwear category should not be flagged as duplicate", gapAnalysis.duplicateWarning)
        assertNotNull("Missing footwear category should report gap fill", gapAnalysis.fillsGapMessage)
        assertTrue(gapAnalysis.utilityScore > dupAnalysis.utilityScore)
    }

    @Test
    fun `smart buy classifies redundant top with low utility as SKIP_DUPLICATE`() {
        val wardrobe = listOf(
            Garment(
                id = "g_shirt_white",
                name = "White Mandarin Shirt",
                category = GarmentCategory.TOPS.label,
                color = "Off-White",
                colorHex = 0xFFFCFBF8L,
                occasions = listOf("Work")
            )
        )
        val mandarinProduct = CatalogData.products.first { it.id == "prod_mandarin_shirt" }
        val analysis = OutfitEngine.analyzeSmartBuy(mandarinProduct, wardrobe, null)
        assertEquals(SmartBuyVerdict.SKIP_DUPLICATE, analysis.verdict)
    }

    @Test
    fun `swapPieceInOutfit replaces target piece with clean alternative`() {
        val baseTop = Garment(id = "t1", name = "Ivory Kurta", category = GarmentCategory.ETHNIC.label, color = "Ivory")
        val altTop = Garment(id = "t2", name = "Sage Linen Shirt", category = GarmentCategory.TOPS.label, color = "Sage")
        val laundryTop = Garment(id = "t3", name = "Dirty Shirt", category = GarmentCategory.TOPS.label, inLaundry = true)
        val bottom = Garment(id = "b1", name = "Navy Chinos", category = GarmentCategory.BOTTOMS.label, color = "Navy")

        val capsule = listOf(baseTop, altTop, laundryTop, bottom)
        val profile = UserProfile(userId = "u1", preferredName = "Diya")
        val outfit = OutfitEngine.generateDailyRecommendations(capsule, profile).first()

        val swapped = OutfitEngine.swapPieceInOutfit(outfit, baseTop, capsule)
        assertNotNull(swapped)
        assertTrue(altTop.id in swapped!!.garmentIds)
        assertTrue(laundryTop.id !in swapped.garmentIds)
        assertNotEquals(outfit.garmentIds, swapped.garmentIds)
    }

    @Test
    fun `outfitsForGarment generates multi-piece looks featuring target garment`() {
        val capsule = CatalogData.starterCapsuleGarments("u1")
        val target = capsule.first()
        val looks = OutfitEngine.outfitsForGarment(target, capsule)
        assertTrue("Expected at least one outfit look for capsule piece", looks.isNotEmpty())
        assertTrue("Every suggested look must include target garment", looks.all { target.id in it.garmentIds })
    }

    @Test
    fun `outfitsForGarment pairs Dresses and Sets with outerwear and footwear instead of tops and bottoms`() {
        val capsule = CatalogData.starterCapsuleGarments("u1")
        val dress = Garment(
            id = "demo_silk_dress",
            name = "Emerald Silk Midi Dress",
            category = GarmentCategory.SETS.label,
            subcategory = "Midi Dress",
            color = "Emerald",
            fabric = "Silk Satin",
            occasions = listOf("Dinner", "Festive")
        )
        val all = listOf(dress) + capsule
        val looks = OutfitEngine.outfitsForGarment(dress, all)
        assertTrue("Expected dress pairings", looks.isNotEmpty())
        val pairedCategories = looks.flatMap { it.garmentIds }
            .filter { it != dress.id }
            .mapNotNull { id -> all.firstOrNull { it.id == id }?.category }
        assertTrue("Dress pairings should not include Bottoms", GarmentCategory.BOTTOMS.label !in pairedCategories)
        assertTrue("Dress pairings should not include Tops", GarmentCategory.TOPS.label !in pairedCategories)
    }

    @Test
    fun `selectRelevantWardrobeSubset prioritizes clean matching garments under max limit`() {
        val bigWardrobe = (1..30).map { i ->
            Garment(
                id = "g_$i",
                name = if (i == 24) "Royal Wedding Velvet Bandhgala" else "Everyday Cotton Tee $i",
                category = if (i == 24) GarmentCategory.OUTERWEAR.label else GarmentCategory.TOPS.label,
                occasions = if (i == 24) listOf("Wedding", "Festive") else listOf("Casual"),
                inLaundry = i % 5 == 0
            )
        }
        val subset = OutfitEngine.selectRelevantWardrobeSubset("Outfit for a wedding ceremony", bigWardrobe, maxItems = 18)
        assertEquals(18, subset.size)
        assertTrue("Wedding prompt must surface clean Wedding velvet piece", subset.any { it.id == "g_24" })
    }

    @Test
    fun `analytics computes wardrobe value average cpw and pricedGarmentsCount`() {
        val garments = listOf(
            Garment(id = "1", name = "Kurta", category = "Ethnic", priceInr = 4000L, wearCount = 4L),
            Garment(id = "2", name = "Sneaker", category = "Footwear", priceInr = 6000L, wearCount = 6L),
            Garment(id = "3", name = "Unworn Jacket", category = "Outerwear", priceInr = 0L, wearCount = 0L)
        )
        val summary = OutfitEngine.computeAnalytics(garments)
        assertEquals(3, summary.totalGarments)
        assertEquals(2, summary.pricedGarmentsCount)
        assertEquals(10000L, summary.totalWardrobeValueInr)
        assertEquals(1000L, summary.averageCostPerWearInr)
        assertEquals("Sneaker", summary.mostWornGarment?.name)
        assertEquals(1, summary.unwornGemsCount)
    }

    @Test
    fun `seller comparison picks lowest total payable including shipping`() {
        val jutti = CatalogData.products.first { it.id == "prod_zari_jutti" }
        val variant = jutti.variants.first()
        val lowest = variant.lowestPriceOffer
        assertNotNull(lowest)
        assertEquals("off_j2", lowest?.offerId) // 3290 + 120 = 3410 < 3450
        assertEquals(3410L, lowest?.totalPayableInr)
    }

    @Test
    fun `localized strings support English Hindi and Telugu`() {
        AppLanguage.entries.forEach { lang ->
            val copy = localizedCopy(lang)
            assertTrue(copy.navToday.isNotBlank())
            assertTrue(copy.navWardrobe.isNotBlank())
            assertTrue(copy.navAiSaathi.isNotBlank())
            assertTrue(copy.navDiscover.isNotBlank())
            assertTrue(copy.navYou.isNotBlank())
        }
    }

    @Test
    fun `benchmark outfit and smart buy engine stays under 250ms for 100 iterations`() {
        val capsule = CatalogData.starterCapsuleGarments("u_bench")
        val largeWardrobe = (1..4).flatMap { batch ->
            capsule.map { it.copy(id = "${it.id}_$batch") }
        }
        val profile = UserProfile(userId = "u_bench", preferredName = "Kavya", aesthetics = listOf("Quiet Luxury", "Heritage Ethnic"))

        // Warm-up
        OutfitEngine.generateDailyRecommendations(largeWardrobe, profile)
        CatalogData.products.forEach { OutfitEngine.analyzeSmartBuy(it, largeWardrobe, profile) }

        val elapsedNs = measureNanoTime {
            repeat(100) {
                OutfitEngine.generateDailyRecommendations(largeWardrobe, profile)
                CatalogData.products.forEach { prod ->
                    OutfitEngine.analyzeSmartBuy(prod, largeWardrobe, profile)
                }
            }
        }
        val elapsedMs = elapsedNs / 1_000_000.0
        println("BENCHMARK: 100x OutfitEngine + 10-product SmartBuy over ${largeWardrobe.size} garments took ${"%.2f".format(elapsedMs)} ms")
        assertTrue("Expected < 250ms for 100 iterations, was $elapsedMs ms", elapsedMs < 250.0)
    }

    @Test
    fun `lookbook spreads reference valid catalog products, resolve indices, and build share captions`() {
        val spreads = LookbookData.spreads
        assertEquals(5, spreads.size)
        val catalogById = CatalogData.products.associateBy { it.id }

        spreads.forEach { spread ->
            assertTrue(spread.title.isNotBlank())
            assertTrue(spread.artisanGuild.isNotBlank())
            assertTrue(spread.craftRegion.isNotBlank())
            assertTrue(spread.featuredProductIds.isNotEmpty())
            spread.featuredProductIds.forEach { pid ->
                assertNotNull("Featured product $pid missing from CatalogData", catalogById[pid])
            }
            assertEquals(
                spread.id,
                spreads[LookbookData.indexForId(spread.id)].id
            )
        }
        assertEquals(0, LookbookData.indexForId("non_existent_spread"))

        val banarasi = spreads.first { it.id == "spread_banarasi" }
        val featured = banarasi.featuredProductIds.mapNotNull { catalogById[it] }
        val caption = LookbookData.buildShareCaption(banarasi, featured)
        assertTrue(caption.contains("ZARI MONOGRAPH · SPREAD 02"))
        assertTrue(caption.contains(banarasi.title))
        assertTrue(caption.contains(banarasi.craftRegion))
        assertTrue(caption.contains(featured.first().name))
    }

    @Test
    fun `indian-first ordering puts ethnic and regional traditions before western and other`() {
        assertEquals(GarmentCategory.ETHNIC, GarmentCategory.entries.first())
        assertEquals(GarmentCategory.SETS, GarmentCategory.entries[1])
        assertEquals(WearStyleCategory.ETHNIC, WearStyleCategory.entries.first())
        assertEquals(WearStyleCategory.FUSION, WearStyleCategory.entries[1])
        assertEquals(WearStyleCategory.WESTERN, WearStyleCategory.entries.last())

        val marketCats = MarketplaceCategory.entries
        assertEquals(MarketplaceCategory.ALL, marketCats.first())
        assertEquals(MarketplaceCategory.ETHNIC, marketCats[1])
        assertEquals(MarketplaceCategory.INDO_WESTERN, marketCats[2])

        val traditionOutfits = TraditionOutfitData.outfits
        val firstContemporaryIndex = traditionOutfits.indexOfFirst {
            it.regionGroup == TraditionRegionGroup.GLOBAL_CONTEMPORARY
        }
        assertTrue("Expected Indian outfits before Contemporary & Other", firstContemporaryIndex >= 8)
        assertEquals(TraditionRegionGroup.NORTH_INDIAN, traditionOutfits.first().regionGroup)

        val starter = CatalogData.starterCapsuleGarments("u_indian")
        val daily = OutfitEngine.generateDailyRecommendations(
            garments = starter,
            profile = UserProfile(userId = "u_indian", preferredName = "Aarav")
        )
        assertTrue(daily.isNotEmpty())
        assertEquals("Festive & Indo-Western", daily.first().occasion)
    }

    @Test
    fun `wardrobe gap report identifies covered and missing categories and laundry blocks`() {
        val sparseWardrobe = listOf(
            Garment(id = "k1", name = "Ivory Chanderi Kurta", category = GarmentCategory.ETHNIC.label),
            Garment(id = "t1", name = "Mandarin Shirt", category = GarmentCategory.TOPS.label, inLaundry = true),
            Garment(id = "b1", name = "Navy Trousers", category = GarmentCategory.BOTTOMS.label)
        )
        val report = OutfitEngine.computeWardrobeGaps(sparseWardrobe)
        assertTrue(GarmentCategory.ETHNIC in report.coveredCategories)
        assertTrue(GarmentCategory.BOTTOMS in report.coveredCategories)
        assertTrue(GarmentCategory.TOPS !in report.coveredCategories)
        assertEquals(1, report.laundryBlockedCount)

        val missingCategories = report.missingItems.map { it.category }
        assertTrue(GarmentCategory.TOPS in missingCategories)
        assertTrue(GarmentCategory.FOOTWEAR in missingCategories)
        assertTrue(GarmentCategory.ACCESSORIES in missingCategories)
        assertTrue(GarmentCategory.SETS in missingCategories)

        val topsGap = report.missingItems.first { it.category == GarmentCategory.TOPS }
        assertTrue(topsGap.laundryBlockedOnly)
    }

    @Test
    fun `inspired tradition outfit matching maps clean owned pieces without duplicating and flags missing items`() {
        val chanderiLook = TraditionOutfitData.outfits.first { it.id == "trad_chanderi_puja" }
        val starter = CatalogData.starterCapsuleGarments("guest")
        val match = OutfitEngine.matchInspiredOutfitToWardrobe(chanderiLook, starter)

        val matchedValues = match.matchedGarmentsByRole.values.toList()
        assertTrue(matchedValues.isNotEmpty())
        assertEquals(matchedValues.size, matchedValues.distinctBy { it.id }.size)
        // Starter capsule has Ethnic, Outerwear, Bottoms, Footwear, Tops, not Accessories
        assertTrue(
            "Accessories should be identified as missing from starter capsule",
            match.missingPieces.any { it.category == GarmentCategory.ACCESSORIES }
        )
    }

    @Test
    fun `catalog exposes dedicated artisan jhumka potli and mojri craft pieces`() {
        val ids = CatalogData.products.associateBy { it.id }
        val jhumka = ids["prod_kundan_jhumka"]
        val potli = ids["prod_zari_potli"]
        val mojri = ids["prod_marori_mojri"]

        assertNotNull(jhumka)
        assertNotNull(potli)
        assertNotNull(mojri)
        assertEquals(MarketplaceCategory.JEWELRY, jhumka?.category)
        assertEquals(MarketplaceCategory.BAGS, potli?.category)
        assertEquals(MarketplaceCategory.FOOTWEAR, mojri?.category)
        assertTrue(jhumka?.variants?.all { it.lowestPriceOffer != null } == true)
        assertTrue(potli?.variants?.all { it.lowestPriceOffer != null } == true)
        assertTrue(mojri?.variants?.all { it.lowestPriceOffer != null } == true)
    }

    @Test
    fun `accessory matching engine adapts finishes to palette and links owned pieces when available`() {
        val kurta = Garment(
            id = "e_kurta",
            name = "Crimson Banarasi Kurta",
            category = GarmentCategory.ETHNIC.label,
            color = "Crimson",
            fabric = "Banarasi Silk",
            occasions = listOf("Festive & Puja")
        )
        val indigoShirt = Garment(
            id = "w_indigo",
            name = "Indigo Khadi Overshirt",
            category = GarmentCategory.TOPS.label,
            color = "Indigo",
            fabric = "Khadi Linen",
            occasions = listOf("Smart Casual")
        )
        val ownedJhumka = Garment(
            id = "own_jhumka",
            name = "Antique Temple Jhumkas",
            category = GarmentCategory.ACCESSORIES.label,
            subcategory = "Jhumkas",
            color = "Antique Gold"
        )
        val ownedMojri = Garment(
            id = "own_mojri",
            name = "Marori Gold Mojris",
            category = GarmentCategory.FOOTWEAR.label,
            subcategory = "Mojris",
            color = "Cognac"
        )

        val crimsonPlan = OutfitEngine.recommendAccessoriesForOutfit(
            outfitId = "o_crimson",
            outfitTitle = "Crimson Festive Kurta",
            occasion = "Festive & Puja",
            baseGarments = listOf(kurta),
            wardrobe = listOf(kurta, ownedJhumka, ownedMojri)
        )
        assertTrue(crimsonPlan.jhumkaMatch.recommendedTitle.contains("Kundan", ignoreCase = true))
        assertTrue(crimsonPlan.potliMatch.recommendedTitle.contains("Emerald Velvet", ignoreCase = true))
        assertTrue(crimsonPlan.mojriMatch.recommendedTitle.contains("Marori", ignoreCase = true))
        assertEquals("own_jhumka", crimsonPlan.jhumkaMatch.ownedGarment?.id)
        assertNull(crimsonPlan.potliMatch.ownedGarment)
        assertEquals("own_mojri", crimsonPlan.mojriMatch.ownedGarment?.id)
        assertTrue(crimsonPlan.harmonyScore in 90..100)

        val indigoPlan = OutfitEngine.recommendAccessoriesForOutfit(
            outfitId = "o_indigo",
            outfitTitle = "Indigo Evening Look",
            occasion = "Dinner",
            baseGarments = listOf(indigoShirt),
            wardrobe = listOf(indigoShirt)
        )
        assertTrue(indigoPlan.jhumkaMatch.recommendedTitle.contains("Silver", ignoreCase = true))
        assertNull(indigoPlan.jhumkaMatch.ownedGarment)
    }

    @Test
    fun `buildAccessoryPairingPlans prioritizes Indian ethnic outfits first from starter capsule`() {
        val starter = CatalogData.starterCapsuleGarments("guest")
        val daily = OutfitEngine.generateDailyRecommendations(
            garments = starter,
            profile = UserProfile(userId = "guest", preferredName = "Aarav")
        )
        val plans = OutfitEngine.buildAccessoryPairingPlans(
            savedOutfits = emptyList(),
            dailyRecommendations = daily,
            wardrobe = starter
        )
        assertTrue("Expected non-empty accessory pairing plans", plans.isNotEmpty())
        assertEquals(WearStyleCategory.ETHNIC.label, plans.first().wearStyleLabel)
    }

    @Test
    fun `analyzeOutfitCostAndProvenance computes cost breakdown craft origins and eco index`() {
        val starter = CatalogData.starterCapsuleGarments("guest").associateBy { it.id }
        val outfitPieces = listOf(
            starter.getValue("demo_kurta_ivory"),
            starter.getValue("demo_bandhgala_ivory"),
            starter.getValue("demo_trouser_navy"),
            starter.getValue("demo_loafer_cognac")
        )

        val summary = OutfitEngine.analyzeOutfitCostAndProvenance(outfitPieces)
        assertEquals(37440L, summary.costEstimate.totalEstimatedInr)
        assertEquals(3744L, summary.projectedCostPerWear10xInr)
        assertEquals(4, summary.pieceDetails.size)
        assertTrue(summary.artisanPieceCount >= 1)
        assertTrue(summary.directToConsumerCount >= 2)
        assertTrue(summary.averageEcoScore in 50..100)
        assertTrue("Expected Chanderi craft origin", summary.craftRegions.any { it.contains("Chanderi", ignoreCase = true) })
        assertTrue("Expected Jodhpur tailoring origin", summary.craftRegions.any { it.contains("Jodhpur", ignoreCase = true) })
        assertTrue(summary.provenanceNarrative.contains("artisan clusters"))

        val emptySummary = OutfitEngine.analyzeOutfitCostAndProvenance(emptyList())
        assertEquals(0L, emptySummary.costEstimate.totalEstimatedInr)
        assertEquals(0, emptySummary.artisanPieceCount)
        assertTrue(emptySummary.pieceDetails.isEmpty())
    }

    @Test
    fun `festive calendar catalog and suggestion engine curate looks for Indian weddings and festivals`() {
        val events = FestiveCalendarCatalog.upcomingEvents()
        assertTrue(events.any { it.category == FestiveEventCategory.WEDDING_FUNCTION })
        assertTrue(events.any { it.category == FestiveEventCategory.CULTURAL_FESTIVAL })

        val diwali = events.first { it.id == "fest_diwali_taash" }
        val starter = CatalogData.starterCapsuleGarments("guest").map { garment ->
            if (garment.category == GarmentCategory.OUTERWEAR.label) garment.copy(inLaundry = true) else garment
        }
        val suggestion = OutfitEngine.suggestWardrobeForFestiveEvent(diwali, starter)

        assertTrue("Expected ready wardrobe pieces for Diwali", suggestion.matchedGarments.isNotEmpty())
        assertTrue(
            "Expected laundry-blocked Bandhgala to be flagged when no clean outerwear is ready",
            suggestion.laundryBlockedMatches.any { it.id == "demo_bandhgala_ivory" }
        )
        assertTrue(
            "Starter capsule lacks Accessories so Accessories should be marked missing",
            GarmentCategory.ACCESSORIES in suggestion.missingCategories
        )
        assertTrue("Expected catalog product completions", suggestion.recommendedCatalogPieces.isNotEmpty())
        assertTrue(suggestion.readinessPercent in 20..100)
        assertTrue(suggestion.curatedOutfit.garmentIds.isNotEmpty())

        val weddingSuite = FestiveCalendarCatalog.buildCustomWeddingSuiteEvents(
            celebrationTitle = "Meera & Arjun",
            weddingDateKey = "2026-12-26"
        )
        assertEquals(4, weddingSuite.size)
        assertEquals("2026-12-24", weddingSuite[0].dateKey)
        assertEquals("2026-12-25", weddingSuite[1].dateKey)
        assertEquals("2026-12-26", weddingSuite[2].dateKey)
        assertEquals("2026-12-27", weddingSuite[3].dateKey)
        assertTrue(weddingSuite.all { it.category == FestiveEventCategory.WEDDING_FUNCTION })
    }

    @Test
    fun `saree drape guide defines Bengali Maharashtrian Nauvari Nivi and Gujarati visual steps`() {
        val styles = SareeDrapeGuideData.styles
        val catalogById = CatalogData.products.associateBy { it.id }

        assertTrue(styles.any { it.id == "drape_bengali" && it.name.contains("Bengali") })
        assertTrue(styles.any { it.id == "drape_nauvari" && it.name.contains("Nauvari") })
        assertTrue(styles.any { it.id == "drape_nivi" && it.name.contains("Nivi") })
        assertTrue(styles.any { it.id == "drape_gujarati" && it.name.contains("Gujarati") })

        styles.forEach { style ->
            assertTrue("Expected at least 5 steps for ${style.name}", style.steps.size >= 5)
            assertTrue(style.illustrationRes != 0)
            assertTrue(style.idealFabrics.isNotEmpty())
            style.steps.forEachIndexed { idx, step ->
                assertEquals(idx + 1, step.stepNumber)
                assertTrue(step.title.isNotBlank())
                assertTrue(step.instruction.isNotBlank())
                assertTrue(step.visualCue.isNotBlank())
                assertTrue(step.pinOrFoldTip.isNotBlank())
            }
            style.matchedCatalogProductIds.forEach { pid ->
                assertNotNull("Catalog product $pid missing for ${style.name}", catalogById[pid])
            }
        }

        val bengali = styles.first { it.id == "drape_bengali" }
        assertTrue(bengali.steps.any { it.diagramType == DrapeVisualDiagramType.BOX_PLEATS })
        assertTrue(bengali.steps.any { it.diagramType == DrapeVisualDiagramType.ATPORE_SHOULDER_KEY })

        val nauvari = styles.first { it.id == "drape_nauvari" }
        assertTrue(nauvari.sareeLength.contains("9 Yards"))
        assertTrue(nauvari.steps.any { it.diagramType == DrapeVisualDiagramType.KACHCHA_TUCK })
    }

    @Test
    fun `blouse customizer matches regional saree weaves with handloom borders embroidery and tailor specs`() {
        val weaves = BlouseCustomizerCatalog.sareeWeaves
        assertTrue(weaves.size >= 7)

        weaves.forEach { weave ->
            val selection = BlouseCustomizerCatalog.defaultSelectionForWeave(weave.id)
            assertTrue("Default pair should match handloom border for ${weave.name}", selection.isHandloomBorderMatch)
            assertTrue("Default pair should match fabric for ${weave.name}", selection.isFabricMatch)
            assertTrue("Default harmony should be >= 90 for ${weave.name}", selection.harmonyScore >= 90)
            assertTrue(selection.estimatedCostInr >= 2000L)
            assertTrue(selection.estimatedArtisanDays >= 3)
        }

        val paithaniGarment = Garment(
            id = "saree_1",
            name = "Emerald Paithani Nauvari Saree",
            category = GarmentCategory.SETS.label,
            fabric = "Yeola Paithani Silk",
            pattern = "Peacock Zari Border"
        )
        val matchedWeave = BlouseCustomizerCatalog.matchWeaveForGarment(paithaniGarment)
        assertEquals("weave_paithani", matchedWeave.id)

        val defaultPaithani = BlouseCustomizerCatalog.defaultSelectionForWeave("weave_paithani")
        val nonMatchingBorder = BlouseCustomizerCatalog.borderOptions.first { it.id == "bor_kalka_paisley" }
        val experimental = defaultPaithani.copy(
            border = nonMatchingBorder,
            cut = BlouseCutStyle.HIGH_COLLAR
        )
        assertTrue(!experimental.isHandloomBorderMatch)
        assertTrue(defaultPaithani.harmonyScore > experimental.harmonyScore)

        val shareSpec = BlouseCustomizerCatalog.buildTailorSpecShareText(
            selection = defaultPaithani,
            aiDesignTitle = "Yeola Emerald Heritage",
            aiCraftNote = "Balanced Kasuti over Khun loom"
        )
        assertTrue(shareSpec.contains("Paithani Yeola Silk"))
        assertTrue(shareSpec.contains("Yeola Emerald Heritage"))
        assertTrue(shareSpec.contains(defaultPaithani.border.name))
    }

    @Test
    fun `category wear and festive suitability metrics score ethnic wear higher for festive and normalize wear index`() {
        val garments = listOf(
            Garment(
                id = "g_eth_1",
                name = "Chanderi Zari Kurta",
                category = GarmentCategory.ETHNIC.label,
                fabric = "Chanderi Silk",
                occasions = listOf("Festive", "Wedding"),
                wearCount = 5L
            ),
            Garment(
                id = "g_top_1",
                name = "Giza Mandarin Shirt",
                category = GarmentCategory.TOPS.label,
                fabric = "Giza Cotton",
                occasions = listOf("Office", "Everyday"),
                wearCount = 20L
            ),
            Garment(
                id = "g_top_arch",
                name = "Archived Tee",
                category = GarmentCategory.TOPS.label,
                fabric = "Cotton",
                occasions = listOf("Casual"),
                wearCount = 50L,
                archived = true
            )
        )

        val metrics = OutfitEngine.computeCategoryWearFestiveMetrics(garments)
        assertEquals(2, metrics.size)

        val ethnic = metrics.first { it.category == GarmentCategory.ETHNIC.label }
        val tops = metrics.first { it.category == GarmentCategory.TOPS.label }

        assertEquals(1, ethnic.itemCount)
        assertEquals(5L, ethnic.totalWears)
        assertEquals(100, ethnic.festiveSuitabilityScore)
        assertEquals(1, ethnic.festiveReadyCount)
        assertEquals(25, ethnic.wearFrequencyIndex)

        assertEquals(1, tops.itemCount)
        assertEquals(20L, tops.totalWears)
        assertEquals(100, tops.wearFrequencyIndex)
        assertTrue(
            "Ethnic Chanderi kurta must score higher in festive suitability than everyday cotton shirt",
            ethnic.festiveSuitabilityScore > tops.festiveSuitabilityScore
        )
        assertTrue(OutfitEngine.computeCategoryWearFestiveMetrics(emptyList()).isEmpty())
    }

    @Test
    fun `category wear and festive metrics split festive vs everyday wears and surface unworn tiers`() {
        val bandhgala = Garment(
            id = "ow_1",
            name = "Raw Silk Ivory Bandhgala",
            category = GarmentCategory.OUTERWEAR.label,
            fabric = "Tussar Raw Silk",
            occasions = listOf("Wedding", "Festive", "Formal"),
            wearCount = 12L
        )
        val overshirt = Garment(
            id = "ow_2",
            name = "Indigo Khadi Overshirt",
            category = GarmentCategory.OUTERWEAR.label,
            fabric = "Handspun Khadi",
            occasions = listOf("Everyday", "Travel"),
            wearCount = 8L
        )
        val unwornJhumkas = Garment(
            id = "acc_1",
            name = "Kundan Chandbali Jhumkas",
            category = GarmentCategory.ACCESSORIES.label,
            fabric = "Gold Plated Brass",
            occasions = listOf("Wedding", "Sangeet"),
            wearCount = 0L
        )

        assertTrue(OutfitEngine.garmentFestiveSuitabilityScore(bandhgala) >= 75)
        assertTrue(OutfitEngine.garmentFestiveSuitabilityScore(overshirt) < 55)
        assertTrue(OutfitEngine.garmentFestiveSuitabilityScore(unwornJhumkas) >= 75)

        val summary = OutfitEngine.computeAnalytics(listOf(overshirt, unwornJhumkas, bandhgala))
        val metrics = summary.categoryWearFestiveMetrics
        assertEquals(2, metrics.size)
        // Canonical Indian-first order places Outerwear before Accessories
        assertEquals(GarmentCategory.OUTERWEAR.label, metrics[0].category)
        assertEquals(GarmentCategory.ACCESSORIES.label, metrics[1].category)

        val outerwear = metrics[0]
        assertEquals(2, outerwear.itemCount)
        assertEquals(20L, outerwear.totalWears)
        assertEquals(10.0f, outerwear.averageWears, 0.01f)
        assertEquals(1, outerwear.festiveReadyCount)
        assertEquals(12L, outerwear.festiveWears)
        assertEquals(8L, outerwear.everydayWears)
        assertEquals(0, outerwear.unwornCount)
        assertEquals(100, outerwear.wearFrequencyIndex)
        assertEquals("High Rotation", outerwear.wearTierLabel)
        assertEquals("Raw Silk Ivory Bandhgala", outerwear.highlightPieceName)

        val accessories = metrics[1]
        assertEquals(0L, accessories.totalWears)
        assertEquals(0, accessories.wearFrequencyIndex)
        assertEquals(1, accessories.unwornCount)
        assertEquals("Unworn", accessories.wearTierLabel)
        assertEquals("Celebration Ready", accessories.festiveTierLabel)
        assertEquals(1, accessories.festiveReadyCount)
    }
}


