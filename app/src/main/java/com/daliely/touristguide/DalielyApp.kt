package com.daliely.touristguide

import android.app.Application
import android.util.Log
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import dagger.hilt.android.HiltAndroidApp
import org.maplibre.android.MapLibre

@HiltAndroidApp
class DalielyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize MapLibre once per process. getInstance throws if called twice in some versions;
        // guard to be safe across config changes/process quirks.
        try {
            MapLibre.getInstance(this)
        } catch (_: Exception) {
            // Already initialized
        }
        logGeoapifyConfigDiagnostic()
    }

    /**
     * Logs only the shape of the BuildConfig key — never its value — so configuration
     * propagation can be verified from logcat under the tag "DalielyGeoapifyConfig".
     */
    private fun logGeoapifyConfigDiagnostic() {
        val rawKey: String? = BuildConfig.GEOAPIFY_API_KEY
        Log.d(
            "DalielyGeoapifyConfig",
            "buildVariant=${BuildConfig.BUILD_TYPE} " +
                "keyNull=${rawKey == null} " +
                "keyEmpty=${rawKey?.isEmpty() ?: true} " +
                "keyWhitespaceOnly=${rawKey != null && rawKey.isBlank() && rawKey.isNotEmpty()} " +
                "keyLength=${rawKey?.length ?: -1} " +
                "runtimeConfigured=${GeoapifyApiConfig.hasApiKey()}"
        )
    }
}
