package com.example.data.model

import androidx.annotation.DrawableRes

enum class MarketplaceCategory(val label: String) {
    ALL("All"),
    ETHNIC("Ethnic Wear"),
    INDO_WESTERN("Indo-Western"),
    CLOTHING("Clothing"),
    FOOTWEAR("Footwear"),
    JEWELRY("Jewelry"),
    BAGS("Bags"),
    WATCHES("Watches"),
    ACCESSORIES("Accessories"),
    SNEAKERS("Sneakers"),
    LUXURY("Luxury")
}

enum class ProductCondition(val label: String) {
    BRAND_NEW("Brand New"),
    DEADSTOCK("Deadstock Verified"),
    PRE_OWNED("Authenticated Pre-Owned")
}

data class SellerOffer(
    val offerId: String,
    val variantId: String,
    val sellerName: String,
    val basePriceInr: Long,
    val shippingFeeInr: Long,
    val deliveryDaysMin: Int,
    val deliveryDaysMax: Int,
    val inStock: Boolean,
    val sellerReliability: Double, // 0.0..5.0
    val authenticated: Boolean,
    val returnPolicy: String,
    val listingFreshness: String,
    val affiliateUrl: String,
    val sponsored: Boolean = false
) {
    val totalPayableInr: Long get() = basePriceInr + shippingFeeInr
}

data class ProductVariant(
    val variantId: String,
    val sizeLabel: String,
    val colorName: String,
    val colorHex: Long,
    val condition: ProductCondition,
    val offers: List<SellerOffer>
) {
    val lowestPriceOffer: SellerOffer?
        get() = offers.filter { it.inStock }.minByOrNull { it.totalPayableInr }

    val bestOverallOffer: SellerOffer?
        get() = offers.filter { it.inStock }.maxByOrNull { offer ->
            val priceScore = 100_000.0 / (offer.totalPayableInr.coerceAtLeast(1L))
            val reliabilityScore = offer.sellerReliability * 12.0
            val speedScore = (14 - offer.deliveryDaysMax).coerceAtLeast(0) * 2.5
            val authBonus = if (offer.authenticated) 15.0 else 0.0
            val organicBonus = if (offer.sponsored) 0.0 else 8.0
            priceScore + reliabilityScore + speedScore + authBonus + organicBonus
        }
}

data class PricePoint(
    val label: String,
    val priceInr: Long
)

data class CanonicalProduct(
    val id: String,
    val name: String,
    val brand: String,
    val verifiedBrand: Boolean,
    val category: MarketplaceCategory,
    val garmentCategoryMapping: GarmentCategory,
    val material: String,
    val description: String,
    val sizeGuide: String,
    val occasions: List<String>,
    val seasons: List<String>,
    val aesthetics: List<String>,
    @DrawableRes val imageRes: Int,
    val swatchColorHex: Long,
    val colorName: String,
    val variants: List<ProductVariant>,
    val priceHistory: List<PricePoint>,
    val isSustainable: Boolean = false,
    val isDirectToConsumer: Boolean = false,
    val isTrending: Boolean = false,
    val craftOrigin: String = "",
    val galleryRes: List<Int> = emptyList()
)

data class EditorialCollection(
    val id: String,
    val title: String,
    val subtitle: String,
    val tag: String,
    val reason: String,
    @DrawableRes val imageRes: Int,
    val targetCategory: MarketplaceCategory,
    val productIds: List<String>
)

enum class SmartBuyVerdict {
    WORTH_BUYING,
    CONSIDER_WAIT,
    SKIP_DUPLICATE
}

data class SmartBuyAnalysis(
    val product: CanonicalProduct,
    val compatibleGarments: List<Garment>,
    val unlockedOutfitsCount: Int,
    val fillsGapMessage: String?,
    val duplicateWarning: String?,
    val preferenceMatchReasons: List<String>,
    val utilityScore: Int, // 0..100
    val verdict: SmartBuyVerdict = SmartBuyVerdict.WORTH_BUYING,
    val verdictHeadline: String = "Worth Buying",
    val verdictDetail: String = ""
)

enum class CatalogSort {
    SMART_MATCH,
    PRICE_LOW_HIGH,
    PRICE_HIGH_LOW,
    ECO_RATING_HIGH_LOW
}
