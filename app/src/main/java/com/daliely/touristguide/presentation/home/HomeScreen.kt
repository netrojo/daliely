package com.daliely.touristguide.presentation.home

import android.Manifest
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.domain.model.Place
import com.daliely.touristguide.domain.model.PlaceCategory
import com.daliely.touristguide.presentation.components.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    onOpenSearch: () -> Unit,
    onOpenExplore: () -> Unit,
    onOpenCategories: (String?, Double?, Double?) -> Unit,
    onOpenPlace: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val locationPermissions = rememberMultiplePermissionsState(
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    )

    LaunchedEffect(locationPermissions.allPermissionsGranted) {
        viewModel.onPermissionResult(locationPermissions.allPermissionsGranted)
        if (locationPermissions.allPermissionsGranted && state.location == null) {
            viewModel.loadCurrentLocation()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onOpenSearch) { Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search_title)) }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(stringResource(R.string.home_welcome), style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(4.dp))
                    val locLabel = state.locationLabel
                    if (locLabel != null) {
                        Text(locLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            if (locationPermissions.allPermissionsGranted) viewModel.loadCurrentLocation()
                            else locationPermissions.launchMultiplePermissionRequest()
                        }) {
                            Icon(Icons.Default.MyLocation, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.home_use_my_location))
                        }
                        OutlinedButton(onClick = onOpenSearch) { Text(stringResource(R.string.home_manual_location)) }
                    }
                    if (state.permissionDenied && !locationPermissions.allPermissionsGranted) {
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.location_permission_rationale), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (!state.apiKeyConfigured) {
                        Spacer(Modifier.height(12.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                            Column(Modifier.padding(12.dp)) {
                                Text(stringResource(R.string.missing_api_key), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                                Text(stringResource(R.string.missing_api_key_message), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }
                }
            }

            item {
                SectionTitle(stringResource(R.string.home_categories))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val cats = listOf(
                        PlaceCategory.ATTRACTIONS, PlaceCategory.HISTORIC, PlaceCategory.MUSEUMS,
                        PlaceCategory.RESTAURANTS, PlaceCategory.CAFES, PlaceCategory.HOTELS,
                        PlaceCategory.PARKS, PlaceCategory.SHOPPING
                    )
                    cats.forEach { cat ->
                        FilterChip(
                            selected = state.selectedCategory == cat,
                            onClick = { viewModel.selectCategory(cat) },
                            label = { Text(categoryLabel(cat)) }
                        )
                    }
                }
            }

            item {
                SectionTitle(stringResource(R.string.home_nearby), trailing = {
                    TextButton(onClick = { onOpenCategories(state.selectedCategory.name, state.location?.lat, state.location?.lon) }) {
                        Text(stringResource(R.string.home_see_all))
                    }
                })
            }

            when {
                state.isLoadingNearby -> item { LoadingBlock() }
                state.error != null && state.nearby.isEmpty() -> item { ErrorBlock(state.error!!, onRetry = { viewModel.loadNearby() }) }
                state.location == null -> item { EmptyBlock(stringResource(R.string.home_use_my_location)) }
                state.nearby.isEmpty() -> item { EmptyBlock(stringResource(R.string.no_results)) }
                else -> items(state.nearby.take(10), key = { it.id }) { place ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        PlaceCard(place = place, onClick = { viewModel.onPlaceOpened(place); onOpenPlace(place.id) })
                    }
                }
            }

            if (state.recent.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.home_recent)) }
                items(state.recent.take(5), key = { "recent-${it.id}" }) { place ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        PlaceCard(place = place, onClick = { viewModel.onPlaceOpened(place); onOpenPlace(place.id) })
                    }
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Box(Modifier.padding(horizontal = 16.dp)) {
                    OutlinedButton(onClick = onOpenExplore, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.explore_title))
                    }
                }
            }
        }
    }
}
