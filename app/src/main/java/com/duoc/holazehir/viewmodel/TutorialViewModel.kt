package com.duoc.holazehir.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.holazehir.R
import com.duoc.holazehir.data.remote.RetrofitClient
import com.duoc.holazehir.data.remote.TraduccionApi
import com.duoc.holazehir.model.Actividad
import com.duoc.holazehir.model.TutorialUiState
import com.duoc.holazehir.model.actividadesTutorial
import com.duoc.holazehir.utils.Idioma
import com.duoc.holazehir.utils.IdiomaApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

// Un mismo ViewModel sirve para cualquier nivel: recibe el título y sus actividades.
// idioma: se consulta en cada acción (no se guarda) porque el usuario puede cambiarlo.
class TutorialViewModel(
    @StringRes private val titulo: Int = R.string.nivel1_tutorial,
    private val actividades: List<Actividad> = actividadesTutorial,
    private val api: TraduccionApi = RetrofitClient.traduccionApi,
    private val idioma: () -> Idioma = { IdiomaApp.efectivo() }
) : ViewModel() {

    private val _estado = MutableStateFlow(estadoInicial())
    val estado: StateFlow<TutorialUiState> = _estado

    fun onPalabraChange(valor: String) {
        _estado.update {
            it.copy(
                palabra = valor,
                mensajeFeedback = null,
                esCorrecto = null
            )
        }
    }

    fun comprobar() {
        val estadoActual = _estado.value
        val palabraIngresada = estadoActual.palabra.trim()
        val respuestas = estadoActual.actividadActual.respuestasAceptadas(idioma())

        if (respuestas.any { normalizar(it) == normalizar(palabraIngresada) }) {
            _estado.update {
                it.copy(
                    mensajeFeedback = if (it.esUltimaActividad) {
                        R.string.tutorial_completado
                    } else {
                        R.string.tutorial_correcto
                    },
                    esCorrecto = true
                )
            }
        } else {
            _estado.update {
                it.copy(
                    mensajeFeedback = R.string.tutorial_incorrecto,
                    esCorrecto = false
                )
            }
        }
    }

    fun siguiente() {
        _estado.update {
            if (it.esUltimaActividad) it
            else it.copy(
                indiceActual = it.indiceActual + 1,
                palabra = "",
                mensajeFeedback = null,
                esCorrecto = null,
                pista = null,
                errorAyuda = null
            )
        }
    }

    // Consulta la API de traducción con la palabra de la actividad actual:
    // - App en español: español -> turco (consultaEs, ej. "Casa" -> "Ev")
    // - App en turco:   turco -> español ("bir <palabra>", ej. "bir ev" -> "una casa";
    //   la palabra sola a veces se traduce mal: "ev" -> "RESIDENCIA")
    // Solo descuenta un comodín si la consulta funciona.
    fun pedirAyuda() {
        val estadoActual = _estado.value
        if (!estadoActual.puedePedirAyuda) return

        val indice = estadoActual.indiceActual
        val actividad = estadoActual.actividadActual
        val idiomaApp = idioma()
        val (consulta, idiomas) = when (idiomaApp) {
            Idioma.ES -> actividad.consultaEs to "es|tr"
            Idioma.TR -> "bir ${actividad.palabraTr.lowercase(Locale.forLanguageTag("tr"))}" to "tr|es"
        }
        _estado.update { it.copy(cargandoAyuda = true, errorAyuda = null) }

        viewModelScope.launch {
            val traduccion = try {
                val respuesta = api.traducir(texto = consulta, idiomas = idiomas)
                respuesta.responseData?.translatedText
                    ?.takeIf { respuesta.responseStatus == "200" && respuesta.quotaFinished != true }
                    // En turco la API responde con artículo ("una casa"); se deja solo la palabra
                    ?.let { if (idiomaApp == Idioma.TR) quitarArticulo(it) else it }
                    ?.takeIf { it.isNotBlank() }
            } catch (e: Exception) {
                null
            }

            _estado.update {
                when {
                    // El usuario cambió de actividad mientras se cargaba: se descarta
                    it.indiceActual != indice -> it.copy(cargandoAyuda = false)
                    traduccion != null -> it.copy(
                        cargandoAyuda = false,
                        pista = traduccion,
                        comodines = it.comodines - 1
                    )
                    else -> it.copy(
                        cargandoAyuda = false,
                        errorAyuda = R.string.tutorial_error_ayuda
                    )
                }
            }
        }
    }

    fun reiniciar() {
        _estado.value = estadoInicial()
    }

    private fun estadoInicial() = TutorialUiState(titulo = titulo, actividades = actividades)

    // Ignora mayúsculas, letras turcas y tildes del español,
    // para aceptar p. ej. "kopek" como "köpek" o "elefánte" como "elefante"
    private fun normalizar(texto: String): String =
        texto
            .replace('İ', 'i')
            .replace('I', 'i')
            .lowercase()
            .map { letrasTurcas[it] ?: it }
            .joinToString("")

    // "una casa" -> "casa", "un coche" -> "coche" (solo si hay algo después del artículo)
    private fun quitarArticulo(texto: String): String {
        val palabras = texto.trim().split(Regex("\\s+"))
        return if (palabras.size > 1 && palabras.first().lowercase() in articulosEs) {
            palabras.drop(1).joinToString(" ")
        } else {
            texto.trim()
        }
    }

    private companion object {
        val articulosEs = setOf("un", "una", "unos", "unas", "el", "la", "los", "las")

        val letrasTurcas = mapOf(
            'ö' to 'o', 'ü' to 'u', 'ş' to 's',
            'ç' to 'c', 'ğ' to 'g', 'ı' to 'i',
            'á' to 'a', 'é' to 'e', 'í' to 'i', 'ó' to 'o', 'ú' to 'u'
        )
    }
}
