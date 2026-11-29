package com.duoc.holazehir.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.duoc.holazehir.R
import com.duoc.holazehir.navigation.Screen

// Un nivel que se muestra en el slider del HomeScreen.
// destino = null significa que el nivel aún no está disponible.
data class Nivel(
    @StringRes val titulo: Int,
    @DrawableRes val imagenRes: Int,
    val destino: Screen?
)

// Getter en vez de valor fijo: si falla (p. ej. el preview tiene recursos desactualizados)
// el error real se ve en cada intento y la clase no queda "rota" para el preview
val nivelesHome: List<Nivel> get() = listOf(
    Nivel(titulo = R.string.nivel1_home, imagenRes = R.drawable.lesson1, destino = Screen.Tutorial),
    Nivel(titulo = R.string.nivel2_home, imagenRes = R.drawable.lesson2, destino = Screen.TutorialAnimales),
    Nivel(titulo = R.string.nivel3_home, imagenRes = R.drawable.lesson3, destino = null)
)
