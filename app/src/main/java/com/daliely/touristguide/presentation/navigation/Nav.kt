package com.daliely.touristguide.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.daliely.touristguide.R

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object Explore : Screen("explore?lat={lat}&lon={lon}&name={name}") {
        fun createRoute(lat: Double? = null, lon: Double? = null, name: String? = null): String {
            val latS = lat?.toString() ?: ""
            val lonS = lon?.toString() ?: ""
            val nameS = name ?: ""
            return "explore?lat=$latS&lon=$lonS&name=$nameS"
        }
    }
    data object Search : Screen("search")
    data object Categories : Screen("categories?cat={cat}&lat={lat}&lon={lon}") {
        fun createRoute(category: String? = null, lat: Double? = null, lon: Double? = null): String =
            "categories?cat=${category ?: ""}&lat=${lat?.toString() ?: ""}&lon=${lon?.toString() ?: ""}"
    }
    data object PlaceDetails : Screen("place/{placeId}") {
        fun createRoute(placeId: String) = "place/${android.net.Uri.encode(placeId)}"
    }
    data object Planner : Screen("planner")
    data object RouteDetails : Screen("route/{tripId}?mode={mode}") {
        fun createRoute(tripId: Long, mode: String = "drive") = "route/$tripId?mode=$mode"
    }
    data object Favorites : Screen("favorites")
    data object Settings : Screen("settings")
}

enum class BottomNavItem(
    val screen: Screen,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    Home(Screen.Home, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    Explore(Screen.Explore, R.string.nav_explore, Icons.Filled.Explore, Icons.Outlined.Explore),
    Planner(Screen.Planner, R.string.nav_planner, Icons.Filled.Route, Icons.Outlined.Route),
    Favorites(Screen.Favorites, R.string.nav_favorites, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    Settings(Screen.Settings, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings)
}
