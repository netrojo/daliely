package com.daliely.touristguide.presentation.categories

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    initialCategory: String?,
    lat: Double?,
    lon: Double?,
    onBack: () -> Unit,
    onOpenPlace: (String) -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val categories = listOf(
        PlaceCategory.ATTRACTIONS, PlaceCategory.HISTORIC, PlaceCategory.MUSEUMS,
        PlaceCategory.PARKS, PlaceCategory.RESTAURANTS, PlaceCategory.CAFES,
        PlaceCategory.HOTELS, PlaceCategory.HOSPITALS, PlaceCategory.PHARMACIES,
        PlaceCategory.TRANSPORT, PlaceCategory.SHOPPING, PlaceCategory.ENTERTAINMENT,
        PlaceCategory.PUBLIC_FACILITIES
    )

    Scaffold(
        topBar = {
            DalielyTopBar(
                title = stringResource(R.string.categories_title),
                subtitle = categoryLabel(state.selectedCategory),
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
            if (!state.apiKeyConfigured) {
                item { ApiKeyWarning() }
            }

            item {
                SectionHeader(title = stringResource(R.string.home_categories))
                Spacer(Modifier.height(DalielySpacing.Xs))
                categories.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Xs)
                    ) {
                        row.forEach { category ->
                            CategoryTile(
                                label = categoryLabel(category),
                                icon = categoryIcon(category),
                                selected = state.selectedCategory == category,
                                onClick = { viewModel.selectCategory(category) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(DalielySpacing.Xs))
                }
            }

            item { SectionHeader(title = stringResource(R.string.search_results)) }

            when {
                state.needsLocation -> item {
                    EmptyState(
                        message = stringResource(R.string.home_use_my_location),
                        icon = Icons.Filled.Place
                    )
                }
                state.isLoading -> item { LoadingState() }
                state.error != null -> item {
                    ErrorState(message = state.error!!, onRetry = { viewModel.load() })
                }
                state.places.isEmpty() -> item {
                    EmptyState(message = stringResource(R.string.no_results))
                }
                else -> items(state.places, key = { it.id }) { place ->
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
