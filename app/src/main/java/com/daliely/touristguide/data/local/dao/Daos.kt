package com.daliely.touristguide.data.local.dao

import androidx.room.*
import com.daliely.touristguide.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritesDao {
    @Query("SELECT * FROM favorite_places ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<FavoritePlaceEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_places WHERE placeId = :placeId)")
    suspend fun isFavorite(placeId: String): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_places WHERE placeId = :placeId)")
    fun observeIsFavorite(placeId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FavoritePlaceEntity)

    @Query("DELETE FROM favorite_places WHERE placeId = :placeId")
    suspend fun delete(placeId: String)
}

@Dao
interface RecentPlacesDao {
    @Query("SELECT * FROM recent_places ORDER BY viewedAt DESC LIMIT 20")
    fun observeRecent(): Flow<List<RecentPlaceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecentPlaceEntity)

    @Query("DELETE FROM recent_places")
    suspend fun clear()

    @Query("DELETE FROM recent_places WHERE placeId IN (SELECT placeId FROM recent_places ORDER BY viewedAt DESC LIMIT -1 OFFSET 30)")
    suspend fun trim()
}

@Dao
interface CacheDao {
    @Query("SELECT * FROM cached_places WHERE cacheKey = :key ORDER BY rowId ASC")
    suspend fun getByKey(key: String): List<CachedPlaceEntity>

    @Query("DELETE FROM cached_places WHERE cacheKey = :key")
    suspend fun deleteByKey(key: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CachedPlaceEntity>)

    @Query("DELETE FROM cached_places WHERE cachedAt < :threshold")
    suspend fun deleteOlderThan(threshold: Long)

    @Query("DELETE FROM cached_places")
    suspend fun clearAll()
}

@Dao
interface TripsDao {
    @Query("SELECT * FROM trips ORDER BY createdAt DESC")
    fun observeTrips(): Flow<List<TripEntity>>

    @Query("SELECT * FROM trips WHERE id = :id")
    fun observeTrip(id: Long): Flow<TripEntity?>

    @Query("SELECT * FROM trips WHERE id = :id")
    suspend fun getTrip(id: Long): TripEntity?

    @Insert
    suspend fun insert(trip: TripEntity): Long

    @Query("UPDATE trips SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("DELETE FROM trips WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM trip_stops WHERE tripId = :tripId ORDER BY orderIndex ASC")
    fun observeStops(tripId: Long): Flow<List<TripStopEntity>>

    @Query("SELECT * FROM trip_stops WHERE tripId = :tripId ORDER BY orderIndex ASC")
    suspend fun getStops(tripId: Long): List<TripStopEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStop(stop: TripStopEntity)

    @Query("DELETE FROM trip_stops WHERE tripId = :tripId AND placeId = :placeId")
    suspend fun deleteStop(tripId: Long, placeId: String)

    @Query("DELETE FROM trip_stops WHERE tripId = :tripId")
    suspend fun deleteStopsForTrip(tripId: Long)

    @Query("SELECT COALESCE(MAX(orderIndex), -1) FROM trip_stops WHERE tripId = :tripId")
    suspend fun maxOrderIndex(tripId: Long): Int

    @Transaction
    suspend fun replaceStops(tripId: Long, stops: List<TripStopEntity>) {
        deleteStopsForTrip(tripId)
        stops.forEach { insertStop(it) }
    }
}
