package com.daliely.touristguide.data.local.db

import com.daliely.touristguide.data.local.entity.*
import com.daliely.touristguide.domain.model.*

fun Place.toFavoriteEntity(savedAt: Long = System.currentTimeMillis()) = FavoritePlaceEntity(
    placeId = id,
    name = name,
    formattedAddress = formattedAddress,
    city = city,
    country = country,
    lat = lat,
    lon = lon,
    categoriesCsv = categories.joinToString("|"),
    primaryCategory = primaryCategory.name,
    phone = phone,
    website = website,
    openingHours = openingHours,
    description = description,
    imageUrl = imageUrl,
    imageSource = imageSource,
    source = source,
    savedAt = savedAt
)

fun FavoritePlaceEntity.toDomain() = Place(
    id = placeId,
    name = name,
    formattedAddress = formattedAddress,
    city = city,
    country = country,
    lat = lat,
    lon = lon,
    categories = if (categoriesCsv.isBlank()) emptyList() else categoriesCsv.split("|"),
    primaryCategory = runCatching { PlaceCategory.valueOf(primaryCategory) }.getOrDefault(PlaceCategory.OTHER),
    distanceMeters = null,
    phone = phone,
    website = website,
    openingHours = openingHours,
    description = description,
    imageUrl = imageUrl,
    imageSource = imageSource,
    source = source
)

fun Place.toRecentEntity(viewedAt: Long = System.currentTimeMillis()) = RecentPlaceEntity(
    placeId = id,
    name = name,
    formattedAddress = formattedAddress,
    city = city,
    country = country,
    lat = lat,
    lon = lon,
    categoriesCsv = categories.joinToString("|"),
    primaryCategory = primaryCategory.name,
    phone = phone,
    website = website,
    openingHours = openingHours,
    description = description,
    imageUrl = imageUrl,
    imageSource = imageSource,
    source = source,
    viewedAt = viewedAt
)

fun RecentPlaceEntity.toDomain() = Place(
    id = placeId,
    name = name,
    formattedAddress = formattedAddress,
    city = city,
    country = country,
    lat = lat,
    lon = lon,
    categories = if (categoriesCsv.isBlank()) emptyList() else categoriesCsv.split("|"),
    primaryCategory = runCatching { PlaceCategory.valueOf(primaryCategory) }.getOrDefault(PlaceCategory.OTHER),
    distanceMeters = null,
    phone = phone,
    website = website,
    openingHours = openingHours,
    description = description,
    imageUrl = imageUrl,
    imageSource = imageSource,
    source = source
)

fun Place.toCachedEntity(cacheKey: String, cachedAt: Long = System.currentTimeMillis()) = CachedPlaceEntity(
    cacheKey = cacheKey,
    placeId = id,
    name = name,
    formattedAddress = formattedAddress,
    city = city,
    country = country,
    lat = lat,
    lon = lon,
    categoriesCsv = categories.joinToString("|"),
    primaryCategory = primaryCategory.name,
    distanceMeters = distanceMeters,
    phone = phone,
    website = website,
    openingHours = openingHours,
    description = description,
    imageUrl = imageUrl,
    imageSource = imageSource,
    source = source,
    cachedAt = cachedAt
)

fun CachedPlaceEntity.toDomain() = Place(
    id = placeId,
    name = name,
    formattedAddress = formattedAddress,
    city = city,
    country = country,
    lat = lat,
    lon = lon,
    categories = if (categoriesCsv.isBlank()) emptyList() else categoriesCsv.split("|"),
    primaryCategory = runCatching { PlaceCategory.valueOf(primaryCategory) }.getOrDefault(PlaceCategory.OTHER),
    distanceMeters = distanceMeters,
    phone = phone,
    website = website,
    openingHours = openingHours,
    description = description,
    imageUrl = imageUrl,
    imageSource = imageSource,
    source = source
)

fun TripStopEntity.toDomain() = TripStop(
    placeId = placeId,
    name = name,
    address = address,
    lat = lat,
    lon = lon,
    category = runCatching { PlaceCategory.valueOf(category) }.getOrDefault(PlaceCategory.OTHER),
    order = orderIndex
)

fun TripStop.toEntity(tripId: Long) = TripStopEntity(
    tripId = tripId,
    placeId = placeId,
    name = name,
    address = address,
    lat = lat,
    lon = lon,
    category = category.name,
    orderIndex = order
)
