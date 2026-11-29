package com.duoc.holazehir.viewmodel

import androidx.lifecycle.ViewModel
import com.duoc.holazehir.model.Actividad
import com.duoc.holazehir.model.TutorialUiState
import com.duoc.holazehir.model.actividadesTutorial
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

// Un mismo ViewModel sirve para cualquier nivel: recibe el título y sus actividades
class TutorialViewModel(
    private val titulo: String = "Nivel 1: Objetos en Turco",
    private val actividades: List<Actividad> = actividadesTutorial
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
                esCorrecto = null
            )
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
