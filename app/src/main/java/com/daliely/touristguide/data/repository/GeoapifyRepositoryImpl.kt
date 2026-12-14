package com.daliely.touristguide.data.repository

import com.daliely.touristguide.data.mapper.toDomain
import com.daliely.touristguide.data.mapper.toDomainPlace
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiService
import com.daliely.touristguide.domain.model.*
import com.daliely.touristguide.domain.repository.GeoapifyRepository
import com.daliely.touristguide.util.ApiResult
import com.daliely.touristguide.util.NetworkErrorHandler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeoapifyRepositoryImpl @Inject constructor(
    private val api: GeoapifyApiService
) : GeoapifyRepository {

    override suspend fun geocodeSearch(
        text: String,
        lang: String?,
        limit: Int
    ): ApiResult<List<Place>> = safeCall {
        requireKey()
        val response = api.geocodeSearch(text = text, lang = lang, limit = limit)
        response.features.mapNotNull { it.toDomainPlace() }
            .distinctBy { it.id }
    }

    override suspend fun reverseGeocode(
        lat: Double,
        lon: Double,
        lang: String?
    ): ApiResult<Place?> = safeCall {
        requireKey()
        val response = api.geocodeReverse(lat = lat, lon = lon, lang = lang, limit = 1)
        response.features.firstOrNull()?.toDomainPlace()
    }

    override suspend fun getPlacesByCategory(
        category: PlaceCategory,
        lat: Double,
        lon: Double,
        radiusMeters: Int,
        limit: Int,
        offset: Int,
        lang: String?
    ): ApiResult<List<Place>> = safeCall {
        requireKey()
        val categories = category.geoapifyCategories.joinToString(",")
        require(categories.isNotBlank()) { "No Geoapify categories configured for ${category.name}" }
        val filter = "circle:$lon,$lat,$radiusMeters"
        val bias = "proximity:$lon,$lat"
        val response = api.places(
            categories = categories,
            filter = filter,
            bias = bias,
            limit = limit.coerceIn(1, 100),
            offset = offset.coerceAtLeast(0),
            lang = lang
        )
        response.features.mapNotNull { it.toDomainPlace(fallbackCategory = category) }
            .distinctBy { it.id }
    }

    override suspend fun getPlacesByCategories(
        categories: List<PlaceCategory>,
        lat: Double,
        lon: Double,
        radiusMeters: Int,
        limit: Int,
        lang: String?
    ): ApiResult<List<Place>> = safeCall {
        requireKey()
        val categoryString = categories.flatMap { it.geoapifyCategories }.distinct().joinToString(",")
        require(categoryString.isNotBlank()) { "No Geoapify categories selected" }
        val filter = "circle:$lon,$lat,$radiusMeters"
        val bias = "proximity:$lon,$lat"
        val response = api.places(
            categories = categoryString,
            filter = filter,
            bias = bias,
            limit = limit.coerceIn(1, 100),
            lang = lang
        )
        response.features.mapNotNull { it.toDomainPlace() }
            .distinctBy { it.id }
    }

    override suspend fun searchPlaces(
        name: String,
        lat: Double?,
        lon: Double?,
        radiusMeters: Int,
        limit: Int,
        lang: String?
    ): ApiResult<List<Place>> = safeCall {
        requireKey()
        // Use geocoding search for name/address/landmark lookup (supports text).
        // If coordinates provided, bias results to proximity.
        val bias = if (lat != null && lon != null) "proximity:$lon,$lat" else null
        val filter = if (lat != null && lon != null) "circle:$lon,$lat,$radiusMeters" else null
        val response = api.geocodeSearch(
            text = name,
            lang = lang,
            limit = limit.coerceIn(1, 50),
            bias = bias,
            filter = filter
        )
        response.features.mapNotNull { it.toDomainPlace() }
            .distinctBy { it.id }
    }

    override suspend fun route(
        waypoints: List<LatLng>,
        mode: TravelMode,
        lang: String?
    ): ApiResult<RouteResult> = safeCall {
        requireKey()
        require(waypoints.size >= 2) { "At least two waypoints are required" }
        val wp = waypoints.joinToString("|") { "${it.lat},${it.lon}" }
        val response = api.routing(waypoints = wp, mode = mode.apiValue, lang = lang)
        response.toDomain(mode) ?: throw IllegalStateException("No route found")
    }

    private fun requireKey() {
        if (!GeoapifyApiConfig.hasApiKey()) {
            throw MissingApiKeyException()
        }
    }

    private suspend fun <T> safeCall(block: suspend () -> T): ApiResult<T> = withContext(Dispatchers.IO) {
        try {
            ApiResult.Success(block())
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: MissingApiKeyException) {
            ApiResult.Error(e.message ?: "Missing API key", e)
        } catch (e: IllegalArgumentException) {
            ApiResult.Error(e.message ?: "Invalid request", e)
        } catch (e: Exception) {
            ApiResult.Error(NetworkErrorHandler.messageFor(e), e, NetworkErrorHandler.codeFor(e))
        }
    }
}

class MissingApiKeyException : IllegalStateException(
    "Geoapify API key is missing. Add GEOAPIFY_API_KEY to local.properties."
)
