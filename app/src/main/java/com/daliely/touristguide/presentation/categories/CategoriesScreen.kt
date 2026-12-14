package com.daliely.touristguide.presentation.categories

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
            TopAppBar(
                title = { Text(stringResource(R.string.categories_title)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back)) } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { viewModel.selectCategory(cat) },
                        label = { Text(categoryLabel(cat)) }
                    )
                }
            }

            when {
                !state.apiKeyConfigured -> ErrorBlock(stringResource(R.string.missing_api_key_message))
                state.needsLocation -> EmptyBlock(stringResource(R.string.home_use_my_location))
                state.isLoading -> LoadingBlock()
                state.error != null -> ErrorBlock(state.error!!, onRetry = { viewModel.load() })
                state.places.isEmpty() -> EmptyBlock(stringResource(R.string.no_results))
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.places, key = { it.id }) { place ->
                        PlaceCard(place = place, onClick = {
                            viewModel.onPlaceOpened(place)
                            onOpenPlace(place.id)
                        })
                    }
                }
            }
        }
    }
}
