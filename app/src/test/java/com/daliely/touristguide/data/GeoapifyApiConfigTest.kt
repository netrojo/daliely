package com.daliely.touristguide.data

import com.daliely.touristguide.BuildConfig
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies Geoapify API key validation without using or printing a real key.
 */
class GeoapifyApiConfigTest {

    private val fakeKey = "abcdef0123456789abcdef0123456789"

    @Test
    fun `configured api key is accepted`() {
        assertTrue(GeoapifyApiConfig.isApiKeyConfigured(fakeKey))
    }

    @Test
    fun `missing api key is rejected`() {
        assertFalse(GeoapifyApiConfig.isApiKeyConfigured(null))
    }

    @Test
    fun `empty api key is rejected`() {
        assertFalse(GeoapifyApiConfig.isApiKeyConfigured(""))
    }

    @Test
    fun `blank api key is rejected`() {
        assertFalse(GeoapifyApiConfig.isApiKeyConfigured("   "))
    }

    @Test
    fun `whitespace only api key is rejected`() {
        assertFalse(GeoapifyApiConfig.isApiKeyConfigured("\t \n"))
    }

    @Test
    fun `placeholder api key is rejected`() {
        assertFalse(GeoapifyApiConfig.isApiKeyConfigured("PUT_YOUR_GEOAPIFY_KEY_HERE"))
    }

    @Test
    fun `padded placeholder api key is rejected`() {
        assertFalse(GeoapifyApiConfig.isApiKeyConfigured("  PUT_YOUR_GEOAPIFY_KEY_HERE  "))
    }

    @Test
    fun `padded api key is accepted after trimming`() {
        assertTrue(GeoapifyApiConfig.isApiKeyConfigured("  $fakeKey  "))
    }

    @Test
    fun `runtime configuration uses the pure validation check`() {
        assertEquals(
            GeoapifyApiConfig.isApiKeyConfigured(BuildConfig.GEOAPIFY_API_KEY),
            GeoapifyApiConfig.hasApiKey()
        )
    }

    @Test
    fun `tile style url trims the supplied key`() {
        val url = GeoapifyApiConfig.tileStyleUrl("osm-bright", "  $fakeKey  ")
        assertTrue(url.contains("apiKey=$fakeKey"))
        assertTrue(url.contains("/v1/styles/osm-bright/style.json"))
    }

    @Test
    fun `sanitize url redacts the api key`() {
        val url = "https://api.geoapify.com/v1/geocode/search?text=Cairo&apiKey=$fakeKey"
        val sanitized = GeoapifyApiConfig.sanitizeUrl(url)
        assertFalse(sanitized.contains(fakeKey))
        assertTrue(sanitized.contains("apiKey=REDACTED"))
    }
}
