package com.daliely.touristguide.data.mapper

import com.daliely.touristguide.data.remote.geoapify.GeoapifyFeature
import com.daliely.touristguide.data.remote.geoapify.GeoapifyPlaceProperties
import com.daliely.touristguide.data.remote.geoapify.GeoapifyRouteResponse
import com.daliely.touristguide.domain.model.*
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

fun GeoapifyFeature.toDomainPlace(fallbackCategory: PlaceCategory? = null): Place? {
    val props = properties
    val lat = props.lat ?: geometry?.lat() ?: return null
    val lon = props.lon ?: geometry?.lon() ?: return null
    val id = props.place_id ?: "${lat}_${lon}_${props.name ?: props.formatted ?: "place"}"
    val name = props.bestName() ?: props.formatted ?: "Unknown place"
    val category = when {
        !props.categories.isNullOrEmpty() -> PlaceCategory.fromGeoapifyCategories(props.categories)
        fallbackCategory != null -> fallbackCategory
        else -> PlaceCategory.OTHER
    }
    val image = props.wiki_and_media?.image?.takeIf { it.isNotBlank() && (it.startsWith("https://") || it.startsWith("http://")) }
    val imageSource = if (image != null) "Wikimedia Commons" else null
    return Place(
        id = id,
        name = name,
        formattedAddress = props.formatted ?: listOfNotNull(props.address_line1, props.address_line2).joinToString(", ").ifBlank { null },
        city = props.bestCity(),
        country = props.country,
        lat = lat,
        lon = lon,
        categories = props.categories ?: emptyList(),
        primaryCategory = category,
        distanceMeters = props.distance,
        phone = props.contact?.phone?.takeIf { it.isNotBlank() },
        website = props.website?.takeIf { it.isNotBlank() },
        openingHours = props.opening_hours?.takeIf { it.isNotBlank() },
        description = props.description?.takeIf { it.isNotBlank() },
        imageUrl = image,
        imageSource = imageSource,
        source = props.datasource?.sourcename ?: "Geoapify / OpenStreetMap"
    )
}

fun GeoapifyRouteResponse.toDomain(mode: TravelMode): RouteResult? {
    val feature = features.firstOrNull() ?: return null
    val props = feature.properties
    val distance = props.distance ?: properties?.distance ?: return null
    val time = props.time ?: properties?.time ?: return null
    val points = parseRouteGeometry(feature.geometry?.coordinates)
    val legs = (props.legs ?: properties?.legs ?: emptyList()).map {
        RouteLeg(distanceMeters = it.distance ?: 0.0, durationSeconds = it.time ?: 0.0)
    }
    val waypoints = (props.waypoints ?: properties?.waypoints ?: emptyList()).mapNotNull { wp ->
        val lat = wp.lat()
        val lon = wp.lon()
        if (lat != null && lon != null) LatLng(lat, lon) else null
    }
    return RouteResult(
        distanceMeters = distance,
        durationSeconds = time,
        mode = mode,
        points = points,
        legs = legs,
        waypoints = waypoints
    )
}

/**
 * Geoapify routing geometry is typically MultiLineString:
 * [[[lon,lat],[lon,lat]], [[lon,lat]...]]
 * Sometimes LineString: [[lon,lat],...]
 */
fun parseRouteGeometry(element: kotlinx.serialization.json.JsonElement?): List<LatLng> {
    if (element == null) return emptyList()
    val arr = element as? JsonArray ?: return emptyList()
    if (arr.isEmpty()) return emptyList()

    fun parsePoint(item: kotlinx.serialization.json.JsonElement): LatLng? {
        val pair = item as? JsonArray ?: return null
        if (pair.size < 2) return null
        val lon = (pair[0] as? JsonPrimitive)?.doubleOrNull ?: return null
        val lat = (pair[1] as? JsonPrimitive)?.doubleOrNull ?: return null
        return LatLng(lat = lat, lon = lon)
    }

    // Detect if it's LineString ([[lon,lat], ...]) or MultiLineString ([[[lon,lat]...], ...])
    val first = arr.first()
    val firstArray = first as? JsonArray ?: return emptyList()
    val isLineString = firstArray.firstOrNull() is JsonPrimitive

    return if (isLineString) {
        arr.mapNotNull { parsePoint(it) }
    } else {
        arr.flatMap { line ->
            (line as? JsonArray)?.mapNotNull { parsePoint(it) } ?: emptyList()
        }
    }
}
