package com.nemo.videoplayer.ui

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.nemo.videoplayer.ui.folders.FolderVideosScreen
import com.nemo.videoplayer.ui.folders.FoldersScreen
import com.nemo.videoplayer.ui.home.HomeScreen
import com.nemo.videoplayer.ui.navigation.Routes
import com.nemo.videoplayer.ui.onboarding.OnboardingScreen
import com.nemo.videoplayer.ui.player.PlayerScreen
import com.nemo.videoplayer.ui.search.SearchScreen
import com.nemo.videoplayer.ui.settings.SettingsScreen
import com.nemo.videoplayer.ui.settings.SettingsViewModel
import com.nemo.videoplayer.ui.videos.VideosScreen
import androidx.compose.ui.unit.dp

/**
 * Root composable for the Nemo Video Player app.
 * Manages navigation between onboarding, main tabs, and player.
 */
@Composable
fun NemoVideoPlayerApp(
    navController: NavHostController = rememberNavController(),
    incomingIntent: Intent? = null
) {
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val isOnboardingCompleted by settingsViewModel.isOnboardingCompleted.collectAsStateWithLifecycle(initialValue = null)

    // Handle incoming intent (e.g., from File Explorer)
    LaunchedEffect(incomingIntent, isOnboardingCompleted) {
        if (isOnboardingCompleted == true && incomingIntent?.action == Intent.ACTION_VIEW) {
            val data = incomingIntent.data
            if (data != null) {
                navController.navigate(Routes.player(data.toString()))
            }
        }
    }

    when (isOnboardingCompleted) {
        null -> {
            // Loading state
            Box(modifier = Modifier.fillMaxSize())
        }
        false -> {
            OnboardingScreen(
                onComplete = {
                    settingsViewModel.completeOnboarding()
                }
            )
        }
        true -> {
            MainScaffold(navController = navController)
        }
    }
}

/**
 * Bottom navigation bar items.
 */
enum class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    VIDEOS(Routes.VIDEOS, "Videos", Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary),
    FOLDERS(Routes.FOLDERS, "Folders", Icons.Filled.Folder, Icons.Outlined.Folder),
    SETTINGS(Routes.SETTINGS, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun MainScaffold(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Hide bottom bar on player and search screens
    val showBottomBar = currentRoute?.startsWith("player") == false && 
                       currentRoute != Routes.SEARCH &&
                       currentRoute != Routes.FOLDER_VIDEOS

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    BottomNavItem.entries.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onVideoClick = { path, id ->
                        navController.navigate(Routes.player(path, id))
                    },
                    onSearchClick = {
                        navController.navigate(Routes.SEARCH)
                    }
                )
            }

            composable(Routes.VIDEOS) {
                VideosScreen(
                    onVideoClick = { path, id ->
                        navController.navigate(Routes.player(path, id))
                    },
                    onSearchClick = {
                        navController.navigate(Routes.SEARCH)
                    }
                )
            }

            composable(Routes.FOLDERS) {
                FoldersScreen(
                    onFolderClick = { path, name ->
                        navController.navigate(Routes.folderVideos(path, name))
                    }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen()
            }

            composable(
                route = Routes.PLAYER,
                arguments = listOf(
                    navArgument("videoPath") { type = NavType.StringType },
                    navArgument("videoId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    }
                )
            ) { backStackEntry ->
                val videoPath = java.net.URLDecoder.decode(
                    backStackEntry.arguments?.getString("videoPath") ?: "",
                    "UTF-8"
                )
                val videoId = backStackEntry.arguments?.getLong("videoId") ?: 0L
                PlayerScreen(
                    videoPath = videoPath,
                    videoId = videoId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.FOLDER_VIDEOS,
                arguments = listOf(
                    navArgument("folderPath") { type = NavType.StringType },
                    navArgument("folderName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val folderPath = java.net.URLDecoder.decode(
                    backStackEntry.arguments?.getString("folderPath") ?: "",
                    "UTF-8"
                )
                val folderName = java.net.URLDecoder.decode(
                    backStackEntry.arguments?.getString("folderName") ?: "",
                    "UTF-8"
                )
                FolderVideosScreen(
                    folderPath = folderPath,
                    folderName = folderName,
                    onVideoClick = { path, id ->
                        navController.navigate(Routes.player(path, id))
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SEARCH) {
                SearchScreen(
                    onVideoClick = { path, id ->
                        navController.navigate(Routes.player(path, id))
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
