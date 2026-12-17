package com.example.core

enum class AppLanguage(val code: String, val nativeLabel: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी"),
    TELUGU("te", "తెలుగు");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Ivory Light"),
    DARK("Charcoal Dark");

    companion object {
        fun fromName(name: String?): AppThemeMode =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

data class LocalizedCopy(
    val navToday: String,
    val navWardrobe: String,
    val navAiSaathi: String,
    val navDiscover: String,
    val navYou: String,
    val goodMorning: String,
    val goodAfternoon: String,
    val goodEvening: String,
    val editionSubtitle: String,
    val todaysEdit: String,
    val woreItToday: String,
    val saveOutfit: String,
    val styleStudio: String,
    val planner: String,
    val addGarment: String,
    val askAiSaathi: String,
    val smartBuyTitle: String,
    val indianTermsNote: String,
    val wardrobeArchiveTitle: String,
    val discoverTitle: String,
    val profileTitle: String,
    val whyThisWorks: String,
    val filterAllStyles: String,
    val filterEthnicWear: String,
    val filterWesternWear: String,
    val filterFusionWear: String
)

fun localizedCopy(language: AppLanguage): LocalizedCopy = when (language) {
    AppLanguage.ENGLISH -> LocalizedCopy(
        navToday = "Today",
        navWardrobe = "Wardrobe",
        navAiSaathi = "AI Saathi",
        navDiscover = "Discover",
        navYou = "You",
        goodMorning = "Good morning",
        goodAfternoon = "Good afternoon",
        goodEvening = "Good evening",
        editionSubtitle = "THE DAILY FASHION EDITION",
        todaysEdit = "Today's Curated Edit",
        woreItToday = "Wore today",
        saveOutfit = "Save look",
        styleStudio = "Style Studio",
        planner = "Planner",
        addGarment = "Add Piece",
        askAiSaathi = "Ask AI Saathi",
        smartBuyTitle = "Shop With Your Wardrobe",
        indianTermsNote = "Kurta, Bandhgala, Saree, Lehenga, Dupatta, Jutti & Contemporary Tailoring",
        wardrobeArchiveTitle = "Personal Archive",
        discoverTitle = "Curated Discovery",
        profileTitle = "Your Atelier",
        whyThisWorks = "Stylist Rationale",
        filterAllStyles = "All",
        filterEthnicWear = "Ethnic",
        filterWesternWear = "Western",
        filterFusionWear = "Fusion"
    )
    AppLanguage.HINDI -> LocalizedCopy(
        navToday = "आज",
        navWardrobe = "वॉर्डरोब",
        navAiSaathi = "AI साथी",
        navDiscover = "खोजें",
        navYou = "आप",
        goodMorning = "सुप्रभात",
        goodAfternoon = "नमस्कार",
        goodEvening = "शुभ संध्या",
        editionSubtitle = "दैनिक फ़ैशन संस्करण",
        todaysEdit = "आज का खास पहनावा",
        woreItToday = "आज पहना",
        saveOutfit = "सेव करें",
        styleStudio = "स्टाइल स्टूडियो",
        planner = "प्लैनर",
        addGarment = "नया कपड़ा",
        askAiSaathi = "AI साथी से पूछें",
        smartBuyTitle = "अपने वॉर्डरोब के साथ खरीदें",
        indianTermsNote = "कुर्ता, बंधगला, साड़ी, लहंगा, दुपट्टा, जूती और आधुनिक टेलरिंग",
        wardrobeArchiveTitle = "व्यक्तिगत संग्रह",
        discoverTitle = "क्यूरेटेड खोज",
        profileTitle = "आपका प्रोफ़ाइल",
        whyThisWorks = "स्टाइलिस्ट की राय",
        filterAllStyles = "सभी",
        filterEthnicWear = "एथनिक",
        filterWesternWear = "वेस्टर्न",
        filterFusionWear = "फ्यूज़न"
    )
    AppLanguage.TELUGU -> LocalizedCopy(
        navToday = "ఈ రోజు",
        navWardrobe = "వార్డ్‌రోబ్",
        navAiSaathi = "AI సాథీ",
        navDiscover = "అన్వేషించు",
        navYou = "మీరు",
        goodMorning = "శుభోదయం",
        goodAfternoon = "నమస్కారం",
        goodEvening = "శుభ సాయంత్రం",
        editionSubtitle = "రోజువారీ ఫ్యాషన్ ఎడిషన్",
        todaysEdit = "ఈ రోజు ప్రత్యేక స్టైల్",
        woreItToday = "ఈ రోజు ధరించాను",
        saveOutfit = "సేవ్ చేయండి",
        styleStudio = "స్టైల్ స్టూడియో",
        planner = "ప్లానర్",
        addGarment = "దుస్తులు జోడించు",
        askAiSaathi = "AI సాథీని అడగండి",
        smartBuyTitle = "మీ వార్డ్‌రోబ్‌తో షాపింగ్",
        indianTermsNote = "కుర్తా, బంధ్‌గలా, చీర, లెహంగా, దుపట్టా & ఆధునిక స్టైలింగ్",
        wardrobeArchiveTitle = "వ్యక్తిగత ఆర్కైవ్",
        discoverTitle = "క్యూరేటెడ్ డిస్కవర్",
        profileTitle = "మీ స్టైల్ ప్రొఫైల్",
        whyThisWorks = "స్టైలిస్ట్ వివరణ",
        filterAllStyles = "అన్నీ",
        filterEthnicWear = "ఎత్నిక్",
        filterWesternWear = "వెస్ట్రన్",
        filterFusionWear = "ఫ్యూజన్"
    )
}
