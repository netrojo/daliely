package com.daliely.touristguide.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_places")
data class FavoritePlaceEntity(
    @PrimaryKey val placeId: String,
    val name: String,
    val formattedAddress: String?,
    val city: String?,
    val country: String?,
    val lat: Double,
    val lon: Double,
    val categoriesCsv: String,
    val primaryCategory: String,
    val phone: String?,
    val website: String?,
    val openingHours: String?,
    val description: String?,
    val imageUrl: String?,
    val imageSource: String?,
    val source: String?,
    val savedAt: Long
)

@Entity(tableName = "recent_places")
data class RecentPlaceEntity(
    @PrimaryKey val placeId: String,
    val name: String,
    val formattedAddress: String?,
    val city: String?,
    val country: String?,
    val lat: Double,
    val lon: Double,
    val categoriesCsv: String,
    val primaryCategory: String,
    val phone: String?,
    val website: String?,
    val openingHours: String?,
    val description: String?,
    val imageUrl: String?,
    val imageSource: String?,
    val source: String?,
    val viewedAt: Long
)

@Entity(tableName = "cached_places")
data class CachedPlaceEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val cacheKey: String,
    val placeId: String,
    val name: String,
    val formattedAddress: String?,
    val city: String?,
    val country: String?,
    val lat: Double,
    val lon: Double,
    val categoriesCsv: String,
    val primaryCategory: String,
    val distanceMeters: Double?,
    val phone: String?,
    val website: String?,
    val openingHours: String?,
    val description: String?,
    val imageUrl: String?,
    val imageSource: String?,
    val source: String?,
    val cachedAt: Long
)

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long
)

@Entity(tableName = "trip_stops")
data class TripStopEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val tripId: Long,
    val placeId: String,
    val name: String,
    val address: String?,
    val lat: Double,
    val lon: Double,
    val category: String,
    val orderIndex: Int
)
