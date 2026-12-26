package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.PawfectAppShell
import com.example.ui.theme.PawfectMatchTheme
import com.example.ui.viewmodel.BreedsViewModel
import com.example.ui.viewmodel.FavoritesViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.PawfectViewModelFactory
import com.example.ui.viewmodel.ProfileViewModel
import com.example.ui.viewmodel.QuestionnaireViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as PawfectMatchApp).container
        val factory = PawfectViewModelFactory(appContainer)

        setContent {
            val mainViewModel: MainViewModel = viewModel(factory = factory)
            val breedsViewModel: BreedsViewModel = viewModel(factory = factory)
            val questionnaireViewModel: QuestionnaireViewModel = viewModel(factory = factory)
            val favoritesViewModel: FavoritesViewModel = viewModel(factory = factory)
            val profileViewModel: ProfileViewModel = viewModel(factory = factory)

            val rootState by mainViewModel.rootState.collectAsStateWithLifecycle()

            PawfectMatchTheme(themeMode = rootState.preferences.themeMode) {
                PawfectAppShell(
                    mainViewModel = mainViewModel,
                    breedsViewModel = breedsViewModel,
                    questionnaireViewModel = questionnaireViewModel,
                    favoritesViewModel = favoritesViewModel,
                    profileViewModel = profileViewModel
                )
            }
        }
    }
}
