package com.daliely.touristguide.presentation.placedetails

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.daliely.touristguide.R
import com.daliely.touristguide.presentation.components.ErrorBlock
import com.daliely.touristguide.presentation.components.LoadingBlock
import com.daliely.touristguide.presentation.components.categoryLabel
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

    val addedMsg = stringResource(R.string.trip_saved)
    LaunchedEffect(state.message) {
        if (state.message == "added_to_trip") {
            snackbarHostState.showSnackbar(addedMsg)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.place?.name ?: stringResource(R.string.place_details), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back)) } },
                actions = {
                    if (state.place != null) {
                        IconButton(onClick = { viewModel.toggleFavorite() }) {
                            Icon(
                                if (state.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = stringResource(if (state.isFavorite) R.string.remove_from_favorites else R.string.add_to_favorites),
                                tint = if (state.isFavorite) MaterialTheme.colorScheme.secondary else LocalContentColor.current
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when {
            state.isLoading -> Box(Modifier.padding(padding)) { LoadingBlock() }
            state.error != null -> Box(Modifier.padding(padding)) { ErrorBlock(state.error!!) }
            state.place != null -> {
                val place = state.place!!
                Column(
                    modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())
                ) {
                    if (!place.imageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = place.imageUrl,
                            contentDescription = place.name,
                            modifier = Modifier.fillMaxWidth().height(220.dp),
                            contentScale = ContentScale.Crop
                        )
                        if (!place.imageSource.isNullOrBlank()) {
                            Text(
                                stringResource(R.string.image_source),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        Surface(modifier = Modifier.fillMaxWidth().height(160.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Box(contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Spacer(Modifier.height(8.dp))
                                    Text(stringResource(R.string.no_image), color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                        }
                    }

                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(place.name, style = MaterialTheme.typography.headlineMedium)
                        AssistChip(onClick = {}, label = { Text(categoryLabel(place.primaryCategory)) }, enabled = false)

                        InfoRow(Icons.Default.LocationOn, stringResource(R.string.address), place.formattedAddress ?: stringResource(R.string.no_results))
                        InfoRow(Icons.Default.Map, stringResource(R.string.coordinates), "${place.lat}, ${place.lon}")
                        state.distanceFromUserMeters?.let {
                            InfoRow(Icons.Default.Straighten, stringResource(R.string.distance), "${GeoUtils.formatDistance(it)} (${stringResource(R.string.straight_line)})")
                        }
                        InfoRow(Icons.Default.Phone, stringResource(R.string.phone), place.phone ?: stringResource(R.string.no_phone))
                        InfoRow(Icons.Default.Language, stringResource(R.string.website), place.website ?: stringResource(R.string.no_website))
                        InfoRow(Icons.Default.Schedule, stringResource(R.string.opening_hours), place.openingHours ?: stringResource(R.string.no_hours))
                        InfoRow(Icons.Default.Info, stringResource(R.string.description), place.description ?: stringResource(R.string.no_description))

                        Spacer(Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = { onShowOnMap(place.lat, place.lon, place.name) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Map, contentDescription = null); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.show_on_map))
                            }
                            OutlinedButton(onClick = { showTripDialog = true }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Add, contentDescription = null); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.add_to_trip))
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                // External navigation (no Google Maps SDK). Use geo: URI.
                                val uri = Uri.parse("geo:${place.lat},${place.lon}?q=${Uri.encode("${place.lat},${place.lon}(${place.name})")}")
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                context.startActivity(Intent.createChooser(intent, context.getString(R.string.open_in_maps)))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Directions, contentDescription = null); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.open_in_maps))
                        }

                        if (!place.website.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(place.website))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.website))
                            }
                        }
                    }
                }

                if (showTripDialog) {
                    AlertDialog(
                        onDismissRequest = { showTripDialog = false },
                        title = { Text(stringResource(R.string.add_to_trip)) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (state.trips.isEmpty()) {
                                    Text(stringResource(R.string.planner_empty))
                                } else {
                                    Text(stringResource(R.string.select_trip))
                                    state.trips.forEach { trip ->
                                        OutlinedButton(onClick = { viewModel.addToTrip(trip.id); showTripDialog = false }, modifier = Modifier.fillMaxWidth()) {
                                            Text(trip.name)
                                        }
                                    }
                                    HorizontalDivider()
                                }
                                Text(stringResource(R.string.new_trip))
                                OutlinedTextField(value = newTripName, onValueChange = { newTripName = it }, label = { Text(stringResource(R.string.trip_name)) }, singleLine = true)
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
        }
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 2.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
