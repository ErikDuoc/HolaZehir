package com.duoc.holazehir.model

import com.duoc.holazehir.R
import com.duoc.holazehir.model.Actividad
import com.duoc.holazehir.model.TutorialUiState
import org.junit.Assert.*
import org.junit.Test

class TutorialUiStateTest {

    private val actividadesPrueba = listOf(
        Actividad(objeto = "Auto", respuesta = "araba", imagenRes = R.drawable.auto, consultaAyuda = "el auto"),
        Actividad(objeto = "Casa", respuesta = "ev", imagenRes = R.drawable.casa)
    )

    @Test
    fun testEstadoInicialPorDefecto() {
        val estado = TutorialUiState()

        assertEquals("Nivel 1: Objetos en Turco", estado.titulo)
        assertEquals(3, estado.actividades.size)
        assertEquals(0, estado.indiceActual)
        assertEquals("", estado.palabra)
        assertNull(estado.mensajeFeedback)
        assertNull(estado.esCorrecto)
        assertEquals(2, estado.comodines)
        assertNull(estado.pista)
        assertFalse(estado.cargandoAyuda)
        assertNull(estado.errorAyuda)
    }

    @Test
    fun testActividadActualRetornaActividadCorrectaSegunIndice() {
        val estado1 = TutorialUiState(actividades = actividadesPrueba, indiceActual = 0)
        assertEquals("Auto", estado1.actividadActual.objeto)

        val estado2 = TutorialUiState(actividades = actividadesPrueba, indiceActual = 1)
        assertEquals("Casa", estado2.actividadActual.objeto)
    }

    @Test
    fun testEsUltimaActividad() {
        val estadoPrimera = TutorialUiState(actividades = actividadesPrueba, indiceActual = 0)
        assertFalse(estadoPrimera.esUltimaActividad)

        val estadoUltima = TutorialUiState(actividades = actividadesPrueba, indiceActual = 1)
        assertTrue(estadoUltima.esUltimaActividad)
    }

    @Test
    fun testCompletadoRetornaTrueSoloEnUltimaActividadYRespuestaCorrecta() {
        // En primera actividad y correcto -> No completado todo el nivel
        val estado1 = TutorialUiState(actividades = actividadesPrueba, indiceActual = 0, esCorrecto = true)
        assertFalse(estado1.completado)

        // En última actividad pero respuesta incorrecta -> No completado
        val estado2 = TutorialUiState(actividades = actividadesPrueba, indiceActual = 1, esCorrecto = false)
        assertFalse(estado2.completado)

        // En última actividad pero sin responder -> No completado
        val estado3 = TutorialUiState(actividades = actividadesPrueba, indiceActual = 1, esCorrecto = null)
        assertFalse(estado3.completado)

        // En última actividad y respuesta correcta -> ¡Completado!
        val estado4 = TutorialUiState(actividades = actividadesPrueba, indiceActual = 1, esCorrecto = true)
        assertTrue(estado4.completado)
    }

    @Test
    fun testPuedePedirAyudaCondiciones() {
        val estadoBase = TutorialUiState(comodines = 2, pista = null, cargandoAyuda = false, esCorrecto = null)
        assertTrue(estadoBase.puedePedirAyuda)

        // Sin comodines
        assertFalse(estadoBase.copy(comodines = 0).puedePedirAyuda)

        // Ya tiene pista
        assertFalse(estadoBase.copy(pista = "araba").puedePedirAyuda)

        // Está cargando la ayuda actualmente
        assertFalse(estadoBase.copy(cargandoAyuda = true).puedePedirAyuda)

        // Ya respondió correctamente
        assertFalse(estadoBase.copy(esCorrecto = true).puedePedirAyuda)

        // Si respondió incorrectamente, todavía puede pedir ayuda
        assertTrue(estadoBase.copy(esCorrecto = false).puedePedirAyuda)
    }
}
