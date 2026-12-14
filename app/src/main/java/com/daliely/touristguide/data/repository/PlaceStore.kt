package com.daliely.touristguide.data.repository

import com.daliely.touristguide.domain.model.Place
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Simple in-memory store to pass selected place objects between screens.
 * Also serves as a lightweight cache for recently resolved places.
 */
@Singleton
class PlaceStore @Inject constructor() {
    private val map = linkedMapOf<String, Place>()
    private val _selectedPlaceId = MutableStateFlow<String?>(null)
    val selectedPlaceId: StateFlow<String?> = _selectedPlaceId.asStateFlow()

    @Synchronized
    fun put(place: Place) {
        map[place.id] = place
        // keep small
        while (map.size > 200) {
            val firstKey = map.entries.firstOrNull()?.key ?: break
            map.remove(firstKey)
        }
    }

    @Synchronized
    fun putAll(places: List<Place>) {
        places.forEach { map[it.id] = it }
    }

    @Synchronized
    fun get(id: String): Place? = map[id]

    fun select(place: Place) {
        put(place)
        _selectedPlaceId.value = place.id
    }
}
