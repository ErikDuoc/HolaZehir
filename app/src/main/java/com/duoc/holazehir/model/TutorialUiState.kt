package com.duoc.holazehir.model

import androidx.annotation.DrawableRes
import com.duoc.holazehir.R

// Una actividad del tutorial: "¿Cómo se escribe <objeto> en turco?"
data class Actividad(
    val objeto: String,
    val respuesta: String,
    @DrawableRes val imagenRes: Int
)

val actividadesTutorial = listOf(
    Actividad(objeto = "Auto", respuesta = "araba", imagenRes = R.drawable.auto),
    Actividad(objeto = "Casa", respuesta = "ev", imagenRes = R.drawable.casa),
    Actividad(objeto = "Libro", respuesta = "kitap", imagenRes = R.drawable.libro)
)

// Modelo principal que representa el estado del tutorial
data class TutorialUiState(
    val actividades: List<Actividad> = actividadesTutorial,
    val indiceActual: Int = 0,
    val palabra: String = "",
    val mensajeFeedback: String? = null,
    val esCorrecto: Boolean? = null
) {
    val actividadActual: Actividad get() = actividades[indiceActual]
    val esUltimaActividad: Boolean get() = indiceActual == actividades.lastIndex
    val completado: Boolean get() = esUltimaActividad && esCorrecto == true
}
