package com.daliely.touristguide

import android.app.Application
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
    }
}
