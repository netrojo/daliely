package com.daliely.touristguide.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daliely.touristguide.data.location.LocationProvider
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import com.daliely.touristguide.data.repository.PlaceStore
import com.daliely.touristguide.domain.model.LatLng
import com.daliely.touristguide.domain.model.Place
import com.daliely.touristguide.domain.model.PlaceCategory
import com.daliely.touristguide.domain.repository.PlacesLocalRepository
import com.daliely.touristguide.domain.usecase.GetNearbyPlacesUseCase
import com.daliely.touristguide.domain.usecase.ReverseGeocodeUseCase
import com.daliely.touristguide.util.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoadingLocation: Boolean = false,
    val isLoadingNearby: Boolean = false,
    val location: LatLng? = null,
    val locationLabel: String? = null,
    val selectedCategory: PlaceCategory = PlaceCategory.ATTRACTIONS,
    val nearby: List<Place> = emptyList(),
    val recent: List<Place> = emptyList(),
    val error: String? = null,
    val apiKeyConfigured: Boolean = GeoapifyApiConfig.hasApiKey(),
    val permissionDenied: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getNearbyPlacesUseCase: GetNearbyPlacesUseCase,
    private val reverseGeocodeUseCase: ReverseGeocodeUseCase,
    private val locationProvider: LocationProvider,
    private val placesLocalRepository: PlacesLocalRepository,
    private val placeStore: PlaceStore
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            placesLocalRepository.observeRecentPlaces().collect { recent ->
                _state.update { it.copy(recent = recent) }
            }
        }
    }

    fun onPermissionResult(granted: Boolean) {
        _state.update { it.copy(permissionDenied = !granted) }
        if (granted) {
            loadCurrentLocation()
        }
    }

    fun loadCurrentLocation() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingLocation = true, error = null) }
            val loc = locationProvider.getCurrentLocation()
            if (loc == null) {
                _state.update { it.copy(isLoadingLocation = false, error = "Could not get current location. You can choose a location manually by searching.") }
                return@launch
            }
            _state.update { it.copy(location = loc, isLoadingLocation = false) }
            resolveLocationLabel(loc)
            loadNearby()
        }
    }

    fun useManualLocation(latLng: LatLng, label: String?) {
        _state.update { it.copy(location = latLng, locationLabel = label, error = null) }
        loadNearby()
    }

    private fun resolveLocationLabel(loc: LatLng) {
        viewModelScope.launch {
            when (val res = reverseGeocodeUseCase(loc.lat, loc.lon, null)) {
                is ApiResult.Success -> _state.update { it.copy(locationLabel = res.data?.formattedAddress ?: res.data?.name) }
                else -> {}
            }
        }
    }

    fun selectCategory(category: PlaceCategory) {
        _state.update { it.copy(selectedCategory = category) }
        loadNearby()
    }

    fun loadNearby() {
        val loc = _state.value.location ?: return
        if (!GeoapifyApiConfig.hasApiKey()) {
            _state.update { it.copy(error = null, nearby = emptyList()) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoadingNearby = true, error = null) }
            when (val res = getNearbyPlacesUseCase(
                category = _state.value.selectedCategory,
                lat = loc.lat,
                lon = loc.lon,
                radiusMeters = 5000,
                limit = 20
            )) {
                is ApiResult.Success -> {
                    placeStore.putAll(res.data)
                    _state.update { it.copy(isLoadingNearby = false, nearby = res.data) }
                }
                is ApiResult.Error -> _state.update { it.copy(isLoadingNearby = false, error = res.message) }
                else -> {}
            }
        }
    }

    fun onPlaceOpened(place: Place) {
        placeStore.put(place)
        viewModelScope.launch { placesLocalRepository.addRecentPlace(place) }
    }
}
