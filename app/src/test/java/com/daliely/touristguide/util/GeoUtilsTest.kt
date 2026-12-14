package com.daliely.touristguide.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoUtilsTest {
    @Test
    fun `haversine distance between same point is zero`() {
        val d = GeoUtils.haversineMeters(30.0444, 31.2357, 30.0444, 31.2357)
        assertEquals(0.0, d, 0.001)
    }

    @Test
    fun `haversine distance cairo to giza is reasonable`() {
        // Cairo (30.0444, 31.2357) to Giza (30.0131, 31.2089) ~5km
        val d = GeoUtils.haversineMeters(30.0444, 31.2357, 30.0131, 31.2089)
        assertTrue("distance was $d", d in 3000.0..7000.0)
    }

    @Test
    fun `formatDistance meters`() {
        assertEquals("500 m", GeoUtils.formatDistance(500.0))
    }

    @Test
    fun `formatDistance kilometers`() {
        val s = GeoUtils.formatDistance(1500.0)
        assertTrue(s.contains("km"))
    }

    @Test
    fun `formatDuration minutes and hours`() {
        assertEquals("10 min", GeoUtils.formatDuration(600.0))
        assertEquals("1 h 1 min", GeoUtils.formatDuration(3660.0))
    }
}
