package com.duoc.holazehir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.holazehir.data.remote.RetrofitClient
import com.duoc.holazehir.data.remote.TraduccionApi
import com.duoc.holazehir.model.Actividad
import com.duoc.holazehir.model.TutorialUiState
import com.duoc.holazehir.model.actividadesTutorial
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Un mismo ViewModel sirve para cualquier nivel: recibe el título y sus actividades
class TutorialViewModel(
    private val titulo: String = "Nivel 1: Objetos en Turco",
    private val actividades: List<Actividad> = actividadesTutorial,
    private val api: TraduccionApi = RetrofitClient.traduccionApi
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
        val respuesta = estadoActual.actividadActual.respuesta

        if (normalizar(palabraIngresada) == normalizar(respuesta)) {
            _estado.update {
                it.copy(
                    mensajeFeedback = if (it.esUltimaActividad) {
                        "¡Completaste este nivel!"
                    } else {
                        "¡Muy bien, sigue así!"
                    },
                    esCorrecto = true
                )
            }
        } else {
            _estado.update {
                it.copy(
                    mensajeFeedback = "Sigue intentando, ¡tú puedes!",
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

    // Consulta la API de traducción (español -> turco) con la palabra de la actividad actual.
    // Solo descuenta un comodín si la consulta funciona.
    fun pedirAyuda() {
        val estadoActual = _estado.value
        if (!estadoActual.puedePedirAyuda) return

        val indice = estadoActual.indiceActual
        val consulta = estadoActual.actividadActual.consultaAyuda
        _estado.update { it.copy(cargandoAyuda = true, errorAyuda = null) }

        viewModelScope.launch {
            val traduccion = try {
                val respuesta = api.traducir(texto = consulta, idiomas = "es|tr")
                respuesta.responseData?.translatedText
                    ?.takeIf { respuesta.responseStatus == "200" && respuesta.quotaFinished != true }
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
                        errorAyuda = "No se pudo obtener la ayuda. Revisa tu conexión e inténtalo de nuevo."
                    )
                }
            }
        }
    }

    fun reiniciar() {
        _estado.value = estadoInicial()
    }

    private fun estadoInicial() = TutorialUiState(titulo = titulo, actividades = actividades)

    // Ignora mayúsculas y letras turcas, para aceptar p. ej. "kopek" como "köpek"
    private fun normalizar(texto: String): String =
        texto
            .replace('İ', 'i')
            .replace('I', 'i')
            .lowercase()
            .map { letrasTurcas[it] ?: it }
            .joinToString("")

    private companion object {
        val letrasTurcas = mapOf(
            'ö' to 'o', 'ü' to 'u', 'ş' to 's',
            'ç' to 'c', 'ğ' to 'g', 'ı' to 'i'
        )
    }
}
