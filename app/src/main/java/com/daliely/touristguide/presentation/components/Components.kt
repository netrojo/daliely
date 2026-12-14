package com.daliely.touristguide.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Museum
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.daliely.touristguide.R
import com.daliely.touristguide.domain.model.Place
import com.daliely.touristguide.domain.model.PlaceCategory
import com.daliely.touristguide.domain.model.TravelMode
import com.daliely.touristguide.presentation.navigation.BottomNavItem
import com.daliely.touristguide.presentation.theme.DalielyMetrics
import com.daliely.touristguide.presentation.theme.DalielySpacing
import com.daliely.touristguide.presentation.theme.DalielyTheme
import com.daliely.touristguide.presentation.theme.rememberPrefersReducedMotion
import com.daliely.touristguide.util.GeoUtils

/* --------------------------------------------------------------------------------------- */
/* Icons and labels                                                                        */
/* --------------------------------------------------------------------------------------- */

/** Category icon. Uses vector assets only — never emoji. */
fun categoryIcon(category: PlaceCategory): ImageVector = when (category) {
    PlaceCategory.ATTRACTIONS -> Icons.Filled.Place
    PlaceCategory.HISTORIC -> Icons.Filled.AccountBalance
    PlaceCategory.MUSEUMS -> Icons.Filled.Museum
    PlaceCategory.PARKS -> Icons.Filled.Park
    PlaceCategory.RESTAURANTS -> Icons.Filled.Restaurant
    PlaceCategory.CAFES -> Icons.Filled.LocalCafe
    PlaceCategory.HOTELS -> Icons.Filled.Hotel
    PlaceCategory.HOSPITALS -> Icons.Filled.LocalHospital
    PlaceCategory.PHARMACIES -> Icons.Filled.LocalPharmacy
    PlaceCategory.TRANSPORT -> Icons.Filled.DirectionsBus
    PlaceCategory.SHOPPING -> Icons.Filled.ShoppingBag
    PlaceCategory.ENTERTAINMENT -> Icons.Filled.LocalActivity
    PlaceCategory.PUBLIC_FACILITIES -> Icons.Filled.Domain
    PlaceCategory.OTHER -> Icons.Filled.Place
}

/** Localized category name used by cards, chips and details. */
@Composable
fun categoryLabel(category: PlaceCategory): String = when (category) {
    PlaceCategory.ATTRACTIONS -> stringResource(R.string.cat_attractions)
    PlaceCategory.HISTORIC -> stringResource(R.string.cat_historic)
    PlaceCategory.MUSEUMS -> stringResource(R.string.cat_museums)
    PlaceCategory.PARKS -> stringResource(R.string.cat_parks)
    PlaceCategory.RESTAURANTS -> stringResource(R.string.cat_restaurants)
    PlaceCategory.CAFES -> stringResource(R.string.cat_cafes)
    PlaceCategory.HOTELS -> stringResource(R.string.cat_hotels)
    PlaceCategory.HOSPITALS -> stringResource(R.string.cat_hospitals)
    PlaceCategory.PHARMACIES -> stringResource(R.string.cat_pharmacies)
    PlaceCategory.TRANSPORT -> stringResource(R.string.cat_transport)
    PlaceCategory.SHOPPING -> stringResource(R.string.cat_shopping)
    PlaceCategory.ENTERTAINMENT -> stringResource(R.string.cat_entertainment)
    PlaceCategory.PUBLIC_FACILITIES -> stringResource(R.string.cat_public)
    PlaceCategory.OTHER -> stringResource(R.string.category_other)
}

/* --------------------------------------------------------------------------------------- */
/* Chrome                                                                                  */
/* --------------------------------------------------------------------------------------- */

/** App bar with a compact title block and optional navigation/actions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DalielyTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    transparent: Boolean = false,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = DalielyTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (onBack != null) {
                DalielyIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    label = stringResource(R.string.back),
                    onClick = onBack
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = if (transparent) Color.Transparent else DalielyTheme.colors.surface,
            titleContentColor = DalielyTheme.colors.textPrimary,
            navigationIconContentColor = DalielyTheme.colors.textPrimary,
            actionIconContentColor = DalielyTheme.colors.textPrimary
        )
    )
}

/** Accessible icon button using the same hit size and tint everywhere. */
@Composable
fun DalielyIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = DalielyTheme.colors.textPrimary,
    enabled: Boolean = true
) {
    IconButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        Icon(icon, contentDescription = label, tint = tint)
    }
}

/** Primary navigation with a quiet selected state and four top-level destinations. */
@Composable
fun DalielyBottomNavigation(
    items: List<BottomNavItem>,
    selectedRoute: String?,
    onSelect: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = DalielyTheme.colors.surface,
        tonalElevation = 0.dp
    ) {
        items.forEach { item ->
            val selected = selectedRoute == item.screen.route
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(item) },
                icon = {
                    val icon = if (selected) item.selectedIcon else item.unselectedIcon
                    Icon(icon, contentDescription = null)
                },
                label = {
                    Text(
                        stringResource(item.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = DalielyTheme.colors.primary,
                    selectedTextColor = DalielyTheme.colors.primary,
                    unselectedIconColor = DalielyTheme.colors.textSecondary,
                    unselectedTextColor = DalielyTheme.colors.textSecondary,
                    indicatorColor = DalielyTheme.colors.secondaryContainer
                )
            )
        }
    }
}

/* --------------------------------------------------------------------------------------- */
/* Buttons and inputs                                                                      */
/* --------------------------------------------------------------------------------------- */

/** Main call to action. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = DalielySpacing.Lg, vertical = DalielySpacing.Sm),
        colors = ButtonDefaults.buttonColors(
            containerColor = DalielyTheme.colors.primary,
            contentColor = DalielyTheme.colors.onPrimary
        )
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(DalielySpacing.Xs))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Secondary call to action with a quiet outlined treatment. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DalielyTheme.colors.outline),
        contentPadding = PaddingValues(horizontal = DalielySpacing.Lg, vertical = DalielySpacing.Sm),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = DalielyTheme.colors.primary,
            disabledContentColor = DalielyTheme.colors.textSecondary
        )
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(DalielySpacing.Xs))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Low-emphasis text action. */
@Composable
fun TextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    TextButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Search field used on Home, Search and the map. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DalielySearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null,
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val searchAction = onSearch ?: {}
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(if (readOnly && onClick != null) Modifier.clickable { onClick() } else Modifier),
        readOnly = readOnly,
        singleLine = true,
        placeholder = {
            Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = DalielyTheme.colors.textSecondary)
        },
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = null, tint = DalielyTheme.colors.secondary)
        },
        trailingIcon = {
            AnimatedVisibility(visible = value.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DalielyIconButton(
                        icon = Icons.Filled.Close,
                        label = stringResource(R.string.clear_search),
                        onClick = { onValueChange("") },
                        tint = DalielyTheme.colors.textSecondary,
                        modifier = Modifier.size(36.dp)
                    )
                    if (onSearch != null) {
                        DalielyIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            label = stringResource(R.string.search_title),
                            onClick = searchAction,
                            tint = DalielyTheme.colors.primary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
        },
        shape = RoundedCornerShape(18.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { searchAction() }),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedContainerColor = DalielyTheme.colors.surface,
            unfocusedContainerColor = DalielyTheme.colors.surface,
            focusedBorderColor = DalielyTheme.colors.secondary,
            unfocusedBorderColor = DalielyTheme.colors.outline,
            cursorColor = DalielyTheme.colors.secondary,
            focusedTextColor = DalielyTheme.colors.textPrimary,
            unfocusedTextColor = DalielyTheme.colors.textPrimary
        )
    )
}

/** Selectable category filter with icon. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        label = { Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1) },
        leadingIcon = {
            Icon(
                if (selected) Icons.Filled.Check else icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = DalielyTheme.colors.secondaryContainer,
            selectedLabelColor = DalielyTheme.colors.onSecondaryContainer,
            selectedLeadingIconColor = DalielyTheme.colors.onSecondaryContainer,
            containerColor = DalielyTheme.colors.surface,
            labelColor = DalielyTheme.colors.textPrimary,
            iconColor = DalielyTheme.colors.secondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = DalielyTheme.colors.outline,
            selectedBorderColor = DalielyTheme.colors.secondary
        )
    )
}

/* --------------------------------------------------------------------------------------- */
/* Content cards                                                                           */
/* --------------------------------------------------------------------------------------- */

/** Section title with an optional text action. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DalielySpacing.Md, vertical = DalielySpacing.Xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = DalielyTheme.colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            TextAction(text = actionLabel, onClick = onAction)
        }
    }
}

/** Distance pill. Shown only when a real distance exists — never invented. */
@Composable
fun DistanceBadge(distanceMeters: Double?, modifier: Modifier = Modifier) {
    if (distanceMeters == null) return
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = DalielyTheme.colors.surfaceWarm,
        contentColor = DalielyTheme.colors.textPrimary
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DalielySpacing.Xs, vertical = DalielySpacing.Xxs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
                tint = DalielyTheme.colors.secondary
            )
            Spacer(Modifier.width(DalielySpacing.Xxs))
            Text(GeoUtils.formatDistance(distanceMeters), style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** Category pill. */
@Composable
fun CategoryBadge(category: PlaceCategory, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = DalielyTheme.colors.secondaryContainer,
        contentColor = DalielyTheme.colors.onSecondaryContainer
    ) {
        Text(
            categoryLabel(category),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = DalielySpacing.Xs, vertical = DalielySpacing.Xxs),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Rating pill. Only call this with data supplied by the source. */
@Composable
fun RatingBadge(rating: Double?, modifier: Modifier = Modifier) {
    if (rating == null) return
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = DalielyTheme.colors.accentContainer,
        contentColor = DalielyTheme.colors.onAccentContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DalielySpacing.Xs, vertical = DalielySpacing.Xxs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(DalielySpacing.Xxs))
            Text(String.format(java.util.Locale.getDefault(), "%.1f", rating), style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** Designed placeholder for categories without an image from the data source. */
@Composable
fun CategoryPlaceholder(
    category: PlaceCategory,
    modifier: Modifier = Modifier,
    iconSize: androidx.compose.ui.unit.Dp = 40.dp
) {
    Box(
        modifier = modifier
            .background(DalielyTheme.colors.secondaryContainer)
            .padding(DalielySpacing.Md),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            categoryIcon(category),
            contentDescription = null,
            tint = DalielyTheme.colors.secondary,
            modifier = Modifier.size(iconSize)
        )
    }
}

/** Image with loading/error states and a category-specific fallback. No fake URLs. */
@Composable
fun PlaceImage(
    imageUrl: String?,
    category: PlaceCategory,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (imageUrl.isNullOrBlank()) {
            CategoryPlaceholder(category, modifier = Modifier.fillMaxSize())
        } else {
            val context = LocalContext.current
            val request = remember(imageUrl) {
                ImageRequest.Builder(context).data(imageUrl).crossfade(true).build()
            }
            SubcomposeAsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = DalielyTheme.colors.secondary
                        )
                    }
                },
                error = { CategoryPlaceholder(category, modifier = Modifier.fillMaxSize()) }
            )
        }
    }
}

/** Large editorial card for featured destinations. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinationCard(
    place: Place,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageHeight: androidx.compose.ui.unit.Dp = 150.dp
) {
    Card(
        onClick = onClick,
        modifier = modifier.width(260.dp),
        shape = RoundedCornerShape(DalielyMetrics.CardRadius),
        colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.surface),
        border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = DalielyMetrics.CardElevation)
    ) {
        PlaceImage(
            imageUrl = place.imageUrl,
            category = place.primaryCategory,
            contentDescription = place.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
                .clip(RoundedCornerShape(topStart = DalielyMetrics.CardRadius, topEnd = DalielyMetrics.CardRadius))
        )
        Column(Modifier.padding(DalielySpacing.Md)) {
            CategoryBadge(place.primaryCategory)
            Spacer(Modifier.height(DalielySpacing.Xs))
            Text(
                place.name,
                style = MaterialTheme.typography.titleMedium,
                color = DalielyTheme.colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = place.city ?: place.formattedAddress
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = DalielyTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (place.distanceMeters != null) {
                Spacer(Modifier.height(DalielySpacing.Xs))
                DistanceBadge(place.distanceMeters)
            }
        }
    }
}

/** Compact list row used in nearby, results and favorites. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceListItem(
    place: Place,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    favorite: Boolean = false,
    onFavoriteToggle: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(DalielyMetrics.CardRadius),
        colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.surface),
        border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = DalielyMetrics.CardElevation)
    ) {
        Row(
            modifier = Modifier.padding(DalielySpacing.Sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlaceImage(
                imageUrl = place.imageUrl,
                category = place.primaryCategory,
                contentDescription = place.name,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(DalielySpacing.Sm))
            Column(Modifier.weight(1f)) {
                Text(
                    place.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = DalielyTheme.colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = place.city ?: place.formattedAddress
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = DalielyTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(DalielySpacing.Xxs))
                Row(horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Xs)) {
                    CategoryBadge(place.primaryCategory)
                    DistanceBadge(place.distanceMeters)
                }
            }
            if (onFavoriteToggle != null) {
                val icon by remember(favorite) { mutableStateOf(if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder) }
                DalielyIconButton(
                    icon = icon,
                    label = stringResource(if (favorite) R.string.remove_from_favorites else R.string.add_to_favorites),
                    onClick = onFavoriteToggle,
                    tint = if (favorite) DalielyTheme.colors.accent else DalielyTheme.colors.textSecondary,
                    modifier = Modifier.size(40.dp)
                )
            }
            if (trailing != null) trailing()
        }
    }
}

/* --------------------------------------------------------------------------------------- */
/* States                                                                                  */
/* --------------------------------------------------------------------------------------- */

/** Centered loading state. */
@Composable
fun LoadingState(
    message: String = stringResource(R.string.loading),
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxWidth().padding(DalielySpacing.Xxl), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = DalielyTheme.colors.secondary, strokeWidth = 3.dp)
            Spacer(Modifier.height(DalielySpacing.Md))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = DalielyTheme.colors.textSecondary)
        }
    }
}

/** Empty state that invites a next action. */
@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.SearchOff,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Box(modifier.fillMaxWidth().padding(DalielySpacing.Xxl), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = DalielyTheme.colors.secondaryContainer,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = DalielyTheme.colors.secondary, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(DalielySpacing.Md))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = DalielyTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.85f)
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(DalielySpacing.Md))
                SecondaryButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

/** Error state with a clear retry path. */
@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    Box(modifier.fillMaxWidth().padding(DalielySpacing.Xxl), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = DalielyTheme.colors.error.copy(alpha = 0.12f), modifier = Modifier.size(72.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = DalielyTheme.colors.error, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(DalielySpacing.Md))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = DalielyTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.9f)
            )
            if (onRetry != null) {
                Spacer(Modifier.height(DalielySpacing.Md))
                SecondaryButton(text = stringResource(R.string.retry), onClick = onRetry)
            }
        }
    }
}

/* --------------------------------------------------------------------------------------- */
/* Map chrome and sheets                                                                   */
/* --------------------------------------------------------------------------------------- */

/** Circular floating control for map actions. */
@Composable
fun FloatingMapButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val size by animateDpAsState(
        targetValue = if (active) 54.dp else 50.dp,
        animationSpec = if (reducedMotion) snap<Dp>() else tween(160),
        label = "mapButtonSize"
    )
    Surface(
        onClick = onClick,
        modifier = modifier.size(size),
        shape = CircleShape,
        color = if (active) DalielyTheme.colors.primary else DalielyTheme.colors.surface,
        contentColor = if (active) DalielyTheme.colors.onPrimary else DalielyTheme.colors.textPrimary,
        shadowElevation = 4.dp,
        border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.outline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
        }
    }
}

/** Floating location control. */
@Composable
fun LocationButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    FloatingMapButton(
        icon = Icons.Filled.MyLocation,
        label = stringResource(R.string.my_location),
        onClick = onClick,
        modifier = modifier
    )
}

/** Content wrapper for a bottom sheet with consistent handle, padding and insets. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernBottomSheetContent(
    modifier: Modifier = Modifier,
    dragHandle: @Composable (() -> Unit)? = { BottomSheetDefaults.DragHandle() },
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(DalielyTheme.colors.surface)
            .navigationBarsPadding()
            .padding(horizontal = DalielySpacing.Lg, vertical = DalielySpacing.Md),
        content = {
            if (dragHandle != null) {
                dragHandle()
                Spacer(Modifier.height(DalielySpacing.Sm))
            }
            content()
        }
    )
}

/** Modal bottom sheet wrapper. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier,
        containerColor = DalielyTheme.colors.surface,
        contentColor = DalielyTheme.colors.textPrimary
    ) {
        ModernBottomSheetContent(content = content)
    }
}

/** Reusable category filter sheet used by Explore and Search. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    categories: List<PlaceCategory>,
    selected: PlaceCategory?,
    onSelect: (PlaceCategory?) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(stringResource(R.string.filter_categories), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(DalielySpacing.Md))
        categories.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Xs), modifier = Modifier.fillMaxWidth()) {
                row.forEach { category ->
                    CategoryChip(
                        label = categoryLabel(category),
                        icon = categoryIcon(category),
                        selected = selected == category,
                        onClick = { onSelect(if (selected == category) null else category) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(DalielySpacing.Xs))
        }
        Spacer(Modifier.height(DalielySpacing.Md))
        Row(horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Sm)) {
            SecondaryButton(stringResource(R.string.clear_filter), onClick = { onSelect(null) }, modifier = Modifier.weight(1f))
            PrimaryButton(stringResource(R.string.apply), onClick = onDismiss, modifier = Modifier.weight(1f))
        }
    }
}

/* --------------------------------------------------------------------------------------- */
/* Additional redesign building blocks                                                     */
/* --------------------------------------------------------------------------------------- */

/** Tappable category tile with a quiet icon well and clear selected state. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.heightIn(min = 96.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) DalielyTheme.colors.secondaryContainer else DalielyTheme.colors.surface
        ),
        border = BorderStroke(
            DalielyMetrics.OutlineWidth,
            if (selected) DalielyTheme.colors.secondary else DalielyTheme.colors.outline
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = DalielyMetrics.CardElevation)
    ) {
        Column(
            modifier = Modifier.padding(DalielySpacing.Sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = if (selected) DalielyTheme.colors.secondary else DalielyTheme.colors.secondaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (selected) DalielyTheme.colors.onSecondary else DalielyTheme.colors.secondary
                    )
                }
            }
            Spacer(Modifier.height(DalielySpacing.Xs))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = DalielyTheme.colors.textPrimary,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Label/value row used on details, route and status cards. */
@Composable
fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = DalielyTheme.colors.secondaryContainer,
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = DalielyTheme.colors.secondary)
            }
        }
        Spacer(Modifier.width(DalielySpacing.Sm))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = DalielyTheme.colors.textSecondary)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = DalielyTheme.colors.textPrimary)
        }
    }
}

/** Grouped settings card with an icon and supporting content. */
@Composable
fun SettingsGroupCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(DalielyMetrics.CardRadius),
        colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.surface),
        border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = DalielyMetrics.CardElevation)
    ) {
        Column(Modifier.padding(DalielySpacing.Lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(10.dp), color = DalielyTheme.colors.secondaryContainer, modifier = Modifier.size(34.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = DalielyTheme.colors.secondary)
                    }
                }
                Spacer(Modifier.width(DalielySpacing.Sm))
                Text(title, style = MaterialTheme.typography.titleMedium, color = DalielyTheme.colors.textPrimary)
            }
            Spacer(Modifier.height(DalielySpacing.Md))
            content()
        }
    }
}

/** Non-blocking warning used when the runtime key is unavailable. */
@Composable
fun ApiKeyWarning(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DalielyTheme.colors.error.copy(alpha = 0.10f)),
        border = BorderStroke(DalielyMetrics.OutlineWidth, DalielyTheme.colors.error.copy(alpha = 0.25f))
    ) {
        Row(Modifier.padding(DalielySpacing.Md), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = DalielyTheme.colors.error, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(DalielySpacing.Sm))
            Column {
                Text(stringResource(R.string.missing_api_key), style = MaterialTheme.typography.titleSmall, color = DalielyTheme.colors.error)
                Spacer(Modifier.height(DalielySpacing.Xxs))
                Text(stringResource(R.string.missing_api_key_message), style = MaterialTheme.typography.bodySmall, color = DalielyTheme.colors.textPrimary)
            }
        }
    }
}

/** Travel mode selector shared by Explore and Route Details. */
@Composable
fun TravelModeChips(
    selected: TravelMode,
    onSelect: (TravelMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Xs)) {
        CategoryChip(
            label = stringResource(R.string.route_mode_drive),
            icon = Icons.Filled.DirectionsBus,
            selected = selected == TravelMode.DRIVE,
            onClick = { onSelect(TravelMode.DRIVE) }
        )
        CategoryChip(
            label = stringResource(R.string.route_mode_walk),
            icon = Icons.Filled.Place,
            selected = selected == TravelMode.WALK,
            onClick = { onSelect(TravelMode.WALK) }
        )
        CategoryChip(
            label = stringResource(R.string.route_mode_bike),
            icon = Icons.Filled.DirectionsBus,
            selected = selected == TravelMode.BICYCLE,
            onClick = { onSelect(TravelMode.BICYCLE) }
        )
    }
}

/** Animated favorite control used on details and lists. */
@Composable
fun FavoriteButton(
    favorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (favorite && !reducedMotion) 1.12f else 1f,
        animationSpec = if (reducedMotion) snap<Float>() else tween(180),
        label = "favoriteScale"
    )
    IconButton(onClick = onClick, modifier = modifier.scale(scale)) {
        Icon(
            imageVector = if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = stringResource(if (favorite) R.string.remove_from_favorites else R.string.add_to_favorites),
            tint = if (favorite) DalielyTheme.colors.accent else DalielyTheme.colors.textSecondary
        )
    }
}
