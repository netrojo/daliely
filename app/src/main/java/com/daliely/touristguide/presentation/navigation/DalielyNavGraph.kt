package com.daliely.touristguide.presentation.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.daliely.touristguide.presentation.categories.CategoriesScreen
import com.daliely.touristguide.presentation.components.DalielyBottomNavigation
import com.daliely.touristguide.presentation.explore.ExploreScreen
import com.daliely.touristguide.presentation.favorites.FavoritesScreen
import com.daliely.touristguide.presentation.home.HomeScreen
import com.daliely.touristguide.presentation.placedetails.PlaceDetailsScreen
import com.daliely.touristguide.presentation.planner.PlannerScreen
import com.daliely.touristguide.presentation.routedetails.RouteDetailsScreen
import com.daliely.touristguide.presentation.search.SearchScreen
import com.daliely.touristguide.presentation.settings.SettingsScreen
import com.daliely.touristguide.presentation.splash.SplashScreen
import com.daliely.touristguide.presentation.theme.DalielyTheme
import com.daliely.touristguide.presentation.theme.rememberPrefersReducedMotion

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun DalielyNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val reducedMotion = rememberPrefersReducedMotion()
    val showBottomBar = BottomNavItem.entries.any { item ->
        currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
    }
    val openSettings = { navController.navigate(Screen.Settings.route) }

    Scaffold(
        containerColor = DalielyTheme.colors.background,
        bottomBar = {
            if (showBottomBar) {
                DalielyBottomNavigation(
                    items = BottomNavItem.entries,
                    selectedRoute = currentDestination?.hierarchy?.firstOrNull { destination ->
                        BottomNavItem.entries.any { it.screen.route == destination.route }
                    }?.route,
                    onSelect = { item ->
                        val route = if (item.screen == Screen.Explore) Screen.Explore.createRoute() else item.screen.route
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { if (reducedMotion) EnterTransition.None else fadeIn(animationSpec = tween(220)) },
            exitTransition = { if (reducedMotion) ExitTransition.None else fadeOut(animationSpec = tween(140)) },
            popEnterTransition = { if (reducedMotion) EnterTransition.None else fadeIn(animationSpec = tween(220)) },
            popExitTransition = { if (reducedMotion) ExitTransition.None else fadeOut(animationSpec = tween(140)) }
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(onFinished = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    onOpenSearch = { navController.navigate(Screen.Search.route) },
                    onOpenExplore = { navController.navigate(Screen.Explore.createRoute()) },
                    onOpenPlanner = { navController.navigate(Screen.Planner.route) },
                    onOpenSettings = openSettings,
                    onOpenCategories = { cat, lat, lon -> navController.navigate(Screen.Categories.createRoute(cat, lat, lon)) },
                    onOpenPlace = { id -> navController.navigate(Screen.PlaceDetails.createRoute(id)) }
                )
            }
            composable(
                route = Screen.Explore.route,
                arguments = listOf(
                    navArgument("lat") { type = NavType.StringType; defaultValue = "" },
                    navArgument("lon") { type = NavType.StringType; defaultValue = "" },
                    navArgument("name") { type = NavType.StringType; defaultValue = "" }
                )
            ) { backStackEntry ->
                val lat = backStackEntry.arguments?.getString("lat")?.toDoubleOrNull()
                val lon = backStackEntry.arguments?.getString("lon")?.toDoubleOrNull()
                val name = backStackEntry.arguments?.getString("name")?.ifBlank { null }
                ExploreScreen(
                    focusLat = lat,
                    focusLon = lon,
                    focusName = name,
                    onOpenSearch = { navController.navigate(Screen.Search.route) },
                    onOpenSettings = openSettings,
                    onOpenPlace = { id -> navController.navigate(Screen.PlaceDetails.createRoute(id)) }
                )
            }
            composable(Screen.Search.route) {
                SearchScreen(
                    onBack = { navController.popBackStack() },
                    onOpenPlace = { id -> navController.navigate(Screen.PlaceDetails.createRoute(id)) }
                )
            }
            composable(
                route = Screen.Categories.route,
                arguments = listOf(
                    navArgument("cat") { type = NavType.StringType; defaultValue = "" },
                    navArgument("lat") { type = NavType.StringType; defaultValue = "" },
                    navArgument("lon") { type = NavType.StringType; defaultValue = "" }
                )
            ) { backStackEntry ->
                val cat = backStackEntry.arguments?.getString("cat")?.ifBlank { null }
                val lat = backStackEntry.arguments?.getString("lat")?.toDoubleOrNull()
                val lon = backStackEntry.arguments?.getString("lon")?.toDoubleOrNull()
                CategoriesScreen(
                    initialCategory = cat,
                    lat = lat,
                    lon = lon,
                    onBack = { navController.popBackStack() },
                    onOpenPlace = { id -> navController.navigate(Screen.PlaceDetails.createRoute(id)) }
                )
            }
            composable(
                route = Screen.PlaceDetails.route,
                arguments = listOf(navArgument("placeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val placeId = backStackEntry.arguments?.getString("placeId") ?: return@composable
                PlaceDetailsScreen(
                    placeId = placeId,
                    onBack = { navController.popBackStack() },
                    onShowOnMap = { lat, lon, name ->
                        navController.navigate(Screen.Explore.createRoute(lat, lon, name))
                    },
                    onOpenRoute = { tripId -> navController.navigate(Screen.RouteDetails.createRoute(tripId)) }
                )
            }
            composable(Screen.Planner.route) {
                PlannerScreen(
                    onOpenRoute = { tripId -> navController.navigate(Screen.RouteDetails.createRoute(tripId)) },
                    onOpenPlace = { id -> navController.navigate(Screen.PlaceDetails.createRoute(id)) },
                    onOpenSettings = openSettings
                )
            }
            composable(
                route = Screen.RouteDetails.route,
                arguments = listOf(
                    navArgument("tripId") { type = NavType.LongType },
                    navArgument("mode") { type = NavType.StringType; defaultValue = "drive" }
                )
            ) { backStackEntry ->
                val tripId = backStackEntry.arguments?.getLong("tripId") ?: return@composable
                RouteDetailsScreen(tripId = tripId, onBack = { navController.popBackStack() })
            }
            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    onOpenPlace = { id -> navController.navigate(Screen.PlaceDetails.createRoute(id)) },
                    onOpenSettings = openSettings
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
