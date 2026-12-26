package com.example.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.BreedDetailScreen
import com.example.ui.screens.BreedExplorerScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.QuestionnaireScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.viewmodel.BreedsViewModel
import com.example.ui.viewmodel.FavoritesViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ProfileViewModel
import com.example.ui.viewmodel.QuestionnaireViewModel

@Composable
fun PawfectAppShell(
    mainViewModel: MainViewModel,
    breedsViewModel: BreedsViewModel,
    questionnaireViewModel: QuestionnaireViewModel,
    favoritesViewModel: FavoritesViewModel,
    profileViewModel: ProfileViewModel,
    navController: NavHostController = rememberNavController()
) {
    val rootState by mainViewModel.rootState.collectAsStateWithLifecycle()
    val breedsState by breedsViewModel.uiState.collectAsStateWithLifecycle()
    val questionnaireState by questionnaireViewModel.uiState.collectAsStateWithLifecycle()
    val favoritesState by favoritesViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showChrome = currentRoute in BottomNavDestination.entries.map { it.route }

    val navigateToTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        if (showChrome && useNavRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    windowInsets = WindowInsets.safeDrawing
                ) {
                    BottomNavDestination.entries.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTopLevel(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .statusBarsPadding()
                ) {
                    PawfectNavHost(
                        navController = navController,
                        rootReady = rootState.isReady,
                        hasCompletedOnboarding = rootState.preferences.hasCompletedOnboarding,
                        displayName = rootState.preferences.displayName,
                        breedsState = breedsState,
                        questionnaireState = questionnaireState,
                        favoritesState = favoritesState,
                        profileState = profileState,
                        mainViewModel = mainViewModel,
                        breedsViewModel = breedsViewModel,
                        questionnaireViewModel = questionnaireViewModel,
                        favoritesViewModel = favoritesViewModel,
                        profileViewModel = profileViewModel,
                        navigateToTopLevel = navigateToTopLevel
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.navigationBars,
                bottomBar = {
                    if (showChrome) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            tonalElevation = 4.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            BottomNavDestination.entries.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                val contentModifier = if (showChrome) {
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                } else {
                    Modifier.fillMaxSize()
                }
                Box(modifier = contentModifier) {
                    PawfectNavHost(
                        navController = navController,
                        rootReady = rootState.isReady,
                        hasCompletedOnboarding = rootState.preferences.hasCompletedOnboarding,
                        displayName = rootState.preferences.displayName,
                        breedsState = breedsState,
                        questionnaireState = questionnaireState,
                        favoritesState = favoritesState,
                        profileState = profileState,
                        mainViewModel = mainViewModel,
                        breedsViewModel = breedsViewModel,
                        questionnaireViewModel = questionnaireViewModel,
                        favoritesViewModel = favoritesViewModel,
                        profileViewModel = profileViewModel,
                        navigateToTopLevel = navigateToTopLevel
                    )
                }
            }
        }
    }
}

@Composable
private fun PawfectNavHost(
    navController: NavHostController,
    rootReady: Boolean,
    hasCompletedOnboarding: Boolean,
    displayName: String,
    breedsState: com.example.ui.viewmodel.BreedsUiState,
    questionnaireState: com.example.ui.viewmodel.QuestionnaireUiState,
    favoritesState: com.example.ui.viewmodel.FavoritesUiState,
    profileState: com.example.ui.viewmodel.ProfileUiState,
    mainViewModel: MainViewModel,
    breedsViewModel: BreedsViewModel,
    questionnaireViewModel: QuestionnaireViewModel,
    favoritesViewModel: FavoritesViewModel,
    profileViewModel: ProfileViewModel,
    navigateToTopLevel: (String) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = PawfectRoutes.SPLASH,
        enterTransition = { fadeIn(tween(220)) },
        exitTransition = { fadeOut(tween(180)) }
    ) {
        composable(PawfectRoutes.SPLASH) {
            SplashScreen(
                isAppReady = rootReady,
                hasCompletedOnboarding = hasCompletedOnboarding,
                onNavigateToOnboarding = {
                    navController.navigate(PawfectRoutes.ONBOARDING) {
                        popUpTo(PawfectRoutes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(PawfectRoutes.HOME) {
                        popUpTo(PawfectRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(PawfectRoutes.ONBOARDING) {
            OnboardingScreen(
                onStartMatching = {
                    mainViewModel.completeOnboarding()
                    navController.navigate(PawfectRoutes.HOME) {
                        popUpTo(PawfectRoutes.ONBOARDING) { inclusive = true }
                    }
                    navController.navigate(PawfectRoutes.QUESTIONNAIRE)
                },
                onExploreBreeds = {
                    mainViewModel.completeOnboarding()
                    navController.navigate(PawfectRoutes.HOME) {
                        popUpTo(PawfectRoutes.ONBOARDING) { inclusive = true }
                    }
                    navController.navigate(PawfectRoutes.BREEDS)
                }
            )
        }

        composable(PawfectRoutes.HOME) {
            val spotlightBreeds = breedsState.allBreeds.filter { it.imageResName != null }
            HomeScreen(
                displayName = displayName,
                answeredCount = questionnaireState.answeredCount,
                totalQuestions = questionnaireState.totalQuestions.coerceAtLeast(20),
                assessmentCompleted = questionnaireState.isCompleted,
                breedCount = breedsState.allBreeds.size,
                favoriteCount = breedsState.favoriteIds.size,
                spotlightBreeds = spotlightBreeds.ifEmpty { breedsState.allBreeds.take(4) },
                favoriteIds = breedsState.favoriteIds,
                onStartAssessment = { navigateToTopLevel(PawfectRoutes.QUESTIONNAIRE) },
                onExploreBreeds = { navigateToTopLevel(PawfectRoutes.BREEDS) },
                onOpenFavorites = { navigateToTopLevel(PawfectRoutes.FAVORITES) },
                onOpenBreedDetail = { id ->
                    navController.navigate(PawfectRoutes.breedDetailRoute(id))
                },
                onToggleFavorite = { id -> breedsViewModel.toggleFavorite(id) }
            )
        }

        composable(PawfectRoutes.BREEDS) {
            BreedExplorerScreen(
                uiState = breedsState,
                onSearchQueryChange = breedsViewModel::onSearchQueryChange,
                onCategorySelected = breedsViewModel::onCategorySelected,
                onSizeSelected = breedsViewModel::onSizeSelected,
                onClearFilters = breedsViewModel::clearFilters,
                onOpenBreedDetail = { id ->
                    navController.navigate(PawfectRoutes.breedDetailRoute(id))
                },
                onToggleFavorite = breedsViewModel::toggleFavorite
            )
        }

        composable(
            route = PawfectRoutes.BREED_DETAIL,
            arguments = listOf(navArgument("breedId") { type = NavType.StringType })
        ) { backStackEntry ->
            val breedId = backStackEntry.arguments?.getString("breedId")
            val breed = breedsState.allBreeds.find { it.id == breedId }
            BreedDetailScreen(
                breed = breed,
                isFavorite = breedId != null && breedId in breedsState.favoriteIds,
                useImperial = breedsState.useImperial,
                onBack = { navController.popBackStack() },
                onToggleFavorite = {
                    if (breedId != null) breedsViewModel.toggleFavorite(breedId)
                }
            )
        }

        composable(PawfectRoutes.QUESTIONNAIRE) {
            QuestionnaireScreen(
                uiState = questionnaireState,
                onSelectOption = questionnaireViewModel::selectOption,
                onContinue = questionnaireViewModel::continueToNext,
                onBack = { questionnaireViewModel.goBack() },
                onJumpToQuestion = questionnaireViewModel::jumpToQuestion,
                onOpenSummary = questionnaireViewModel::openSummary,
                onRestart = questionnaireViewModel::restartAssessment,
                onExploreBreeds = { navigateToTopLevel(PawfectRoutes.BREEDS) }
            )
        }

        composable(PawfectRoutes.FAVORITES) {
            FavoritesScreen(
                uiState = favoritesState,
                onSortChange = favoritesViewModel::setSort,
                onOpenBreedDetail = { id ->
                    navController.navigate(PawfectRoutes.breedDetailRoute(id))
                },
                onRemoveFavorite = favoritesViewModel::removeFavorite,
                onRestoreFavorite = favoritesViewModel::restoreFavorite,
                onExploreBreeds = { navigateToTopLevel(PawfectRoutes.BREEDS) }
            )
        }

        composable(PawfectRoutes.PROFILE) {
            ProfileSettingsScreen(
                uiState = profileState,
                totalQuestions = questionnaireState.totalQuestions.coerceAtLeast(20),
                onUpdateProfile = profileViewModel::updateProfile,
                onThemeModeChange = profileViewModel::updateThemeMode,
                onUnitSystemChange = profileViewModel::updateUnitSystem,
                onOpenAssessment = { navigateToTopLevel(PawfectRoutes.QUESTIONNAIRE) },
                onClearAnswers = {
                    profileViewModel.clearAssessmentAnswers()
                    questionnaireViewModel.restartAssessment()
                },
                onReplayOnboarding = {
                    profileViewModel.replayOnboarding()
                    navController.navigate(PawfectRoutes.ONBOARDING) {
                        popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                    }
                }
            )
        }
    }
}
