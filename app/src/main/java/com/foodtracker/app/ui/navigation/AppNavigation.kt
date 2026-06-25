package com.foodtracker.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.foodtracker.app.data.repository.FoodRepository
import com.foodtracker.app.ui.screens.add.AddScreen
import com.foodtracker.app.ui.screens.add.AddViewModel
import com.foodtracker.app.ui.screens.detail.DetailScreen
import com.foodtracker.app.ui.screens.detail.DetailViewModel
import com.foodtracker.app.ui.screens.feed.FeedScreen
import com.foodtracker.app.ui.screens.feed.FeedViewModel
import com.foodtracker.app.ui.screens.profile.ProfileScreen
import com.foodtracker.app.ui.screens.profile.ProfileViewModel

sealed class Screen(val route: String) {
    object Feed : Screen("feed")
    object Add : Screen("add")
    object Profile : Screen("profile")
    object Detail : Screen("detail/{itemId}") {
        fun createRoute(itemId: Int) = "detail/$itemId"
    }
}

data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem("Лента", Screen.Feed.route, Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem("Добавить", Screen.Add.route, Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline),
    BottomNavItem("Профиль", Screen.Profile.route, Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun AppNavigation(repository: FoodRepository) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Feed.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Feed.route) {
                val feedViewModel: FeedViewModel = viewModel(
                    factory = FeedViewModel.Factory(repository)
                )
                FeedScreen(
                    viewModel = feedViewModel,
                    onItemClick = { itemId ->
                        navController.navigate(Screen.Detail.createRoute(itemId))
                    }
                )
            }

            composable(Screen.Add.route) {
                val addViewModel: AddViewModel = viewModel(
                    factory = AddViewModel.Factory(repository)
                )
                AddScreen(
                    viewModel = addViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Profile.route) {
                val profileViewModel: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.Factory(repository)
                )
                ProfileScreen(viewModel = profileViewModel)
            }

            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("itemId") { type = NavType.IntType })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getInt("itemId") ?: return@composable
                val detailViewModel: DetailViewModel = viewModel(
                    factory = DetailViewModel.Factory(repository)
                )
                DetailScreen(
                    viewModel = detailViewModel,
                    itemId = itemId,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
