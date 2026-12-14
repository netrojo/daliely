package com.daliely.touristguide.data

import com.daliely.touristguide.data.mapper.parseRouteGeometry
import com.daliely.touristguide.data.mapper.toDomain
import com.daliely.touristguide.data.mapper.toDomainPlace
import com.daliely.touristguide.data.remote.geoapify.GeoapifyFeature
import com.daliely.touristguide.data.remote.geoapify.GeoapifyGeocodeResponse
import com.daliely.touristguide.data.remote.geoapify.GeoapifyGeometry
import com.daliely.touristguide.data.remote.geoapify.GeoapifyPlaceProperties
import com.daliely.touristguide.data.remote.geoapify.GeoapifyRouteFeature
import com.daliely.touristguide.data.remote.geoapify.GeoapifyRouteFeatureProperties
import com.daliely.touristguide.data.remote.geoapify.GeoapifyRouteGeometry
import com.daliely.touristguide.data.remote.geoapify.GeoapifyRouteResponse
import com.daliely.touristguide.domain.model.TravelMode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import org.junit.Assert.*
import org.junit.Test

class GeoapifyParsingTest {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun `geocode response parses and maps to place`() {
        val payload = """
        {
          "features": [
            {
              "type": "Feature",
              "properties": {
                "place_id": "abc123",
                "name": "British Museum",
                "formatted": "British Museum, London, UK",
                "city": "London",
                "country": "United Kingdom",
                "lat": 51.5194,
                "lon": -0.1270,
                "categories": ["entertainment.museum"]
              },
              "geometry": { "type": "Point", "coordinates": [-0.1270, 51.5194] }
            }
          ]
        }
        """.trimIndent()
        val response = json.decodeFromString<GeoapifyGeocodeResponse>(payload)
        assertEquals(1, response.features.size)
        val place = response.features.first().toDomainPlace()
        assertNotNull(place)
        assertEquals("British Museum", place!!.name)
        assertEquals(51.5194, place.lat, 0.0001)
        assertEquals(-0.1270, place.lon, 0.0001)
        assertEquals("London", place.city)
        assertTrue(place.categories.contains("entertainment.museum"))
    }

    @Test
    fun `reverse geocode empty features returns empty list`() {
        val payload = """{"features": []}"""
        val response = json.decodeFromString<GeoapifyGeocodeResponse>(payload)
        assertTrue(response.features.isEmpty())
    }

    @Test
    fun `route response maps distance time and geometry`() {
        val payload = """
        {
          "features": [
            {
              "properties": {
                "mode": "drive",
                "distance": 1234.5,
                "time": 600.0,
                "waypoints": [
                  {"location":[31.0,30.0]},
                  {"location":[31.1,30.1]}
                ],
                "legs":[{"distance":1234.5,"time":600.0,"steps":[]}]
              },
              "geometry": {
                "type": "MultiLineString",
                "coordinates": [[[31.0,30.0],[31.05,30.05],[31.1,30.1]]]
              }
            }
          ]
        }
        """.trimIndent()
        val response = json.decodeFromString<GeoapifyRouteResponse>(payload)
        val route = response.toDomain(TravelMode.DRIVE)
        assertNotNull(route)
        assertEquals(1234.5, route!!.distanceMeters, 0.001)
        assertEquals(600.0, route.durationSeconds, 0.001)
        assertEquals(3, route.points.size)
        assertEquals(30.0, route.points.first().lat, 0.0001)
        assertEquals(31.0, route.points.first().lon, 0.0001)
        assertEquals(1, route.legs.size)
        assertEquals(2, route.waypoints.size)
    }

    @Test
    fun `parseRouteGeometry handles linestring`() {
        val element = JsonArray(listOf(
            JsonArray(listOf(JsonPrimitive(31.0), JsonPrimitive(30.0))),
            JsonArray(listOf(JsonPrimitive(31.1), JsonPrimitive(30.1)))
        ))
        val points = parseRouteGeometry(element)
        assertEquals(2, points.size)
        assertEquals(30.0, points[0].lat, 0.0001)
        assertEquals(31.0, points[0].lon, 0.0001)
    }

    @Test
    fun `place mapping handles missing optional fields`() {
        val feature = GeoapifyFeature(
            properties = GeoapifyPlaceProperties(
                place_id = "p1",
                lat = 10.0,
                lon = 20.0,
                formatted = "Somewhere"
            ),
            geometry = GeoapifyGeometry(type = "Point", coordinates = listOf(20.0, 10.0))
        )
        val place = feature.toDomainPlace()
        assertNotNull(place)
        assertNull(place!!.phone)
        assertNull(place.website)
        assertNull(place.openingHours)
        assertNull(place.distanceMeters)
        assertEquals("Somewhere", place.name)
    }
}
