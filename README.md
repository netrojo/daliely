# Daliely (دليلي)

Daliely is an Android tourist guide app built with Kotlin, Jetpack Compose, Material 3, MapLibre, and Geoapify (OpenStreetMap-based data). It helps users explore nearby places, view place details, plan daily trips, and calculate routes.

## Features

- Arabic (RTL, default) and English (LTR) UI.
- Geoapify integration:
  - Geocoding (forward/reverse) via `/v1/geocode/search` and `/v1/geocode/reverse`.
  - Places via `/v2/places` (categories, nearby radius, limits).
  - Routing via `/v1/routing` (drive/walk/bicycle, distance, time, geometry).
  - Map tiles/styles via Geoapify + MapLibre.
- MapLibre map with markers, selected place, route polyline, and OSM/Geoapify attribution.
- GPS/location permission flow (with manual search fallback).
- Place details (name/address/category/coordinates/distance/optional contact/hours/description/image when available).
- Favorites, recent places, cached place results (Room).
- Daily trip planner (create/edit/delete/reorder/optimize order with nearest-neighbor heuristic, calculate real route).
- No AI services, no Google Maps SDK, no Google Places API.

## Project

- Package: `com.daliely.touristguide`
- Min SDK: 26
- Target/Compile SDK: 35

## API key configuration (required for live Geoapify data)

1. Copy `local.properties.example` to `local.properties` (or edit `local.properties`).
2. Set your key:

```properties
sdk.dir=/path/to/Android/Sdk
GEOAPIFY_API_KEY=YOUR_REAL_GEOAPIFY_KEY
```

`local.properties` is gitignored and must never be committed. The key is injected via BuildConfig and an OkHttp interceptor; it is not hardcoded in source and is redacted from logs.

> Note: Android app keys can be extracted from distributed APKs. Use Geoapify key restrictions/usage limits in the Geoapify dashboard.

## Build

```bash
export JAVA_HOME=/path/to/jdk17+
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

APK output (when built): `app/build/outputs/apk/debug/app-debug.apk`

## Tests

Unit tests cover Geoapify DTO parsing/mapping, repository behavior with MockWebServer (no real API key/network needed), GeoUtils (Haversine), and nearest-neighbor trip ordering.

```bash
./gradlew testDebugUnitTest
```

## GitHub Actions

Workflow: `.github/workflows/android-build.yml`  
It runs unit tests and builds the debug APK, uploading the APK as an artifact. It does not require a real Geoapify key (BuildConfig will be empty unless provided via secrets).

## Data sources & attribution

- Map/place/routing data: Geoapify (OpenStreetMap-based). https://www.geoapify.com/
- Map rendering: MapLibre. https://maplibre.org/
- Base map data: © OpenStreetMap contributors.
- Images (only when a valid source is present): Wikimedia Commons.

## Notes / limitations

- Live search/places/routing require a valid Geoapify API key and network.
- Without a key, the app builds and runs but shows a clear missing-key/configuration state for live Geoapify features; saved favorites/trips remain available.
- Place fields (phone, website, hours, image) are shown only when provided by the data source.
- Nearest-neighbor trip optimization is a heuristic (not guaranteed globally optimal). Road distance/time comes from Geoapify Routing.
