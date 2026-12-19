package com.example.data.local

import android.content.Context
import android.os.Build
import com.example.data.model.Garment
import com.example.data.model.PlannerEntry
import com.example.data.model.SavedOutfit
import com.example.data.model.UserProfile
import com.example.data.model.WishlistEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class OfflineEncryptionStatus(
    val aes256RecordEncryptionActive: Boolean,
    val sqlCipherDatabaseEncryptionActive: Boolean,
    val hardwareEncryptedPrefsActive: Boolean,
    val lastSyncedEpochMs: Long,
    val cachedGarmentCount: Int
)

/**
 * Repository over AES-256 encrypted Room tables + [EncryptedStorageManager] ([androidx.security.crypto.EncryptedSharedPreferences]).
 * Every cached wardrobe, outfit, planner, profile, and wishlist record is serialized and sealed
 * with AES-256-GCM (unique 96-bit IV + AAD bound to userId/entityType/entityId) before persistence,
 * and on Android devices the Room SQLite database itself is encrypted via SQLCipher.
 */
class EncryptedOfflineCacheStore(
    private val dao: OfflineWardrobeDao,
    private val storageManager: EncryptedStorageManager
) {

    fun observeProfile(userId: String): Flow<UserProfile?> =
        dao.observeProfile(userId)
            .map { entity ->
                entity?.let {
                    storageManager.unsealJson(userId, TYPE_PROFILE, userId, it.sealedPayload)
                        ?.let(OfflineCacheCodec::decodeProfile)
                }
            }
            .flowOn(Dispatchers.IO)

    suspend fun getProfileOnce(userId: String): UserProfile? = withContext(Dispatchers.IO) {
        val entity = dao.getProfileOnce(userId) ?: return@withContext null
        storageManager.unsealJson(userId, TYPE_PROFILE, userId, entity.sealedPayload)
            ?.let(OfflineCacheCodec::decodeProfile)
    }

    suspend fun cacheProfile(userId: String, profile: UserProfile?) = withContext(Dispatchers.IO) {
        if (profile == null) {
            dao.deleteProfile(userId)
            return@withContext
        }
        val normalized = profile.copy(userId = userId)
        val now = System.currentTimeMillis()
        val sealed = storageManager.sealJson(
            userId = userId,
            entityType = TYPE_PROFILE,
            entityId = userId,
            plainJson = OfflineCacheCodec.encodeProfile(normalized)
        )
        dao.upsertProfile(CachedUserProfileEntity(userId = userId, sealedPayload = sealed, updatedAtMs = now))
        storageManager.setLastSyncTimestamp(userId, now)
    }

    fun observeGarments(userId: String): Flow<List<Garment>> =
        dao.observeGarments(userId)
            .map { entities ->
                entities.mapNotNull { entity ->
                    storageManager.unsealJson(userId, TYPE_GARMENT, entity.id, entity.sealedPayload)
                        ?.let(OfflineCacheCodec::decodeGarment)
                }
            }
            .flowOn(Dispatchers.IO)

    suspend fun getGarmentsOnce(userId: String): List<Garment> = withContext(Dispatchers.IO) {
        dao.getGarmentsOnce(userId).mapNotNull { entity ->
            storageManager.unsealJson(userId, TYPE_GARMENT, entity.id, entity.sealedPayload)
                ?.let(OfflineCacheCodec::decodeGarment)
        }
    }

    suspend fun cacheGarments(userId: String, garments: List<Garment>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val entities = garments.mapIndexed { idx, garment ->
            val id = garment.id.ifBlank { "cached_g_${idx}_${garment.name.hashCode()}" }
            val normalized = garment.copy(id = id, userId = userId)
            val tsMs = normalized.updatedAt?.toDate()?.time ?: (now - idx)
            val sealed = storageManager.sealJson(
                userId = userId,
                entityType = TYPE_GARMENT,
                entityId = id,
                plainJson = OfflineCacheCodec.encodeGarment(normalized)
            )
            CachedGarmentEntity(
                id = id,
                userId = userId,
                sealedPayload = sealed,
                updatedAtMs = tsMs
            )
        }
        dao.replaceGarmentsForUser(userId, entities)
        storageManager.setLastSyncTimestamp(userId, now)
    }

    suspend fun upsertGarment(userId: String, garment: Garment) = withContext(Dispatchers.IO) {
        if (garment.id.isBlank()) return@withContext
        val now = System.currentTimeMillis()
        val normalized = garment.copy(userId = userId)
        val sealed = storageManager.sealJson(
            userId = userId,
            entityType = TYPE_GARMENT,
            entityId = garment.id,
            plainJson = OfflineCacheCodec.encodeGarment(normalized)
        )
        dao.upsertGarments(
            listOf(
                CachedGarmentEntity(
                    id = garment.id,
                    userId = userId,
                    sealedPayload = sealed,
                    updatedAtMs = now
                )
            )
        )
        storageManager.setLastSyncTimestamp(userId, now)
    }

    suspend fun deleteGarment(userId: String, garmentId: String) = withContext(Dispatchers.IO) {
        dao.deleteGarment(userId, garmentId)
    }

    fun observeOutfits(userId: String): Flow<List<SavedOutfit>> =
        dao.observeOutfits(userId)
            .map { entities ->
                entities.mapNotNull { entity ->
                    storageManager.unsealJson(userId, TYPE_OUTFIT, entity.id, entity.sealedPayload)
                        ?.let(OfflineCacheCodec::decodeOutfit)
                }
            }
            .flowOn(Dispatchers.IO)

    suspend fun getOutfitsOnce(userId: String): List<SavedOutfit> = withContext(Dispatchers.IO) {
        dao.getOutfitsOnce(userId).mapNotNull { entity ->
            storageManager.unsealJson(userId, TYPE_OUTFIT, entity.id, entity.sealedPayload)
                ?.let(OfflineCacheCodec::decodeOutfit)
        }
    }

    suspend fun cacheOutfits(userId: String, outfits: List<SavedOutfit>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val entities = outfits.mapIndexed { idx, outfit ->
            val id = outfit.id.ifBlank { "cached_o_${idx}_${outfit.title.hashCode()}" }
            val normalized = outfit.copy(id = id, userId = userId)
            val tsMs = normalized.updatedAt?.toDate()?.time ?: (now - idx)
            val sealed = storageManager.sealJson(
                userId = userId,
                entityType = TYPE_OUTFIT,
                entityId = id,
                plainJson = OfflineCacheCodec.encodeOutfit(normalized)
            )
            CachedOutfitEntity(
                id = id,
                userId = userId,
                sealedPayload = sealed,
                updatedAtMs = tsMs
            )
        }
        dao.replaceOutfitsForUser(userId, entities)
        storageManager.setLastSyncTimestamp(userId, now)
    }

    suspend fun upsertOutfit(userId: String, outfit: SavedOutfit) = withContext(Dispatchers.IO) {
        if (outfit.id.isBlank()) return@withContext
        val now = System.currentTimeMillis()
        val normalized = outfit.copy(userId = userId)
        val sealed = storageManager.sealJson(
            userId = userId,
            entityType = TYPE_OUTFIT,
            entityId = outfit.id,
            plainJson = OfflineCacheCodec.encodeOutfit(normalized)
        )
        dao.upsertOutfits(
            listOf(
                CachedOutfitEntity(
                    id = outfit.id,
                    userId = userId,
                    sealedPayload = sealed,
                    updatedAtMs = now
                )
            )
        )
        storageManager.setLastSyncTimestamp(userId, now)
    }

    suspend fun deleteOutfit(userId: String, outfitId: String) = withContext(Dispatchers.IO) {
        dao.deleteOutfit(userId, outfitId)
    }

    fun observePlanner(userId: String): Flow<List<PlannerEntry>> =
        dao.observePlanner(userId)
            .map { entities ->
                entities.mapNotNull { entity ->
                    storageManager.unsealJson(userId, TYPE_PLANNER, entity.id, entity.sealedPayload)
                        ?.let(OfflineCacheCodec::decodePlanner)
                }
            }
            .flowOn(Dispatchers.IO)

    suspend fun getPlannerOnce(userId: String): List<PlannerEntry> = withContext(Dispatchers.IO) {
        dao.getPlannerOnce(userId).mapNotNull { entity ->
            storageManager.unsealJson(userId, TYPE_PLANNER, entity.id, entity.sealedPayload)
                ?.let(OfflineCacheCodec::decodePlanner)
        }
    }

    suspend fun cachePlanner(userId: String, entries: List<PlannerEntry>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val entities = entries.mapIndexed { idx, entry ->
            val id = entry.id.ifBlank { "cached_p_${idx}_${entry.dateKey.hashCode()}" }
            val normalized = entry.copy(id = id, userId = userId)
            val tsMs = normalized.updatedAt?.toDate()?.time ?: (now - idx)
            val sealed = storageManager.sealJson(
                userId = userId,
                entityType = TYPE_PLANNER,
                entityId = id,
                plainJson = OfflineCacheCodec.encodePlanner(normalized)
            )
            CachedPlannerEntity(
                id = id,
                userId = userId,
                dateKeySort = normalized.dateKey,
                sealedPayload = sealed,
                updatedAtMs = tsMs
            )
        }
        dao.replacePlannerForUser(userId, entities)
        storageManager.setLastSyncTimestamp(userId, now)
    }

    suspend fun upsertPlannerEntry(userId: String, entry: PlannerEntry) = withContext(Dispatchers.IO) {
        if (entry.id.isBlank()) return@withContext
        val now = System.currentTimeMillis()
        val normalized = entry.copy(userId = userId)
        val sealed = storageManager.sealJson(
            userId = userId,
            entityType = TYPE_PLANNER,
            entityId = entry.id,
            plainJson = OfflineCacheCodec.encodePlanner(normalized)
        )
        dao.upsertPlanner(
            listOf(
                CachedPlannerEntity(
                    id = entry.id,
                    userId = userId,
                    dateKeySort = normalized.dateKey,
                    sealedPayload = sealed,
                    updatedAtMs = now
                )
            )
        )
        storageManager.setLastSyncTimestamp(userId, now)
    }

    suspend fun deletePlannerEntry(userId: String, entryId: String) = withContext(Dispatchers.IO) {
        dao.deletePlannerEntry(userId, entryId)
    }

    fun observeWishlist(userId: String): Flow<List<WishlistEntry>> =
        dao.observeWishlist(userId)
            .map { entities ->
                entities.mapNotNull { entity ->
                    storageManager.unsealJson(userId, TYPE_WISHLIST, entity.id, entity.sealedPayload)
                        ?.let(OfflineCacheCodec::decodeWishlist)
                }
            }
            .flowOn(Dispatchers.IO)

    suspend fun getWishlistOnce(userId: String): List<WishlistEntry> = withContext(Dispatchers.IO) {
        dao.getWishlistOnce(userId).mapNotNull { entity ->
            storageManager.unsealJson(userId, TYPE_WISHLIST, entity.id, entity.sealedPayload)
                ?.let(OfflineCacheCodec::decodeWishlist)
        }
    }

    suspend fun cacheWishlist(userId: String, entries: List<WishlistEntry>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val entities = entries.mapIndexed { idx, entry ->
            val id = entry.id.ifBlank { "wish_${entry.productId}" }
            val normalized = entry.copy(id = id, userId = userId)
            val tsMs = normalized.updatedAt?.toDate()?.time ?: (now - idx)
            val sealed = storageManager.sealJson(
                userId = userId,
                entityType = TYPE_WISHLIST,
                entityId = id,
                plainJson = OfflineCacheCodec.encodeWishlist(normalized)
            )
            CachedWishlistEntity(
                id = id,
                userId = userId,
                sealedPayload = sealed,
                updatedAtMs = tsMs
            )
        }
        dao.replaceWishlistForUser(userId, entities)
        storageManager.setLastSyncTimestamp(userId, now)
    }

    suspend fun upsertWishlistEntry(userId: String, entry: WishlistEntry) = withContext(Dispatchers.IO) {
        val id = entry.id.ifBlank { "wish_${entry.productId}" }
        if (id.isBlank()) return@withContext
        val now = System.currentTimeMillis()
        val normalized = entry.copy(id = id, userId = userId)
        val sealed = storageManager.sealJson(
            userId = userId,
            entityType = TYPE_WISHLIST,
            entityId = id,
            plainJson = OfflineCacheCodec.encodeWishlist(normalized)
        )
        dao.upsertWishlist(
            listOf(
                CachedWishlistEntity(
                    id = id,
                    userId = userId,
                    sealedPayload = sealed,
                    updatedAtMs = now
                )
            )
        )
        storageManager.setLastSyncTimestamp(userId, now)
    }

    suspend fun deleteWishlistEntry(userId: String, wishlistId: String) = withContext(Dispatchers.IO) {
        dao.deleteWishlistEntry(userId, wishlistId)
    }

    suspend fun getEncryptionStatus(userId: String): OfflineEncryptionStatus = withContext(Dispatchers.IO) {
        OfflineEncryptionStatus(
            aes256RecordEncryptionActive = true,
            sqlCipherDatabaseEncryptionActive = !Build.FINGERPRINT.equals("robolectric", ignoreCase = true),
            hardwareEncryptedPrefsActive = storageManager.isUsingHardwareEncryptedPrefs,
            lastSyncedEpochMs = storageManager.getLastSyncTimestamp(userId),
            cachedGarmentCount = dao.getGarmentsOnce(userId).size
        )
    }

    suspend fun clearUserCache(userId: String) = withContext(Dispatchers.IO) {
        dao.clearAllForUser(userId)
        storageManager.clearUserMetadata(userId)
    }

    suspend fun wipeAllEncryptedStorage(userId: String) = withContext(Dispatchers.IO) {
        dao.clearAllForUser(userId)
        storageManager.clearAll()
    }

    companion object {
        const val TYPE_PROFILE = "profile"
        const val TYPE_GARMENT = "garment"
        const val TYPE_OUTFIT = "outfit"
        const val TYPE_PLANNER = "planner"
        const val TYPE_WISHLIST = "wishlist"

        @Volatile
        private var instance: EncryptedOfflineCacheStore? = null

        fun getInstance(context: Context): EncryptedOfflineCacheStore {
            return instance ?: synchronized(this) {
                val appContext = context.applicationContext
                val storageManager = EncryptedStorageManager.getInstance(appContext)
                val db = OfflineWardrobeDatabase.getInstance(appContext, storageManager)
                instance ?: EncryptedOfflineCacheStore(db.wardrobeDao(), storageManager)
                    .also { instance = it }
            }
        }
    }
}
