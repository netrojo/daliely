package com.daliely.touristguide.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import com.daliely.touristguide.data.repository.PlaceStore
import com.daliely.touristguide.domain.model.Place
import com.daliely.touristguide.domain.repository.PlacesLocalRepository
import com.daliely.touristguide.domain.usecase.SearchPlacesUseCase
import com.daliely.touristguide.util.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<Place> = emptyList(),
    val error: String? = null,
    val hasSearched: Boolean = false,
    val apiKeyConfigured: Boolean = GeoapifyApiConfig.hasApiKey()
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchPlacesUseCase: SearchPlacesUseCase,
    private val placesLocalRepository: PlacesLocalRepository,
    private val placeStore: PlaceStore
) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()
    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _state.update { it.copy(results = emptyList(), hasSearched = false, error = null) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(450) // debounce
            performSearch(query.trim())
        }
    }

    fun search() {
        val q = _state.value.query.trim()
        if (q.isBlank()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch { performSearch(q) }
    }

    private suspend fun performSearch(query: String) {
        _state.update { it.copy(isLoading = true, error = null, hasSearched = true) }
        when (val res = searchPlacesUseCase(query, lang = null, limit = 15)) {
            is ApiResult.Success -> {
                placeStore.putAll(res.data)
                _state.update { it.copy(isLoading = false, results = res.data) }
            }
            is ApiResult.Error -> _state.update { it.copy(isLoading = false, error = res.message) }
            else -> {}
        }
    }

    fun onPlaceOpened(place: Place) {
        placeStore.put(place)
        viewModelScope.launch { placesLocalRepository.addRecentPlace(place) }
    }
}
