package com.daliely.touristguide.presentation.placedetails

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.presentation.components.*
import com.daliely.touristguide.presentation.theme.DalielyMetrics
import com.daliely.touristguide.presentation.theme.DalielySpacing
import com.daliely.touristguide.presentation.theme.DalielyTheme
import com.daliely.touristguide.util.GeoUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceDetailsScreen(
    placeId: String,
    onBack: () -> Unit,
    onShowOnMap: (Double, Double, String) -> Unit,
    onOpenRoute: (Long) -> Unit,
    viewModel: PlaceDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showTripDialog by remember { mutableStateOf(false) }
    var newTripName by remember { mutableStateOf("") }
    val place = state.place

    val addedMsg = stringResource(R.string.trip_saved)
    LaunchedEffect(state.message) {
        if (state.message == "added_to_trip") {
            snackbarHostState.showSnackbar(addedMsg)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        bottomBar = {
            if (place != null) {
                Surface(
                    color = DalielyTheme.colors.surface,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(
                                horizontal = DalielySpacing.Md,
                                vertical = DalielySpacing.Sm
                            ),
                        horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Sm)
                    ) {
                        PrimaryButton(
                            text = stringResource(R.string.get_directions),
                            onClick = {
                                val uri = Uri.parse("geo:${place.lat},${place.lon}?q=${Uri.encode("${place.lat},${place.lon}(${place.name})")}")
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                context.startActivity(Intent.createChooser(intent, context.getString(R.string.open_in_maps)))
                            },
                            modifier = Modifier.weight(1f),
                            leadingIcon = Icons.Filled.Directions
                        )
                        SecondaryButton(
                            text = stringResource(R.string.add_to_trip),
                            onClick = { showTripDialog = true },
                            modifier = Modifier.weight(1f),
                            leadingIcon = Icons.Filled.Add
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                state.isLoading -> LoadingState(modifier = Modifier.padding(DalielySpacing.Xl))
                state.error != null -> ErrorState(
                    message = state.error!!,
                    modifier = Modifier.padding(DalielySpacing.Xl)
                )
                place != null -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = DalielySpacing.Xxl),
                    verticalArrangement = Arrangement.spacedBy(DalielySpacing.Md)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp)
                        ) {
                            PlaceImage(
                                imageUrl = place.imageUrl,
                                category = place.primaryCategory,
                                contentDescription = place.name,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                                    .background(DalielyTheme.colors.primary.copy(alpha = 0.10f))
                            )
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = DalielySpacing.Md),
                            verticalArrangement = Arrangement.spacedBy(DalielySpacing.Sm)
                        ) {
                            CategoryBadge(place.primaryCategory)
                            Text(
                                place.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = DalielyTheme.colors.textPrimary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Sm)) {
                                place.city?.let { city ->
                                    Text(
                                        city,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DalielyTheme.colors.textSecondary
                                    )
                                }
                                DistanceBadge(state.distanceFromUserMeters)
                            }
                            if (!place.imageSource.isNullOrBlank()) {
                                Text(
                                    stringResource(R.string.image_source),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DalielyTheme.colors.textSecondary
                                )
                            }
                        }
                    }

                    item {
                        SectionHeader(title = stringResource(R.string.place_overview))
                        Card(
                            modifier = Modifier.padding(horizontal = DalielySpacing.Md),
                            shape = RoundedCornerShape(DalielyMetrics.CardRadius),
                            colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.surface),
                            border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(DalielySpacing.Lg),
                                verticalArrangement = Arrangement.spacedBy(DalielySpacing.Md)
                            ) {
                                InfoRow(
                                    icon = Icons.Filled.LocationOn,
                                    label = stringResource(R.string.address),
                                    value = place.formattedAddress ?: stringResource(R.string.no_results)
                                )
                                state.distanceFromUserMeters?.let { distance ->
                                    InfoRow(
                                        icon = Icons.Filled.Straighten,
                                        label = stringResource(R.string.distance),
                                        value = "${GeoUtils.formatDistance(distance)} (${stringResource(R.string.straight_line)})"
                                    )
                                }
                                InfoRow(
                                    icon = Icons.Filled.Phone,
                                    label = stringResource(R.string.phone),
                                    value = place.phone ?: stringResource(R.string.no_phone)
                                )
                                InfoRow(
                                    icon = Icons.Filled.Language,
                                    label = stringResource(R.string.website),
                                    value = place.website ?: stringResource(R.string.no_website)
                                )
                                InfoRow(
                                    icon = Icons.Filled.Schedule,
                                    label = stringResource(R.string.opening_hours),
                                    value = place.openingHours ?: stringResource(R.string.no_hours)
                                )
                                InfoRow(
                                    icon = Icons.Filled.Info,
                                    label = stringResource(R.string.description),
                                    value = place.description ?: stringResource(R.string.no_description)
                                )
                            }
                        }
                    }

                    item {
                        SectionHeader(title = stringResource(R.string.place_location))
                        Card(
                            modifier = Modifier.padding(horizontal = DalielySpacing.Md),
                            shape = RoundedCornerShape(DalielyMetrics.CardRadius),
                            colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.surface),
                            border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.outline)
                        ) {
                            Column(Modifier.padding(DalielySpacing.Lg)) {
                                InfoRow(
                                    icon = Icons.Filled.Map,
                                    label = stringResource(R.string.coordinates),
                                    value = "${place.lat}, ${place.lon}"
                                )
                                Spacer(Modifier.height(DalielySpacing.Md))
                                TextAction(
                                    text = stringResource(R.string.show_on_map),
                                    onClick = { onShowOnMap(place.lat, place.lon, place.name) }
                                )
                            }
                        }
                    }

                    if (!place.website.isNullOrBlank()) {
                        item {
                            SecondaryButton(
                                text = stringResource(R.string.website),
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(place.website))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = DalielySpacing.Md),
                                leadingIcon = Icons.Filled.OpenInNew
                            )
                        }
                    }
                }
            }

            DalielyTopBar(
                title = "",
                transparent = true,
                onBack = onBack,
                actions = {
                    if (place != null) {
                        FavoriteButton(
                            favorite = state.isFavorite,
                            onClick = { viewModel.toggleFavorite() }
                        )
                    }
                },
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }

    if (showTripDialog) {
        AlertDialog(
            onDismissRequest = { showTripDialog = false },
            title = { Text(stringResource(R.string.add_to_trip)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(DalielySpacing.Sm)) {
                    if (state.trips.isEmpty()) {
                        Text(stringResource(R.string.planner_empty))
                    } else {
                        Text(stringResource(R.string.select_trip))
                        state.trips.forEach { trip ->
                            OutlinedButton(
                                onClick = { viewModel.addToTrip(trip.id); showTripDialog = false },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(trip.name)
                            }
                        }
                        HorizontalDivider()
                    }
                    Text(stringResource(R.string.new_trip))
                    OutlinedTextField(
                        value = newTripName,
                        onValueChange = { newTripName = it },
                        label = { Text(stringResource(R.string.trip_name)) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTripName.isNotBlank()) {
                        viewModel.createTripAndAdd(newTripName.trim())
                        newTripName = ""
                        showTripDialog = false
                    }
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { showTripDialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}
