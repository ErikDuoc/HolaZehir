package com.duoc.holazehir.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.duoc.holazehir.R
import com.duoc.holazehir.model.actividadesAnimales
import com.duoc.holazehir.utils.IdiomaApp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.duoc.holazehir.ui.screens.HomeScreen
import com.duoc.holazehir.ui.screens.LandingScreen
import com.duoc.holazehir.ui.screens.ProfileScreen
import com.duoc.holazehir.ui.screens.RegistroScreen
import com.duoc.holazehir.ui.screens.SettingsScreen
import com.duoc.holazehir.ui.screens.TutorialScreen
import com.duoc.holazehir.ui.theme.MiAppTheme
import com.duoc.holazehir.viewmodel.MainViewModel
import com.duoc.holazehir.viewmodel.TutorialViewModel
import com.duoc.holazehir.viewmodel.UsuarioViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppNavigation() {
    MiAppTheme {
        val viewModel: MainViewModel = viewModel()
        val usuarioViewModel: UsuarioViewModel = viewModel()
        val tutorialViewModel: TutorialViewModel = viewModel()
        // Cada nivel tiene su propio ViewModel (key distinta) para no mezclar el progreso
        val tutorialAnimalesViewModel: TutorialViewModel = viewModel(
            key = "tutorial_animales",
            factory = viewModelFactory {
                initializer {
                    TutorialViewModel(
                        titulo = R.string.nivel2_tutorial,
                        actividades = actividadesAnimales
                    )
                }
            }
        )
        val navController = rememberNavController()

        val isLoading by usuarioViewModel.isLoading.collectAsState()
        val userData by usuarioViewModel.userData.collectAsState()

        // Escuchar eventos de navegación centralizados de MainViewModel
        LaunchedEffect(key1 = Unit) {
            viewModel.navigationEvents.collectLatest { event ->
                when (event) {
                    is NavigationEvent.NavigateTo -> {
                        navController.navigate(route = event.route.route) {
                            event.popupToRoute?.let {
                                popUpTo(route = it.route) {
                                    inclusive = event.inclusive
                                }
                            }
                            launchSingleTop = event.singleTop
                            restoreState = true
                        }
                    }
                    is NavigationEvent.PopBackStack -> navController.popBackStack()
                    is NavigationEvent.NavigateUp -> navController.navigateUp()
                }
            }
        }

        // Layout base con NavHost y transiciones animadas
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                NavHost(
                    navController = navController,
                    startDestination = if (userData != null) Screen.Home.route else Screen.Landing.route,
                    modifier = Modifier.padding(paddingValues = innerPadding),
                    // 1. Animación al ENTRAR a una pantalla nueva (se desplaza de derecha a izquierda)
                    enterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(400)
                        ) + fadeIn(animationSpec = tween(400))
                    },
                    // 2. Animación de la pantalla que SALE (se desvanece suavemente hacia la izquierda)
                    exitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(400)
                        ) + fadeOut(animationSpec = tween(400))
                    },
                    // 3. Animación al VOLVER ATRÁS (la pantalla anterior entra desplazándose de izquierda a derecha)
                    popEnterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(400)
                        ) + fadeIn(animationSpec = tween(400))
                    },
                    // 4. Animación de la pantalla actual al VOLVER ATRÁS (sale hacia la derecha)
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(400)
                        ) + fadeOut(animationSpec = tween(400))
                    }
                ) {
                    composable(route = Screen.Landing.route) {
                        LandingScreen(
                            navController = navController,
                            viewModel = viewModel,
                            onIdiomaSeleccionado = { idioma ->
                                // Los tutoriales empiezan de cero en el nuevo idioma
                                tutorialViewModel.reiniciar()
                                tutorialAnimalesViewModel.reiniciar()
                                IdiomaApp.cambiar(idioma)
                            }
                        )
                    }
                    composable(route = Screen.Home.route) {
                        HomeScreen(navController = navController, viewModel = viewModel)
                    }
                    composable(route = Screen.Profile.route) {
                        ProfileScreen(navController = navController, viewModel = viewModel, usuarioViewModel = usuarioViewModel)
                    }
                    composable(route = Screen.Settings.route) {
                        SettingsScreen(navController = navController, viewModel = viewModel)
                    }
                    composable(route = Screen.Registro.route) {
                        RegistroScreen(navController = navController, viewModel = usuarioViewModel)
                    }
                    composable(route = Screen.Tutorial.route) {
                        TutorialScreen(
                            navController = navController,
                            viewModel = viewModel,
                            tutorialViewModel = tutorialViewModel
                        )
                    }
                    composable(route = Screen.TutorialAnimales.route) {
                        TutorialScreen(
                            navController = navController,
                            viewModel = viewModel,
                            tutorialViewModel = tutorialAnimalesViewModel
                        )
                    }
                }
            }
        }
    }
}
