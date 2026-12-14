package com.daliely.touristguide.presentation.explore

import android.Manifest
import android.content.Context
import android.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import com.daliely.touristguide.domain.model.PlaceCategory
import com.daliely.touristguide.domain.model.TravelMode
import com.daliely.touristguide.presentation.components.*
import com.daliely.touristguide.presentation.theme.DalielySpacing
import com.daliely.touristguide.presentation.theme.DalielyTheme
import com.daliely.touristguide.util.GeoUtils
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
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
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPlace: (String) -> Unit,
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val mapView = rememberMapViewWithLifecycle()
    val permissions = rememberMultiplePermissionsState(
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    )
    val categories = listOf(
        PlaceCategory.ATTRACTIONS, PlaceCategory.HISTORIC, PlaceCategory.MUSEUMS,
        PlaceCategory.RESTAURANTS, PlaceCategory.CAFES, PlaceCategory.HOTELS, PlaceCategory.PARKS,
        PlaceCategory.HOSPITALS, PlaceCategory.PHARMACIES, PlaceCategory.TRANSPORT, PlaceCategory.SHOPPING
    )
    var showFilter by remember { mutableStateOf(false) }
    var mapInstance by remember { mutableStateOf<MapLibreMap?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val filterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            DalielyTopBar(
                title = focusName ?: stringResource(R.string.explore_title),
                subtitle = stringResource(R.string.map_attribution),
                actions = {
                    DalielyIconButton(
                        icon = Icons.Filled.Settings,
                        label = stringResource(R.string.settings_title),
                        onClick = onOpenSettings
                    )
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState())
                    .padding(horizontal = DalielySpacing.Md, vertical = DalielySpacing.Xs),
                horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Xs)
            ) {
                categories.forEach { category ->
                    CategoryChip(
                        label = categoryLabel(category),
                        icon = categoryIcon(category),
                        selected = state.selectedCategory == category,
                        onClick = { viewModel.selectCategory(category) }
                    )
                }
            }

            Box(Modifier.fillMaxWidth().weight(1f)) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize(),
                    update = { mv ->
                        mv.getMapAsync { map ->
                            mapInstance = map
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

                Surface(
                    onClick = onOpenSearch,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(DalielySpacing.Md)
                        .widthIn(max = 280.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = DalielyTheme.colors.surface,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, DalielyTheme.colors.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = DalielySpacing.Md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = DalielyTheme.colors.secondary)
                        Spacer(Modifier.width(DalielySpacing.Sm))
                        Text(
                            stringResource(R.string.search_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DalielyTheme.colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.TopEnd).padding(DalielySpacing.Md),
                    verticalArrangement = Arrangement.spacedBy(DalielySpacing.Xs)
                ) {
                    FloatingMapButton(
                        icon = Icons.Outlined.Tune,
                        label = stringResource(R.string.filter_categories),
                        onClick = { showFilter = true }
                    )
                    LocationButton(onClick = {
                        if (permissions.allPermissionsGranted) viewModel.loadUserLocation(initial = false)
                        else permissions.launchMultiplePermissionRequest()
                    })
                    FloatingMapButton(
                        icon = Icons.Filled.Add,
                        label = stringResource(R.string.zoom_in),
                        onClick = { zoomMapBy(mapInstance, 1.0) }
                    )
                    FloatingMapButton(
                        icon = Icons.Filled.Remove,
                        label = stringResource(R.string.zoom_out),
                        onClick = { zoomMapBy(mapInstance, -1.0) }
                    )
                }

                if (!state.apiKeyConfigured) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(DalielySpacing.Md)
                            .widthIn(max = 320.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = DalielyTheme.colors.error.copy(alpha = 0.12f)
                    ) {
                        Text(
                            stringResource(R.string.missing_api_key),
                            style = MaterialTheme.typography.labelMedium,
                            color = DalielyTheme.colors.error,
                            modifier = Modifier.padding(DalielySpacing.Sm)
                        )
                    }
                }

                if (state.isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                        color = DalielyTheme.colors.secondary
                    )
                }
            }
        }
    }

    val selected = state.selectedPlace
    if (selected != null) {
        ModernBottomSheet(
            onDismissRequest = { viewModel.clearSelection() },
            sheetState = sheetState
        ) {
            PlaceImage(
                imageUrl = selected.imageUrl,
                category = selected.primaryCategory,
                contentDescription = selected.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(Modifier.height(DalielySpacing.Md))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryBadge(selected.primaryCategory)
                selected.distanceMeters?.let {
                    Spacer(Modifier.width(DalielySpacing.Xs))
                    DistanceBadge(it)
                }
            }
            Spacer(Modifier.height(DalielySpacing.Xs))
            Text(
                selected.name,
                style = MaterialTheme.typography.headlineSmall,
                color = DalielyTheme.colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            selected.formattedAddress?.let { address ->
                Spacer(Modifier.height(DalielySpacing.Xxs))
                Text(
                    address,
                    style = MaterialTheme.typography.bodySmall,
                    color = DalielyTheme.colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(DalielySpacing.Md))
            TravelModeChips(selected = state.routeMode, onSelect = { viewModel.setRouteMode(it) })

            state.route?.let { route ->
                Spacer(Modifier.height(DalielySpacing.Sm))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DalielyTheme.colors.secondaryContainer
                ) {
                    Text(
                        "${stringResource(R.string.total_distance)}: ${GeoUtils.formatDistance(route.distanceMeters)} (${stringResource(R.string.by_road)}) • ${stringResource(R.string.total_time)}: ${GeoUtils.formatDuration(route.durationSeconds)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DalielyTheme.colors.onSecondaryContainer,
                        modifier = Modifier.padding(DalielySpacing.Sm)
                    )
                }
            }

            state.error?.let { error ->
                Spacer(Modifier.height(DalielySpacing.Xs))
                Text(error, style = MaterialTheme.typography.bodySmall, color = DalielyTheme.colors.error)
            }

            Spacer(Modifier.height(DalielySpacing.Md))
            Row(horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Sm)) {
                PrimaryButton(
                    text = if (state.isRouting) stringResource(R.string.loading) else stringResource(R.string.get_directions),
                    onClick = { viewModel.routeToSelected() },
                    enabled = !state.isRouting,
                    modifier = Modifier.weight(1f),
                    leadingIcon = Icons.Filled.Directions
                )
                SecondaryButton(
                    text = stringResource(R.string.place_details),
                    onClick = { onOpenPlace(selected.id) },
                    modifier = Modifier.weight(1f),
                    leadingIcon = Icons.Filled.Place
                )
            }
            Spacer(Modifier.height(DalielySpacing.Sm))
        }
    }

    if (showFilter) {
        ModernBottomSheet(
            onDismissRequest = { showFilter = false },
            sheetState = filterSheetState
        ) {
            FilterBottomSheet(
                categories = categories,
                selected = state.selectedCategory,
                onSelect = { viewModel.selectCategory(it ?: PlaceCategory.ATTRACTIONS); showFilter = false },
                onDismiss = { showFilter = false }
            )
        }
    }
}

private fun setupMap(map: MapLibreMap, context: Context) {
    if (map.style == null) {
        val styleUrl = if (GeoapifyApiConfig.hasApiKey()) {
            GeoapifyApiConfig.tileStyleUrl("osm-bright", GeoapifyApiConfig.apiKey())
        } else {
            "https://demotiles.maplibre.org/style.json"
        }
        map.setStyle(styleUrl)
    }
    map.uiSettings.isCompassEnabled = true
    map.uiSettings.isRotateGesturesEnabled = true
}

private fun renderMap(map: MapLibreMap, context: Context, state: ExploreUiState) {
    val target = state.selectedPlace?.let { MLatLng(it.lat, it.lon) }
        ?: MLatLng(state.center.lat, state.center.lon)
    val current = map.cameraPosition.target
    if (current == null || distanceApprox(current.latitude, current.longitude, target.latitude, target.longitude) > 0.0001) {
        val zoom = if (state.selectedPlace != null) 14.0 else 12.0
        map.cameraPosition = CameraPosition.Builder().target(target).zoom(zoom).build()
    }

    map.clear()

    state.userLocation?.let { me ->
        map.addMarker(
            MarkerOptions()
                .position(MLatLng(me.lat, me.lon))
                .title(context.getString(R.string.my_location))
        )
    }

    state.places.forEach { place ->
        map.addMarker(
            MarkerOptions()
                .position(MLatLng(place.lat, place.lon))
                .title(place.name)
                .snippet(place.id)
        )
    }

    state.selectedPlace?.let { selected ->
        if (state.places.none { it.id == selected.id }) {
            map.addMarker(MarkerOptions().position(MLatLng(selected.lat, selected.lon)).title(selected.name).snippet(selected.id))
        }
    }

    val route = state.route
    if (route != null && route.points.isNotEmpty()) {
        map.addPolyline(
            PolylineOptions()
                .addAll(route.points.map { MLatLng(it.lat, it.lon) })
                .color(Color.parseColor("#168C8C"))
                .width(5f)
        )
    }
}

private fun distanceApprox(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val dLat = lat1 - lat2
    val dLon = lon1 - lon2
    return kotlin.math.sqrt(dLat * dLat + dLon * dLon)
}

/** Changes zoom on the already-loaded MapLibre map; keeps the current camera target. */
private fun zoomMapBy(map: MapLibreMap?, delta: Double) {
    val camera = map?.cameraPosition ?: return
    map.cameraPosition = CameraPosition.Builder(camera)
        .zoom((camera.zoom + delta).coerceIn(2.0, 20.0))
        .build()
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
