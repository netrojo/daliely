package com.daliely.touristguide.presentation.routedetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daliely.touristguide.domain.model.RouteResult
import com.daliely.touristguide.domain.model.TravelMode
import com.daliely.touristguide.domain.model.Trip
import com.daliely.touristguide.domain.repository.TripsRepository
import com.daliely.touristguide.domain.usecase.CalculateTripRouteUseCase
import com.daliely.touristguide.util.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RouteDetailsUiState(
    val trip: Trip? = null,
    val mode: TravelMode = TravelMode.DRIVE,
    val route: RouteResult? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class RouteDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val tripsRepository: TripsRepository,
    private val calculateTripRouteUseCase: CalculateTripRouteUseCase
) : ViewModel() {

    private val tripId: Long = savedStateHandle.get<Long>("tripId") ?: -1L
    private val _state = MutableStateFlow(RouteDetailsUiState())
    val state: StateFlow<RouteDetailsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            tripsRepository.observeTrip(tripId).collect { trip ->
                _state.update { it.copy(trip = trip) }
            }
        }
        calculate()
    }

    fun setMode(mode: TravelMode) {
        _state.update { it.copy(mode = mode) }
        calculate()
    }

    fun calculate() {
        viewModelScope.launch {
            val trip = tripsRepository.getTrip(tripId)
            if (trip == null) {
                _state.update { it.copy(error = "Trip not found") }
                return@launch
            }
            if (trip.stops.size < 2) {
                _state.update { it.copy(trip = trip, error = "Add at least two stops to calculate a route") }
                return@launch
            }
            _state.update { it.copy(isLoading = true, error = null, trip = trip) }
            when (val res = calculateTripRouteUseCase(trip, _state.value.mode)) {
                is ApiResult.Success -> _state.update { it.copy(isLoading = false, route = res.data) }
                is ApiResult.Error -> _state.update { it.copy(isLoading = false, error = res.message) }
                else -> {}
            }
        }
    }
}
