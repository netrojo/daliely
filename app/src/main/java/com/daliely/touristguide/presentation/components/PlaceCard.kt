package com.daliely.touristguide.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.daliely.touristguide.R
import com.daliely.touristguide.domain.model.Place
import com.daliely.touristguide.util.GeoUtils

@Composable
fun PlaceCard(
    place: Place,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean? = null,
    onFavoriteToggle: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!place.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = place.imageUrl,
                    contentDescription = place.name,
                    modifier = Modifier.size(72.dp).clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(12.dp))
            } else {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(place.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val subtitle = place.formattedAddress ?: place.city ?: place.country
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CategoryChip(place.primaryCategory)
                    place.distanceMeters?.let {
                        Text(GeoUtils.formatDistance(it), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            if (isFavorite != null && onFavoriteToggle != null) {
                IconButton(onClick = onFavoriteToggle) {
                    Icon(
                        if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = stringResource(if (isFavorite) R.string.remove_from_favorites else R.string.add_to_favorites),
                        tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun CategoryChip(category: com.daliely.touristguide.domain.model.PlaceCategory) {
    val label = categoryLabel(category)
    AssistChip(
        onClick = {},
        label = { Text(label, maxLines = 1) },
        enabled = false,
        modifier = Modifier.heightIn(min = 24.dp)
    )
}

@Composable
fun categoryLabel(category: com.daliely.touristguide.domain.model.PlaceCategory): String = when (category) {
    com.daliely.touristguide.domain.model.PlaceCategory.ATTRACTIONS -> stringResource(R.string.cat_attractions)
    com.daliely.touristguide.domain.model.PlaceCategory.HISTORIC -> stringResource(R.string.cat_historic)
    com.daliely.touristguide.domain.model.PlaceCategory.MUSEUMS -> stringResource(R.string.cat_museums)
    com.daliely.touristguide.domain.model.PlaceCategory.PARKS -> stringResource(R.string.cat_parks)
    com.daliely.touristguide.domain.model.PlaceCategory.RESTAURANTS -> stringResource(R.string.cat_restaurants)
    com.daliely.touristguide.domain.model.PlaceCategory.CAFES -> stringResource(R.string.cat_cafes)
    com.daliely.touristguide.domain.model.PlaceCategory.HOTELS -> stringResource(R.string.cat_hotels)
    com.daliely.touristguide.domain.model.PlaceCategory.HOSPITALS -> stringResource(R.string.cat_hospitals)
    com.daliely.touristguide.domain.model.PlaceCategory.PHARMACIES -> stringResource(R.string.cat_pharmacies)
    com.daliely.touristguide.domain.model.PlaceCategory.TRANSPORT -> stringResource(R.string.cat_transport)
    com.daliely.touristguide.domain.model.PlaceCategory.SHOPPING -> stringResource(R.string.cat_shopping)
    com.daliely.touristguide.domain.model.PlaceCategory.ENTERTAINMENT -> stringResource(R.string.cat_entertainment)
    com.daliely.touristguide.domain.model.PlaceCategory.PUBLIC_FACILITIES -> stringResource(R.string.cat_public)
    com.daliely.touristguide.domain.model.PlaceCategory.OTHER -> stringResource(R.string.place_details)
}
