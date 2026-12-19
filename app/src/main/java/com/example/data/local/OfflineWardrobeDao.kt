package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface OfflineWardrobeDao {

    @Query("SELECT * FROM cached_profiles WHERE userId = :userId LIMIT 1")
    fun observeProfile(userId: String): Flow<CachedUserProfileEntity?>

    @Query("SELECT * FROM cached_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getProfileOnce(userId: String): CachedUserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(entity: CachedUserProfileEntity)

    @Query("DELETE FROM cached_profiles WHERE userId = :userId")
    suspend fun deleteProfile(userId: String)

    @Query("SELECT * FROM cached_garments WHERE userId = :userId ORDER BY updatedAtMs DESC")
    fun observeGarments(userId: String): Flow<List<CachedGarmentEntity>>

    @Query("SELECT * FROM cached_garments WHERE userId = :userId ORDER BY updatedAtMs DESC")
    suspend fun getGarmentsOnce(userId: String): List<CachedGarmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGarments(items: List<CachedGarmentEntity>)

    @Query("DELETE FROM cached_garments WHERE userId = :userId AND id = :id")
    suspend fun deleteGarment(userId: String, id: String)

    @Query("DELETE FROM cached_garments WHERE userId = :userId")
    suspend fun deleteGarmentsByUser(userId: String)

    @Transaction
    suspend fun replaceGarmentsForUser(userId: String, items: List<CachedGarmentEntity>) {
        deleteGarmentsByUser(userId)
        if (items.isNotEmpty()) upsertGarments(items)
    }

    @Query("SELECT * FROM cached_outfits WHERE userId = :userId ORDER BY updatedAtMs DESC")
    fun observeOutfits(userId: String): Flow<List<CachedOutfitEntity>>

    @Query("SELECT * FROM cached_outfits WHERE userId = :userId ORDER BY updatedAtMs DESC")
    suspend fun getOutfitsOnce(userId: String): List<CachedOutfitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOutfits(items: List<CachedOutfitEntity>)

    @Query("DELETE FROM cached_outfits WHERE userId = :userId AND id = :id")
    suspend fun deleteOutfit(userId: String, id: String)

    @Query("DELETE FROM cached_outfits WHERE userId = :userId")
    suspend fun deleteOutfitsByUser(userId: String)

    @Transaction
    suspend fun replaceOutfitsForUser(userId: String, items: List<CachedOutfitEntity>) {
        deleteOutfitsByUser(userId)
        if (items.isNotEmpty()) upsertOutfits(items)
    }

    @Query("SELECT * FROM cached_planner WHERE userId = :userId ORDER BY dateKeySort ASC")
    fun observePlanner(userId: String): Flow<List<CachedPlannerEntity>>

    @Query("SELECT * FROM cached_planner WHERE userId = :userId ORDER BY dateKeySort ASC")
    suspend fun getPlannerOnce(userId: String): List<CachedPlannerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlanner(items: List<CachedPlannerEntity>)

    @Query("DELETE FROM cached_planner WHERE userId = :userId AND id = :id")
    suspend fun deletePlannerEntry(userId: String, id: String)

    @Query("DELETE FROM cached_planner WHERE userId = :userId")
    suspend fun deletePlannerByUser(userId: String)

    @Transaction
    suspend fun replacePlannerForUser(userId: String, items: List<CachedPlannerEntity>) {
        deletePlannerByUser(userId)
        if (items.isNotEmpty()) upsertPlanner(items)
    }

    @Query("SELECT * FROM cached_wishlist WHERE userId = :userId ORDER BY updatedAtMs DESC")
    fun observeWishlist(userId: String): Flow<List<CachedWishlistEntity>>

    @Query("SELECT * FROM cached_wishlist WHERE userId = :userId ORDER BY updatedAtMs DESC")
    suspend fun getWishlistOnce(userId: String): List<CachedWishlistEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWishlist(items: List<CachedWishlistEntity>)

    @Query("DELETE FROM cached_wishlist WHERE userId = :userId AND id = :id")
    suspend fun deleteWishlistEntry(userId: String, id: String)

    @Query("DELETE FROM cached_wishlist WHERE userId = :userId")
    suspend fun deleteWishlistByUser(userId: String)

    @Transaction
    suspend fun replaceWishlistForUser(userId: String, items: List<CachedWishlistEntity>) {
        deleteWishlistByUser(userId)
        if (items.isNotEmpty()) upsertWishlist(items)
    }

    @Transaction
    suspend fun clearAllForUser(userId: String) {
        deleteProfile(userId)
        deleteGarmentsByUser(userId)
        deleteOutfitsByUser(userId)
        deletePlannerByUser(userId)
        deleteWishlistByUser(userId)
    }
}
