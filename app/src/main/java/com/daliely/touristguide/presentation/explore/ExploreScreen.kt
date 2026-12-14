package com.daliely.touristguide.presentation.explore

import android.Manifest
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import com.daliely.touristguide.domain.model.Place
import com.daliely.touristguide.domain.model.PlaceCategory
import com.daliely.touristguide.domain.model.TravelMode
import com.daliely.touristguide.presentation.components.categoryLabel
import com.daliely.touristguide.util.GeoUtils
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng as MLatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ExploreScreen(
    focusLat: Double?,
    focusLon: Double?,
    focusName: String?,
    onOpenPlace: (String) -> Unit,
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = rememberMapViewWithLifecycle()

    val permissions = rememberMultiplePermissionsState(
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    )

    val categories = listOf(
        PlaceCategory.ATTRACTIONS, PlaceCategory.HISTORIC, PlaceCategory.MUSEUMS,
        PlaceCategory.RESTAURANTS, PlaceCategory.CAFES, PlaceCategory.HOTELS, PlaceCategory.PARKS,
        PlaceCategory.HOSPITALS, PlaceCategory.PHARMACIES, PlaceCategory.TRANSPORT, PlaceCategory.SHOPPING
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text(focusName ?: stringResource(R.string.explore_title)) }) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (!state.apiKeyConfigured) {
                Card(
                    Modifier.padding(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(stringResource(R.string.missing_api_key), color = MaterialTheme.colorScheme.onErrorContainer)
                        Text(stringResource(R.string.missing_api_key_message), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { viewModel.selectCategory(cat) },
                        label = { Text(categoryLabel(cat)) }
                    )
                }
            }

            Box(Modifier.fillMaxWidth().weight(1f)) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize(),
                    update = { mv ->
                        mv.getMapAsync { map ->
                            setupMap(map, context)
                            renderMap(map, context, state)
                            map.setOnMarkerClickListener { marker ->
                                val place = state.places.firstOrNull { it.id == marker.snippet }
                                if (place != null) {
                                    viewModel.onPlaceSelected(place)
                                    true
                                } else {
                                    false
                                }
                            }
                        }
                    }
                )

                Column(
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmallFloatingActionButton(onClick = {
                        if (permissions.allPermissionsGranted) viewModel.loadUserLocation(initial = false)
                        else permissions.launchMultiplePermissionRequest()
                    }) {
                        Icon(Icons.Default.MyLocation, contentDescription = stringResource(R.string.my_location))
                    }
                }

                if (state.isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter))
                }
            }

            // Bottom info panel
            Surface(tonalElevation = 2.dp) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val selected = state.selectedPlace
                    if (selected == null) {
                        Text(stringResource(R.string.map_attribution), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (state.error != null) Text(state.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text(selected.name, style = MaterialTheme.typography.titleMedium)
                        selected.formattedAddress?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = state.routeMode == TravelMode.DRIVE, onClick = { viewModel.setRouteMode(TravelMode.DRIVE) }, label = { Text(stringResource(R.string.route_mode_drive)) })
                            FilterChip(selected = state.routeMode == TravelMode.WALK, onClick = { viewModel.setRouteMode(TravelMode.WALK) }, label = { Text(stringResource(R.string.route_mode_walk)) })
                            FilterChip(selected = state.routeMode == TravelMode.BICYCLE, onClick = { viewModel.setRouteMode(TravelMode.BICYCLE) }, label = { Text(stringResource(R.string.route_mode_bike)) })
                        }
                        state.route?.let { route ->
                            Text(
                                "${stringResource(R.string.total_distance)}: ${GeoUtils.formatDistance(route.distanceMeters)} (${stringResource(R.string.by_road)}) • ${stringResource(R.string.total_time)}: ${GeoUtils.formatDuration(route.durationSeconds)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { viewModel.routeToSelected() }, enabled = !state.isRouting) {
                                Icon(Icons.Default.Directions, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (state.isRouting) stringResource(R.string.loading) else stringResource(R.string.get_directions))
                            }
                            OutlinedButton(onClick = { onOpenPlace(selected.id) }) {
                                Icon(Icons.Default.Place, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.place_details))
                            }
                            TextButton(onClick = { viewModel.clearSelection() }) { Text(stringResource(R.string.close)) }
                        }
                        if (state.error != null) Text(state.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

private fun setupMap(map: MapLibreMap, context: Context) {
    if (map.style == null) {
        val styleUrl = if (GeoapifyApiConfig.hasApiKey()) {
            GeoapifyApiConfig.tileStyleUrl("osm-bright", GeoapifyApiConfig.apiKey())
        } else {
            // Fallback to MapLibre demo style if no key configured (map still renders)
            "https://demotiles.maplibre.org/style.json"
        }
        map.setStyle(styleUrl)
    }
    map.uiSettings.isCompassEnabled = true
    map.uiSettings.isRotateGesturesEnabled = true
}

private fun renderMap(map: MapLibreMap, context: Context, state: ExploreUiState) {
    // Camera (only when no camera set yet or when focused)
    val target = state.selectedPlace?.let { MLatLng(it.lat, it.lon) } ?: MLatLng(state.center.lat, state.center.lon)
    val current = map.cameraPosition.target
    if (current == null || distanceApprox(current.latitude, current.longitude, target.latitude, target.longitude) > 0.0001) {
        val zoom = if (state.selectedPlace != null) 14.0 else 12.0
        map.cameraPosition = CameraPosition.Builder().target(target).zoom(zoom).build()
    }

    map.clear()

    // User location marker
    state.userLocation?.let { me ->
        map.addMarker(
            MarkerOptions()
                .position(MLatLng(me.lat, me.lon))
                .title(context.getString(R.string.my_location))
        )
    }

    // Place markers
    state.places.forEach { place ->
        map.addMarker(
            MarkerOptions()
                .position(MLatLng(place.lat, place.lon))
                .title(place.name)
                .snippet(place.id)
        )
    }

    // Selected place marker (ensure visible even if not in list)
    state.selectedPlace?.let { sel ->
        if (state.places.none { it.id == sel.id }) {
            map.addMarker(MarkerOptions().position(MLatLng(sel.lat, sel.lon)).title(sel.name).snippet(sel.id))
        }
    }

    // Route polyline
    val route = state.route
    if (route != null && route.points.isNotEmpty()) {
        val pts = route.points.map { MLatLng(it.lat, it.lon) }
        map.addPolyline(
            PolylineOptions()
                .addAll(pts)
                .color(Color.parseColor("#0F766E"))
                .width(5f)
        )
    }
}

private fun distanceApprox(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val dLat = lat1 - lat2
    val dLon = lon1 - lon2
    return kotlin.math.sqrt(dLat * dLat + dLon * dLon)
}

@Composable
private fun rememberMapViewWithLifecycle(): MapView {
    val context = LocalContext.current
    val mapView = remember { MapView(context) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> mapView.onCreate(null)
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            try { mapView.onDestroy() } catch (_: Exception) {}
        }
    }
    return mapView
}
