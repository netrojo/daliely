package com.daliely.touristguide.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daliely.touristguide.data.repository.PlaceStore
import com.daliely.touristguide.domain.model.Place
import com.daliely.touristguide.domain.repository.PlacesLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val placesLocalRepository: PlacesLocalRepository,
    private val placeStore: PlaceStore
) : ViewModel() {
    val favorites: StateFlow<List<Place>> = placesLocalRepository.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun remove(placeId: String) {
        viewModelScope.launch { placesLocalRepository.removeFavorite(placeId) }
    }

    fun onOpen(place: Place) {
        placeStore.put(place)
        viewModelScope.launch { placesLocalRepository.addRecentPlace(place) }
    }
}
