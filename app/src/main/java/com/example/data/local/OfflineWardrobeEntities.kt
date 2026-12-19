package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "cached_profiles")
data class CachedUserProfileEntity(
    @PrimaryKey val userId: String,
    val sealedPayload: String,
    val updatedAtMs: Long
)

@Entity(
    tableName = "cached_garments",
    indices = [Index(value = ["userId", "updatedAtMs"])]
)
data class CachedGarmentEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(index = true) val userId: String,
    val sealedPayload: String,
    val updatedAtMs: Long
)

@Entity(
    tableName = "cached_outfits",
    indices = [Index(value = ["userId", "updatedAtMs"])]
)
data class CachedOutfitEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(index = true) val userId: String,
    val sealedPayload: String,
    val updatedAtMs: Long
)

@Entity(
    tableName = "cached_planner",
    indices = [Index(value = ["userId", "dateKeySort"])]
)
data class CachedPlannerEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(index = true) val userId: String,
    val dateKeySort: String,
    val sealedPayload: String,
    val updatedAtMs: Long
)

@Entity(
    tableName = "cached_wishlist",
    indices = [Index(value = ["userId", "updatedAtMs"])]
)
data class CachedWishlistEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(index = true) val userId: String,
    val sealedPayload: String,
    val updatedAtMs: Long
)
