package com.daliely.touristguide.domain

import com.daliely.touristguide.domain.model.LatLng
import com.daliely.touristguide.domain.model.TripStop
import com.daliely.touristguide.domain.usecase.OptimizeTripOrderUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OptimizeTripOrderUseCaseTest {
    private val useCase = OptimizeTripOrderUseCase()

    @Test
    fun `optimize orders nearest neighbor`() {
        // Start near A, then C is far, B is near A
        val stops = listOf(
            TripStop("a", "A", null, 0.0, 0.0, order = 0),
            TripStop("c", "C", null, 10.0, 10.0, order = 1),
            TripStop("b", "B", null, 1.0, 1.0, order = 2)
        )
        val result = useCase(stops, start = LatLng(0.0, 0.0))
        assertEquals(listOf("a", "b", "c"), result.map { it.placeId })
    }

    @Test
    fun `optimize keeps all stops`() {
        val stops = listOf(
            TripStop("1", "1", null, 0.0, 0.0),
            TripStop("2", "2", null, 1.0, 1.0),
            TripStop("3", "3", null, 2.0, 2.0)
        )
        val result = useCase(stops)
        assertEquals(3, result.size)
        assertTrue(result.map { it.placeId }.containsAll(listOf("1","2","3")))
    }
}
