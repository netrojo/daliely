package com.daliely.touristguide.data.remote.geoapify

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit service for Geoapify.
 *
 * NOTE: The apiKey is NOT declared here to avoid accidental logging by interceptors
 * that print query params. It is injected via an OkHttp interceptor in the network module.
 */
interface GeoapifyApiService {

    // -------------------- Geocoding --------------------
    // Reference request (from user): GET /v1/geocode/search?text=...&apiKey=...
    @GET("v1/geocode/search")
    suspend fun geocodeSearch(
        @Query("text") text: String,
        @Query("lang") lang: String? = null,
        @Query("limit") limit: Int? = null,
        @Query("filter") filter: String? = null,
        @Query("bias") bias: String? = null,
        @Query("format") format: String = "json"
    ): GeoapifyGeocodeResponse

    @GET("v1/geocode/reverse")
    suspend fun geocodeReverse(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("lang") lang: String? = null,
        @Query("limit") limit: Int? = 1,
        @Query("format") format: String = "json"
    ): GeoapifyGeocodeResponse

    // -------------------- Places --------------------
    @GET("v2/places")
    suspend fun places(
        @Query("categories") categories: String,
        @Query("filter") filter: String? = null,
        @Query("bias") bias: String? = null,
        @Query("limit") limit: Int? = 20,
        @Query("offset") offset: Int? = null,
        @Query("lang") lang: String? = null,
        @Query("name") name: String? = null
    ): GeoapifyGeocodeResponse

    // -------------------- Routing --------------------
    @GET("v1/routing")
    suspend fun routing(
        @Query("waypoints") waypoints: String,
        @Query("mode") mode: String,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String? = null,
        @Query("details") details: String? = null
    ): GeoapifyRouteResponse
}
