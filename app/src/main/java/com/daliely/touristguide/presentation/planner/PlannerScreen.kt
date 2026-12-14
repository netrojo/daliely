package com.daliely.touristguide.presentation.planner

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.daliely.touristguide.presentation.components.EmptyBlock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    onOpenRoute: (Long) -> Unit,
    onOpenPlace: (String) -> Unit,
    viewModel: PlannerViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var newTripName by remember { mutableStateOf("") }
    var renameTripId by remember { mutableStateOf<Long?>(null) }
    var renameName by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.planner_title)) },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) { Icon(Icons.Default.Add, contentDescription = stringResource(R.string.create_trip)) }
                }
            )
        },
        floatingActionButton = {
            if (state.trips.isEmpty()) {
                FloatingActionButton(onClick = { showCreateDialog = true }) { Icon(Icons.Default.Add, contentDescription = stringResource(R.string.create_trip)) }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (state.trips.isEmpty()) {
                EmptyBlock(stringResource(R.string.planner_empty), icon = { Icon(Icons.Default.Route, contentDescription = null, tint = MaterialTheme.colorScheme.primary) })
            } else {
                // Trip selector
                ScrollableTabRow(
                    selectedTabIndex = state.trips.indexOfFirst { it.id == state.selectedTripId }.coerceAtLeast(0),
                    edgePadding = 12.dp
                ) {
                    state.trips.forEach { trip ->
                        Tab(
                            selected = trip.id == state.selectedTripId,
                            onClick = { viewModel.selectTrip(trip.id) },
                            text = { Text(trip.name, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }

                val trip = state.selectedTrip
                if (trip != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = { renameTripId = trip.id; renameName = trip.name }) { Text(stringResource(R.string.edit)) }
                        OutlinedButton(onClick = { viewModel.deleteTrip(trip.id) }) { Text(stringResource(R.string.delete)) }
                        Spacer(Modifier.weight(1f))
                        Text("${trip.stops.size} ${stringResource(R.string.stops)}", style = MaterialTheme.typography.labelLarge)
                    }

                    if (trip.stops.isEmpty()) {
                        EmptyBlock(stringResource(R.string.trip_no_places))
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(trip.stops.sortedBy { it.order }, key = { _, s -> s.placeId }) { index, stop ->
                                Card(Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(stop.name, style = MaterialTheme.typography.titleMedium)
                                            stop.address?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                        }
                                        IconButton(onClick = { viewModel.moveStop(trip.id, index, index - 1) }, enabled = index > 0) {
                                            Icon(Icons.Default.ArrowUpward, contentDescription = stringResource(R.string.move_up))
                                        }
                                        IconButton(onClick = { viewModel.moveStop(trip.id, index, index + 1) }, enabled = index < trip.stops.lastIndex) {
                                            Icon(Icons.Default.ArrowDownward, contentDescription = stringResource(R.string.move_down))
                                        }
                                        IconButton(onClick = { onOpenPlace(stop.placeId) }) { Icon(Icons.Default.Info, contentDescription = stringResource(R.string.place_details)) }
                                        IconButton(onClick = { viewModel.removeStop(trip.id, stop.placeId) }) { Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.remove_stop)) }
                                    }
                                }
                            }
                        }

                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.optimizeTrip(trip.id) }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.AutoFixHigh, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.optimize_order))
                            }
                            Button(
                                onClick = { onOpenRoute(trip.id) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = trip.stops.size >= 2
                            ) {
                                Icon(Icons.Default.Directions, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.calculate_route))
                            }
                            Text(
                                "Note: optimization uses nearest-neighbor (straight-line). Route distance/time uses Geoapify routing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(stringResource(R.string.create_trip)) },
            text = {
                OutlinedTextField(value = newTripName, onValueChange = { newTripName = it }, label = { Text(stringResource(R.string.trip_name)) }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTripName.isNotBlank()) {
                        viewModel.createTrip(newTripName.trim())
                        newTripName = ""
                        showCreateDialog = false
                    }
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    if (renameTripId != null) {
        AlertDialog(
            onDismissRequest = { renameTripId = null },
            title = { Text(stringResource(R.string.edit)) },
            text = { OutlinedTextField(value = renameName, onValueChange = { renameName = it }, label = { Text(stringResource(R.string.trip_name)) }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    val id = renameTripId
                    if (id != null && renameName.isNotBlank()) {
                        viewModel.renameTrip(id, renameName.trim())
                        renameTripId = null
                    }
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { renameTripId = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}
