package com.daliely.touristguide.data.remote.geoapify

import com.daliely.touristguide.BuildConfig

/**
 * Central Geoapify configuration.
 *
 * The API key is injected from BuildConfig (sourced from local.properties).
 * It MUST NOT be logged or printed.
 */
object GeoapifyApiConfig {
    const val BASE_URL: String = BuildConfig.GEOAPIFY_BASE_URL

    /** Map tiles base - used by MapLibre style URL. */
    fun tileStyleUrl(style: String = "osm-bright", apiKey: String = apiKey()): String {
        // Official Geoapify map style URL format.
        return "https://maps.geoapify.com/v1/styles/$style/style.json?apiKey=$apiKey"
    }

    fun apiKey(): String = BuildConfig.GEOAPIFY_API_KEY

    fun hasApiKey(): Boolean {
        val key = apiKey()
        return key.isNotBlank() && key != "PUT_YOUR_GEOAPIFY_KEY_HERE"
    }

    /** Sanitizes a URL for logging by redacting the apiKey query parameter. */
    fun sanitizeUrl(url: String): String {
        return url.replace(Regex("([?&]apiKey=)[^&]+"), "$1REDACTED")
    }
}
