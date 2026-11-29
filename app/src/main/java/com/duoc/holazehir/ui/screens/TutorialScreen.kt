package com.duoc.holazehir.ui.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavHostController
import com.duoc.holazehir.R
import com.duoc.holazehir.model.TutorialUiState
import com.duoc.holazehir.ui.theme.MiAppTheme
import com.duoc.holazehir.utils.Idioma
import com.duoc.holazehir.utils.IdiomaApp
import com.duoc.holazehir.utils.VibrationUtils
import com.duoc.holazehir.viewmodel.MainViewModel
import com.duoc.holazehir.viewmodel.TutorialViewModel


@Suppress("UNUSED_PARAMETER")
@Composable
fun TutorialScreen(
    navController: NavHostController,
    viewModel: MainViewModel,
    tutorialViewModel: TutorialViewModel
) {
    val estado by tutorialViewModel.estado.collectAsState()

    TutorialScreenContent(
        estado = estado,
        idioma = IdiomaApp.efectivo(),
        onPalabraChange = { tutorialViewModel.onPalabraChange(it) },
        onComprobar = { tutorialViewModel.comprobar() },
        onSiguiente = { tutorialViewModel.siguiente() },
        onReiniciar = { tutorialViewModel.reiniciar() },
        onAyuda = { tutorialViewModel.pedirAyuda() },
        onBackClick = { viewModel.navigateBack() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialScreenContent(
    estado: TutorialUiState,
    idioma: Idioma,
    onPalabraChange: (String) -> Unit,
    onComprobar: () -> Unit,
    onSiguiente: () -> Unit,
    onReiniciar: () -> Unit,
    onAyuda: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val actividad = estado.actividadActual
    // En español se muestra "Auto" (y se responde en turco); en turco, "Araba" (y se responde en español)
    val palabraMostrada = actividad.palabraMostrada(idioma)


    // Efecto para la vibración háptica
    LaunchedEffect(estado.esCorrecto) {
        when (estado.esCorrecto) {
            true -> VibrationUtils.vibrarAcierto(context)
            false -> VibrationUtils.vibrarError(context)
            null -> { /* Estado inicial */
            }
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(estado.titulo)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.volver)
                        )
                    }
                },
                windowInsets = WindowInsets(0.dp),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        // Botón de ayuda abajo a la derecha (posición por defecto del FAB)
        floatingActionButton = {
            val habilitado = estado.puedePedirAyuda
            ExtendedFloatingActionButton(
                onClick = { if (habilitado) onAyuda() },
                icon = {
                    if (estado.cargandoAyuda) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = LocalContentColor.current
                        )
                    } else {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null)
                    }
                },
                text = { Text(stringResource(R.string.tutorial_ayuda, estado.comodines)) },
                containerColor = if (habilitado || estado.cargandoAyuda) {
                    Color(0xFFFFC107)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                contentColor = if (habilitado || estado.cargandoAyuda) {
                    Color.Black
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(space = 16.dp, alignment = Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = stringResource(R.string.tutorial_progreso, estado.indiceActual + 1, estado.actividades.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { (estado.indiceActual + 1f) / estado.actividades.size },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.tutorial_pregunta, palabraMostrada),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            // Imagen del objeto
            Image(
                painter = painterResource(id = actividad.imagenRes),
                contentDescription = stringResource(R.string.tutorial_imagen, palabraMostrada),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Fit
            )


            OutlinedTextField(
                value = estado.palabra,
                onValueChange = onPalabraChange,
                label = { Text(stringResource(R.string.tutorial_escribe)) },
                singleLine = true,
                enabled = estado.esCorrecto != true,
                modifier = Modifier.fillMaxWidth()
            )


            val (textoBoton, accionBoton) = when {
                estado.completado -> stringResource(R.string.tutorial_reiniciar) to onReiniciar
                estado.esCorrecto == true -> stringResource(R.string.tutorial_siguiente) to onSiguiente
                else -> stringResource(R.string.tutorial_comprobar) to onComprobar
            }
            // Verde en "Siguiente" (avanza), azul en "Reiniciar" (vuelve al inicio)
            val coloresBoton = when {
                estado.completado -> ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1565C0),
                    contentColor = Color.White
                )
                estado.esCorrecto == true -> ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E7D32),
                    contentColor = Color.White
                )
                else -> ButtonDefaults.buttonColors()
            }
            Button(
                onClick = accionBoton,
                modifier = Modifier.fillMaxWidth(),
                colors = coloresBoton,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 20.dp)
            ) {
                Text(text = textoBoton, fontSize = 18.sp)
            }


            estado.mensajeFeedback?.let { mensaje ->
                val colorTexto =
                    if (estado.esCorrecto == true) Color(0xFF2E7D32) else Color(0xFFC62828)

                Text(
                    text = stringResource(mensaje),
                    color = colorTexto,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Pista obtenida desde la API de traducción
            estado.pista?.let { pista ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = Color(0xFFF9A825))
                        Text(
                            text = stringResource(R.string.tutorial_pista, palabraMostrada, pista),
                            color = Color(0xFF5D4037)
                        )
                    }
                }
            }
            estado.errorAyuda?.let { error ->
                Text(text = stringResource(error), color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            }

            // Espacio para que el botón de ayuda no tape el contenido
            Spacer(modifier = Modifier.height(height = 72.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TutorialScreenPreview() {
    MiAppTheme {
        TutorialScreenContent(
            estado = TutorialUiState(palabra = "araba"),
            idioma = Idioma.ES,
            onPalabraChange = {},
            onComprobar = {},
            onSiguiente = {},
            onReiniciar = {},
            onAyuda = {},
            onBackClick = {}
        )
    }
}
