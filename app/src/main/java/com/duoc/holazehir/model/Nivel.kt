package com.duoc.holazehir.model

import androidx.annotation.DrawableRes
import com.duoc.holazehir.R
import com.duoc.holazehir.navigation.Screen

// Un nivel que se muestra en el slider del HomeScreen.
data class Nivel(
    val titulo: String,
    @DrawableRes val imagenRes: Int,
    val destino: Screen?
)

val nivelesHome: List<Nivel> get() = listOf(
    Nivel(titulo = "Nivel 1: Objetos", imagenRes = R.drawable.lesson1, destino = Screen.Tutorial),
    Nivel(titulo = "Nivel 2: Animales", imagenRes = R.drawable.lesson2, destino = Screen.TutorialAnimales),
    Nivel(titulo = "Nivel 3: Comidas (próximante)", imagenRes = R.drawable.lesson3, destino = null)
)
