package com.daliely.touristguide.presentation.home

import android.Manifest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.domain.model.PlaceCategory
import com.daliely.touristguide.presentation.components.*
import com.daliely.touristguide.presentation.theme.DalielyMetrics
import com.daliely.touristguide.presentation.theme.DalielySpacing
import com.daliely.touristguide.presentation.theme.DalielyTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    onOpenSearch: () -> Unit,
    onOpenExplore: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCategories: (String?, Double?, Double?) -> Unit,
    onOpenPlace: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val locationPermissions = rememberMultiplePermissionsState(
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    )
    val featuredCategories = listOf(
        PlaceCategory.ATTRACTIONS, PlaceCategory.HISTORIC, PlaceCategory.MUSEUMS,
        PlaceCategory.RESTAURANTS, PlaceCategory.CAFES, PlaceCategory.HOTELS,
        PlaceCategory.PARKS, PlaceCategory.SHOPPING
    )

    LaunchedEffect(locationPermissions.allPermissionsGranted) {
        viewModel.onPermissionResult(locationPermissions.allPermissionsGranted)
        if (locationPermissions.allPermissionsGranted && state.location == null) {
            viewModel.loadCurrentLocation()
        }
    }

    Scaffold(
        topBar = {
            DalielyTopBar(
                title = stringResource(R.string.app_name),
                subtitle = stringResource(R.string.tagline),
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
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(
                start = DalielySpacing.Md,
                end = DalielySpacing.Md,
                top = DalielySpacing.Sm,
                bottom = DalielySpacing.Xxl
            ),
            verticalArrangement = Arrangement.spacedBy(DalielySpacing.Lg)
        ) {
            item {
                HomeHeroCard(
                    locationLabel = state.locationLabel ?: stringResource(R.string.home_location_unknown),
                    onSearch = onOpenSearch,
                    onLocate = {
                        if (locationPermissions.allPermissionsGranted) viewModel.loadCurrentLocation()
                        else locationPermissions.launchMultiplePermissionRequest()
                    },
                    onBrowseCategories = {
                        onOpenCategories(state.selectedCategory.name, state.location?.lat, state.location?.lon)
                    }
                )
            }

            item {
                AnimatedVisibility(
                    visible = !state.apiKeyConfigured,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    ApiKeyWarning()
                }
            }

            item {
                AnimatedVisibility(
                    visible = state.permissionDenied && !locationPermissions.allPermissionsGranted,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DalielyTheme.colors.accentContainer.copy(alpha = 0.5f)
                    ) {
                        Text(
                            stringResource(R.string.location_permission_rationale),
                            style = MaterialTheme.typography.bodySmall,
                            color = DalielyTheme.colors.onAccentContainer,
                            modifier = Modifier.padding(DalielySpacing.Md)
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.home_categories),
                    actionLabel = stringResource(R.string.home_see_all),
                    onAction = { onOpenCategories(null, state.location?.lat, state.location?.lon) }
                )
                Spacer(Modifier.height(DalielySpacing.Xs))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Xs)
                ) {
                    featuredCategories.forEach { category ->
                        CategoryChip(
                            label = categoryLabel(category),
                            icon = categoryIcon(category),
                            selected = state.selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) }
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.home_featured),
                    actionLabel = stringResource(R.string.home_see_all),
                    onAction = {
                        onOpenCategories(state.selectedCategory.name, state.location?.lat, state.location?.lon)
                    }
                )
            }

            item {
                when {
                    state.isLoadingNearby -> LoadingState()
                    state.error != null && state.nearby.isEmpty() -> ErrorState(
                        message = state.error!!,
                        onRetry = { viewModel.loadNearby() }
                    )
                    state.location == null || state.nearby.isEmpty() -> EmptyState(
                        message = stringResource(R.string.home_use_my_location),
                        icon = Icons.Filled.Explore,
                        actionLabel = stringResource(R.string.home_use_my_location),
                        onAction = {
                            if (locationPermissions.allPermissionsGranted) viewModel.loadCurrentLocation()
                            else locationPermissions.launchMultiplePermissionRequest()
                        }
                    )
                    else -> LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Md),
                        contentPadding = PaddingValues(horizontal = DalielySpacing.Xxs)
                    ) {
                        items(state.nearby.take(6), key = { "featured-${it.id}" }) { place ->
                            DestinationCard(
                                place = place,
                                onClick = {
                                    viewModel.onPlaceOpened(place)
                                    onOpenPlace(place.id)
                                }
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.home_popular),
                    actionLabel = stringResource(R.string.home_see_all),
                    onAction = {
                        onOpenCategories(state.selectedCategory.name, state.location?.lat, state.location?.lon)
                    }
                )
            }

            if (state.isLoadingNearby) {
                item { LoadingState() }
            } else if (state.error != null && state.nearby.isEmpty()) {
                item { ErrorState(message = state.error!!, onRetry = { viewModel.loadNearby() }) }
            } else if (state.nearby.isEmpty()) {
                item { EmptyState(message = stringResource(R.string.no_results)) }
            } else {
                items(state.nearby.take(8), key = { "nearby-${it.id}" }) { place ->
                    PlaceListItem(
                        place = place,
                        onClick = {
                            viewModel.onPlaceOpened(place)
                            onOpenPlace(place.id)
                        }
                    )
                }
            }

            if (state.recent.isNotEmpty()) {
                item { SectionHeader(title = stringResource(R.string.home_recent)) }
                items(state.recent.take(4), key = { "recent-${it.id}" }) { place ->
                    PlaceListItem(
                        place = place,
                        onClick = {
                            viewModel.onPlaceOpened(place)
                            onOpenPlace(place.id)
                        }
                    )
                }
            }

            item {
                Card(
                    onClick = onOpenPlanner,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(DalielyMetrics.CardRadius),
                    colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.primaryContainer),
                    border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(DalielySpacing.Lg),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(14.dp), color = DalielyTheme.colors.surface, modifier = Modifier.size(44.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Route, contentDescription = null, tint = DalielyTheme.colors.primary)
                            }
                        }
                        Spacer(Modifier.width(DalielySpacing.Md))
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.home_trip_plan),
                                style = MaterialTheme.typography.titleMedium,
                                color = DalielyTheme.colors.textPrimary
                            )
                            Text(
                                stringResource(R.string.home_view_trip),
                                style = MaterialTheme.typography.bodySmall,
                                color = DalielyTheme.colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            Icons.Filled.Explore,
                            contentDescription = null,
                            tint = DalielyTheme.colors.primary
                        )
                    }
                }
            }

            item {
                PrimaryButton(
                    text = stringResource(R.string.explore_title),
                    onClick = onOpenExplore,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Filled.Explore
                )
            }
        }
    }
}

@Composable
private fun HomeHeroCard(
    locationLabel: String,
    onSearch: () -> Unit,
    onLocate: () -> Unit,
    onBrowseCategories: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.primary)
    ) {
        Column(Modifier.padding(DalielySpacing.Xl)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(12.dp), color = DalielyTheme.colors.accent, modifier = Modifier.size(34.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Explore,
                            contentDescription = null,
                            tint = DalielyTheme.colors.onAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(DalielySpacing.Sm))
                Text(
                    stringResource(R.string.tagline),
                    style = MaterialTheme.typography.labelMedium,
                    color = DalielyTheme.colors.onPrimary.copy(alpha = 0.82f)
                )
            }
            Spacer(Modifier.height(DalielySpacing.Md))
            Text(
                stringResource(R.string.home_greeting),
                style = MaterialTheme.typography.headlineMedium,
                color = DalielyTheme.colors.onPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(DalielySpacing.Xs))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.MyLocation,
                    contentDescription = null,
                    tint = DalielyTheme.colors.accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(DalielySpacing.Xxs))
                Text(
                    locationLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = DalielyTheme.colors.onPrimary.copy(alpha = 0.86f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(DalielySpacing.Lg))
            DalielySearchBar(
                value = "",
                onValueChange = {},
                placeholder = stringResource(R.string.search_hint),
                readOnly = true,
                onClick = onSearch
            )
            Spacer(Modifier.height(DalielySpacing.Md))
            Row(horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Sm)) {
                Button(
                    onClick = onLocate,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DalielyTheme.colors.onPrimary,
                        contentColor = DalielyTheme.colors.primary
                    )
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(DalielySpacing.Xs))
                    Text(stringResource(R.string.home_use_my_location), style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onBrowseCategories,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DalielyTheme.colors.onPrimary)
                ) {
                    Text(stringResource(R.string.home_categories), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
