package com.daliely.touristguide.presentation.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.daliely.touristguide.presentation.components.*
import com.daliely.touristguide.presentation.theme.DalielyMetrics
import com.daliely.touristguide.presentation.theme.DalielySpacing
import com.daliely.touristguide.presentation.theme.DalielyTheme
import com.daliely.touristguide.util.GeoUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    onOpenRoute: (Long) -> Unit,
    onOpenPlace: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: PlannerViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var newTripName by remember { mutableStateOf("") }
    var renameTripId by remember { mutableStateOf<Long?>(null) }
    var renameName by remember { mutableStateOf("") }
    val trip = state.selectedTrip
    val stops = remember(trip) { trip?.stops?.sortedBy { it.order }.orEmpty() }
    val straightLineTotal = remember(stops) {
        stops.zipWithNext().sumOf { (from, to) ->
            GeoUtils.haversineMeters(from.lat, from.lon, to.lat, to.lon)
        }
    }

    Scaffold(
        topBar = {
            DalielyTopBar(
                title = stringResource(R.string.planner_title),
                subtitle = if (state.trips.isEmpty()) null else "${state.trips.size} ${stringResource(R.string.trip_places)}",
                actions = {
                    DalielyIconButton(
                        icon = Icons.Filled.Add,
                        label = stringResource(R.string.create_trip),
                        onClick = { showCreateDialog = true },
                        tint = DalielyTheme.colors.secondary
                    )
                    DalielyIconButton(
                        icon = Icons.Filled.Settings,
                        label = stringResource(R.string.settings_title),
                        onClick = onOpenSettings
                    )
                }
            )
        }
    ) { padding ->
        if (state.trips.isEmpty()) {
            EmptyState(
                message = stringResource(R.string.planner_empty),
                icon = Icons.Filled.Route,
                actionLabel = stringResource(R.string.create_trip),
                onAction = { showCreateDialog = true },
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = DalielySpacing.Md,
                    vertical = DalielySpacing.Sm
                ),
                verticalArrangement = Arrangement.spacedBy(DalielySpacing.Md)
            ) {
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Xs)
                    ) {
                        state.trips.forEach { item ->
                            CategoryChip(
                                label = item.name,
                                icon = Icons.Filled.Route,
                                selected = item.id == state.selectedTripId,
                                onClick = { viewModel.selectTrip(item.id) }
                            )
                        }
                    }
                }

                if (trip != null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(DalielyMetrics.CardRadius),
                            colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.primaryContainer),
                            border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.outline)
                        ) {
                            Column(Modifier.padding(DalielySpacing.Lg)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            trip.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = DalielyTheme.colors.textPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${stops.size} ${stringResource(R.string.trip_destinations)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DalielyTheme.colors.textSecondary
                                        )
                                    }
                                    DalielyIconButton(
                                        icon = Icons.Filled.Edit,
                                        label = stringResource(R.string.edit),
                                        onClick = { renameTripId = trip.id; renameName = trip.name }
                                    )
                                    DalielyIconButton(
                                        icon = Icons.Filled.Delete,
                                        label = stringResource(R.string.delete),
                                        onClick = { viewModel.deleteTrip(trip.id) },
                                        tint = DalielyTheme.colors.error
                                    )
                                }
                                Spacer(Modifier.height(DalielySpacing.Sm))
                                HorizontalDivider(color = DalielyTheme.colors.outline)
                                Spacer(Modifier.height(DalielySpacing.Sm))
                                Text(
                                    "${stringResource(R.string.total_distance)} (${stringResource(R.string.straight_line)}): ${GeoUtils.formatDistance(straightLineTotal)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DalielyTheme.colors.textSecondary
                                )
                            }
                        }
                    }
                }

                item { SectionHeader(title = stringResource(R.string.trip_overview)) }

                if (stops.isEmpty()) {
                    item {
                        EmptyState(
                            message = stringResource(R.string.trip_no_places),
                            icon = Icons.Filled.Place
                        )
                    }
                } else {
                    itemsIndexed(stops, key = { _, stop -> "${stop.placeId}-${stop.order}" }) { index, stop ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.width(40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(shape = CircleShape, color = DalielyTheme.colors.primary, modifier = Modifier.size(28.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "${index + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DalielyTheme.colors.onPrimary
                                        )
                                    }
                                }
                                if (index < stops.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(76.dp)
                                            .background(DalielyTheme.colors.outline)
                                    )
                                }
                            }
                            Card(
                                modifier = Modifier.weight(1f).padding(bottom = DalielySpacing.Sm),
                                shape = RoundedCornerShape(DalielyMetrics.CardRadius),
                                colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.surface),
                                border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(DalielySpacing.Sm),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            stop.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = DalielyTheme.colors.textPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        stop.address?.let { address ->
                                            Text(
                                                address,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DalielyTheme.colors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    DalielyIconButton(
                                        icon = Icons.Filled.ArrowUpward,
                                        label = stringResource(R.string.move_up),
                                        onClick = { viewModel.moveStop(trip!!.id, index, index - 1) },
                                        enabled = index > 0
                                    )
                                    DalielyIconButton(
                                        icon = Icons.Filled.ArrowDownward,
                                        label = stringResource(R.string.move_down),
                                        onClick = { viewModel.moveStop(trip!!.id, index, index + 1) },
                                        enabled = index < stops.lastIndex
                                    )
                                    DalielyIconButton(
                                        icon = Icons.Filled.Delete,
                                        label = stringResource(R.string.remove_stop),
                                        onClick = { viewModel.removeStop(trip!!.id, stop.placeId) },
                                        tint = DalielyTheme.colors.error
                                    )
                                }
                            }
                        }
                    }
                }

                if (trip != null && stops.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(DalielySpacing.Sm)) {
                            SecondaryButton(
                                text = stringResource(R.string.optimize_order),
                                onClick = { viewModel.optimizeTrip(trip.id) },
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = Icons.Filled.AutoFixHigh
                            )
                            PrimaryButton(
                                text = stringResource(R.string.calculate_route),
                                onClick = { onOpenRoute(trip.id) },
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = Icons.Filled.Directions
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
                OutlinedTextField(
                    value = newTripName,
                    onValueChange = { newTripName = it },
                    label = { Text(stringResource(R.string.trip_name)) },
                    placeholder = { Text(stringResource(R.string.trip_name_hint)) },
                    singleLine = true
                )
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
            text = {
                OutlinedTextField(
                    value = renameName,
                    onValueChange = { renameName = it },
                    label = { Text(stringResource(R.string.trip_name)) },
                    singleLine = true
                )
            },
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
