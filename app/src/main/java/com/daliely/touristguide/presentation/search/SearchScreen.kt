package com.daliely.touristguide.presentation.search

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.domain.model.PlaceCategory
import com.daliely.touristguide.presentation.components.*
import com.daliely.touristguide.presentation.theme.DalielySpacing
import com.daliely.touristguide.presentation.theme.DalielyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onOpenPlace: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val filterCategories = listOf(
        PlaceCategory.ATTRACTIONS, PlaceCategory.HISTORIC, PlaceCategory.MUSEUMS,
        PlaceCategory.PARKS, PlaceCategory.RESTAURANTS, PlaceCategory.CAFES,
        PlaceCategory.HOTELS, PlaceCategory.HOSPITALS, PlaceCategory.PHARMACIES,
        PlaceCategory.TRANSPORT, PlaceCategory.SHOPPING, PlaceCategory.ENTERTAINMENT,
        PlaceCategory.PUBLIC_FACILITIES
    )
    var selectedCategory by remember { mutableStateOf<PlaceCategory?>(null) }
    var showFilter by remember { mutableStateOf(false) }
    val filterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val recentQueries = remember { mutableStateListOf<String>() }
    val visibleResults = remember(state.results, selectedCategory) {
        if (selectedCategory == null) state.results else state.results.filter { it.primaryCategory == selectedCategory }
    }

    fun submitSearch() {
        val query = state.query.trim()
        if (query.length >= 2) {
            recentQueries.remove(query)
            recentQueries.add(0, query)
            if (recentQueries.size > 6) recentQueries.removeAt(recentQueries.lastIndex)
        }
        viewModel.search()
    }

    Scaffold(
        topBar = {
            DalielyTopBar(
                title = stringResource(R.string.search_title),
                onBack = onBack,
                actions = {
                    DalielyIconButton(
                        icon = Icons.Outlined.Tune,
                        label = stringResource(R.string.filter_categories),
                        onClick = { showFilter = true },
                        tint = DalielyTheme.colors.secondary
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(DalielySpacing.Md)
        ) {
            DalielySearchBar(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = stringResource(R.string.search_hint),
                onSearch = { submitSearch() },
                modifier = Modifier.padding(horizontal = DalielySpacing.Md)
            )

            if (!state.apiKeyConfigured) {
                ApiKeyWarning(modifier = Modifier.padding(horizontal = DalielySpacing.Md))
            }

            when {
                state.isLoading -> LoadingState()

                state.error != null -> ErrorState(
                    message = state.error!!,
                    onRetry = { submitSearch() }
                )

                !state.hasSearched -> {
                    if (recentQueries.isNotEmpty()) {
                        SectionHeader(
                            title = stringResource(R.string.search_recent),
                            actionLabel = stringResource(R.string.search_clear_recent),
                            onAction = { recentQueries.clear() }
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = DalielySpacing.Md),
                            horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Xs)
                        ) {
                            recentQueries.forEach { query ->
                                CategoryChip(
                                    label = query,
                                    icon = Icons.Outlined.Tune,
                                    selected = false,
                                    onClick = { viewModel.onQueryChange(query); submitSearch() }
                                )
                            }
                        }
                    }
                    EmptyState(
                        message = stringResource(R.string.search_empty),
                        modifier = Modifier.padding(top = DalielySpacing.Xl)
                    )
                }

                visibleResults.isEmpty() -> EmptyState(
                    message = stringResource(R.string.no_results),
                    actionLabel = if (selectedCategory != null) stringResource(R.string.clear_filter) else null,
                    onAction = if (selectedCategory != null) ({ selectedCategory = null }) else null
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = DalielySpacing.Md,
                        vertical = DalielySpacing.Sm
                    ),
                    verticalArrangement = Arrangement.spacedBy(DalielySpacing.Sm)
                ) {
                    item {
                        SectionHeader(
                            title = stringResource(R.string.search_results),
                            actionLabel = if (selectedCategory != null) categoryLabel(selectedCategory!!) else null,
                            onAction = if (selectedCategory != null) ({ selectedCategory = null }) else null
                        )
                    }
                    items(visibleResults, key = { it.id }) { place ->
                        PlaceListItem(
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
    }

    if (showFilter) {
        ModernBottomSheet(
            onDismissRequest = { showFilter = false },
            sheetState = filterSheetState
        ) {
            FilterBottomSheet(
                categories = filterCategories,
                selected = selectedCategory,
                onSelect = { selectedCategory = it; showFilter = false },
                onDismiss = { showFilter = false }
            )
        }
    }
}
