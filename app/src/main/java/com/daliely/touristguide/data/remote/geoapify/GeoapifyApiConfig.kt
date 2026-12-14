package com.daliely.touristguide.data.remote.geoapify

import com.daliely.touristguide.BuildConfig

/**
 * Central Geoapify configuration.
 *
 * The API key is injected from BuildConfig (sourced from local.properties in local builds
 * or from the GEOAPIFY_API_KEY repository secret in CI). It MUST NOT be logged or printed.
 */
object GeoapifyApiConfig {
    const val BASE_URL: String = BuildConfig.GEOAPIFY_BASE_URL

    private const val PLACEHOLDER_API_KEY = "PUT_YOUR_GEOAPIFY_KEY_HERE"

    /** Raw BuildConfig value. Never log or expose this string. */
    fun apiKey(): String = BuildConfig.GEOAPIFY_API_KEY ?: ""

    /** Trimmed key used by every runtime consumer; single source of truth. */
    fun normalizedApiKey(): String = apiKey().trim()

    /** True only when the runtime key is genuinely usable. */
    fun hasApiKey(): Boolean = isApiKeyConfigured(apiKey())

    /** Pure check for an API key value; safe to unit test with arbitrary inputs. */
    fun isApiKeyConfigured(value: String?): Boolean {
        val trimmed = value?.trim().orEmpty()
        return trimmed.isNotBlank() && trimmed != PLACEHOLDER_API_KEY
    }

    /** Official Geoapify map style URL. Callers redact the key before any logging. */
    fun tileStyleUrl(style: String = "osm-bright", apiKey: String = normalizedApiKey()): String {
        return "https://maps.geoapify.com/v1/styles/$style/style.json?apiKey=${apiKey.trim()}"
    }

    /** Sanitizes a URL for logging by redacting the apiKey query parameter. */
    fun sanitizeUrl(url: String): String = url.replace(Regex("([?&]apiKey=)[^&]+"), "$1REDACTED")
}
