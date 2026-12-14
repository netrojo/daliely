package com.daliely.touristguide.presentation.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.presentation.components.*
import com.daliely.touristguide.presentation.theme.DalielySpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onOpenPlace: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            DalielyTopBar(
                title = stringResource(R.string.favorites_title),
                subtitle = if (favorites.isEmpty()) null else "${favorites.size} ${stringResource(R.string.trip_places)}",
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
        if (favorites.isEmpty()) {
            EmptyState(
                message = stringResource(R.string.favorites_empty),
                icon = Icons.Filled.Favorite,
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = DalielySpacing.Md,
                    vertical = DalielySpacing.Sm
                ),
                verticalArrangement = Arrangement.spacedBy(DalielySpacing.Sm)
            ) {
                items(favorites, key = { it.id }) { place ->
                    PlaceListItem(
                        place = place,
                        onClick = {
                            viewModel.onOpen(place)
                            onOpenPlace(place.id)
                        },
                        favorite = true,
                        onFavoriteToggle = { viewModel.remove(place.id) }
                    )
                }
            }
        }
    }
}
