package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.cleanupAllLocalWardrobeFiles
import com.example.core.deleteManagedGarmentImageIfOrphaned
import com.example.core.handleFirestoreError
import com.example.core.sanitizeGarmentImageUri
import com.example.data.model.CatalogData
import com.example.data.model.FeedbackAction
import com.example.data.model.Garment
import com.example.data.model.PlannerEntry
import com.example.data.model.RecommendationFeedback
import com.example.data.model.SavedOutfit
import com.example.data.model.UserProfile
import com.example.data.model.WishlistEntry
import com.example.data.model.isValidFirestoreId
import com.example.data.model.sanitizeFirestoreDocId
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

data class GarmentFlagUpdate(
    val garmentId: String,
    val favorite: Boolean,
    val inLaundry: Boolean,
    val archived: Boolean,
    val wearCount: Long,
    val lastWornDate: String
)

interface WardrobeDataSource {
    val isGuest: Boolean
    fun observeProfile(userId: String): Flow<UserProfile?>
    fun observeGarments(userId: String): Flow<List<Garment>>
    fun observeOutfits(userId: String): Flow<List<SavedOutfit>>
    fun observePlanner(userId: String): Flow<List<PlannerEntry>>
    fun observeWishlist(userId: String): Flow<List<WishlistEntry>>

    suspend fun saveProfile(userId: String, profile: UserProfile): Result<Unit>
    suspend fun addGarment(userId: String, garment: Garment): Result<String>
    suspend fun updateGarment(userId: String, garment: Garment): Result<Unit>
    suspend fun toggleGarmentFlags(
        userId: String,
        garmentId: String,
        favorite: Boolean,
        inLaundry: Boolean,
        archived: Boolean,
        wearCount: Long,
        lastWornDate: String
    ): Result<Unit>
    suspend fun batchUpdateGarmentFlags(
        userId: String,
        updates: List<GarmentFlagUpdate>
    ): Result<Int>
    suspend fun deleteGarment(userId: String, garmentId: String): Result<Unit>
    suspend fun seedStarterCapsule(userId: String): Result<Unit>

    suspend fun saveOutfit(userId: String, outfit: SavedOutfit): Result<String>
    suspend fun toggleOutfitFavorite(userId: String, outfitId: String, favorite: Boolean, wearCount: Long): Result<Unit>
    suspend fun deleteOutfit(userId: String, outfitId: String): Result<Unit>

    suspend fun savePlannerEntry(userId: String, entry: PlannerEntry): Result<String>
    suspend fun markPlannerWorn(userId: String, entry: PlannerEntry): Result<Unit>
    suspend fun deletePlannerEntry(userId: String, entryId: String): Result<Unit>

    suspend fun saveWishlistEntry(userId: String, entry: WishlistEntry): Result<Unit>
    suspend fun deleteWishlistEntry(userId: String, wishlistId: String): Result<Unit>

    suspend fun recordFeedback(userId: String, signature: String, action: FeedbackAction, occasion: String): Result<Unit>
    suspend fun exportUserDataJson(userId: String): Result<String>
    suspend fun deleteAllUserData(userId: String): Result<Unit>
}

class GuestWardrobeDataSource(
    private val appContext: Context? = null
) : WardrobeDataSource {
    override val isGuest: Boolean = true

    private val _profile = MutableStateFlow<UserProfile?>(
        UserProfile(
            userId = "guest",
            preferredName = "Guest Stylist",
            aesthetics = listOf("Minimalist", "Indo-Western"),
            categories = listOf("Ethnic", "Tops", "Bottoms", "Outerwear", "Footwear"),
            occasions = listOf("Work", "Festive", "Travel"),
            climateCity = "Bengaluru",
            onboardingCompleted = false
        )
    )
    private val _garments = MutableStateFlow(CatalogData.starterCapsuleGarments("guest"))
    private val _outfits = MutableStateFlow<List<SavedOutfit>>(emptyList())
    private val _planner = MutableStateFlow<List<PlannerEntry>>(
        listOf(
            PlannerEntry(
                id = "guest_plan_1",
                userId = "guest",
                dateKey = "2026-12-16",
                occasion = "Evening Gallery & Dinner",
                outfitTitle = "Ivory Bandhgala & Navy Tailored Edit",
                garmentIds = listOf("demo_bandhgala_ivory", "demo_shirt_giza", "demo_trouser_navy", "demo_loafer_cognac"),
                worn = false,
                notes = "Keep brass watch on wrist for warm contrast."
            )
        )
    )
    private val _wishlist = MutableStateFlow<List<WishlistEntry>>(emptyList())

    fun snapshotForMigration(): GuestSnapshot = GuestSnapshot(
        profile = _profile.value,
        garments = _garments.value,
        outfits = _outfits.value,
        planner = _planner.value,
        wishlist = _wishlist.value
    )

    fun clearAfterMigration() {
        _garments.value = emptyList()
        _outfits.value = emptyList()
        _planner.value = emptyList()
        _wishlist.value = emptyList()
        _profile.value = UserProfile(
            userId = "guest",
            preferredName = "Guest Stylist",
            onboardingCompleted = false
        )
    }

    override fun observeProfile(userId: String): Flow<UserProfile?> = _profile.asStateFlow()
    override fun observeGarments(userId: String): Flow<List<Garment>> = _garments.asStateFlow()
    override fun observeOutfits(userId: String): Flow<List<SavedOutfit>> = _outfits.asStateFlow()
    override fun observePlanner(userId: String): Flow<List<PlannerEntry>> = _planner.asStateFlow()
    override fun observeWishlist(userId: String): Flow<List<WishlistEntry>> = _wishlist.asStateFlow()

    override suspend fun saveProfile(userId: String, profile: UserProfile): Result<Unit> {
        _profile.value = profile.copy(userId = "guest")
        return Result.success(Unit)
    }

    override suspend fun addGarment(userId: String, garment: Garment): Result<String> {
        val id = "guest_g_${UUID.randomUUID().toString().take(8)}"
        val sanitized = garment.copy(
            id = id,
            userId = "guest",
            imageUri = sanitizeGarmentImageUri(garment.imageUri)
        )
        _garments.update { listOf(sanitized) + it }
        return Result.success(id)
    }

    override suspend fun updateGarment(userId: String, garment: Garment): Result<Unit> {
        val sanitized = garment.copy(imageUri = sanitizeGarmentImageUri(garment.imageUri))
        _garments.update { list -> list.map { if (it.id == garment.id) sanitized else it } }
        return Result.success(Unit)
    }

    override suspend fun toggleGarmentFlags(
        userId: String,
        garmentId: String,
        favorite: Boolean,
        inLaundry: Boolean,
        archived: Boolean,
        wearCount: Long,
        lastWornDate: String
    ): Result<Unit> {
        _garments.update { list ->
            list.map {
                if (it.id == garmentId) {
                    it.copy(
                        favorite = favorite,
                        inLaundry = inLaundry,
                        archived = archived,
                        wearCount = wearCount,
                        lastWornDate = lastWornDate
                    )
                } else it
            }
        }
        return Result.success(Unit)
    }

    override suspend fun batchUpdateGarmentFlags(
        userId: String,
        updates: List<GarmentFlagUpdate>
    ): Result<Int> {
        if (updates.isEmpty()) return Result.success(0)
        val byId = updates.associateBy { it.garmentId }
        var count = 0
        _garments.update { list ->
            list.map { garment ->
                val upd = byId[garment.id]
                if (upd != null) {
                    count++
                    garment.copy(
                        favorite = upd.favorite,
                        inLaundry = upd.inLaundry,
                        archived = upd.archived,
                        wearCount = upd.wearCount.coerceIn(0L, 100_000L),
                        lastWornDate = upd.lastWornDate.trim().take(30)
                    )
                } else {
                    garment
                }
            }
        }
        return Result.success(count)
    }

    override suspend fun deleteGarment(userId: String, garmentId: String): Result<Unit> {
        val targetUri = _garments.value.firstOrNull { it.id == garmentId }?.imageUri.orEmpty()
        _garments.update { list -> list.filterNot { it.id == garmentId } }
        if (appContext != null && targetUri.isNotBlank()) {
            deleteManagedGarmentImageIfOrphaned(
                context = appContext,
                imageUri = targetUri,
                remainingImageUris = _garments.value.map { it.imageUri }
            )
        }
        return Result.success(Unit)
    }

    override suspend fun seedStarterCapsule(userId: String): Result<Unit> {
        val existingNames = _garments.value.map { it.name }.toSet()
        val missing = CatalogData.starterCapsuleGarments("guest").filter { it.name !in existingNames }
        _garments.update { it + missing }
        return Result.success(Unit)
    }

    override suspend fun saveOutfit(userId: String, outfit: SavedOutfit): Result<String> {
        val id = outfit.id.ifBlank { "guest_o_${UUID.randomUUID().toString().take(8)}" }
        val saved = outfit.copy(id = id, userId = "guest")
        _outfits.update { list ->
            if (list.any { it.id == id }) list.map { if (it.id == id) saved else it } else listOf(saved) + list
        }
        return Result.success(id)
    }

    override suspend fun toggleOutfitFavorite(userId: String, outfitId: String, favorite: Boolean, wearCount: Long): Result<Unit> {
        _outfits.update { list ->
            list.map { if (it.id == outfitId) it.copy(favorite = favorite, wearCount = wearCount) else it }
        }
        return Result.success(Unit)
    }

    override suspend fun deleteOutfit(userId: String, outfitId: String): Result<Unit> {
        _outfits.update { list -> list.filterNot { it.id == outfitId } }
        return Result.success(Unit)
    }

    override suspend fun savePlannerEntry(userId: String, entry: PlannerEntry): Result<String> {
        val id = entry.id.ifBlank { "guest_p_${UUID.randomUUID().toString().take(8)}" }
        val saved = entry.copy(id = id, userId = "guest")
        _planner.update { list ->
            if (list.any { it.id == id }) list.map { if (it.id == id) saved else it } else listOf(saved) + list
        }
        return Result.success(id)
    }

    override suspend fun markPlannerWorn(userId: String, entry: PlannerEntry): Result<Unit> {
        _planner.update { list ->
            list.map { if (it.id == entry.id) entry.copy(worn = !entry.worn) else it }
        }
        return Result.success(Unit)
    }

    override suspend fun deletePlannerEntry(userId: String, entryId: String): Result<Unit> {
        _planner.update { list -> list.filterNot { it.id == entryId } }
        return Result.success(Unit)
    }

    override suspend fun saveWishlistEntry(userId: String, entry: WishlistEntry): Result<Unit> {
        val id = entry.id.ifBlank { "wish_${entry.productId}" }
        val saved = entry.copy(id = id, userId = "guest")
        _wishlist.update { list ->
            if (list.any { it.productId == entry.productId }) list.map { if (it.productId == entry.productId) saved else it } else listOf(saved) + list
        }
        return Result.success(Unit)
    }

    override suspend fun deleteWishlistEntry(userId: String, wishlistId: String): Result<Unit> {
        _wishlist.update { list -> list.filterNot { it.id == wishlistId || it.productId == wishlistId } }
        return Result.success(Unit)
    }

    override suspend fun recordFeedback(userId: String, signature: String, action: FeedbackAction, occasion: String): Result<Unit> =
        Result.success(Unit)

    override suspend fun exportUserDataJson(userId: String): Result<String> {
        val root = JSONObject().apply {
            put("mode", "guest_local")
            put("preferredName", _profile.value?.preferredName ?: "Guest")
            put("garmentsCount", _garments.value.size)
            put("outfitsCount", _outfits.value.size)
            put("plannerCount", _planner.value.size)
            put("wishlistCount", _wishlist.value.size)
            put("garments", JSONArray(_garments.value.map { g ->
                JSONObject().apply {
                    put("id", g.id)
                    put("name", g.name)
                    put("category", g.category)
                    put("color", g.color)
                    put("fabric", g.fabric)
                    put("priceInr", g.priceInr)
                    put("wearCount", g.wearCount)
                }
            }))
            put("outfits", JSONArray(_outfits.value.map { o ->
                JSONObject().apply {
                    put("id", o.id)
                    put("title", o.title)
                    put("occasion", o.occasion)
                    put("garmentIds", JSONArray(o.garmentIds))
                    put("favorite", o.favorite)
                    put("wearCount", o.wearCount)
                }
            }))
            put("planner", JSONArray(_planner.value.map { p ->
                JSONObject().apply {
                    put("id", p.id)
                    put("dateKey", p.dateKey)
                    put("occasion", p.occasion)
                    put("outfitTitle", p.outfitTitle)
                    put("worn", p.worn)
                }
            }))
            put("wishlist", JSONArray(_wishlist.value.map { w ->
                JSONObject().apply {
                    put("productId", w.productId)
                    put("productName", w.productName)
                    put("brand", w.brand)
                    put("targetPriceInr", w.targetPriceInr)
                    put("currentBestPriceInr", w.currentBestPriceInr)
                    put("alertEnabled", w.alertEnabled)
                }
            }))
        }
        return Result.success(root.toString(2))
    }

    override suspend fun deleteAllUserData(userId: String): Result<Unit> {
        _garments.value = emptyList()
        _outfits.value = emptyList()
        _planner.value = emptyList()
        _wishlist.value = emptyList()
        _profile.value = UserProfile(userId = "guest", preferredName = "Guest Stylist", onboardingCompleted = false)
        appContext?.let { cleanupAllLocalWardrobeFiles(it) }
        return Result.success(Unit)
    }
}

data class GuestSnapshot(
    val profile: UserProfile?,
    val garments: List<Garment>,
    val outfits: List<SavedOutfit>,
    val planner: List<PlannerEntry>,
    val wishlist: List<WishlistEntry>
)

class FirestoreWardrobeDataSource(
    private val db: FirebaseFirestore,
    private val appContext: Context? = null
) : WardrobeDataSource {

    constructor(context: Context) : this(
        createConfiguredFirestore(context.applicationContext),
        context.applicationContext
    )

    override val isGuest: Boolean = false
    private val auth = Firebase.auth

    companion object {
        const val MAX_SUBCOLLECTION_DOCS = 300L
        const val MAX_EXPORT_DOCS_PER_COLLECTION = 500L
        const val DELETE_PAGE_SIZE = 400L
        const val FIRESTORE_CACHE_SIZE_BYTES = 50L * 1024L * 1024L

        @Volatile
        private var cacheConfigured = false

        private fun createConfiguredFirestore(appContext: Context): FirebaseFirestore {
            val instance = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
            if (!cacheConfigured) {
                synchronized(this) {
                    if (!cacheConfigured) {
                        runCatching {
                            instance.firestoreSettings = firestoreSettings {
                                setLocalCacheSettings(
                                    persistentCacheSettings {
                                        setSizeBytes(FIRESTORE_CACHE_SIZE_BYTES)
                                    }
                                )
                            }
                        }
                        cacheConfigured = true
                    }
                }
            }
            return instance
        }
    }

    private fun requireUserId(expectedUserId: String): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(!user.isAnonymous && user.providerData.none { it.providerId == "anonymous" }) {
            "Anonymous sessions are not permitted to access cloud storage."
        }
        check(user.email.isNullOrBlank() || user.isEmailVerified) {
            "Verified email session is required before accessing cloud storage."
        }
        val uid = user.uid
        require(isValidFirestoreId(uid)) { "Invalid user identifier." }
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        return uid
    }

    override fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId(userId)
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    unwrapAndThrow(error, OperationType.GET, docRef.path, uid)
                }
        )
    }

    override fun observeGarments(userId: String): Flow<List<Garment>> =
        observeSubcollection(userId, "garments", Garment::class.java, "updatedAt", Query.Direction.DESCENDING)

    override fun observeOutfits(userId: String): Flow<List<SavedOutfit>> =
        observeSubcollection(userId, "outfits", SavedOutfit::class.java, "updatedAt", Query.Direction.DESCENDING)

    override fun observePlanner(userId: String): Flow<List<PlannerEntry>> =
        observeSubcollection(userId, "planner", PlannerEntry::class.java, "dateKey", Query.Direction.ASCENDING)

    override fun observeWishlist(userId: String): Flow<List<WishlistEntry>> =
        observeSubcollection(userId, "wishlist", WishlistEntry::class.java, "updatedAt", Query.Direction.DESCENDING)

    private fun <T : Any> observeSubcollection(
        userId: String,
        subcollection: String,
        clazz: Class<T>,
        orderByField: String,
        orderDirection: Query.Direction
    ): Flow<List<T>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/$subcollection"
        emitAll(
            db.collection("users").document(uid).collection(subcollection)
                .whereEqualTo("userId", uid)
                .orderBy(orderByField, orderDirection)
                .limit(MAX_SUBCOLLECTION_DOCS)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndThrow(error, OperationType.LIST, path, uid)
                }
        )
    }

    private fun unwrapAndThrow(
        error: Throwable,
        opType: OperationType,
        path: String,
        uid: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, opType, path)
        }
        throw error
    }

    override suspend fun saveProfile(userId: String, profile: UserProfile): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(profile.toUpdateMap()).await()
            } else {
                docRef.set(profile.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun addGarment(userId: String, garment: Garment): Result<String> {
        var path = "users/$userId/garments"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("garments").document()
            path = docRef.path
            docRef.set(garment.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateGarment(userId: String, garment: Garment): Result<Unit> {
        val path = "users/$userId/garments/${garment.id}"
        return try {
            val uid = requireUserId(userId)
            require(isValidFirestoreId(garment.id)) { "Invalid garment ID" }
            db.collection("users").document(uid).collection("garments").document(garment.id)
                .update(garment.toEditMap())
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun toggleGarmentFlags(
        userId: String,
        garmentId: String,
        favorite: Boolean,
        inLaundry: Boolean,
        archived: Boolean,
        wearCount: Long,
        lastWornDate: String
    ): Result<Unit> {
        val path = "users/$userId/garments/$garmentId"
        return try {
            val uid = requireUserId(userId)
            require(isValidFirestoreId(garmentId)) { "Invalid garment ID" }
            db.collection("users").document(uid).collection("garments").document(garmentId)
                .update(
                    mapOf(
                        "favorite" to favorite,
                        "inLaundry" to inLaundry,
                        "archived" to archived,
                        "wearCount" to wearCount.coerceIn(0L, 100_000L),
                        "lastWornDate" to lastWornDate.trim().take(30),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun batchUpdateGarmentFlags(
        userId: String,
        updates: List<GarmentFlagUpdate>
    ): Result<Int> {
        val validUpdates = updates.filter { isValidFirestoreId(it.garmentId) }
        if (validUpdates.isEmpty()) return Result.success(0)
        val path = "users/$userId/garments"
        return try {
            val uid = requireUserId(userId)
            val garmentsCol = db.collection("users").document(uid).collection("garments")
            var updatedCount = 0
            validUpdates.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { upd ->
                    val docRef = garmentsCol.document(upd.garmentId)
                    batch.update(
                        docRef,
                        mapOf(
                            "favorite" to upd.favorite,
                            "inLaundry" to upd.inLaundry,
                            "archived" to upd.archived,
                            "wearCount" to upd.wearCount.coerceIn(0L, 100_000L),
                            "lastWornDate" to upd.lastWornDate.trim().take(30),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    updatedCount++
                }
                batch.commit().await()
            }
            Result.success(updatedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteGarment(userId: String, garmentId: String): Result<Unit> {
        val path = "users/$userId/garments/$garmentId"
        return try {
            val uid = requireUserId(userId)
            require(isValidFirestoreId(garmentId)) { "Invalid garment ID" }
            val docRef = db.collection("users").document(uid).collection("garments").document(garmentId)
            val targetImageUri = runCatching { docRef.get().await().getString("imageUri").orEmpty() }.getOrDefault("")
            docRef.delete().await()
            if (appContext != null && targetImageUri.isNotBlank()) {
                val stillReferenced = runCatching {
                    db.collection("users").document(uid).collection("garments")
                        .whereEqualTo("userId", uid)
                        .whereEqualTo("imageUri", targetImageUri)
                        .limit(1)
                        .get()
                        .await()
                        .documents
                        .isNotEmpty()
                }.getOrDefault(false)
                if (!stillReferenced) {
                    deleteManagedGarmentImageIfOrphaned(appContext, targetImageUri, emptyList())
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun seedStarterCapsule(userId: String): Result<Unit> {
        val path = "users/$userId/garments"
        return try {
            val uid = requireUserId(userId)
            val batch = db.batch()
            val col = db.collection("users").document(uid).collection("garments")
            CatalogData.starterCapsuleGarments(uid).forEach { garment ->
                val docRef = col.document()
                batch.set(docRef, garment.toCreateMap(uid))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun saveOutfit(userId: String, outfit: SavedOutfit): Result<String> {
        var path = "users/$userId/outfits"
        return try {
            val uid = requireUserId(userId)
            val col = db.collection("users").document(uid).collection("outfits")
            val validExistingId = outfit.id.takeIf { isValidFirestoreId(it) }
            val docRef = if (validExistingId != null) col.document(validExistingId) else col.document()
            path = docRef.path
            val existing = if (validExistingId != null) docRef.get().await().exists() else false
            if (existing) {
                docRef.update(outfit.toUpdateMap()).await()
            } else {
                docRef.set(outfit.toCreateMap(uid)).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun toggleOutfitFavorite(
        userId: String,
        outfitId: String,
        favorite: Boolean,
        wearCount: Long
    ): Result<Unit> {
        val path = "users/$userId/outfits/$outfitId"
        return try {
            val uid = requireUserId(userId)
            require(isValidFirestoreId(outfitId)) { "Invalid outfit ID" }
            db.collection("users").document(uid).collection("outfits").document(outfitId)
                .update(
                    mapOf(
                        "favorite" to favorite,
                        "wearCount" to wearCount.coerceIn(0L, 100_000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteOutfit(userId: String, outfitId: String): Result<Unit> {
        val path = "users/$userId/outfits/$outfitId"
        return try {
            val uid = requireUserId(userId)
            require(isValidFirestoreId(outfitId)) { "Invalid outfit ID" }
            db.collection("users").document(uid).collection("outfits").document(outfitId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun savePlannerEntry(userId: String, entry: PlannerEntry): Result<String> {
        var path = "users/$userId/planner"
        return try {
            val uid = requireUserId(userId)
            val col = db.collection("users").document(uid).collection("planner")
            val validExistingId = entry.id.takeIf { isValidFirestoreId(it) }
            val docRef = if (validExistingId != null) col.document(validExistingId) else col.document()
            path = docRef.path
            val existing = if (validExistingId != null) docRef.get().await().exists() else false
            if (existing) {
                docRef.update(entry.toUpdateMap()).await()
            } else {
                docRef.set(entry.toCreateMap(uid)).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun markPlannerWorn(userId: String, entry: PlannerEntry): Result<Unit> {
        val path = "users/$userId/planner/${entry.id}"
        return try {
            val uid = requireUserId(userId)
            require(isValidFirestoreId(entry.id)) { "Invalid planner entry ID" }
            db.collection("users").document(uid).collection("planner").document(entry.id)
                .update(
                    mapOf(
                        "worn" to !entry.worn,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deletePlannerEntry(userId: String, entryId: String): Result<Unit> {
        val path = "users/$userId/planner/$entryId"
        return try {
            val uid = requireUserId(userId)
            require(isValidFirestoreId(entryId)) { "Invalid planner entry ID" }
            db.collection("users").document(uid).collection("planner").document(entryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun saveWishlistEntry(userId: String, entry: WishlistEntry): Result<Unit> {
        val docId = sanitizeFirestoreDocId(entry.id.ifBlank { "wish_${entry.productId}" }, "wish")
        val path = "users/$userId/wishlist/$docId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("wishlist").document(docId)
            if (docRef.get().await().exists()) {
                docRef.update(entry.toUpdateMap()).await()
            } else {
                docRef.set(entry.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteWishlistEntry(userId: String, wishlistId: String): Result<Unit> {
        val path = "users/$userId/wishlist/$wishlistId"
        return try {
            val uid = requireUserId(userId)
            require(isValidFirestoreId(wishlistId)) { "Invalid wishlist ID" }
            db.collection("users").document(uid).collection("wishlist").document(wishlistId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun recordFeedback(
        userId: String,
        signature: String,
        action: FeedbackAction,
        occasion: String
    ): Result<Unit> {
        var path = "users/$userId/feedback"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("feedback").document()
            path = docRef.path
            val feedback = RecommendationFeedback(
                userId = uid,
                outfitSignature = signature,
                action = action.wireValue,
                occasion = occasion
            )
            docRef.set(feedback.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun migrateGuestSnapshot(userId: String, snapshot: GuestSnapshot): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val userRef = db.collection("users").document(uid)
            val existingProfileSnap = userRef.get().await()
            val guestProfile = snapshot.profile
            if (!existingProfileSnap.exists() && guestProfile != null) {
                userRef.set(guestProfile.copy(userId = uid).toCreateMap(uid)).await()
            } else if (existingProfileSnap.exists() && guestProfile != null) {
                val existingCompleted = existingProfileSnap.getBoolean("onboardingCompleted") == true
                if (!existingCompleted && guestProfile.onboardingCompleted) {
                    userRef.update(guestProfile.copy(userId = uid).toUpdateMap()).await()
                }
            }

            val garmentIdMap = mutableMapOf<String, String>()
            val garmentsCol = userRef.collection("garments")
            val existingGarmentDocs = garmentsCol.whereEqualTo("userId", uid).get().await().documents
            val existingByNameAndCat = existingGarmentDocs.associateBy { doc ->
                val n = doc.getString("name").orEmpty().trim().lowercase(Locale.US)
                val c = doc.getString("category").orEmpty().trim().lowercase(Locale.US)
                "$n|$c"
            }

            val garmentsToMigrate = if (existingGarmentDocs.isEmpty()) {
                snapshot.garments
            } else {
                snapshot.garments.filter { garment ->
                    val key = "${garment.name.trim().lowercase(Locale.US)}|${garment.category.trim().lowercase(Locale.US)}"
                    val matchedExisting = existingByNameAndCat[key]
                    if (matchedExisting != null) {
                        if (garment.id.isNotBlank()) garmentIdMap[garment.id] = matchedExisting.id
                        false
                    } else {
                        !garment.id.startsWith("demo_")
                    }
                }
            }

            if (garmentsToMigrate.isNotEmpty()) {
                garmentsToMigrate.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { garment ->
                        val targetId = if (garment.id.isNotBlank()) {
                            sanitizeFirestoreDocId("mig_${garment.id}", "mig_g")
                        } else {
                            garmentsCol.document().id
                        }
                        val targetDoc = garmentsCol.document(targetId)
                        if (garment.id.isNotBlank()) garmentIdMap[garment.id] = targetDoc.id
                        batch.set(targetDoc, garment.copy(id = "").toCreateMap(uid))
                    }
                    batch.commit().await()
                }
            }

            val outfitIdMap = mutableMapOf<String, String>()
            snapshot.outfits.forEach { outfit ->
                val remappedGarmentIds = outfit.garmentIds.map { gid -> garmentIdMap[gid] ?: gid }
                val deterministicId = if (outfit.id.isNotBlank()) {
                    sanitizeFirestoreDocId("mig_${outfit.id}", "mig_o")
                } else {
                    ""
                }
                val newOutfitId = saveOutfit(
                    uid,
                    outfit.copy(id = deterministicId, garmentIds = remappedGarmentIds)
                ).getOrThrow()
                if (outfit.id.isNotBlank()) outfitIdMap[outfit.id] = newOutfitId
            }

            snapshot.planner.forEach { entry ->
                val remappedGarmentIds = entry.garmentIds.map { gid -> garmentIdMap[gid] ?: gid }
                val remappedOutfitId = outfitIdMap[entry.outfitId] ?: entry.outfitId
                val deterministicId = if (entry.id.isNotBlank()) {
                    sanitizeFirestoreDocId("mig_${entry.id}", "mig_p")
                } else {
                    ""
                }
                savePlannerEntry(
                    uid,
                    entry.copy(id = deterministicId, outfitId = remappedOutfitId, garmentIds = remappedGarmentIds)
                ).getOrThrow()
            }

            snapshot.wishlist.forEach { wish ->
                saveWishlistEntry(uid, wish).getOrThrow()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun exportUserDataJson(userId: String): Result<String> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val userDoc = db.collection("users").document(uid).get().await()
            val garments = db.collection("users").document(uid).collection("garments")
                .whereEqualTo("userId", uid)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(MAX_EXPORT_DOCS_PER_COLLECTION)
                .get().await().documents
            val outfits = db.collection("users").document(uid).collection("outfits")
                .whereEqualTo("userId", uid)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(MAX_EXPORT_DOCS_PER_COLLECTION)
                .get().await().documents
            val planner = db.collection("users").document(uid).collection("planner")
                .whereEqualTo("userId", uid)
                .orderBy("dateKey", Query.Direction.ASCENDING)
                .limit(MAX_EXPORT_DOCS_PER_COLLECTION)
                .get().await().documents
            val wishlist = db.collection("users").document(uid).collection("wishlist")
                .whereEqualTo("userId", uid)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(MAX_EXPORT_DOCS_PER_COLLECTION)
                .get().await().documents
            val feedback = db.collection("users").document(uid).collection("feedback")
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(MAX_EXPORT_DOCS_PER_COLLECTION)
                .get().await().documents

            val truncated = listOf(garments, outfits, planner, wishlist, feedback)
                .any { it.size >= MAX_EXPORT_DOCS_PER_COLLECTION.toInt() }

            val root = JSONObject().apply {
                put("userId", uid)
                put("truncated", truncated)
                put("profile", mapToJsonObject(userDoc.data))
                put("garments", JSONArray(garments.map { docToJsonObject(it) }))
                put("outfits", JSONArray(outfits.map { docToJsonObject(it) }))
                put("planner", JSONArray(planner.map { docToJsonObject(it) }))
                put("wishlist", JSONArray(wishlist.map { docToJsonObject(it) }))
                put("feedback", JSONArray(feedback.map { docToJsonObject(it) }))
            }
            Result.success(root.toString(2))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteAllUserData(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val subcollections = listOf("garments", "outfits", "planner", "wishlist", "feedback")
            for (sub in subcollections) {
                val colRef = db.collection("users").document(uid).collection(sub)
                while (true) {
                    val page = colRef
                        .whereEqualTo("userId", uid)
                        .limit(DELETE_PAGE_SIZE)
                        .get()
                        .await()
                        .documents
                    if (page.isEmpty()) break
                    val batch = db.batch()
                    page.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                    if (page.size < DELETE_PAGE_SIZE.toInt()) break
                }
            }
            db.collection("users").document(uid).delete().await()
            appContext?.let { cleanupAllLocalWardrobeFiles(it) }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun docToJsonObject(doc: DocumentSnapshot): JSONObject =
        mapToJsonObject(doc.data).apply {
            put("id", doc.id)
        }

    private fun mapToJsonObject(data: Map<String, Any>?): JSONObject {
        val obj = JSONObject()
        data?.forEach { (key, value) ->
            obj.put(key, toJsonCompatibleValue(value))
        }
        return obj
    }

    private fun toJsonCompatibleValue(value: Any?): Any = when (value) {
        null -> JSONObject.NULL
        is Timestamp -> {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            fmt.format(value.toDate())
        }
        is Map<*, *> -> {
            val nested = JSONObject()
            value.forEach { (k, v) ->
                if (k != null) nested.put(k.toString(), toJsonCompatibleValue(v))
            }
            nested
        }
        is Iterable<*> -> {
            val arr = JSONArray()
            value.forEach { arr.put(toJsonCompatibleValue(it)) }
            arr
        }
        else -> value
    }
}
