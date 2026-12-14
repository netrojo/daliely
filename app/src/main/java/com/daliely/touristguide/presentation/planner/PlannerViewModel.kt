package com.daliely.touristguide.presentation.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daliely.touristguide.data.repository.PlaceStore
import com.daliely.touristguide.domain.model.Trip
import com.daliely.touristguide.domain.repository.TripsRepository
import com.daliely.touristguide.domain.usecase.OptimizeTripOrderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlannerUiState(
    val trips: List<Trip> = emptyList(),
    val selectedTripId: Long? = null,
    val message: String? = null
) {
    val selectedTrip: Trip? get() = trips.firstOrNull { it.id == selectedTripId }
}

@HiltViewModel
class PlannerViewModel @Inject constructor(
    private val tripsRepository: TripsRepository,
    private val optimizeTripOrderUseCase: OptimizeTripOrderUseCase,
    private val placeStore: PlaceStore
) : ViewModel() {

    private val _state = MutableStateFlow(PlannerUiState())
    val state: StateFlow<PlannerUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            tripsRepository.observeTrips().collect { trips ->
                _state.update { s ->
                    val selected = s.selectedTripId?.takeIf { id -> trips.any { it.id == id } } ?: trips.firstOrNull()?.id
                    s.copy(trips = trips, selectedTripId = selected)
                }
            }
        }
    }

    fun selectTrip(id: Long) { _state.update { it.copy(selectedTripId = id) } }

    fun createTrip(name: String) {
        viewModelScope.launch {
            val id = tripsRepository.createTrip(name)
            _state.update { it.copy(selectedTripId = id) }
        }
    }

    fun renameTrip(id: Long, name: String) {
        viewModelScope.launch { tripsRepository.renameTrip(id, name) }
    }

    fun deleteTrip(id: Long) {
        viewModelScope.launch { tripsRepository.deleteTrip(id) }
    }

    fun removeStop(tripId: Long, placeId: String) {
        viewModelScope.launch { tripsRepository.removeStop(tripId, placeId) }
    }

    fun moveStop(tripId: Long, fromIndex: Int, toIndex: Int) {
        val trip = _state.value.trips.firstOrNull { it.id == tripId } ?: return
        val stops = trip.stops.sortedBy { it.order }.toMutableList()
        if (fromIndex !in stops.indices || toIndex !in stops.indices) return
        val item = stops.removeAt(fromIndex)
        stops.add(toIndex, item)
        viewModelScope.launch { tripsRepository.reorderStops(tripId, stops.map { it.placeId }) }
    }

    fun optimizeTrip(tripId: Long) {
        val trip = _state.value.trips.firstOrNull { it.id == tripId } ?: return
        val optimized = optimizeTripOrderUseCase(trip.stops.sortedBy { it.order })
        viewModelScope.launch {
            tripsRepository.reorderStops(tripId, optimized.map { it.placeId })
            _state.update { it.copy(message = "optimized") }
        }
    }

    fun consumeMessage() { _state.update { it.copy(message = null) } }
}
