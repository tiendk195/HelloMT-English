package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.di.AppContainer
import com.example.ui.screens.LeaguesScreen
import com.example.ui.screens.LessonPlayerScreen
import com.example.ui.screens.PlacementTestScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.viewmodel.AppRootUiState
import com.example.ui.viewmodel.FlashcardsViewModel
import com.example.ui.viewmodel.LeaguesViewModel
import com.example.ui.viewmodel.LessonViewModel
import com.example.ui.viewmodel.MistakeVaultViewModel
import com.example.ui.viewmodel.PlacementViewModel
import com.example.ui.viewmodel.PracticeHubViewModel
import com.example.ui.viewmodel.ProfileViewModel
import com.example.ui.viewmodel.QuestsViewModel
import com.example.ui.viewmodel.RoadmapViewModel

object Routes {
    const val PLACEMENT = "placement"
    const val ROADMAP = "roadmap"
    const val PRACTICE = "practice"
    const val QUESTS = "quests"
    const val LEAGUES = "leagues"
    const val PROFILE = "profile"
    const val LESSON = "lesson/{lessonId}?legendary={isLegendary}"

    fun lesson(lessonId: String, isLegendary: Boolean = false): String =
        "lesson/$lessonId?legendary=$isLegendary"
}

private data class TopNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun FluentPathAppRoot(
    appContainer: AppContainer,
    rootState: AppRootUiState
) {
    if (!rootState.isInitialized) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()
    val startDestination = if (rootState.userStats.placementCompleted) {
        Routes.ROADMAP
    } else {
        Routes.PLACEMENT
    }

    val dueCards by appContainer.repository
        .observeDueVocabCards()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val mistakeCount by appContainer.repository
        .unresolvedMistakeCount
        .collectAsStateWithLifecycle(initialValue = 0)
    val quests by appContainer.repository
        .dailyQuests
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val claimableQuests = quests.count { !it.isClaimed && it.currentCount >= it.targetCount }

    val topDestinations = listOf(
        TopNavItem(
            route = Routes.ROADMAP,
            label = "Learn",
            selectedIcon = Icons.Rounded.Explore,
            unselectedIcon = Icons.Outlined.Explore
        ),
        TopNavItem(
            route = Routes.PRACTICE,
            label = "Practice",
            selectedIcon = Icons.Rounded.FitnessCenter,
            unselectedIcon = Icons.Outlined.FitnessCenter,
            badgeCount = dueCards.size + mistakeCount
        ),
        TopNavItem(
            route = Routes.QUESTS,
            label = "Quests",
            selectedIcon = Icons.Rounded.EmojiEvents,
            unselectedIcon = Icons.Outlined.EmojiEvents,
            badgeCount = claimableQuests
        ),
        TopNavItem(
            route = Routes.LEAGUES,
            label = "Leagues",
            selectedIcon = Icons.Rounded.Leaderboard,
            unselectedIcon = Icons.Outlined.Leaderboard
        ),
        TopNavItem(
            route = Routes.PROFILE,
            label = "Profile",
            selectedIcon = Icons.Rounded.Person,
            unselectedIcon = Icons.Outlined.Person
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopChrome = currentRoute in topDestinations.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showTopChrome && !useNavRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        topDestinations.forEach { item ->
                            val selected = navBackStackEntry?.destination?.hierarchy?.any {
                                it.route == item.route
                            } == true
                            NavigationBarItem(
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
                                icon = { NavItemIcon(item = item, selected = selected) },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopChrome && useNavRail) {
                    NavigationRail(modifier = Modifier.statusBarsPadding()) {
                        topDestinations.forEach { item ->
                            val selected = navBackStackEntry?.destination?.hierarchy?.any {
                                it.route == item.route
                            } == true
                            NavigationRailItem(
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
                                icon = { NavItemIcon(item = item, selected = selected) },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("rail_${item.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .then(if (showTopChrome) Modifier.statusBarsPadding() else Modifier)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = startDestination
                    ) {
                        composable(Routes.PLACEMENT) {
                            val vm: PlacementViewModel = viewModel(
                                factory = PlacementViewModel.factory(appContainer.repository)
                            )
                            PlacementTestScreen(
                                viewModel = vm,
                                onCompleted = {
                                    navController.navigate(Routes.ROADMAP) {
                                        popUpTo(Routes.PLACEMENT) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.ROADMAP) {
                            val vm: RoadmapViewModel = viewModel(
                                factory = RoadmapViewModel.factory(
                                    repository = appContainer.repository,
                                    ttsManager = appContainer.ttsManager
                                )
                            )
                            RoadmapScreen(
                                viewModel = vm,
                                onStartLesson = { lessonId, isLegendary ->
                                    navController.navigate(Routes.lesson(lessonId, isLegendary))
                                },
                                onPracticeToEarnHearts = {
                                    navController.navigate(Routes.PRACTICE) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(Routes.PRACTICE) {
                            val hubVm: PracticeHubViewModel = viewModel(
                                factory = PracticeHubViewModel.factory(
                                    repository = appContainer.repository,
                                    ttsManager = appContainer.ttsManager
                                )
                            )
                            val flashcardsVm: FlashcardsViewModel = viewModel(
                                factory = FlashcardsViewModel.factory(
                                    repository = appContainer.repository,
                                    ttsManager = appContainer.ttsManager
                                )
                            )
                            val mistakeVm: MistakeVaultViewModel = viewModel(
                                factory = MistakeVaultViewModel.factory(
                                    repository = appContainer.repository,
                                    ttsManager = appContainer.ttsManager
                                )
                            )
                            PracticeHubScreen(
                                hubViewModel = hubVm,
                                flashcardsViewModel = flashcardsVm,
                                mistakeVaultViewModel = mistakeVm
                            )
                        }

                        composable(Routes.QUESTS) {
                            val vm: QuestsViewModel = viewModel(
                                factory = QuestsViewModel.factory(appContainer.repository)
                            )
                            QuestsScreen(viewModel = vm)
                        }

                        composable(Routes.LEAGUES) {
                            val vm: LeaguesViewModel = viewModel(
                                factory = LeaguesViewModel.factory(appContainer.repository)
                            )
                            LeaguesScreen(viewModel = vm)
                        }

                        composable(Routes.PROFILE) {
                            val vm: ProfileViewModel = viewModel(
                                factory = ProfileViewModel.factory(
                                    repository = appContainer.repository,
                                    ttsManager = appContainer.ttsManager
                                )
                            )
                            ProfileScreen(
                                viewModel = vm,
                                onRetakePlacement = {
                                    navController.navigate(Routes.PLACEMENT) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(
                            route = Routes.LESSON,
                            arguments = listOf(
                                navArgument("lessonId") { type = NavType.StringType },
                                navArgument("isLegendary") {
                                    type = NavType.BoolType
                                    defaultValue = false
                                }
                            )
                        ) { backStackEntry ->
                            val lessonId = backStackEntry.arguments?.getString("lessonId").orEmpty()
                            val isLegendary = backStackEntry.arguments?.getBoolean("isLegendary") ?: false
                            val vm: LessonViewModel = viewModel(
                                factory = LessonViewModel.factory(
                                    lessonId = lessonId,
                                    isLegendary = isLegendary,
                                    repository = appContainer.repository,
                                    ttsManager = appContainer.ttsManager,
                                    speechManager = appContainer.speechToTextManager
                                )
                            )
                            LessonPlayerScreen(
                                viewModel = vm,
                                onClose = { navController.popBackStack() },
                                onPracticeToEarnHearts = {
                                    navController.navigate(Routes.PRACTICE) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItemIcon(
    item: TopNavItem,
    selected: Boolean
) {
    val iconVector = if (selected) item.selectedIcon else item.unselectedIcon
    if (item.badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(if (item.badgeCount > 99) "99+" else "${item.badgeCount}")
                }
            }
        ) {
            Icon(imageVector = iconVector, contentDescription = item.label)
        }
    } else {
        Icon(imageVector = iconVector, contentDescription = item.label)
    }
}
