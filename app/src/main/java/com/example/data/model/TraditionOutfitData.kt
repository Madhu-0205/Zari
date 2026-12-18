package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Indian-first regional and contemporary outfit traditions available in Discover
 * so users can search, inspect piece breakdowns, and copy any look into their wardrobe.
 */
enum class TraditionRegionGroup(val label: String) {
    ALL("All Traditions"),
    NORTH_INDIAN("North Indian"),
    SOUTH_INDIAN("South Indian"),
    WEST_INDIAN("West Indian"),
    EAST_INDIAN("East Indian"),
    INDO_WESTERN("Indo-Western"),
    GLOBAL_CONTEMPORARY("Contemporary & Other")
}

data class InspiredOutfitPiece(
    val roleLabel: String,
    val itemName: String,
    val category: GarmentCategory,
    val catalogProductId: String? = null
)

data class InspiredTraditionOutfit(
    val id: String,
    val title: String,
    val traditionTag: String,
    val regionGroup: TraditionRegionGroup,
    val wearStyle: WearStyleCategory,
    val occasion: String,
    val creatorAttribution: String,
    val vibeSummary: String,
    @DrawableRes val imageRes: Int,
    val pieces: List<InspiredOutfitPiece>,
    val searchKeywords: List<String> = emptyList()
)

object TraditionOutfitData {

    val outfits: List<InspiredTraditionOutfit> = listOf(
        InspiredTraditionOutfit(
            id = "trad_banarasi_silk",
            title = "Katan Banarasi Kadwa Wedding Drape",
            traditionTag = "VARANASI · BANARASI",
            regionGroup = TraditionRegionGroup.NORTH_INDIAN,
            wearStyle = WearStyleCategory.ETHNIC,
            occasion = "Wedding & Reception",
            creatorAttribution = "Styled by Ananya Verma · Varanasi",
            vibeSummary = "Luminous crimson-vermilion zari silk anchored with double-cushioned embroidered juttis and temple gold accents.",
            imageRes = R.drawable.img_lookbook_banarasi,
            pieces = listOf(
                InspiredOutfitPiece("Draped Saree", "Crimson Organza & Zari Tissue Saree", GarmentCategory.SETS, "prod_bridal_saree"),
                InspiredOutfitPiece("Silk Layer", "Raw Silk Woven Shawl or Stole", GarmentCategory.OUTERWEAR, "prod_bandhgala_ivory"),
                InspiredOutfitPiece("Footwear", "Zari Embroidered Ivory Jutti", GarmentCategory.FOOTWEAR, "prod_zari_jutti"),
                InspiredOutfitPiece("Accessory", "Kundan Jhumkas & Heritage Clutch", GarmentCategory.ACCESSORIES, "prod_chronograph_steel")
            ),
            searchKeywords = listOf("banarasi", "varanasi", "bridal", "saree", "zari", "wedding", "indian", "north indian")
        ),
        InspiredTraditionOutfit(
            id = "trad_chanderi_puja",
            title = "Chanderi Loom Ivory Festive Kurta",
            traditionTag = "MADHYA PRADESH · CHANDERI",
            regionGroup = TraditionRegionGroup.NORTH_INDIAN,
            wearStyle = WearStyleCategory.ETHNIC,
            occasion = "Festive & Puja",
            creatorAttribution = "Styled by Raghavendra Rao · Bhopal",
            vibeSummary = "Breathable Chanderi cotton-silk kurta paired with tailored churidar trousers, raw silk bandhgala, and leather juttis.",
            imageRes = R.drawable.img_lookbook_chanderi,
            pieces = listOf(
                InspiredOutfitPiece("Hero Ethnic", "Ivory & Heritage Green Chanderi Kurta", GarmentCategory.ETHNIC, "prod_chanderi_kurta"),
                InspiredOutfitPiece("Bottoms", "Tailored Ivory Churidar or Straight Trousers", GarmentCategory.BOTTOMS),
                InspiredOutfitPiece("Layer", "Raw Silk Tailored Bandhgala", GarmentCategory.OUTERWEAR, "prod_bandhgala_ivory"),
                InspiredOutfitPiece("Footwear", "Zari Embroidered Leather Jutti", GarmentCategory.FOOTWEAR, "prod_zari_jutti"),
                InspiredOutfitPiece("Accessory", "Brushed Steel Dress Watch", GarmentCategory.ACCESSORIES, "prod_chronograph_steel")
            ),
            searchKeywords = listOf("chanderi", "puja", "diwali", "kurta", "bandhgala", "festive", "indian", "north indian")
        ),
        InspiredTraditionOutfit(
            id = "trad_punjabi_sangeet",
            title = "Patiala Phulkari & Zari Sangeet Set",
            traditionTag = "PUNJAB · PHULKARI",
            regionGroup = TraditionRegionGroup.NORTH_INDIAN,
            wearStyle = WearStyleCategory.ETHNIC,
            occasion = "Sangeet & Mehendi",
            creatorAttribution = "Styled by Simran Kaur · Chandigarh",
            vibeSummary = "Regal silk kurti and pleated Patiala salwar elevated with an heirloom embroidered dupatta and Patiala juttis.",
            imageRes = R.drawable.img_hero_ethnic,
            pieces = listOf(
                InspiredOutfitPiece("Kurti / Suit", "Embroidered Silk Kurti & Salwar Set", GarmentCategory.SETS, "prod_chanderi_kurta"),
                InspiredOutfitPiece("Bottoms", "Pleated Patiala Salwar", GarmentCategory.BOTTOMS),
                InspiredOutfitPiece("Drape", "Phulkari Embroidered Silk Dupatta", GarmentCategory.OUTERWEAR),
                InspiredOutfitPiece("Footwear", "Patiala Zari Craft Jutti", GarmentCategory.FOOTWEAR, "prod_zari_jutti"),
                InspiredOutfitPiece("Accessory", "Oxidized Jhumkas & Paranda Accent", GarmentCategory.ACCESSORIES)
            ),
            searchKeywords = listOf("punjabi", "patiala", "phulkari", "salwar", "sangeet", "lohri", "baisakhi", "indian")
        ),
        InspiredTraditionOutfit(
            id = "trad_kanjeevaram_temple",
            title = "Kanjeevaram Korvai Temple Gold Edit",
            traditionTag = "TAMIL NADU · KANJEEVARAM",
            regionGroup = TraditionRegionGroup.SOUTH_INDIAN,
            wearStyle = WearStyleCategory.ETHNIC,
            occasion = "Muhurtham & Temple Festive",
            creatorAttribution = "Styled by Meera Iyer · Chennai",
            vibeSummary = "Pure mulberry Kanjeevaram drape with temple-border zari contrast, silk blouse, and handcrafted leather sandals.",
            imageRes = R.drawable.img_prod_saree,
            pieces = listOf(
                InspiredOutfitPiece("Silk Saree", "Kanjeevaram Korvai Zari Border Saree", GarmentCategory.SETS, "prod_bridal_saree"),
                InspiredOutfitPiece("Blouse", "Contrast Handloom Raw Silk Blouse", GarmentCategory.TOPS),
                InspiredOutfitPiece("Footwear", "Gold-Toned Artisanal Jutti or Sandal", GarmentCategory.FOOTWEAR, "prod_zari_jutti"),
                InspiredOutfitPiece("Accessory", "Temple Gold Jhumkas & Silk Potli", GarmentCategory.ACCESSORIES)
            ),
            searchKeywords = listOf("kanjeevaram", "kanchipuram", "tamil", "pongal", "onam", "south indian", "temple", "kasavu", "saree")
        ),
        InspiredTraditionOutfit(
            id = "trad_kerala_kasavu",
            title = "Kerala Kasavu Ivory & Gold Vessel Look",
            traditionTag = "KERALA · KASAVU",
            regionGroup = TraditionRegionGroup.SOUTH_INDIAN,
            wearStyle = WearStyleCategory.ETHNIC,
            occasion = "Onam & Morning Ceremony",
            creatorAttribution = "Styled by Devika Nair · Kochi",
            vibeSummary = "Unbleached ivory handloom cotton finished with gleaming gold kasavu borders and understated brass accents.",
            imageRes = R.drawable.img_prod_kurta_ivory,
            pieces = listOf(
                InspiredOutfitPiece("Festive Set", "Ivory & Gold Kasavu Set Mundu / Saree", GarmentCategory.SETS, "prod_bridal_saree"),
                InspiredOutfitPiece("Kurta Option", "Handloom Ivory Cotton Kurta", GarmentCategory.ETHNIC, "prod_chanderi_kurta"),
                InspiredOutfitPiece("Footwear", "Leather Kolhapuri or Ivory Jutti", GarmentCategory.FOOTWEAR, "prod_zari_jutti"),
                InspiredOutfitPiece("Accessory", "Heritage Watch & Brass Bangles", GarmentCategory.ACCESSORIES, "prod_chronograph_steel")
            ),
            searchKeywords = listOf("kerala", "kasavu", "onam", "vishu", "mundu", "south indian", "ivory", "gold")
        ),
        InspiredTraditionOutfit(
            id = "trad_rajasthani_royal",
            title = "Jodhpur Raw Silk Bandhgala Royal Look",
            traditionTag = "RAJASTHAN · JODHPURI",
            regionGroup = TraditionRegionGroup.WEST_INDIAN,
            wearStyle = WearStyleCategory.ETHNIC,
            occasion = "Royal Wedding & Cocktail",
            creatorAttribution = "Styled by Kabir Rathore · Jaipur",
            vibeSummary = "Architectural Jodhpur raw-silk bandhgala layered over crisp ivory kurta-churidar with burnished loafers.",
            imageRes = R.drawable.img_prod_bandhgala_ivory,
            pieces = listOf(
                InspiredOutfitPiece("Base Kurta", "Handloom Ivory Straight Kurta", GarmentCategory.ETHNIC, "prod_chanderi_kurta"),
                InspiredOutfitPiece("Bandhgala", "Raw Silk Tailored Bandhgala Jacket", GarmentCategory.OUTERWEAR, "prod_bandhgala_ivory"),
                InspiredOutfitPiece("Trousers", "Midnight Navy or Ivory Jodhpuri Trousers", GarmentCategory.BOTTOMS),
                InspiredOutfitPiece("Footwear", "Burnished Cognac Calfskin Loafers", GarmentCategory.FOOTWEAR, "prod_penny_loafer"),
                InspiredOutfitPiece("Timepiece", "Jaipur Heritage Dress Watch", GarmentCategory.ACCESSORIES, "prod_chronograph_steel")
            ),
            searchKeywords = listOf("rajasthan", "rajasthani", "jaipur", "jodhpur", "bandhgala", "royal", "west indian", "sherwani")
        ),
        InspiredTraditionOutfit(
            id = "trad_gujarati_garba",
            title = "Kutch Mirror-Work Navratri Lehenga",
            traditionTag = "GUJARAT · KUTCH & PATOLA",
            regionGroup = TraditionRegionGroup.WEST_INDIAN,
            wearStyle = WearStyleCategory.ETHNIC,
            occasion = "Navratri Garba & Sangeet",
            creatorAttribution = "Styled by Kavya Patel · Ahmedabad",
            vibeSummary = "Swirling hand-embroidered Kutch mirror chaniya choli paired with natural-dyed Ajrakh drape and silver juttis.",
            imageRes = R.drawable.img_lookbook_khadi_craft,
            pieces = listOf(
                InspiredOutfitPiece("Lehenga Set", "Kutch Embroidered Lehenga & Choli", GarmentCategory.SETS, "prod_bridal_saree"),
                InspiredOutfitPiece("Choli Top", "Handloom Mirror-Work Blouse", GarmentCategory.TOPS),
                InspiredOutfitPiece("Dupatta", "Natural Indigo Ajrakh Bandhani Dupatta", GarmentCategory.OUTERWEAR, "prod_khadi_overshirt"),
                InspiredOutfitPiece("Footwear", "Double-Cushioned Festive Jutti", GarmentCategory.FOOTWEAR, "prod_zari_jutti"),
                InspiredOutfitPiece("Accessory", "Oxidized Silver Jhumkas & Sling", GarmentCategory.ACCESSORIES, "prod_crossbody_tan")
            ),
            searchKeywords = listOf("gujarat", "gujarati", "garba", "navratri", "kutch", "patola", "lehenga", "ajrakh", "bandhani", "west indian")
        ),
        InspiredTraditionOutfit(
            id = "trad_bengali_pujo",
            title = "Durga Pujo Dhakai Jamdani Ensemble",
            traditionTag = "BENGAL · DHAKAI JAMDANI",
            regionGroup = TraditionRegionGroup.EAST_INDIAN,
            wearStyle = WearStyleCategory.ETHNIC,
            occasion = "Durga Pujo & Cultural Soirée",
            creatorAttribution = "Styled by Sohini Chatterjee · Kolkata",
            vibeSummary = "Featherlight handwoven Jamdani drape or kantha-stitched silk kurta balanced with understated leather accents.",
            imageRes = R.drawable.img_welcome_editorial,
            pieces = listOf(
                InspiredOutfitPiece("Hero Drape", "Jamdani Woven Saree or Kantha Kurta", GarmentCategory.SETS, "prod_bridal_saree"),
                InspiredOutfitPiece("Inner Top", "Crisp Cotton Mandarin Blouse / Kurta", GarmentCategory.TOPS, "prod_mandarin_shirt"),
                InspiredOutfitPiece("Footwear", "Ivory Handcrafted Jutti", GarmentCategory.FOOTWEAR, "prod_zari_jutti"),
                InspiredOutfitPiece("Accessory", "Bridle Crossbody or Potli Bag", GarmentCategory.ACCESSORIES, "prod_crossbody_tan")
            ),
            searchKeywords = listOf("bengal", "bengali", "pujo", "puja", "durga", "jamdani", "kantha", "kolkata", "east indian")
        ),
        InspiredTraditionOutfit(
            id = "trad_indo_western_fusion",
            title = "Khadi Indigo & Mandarin Fusion Layer",
            traditionTag = "BENGALURU · INDO-WESTERN",
            regionGroup = TraditionRegionGroup.INDO_WESTERN,
            wearStyle = WearStyleCategory.FUSION,
            occasion = "Gallery Opening & Dinner",
            creatorAttribution = "Styled by Arjun Menon · Bengaluru",
            vibeSummary = "Natural indigo Kutch khadi overshirt layered over an off-white Giza mandarin shirt, pleated trousers, and suede courts.",
            imageRes = R.drawable.img_discover_street,
            pieces = listOf(
                InspiredOutfitPiece("Mandarin Base", "Off-White Giza Cotton Mandarin Shirt", GarmentCategory.TOPS, "prod_mandarin_shirt"),
                InspiredOutfitPiece("Artisan Layer", "Handspun Indigo Khadi Overshirt", GarmentCategory.OUTERWEAR, "prod_khadi_overshirt"),
                InspiredOutfitPiece("Trousers", "Midnight Navy Pleated Trousers", GarmentCategory.BOTTOMS),
                InspiredOutfitPiece("Footwear", "Cream Suede Court Sneaker", GarmentCategory.FOOTWEAR, "prod_comet_suede"),
                InspiredOutfitPiece("Carry", "Saddle Tan Bridle Crossbody Bag", GarmentCategory.ACCESSORIES, "prod_crossbody_tan")
            ),
            searchKeywords = listOf("fusion", "indo-western", "indowestern", "khadi", "indigo", "bengaluru", "mandarin", "smart casual")
        ),
        InspiredTraditionOutfit(
            id = "trad_executive_modern",
            title = "Architectural Charcoal Boardroom Edit",
            traditionTag = "CONTEMPORARY · TAILORED",
            regionGroup = TraditionRegionGroup.GLOBAL_CONTEMPORARY,
            wearStyle = WearStyleCategory.WESTERN,
            occasion = "Office & Client Pitch",
            creatorAttribution = "Styled by Rohan Kapoor · Mumbai",
            vibeSummary = "Half-canvassed charcoal wool-linen blazer over crisp cotton tailoring, Goodyear loafers, and ultra-slim steel watch.",
            imageRes = R.drawable.img_discover_office,
            pieces = listOf(
                InspiredOutfitPiece("Shirt", "Crisp Giza Cotton Poplin Shirt", GarmentCategory.TOPS, "prod_mandarin_shirt"),
                InspiredOutfitPiece("Blazer", "Charcoal Wool-Linen Architectural Blazer", GarmentCategory.OUTERWEAR, "prod_linen_blazer"),
                InspiredOutfitPiece("Trousers", "Midnight Navy Tailored Trousers", GarmentCategory.BOTTOMS),
                InspiredOutfitPiece("Footwear", "Cognac Calfskin Penny Loafers", GarmentCategory.FOOTWEAR, "prod_penny_loafer"),
                InspiredOutfitPiece("Watch", "Jaipur Heritage Dress Watch", GarmentCategory.ACCESSORIES, "prod_chronograph_steel")
            ),
            searchKeywords = listOf("office", "interview", "formal", "blazer", "suit", "western", "boardroom", "corporate")
        ),
        InspiredTraditionOutfit(
            id = "trad_campus_streetwear",
            title = "Cream Suede Streetwear Capsule",
            traditionTag = "CONTEMPORARY · STREETWEAR",
            regionGroup = TraditionRegionGroup.GLOBAL_CONTEMPORARY,
            wearStyle = WearStyleCategory.WESTERN,
            occasion = "Campus & Weekend Travel",
            creatorAttribution = "Styled by Tara Deshmukh · Pune",
            vibeSummary = "Relaxed boxy layering with relaxed trousers, cream suede sneakers, and bridle leather messenger carry.",
            imageRes = R.drawable.img_prod_sneaker,
            pieces = listOf(
                InspiredOutfitPiece("Base Top", "Relaxed Cotton Oversized Shirt", GarmentCategory.TOPS, "prod_mandarin_shirt"),
                InspiredOutfitPiece("Overshirt", "Indigo Boxy Utility Overshirt", GarmentCategory.OUTERWEAR, "prod_khadi_overshirt"),
                InspiredOutfitPiece("Bottoms", "Relaxed Tapered Chinos or Denim", GarmentCategory.BOTTOMS),
                InspiredOutfitPiece("Sneakers", "Aeon Cream Suede Court Sneaker", GarmentCategory.FOOTWEAR, "prod_comet_suede"),
                InspiredOutfitPiece("Bag", "Saddle Tan Bridle Crossbody", GarmentCategory.ACCESSORIES, "prod_crossbody_tan")
            ),
            searchKeywords = listOf("streetwear", "campus", "college", "sneakers", "travel", "casual", "western", "denim")
        )
    )
}
