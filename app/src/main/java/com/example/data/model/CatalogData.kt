package com.example.data.model

import com.example.R

object CatalogData {

    val collections: List<EditorialCollection> = listOf(
        EditorialCollection(
            id = "col_festive_heritage",
            title = "Heritage Craft & Festive Layering",
            subtitle = "Handloom Chanderi, raw silk bandhgalas, and artisanal juttis",
            tag = "Wedding & Festive",
            reason = "Tailored for Indian weddings, sangeet evenings, and contemporary ethnic dressing",
            imageRes = R.drawable.img_hero_ethnic,
            targetCategory = MarketplaceCategory.ETHNIC,
            productIds = listOf("prod_chanderi_kurta", "prod_bridal_saree", "prod_zari_jutti", "prod_bandhgala_ivory")
        ),
        EditorialCollection(
            id = "col_indian_street",
            title = "Homegrown Streetwear & Sneakers",
            subtitle = "Khadi overshirts, suede court runners, and everyday carry",
            tag = "Streetwear & Sneakers",
            reason = "Balances breathable Indian weaves with verified sneaker & accessory drops",
            imageRes = R.drawable.img_discover_street,
            targetCategory = MarketplaceCategory.SNEAKERS,
            productIds = listOf("prod_comet_suede", "prod_khadi_overshirt", "prod_crossbody_tan", "prod_chronograph_steel")
        ),
        EditorialCollection(
            id = "col_modern_office",
            title = "Architectural Office & Interview Capsule",
            subtitle = "Breathable wool-linen tailoring, mandarin shirts, and penny loafers",
            tag = "Office & Minimalist",
            reason = "Designed for humid Indian commutes and boardroom clarity",
            imageRes = R.drawable.img_discover_office,
            targetCategory = MarketplaceCategory.CLOTHING,
            productIds = listOf("prod_linen_blazer", "prod_mandarin_shirt", "prod_penny_loafer", "prod_chronograph_steel")
        ),
        EditorialCollection(
            id = "col_artisan_d2c",
            title = "Artisan Crafts & Sustainable D2C",
            subtitle = "Handspun kala cotton, Chanderi looms, and vegetable-tanned crafts",
            tag = "Artisan & Eco D2C",
            reason = "Direct-to-consumer Indian ateliers preserving regional textiles and slow craft",
            imageRes = R.drawable.img_product_accessories,
            targetCategory = MarketplaceCategory.ALL,
            productIds = listOf("prod_chanderi_kurta", "prod_khadi_overshirt", "prod_zari_jutti", "prod_bridal_saree", "prod_crossbody_tan", "prod_mandarin_shirt")
        )
    )

    val products: List<CanonicalProduct> = listOf(
        CanonicalProduct(
            id = "prod_chanderi_kurta",
            name = "Ivory & Heritage Green Chanderi Kurta",
            brand = "Anavila Loom Collective",
            verifiedBrand = true,
            category = MarketplaceCategory.ETHNIC,
            garmentCategoryMapping = GarmentCategory.ETHNIC,
            material = "70% Chanderi Silk, 30% Organic Mulberry Cotton",
            description = "Handwoven Chanderi silk-cotton kurta with heritage green mandarin collar and subtle zari placket.",
            sizeGuide = "Chest: S 38\" · M 40\" · L 42\" · XL 44\". Relaxed festive drape.",
            occasions = listOf("Festive", "Wedding", "Puja", "Evening"),
            seasons = listOf("All-Season", "Summer", "Festive"),
            aesthetics = listOf("Heritage Ethnic", "Quiet Luxury", "Indo-Western"),
            imageRes = R.drawable.img_prod_kurta_ivory,
            swatchColorHex = 0xFF233D32L,
            colorName = "Ivory & Heritage Green",
            variants = listOf(
                ProductVariant(
                    variantId = "v_kurta_m",
                    sizeLabel = "M",
                    colorName = "Ivory & Heritage Green",
                    colorHex = 0xFF233D32L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_k1",
                            variantId = "v_kurta_m",
                            sellerName = "Ogaan Atelier",
                            basePriceInr = 6800L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 4,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "14-day size exchange",
                            listingFreshness = "Verified 18m ago",
                            affiliateUrl = "https://www.ogaan.com"
                        ),
                        SellerOffer(
                            offerId = "off_k2",
                            variantId = "v_kurta_m",
                            sellerName = "Pernia's Pop-Up",
                            basePriceInr = 6650L,
                            shippingFeeInr = 250L,
                            deliveryDaysMin = 4,
                            deliveryDaysMax = 6,
                            inStock = true,
                            sellerReliability = 4.6,
                            authenticated = true,
                            returnPolicy = "7-day store credit",
                            listingFreshness = "Verified 1h ago",
                            affiliateUrl = "https://www.perniaspopupshop.com"
                        )
                    )
                ),
                ProductVariant(
                    variantId = "v_kurta_l",
                    sizeLabel = "L",
                    colorName = "Ivory & Heritage Green",
                    colorHex = 0xFF233D32L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_k3",
                            variantId = "v_kurta_l",
                            sellerName = "Ogaan Atelier",
                            basePriceInr = 6800L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 4,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "14-day size exchange",
                            listingFreshness = "Verified 18m ago",
                            affiliateUrl = "https://www.ogaan.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 7400L),
                PricePoint("Oct", 7100L),
                PricePoint("Nov", 6950L),
                PricePoint("Dec", 6800L)
            ),
            isSustainable = true,
            isDirectToConsumer = true,
            isTrending = true,
            craftOrigin = "Chanderi Loom, MP",
            galleryRes = listOf(R.drawable.img_prod_kurta_ivory, R.drawable.img_hero_ethnic)
        ),
        CanonicalProduct(
            id = "prod_bandhgala_ivory",
            name = "Raw Silk Tailored Bandhgala Jacket",
            brand = "Raghavendra Studio",
            verifiedBrand = true,
            category = MarketplaceCategory.INDO_WESTERN,
            garmentCategoryMapping = GarmentCategory.OUTERWEAR,
            material = "100% Tussar Raw Silk with Bemberg Cupro Lining",
            description = "Structured contemporary Nehru bandhgala jacket engineered to layer cleanly over kurtas or crisp shirts.",
            sizeGuide = "Tailored Indian shoulder fit. Size up if layering over heavy kurtas.",
            occasions = listOf("Wedding", "Reception", "Formal", "Festive"),
            seasons = listOf("Winter", "Festive", "All-Season"),
            aesthetics = listOf("Indo-Western", "Quiet Luxury", "Editorial"),
            imageRes = R.drawable.img_prod_bandhgala_ivory,
            swatchColorHex = 0xFFF7F5F0L,
            colorName = "Warm Ivory",
            variants = listOf(
                ProductVariant(
                    variantId = "v_bandh_m",
                    sizeLabel = "38 / M",
                    colorName = "Warm Ivory",
                    colorHex = 0xFFF7F5F0L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_b1",
                            variantId = "v_bandh_m",
                            sellerName = "Tata CLiQ Luxury",
                            basePriceInr = 14900L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 3,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "15-day complimentary return",
                            listingFreshness = "Verified 10m ago",
                            affiliateUrl = "https://luxury.tatacliq.com"
                        ),
                        SellerOffer(
                            offerId = "off_b2",
                            variantId = "v_bandh_m",
                            sellerName = "Aza Fashions",
                            basePriceInr = 14500L,
                            shippingFeeInr = 350L,
                            deliveryDaysMin = 5,
                            deliveryDaysMax = 8,
                            inStock = true,
                            sellerReliability = 4.5,
                            authenticated = true,
                            returnPolicy = "Exchange only",
                            listingFreshness = "Verified 45m ago",
                            affiliateUrl = "https://www.azafashions.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 15900L),
                PricePoint("Oct", 15500L),
                PricePoint("Nov", 15200L),
                PricePoint("Dec", 14850L)
            ),
            isDirectToConsumer = true,
            isTrending = true,
            craftOrigin = "Jodhpur Tailoring",
            galleryRes = listOf(R.drawable.img_prod_bandhgala_ivory, R.drawable.img_hero_ethnic)
        ),
        CanonicalProduct(
            id = "prod_comet_suede",
            name = "Aeon Cream Suede Court Sneaker",
            brand = "Comet",
            verifiedBrand = true,
            category = MarketplaceCategory.SNEAKERS,
            garmentCategoryMapping = GarmentCategory.FOOTWEAR,
            material = "Full-Grain Calfskin Suede & Cushioned Natural Rubber Cup Sole",
            description = "Minimalist warm-cream court sneaker designed in India for all-day walking across streetwear and smart-casual looks.",
            sizeGuide = "True to UK sizing (UK 6 to UK 11).",
            occasions = listOf("College", "Casual", "Travel", "Smart Casual"),
            seasons = listOf("All-Season", "Summer", "Monsoon"),
            aesthetics = listOf("Streetwear", "Minimalist", "Campus"),
            imageRes = R.drawable.img_prod_sneaker,
            swatchColorHex = 0xFFE5E0D8L,
            colorName = "Cream Travertine",
            variants = listOf(
                ProductVariant(
                    variantId = "v_sneak_9",
                    sizeLabel = "UK 9",
                    colorName = "Cream Travertine",
                    colorHex = 0xFFE5E0D8L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_s1",
                            variantId = "v_sneak_9",
                            sellerName = "Comet Official",
                            basePriceInr = 4299L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 3,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "7-day free return & swap",
                            listingFreshness = "Verified 5m ago",
                            affiliateUrl = "https://www.wearcomet.com"
                        ),
                        SellerOffer(
                            offerId = "off_s2",
                            variantId = "v_sneak_9",
                            sellerName = "CrepDog Crew",
                            basePriceInr = 4150L,
                            shippingFeeInr = 250L,
                            deliveryDaysMin = 4,
                            deliveryDaysMax = 6,
                            inStock = true,
                            sellerReliability = 4.7,
                            authenticated = true,
                            returnPolicy = "Authentication guaranteed",
                            listingFreshness = "Verified 25m ago",
                            affiliateUrl = "https://www.crepdogcrew.com"
                        ),
                        SellerOffer(
                            offerId = "off_s3",
                            variantId = "v_sneak_9",
                            sellerName = "Mainstreet Market",
                            basePriceInr = 4450L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 3,
                            deliveryDaysMax = 5,
                            inStock = true,
                            sellerReliability = 4.5,
                            authenticated = true,
                            returnPolicy = "Store credit within 5 days",
                            listingFreshness = "Verified 1h ago",
                            affiliateUrl = "https://www.marketplace.mainstreet.co.in",
                            sponsored = true
                        )
                    )
                ),
                ProductVariant(
                    variantId = "v_sneak_7",
                    sizeLabel = "UK 7",
                    colorName = "Cream Travertine",
                    colorHex = 0xFFE5E0D8L,
                    condition = ProductCondition.DEADSTOCK,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_s4",
                            variantId = "v_sneak_7",
                            sellerName = "Comet Official",
                            basePriceInr = 4299L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 3,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "7-day free return & swap",
                            listingFreshness = "Verified 5m ago",
                            affiliateUrl = "https://www.wearcomet.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 4499L),
                PricePoint("Oct", 4499L),
                PricePoint("Nov", 4299L),
                PricePoint("Dec", 4299L)
            ),
            isDirectToConsumer = true,
            isTrending = true,
            craftOrigin = "Bengaluru D2C",
            galleryRes = listOf(R.drawable.img_prod_sneaker, R.drawable.img_product_accessories)
        ),
        CanonicalProduct(
            id = "prod_khadi_overshirt",
            name = "Handspun Indigo Khadi Overshirt",
            brand = "11.11 / Eleven Eleven",
            verifiedBrand = true,
            category = MarketplaceCategory.CLOTHING,
            garmentCategoryMapping = GarmentCategory.OUTERWEAR,
            material = "100% Handspun Kala Cotton Khadi, Natural Indigo Dye",
            description = "Relaxed boxy overshirt woven by Kutch artisans; works as a breathable third piece over tees or kurtas.",
            sizeGuide = "Relaxed unisex boxy silhouette.",
            occasions = listOf("College", "Travel", "Creative Work", "Casual"),
            seasons = listOf("All-Season", "Monsoon", "Winter"),
            aesthetics = listOf("Minimalist", "Sustainable", "Streetwear"),
            imageRes = R.drawable.img_discover_street,
            swatchColorHex = 0xFF284366L,
            colorName = "Natural Indigo",
            variants = listOf(
                ProductVariant(
                    variantId = "v_khadi_m",
                    sizeLabel = "M",
                    colorName = "Natural Indigo",
                    colorHex = 0xFF284366L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_kh1",
                            variantId = "v_khadi_m",
                            sellerName = "11.11 Atelier",
                            basePriceInr = 7800L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 3,
                            deliveryDaysMax = 5,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "14-day return",
                            listingFreshness = "Verified 30m ago",
                            affiliateUrl = "https://www.11-11.in"
                        ),
                        SellerOffer(
                            offerId = "off_kh2",
                            variantId = "v_khadi_m",
                            sellerName = "Jaypore Curated",
                            basePriceInr = 7550L,
                            shippingFeeInr = 199L,
                            deliveryDaysMin = 4,
                            deliveryDaysMax = 6,
                            inStock = true,
                            sellerReliability = 4.7,
                            authenticated = true,
                            returnPolicy = "10-day return",
                            listingFreshness = "Verified 2h ago",
                            affiliateUrl = "https://www.jaypore.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 8200L),
                PricePoint("Oct", 8000L),
                PricePoint("Nov", 7800L),
                PricePoint("Dec", 7749L)
            ),
            isSustainable = true,
            isDirectToConsumer = true,
            isTrending = true,
            craftOrigin = "Kutch Khadi Collective",
            galleryRes = listOf(R.drawable.img_discover_street, R.drawable.img_discover_office)
        ),
        CanonicalProduct(
            id = "prod_linen_blazer",
            name = "Charcoal Wool-Linen Architectural Blazer",
            brand = "Andamen",
            verifiedBrand = true,
            category = MarketplaceCategory.CLOTHING,
            garmentCategoryMapping = GarmentCategory.OUTERWEAR,
            material = "55% European Linen, 45% Merino Wool",
            description = "Half-canvassed lightweight blazer tailored for Indian office air-conditioning and warm outdoor commutes.",
            sizeGuide = "Slim-regular tailored shoulder.",
            occasions = listOf("Office", "Interview", "Formal", "Dinner"),
            seasons = listOf("All-Season", "Winter"),
            aesthetics = listOf("Minimalist", "Executive", "Quiet Luxury"),
            imageRes = R.drawable.img_prod_blazer_charcoal,
            swatchColorHex = 0xFF363938L,
            colorName = "Charcoal Slate",
            variants = listOf(
                ProductVariant(
                    variantId = "v_blazer_40",
                    sizeLabel = "40 / M",
                    colorName = "Charcoal Slate",
                    colorHex = 0xFF363938L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_bl1",
                            variantId = "v_blazer_40",
                            sellerName = "Andamen Official",
                            basePriceInr = 12990L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 4,
                            inStock = true,
                            sellerReliability = 4.8,
                            authenticated = true,
                            returnPolicy = "15-day return & alteration credit",
                            listingFreshness = "Verified 15m ago",
                            affiliateUrl = "https://www.andamen.com"
                        ),
                        SellerOffer(
                            offerId = "off_bl2",
                            variantId = "v_blazer_40",
                            sellerName = "Nykaa Man Luxury",
                            basePriceInr = 12490L,
                            shippingFeeInr = 150L,
                            deliveryDaysMin = 4,
                            deliveryDaysMax = 6,
                            inStock = true,
                            sellerReliability = 4.6,
                            authenticated = true,
                            returnPolicy = "10-day return",
                            listingFreshness = "Verified 1h ago",
                            affiliateUrl = "https://www.nykaaman.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 13990L),
                PricePoint("Oct", 13490L),
                PricePoint("Nov", 12990L),
                PricePoint("Dec", 12640L)
            ),
            isDirectToConsumer = true,
            craftOrigin = "Gurugram Atelier",
            galleryRes = listOf(R.drawable.img_prod_blazer_charcoal, R.drawable.img_discover_office)
        ),
        CanonicalProduct(
            id = "prod_zari_jutti",
            name = "Zari Embroidered Ivory Leather Jutti",
            brand = "Needledust",
            verifiedBrand = true,
            category = MarketplaceCategory.FOOTWEAR,
            garmentCategoryMapping = GarmentCategory.FOOTWEAR,
            material = "Vegetable-Tanned Leather Sole with Silk & Zari Embroidery",
            description = "Double-cushioned handcrafted Punjabi jutti built to pair with kurtas, sarees, lehengas, and cropped trousers.",
            sizeGuide = "Available in EU 36–43 / UK 3–9.",
            occasions = listOf("Wedding", "Festive", "Puja", "Sangeet"),
            seasons = listOf("All-Season", "Festive"),
            aesthetics = listOf("Heritage Ethnic", "Indo-Western"),
            imageRes = R.drawable.img_prod_jutti,
            swatchColorHex = 0xFFC5A477L,
            colorName = "Ivory & Antique Gold",
            variants = listOf(
                ProductVariant(
                    variantId = "v_jutti_7",
                    sizeLabel = "UK 7 / EU 40",
                    colorName = "Ivory & Antique Gold",
                    colorHex = 0xFFC5A477L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_j1",
                            variantId = "v_jutti_7",
                            sellerName = "Needledust Official",
                            basePriceInr = 3450L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 4,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "7-day size exchange",
                            listingFreshness = "Verified 20m ago",
                            affiliateUrl = "https://www.needledust.com"
                        ),
                        SellerOffer(
                            offerId = "off_j2",
                            variantId = "v_jutti_7",
                            sellerName = "Nykaa Fashion",
                            basePriceInr = 3290L,
                            shippingFeeInr = 120L,
                            deliveryDaysMin = 4,
                            deliveryDaysMax = 6,
                            inStock = true,
                            sellerReliability = 4.6,
                            authenticated = true,
                            returnPolicy = "7-day return",
                            listingFreshness = "Verified 50m ago",
                            affiliateUrl = "https://www.nykaafashion.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 3650L),
                PricePoint("Oct", 3650L),
                PricePoint("Nov", 3450L),
                PricePoint("Dec", 3410L)
            ),
            isSustainable = true,
            isDirectToConsumer = true,
            isTrending = true,
            craftOrigin = "Patiala & Delhi Karigars",
            galleryRes = listOf(R.drawable.img_prod_jutti, R.drawable.img_product_accessories)
        ),
        CanonicalProduct(
            id = "prod_bridal_saree",
            name = "Vermilion Organza & Zari Tissue Saree",
            brand = "Raw Mango",
            verifiedBrand = true,
            category = MarketplaceCategory.LUXURY,
            garmentCategoryMapping = GarmentCategory.SETS,
            material = "Handwoven Silk Organza & Zari Tissue",
            description = "Featherlight heirloom saree in vibrant vermilion with antique gold zari border; includes unstitched blouse piece.",
            sizeGuide = "5.5m saree + 0.9m blouse fabric.",
            occasions = listOf("Wedding", "Reception", "Festive"),
            seasons = listOf("Festive", "Winter", "All-Season"),
            aesthetics = listOf("Heritage Ethnic", "Luxury", "Editorial"),
            imageRes = R.drawable.img_prod_saree,
            swatchColorHex = 0xFFD94835L,
            colorName = "Vermilion Crimson",
            variants = listOf(
                ProductVariant(
                    variantId = "v_saree_free",
                    sizeLabel = "Free Size (5.5m)",
                    colorName = "Vermilion Crimson",
                    colorHex = 0xFFD94835L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_sr1",
                            variantId = "v_saree_free",
                            sellerName = "Raw Mango House",
                            basePriceInr = 28500L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 3,
                            deliveryDaysMax = 5,
                            inStock = true,
                            sellerReliability = 5.0,
                            authenticated = true,
                            returnPolicy = "Exchange within 7 days",
                            listingFreshness = "Verified 12m ago",
                            affiliateUrl = "https://www.rawmango.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 28500L),
                PricePoint("Oct", 28500L),
                PricePoint("Nov", 28500L),
                PricePoint("Dec", 28500L)
            ),
            isSustainable = true,
            isDirectToConsumer = true,
            isTrending = true,
            craftOrigin = "Varanasi & Chanderi",
            galleryRes = listOf(R.drawable.img_prod_saree, R.drawable.img_hero_ethnic)
        ),
        CanonicalProduct(
            id = "prod_crossbody_tan",
            name = "Saddle Tan Bridle Crossbody Bag",
            brand = "Nappa Dori",
            verifiedBrand = true,
            category = MarketplaceCategory.BAGS,
            garmentCategoryMapping = GarmentCategory.ACCESSORIES,
            material = "Full-Grain Vegetable-Tanned Harness Leather & Solid Brass",
            description = "Structured everyday messenger sling crafted in New Delhi with brushed brass buckle hardware.",
            sizeGuide = "24cm x 18cm x 7cm. Fits phone, sunglasses & passport.",
            occasions = listOf("Travel", "College", "Work", "Casual"),
            seasons = listOf("All-Season"),
            aesthetics = listOf("Minimalist", "Quiet Luxury", "Streetwear"),
            imageRes = R.drawable.img_prod_bag,
            swatchColorHex = 0xFF8C5832L,
            colorName = "Saddle Cognac",
            variants = listOf(
                ProductVariant(
                    variantId = "v_bag_os",
                    sizeLabel = "One Size",
                    colorName = "Saddle Cognac",
                    colorHex = 0xFF8C5832L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_bg1",
                            variantId = "v_bag_os",
                            sellerName = "Nappa Dori Official",
                            basePriceInr = 9500L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 4,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "14-day return",
                            listingFreshness = "Verified 22m ago",
                            affiliateUrl = "https://www.nappadori.com"
                        ),
                        SellerOffer(
                            offerId = "off_bg2",
                            variantId = "v_bag_os",
                            sellerName = "Tata CLiQ Luxury",
                            basePriceInr = 9250L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 3,
                            deliveryDaysMax = 5,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "15-day return",
                            listingFreshness = "Verified 40m ago",
                            affiliateUrl = "https://luxury.tatacliq.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 9800L),
                PricePoint("Oct", 9500L),
                PricePoint("Nov", 9500L),
                PricePoint("Dec", 9250L)
            ),
            isSustainable = true,
            isDirectToConsumer = true,
            isTrending = true,
            craftOrigin = "New Delhi Leather Workshop",
            galleryRes = listOf(R.drawable.img_prod_bag, R.drawable.img_product_accessories)
        ),
        CanonicalProduct(
            id = "prod_mandarin_shirt",
            name = "Off-White Giza Cotton Mandarin Shirt",
            brand = "Nicobar",
            verifiedBrand = true,
            category = MarketplaceCategory.CLOTHING,
            garmentCategoryMapping = GarmentCategory.TOPS,
            material = "100% Extra-Long Staple Giza Cotton",
            description = "Clean band-collar shirt with mother-of-pearl buttons; effortlessly bridges office tailoring and casual weekends.",
            sizeGuide = "Regular contemporary cut (XS to XXL).",
            occasions = listOf("Office", "Interview", "Travel", "Smart Casual"),
            seasons = listOf("All-Season", "Summer"),
            aesthetics = listOf("Minimalist", "Quiet Luxury", "Executive"),
            imageRes = R.drawable.img_prod_mandarin_shirt,
            swatchColorHex = 0xFFFCFBF8L,
            colorName = "Off-White",
            variants = listOf(
                ProductVariant(
                    variantId = "v_shirt_m",
                    sizeLabel = "M",
                    colorName = "Off-White",
                    colorHex = 0xFFFCFBF8L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_sh1",
                            variantId = "v_shirt_m",
                            sellerName = "Nicobar Official",
                            basePriceInr = 3250L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 4,
                            inStock = true,
                            sellerReliability = 4.8,
                            authenticated = true,
                            returnPolicy = "15-day free exchange",
                            listingFreshness = "Verified 14m ago",
                            affiliateUrl = "https://www.nicobar.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 3450L),
                PricePoint("Oct", 3450L),
                PricePoint("Nov", 3250L),
                PricePoint("Dec", 3250L)
            ),
            isSustainable = true,
            isDirectToConsumer = true,
            craftOrigin = "New Delhi Studio",
            galleryRes = listOf(R.drawable.img_prod_mandarin_shirt, R.drawable.img_discover_office)
        ),
        CanonicalProduct(
            id = "prod_chronograph_steel",
            name = "Jaipur Heritage Dress Watch 38mm",
            brand = "Titan Edge",
            verifiedBrand = true,
            category = MarketplaceCategory.WATCHES,
            garmentCategoryMapping = GarmentCategory.ACCESSORIES,
            material = "316L Brushed Steel & Sapphire Crystal",
            description = "Ultra-slim 38mm dress watch with warm champagne dial indices designed to slide under bandhgala or blazer cuffs.",
            sizeGuide = "38mm unisex case, 20mm quick-release strap.",
            occasions = listOf("Office", "Wedding", "Formal", "Everyday"),
            seasons = listOf("All-Season"),
            aesthetics = listOf("Quiet Luxury", "Executive", "Indo-Western"),
            imageRes = R.drawable.img_prod_watch,
            swatchColorHex = 0xFFC5A477L,
            colorName = "Brushed Brass & Steel",
            variants = listOf(
                ProductVariant(
                    variantId = "v_watch_38",
                    sizeLabel = "38mm",
                    colorName = "Brushed Brass & Steel",
                    colorHex = 0xFFC5A477L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_w1",
                            variantId = "v_watch_38",
                            sellerName = "Helios Watch Store",
                            basePriceInr = 11495L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 1,
                            deliveryDaysMax = 3,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "24-month brand warranty + 7-day return",
                            listingFreshness = "Verified 8m ago",
                            affiliateUrl = "https://www.helioswatchstore.com"
                        ),
                        SellerOffer(
                            offerId = "off_w2",
                            variantId = "v_watch_38",
                            sellerName = "Ethos Watch Boutiques",
                            basePriceInr = 10990L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 3,
                            deliveryDaysMax = 5,
                            inStock = true,
                            sellerReliability = 4.8,
                            authenticated = true,
                            returnPolicy = "24-month brand warranty",
                            listingFreshness = "Verified 35m ago",
                            affiliateUrl = "https://www.ethoswatches.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 11995L),
                PricePoint("Oct", 11995L),
                PricePoint("Nov", 11495L),
                PricePoint("Dec", 10990L)
            ),
            craftOrigin = "Bengaluru Horology",
            galleryRes = listOf(R.drawable.img_prod_watch, R.drawable.img_product_accessories)
        ),
        CanonicalProduct(
            id = "prod_penny_loafer",
            name = "Cognac Calfskin Penny Loafer",
            brand = "Bridlen Craft",
            verifiedBrand = true,
            category = MarketplaceCategory.FOOTWEAR,
            garmentCategoryMapping = GarmentCategory.FOOTWEAR,
            material = "Goodyear-Welted Full-Grain Leather",
            description = "Hand-burnished cognac leather penny loafer made in Chennai; transitions seamlessly from tailored wool trousers to chinos.",
            sizeGuide = "UK 6 to UK 11. Standard D width.",
            occasions = listOf("Office", "Interview", "Formal", "Dinner"),
            seasons = listOf("All-Season", "Winter"),
            aesthetics = listOf("Executive", "Quiet Luxury", "Minimalist"),
            imageRes = R.drawable.img_prod_loafer,
            swatchColorHex = 0xFF6B3E26L,
            colorName = "Burnished Cognac",
            variants = listOf(
                ProductVariant(
                    variantId = "v_loafer_9",
                    sizeLabel = "UK 9",
                    colorName = "Burnished Cognac",
                    colorHex = 0xFF6B3E26L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_lf1",
                            variantId = "v_loafer_9",
                            sellerName = "Bridlen Direct",
                            basePriceInr = 10800L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 3,
                            deliveryDaysMax = 5,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "14-day unworn exchange",
                            listingFreshness = "Verified 19m ago",
                            affiliateUrl = "https://www.bridlen.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 11200L),
                PricePoint("Oct", 11200L),
                PricePoint("Nov", 10800L),
                PricePoint("Dec", 10800L)
            ),
            isDirectToConsumer = true,
            craftOrigin = "Chennai Goodyear Craft",
            galleryRes = listOf(R.drawable.img_prod_loafer, R.drawable.img_product_accessories)
        ),
        CanonicalProduct(
            id = "prod_kundan_jhumka",
            name = "Temple Kundan & Pearl Drop Jhumkas",
            brand = "Tribe Amrapali",
            verifiedBrand = true,
            category = MarketplaceCategory.JEWELRY,
            garmentCategoryMapping = GarmentCategory.ACCESSORIES,
            material = "22k Antique Gold-Plated Sterling Silver, Uncut Polki Kundan & Freshwater Pearls",
            description = "Jaipur-crafted heritage bell jhumkas edged with clusters of luminous pearls; designed to frame kurtas, sarees, and bandhgalas.",
            sizeGuide = "Drop length: 5.2 cm · Featherweight push-back post.",
            occasions = listOf("Wedding", "Festive", "Puja", "Sangeet", "Indo-Western"),
            seasons = listOf("All-Season", "Festive"),
            aesthetics = listOf("Heritage Ethnic", "Quiet Luxury", "Indo-Western"),
            imageRes = R.drawable.img_prod_jhumka_1797506306394,
            swatchColorHex = 0xFFC8A24CL,
            colorName = "Antique Gold & Pearl",
            variants = listOf(
                ProductVariant(
                    variantId = "v_jhumka_os",
                    sizeLabel = "Standard Drop",
                    colorName = "Antique Gold & Pearl",
                    colorHex = 0xFFC8A24CL,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_jh1",
                            variantId = "v_jhumka_os",
                            sellerName = "Tribe Amrapali Official",
                            basePriceInr = 4650L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 4,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "10-day unworn exchange",
                            listingFreshness = "Verified 15m ago",
                            affiliateUrl = "https://www.tribeamrapali.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 4950L),
                PricePoint("Oct", 4950L),
                PricePoint("Nov", 4650L),
                PricePoint("Dec", 4650L)
            ),
            isSustainable = true,
            isDirectToConsumer = true,
            isTrending = true,
            craftOrigin = "Jaipur Kundan Guild",
            galleryRes = listOf(R.drawable.img_prod_jhumka_1797506306394, R.drawable.img_product_accessories)
        ),
        CanonicalProduct(
            id = "prod_zari_potli",
            name = "Zardozi Silk Emerald & Ivory Potli Bag",
            brand = "The Pink Potli Atelier",
            verifiedBrand = true,
            category = MarketplaceCategory.BAGS,
            garmentCategoryMapping = GarmentCategory.ACCESSORIES,
            material = "Pure Mulberry Silk Velvet, Metallic Zardozi Dabka & Hand-Strung Pearl Tassels",
            description = "Jewel-toned heirloom drawstring potli hand-embroidered in Lucknow with braided gold strap and cushioned silk lining.",
            sizeGuide = "22cm x 20cm. Fits smartphone, keys, cardholder & lip balm.",
            occasions = listOf("Wedding", "Festive", "Puja", "Reception", "Sangeet"),
            seasons = listOf("Festive", "All-Season"),
            aesthetics = listOf("Heritage Ethnic", "Luxury", "Editorial"),
            imageRes = R.drawable.img_prod_potli_1797506306483,
            swatchColorHex = 0xFF174A38L,
            colorName = "Emerald & Zari Gold",
            variants = listOf(
                ProductVariant(
                    variantId = "v_potli_os",
                    sizeLabel = "One Size",
                    colorName = "Emerald & Zari Gold",
                    colorHex = 0xFF174A38L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_pt1",
                            variantId = "v_potli_os",
                            sellerName = "Ogaan Curated",
                            basePriceInr = 3850L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 4,
                            inStock = true,
                            sellerReliability = 4.8,
                            authenticated = true,
                            returnPolicy = "7-day boutique credit",
                            listingFreshness = "Verified 22m ago",
                            affiliateUrl = "https://www.ogaan.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 4200L),
                PricePoint("Oct", 4000L),
                PricePoint("Nov", 3850L),
                PricePoint("Dec", 3850L)
            ),
            isSustainable = true,
            isDirectToConsumer = true,
            isTrending = true,
            craftOrigin = "Lucknow Zardozi Craft",
            galleryRes = listOf(R.drawable.img_prod_potli_1797506306483, R.drawable.img_prod_bag)
        ),
        CanonicalProduct(
            id = "prod_marori_mojri",
            name = "Hand-Embroidered Marori Gold Mojris",
            brand = "Jodhpur Mojari House",
            verifiedBrand = true,
            category = MarketplaceCategory.FOOTWEAR,
            garmentCategoryMapping = GarmentCategory.FOOTWEAR,
            material = "Vegetable-Tanned Goat Leather, Soft Suede Insole & Brass Marori Zari Threadwork",
            description = "Curved-toe Rajasthani artisan mojris featuring fine antique marori gold embroidery tailored for kurtas, sherwanis, and sarees.",
            sizeGuide = "True to Indian/UK size (UK 5–11). Moulds comfortably to foot shape.",
            occasions = listOf("Wedding", "Festive", "Puja", "Indo-Western"),
            seasons = listOf("All-Season", "Festive", "Winter"),
            aesthetics = listOf("Heritage Ethnic", "Indo-Western", "Quiet Luxury"),
            imageRes = R.drawable.img_prod_mojri_1797506306212,
            swatchColorHex = 0xFF8C4A27L,
            colorName = "Burnished Cognac & Gold",
            variants = listOf(
                ProductVariant(
                    variantId = "v_mojri_8",
                    sizeLabel = "UK 8 / EU 42",
                    colorName = "Burnished Cognac & Gold",
                    colorHex = 0xFF8C4A27L,
                    condition = ProductCondition.BRAND_NEW,
                    offers = listOf(
                        SellerOffer(
                            offerId = "off_mj1",
                            variantId = "v_mojri_8",
                            sellerName = "Jaypore Curated",
                            basePriceInr = 3190L,
                            shippingFeeInr = 0L,
                            deliveryDaysMin = 2,
                            deliveryDaysMax = 4,
                            inStock = true,
                            sellerReliability = 4.9,
                            authenticated = true,
                            returnPolicy = "10-day size exchange",
                            listingFreshness = "Verified 11m ago",
                            affiliateUrl = "https://www.jaypore.com"
                        )
                    )
                )
            ),
            priceHistory = listOf(
                PricePoint("Sep", 3490L),
                PricePoint("Oct", 3290L),
                PricePoint("Nov", 3190L),
                PricePoint("Dec", 3190L)
            ),
            isSustainable = true,
            isDirectToConsumer = true,
            isTrending = true,
            craftOrigin = "Jodhpur Leather Guild",
            galleryRes = listOf(R.drawable.img_prod_mojri_1797506306212, R.drawable.img_prod_jutti)
        )
    )

    fun starterCapsuleGarments(uid: String): List<Garment> = listOf(
        Garment(
            id = "demo_kurta_ivory",
            userId = uid,
            name = "Ivory Handloom Kurta",
            category = GarmentCategory.ETHNIC.label,
            subcategory = "Straight Kurta",
            color = "Warm Ivory",
            colorHex = 0xFFF7F5F0L,
            fabric = "Chanderi Cotton Silk",
            pattern = "Subtle Border",
            fit = "Tailored",
            brand = "Fabindia Artisanal",
            occasions = listOf("Festive", "Wedding", "Puja", "Smart Casual"),
            seasons = listOf("All-Season", "Festive"),
            condition = "Mint",
            careInstructions = "Gentle hand wash or dry clean",
            priceInr = 3800L,
            favorite = true,
            wearCount = 6L,
            drawableKey = "img_prod_kurta_ivory"
        ),
        Garment(
            id = "demo_shirt_giza",
            userId = uid,
            name = "Crisp Off-White Mandarin Shirt",
            category = GarmentCategory.TOPS.label,
            subcategory = "Mandarin Collar Shirt",
            color = "Off-White",
            colorHex = 0xFFFCFBF8L,
            fabric = "Giza Cotton",
            pattern = "Solid",
            fit = "Regular",
            brand = "Nicobar",
            occasions = listOf("Office", "Interview", "Travel", "Everyday"),
            seasons = listOf("All-Season", "Summer"),
            condition = "Great",
            careInstructions = "Machine wash cold",
            priceInr = 3250L,
            favorite = true,
            wearCount = 14L,
            drawableKey = "img_prod_mandarin_shirt"
        ),
        Garment(
            id = "demo_trouser_navy",
            userId = uid,
            name = "Midnight Navy Pleated Trousers",
            category = GarmentCategory.BOTTOMS.label,
            subcategory = "Tailored Trousers",
            color = "Midnight Navy",
            colorHex = 0xFF1F2D42L,
            fabric = "Breathable Wool Blend",
            pattern = "Solid",
            fit = "Relaxed Tapered",
            brand = "Andamen",
            occasions = listOf("Office", "Interview", "Dinner", "Wedding"),
            seasons = listOf("All-Season", "Winter"),
            condition = "Great",
            careInstructions = "Steam & dry clean",
            priceInr = 4990L,
            favorite = false,
            wearCount = 11L,
            drawableKey = "img_prod_trouser_navy"
        ),
        Garment(
            id = "demo_bandhgala_ivory",
            userId = uid,
            name = "Raw Silk Ivory Bandhgala",
            category = GarmentCategory.OUTERWEAR.label,
            subcategory = "Bandhgala Jacket",
            color = "Warm Ivory",
            colorHex = 0xFFEFECE4L,
            fabric = "Tussar Raw Silk",
            pattern = "Textured Weave",
            fit = "Tailored",
            brand = "Raghavendra Studio",
            occasions = listOf("Wedding", "Festive", "Formal"),
            seasons = listOf("Festive", "Winter"),
            condition = "Mint",
            careInstructions = "Dry clean only",
            priceInr = 14900L,
            favorite = true,
            wearCount = 4L,
            drawableKey = "img_prod_bandhgala_ivory"
        ),
        Garment(
            id = "demo_overshirt_indigo",
            userId = uid,
            name = "Indigo Khadi Overshirt",
            category = GarmentCategory.OUTERWEAR.label,
            subcategory = "Overshirt",
            color = "Natural Indigo",
            colorHex = 0xFF284366L,
            fabric = "Handspun Khadi",
            pattern = "Slub Texture",
            fit = "Boxy",
            brand = "11.11",
            occasions = listOf("College", "Travel", "Everyday", "Creative Work"),
            seasons = listOf("All-Season", "Monsoon"),
            condition = "Great",
            careInstructions = "Wash separately in cold water",
            priceInr = 7800L,
            favorite = false,
            wearCount = 9L,
            drawableKey = "img_discover_street"
        ),
        Garment(
            id = "demo_loafer_cognac",
            userId = uid,
            name = "Cognac Leather Penny Loafers",
            category = GarmentCategory.FOOTWEAR.label,
            subcategory = "Loafers",
            color = "Cognac Brown",
            colorHex = 0xFF6B3E26L,
            fabric = "Full-Grain Leather",
            pattern = "Solid",
            fit = "UK 9",
            brand = "Bridlen",
            occasions = listOf("Office", "Interview", "Wedding", "Dinner"),
            seasons = listOf("All-Season"),
            condition = "Great",
            careInstructions = "Use cedar shoe trees & cream polish",
            priceInr = 10800L,
            favorite = true,
            wearCount = 16L,
            drawableKey = "img_prod_loafer"
        )
    )
}
