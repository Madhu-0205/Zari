package com.example

import com.example.core.AppLanguage
import com.example.core.localizedCopy
import com.example.data.model.CatalogData
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.SmartBuyVerdict
import com.example.data.model.UserProfile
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
}
