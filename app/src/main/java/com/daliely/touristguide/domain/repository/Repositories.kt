package com.daliely.touristguide.domain.repository

import com.daliely.touristguide.domain.model.*
import com.daliely.touristguide.util.ApiResult
import kotlinx.coroutines.flow.Flow

interface GeoapifyRepository {
    suspend fun geocodeSearch(
        text: String,
        lang: String? = null,
        limit: Int = 10
    ): ApiResult<List<Place>>

    suspend fun reverseGeocode(
        lat: Double,
        lon: Double,
        lang: String? = null
    ): ApiResult<Place?>

    suspend fun getPlacesByCategory(
        category: PlaceCategory,
        lat: Double,
        lon: Double,
        radiusMeters: Int = 5000,
        limit: Int = 20,
        offset: Int = 0,
        lang: String? = null
    ): ApiResult<List<Place>>

    suspend fun getPlacesByCategories(
        categories: List<PlaceCategory>,
        lat: Double,
        lon: Double,
        radiusMeters: Int = 5000,
        limit: Int = 20,
        lang: String? = null
    ): ApiResult<List<Place>>

    suspend fun searchPlaces(
        name: String,
        lat: Double?,
        lon: Double?,
        radiusMeters: Int = 10000,
        limit: Int = 20,
        lang: String? = null
    ): ApiResult<List<Place>>

    suspend fun route(
        waypoints: List<LatLng>,
        mode: TravelMode,
        lang: String? = null
    ): ApiResult<RouteResult>
}

interface PlacesLocalRepository {
    fun observeFavorites(): Flow<List<Place>>
    suspend fun isFavorite(placeId: String): Boolean
    fun observeIsFavorite(placeId: String): Flow<Boolean>
    suspend fun addFavorite(place: Place)
    suspend fun removeFavorite(placeId: String)

    fun observeRecentPlaces(): Flow<List<Place>>
    suspend fun addRecentPlace(place: Place)
    suspend fun clearRecentPlaces()

    suspend fun cachePlaces(key: String, places: List<Place>)
    suspend fun getCachedPlaces(key: String, maxAgeMillis: Long): List<Place>?
    suspend fun clearCache()
}

interface TripsRepository {
    fun observeTrips(): Flow<List<Trip>>
    fun observeTrip(tripId: Long): Flow<Trip?>
    suspend fun createTrip(name: String): Long
    suspend fun deleteTrip(tripId: Long)
    suspend fun renameTrip(tripId: Long, name: String)
    suspend fun addStop(tripId: Long, place: Place)
    suspend fun removeStop(tripId: Long, placeId: String)
    suspend fun reorderStops(tripId: Long, orderedPlaceIds: List<String>)
    suspend fun getTrip(tripId: Long): Trip?
}

interface SettingsRepository {
    val language: Flow<AppLanguage>
    val themeMode: Flow<ThemeMode>
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setThemeMode(mode: ThemeMode)
}
