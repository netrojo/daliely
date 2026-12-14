package com.daliely.touristguide.data.repository

import com.daliely.touristguide.data.local.dao.CacheDao
import com.daliely.touristguide.data.local.dao.FavoritesDao
import com.daliely.touristguide.data.local.dao.RecentPlacesDao
import com.daliely.touristguide.data.local.db.toCachedEntity
import com.daliely.touristguide.data.local.db.toDomain
import com.daliely.touristguide.data.local.db.toFavoriteEntity
import com.daliely.touristguide.data.local.db.toRecentEntity
import com.daliely.touristguide.domain.model.Place
import com.daliely.touristguide.domain.repository.PlacesLocalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlacesLocalRepositoryImpl @Inject constructor(
    private val favoritesDao: FavoritesDao,
    private val recentPlacesDao: RecentPlacesDao,
    private val cacheDao: CacheDao
) : PlacesLocalRepository {

    override fun observeFavorites(): Flow<List<Place>> =
        favoritesDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun isFavorite(placeId: String): Boolean = favoritesDao.isFavorite(placeId)

    override fun observeIsFavorite(placeId: String): Flow<Boolean> = favoritesDao.observeIsFavorite(placeId)

    override suspend fun addFavorite(place: Place) {
        favoritesDao.upsert(place.toFavoriteEntity())
    }

    override suspend fun removeFavorite(placeId: String) {
        favoritesDao.delete(placeId)
    }

    override fun observeRecentPlaces(): Flow<List<Place>> =
        recentPlacesDao.observeRecent().map { list -> list.map { it.toDomain() } }

    override suspend fun addRecentPlace(place: Place) {
        recentPlacesDao.upsert(place.toRecentEntity())
        recentPlacesDao.trim()
    }

    override suspend fun clearRecentPlaces() {
        recentPlacesDao.clear()
    }

    override suspend fun cachePlaces(key: String, places: List<Place>) {
        cacheDao.deleteByKey(key)
        val now = System.currentTimeMillis()
        cacheDao.insertAll(places.map { it.toCachedEntity(key, now) })
    }

    override suspend fun getCachedPlaces(key: String, maxAgeMillis: Long): List<Place>? {
        val rows = cacheDao.getByKey(key)
        if (rows.isEmpty()) return null
        val newest = rows.maxOf { it.cachedAt }
        if (System.currentTimeMillis() - newest > maxAgeMillis) return null
        return rows.map { it.toDomain() }
    }

    override suspend fun clearCache() {
        cacheDao.clearAll()
    }
}
