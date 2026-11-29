package com.duoc.holazehir.utils

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

enum class Idioma(val codigo: String) {
    ES("es"),
    TR("tr")
}

// Maneja el idioma de la app con la API de idioma por app de AppCompat.
// Al cambiarlo, Android recrea la Activity con los textos de values/ o values-tr/
// y AppCompat lo recuerda entre reinicios (autoStoreLocales en el manifest).
object IdiomaApp {

    // Idioma elegido explícitamente por el usuario, o null si todavía no elige
    fun seleccionado(): Idioma? {
        val locale = AppCompatDelegate.getApplicationLocales()[0] ?: return null
        return desdeCodigo(locale.language)
    }

    // Idioma en que se muestra la app: el elegido o, si no hay, el del dispositivo
    fun efectivo(): Idioma = seleccionado() ?: desdeCodigo(Locale.getDefault().language)

    fun cambiar(idioma: Idioma) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(idioma.codigo))
    }

    // Cualquier idioma distinto de turco usa los textos por defecto (español)
    private fun desdeCodigo(codigo: String): Idioma =
        if (codigo == Idioma.TR.codigo) Idioma.TR else Idioma.ES
}
