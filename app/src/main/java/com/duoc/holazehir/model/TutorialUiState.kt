package com.duoc.holazehir.model

import androidx.annotation.DrawableRes
import com.duoc.holazehir.R

// Una actividad del tutorial: "¿Cómo se escribe <objeto> en turco?"
// consultaAyuda: texto que se envía a la API de traducción para el botón "Ayuda".
// Por defecto es el objeto; se cambia cuando la API traduce mal la palabra sola.
data class Actividad(
    val objeto: String,
    val respuesta: String,
    @DrawableRes val imagenRes: Int,
    val consultaAyuda: String = objeto
)

val actividadesTutorial = listOf(
    // "Auto" solo se traduce como "otomatik"; "el auto" devuelve "araba"
    Actividad(objeto = "Auto", respuesta = "araba", imagenRes = R.drawable.auto, consultaAyuda = "el auto"),
    Actividad(objeto = "Casa", respuesta = "ev", imagenRes = R.drawable.casa),
    Actividad(objeto = "Libro", respuesta = "kitap", imagenRes = R.drawable.libro)
)

val actividadesAnimales = listOf(
    Actividad(objeto = "Perro", respuesta = "köpek", imagenRes = R.drawable.perro),
    Actividad(objeto = "Gato", respuesta = "kedi", imagenRes = R.drawable.gato),
    Actividad(objeto = "Elefante", respuesta = "fil", imagenRes = R.drawable.elefante)
)

const val COMODINES_POR_NIVEL = 2

// Modelo principal que representa el estado del tutorial
data class TutorialUiState(
    val titulo: String = "Nivel 1: Objetos en Turco",
    val actividades: List<Actividad> = actividadesTutorial,
    val indiceActual: Int = 0,
    val palabra: String = "",
    val mensajeFeedback: String? = null,
    val esCorrecto: Boolean? = null,
    // Ayuda (comodines por nivel)
    val comodines: Int = COMODINES_POR_NIVEL,
    val pista: String? = null,
    val cargandoAyuda: Boolean = false,
    val errorAyuda: String? = null
) {
    // Se puede pedir ayuda si quedan comodines y aún no hay pista para esta actividad
    val puedePedirAyuda: Boolean
        get() = comodines > 0 && pista == null && !cargandoAyuda && esCorrecto != true

    val actividadActual: Actividad get() = actividades[indiceActual]
    val esUltimaActividad: Boolean get() = indiceActual == actividades.lastIndex
    val completado: Boolean get() = esUltimaActividad && esCorrecto == true
}
