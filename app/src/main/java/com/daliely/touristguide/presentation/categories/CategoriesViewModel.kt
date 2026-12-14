package com.daliely.touristguide.presentation.categories

import androidx.lifecycle.SavedStateHandle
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
import com.daliely.touristguide.util.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoriesUiState(
    val selectedCategory: PlaceCategory = PlaceCategory.ATTRACTIONS,
    val location: LatLng? = null,
    val isLoading: Boolean = false,
    val places: List<Place> = emptyList(),
    val error: String? = null,
    val apiKeyConfigured: Boolean = GeoapifyApiConfig.hasApiKey(),
    val needsLocation: Boolean = false
)

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val getNearbyPlacesUseCase: GetNearbyPlacesUseCase,
    private val locationProvider: LocationProvider,
    private val placeStore: PlaceStore,
    private val placesLocalRepository: PlacesLocalRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(CategoriesUiState())
    val state: StateFlow<CategoriesUiState> = _state.asStateFlow()

    init {
        val catName = savedStateHandle.get<String>("cat")?.takeIf { it.isNotBlank() }
        val lat = savedStateHandle.get<String>("lat")?.toDoubleOrNull()
        val lon = savedStateHandle.get<String>("lon")?.toDoubleOrNull()
        val category = catName?.let { runCatching { PlaceCategory.valueOf(it) }.getOrNull() } ?: PlaceCategory.ATTRACTIONS
        _state.update { it.copy(selectedCategory = category, location = if (lat != null && lon != null) LatLng(lat, lon) else null) }
        if (lat != null && lon != null) {
            load()
        } else {
            // Try to get current location
            viewModelScope.launch {
                val loc = locationProvider.getCurrentLocation()
                if (loc != null) {
                    _state.update { it.copy(location = loc) }
                    load()
                } else {
                    _state.update { it.copy(needsLocation = true) }
                }
            }
        }
    }

    fun selectCategory(category: PlaceCategory) {
        _state.update { it.copy(selectedCategory = category) }
        load()
    }

    fun setLocation(latLng: LatLng) {
        _state.update { it.copy(location = latLng, needsLocation = false) }
        load()
    }

    fun load() {
        val loc = _state.value.location ?: run {
            _state.update { it.copy(needsLocation = true) }
            return
        }
        if (!GeoapifyApiConfig.hasApiKey()) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, needsLocation = false) }
            when (val res = getNearbyPlacesUseCase(_state.value.selectedCategory, loc.lat, loc.lon, radiusMeters = 8000, limit = 30)) {
                is ApiResult.Success -> {
                    placeStore.putAll(res.data)
                    _state.update { it.copy(isLoading = false, places = res.data) }
                }
                is ApiResult.Error -> _state.update { it.copy(isLoading = false, error = res.message) }
                else -> {}
            }
        }
    }

    fun onPlaceOpened(place: Place) {
        placeStore.put(place)
        viewModelScope.launch { placesLocalRepository.addRecentPlace(place) }
    }
}
