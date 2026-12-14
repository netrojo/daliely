package com.daliely.touristguide.data.repository

import com.daliely.touristguide.data.local.dao.TripsDao
import com.daliely.touristguide.data.local.db.toDomain
import com.daliely.touristguide.data.local.db.toEntity
import com.daliely.touristguide.data.local.entity.TripEntity
import com.daliely.touristguide.domain.model.Place
import com.daliely.touristguide.domain.model.Trip
import com.daliely.touristguide.domain.model.TripStop
import com.daliely.touristguide.domain.repository.TripsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripsRepositoryImpl @Inject constructor(
    private val tripsDao: TripsDao
) : TripsRepository {

    override fun observeTrips(): Flow<List<Trip>> {
        return tripsDao.observeTrips().map { trips ->
            trips.map { trip ->
                val stops = tripsDao.getStops(trip.id).map { it.toDomain() }
                Trip(id = trip.id, name = trip.name, createdAt = trip.createdAt, stops = stops)
            }
        }
    }

    override fun observeTrip(tripId: Long): Flow<Trip?> {
        return combine(tripsDao.observeTrip(tripId), tripsDao.observeStops(tripId)) { trip, stops ->
            trip?.let {
                Trip(
                    id = it.id,
                    name = it.name,
                    createdAt = it.createdAt,
                    stops = stops.map { s -> s.toDomain() }
                )
            }
        }
    }

    override suspend fun createTrip(name: String): Long {
        return tripsDao.insert(TripEntity(name = name.trim().ifBlank { "Trip" }, createdAt = System.currentTimeMillis()))
    }

    override suspend fun deleteTrip(tripId: Long) {
        tripsDao.deleteStopsForTrip(tripId)
        tripsDao.delete(tripId)
    }

    override suspend fun renameTrip(tripId: Long, name: String) {
        tripsDao.rename(tripId, name.trim().ifBlank { "Trip" })
    }

    override suspend fun addStop(tripId: Long, place: Place) {
        val existing = tripsDao.getStops(tripId)
        if (existing.any { it.placeId == place.id }) return
        val nextOrder = (existing.maxOfOrNull { it.orderIndex } ?: -1) + 1
        tripsDao.insertStop(
            TripStop(
                placeId = place.id,
                name = place.name,
                address = place.formattedAddress,
                lat = place.lat,
                lon = place.lon,
                category = place.primaryCategory,
                order = nextOrder
            ).toEntity(tripId)
        )
    }

    override suspend fun removeStop(tripId: Long, placeId: String) {
        tripsDao.deleteStop(tripId, placeId)
        // recompact order
        val remaining = tripsDao.getStops(tripId).sortedBy { it.orderIndex }
        tripsDao.replaceStops(tripId, remaining.mapIndexed { index, entity -> entity.copy(orderIndex = index) })
    }

    override suspend fun reorderStops(tripId: Long, orderedPlaceIds: List<String>) {
        val current = tripsDao.getStops(tripId).associateBy { it.placeId }
        val reordered = orderedPlaceIds.mapIndexedNotNull { index, placeId ->
            current[placeId]?.copy(orderIndex = index)
        }
        if (reordered.isNotEmpty()) {
            tripsDao.replaceStops(tripId, reordered)
        }
    }

    override suspend fun getTrip(tripId: Long): Trip? {
        val trip = tripsDao.getTrip(tripId) ?: return null
        val stops = tripsDao.getStops(tripId).map { it.toDomain() }
        return Trip(id = trip.id, name = trip.name, createdAt = trip.createdAt, stops = stops)
    }
}
