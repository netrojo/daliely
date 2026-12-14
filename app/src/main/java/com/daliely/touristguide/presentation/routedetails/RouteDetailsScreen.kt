package com.daliely.touristguide.presentation.routedetails

import android.content.Context
import android.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import com.daliely.touristguide.domain.model.TravelMode
import com.daliely.touristguide.presentation.components.ErrorBlock
import com.daliely.touristguide.presentation.components.LoadingBlock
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
    val lifecycle = androidx.compose.ui.platform.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, mapView) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_CREATE -> mapView.onCreate(null)
                androidx.lifecycle.Lifecycle.Event.ON_START -> mapView.onStart()
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> mapView.onResume()
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> mapView.onStop()
                androidx.lifecycle.Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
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
            TopAppBar(
                title = { Text(state.trip?.name ?: stringResource(R.string.route_title)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back)) } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.mode == TravelMode.DRIVE, onClick = { viewModel.setMode(TravelMode.DRIVE) }, label = { Text(stringResource(R.string.route_mode_drive)) })
                FilterChip(selected = state.mode == TravelMode.WALK, onClick = { viewModel.setMode(TravelMode.WALK) }, label = { Text(stringResource(R.string.route_mode_walk)) })
                FilterChip(selected = state.mode == TravelMode.BICYCLE, onClick = { viewModel.setMode(TravelMode.BICYCLE) }, label = { Text(stringResource(R.string.route_mode_bike)) })
            }

            Box(Modifier.fillMaxWidth().height(260.dp)) {
                AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize(), update = { mv ->
                    mv.getMapAsync { map -> renderRouteMap(map, context, state) }
                })
            }

            when {
                state.isLoading -> LoadingBlock()
                state.error != null -> ErrorBlock(state.error!!, onRetry = { viewModel.calculate() })
                state.route != null -> {
                    val route = state.route!!
                    Card(Modifier.padding(16.dp).fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${stringResource(R.string.total_distance)}: ${GeoUtils.formatDistance(route.distanceMeters)} (${stringResource(R.string.by_road)})", style = MaterialTheme.typography.titleMedium)
                            Text("${stringResource(R.string.total_time)}: ${GeoUtils.formatDuration(route.durationSeconds)}", style = MaterialTheme.typography.bodyMedium)
                            Text("${stringResource(R.string.stops)}: ${state.trip?.stops?.size ?: 0}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    val stops = state.trip?.stops?.sortedBy { it.order }.orEmpty()
                    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(stops) { index, stop ->
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("${index + 1}. ${stop.name}", style = MaterialTheme.typography.titleSmall)
                                    stop.address?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    val leg = route.legs.getOrNull(index)
                                    if (leg != null && index < stops.lastIndex) {
                                        Spacer(Modifier.height(4.dp))
                                        Text("→ ${GeoUtils.formatDistance(leg.distanceMeters)} • ${GeoUtils.formatDuration(leg.durationSeconds)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                        item {
                            Text(stringResource(R.string.map_attribution), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                else -> Text(stringResource(R.string.route_no_route), modifier = Modifier.padding(16.dp))
            }
        }
    }
}

private fun renderRouteMap(map: MapLibreMap, context: Context, state: RouteDetailsUiState) {
    if (map.style == null) {
        val styleUrl = if (GeoapifyApiConfig.hasApiKey()) GeoapifyApiConfig.tileStyleUrl("osm-bright", GeoapifyApiConfig.apiKey())
        else "https://demotiles.maplibre.org/style.json"
        map.setStyle(styleUrl)
    }
    map.clear()
    val stops = state.trip?.stops?.sortedBy { it.order }.orEmpty()
    stops.forEachIndexed { index, stop ->
        map.addMarker(MarkerOptions().position(MLatLng(stop.lat, stop.lon)).title("${index + 1}. ${stop.name}"))
    }
    val route = state.route
    if (route != null && route.points.isNotEmpty()) {
        map.addPolyline(PolylineOptions().addAll(route.points.map { MLatLng(it.lat, it.lon) }).color(Color.parseColor("#0F766E")).width(5f))
        val first = route.points.first()
        map.cameraPosition = CameraPosition.Builder().target(MLatLng(first.lat, first.lon)).zoom(11.0).build()
    } else if (stops.isNotEmpty()) {
        val first = stops.first()
        map.cameraPosition = CameraPosition.Builder().target(MLatLng(first.lat, first.lon)).zoom(11.0).build()
    }
}
