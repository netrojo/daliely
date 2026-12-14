package com.daliely.touristguide.presentation.explore

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daliely.touristguide.data.location.LocationProvider
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import com.daliely.touristguide.data.repository.PlaceStore
import com.daliely.touristguide.domain.model.*
import com.daliely.touristguide.domain.repository.PlacesLocalRepository
import com.daliely.touristguide.domain.usecase.GetNearbyPlacesUseCase
import com.daliely.touristguide.domain.usecase.GetRouteUseCase
import com.daliely.touristguide.util.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExploreUiState(
    val userLocation: LatLng? = null,
    val center: LatLng = LatLng(30.0444, 31.2357), // Cairo default
    val selectedCategory: PlaceCategory = PlaceCategory.ATTRACTIONS,
    val places: List<Place> = emptyList(),
    val selectedPlace: Place? = null,
    val route: RouteResult? = null,
    val routeMode: TravelMode = TravelMode.DRIVE,
    val isLoading: Boolean = false,
    val isRouting: Boolean = false,
    val error: String? = null,
    val apiKeyConfigured: Boolean = GeoapifyApiConfig.hasApiKey(),
    val focusLabel: String? = null
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getNearbyPlacesUseCase: GetNearbyPlacesUseCase,
    private val getRouteUseCase: GetRouteUseCase,
    private val locationProvider: LocationProvider,
    private val placeStore: PlaceStore,
    private val placesLocalRepository: PlacesLocalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ExploreUiState())
    val state: StateFlow<ExploreUiState> = _state.asStateFlow()

    init {
        val lat = savedStateHandle.get<String>("lat")?.toDoubleOrNull()
        val lon = savedStateHandle.get<String>("lon")?.toDoubleOrNull()
        val name = savedStateHandle.get<String>("name")?.ifBlank { null }
        if (lat != null && lon != null) {
            val focus = LatLng(lat, lon)
            _state.update { it.copy(center = focus, focusLabel = name) }
        }
        loadUserLocation(initial = true)
    }

    fun loadUserLocation(initial: Boolean = false) {
        viewModelScope.launch {
            val loc = locationProvider.getCurrentLocation()
            if (loc != null) {
                _state.update { s ->
                    val shouldCenter = initial && s.focusLabel == null
                    s.copy(userLocation = loc, center = if (shouldCenter) loc else s.center)
                }
                if (initial && _state.value.focusLabel == null) loadPlaces()
            } else if (initial) {
                loadPlaces()
            }
        }
    }

    fun selectCategory(category: PlaceCategory) {
        _state.update { it.copy(selectedCategory = category, selectedPlace = null, route = null) }
        loadPlaces()
    }

    fun loadPlaces() {
        val center = _state.value.center
        if (!GeoapifyApiConfig.hasApiKey()) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val res = getNearbyPlacesUseCase(_state.value.selectedCategory, center.lat, center.lon, radiusMeters = 8000, limit = 30)) {
                is ApiResult.Success -> {
                    placeStore.putAll(res.data)
                    _state.update { it.copy(isLoading = false, places = res.data) }
                }
                is ApiResult.Error -> _state.update { it.copy(isLoading = false, error = res.message) }
                else -> {}
            }
        }
    }

    fun onPlaceSelected(place: Place) {
        placeStore.put(place)
        _state.update { it.copy(selectedPlace = place, route = null) }
        viewModelScope.launch { placesLocalRepository.addRecentPlace(place) }
    }

    fun clearSelection() {
        _state.update { it.copy(selectedPlace = null, route = null) }
    }

    fun setRouteMode(mode: TravelMode) {
        _state.update { it.copy(routeMode = mode) }
        if (_state.value.selectedPlace != null) routeToSelected()
    }

    fun routeToSelected() {
        val place = _state.value.selectedPlace ?: return
        val origin = _state.value.userLocation ?: _state.value.center
        viewModelScope.launch {
            _state.update { it.copy(isRouting = true, error = null) }
            val res = getRouteUseCase(
                waypoints = listOf(origin, LatLng(place.lat, place.lon)),
                mode = _state.value.routeMode
            )
            when (res) {
                is ApiResult.Success -> _state.update { it.copy(isRouting = false, route = res.data) }
                is ApiResult.Error -> _state.update { it.copy(isRouting = false, error = res.message) }
                else -> {}
            }
        }
    }

    fun moveCenter(lat: Double, lon: Double) {
        _state.update { it.copy(center = LatLng(lat, lon)) }
    }
}
