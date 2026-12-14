package com.daliely.touristguide.presentation.placedetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daliely.touristguide.data.location.LocationProvider
import com.daliely.touristguide.data.repository.PlaceStore
import com.daliely.touristguide.domain.model.LatLng
import com.daliely.touristguide.domain.model.Place
import com.daliely.touristguide.domain.model.Trip
import com.daliely.touristguide.domain.repository.PlacesLocalRepository
import com.daliely.touristguide.domain.repository.TripsRepository
import com.daliely.touristguide.util.GeoUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlaceDetailsUiState(
    val place: Place? = null,
    val isFavorite: Boolean = false,
    val distanceFromUserMeters: Double? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val trips: List<Trip> = emptyList(),
    val message: String? = null
)

@HiltViewModel
class PlaceDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val placeStore: PlaceStore,
    private val placesLocalRepository: PlacesLocalRepository,
    private val tripsRepository: TripsRepository,
    private val locationProvider: LocationProvider
) : ViewModel() {

    private val placeId: String = android.net.Uri.decode(savedStateHandle.get<String>("placeId") ?: "")
    private val _state = MutableStateFlow(PlaceDetailsUiState())
    val state: StateFlow<PlaceDetailsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            placesLocalRepository.observeIsFavorite(placeId).collect { fav ->
                _state.update { it.copy(isFavorite = fav) }
            }
        }
        viewModelScope.launch {
            tripsRepository.observeTrips().collect { trips -> _state.update { it.copy(trips = trips) } }
        }
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            var place = placeStore.get(placeId)
            if (place == null) {
                // Try favorites
                place = placesLocalRepository.observeFavorites().first().firstOrNull { it.id == placeId }
            }
            if (place == null) {
                // Try recents
                place = placesLocalRepository.observeRecentPlaces().first().firstOrNull { it.id == placeId }
            }
            if (place == null) {
                _state.update { it.copy(isLoading = false, error = "Place not found. Please open it from search or map.") }
                return@launch
            }
            placeStore.put(place)
            _state.update { it.copy(place = place, isLoading = false) }
            placesLocalRepository.addRecentPlace(place)
            computeDistance(place)
        }
    }

    private fun computeDistance(place: Place) {
        viewModelScope.launch {
            val loc = locationProvider.getCurrentLocation() ?: return@launch
            val meters = GeoUtils.haversineMeters(loc.lat, loc.lon, place.lat, place.lon)
            _state.update { it.copy(distanceFromUserMeters = meters) }
        }
    }

    fun toggleFavorite() {
        val place = _state.value.place ?: return
        viewModelScope.launch {
            if (_state.value.isFavorite) placesLocalRepository.removeFavorite(place.id)
            else placesLocalRepository.addFavorite(place)
        }
    }

    fun addToTrip(tripId: Long) {
        val place = _state.value.place ?: return
        viewModelScope.launch {
            tripsRepository.addStop(tripId, place)
            _state.update { it.copy(message = "added_to_trip") }
        }
    }

    fun createTripAndAdd(name: String) {
        val place = _state.value.place ?: return
        viewModelScope.launch {
            val id = tripsRepository.createTrip(name)
            tripsRepository.addStop(id, place)
            _state.update { it.copy(message = "added_to_trip") }
        }
    }

    fun consumeMessage() { _state.update { it.copy(message = null) } }
}
