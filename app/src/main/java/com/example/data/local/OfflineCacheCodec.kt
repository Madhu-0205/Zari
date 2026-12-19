package com.example.data.local

import com.example.data.model.Garment
import com.example.data.model.PlannerEntry
import com.example.data.model.SavedOutfit
import com.example.data.model.UserProfile
import com.example.data.model.WishlistEntry
import com.google.firebase.Timestamp
import org.json.JSONArray
import org.json.JSONObject

object OfflineCacheCodec {

    fun encodeProfile(profile: UserProfile): String = JSONObject().apply {
        put("userId", profile.userId)
        put("preferredName", profile.preferredName)
        put("presentationPreference", profile.presentationPreference)
        put("aesthetics", JSONArray(profile.aesthetics))
        put("categories", JSONArray(profile.categories))
        put("lifestyle", profile.lifestyle)
        put("occasions", JSONArray(profile.occasions))
        put("climateCity", profile.climateCity)
        put("preferredBrands", JSONArray(profile.preferredBrands))
        put("spendingTier", profile.spendingTier)
        put("stylingGoals", JSONArray(profile.stylingGoals))
        put("sizeTop", profile.sizeTop)
        put("sizeBottom", profile.sizeBottom)
        put("sizeFootwear", profile.sizeFootwear)
        put("initialJourney", profile.initialJourney)
        put("onboardingCompleted", profile.onboardingCompleted)
        putTimestamp("createdAt", profile.createdAt)
        putTimestamp("updatedAt", profile.updatedAt)
    }.toString()

    fun decodeProfile(jsonStr: String): UserProfile? = runCatching {
        val j = JSONObject(jsonStr)
        UserProfile(
            userId = j.optString("userId"),
            preferredName = j.optString("preferredName", "Guest"),
            presentationPreference = j.optString("presentationPreference", "Gender-Inclusive"),
            aesthetics = j.optStringList("aesthetics"),
            categories = j.optStringList("categories"),
            lifestyle = j.optString("lifestyle"),
            occasions = j.optStringList("occasions"),
            climateCity = j.optString("climateCity", "Bengaluru"),
            preferredBrands = j.optStringList("preferredBrands"),
            spendingTier = j.optString("spendingTier", "Balanced"),
            stylingGoals = j.optStringList("stylingGoals"),
            sizeTop = j.optString("sizeTop"),
            sizeBottom = j.optString("sizeBottom"),
            sizeFootwear = j.optString("sizeFootwear"),
            initialJourney = j.optString("initialJourney", "Style my existing clothes"),
            onboardingCompleted = j.optBoolean("onboardingCompleted", false),
            createdAt = j.optTimestamp("createdAt"),
            updatedAt = j.optTimestamp("updatedAt")
        )
    }.getOrNull()

    fun encodeGarment(garment: Garment): String = JSONObject().apply {
        put("id", garment.id)
        put("userId", garment.userId)
        put("name", garment.name)
        put("category", garment.category)
        put("subcategory", garment.subcategory)
        put("color", garment.color)
        put("colorHex", garment.colorHex)
        put("fabric", garment.fabric)
        put("pattern", garment.pattern)
        put("fit", garment.fit)
        put("brand", garment.brand)
        put("occasions", JSONArray(garment.occasions))
        put("seasons", JSONArray(garment.seasons))
        put("condition", garment.condition)
        put("careInstructions", garment.careInstructions)
        put("priceInr", garment.priceInr)
        put("purchaseDate", garment.purchaseDate)
        put("favorite", garment.favorite)
        put("inLaundry", garment.inLaundry)
        put("archived", garment.archived)
        put("wearCount", garment.wearCount)
        put("lastWornDate", garment.lastWornDate)
        put("imageUri", garment.imageUri)
        put("drawableKey", garment.drawableKey)
        put("aiConfidence", garment.aiConfidence)
        putTimestamp("createdAt", garment.createdAt)
        putTimestamp("updatedAt", garment.updatedAt)
    }.toString()

    fun decodeGarment(jsonStr: String): Garment? = runCatching {
        val j = JSONObject(jsonStr)
        Garment(
            id = j.optString("id"),
            userId = j.optString("userId"),
            name = j.optString("name"),
            category = j.optString("category"),
            subcategory = j.optString("subcategory"),
            color = j.optString("color", "Ivory"),
            colorHex = j.optLong("colorHex", 0xFFF7F5F0L),
            fabric = j.optString("fabric", "Cotton"),
            pattern = j.optString("pattern", "Solid"),
            fit = j.optString("fit", "Regular"),
            brand = j.optString("brand"),
            occasions = j.optStringList("occasions"),
            seasons = j.optStringList("seasons"),
            condition = j.optString("condition", "Great"),
            careInstructions = j.optString("careInstructions"),
            priceInr = j.optLong("priceInr", 0L),
            purchaseDate = j.optString("purchaseDate"),
            favorite = j.optBoolean("favorite", false),
            inLaundry = j.optBoolean("inLaundry", false),
            archived = j.optBoolean("archived", false),
            wearCount = j.optLong("wearCount", 0L),
            lastWornDate = j.optString("lastWornDate"),
            imageUri = j.optString("imageUri"),
            drawableKey = j.optString("drawableKey"),
            aiConfidence = j.optDouble("aiConfidence", 0.0),
            createdAt = j.optTimestamp("createdAt"),
            updatedAt = j.optTimestamp("updatedAt")
        )
    }.getOrNull()

    fun encodeOutfit(outfit: SavedOutfit): String = JSONObject().apply {
        put("id", outfit.id)
        put("userId", outfit.userId)
        put("title", outfit.title)
        put("occasion", outfit.occasion)
        put("garmentIds", JSONArray(outfit.garmentIds))
        put("explanation", outfit.explanation)
        put("styleNotes", outfit.styleNotes)
        put("favorite", outfit.favorite)
        put("wearCount", outfit.wearCount)
        put("source", outfit.source)
        putTimestamp("createdAt", outfit.createdAt)
        putTimestamp("updatedAt", outfit.updatedAt)
    }.toString()

    fun decodeOutfit(jsonStr: String): SavedOutfit? = runCatching {
        val j = JSONObject(jsonStr)
        SavedOutfit(
            id = j.optString("id"),
            userId = j.optString("userId"),
            title = j.optString("title"),
            occasion = j.optString("occasion", "Everyday"),
            garmentIds = j.optStringList("garmentIds"),
            explanation = j.optString("explanation"),
            styleNotes = j.optString("styleNotes"),
            favorite = j.optBoolean("favorite", false),
            wearCount = j.optLong("wearCount", 0L),
            source = j.optString("source"),
            createdAt = j.optTimestamp("createdAt"),
            updatedAt = j.optTimestamp("updatedAt")
        )
    }.getOrNull()

    fun encodePlanner(entry: PlannerEntry): String = JSONObject().apply {
        put("id", entry.id)
        put("userId", entry.userId)
        put("dateKey", entry.dateKey)
        put("occasion", entry.occasion)
        put("outfitId", entry.outfitId)
        put("outfitTitle", entry.outfitTitle)
        put("garmentIds", JSONArray(entry.garmentIds))
        put("worn", entry.worn)
        put("tripName", entry.tripName)
        put("destinationCity", entry.destinationCity)
        put("notes", entry.notes)
        putTimestamp("createdAt", entry.createdAt)
        putTimestamp("updatedAt", entry.updatedAt)
    }.toString()

    fun decodePlanner(jsonStr: String): PlannerEntry? = runCatching {
        val j = JSONObject(jsonStr)
        PlannerEntry(
            id = j.optString("id"),
            userId = j.optString("userId"),
            dateKey = j.optString("dateKey"),
            occasion = j.optString("occasion"),
            outfitId = j.optString("outfitId"),
            outfitTitle = j.optString("outfitTitle"),
            garmentIds = j.optStringList("garmentIds"),
            worn = j.optBoolean("worn", false),
            tripName = j.optString("tripName"),
            destinationCity = j.optString("destinationCity"),
            notes = j.optString("notes"),
            createdAt = j.optTimestamp("createdAt"),
            updatedAt = j.optTimestamp("updatedAt")
        )
    }.getOrNull()

    fun encodeWishlist(entry: WishlistEntry): String = JSONObject().apply {
        put("id", entry.id)
        put("userId", entry.userId)
        put("productId", entry.productId)
        put("productName", entry.productName)
        put("brand", entry.brand)
        put("variantLabel", entry.variantLabel)
        put("targetPriceInr", entry.targetPriceInr)
        put("currentBestPriceInr", entry.currentBestPriceInr)
        put("alertEnabled", entry.alertEnabled)
        putTimestamp("createdAt", entry.createdAt)
        putTimestamp("updatedAt", entry.updatedAt)
    }.toString()

    fun decodeWishlist(jsonStr: String): WishlistEntry? = runCatching {
        val j = JSONObject(jsonStr)
        WishlistEntry(
            id = j.optString("id"),
            userId = j.optString("userId"),
            productId = j.optString("productId"),
            productName = j.optString("productName"),
            brand = j.optString("brand"),
            variantLabel = j.optString("variantLabel"),
            targetPriceInr = j.optLong("targetPriceInr", 0L),
            currentBestPriceInr = j.optLong("currentBestPriceInr", 0L),
            alertEnabled = j.optBoolean("alertEnabled", false),
            createdAt = j.optTimestamp("createdAt"),
            updatedAt = j.optTimestamp("updatedAt")
        )
    }.getOrNull()

    private fun JSONObject.optStringList(key: String): List<String> {
        val arr = optJSONArray(key) ?: return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i)
                if (item.isNotBlank()) add(item)
            }
        }
    }

    private fun JSONObject.putTimestamp(key: String, ts: Timestamp?) {
        if (ts == null) return
        put("${key}_sec", ts.seconds)
        put("${key}_nano", ts.nanoseconds)
    }

    private fun JSONObject.optTimestamp(key: String): Timestamp? {
        if (!has("${key}_sec")) return null
        val sec = optLong("${key}_sec", 0L)
        val nano = optInt("${key}_nano", 0)
        return Timestamp(sec, nano)
    }
}
