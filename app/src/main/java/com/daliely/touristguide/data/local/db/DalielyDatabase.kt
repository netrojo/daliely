package com.daliely.touristguide.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.daliely.touristguide.data.local.dao.*
import com.daliely.touristguide.data.local.entity.*

@Database(
    entities = [
        FavoritePlaceEntity::class,
        RecentPlaceEntity::class,
        CachedPlaceEntity::class,
        TripEntity::class,
        TripStopEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DalielyDatabase : RoomDatabase() {
    abstract fun favoritesDao(): FavoritesDao
    abstract fun recentPlacesDao(): RecentPlacesDao
    abstract fun cacheDao(): CacheDao
    abstract fun tripsDao(): TripsDao
}
