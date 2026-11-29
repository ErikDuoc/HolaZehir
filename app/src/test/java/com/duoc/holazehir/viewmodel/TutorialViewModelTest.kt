package com.duoc.holazehir.viewmodel

import com.duoc.holazehir.data.remote.ResponseData
import com.duoc.holazehir.data.remote.TraduccionApi
import com.duoc.holazehir.data.remote.TraduccionResponse
import com.duoc.holazehir.model.Actividad
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

class FakeTraduccionApi : TraduccionApi {
    var respuestaSimulada: TraduccionResponse? = null
    var lanzarExcepcion: Boolean = false
    var ultimoTexto: String? = null
    var ultimosIdiomas: String? = null
    var llamadasContador: Int = 0
    var alTraducir: (() -> Unit)? = null

    override suspend fun traducir(texto: String, idiomas: String): TraduccionResponse {
        llamadasContador++
        ultimoTexto = texto
        ultimosIdiomas = idiomas
        alTraducir?.invoke()
        if (lanzarExcepcion) {
            throw RuntimeException("Error de conexión a la API")
        }
        return respuestaSimulada ?: TraduccionResponse(
            responseData = ResponseData(translatedText = "araba"),
            responseStatus = "200",
            quotaFinished = false
        )
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TutorialViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val actividadesPrueba = listOf(
        Actividad(objeto = "Auto", respuesta = "araba", imagenRes = 0, consultaAyuda = "el auto"),
        Actividad(objeto = "Perro", respuesta = "köpek", imagenRes = 0, consultaAyuda = "el perro"),
        Actividad(objeto = "Libro", respuesta = "kitap", imagenRes = 0, consultaAyuda = "el libro")
    )

    private fun crearViewModel(
        titulo: String = "Nivel de Prueba",
        actividades: List<Actividad> = actividadesPrueba,
        api: TraduccionApi = FakeTraduccionApi()
    ): TutorialViewModel {
        return TutorialViewModel(
            titulo = titulo,
            actividades = actividades,
            api = api
        )
    }

    @Test
    fun testEstadoInicial() {
        val vm = crearViewModel()
        val estado = vm.estado.value

        assertEquals("Nivel de Prueba", estado.titulo)
        assertEquals(3, estado.actividades.size)
        assertEquals(0, estado.indiceActual)
        assertEquals("Auto", estado.actividadActual.objeto)
        assertEquals("", estado.palabra)
        assertNull(estado.mensajeFeedback)
        assertNull(estado.esCorrecto)
        assertEquals(2, estado.comodines)
        assertNull(estado.pista)
        assertFalse(estado.cargandoAyuda)
        assertNull(estado.errorAyuda)
    }

    @Test
    fun testOnPalabraChangeActualizaEstadoYLimpiaFeedback() {
        val vm = crearViewModel()

        // Provocamos un feedback previo
        vm.comprobar()
        assertNotNull(vm.estado.value.mensajeFeedback)
        assertNotNull(vm.estado.value.esCorrecto)

        // Cambiamos el texto
        vm.onPalabraChange("araba")

        assertEquals("araba", vm.estado.value.palabra)
        assertNull(vm.estado.value.mensajeFeedback)
        assertNull(vm.estado.value.esCorrecto)
    }

    @Test
    fun testComprobarRespuestaCorrectaEnActividadIntermedia() {
        val vm = crearViewModel()
        vm.onPalabraChange("araba")
        vm.comprobar()

        val estado = vm.estado.value
        assertEquals(true, estado.esCorrecto)
        assertEquals("¡Muy bien, sigue así!", estado.mensajeFeedback)
        assertFalse(estado.completado)
    }

    @Test
    fun testComprobarRespuestaIncorrecta() {
        val vm = crearViewModel()
        vm.onPalabraChange("avion")
        vm.comprobar()

        val estado = vm.estado.value
        assertEquals(false, estado.esCorrecto)
        assertEquals("Sigue intentando, ¡tú puedes!", estado.mensajeFeedback)
        assertFalse(estado.completado)
    }

    @Test
    fun testComprobarNormalizacionCaracteresEspecialesMayusculasYEspacios() {
        // Caso 1: Mayúsculas y espacios
        val vm1 = crearViewModel()
        vm1.onPalabraChange("   ARABA   ")
        vm1.comprobar()
        assertEquals(true, vm1.estado.value.esCorrecto)

        // Caso 2: Normalización de caracteres turcos (köpek -> kopek)
        val vm2 = crearViewModel()
        // Pasamos a la actividad 1 ("Perro" -> "köpek")
        vm2.siguiente()
        assertEquals("Perro", vm2.estado.value.actividadActual.objeto)

        vm2.onPalabraChange("KOPEK")
        vm2.comprobar()
        assertEquals(true, vm2.estado.value.esCorrecto)
    }

    @Test
    fun testComprobarRespuestaCorrectaEnUltimaActividadCompletaNivel() {
        val vm = crearViewModel()
        // Avanzamos hasta la última actividad (índice 2)
        vm.siguiente() // a índice 1
        vm.siguiente() // a índice 2
        assertEquals(2, vm.estado.value.indiceActual)
        assertTrue(vm.estado.value.esUltimaActividad)

        vm.onPalabraChange("kitap")
        vm.comprobar()

        val estado = vm.estado.value
        assertEquals(true, estado.esCorrecto)
        assertEquals("¡Completaste este nivel!", estado.mensajeFeedback)
        assertTrue(estado.completado)
    }

    @Test
    fun testSiguienteAvanzaDeActividadYRestableceEstado() {
        val vm = crearViewModel()

        vm.onPalabraChange("araba")
        vm.comprobar()
        assertEquals(true, vm.estado.value.esCorrecto)

        vm.siguiente()

        val estado = vm.estado.value
        assertEquals(1, estado.indiceActual)
        assertEquals("Perro", estado.actividadActual.objeto)
        assertEquals("", estado.palabra)
        assertNull(estado.mensajeFeedback)
        assertNull(estado.esCorrecto)
        assertNull(estado.pista)
        assertNull(estado.errorAyuda)
    }

    @Test
    fun testSiguienteEnUltimaActividadNoModificaIndice() {
        val vm = crearViewModel()
        vm.siguiente() // índice 1
        vm.siguiente() // índice 2 (último)

        assertEquals(2, vm.estado.value.indiceActual)

        vm.siguiente() // intenta avanzar más allá del final
        assertEquals(2, vm.estado.value.indiceActual)
    }

    @Test
    fun testPedirAyudaExitoso(): Unit = runTest {
        val fakeApi = FakeTraduccionApi().apply {
            respuestaSimulada = TraduccionResponse(
                responseData = ResponseData(translatedText = "araba"),
                responseStatus = "200",
                quotaFinished = false
            )
        }
        val vm = crearViewModel(api = fakeApi)

        assertEquals(2, vm.estado.value.comodines)

        vm.pedirAyuda()

        val estado = vm.estado.value
        assertEquals("el auto", fakeApi.ultimoTexto)
        assertEquals("es|tr", fakeApi.ultimosIdiomas)
        assertEquals("araba", estado.pista)
        assertEquals(1, estado.comodines)
        assertFalse(estado.cargandoAyuda)
        assertNull(estado.errorAyuda)
    }

    @Test
    fun testPedirAyudaFalloRed(): Unit = runTest {
        val fakeApi = FakeTraduccionApi().apply {
            lanzarExcepcion = true
        }
        val vm = crearViewModel(api = fakeApi)

        vm.pedirAyuda()

        val estado = vm.estado.value
        assertNull(estado.pista)
        assertEquals(2, estado.comodines) // No debe gastar comodín si falla
        assertFalse(estado.cargandoAyuda)
        assertEquals("No se pudo obtener la ayuda. Revisa tu conexión e inténtalo de nuevo.", estado.errorAyuda)
    }

    @Test
    fun testPedirAyudaRespuestaInvalidaOQuotaExcedida(): Unit = runTest {
        val fakeApi = FakeTraduccionApi().apply {
            respuestaSimulada = TraduccionResponse(
                responseData = ResponseData(translatedText = "araba"),
                responseStatus = "500", // Status no OK
                quotaFinished = true
            )
        }
        val vm = crearViewModel(api = fakeApi)

        vm.pedirAyuda()

        val estado = vm.estado.value
        assertNull(estado.pista)
        assertEquals(2, estado.comodines) // No descuenta comodín
        assertFalse(estado.cargandoAyuda)
        assertNotNull(estado.errorAyuda)
    }

    @Test
    fun testPedirAyudaNoSeEjecutaSiPuedePedirAyudaEsFalse(): Unit = runTest {
        val fakeApi = FakeTraduccionApi()
        val vm = crearViewModel(api = fakeApi)

        // Si ya respondió correctamente
        vm.onPalabraChange("araba")
        vm.comprobar()
        assertEquals(true, vm.estado.value.esCorrecto)
        assertFalse(vm.estado.value.puedePedirAyuda)

        vm.pedirAyuda()

        // No debe realizar llamada a la API
        assertEquals(0, fakeApi.llamadasContador)
    }

    @Test
    fun testPedirAyudaDescarteSiCambiaDeActividadDuranteCarga(): Unit = runTest {
        var vmReference: TutorialViewModel? = null
        val fakeApi = FakeTraduccionApi().apply {
            alTraducir = {
                // Simula que el usuario avanza de actividad mientras la API responde
                vmReference?.siguiente()
            }
        }
        val vm = crearViewModel(api = fakeApi)
        vmReference = vm

        assertEquals(0, vm.estado.value.indiceActual)
        vm.pedirAyuda()

        val estado = vm.estado.value
        assertEquals(1, estado.indiceActual)
        assertNull(estado.pista) // La pista de la actividad anterior se descartó
        assertEquals(2, estado.comodines) // No se descuenta el comodín
        assertFalse(estado.cargandoAyuda)
    }

    @Test
    fun testReiniciarRestableceEstadoInicial() {
        val vm = crearViewModel()

        vm.onPalabraChange("araba")
        vm.comprobar()
        vm.siguiente()

        assertEquals(1, vm.estado.value.indiceActual)

        vm.reiniciar()

        val estado = vm.estado.value
        assertEquals(0, estado.indiceActual)
        assertEquals("", estado.palabra)
        assertNull(estado.mensajeFeedback)
        assertNull(estado.esCorrecto)
        assertEquals(2, estado.comodines)
    }
}
