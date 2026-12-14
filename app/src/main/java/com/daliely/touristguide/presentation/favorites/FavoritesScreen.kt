package com.daliely.touristguide.presentation.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.presentation.components.EmptyBlock
import com.daliely.touristguide.presentation.components.PlaceCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onOpenPlace: (String) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.favorites_title)) }) }) { padding ->
        if (favorites.isEmpty()) {
            Box(Modifier.padding(padding)) {
                EmptyBlock(
                    message = stringResource(R.string.favorites_empty),
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(favorites, key = { it.id }) { place ->
                    PlaceCard(
                        place = place,
                        onClick = { viewModel.onOpen(place); onOpenPlace(place.id) },
                        isFavorite = true,
                        onFavoriteToggle = { viewModel.remove(place.id) }
                    )
                }
            }
        }
    }
}
