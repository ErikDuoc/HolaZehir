package com.duoc.holazehir.navigation

import androidx.annotation.StringRes
import com.duoc.holazehir.R

// Sealed class para definir rutas tipo-safe en la navegación.
// nombre: ID del texto que se muestra en la barra de navegación (null = no aparece en ella)
sealed class Screen(val route: String, @StringRes val nombre: Int? = null) {

    // Rutas simples (sin argumentos): Usamos 'data object'
    data object Home : Screen(route = "home_page", nombre = R.string.nav_inicio)
    data object Profile : Screen(route = "profile_page", nombre = R.string.nav_perfil)
    data object Landing : Screen(route = "landing_page")
    data object Settings : Screen(route = "settings_page", nombre = R.string.nav_configuracion)
    data object Registro : Screen(route = "registro")

    data object Tutorial : Screen(route = "tutorial_page")
    data object TutorialAnimales : Screen(route = "tutorial_animales_page")
}
