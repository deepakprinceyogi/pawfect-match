package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.ui.graphics.vector.ImageVector

object PawfectRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val BREEDS = "breeds"
    const val BREED_DETAIL = "breed_detail/{breedId}"
    const val QUESTIONNAIRE = "questionnaire"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"

    fun breedDetailRoute(breedId: String): String = "breed_detail/$breedId"
}

enum class BottomNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(
        route = PawfectRoutes.HOME,
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    BREEDS(
        route = PawfectRoutes.BREEDS,
        label = "Breeds",
        selectedIcon = Icons.Rounded.Pets,
        unselectedIcon = Icons.Outlined.Pets,
        testTag = "nav_breeds"
    ),
    ASSESS(
        route = PawfectRoutes.QUESTIONNAIRE,
        label = "Assess",
        selectedIcon = Icons.Rounded.Checklist,
        unselectedIcon = Icons.Outlined.Checklist,
        testTag = "nav_assess"
    ),
    FAVORITES(
        route = PawfectRoutes.FAVORITES,
        label = "Saved",
        selectedIcon = Icons.Rounded.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_favorites"
    ),
    PROFILE(
        route = PawfectRoutes.PROFILE,
        label = "Profile",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile"
    )
}
