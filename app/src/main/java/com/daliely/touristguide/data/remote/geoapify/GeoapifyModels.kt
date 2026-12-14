package com.daliely.touristguide.data.remote.geoapify

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

// -------------------- Geocoding --------------------

@Serializable
data class GeoapifyGeocodeResponse(
    val type: String? = null,
    val features: List<GeoapifyFeature> = emptyList(),
    val query: JsonElement? = null
)

@Serializable
data class GeoapifyFeature(
    val type: String? = null,
    val properties: GeoapifyPlaceProperties = GeoapifyPlaceProperties(),
    val geometry: GeoapifyGeometry? = null,
    val bbox: List<Double>? = null
)

@Serializable
data class GeoapifyGeometry(
    val type: String? = null,
    val coordinates: List<Double> = emptyList() // [lon, lat] for Point
) {
    fun lon(): Double? = coordinates.getOrNull(0)
    fun lat(): Double? = coordinates.getOrNull(1)
}

@Serializable
data class GeoapifyPlaceProperties(
    // identity
    val place_id: String? = null,
    val name: String? = null,
    val name_international: Map<String, String>? = null,

    // location
    val country: String? = null,
    val country_code: String? = null,
    val state: String? = null,
    val county: String? = null,
    val city: String? = null,
    val town: String? = null,
    val village: String? = null,
    val suburb: String? = null,
    val neighbourhood: String? = null,
    val street: String? = null,
    val housenumber: String? = null,
    val postcode: String? = null,
    val formatted: String? = null,
    val address_line1: String? = null,
    val address_line2: String? = null,
    val lat: Double? = null,
    val lon: Double? = null,

    // categories & details
    val categories: List<String>? = null,
    val result_type: String? = null,
    val distance: Double? = null, // meters, when filter=circle is used
    val rank: GeoapifyRank? = null,
    val datasource: GeoapifyDatasource? = null,
    val contact: GeoapifyContact? = null,
    val website: String? = null,
    val opening_hours: String? = null,
    val facilities: GeoapifyFacilities? = null,
    val description: String? = null,
    val wiki_and_media: GeoapifyWikiAndMedia? = null
) {
    fun bestName(): String? {
        return name ?: address_line1 ?: formatted?.substringBefore(",")?.takeIf { it.isNotBlank() }
    }

    fun bestCity(): String? = city ?: town ?: village ?: suburb ?: county

    fun resolvedLat(): Double? = lat ?: null
    fun resolvedLon(): Double? = lon ?: null
}

@Serializable
data class GeoapifyRank(
    val importance: Double? = null,
    val confidence: Double? = null,
    val confidence_city_level: Double? = null,
    val match_type: String? = null
)

@Serializable
data class GeoapifyDatasource(
    val sourcename: String? = null,
    val attribution: String? = null,
    val license: String? = null,
    val url: String? = null,
    val raw: JsonElement? = null
)

@Serializable
data class GeoapifyContact(
    val phone: String? = null,
    val email: String? = null
)

@Serializable
data class GeoapifyFacilities(
    val wheelchair: Boolean? = null,
    val internet_access: Boolean? = null
)

@Serializable
data class GeoapifyWikiAndMedia(
    val wikidata: String? = null,
    val wikipedia: String? = null,
    val image: String? = null
)

// -------------------- Routing --------------------

@Serializable
data class GeoapifyRouteResponse(
    val type: String? = null,
    val features: List<GeoapifyRouteFeature> = emptyList(),
    val properties: GeoapifyRouteTopProperties? = null
)

@Serializable
data class GeoapifyRouteTopProperties(
    val mode: String? = null,
    val waypoints: List<GeoapifyWaypoint>? = null,
    val units: String? = null,
    val distance: Double? = null,
    val distance_units: String? = null,
    val time: Double? = null,
    val legs: List<GeoapifyRouteLeg>? = null
)

@Serializable
data class GeoapifyRouteFeature(
    val type: String? = null,
    val properties: GeoapifyRouteFeatureProperties = GeoapifyRouteFeatureProperties(),
    val geometry: GeoapifyRouteGeometry? = null
)

@Serializable
data class GeoapifyRouteFeatureProperties(
    val mode: String? = null,
    val waypoints: List<GeoapifyWaypoint>? = null,
    val units: String? = null,
    val distance: Double? = null,
    val distance_units: String? = null,
    val time: Double? = null,
    val legs: List<GeoapifyRouteLeg>? = null
)

@Serializable
data class GeoapifyWaypoint(
    val location: List<Double>? = null,
    val original_index: Int? = null
) {
    fun lat(): Double? = location?.getOrNull(1)
    fun lon(): Double? = location?.getOrNull(0)
}

@Serializable
data class GeoapifyRouteLeg(
    val distance: Double? = null,
    val time: Double? = null,
    val steps: List<GeoapifyRouteStep>? = null
)

@Serializable
data class GeoapifyRouteStep(
    val distance: Double? = null,
    val time: Double? = null,
    val instruction: GeoapifyInstruction? = null
)

@Serializable
data class GeoapifyInstruction(
    val text: String? = null
)

/**
 * Geoapify routing geometry can be MultiLineString: coordinates = [ [ [lon,lat], ... ], ... ]
 * We keep it as JsonElement and parse defensively in mapper.
 */
@Serializable
data class GeoapifyRouteGeometry(
    val type: String? = null,
    val coordinates: JsonElement? = null
)
