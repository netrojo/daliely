package com.daliely.touristguide.presentation.routedetails

import android.content.Context
import android.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import com.daliely.touristguide.domain.model.TravelMode
import com.daliely.touristguide.presentation.components.*
import com.daliely.touristguide.presentation.theme.DalielyMetrics
import com.daliely.touristguide.presentation.theme.DalielySpacing
import com.daliely.touristguide.presentation.theme.DalielyTheme
import com.daliely.touristguide.util.GeoUtils
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng as MLatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailsScreen(
    tripId: Long,
    onBack: () -> Unit,
    viewModel: RouteDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val mapView = remember { MapView(context) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val stops = remember(state.trip) { state.trip?.stops?.sortedBy { it.order }.orEmpty() }
    val modeLabel = when (state.mode) {
        TravelMode.DRIVE -> stringResource(R.string.route_mode_drive)
        TravelMode.WALK -> stringResource(R.string.route_mode_walk)
        TravelMode.BICYCLE -> stringResource(R.string.route_mode_bike)
    }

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

    Scaffold(
        topBar = {
            DalielyTopBar(
                title = state.trip?.name ?: stringResource(R.string.route_title),
                subtitle = stringResource(R.string.route_summary),
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = DalielySpacing.Md,
                vertical = DalielySpacing.Sm
            ),
            verticalArrangement = Arrangement.spacedBy(DalielySpacing.Md)
        ) {
            item {
                TravelModeChips(
                    selected = state.mode,
                    onSelect = { viewModel.setMode(it) }
                )
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(DalielyMetrics.CardRadius))
                        .border(
                            DalielyMetrics.OutlineWidth,
                            DalielyTheme.colors.outline,
                            RoundedCornerShape(DalielyMetrics.CardRadius)
                        )
                ) {
                    AndroidView(
                        factory = { mapView },
                        modifier = Modifier.fillMaxSize(),
                        update = { mv ->
                            mv.getMapAsync { map -> renderRouteMap(map, context, state) }
                        }
                    )
                }
            }

            when {
                state.isLoading -> item { LoadingState() }
                state.error != null -> item {
                    ErrorState(message = state.error!!, onRetry = { viewModel.calculate() })
                }
                state.route == null -> item {
                    EmptyState(message = stringResource(R.string.route_no_route))
                }
                else -> {
                    val route = state.route!!

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(DalielyMetrics.CardRadius),
                            colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.surface),
                            border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(DalielySpacing.Lg),
                                verticalArrangement = Arrangement.spacedBy(DalielySpacing.Md)
                            ) {
                                InfoRow(
                                    icon = Icons.Filled.Straighten,
                                    label = stringResource(R.string.total_distance),
                                    value = "${GeoUtils.formatDistance(route.distanceMeters)} (${stringResource(R.string.by_road)})"
                                )
                                InfoRow(
                                    icon = Icons.Filled.Schedule,
                                    label = stringResource(R.string.total_time),
                                    value = GeoUtils.formatDuration(route.durationSeconds)
                                )
                                InfoRow(
                                    icon = Icons.Filled.Route,
                                    label = stringResource(R.string.route_mode),
                                    value = modeLabel
                                )
                                InfoRow(
                                    icon = Icons.Filled.Place,
                                    label = stringResource(R.string.stops),
                                    value = "${stops.size}"
                                )
                            }
                        }
                    }

                    item { SectionHeader(title = stringResource(R.string.trip_destinations)) }

                    itemsIndexed(stops, key = { index, stop -> "${stop.placeId}-$index" }) { index, stop ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(DalielyMetrics.CardRadius),
                            colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.surface),
                            border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.outline)
                        ) {
                            Column(Modifier.padding(DalielySpacing.Md)) {
                                val label = when {
                                    stops.isEmpty() -> ""
                                    index == 0 -> stringResource(R.string.route_start)
                                    index == stops.lastIndex -> stringResource(R.string.route_end)
                                    else -> "${index + 1}"
                                }
                                Text(
                                    "${if (label.isNotBlank()) "$label • " else ""}${stop.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DalielyTheme.colors.textPrimary
                                )
                                stop.address?.let { address ->
                                    Text(
                                        address,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DalielyTheme.colors.textSecondary
                                    )
                                }
                                val leg = route.legs.getOrNull(index)
                                if (leg != null && index < stops.lastIndex) {
                                    Spacer(Modifier.height(DalielySpacing.Xs))
                                    Text(
                                        "${GeoUtils.formatDistance(leg.distanceMeters)} • ${GeoUtils.formatDuration(leg.durationSeconds)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DalielyTheme.colors.secondary
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            stringResource(R.string.map_attribution),
                            style = MaterialTheme.typography.labelSmall,
                            color = DalielyTheme.colors.textSecondary,
                            modifier = Modifier.padding(vertical = DalielySpacing.Xs)
                        )
                    }
                }
            }
        }
    }
}

private fun renderRouteMap(map: MapLibreMap, context: Context, state: RouteDetailsUiState) {
    if (map.style == null) {
        val styleUrl = if (GeoapifyApiConfig.hasApiKey()) {
            GeoapifyApiConfig.tileStyleUrl("osm-bright", GeoapifyApiConfig.apiKey())
        } else {
            "https://demotiles.maplibre.org/style.json"
        }
        map.setStyle(styleUrl)
    }
    map.clear()
    val stops = state.trip?.stops?.sortedBy { it.order }.orEmpty()
    stops.forEachIndexed { index, stop ->
        map.addMarker(
            MarkerOptions()
                .position(MLatLng(stop.lat, stop.lon))
                .title("${index + 1}. ${stop.name}")
        )
    }
    val route = state.route
    if (route != null && route.points.isNotEmpty()) {
        map.addPolyline(
            PolylineOptions()
                .addAll(route.points.map { MLatLng(it.lat, it.lon) })
                .color(Color.parseColor("#168C8C"))
                .width(5f)
        )
        val first = route.points.first()
        map.cameraPosition = CameraPosition.Builder().target(MLatLng(first.lat, first.lon)).zoom(11.0).build()
    } else if (stops.isNotEmpty()) {
        val first = stops.first()
        map.cameraPosition = CameraPosition.Builder().target(MLatLng(first.lat, first.lon)).zoom(11.0).build()
    }
}
