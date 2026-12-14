package com.daliely.touristguide.domain.usecase

import com.daliely.touristguide.domain.model.*
import com.daliely.touristguide.domain.repository.GeoapifyRepository
import com.daliely.touristguide.domain.repository.PlacesLocalRepository
import com.daliely.touristguide.domain.repository.TripsRepository
import com.daliely.touristguide.util.ApiResult
import com.daliely.touristguide.util.GeoUtils
import javax.inject.Inject

class SearchPlacesUseCase @Inject constructor(private val repo: GeoapifyRepository) {
    suspend operator fun invoke(query: String, lang: String?, limit: Int = 10): ApiResult<List<Place>> {
        if (query.isBlank()) return ApiResult.Success(emptyList())
        return repo.geocodeSearch(query.trim(), lang, limit)
    }
}

class ReverseGeocodeUseCase @Inject constructor(private val repo: GeoapifyRepository) {
    suspend operator fun invoke(lat: Double, lon: Double, lang: String?): ApiResult<Place?> =
        repo.reverseGeocode(lat, lon, lang)
}

class GetNearbyPlacesUseCase @Inject constructor(
    private val repo: GeoapifyRepository,
    private val local: PlacesLocalRepository
) {
    suspend operator fun invoke(
        category: PlaceCategory,
        lat: Double,
        lon: Double,
        radiusMeters: Int = 5000,
        limit: Int = 20,
        offset: Int = 0,
        lang: String? = null,
        forceRefresh: Boolean = false
    ): ApiResult<List<Place>> {
        val cacheKey = "nearby:${category.name}:${"%.3f".format(lat)}:${"%.3f".format(lon)}:$radiusMeters:$limit:$offset:$lang"
        if (!forceRefresh) {
            val cached = local.getCachedPlaces(cacheKey, maxAgeMillis = 30 * 60 * 1000L) // 30 min
            if (!cached.isNullOrEmpty()) return ApiResult.Success(cached)
        }
        val result = repo.getPlacesByCategory(category, lat, lon, radiusMeters, limit, offset, lang)
        if (result is ApiResult.Success) {
            local.cachePlaces(cacheKey, result.data)
        }
        return result
    }
}

class GetRouteUseCase @Inject constructor(private val repo: GeoapifyRepository) {
    suspend operator fun invoke(waypoints: List<LatLng>, mode: TravelMode, lang: String? = null): ApiResult<RouteResult> =
        repo.route(waypoints, mode, lang)
}

class OptimizeTripOrderUseCase @Inject constructor() {
    /**
     * Nearest-neighbor heuristic. NOT guaranteed globally optimal.
     * Returns a new ordered list of stops.
     */
    operator fun invoke(stops: List<TripStop>, start: LatLng? = null): List<TripStop> {
        if (stops.size <= 2) return stops
        val remaining = stops.toMutableList()
        val result = mutableListOf<TripStop>()

        var currentLat = start?.lat ?: remaining.first().lat
        var currentLon = start?.lon ?: remaining.first().lon

        // If no explicit start, use the first stop as the anchor
        if (start == null) {
            val first = remaining.removeAt(0)
            result.add(first)
            currentLat = first.lat
            currentLon = first.lon
        }

        while (remaining.isNotEmpty()) {
            val nextIndex = remaining.indices.minByOrNull { i ->
                GeoUtils.haversineMeters(currentLat, currentLon, remaining[i].lat, remaining[i].lon)
            } ?: 0
            val next = remaining.removeAt(nextIndex)
            result.add(next)
            currentLat = next.lat
            currentLon = next.lon
        }
        return result.mapIndexed { index, stop -> stop.copy(order = index) }
    }
}

class CalculateTripRouteUseCase @Inject constructor(
    private val getRouteUseCase: GetRouteUseCase
) {
    suspend operator fun invoke(trip: Trip, mode: TravelMode, lang: String? = null): ApiResult<RouteResult> {
        val waypoints = trip.stops.sortedBy { it.order }.map { LatLng(it.lat, it.lon) }
        if (waypoints.size < 2) return ApiResult.Error("At least two stops are required to calculate a route")
        return getRouteUseCase(waypoints, mode, lang)
    }
}
