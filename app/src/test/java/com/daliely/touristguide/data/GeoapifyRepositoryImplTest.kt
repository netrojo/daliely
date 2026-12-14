package com.daliely.touristguide.data

import com.daliely.touristguide.data.mapper.toDomain
import com.daliely.touristguide.data.mapper.toDomainPlace
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiService
import com.daliely.touristguide.domain.model.LatLng
import com.daliely.touristguide.domain.model.PlaceCategory
import com.daliely.touristguide.domain.model.TravelMode
import com.daliely.touristguide.util.ApiResult
import com.daliely.touristguide.util.NetworkErrorHandler
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Tests Geoapify API integration (request paths/params + DTO parsing/mapping) using MockWebServer.
 * No real API key or network required.
 */
class GeoapifyRepositoryImplTest {
    private lateinit var server: MockWebServer
    private lateinit var api: GeoapifyApiService

    private val json = Json { ignoreUnknownKeys = true; isLenient = true; explicitNulls = false }

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
        val client = OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(2, TimeUnit.SECONDS)
            .build()
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(GeoapifyApiService::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `geocodeSearch returns mapped places`() = runTest {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""
            {"features":[{"properties":{"place_id":"1","name":"Cairo","formatted":"Cairo, Egypt","lat":30.0444,"lon":31.2357,"city":"Cairo","country":"Egypt"},"geometry":{"type":"Point","coordinates":[31.2357,30.0444]}}]}
        """.trimIndent()))

        val result = directGeocode("Cairo", "en", 5)
        assertTrue(result is ApiResult.Success)
        val data = (result as ApiResult.Success).data
        assertEquals(1, data.size)
        assertEquals("Cairo", data[0].name)

        val request = server.takeRequest()
        assertEquals("/v1/geocode/search", request.requestUrl?.encodedPath)
        assertEquals("Cairo", request.requestUrl?.queryParameter("text"))
    }

    @Test
    fun `getPlacesByCategory sends category filter and maps`() = runTest {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""
            {"features":[{"properties":{"place_id":"p1","name":"Museum","lat":1.0,"lon":2.0,"categories":["entertainment.museum"],"formatted":"Museum"},"geometry":{"type":"Point","coordinates":[2.0,1.0]}}]}
        """.trimIndent()))

        val result = directPlaces(PlaceCategory.MUSEUMS, 1.0, 2.0, 1000, 10, 0, "en")
        assertTrue(result is ApiResult.Success)
        val data = (result as ApiResult.Success).data
        assertEquals(1, data.size)
        assertEquals(PlaceCategory.MUSEUMS, data[0].primaryCategory)

        val request = server.takeRequest()
        assertEquals("/v2/places", request.requestUrl?.encodedPath)
        assertTrue(request.requestUrl?.queryParameter("categories")?.contains("entertainment.museum") == true)
        assertTrue(request.requestUrl?.queryParameter("filter")?.startsWith("circle:") == true)
    }

    @Test
    fun `route returns RouteResult`() = runTest {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""
            {"features":[{"properties":{"distance":1000.0,"time":120.0,"waypoints":[{"location":[31.0,30.0]},{"location":[31.1,30.1]}],"legs":[{"distance":1000.0,"time":120.0,"steps":[]}]},"geometry":{"type":"MultiLineString","coordinates":[[[31.0,30.0],[31.1,30.1]]]}}]}
        """.trimIndent()))

        val result = directRoute(listOf(LatLng(30.0, 31.0), LatLng(30.1, 31.1)), TravelMode.DRIVE, "en")
        assertTrue(result is ApiResult.Success)
        val route = (result as ApiResult.Success).data
        assertEquals(1000.0, route.distanceMeters, 0.001)
        assertEquals(120.0, route.durationSeconds, 0.001)
        assertEquals(2, route.points.size)
    }

    @Test
    fun `http error maps to ApiResult Error`() = runTest {
        server.enqueue(MockResponse().setResponseCode(401).setBody("{\"error\":\"unauthorized\"}"))
        val result = directGeocode("test", null, 5)
        assertTrue(result is ApiResult.Error)
        val err = result as ApiResult.Error
        assertEquals(401, err.code)
        assertTrue(err.message.contains("API key") || err.message.contains("denied", ignoreCase = true))
    }

    // --- helpers replicate repository mapping logic without BuildConfig key dependency ---

    private suspend fun directGeocode(text: String, lang: String?, limit: Int): ApiResult<List<com.daliely.touristguide.domain.model.Place>> = try {
        val r = api.geocodeSearch(text = text, lang = lang, limit = limit)
        ApiResult.Success(r.features.mapNotNull { it.toDomainPlace() }.distinctBy { it.id })
    } catch (e: Exception) { ApiResult.Error(NetworkErrorHandler.messageFor(e), e, NetworkErrorHandler.codeFor(e)) }

    private suspend fun directPlaces(category: PlaceCategory, lat: Double, lon: Double, radiusMeters: Int, limit: Int, offset: Int, lang: String?): ApiResult<List<com.daliely.touristguide.domain.model.Place>> = try {
        val cats = category.geoapifyCategories.joinToString(",")
        val r = api.places(categories = cats, filter = "circle:$lon,$lat,$radiusMeters", bias = "proximity:$lon,$lat", limit = limit, offset = offset, lang = lang)
        ApiResult.Success(r.features.mapNotNull { it.toDomainPlace(category) }.distinctBy { it.id })
    } catch (e: Exception) { ApiResult.Error(NetworkErrorHandler.messageFor(e), e, NetworkErrorHandler.codeFor(e)) }

    private suspend fun directRoute(waypoints: List<LatLng>, mode: TravelMode, lang: String?): ApiResult<com.daliely.touristguide.domain.model.RouteResult> = try {
        val wp = waypoints.joinToString("|") { "${it.lat},${it.lon}" }
        val r = api.routing(waypoints = wp, mode = mode.apiValue, lang = lang)
        val mapped = r.toDomain(mode)
        if (mapped != null) ApiResult.Success(mapped) else ApiResult.Error("No route found")
    } catch (e: Exception) { ApiResult.Error(NetworkErrorHandler.messageFor(e), e, NetworkErrorHandler.codeFor(e)) }
}
