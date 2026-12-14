package com.daliely.touristguide.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class LatLng(
    val lat: Double,
    val lon: Double
)

@Serializable
data class Place(
    val id: String,
    val name: String,
    val formattedAddress: String?,
    val city: String?,
    val country: String?,
    val lat: Double,
    val lon: Double,
    val categories: List<String> = emptyList(),
    val primaryCategory: PlaceCategory = PlaceCategory.OTHER,
    val distanceMeters: Double? = null,
    val phone: String? = null,
    val website: String? = null,
    val openingHours: String? = null,
    val description: String? = null,
    val imageUrl: String? = null,
    val imageSource: String? = null,
    val source: String? = "Geoapify / OpenStreetMap"
)

enum class PlaceCategory(
    val geoapifyCategories: List<String>,
    val iconKey: String
) {
    ATTRACTIONS(listOf("tourism.sights"), "attractions"),
    HISTORIC(listOf("heritage", "tourism.sights.place_of_worship", "tourism.sights.memorial", "building.historic"), "historic"),
    MUSEUMS(listOf("entertainment.museum"), "museum"),
    PARKS(listOf("leisure.park", "leisure.park.garden"), "park"),
    RESTAURANTS(listOf("catering.restaurant"), "restaurant"),
    CAFES(listOf("catering.cafe"), "cafe"),
    HOTELS(listOf("accommodation.hotel", "accommodation.guest_house"), "hotel"),
    HOSPITALS(listOf("healthcare.hospital"), "hospital"),
    PHARMACIES(listOf("healthcare.pharmacy"), "pharmacy"),
    TRANSPORT(listOf("public_transport"), "transport"),
    SHOPPING(listOf("commercial.shopping_mall", "commercial.supermarket", "commercial.marketplace"), "shopping"),
    ENTERTAINMENT(listOf("entertainment"), "entertainment"),
    PUBLIC_FACILITIES(listOf("service.financial.atm", "service.post.office", "education.library", "public_service"), "public"),
    OTHER(emptyList(), "place");

    companion object {
        fun fromGeoapifyCategories(categories: List<String>?): PlaceCategory {
            if (categories.isNullOrEmpty()) return OTHER
            // pick the most specific match
            return entries.firstOrNull { cat ->
                cat.geoapifyCategories.any { gc -> categories.any { it == gc || it.startsWith("$gc.") || gc.startsWith("$it.") } }
            } ?: when {
                categories.any { it.startsWith("tourism.sights") } -> ATTRACTIONS
                categories.any { it.startsWith("heritage") || it.startsWith("building.historic") } -> HISTORIC
                categories.any { it.startsWith("entertainment.museum") } -> MUSEUMS
                categories.any { it.startsWith("leisure.park") } -> PARKS
                categories.any { it.startsWith("catering.restaurant") } -> RESTAURANTS
                categories.any { it.startsWith("catering.cafe") } -> CAFES
                categories.any { it.startsWith("accommodation") } -> HOTELS
                categories.any { it.startsWith("healthcare.hospital") } -> HOSPITALS
                categories.any { it.startsWith("healthcare.pharmacy") } -> PHARMACIES
                categories.any { it.startsWith("public_transport") } -> TRANSPORT
                categories.any { it.startsWith("commercial") } -> SHOPPING
                categories.any { it.startsWith("entertainment") } -> ENTERTAINMENT
                categories.any { it.startsWith("service") || it.startsWith("education") || it.startsWith("public_service") } -> PUBLIC_FACILITIES
                else -> OTHER
            }
        }
    }
}

@Serializable
data class RouteResult(
    val distanceMeters: Double,
    val durationSeconds: Double,
    val mode: TravelMode,
    val points: List<LatLng>,
    val legs: List<RouteLeg>,
    val waypoints: List<LatLng>
)

@Serializable
data class RouteLeg(
    val distanceMeters: Double,
    val durationSeconds: Double
)

enum class TravelMode(val apiValue: String) {
    DRIVE("drive"),
    WALK("walk"),
    BICYCLE("bicycle");

    companion object {
        fun fromApi(value: String): TravelMode = entries.firstOrNull { it.apiValue == value } ?: DRIVE
    }
}

@Serializable
data class Trip(
    val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val stops: List<TripStop> = emptyList()
)

@Serializable
data class TripStop(
    val placeId: String,
    val name: String,
    val address: String?,
    val lat: Double,
    val lon: Double,
    val category: PlaceCategory = PlaceCategory.OTHER,
    val order: Int = 0
)

enum class AppLanguage(val tag: String) {
    AR("ar"),
    EN("en")
}

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}
