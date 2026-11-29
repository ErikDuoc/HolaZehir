package com.duoc.holazehir.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.duoc.holazehir.R
import com.duoc.holazehir.utils.Idioma

// Una actividad del tutorial, con la palabra en ambos idiomas.
// - En español: "¿Cómo se escribe 'Auto' en turco?"  -> se responde palabraTr
// - En turco:   "'Araba' İspanyolca nasıl yazılır?"  -> se responde palabraEs (o un sinónimo)
// consultaEs: texto que se envía a la API (es|tr) cuando la palabra sola se traduce mal.
// En turco la consulta es "bir <palabraTr>" (ej. "bir ev" -> "una casa"), ver TutorialViewModel.
data class Actividad(
    val palabraEs: String,
    val palabraTr: String,
    @DrawableRes val imagenRes: Int,
    val consultaEs: String = palabraEs,
    val sinonimosEs: List<String> = emptyList()
) {
    // Palabra que se muestra en la pregunta
    fun palabraMostrada(idioma: Idioma) = if (idioma == Idioma.TR) palabraTr else palabraEs

    // Respuestas que se aceptan como correctas
    fun respuestasAceptadas(idioma: Idioma) =
        if (idioma == Idioma.TR) listOf(palabraEs) + sinonimosEs else listOf(palabraTr)
}

val actividadesTutorial = listOf(
    // "Auto" solo se traduce como "otomatik"; "el auto" devuelve "araba"
    Actividad(
        palabraEs = "Auto", palabraTr = "Araba", imagenRes = R.drawable.auto,
        consultaEs = "el auto", sinonimosEs = listOf("coche", "carro")
    ),
    Actividad(palabraEs = "Casa", palabraTr = "Ev", imagenRes = R.drawable.casa),
    Actividad(palabraEs = "Libro", palabraTr = "Kitap", imagenRes = R.drawable.libro)
)

val actividadesAnimales = listOf(
    Actividad(palabraEs = "Perro", palabraTr = "Köpek", imagenRes = R.drawable.auto),
    Actividad(palabraEs = "Gato", palabraTr = "Kedi", imagenRes = R.drawable.auto),
    Actividad(palabraEs = "Elefante", palabraTr = "Fil", imagenRes = R.drawable.auto)
)

const val COMODINES_POR_NIVEL = 2

// Modelo principal que representa el estado del tutorial.
// Los textos se guardan como IDs de recursos (@StringRes) y la pantalla los traduce
// con stringResource(), así cambian solos según el idioma de la app.
data class TutorialUiState(
    @StringRes val titulo: Int = R.string.nivel1_tutorial,
    val actividades: List<Actividad> = actividadesTutorial,
    val indiceActual: Int = 0,
    val palabra: String = "",
    @StringRes val mensajeFeedback: Int? = null,
    val esCorrecto: Boolean? = null,
    // Ayuda (comodines por nivel)
    val comodines: Int = COMODINES_POR_NIVEL,
    val pista: String? = null,
    val cargandoAyuda: Boolean = false,
    @StringRes val errorAyuda: Int? = null
) {
    // Se puede pedir ayuda si quedan comodines y aún no hay pista para esta actividad
    val puedePedirAyuda: Boolean
        get() = comodines > 0 && pista == null && !cargandoAyuda && esCorrecto != true

    val actividadActual: Actividad get() = actividades[indiceActual]
    val esUltimaActividad: Boolean get() = indiceActual == actividades.lastIndex
    val completado: Boolean get() = esUltimaActividad && esCorrecto == true
}
