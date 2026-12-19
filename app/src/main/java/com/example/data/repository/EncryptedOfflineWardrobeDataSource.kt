package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.local.EncryptedOfflineCacheStore
import com.example.data.model.FeedbackAction
import com.example.data.model.Garment
import com.example.data.model.PlannerEntry
import com.example.data.model.SavedOutfit
import com.example.data.model.UserProfile
import com.example.data.model.WishlistEntry
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Offline-resilient [WardrobeDataSource] decorator:
 * - Mirrors authenticated Firestore snapshots into the AES-256 encrypted Room + SQLCipher cache.
 * - Immediately hydrates UI from encrypted local cache on launch (including airplane/offline starts).
 * - Preserves strict security semantics: permission/auth errors clear cached session records and surface normally,
 *   while transient connectivity/unavailable errors seamlessly fall back to the encrypted local cache.
 */
class EncryptedOfflineWardrobeDataSource(
    private val remote: WardrobeDataSource,
    private val cache: EncryptedOfflineCacheStore
) : WardrobeDataSource {

    override val isGuest: Boolean get() = remote.isGuest

    override fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val cached = cache.getProfileOnce(userId)
        if (cached != null) {
            emit(cached)
        }
        var emittedRemote = false
        emitAll(
            remote.observeProfile(userId)
                .onEach { profile ->
                    emittedRemote = true
                    runCatching { cache.cacheProfile(userId, profile) }
                }
                .catch { error ->
                    handleOfflineFallback(error, userId, hasCached = cached != null || emittedRemote) {
                        emitAll(cache.observeProfile(userId))
                    }
                }
        )
    }

    override fun observeGarments(userId: String): Flow<List<Garment>> = flow {
        val cached = cache.getGarmentsOnce(userId)
        if (cached.isNotEmpty()) {
            emit(cached)
        }
        var emittedRemote = false
        emitAll(
            remote.observeGarments(userId)
                .onEach { garments ->
                    emittedRemote = true
                    runCatching { cache.cacheGarments(userId, garments) }
                }
                .catch { error ->
                    handleOfflineFallback(error, userId, hasCached = true) {
                        emitAll(cache.observeGarments(userId))
                    }
                }
        )
    }

    override fun observeOutfits(userId: String): Flow<List<SavedOutfit>> = flow {
        val cached = cache.getOutfitsOnce(userId)
        if (cached.isNotEmpty()) {
            emit(cached)
        }
        var emittedRemote = false
        emitAll(
            remote.observeOutfits(userId)
                .onEach { outfits ->
                    emittedRemote = true
                    runCatching { cache.cacheOutfits(userId, outfits) }
                }
                .catch { error ->
                    handleOfflineFallback(error, userId, hasCached = true) {
                        emitAll(cache.observeOutfits(userId))
                    }
                }
        )
    }

    override fun observePlanner(userId: String): Flow<List<PlannerEntry>> = flow {
        val cached = cache.getPlannerOnce(userId)
        if (cached.isNotEmpty()) {
            emit(cached)
        }
        var emittedRemote = false
        emitAll(
            remote.observePlanner(userId)
                .onEach { entries ->
                    emittedRemote = true
                    runCatching { cache.cachePlanner(userId, entries) }
                }
                .catch { error ->
                    handleOfflineFallback(error, userId, hasCached = true) {
                        emitAll(cache.observePlanner(userId))
                    }
                }
        )
    }

    override fun observeWishlist(userId: String): Flow<List<WishlistEntry>> = flow {
        val cached = cache.getWishlistOnce(userId)
        if (cached.isNotEmpty()) {
            emit(cached)
        }
        var emittedRemote = false
        emitAll(
            remote.observeWishlist(userId)
                .onEach { entries ->
                    emittedRemote = true
                    runCatching { cache.cacheWishlist(userId, entries) }
                }
                .catch { error ->
                    handleOfflineFallback(error, userId, hasCached = true || emittedRemote) {
                        emitAll(cache.observeWishlist(userId))
                    }
                }
        )
    }

    private suspend inline fun handleOfflineFallback(
        error: Throwable,
        userId: String,
        hasCached: Boolean,
        crossinline fallbackBlock: suspend () -> Unit
    ) {
        if (error is CancellationException) throw error
        if (isSecurityAuthFailure(error)) {
            runCatching { cache.clearUserCache(userId) }
            throw error
        }
        if (hasCached && isTransientConnectivityError(error)) {
            if (BuildConfig.DEBUG) {
                Log.w(TAG, "Serving encrypted Room cache offline for $userId (${error.javaClass.simpleName})")
            }
            fallbackBlock()
        } else {
            throw error
        }
    }

    private fun isSecurityAuthFailure(error: Throwable): Boolean {
        val firestoreEx = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return firestoreEx?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
            firestoreEx?.code == FirebaseFirestoreException.Code.UNAUTHENTICATED
    }

    private fun isTransientConnectivityError(error: Throwable): Boolean {
        val causes = generateSequence(error) { it.cause }.toList()
        if (causes.any {
                it is FirebaseNetworkException ||
                    it is UnknownHostException ||
                    it is SocketTimeoutException
            }
        ) {
            return true
        }
        val firestoreEx = causes.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        return firestoreEx?.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
            firestoreEx?.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED
    }

    override suspend fun saveProfile(userId: String, profile: UserProfile): Result<Unit> =
        remote.saveProfile(userId, profile).onSuccess {
            runCatching { cache.cacheProfile(userId, profile.copy(userId = userId)) }
        }

    override suspend fun addGarment(userId: String, garment: Garment): Result<String> =
        remote.addGarment(userId, garment).onSuccess { newId ->
            runCatching { cache.upsertGarment(userId, garment.copy(id = newId, userId = userId)) }
        }

    override suspend fun updateGarment(userId: String, garment: Garment): Result<Unit> =
        remote.updateGarment(userId, garment).onSuccess {
            runCatching { cache.upsertGarment(userId, garment.copy(userId = userId)) }
        }

    override suspend fun toggleGarmentFlags(
        userId: String,
        garmentId: String,
        favorite: Boolean,
        inLaundry: Boolean,
        archived: Boolean,
        wearCount: Long,
        lastWornDate: String
    ): Result<Unit> =
        remote.toggleGarmentFlags(
            userId = userId,
            garmentId = garmentId,
            favorite = favorite,
            inLaundry = inLaundry,
            archived = archived,
            wearCount = wearCount,
            lastWornDate = lastWornDate
        ).onSuccess {
            runCatching {
                val current = cache.getGarmentsOnce(userId).firstOrNull { it.id == garmentId }
                if (current != null) {
                    cache.upsertGarment(
                        userId,
                        current.copy(
                            favorite = favorite,
                            inLaundry = inLaundry,
                            archived = archived,
                            wearCount = wearCount,
                            lastWornDate = lastWornDate
                        )
                    )
                }
            }
        }

    override suspend fun batchUpdateGarmentFlags(
        userId: String,
        updates: List<GarmentFlagUpdate>
    ): Result<Int> =
        remote.batchUpdateGarmentFlags(userId, updates).onSuccess {
            runCatching {
                val byId = updates.associateBy { it.garmentId }
                val existing = cache.getGarmentsOnce(userId)
                if (existing.isNotEmpty()) {
                    cache.cacheGarments(
                        userId,
                        existing.map { g ->
                            val upd = byId[g.id]
                            if (upd != null) {
                                g.copy(
                                    favorite = upd.favorite,
                                    inLaundry = upd.inLaundry,
                                    archived = upd.archived,
                                    wearCount = upd.wearCount,
                                    lastWornDate = upd.lastWornDate
                                )
                            } else g
                        }
                    )
                }
            }
        }

    override suspend fun deleteGarment(userId: String, garmentId: String): Result<Unit> =
        remote.deleteGarment(userId, garmentId).onSuccess {
            runCatching { cache.deleteGarment(userId, garmentId) }
        }

    override suspend fun seedStarterCapsule(userId: String): Result<Unit> =
        remote.seedStarterCapsule(userId)

    override suspend fun saveOutfit(userId: String, outfit: SavedOutfit): Result<String> =
        remote.saveOutfit(userId, outfit).onSuccess { newId ->
            runCatching { cache.upsertOutfit(userId, outfit.copy(id = newId, userId = userId)) }
        }

    override suspend fun toggleOutfitFavorite(
        userId: String,
        outfitId: String,
        favorite: Boolean,
        wearCount: Long
    ): Result<Unit> =
        remote.toggleOutfitFavorite(userId, outfitId, favorite, wearCount).onSuccess {
            runCatching {
                val existing = cache.getOutfitsOnce(userId).firstOrNull { it.id == outfitId }
                if (existing != null) {
                    cache.upsertOutfit(userId, existing.copy(favorite = favorite, wearCount = wearCount))
                }
            }
        }

    override suspend fun deleteOutfit(userId: String, outfitId: String): Result<Unit> =
        remote.deleteOutfit(userId, outfitId).onSuccess {
            runCatching { cache.deleteOutfit(userId, outfitId) }
        }

    override suspend fun savePlannerEntry(userId: String, entry: PlannerEntry): Result<String> =
        remote.savePlannerEntry(userId, entry).onSuccess { newId ->
            runCatching { cache.upsertPlannerEntry(userId, entry.copy(id = newId, userId = userId)) }
        }

    override suspend fun markPlannerWorn(userId: String, entry: PlannerEntry): Result<Unit> =
        remote.markPlannerWorn(userId, entry).onSuccess {
            runCatching { cache.upsertPlannerEntry(userId, entry.copy(worn = true, userId = userId)) }
        }

    override suspend fun deletePlannerEntry(userId: String, entryId: String): Result<Unit> =
        remote.deletePlannerEntry(userId, entryId).onSuccess {
            runCatching { cache.deletePlannerEntry(userId, entryId) }
        }

    override suspend fun saveWishlistEntry(userId: String, entry: WishlistEntry): Result<Unit> =
        remote.saveWishlistEntry(userId, entry).onSuccess {
            runCatching { cache.upsertWishlistEntry(userId, entry.copy(userId = userId)) }
        }

    override suspend fun deleteWishlistEntry(userId: String, wishlistId: String): Result<Unit> =
        remote.deleteWishlistEntry(userId, wishlistId).onSuccess {
            runCatching { cache.deleteWishlistEntry(userId, wishlistId) }
        }

    override suspend fun recordFeedback(
        userId: String,
        signature: String,
        action: FeedbackAction,
        occasion: String
    ): Result<Unit> = remote.recordFeedback(userId, signature, action, occasion)

    override suspend fun exportUserDataJson(userId: String): Result<String> =
        remote.exportUserDataJson(userId)

    override suspend fun deleteAllUserData(userId: String): Result<Unit> =
        remote.deleteAllUserData(userId).onSuccess {
            runCatching { cache.wipeAllEncryptedStorage(userId) }
        }

    private companion object {
        const val TAG = "EncryptedOfflineCache"
    }
}
