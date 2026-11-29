package com.duoc.holazehir.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.duoc.holazehir.R
import com.duoc.holazehir.navigation.Screen
import com.duoc.holazehir.ui.theme.MiAppTheme
import com.duoc.holazehir.utils.Idioma
import com.duoc.holazehir.utils.IdiomaApp
import com.duoc.holazehir.viewmodel.MainViewModel

@Suppress("UNUSED_PARAMETER")
@Composable
fun LandingScreen(
    navController: NavController = rememberNavController(),
    viewModel: MainViewModel = viewModel(),
    onIdiomaSeleccionado: (Idioma) -> Unit = { IdiomaApp.cambiar(it) }
) {
    LandingScreenContent(
        idiomaInicial = IdiomaApp.seleccionado(),
        onIdiomaSeleccionado = onIdiomaSeleccionado,
        onRegistrarse = { viewModel.navigateTo(Screen.Registro) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingScreenContent(
    idiomaInicial: Idioma?,
    onIdiomaSeleccionado: (Idioma) -> Unit,
    onRegistrarse: () -> Unit
) {
    // Idioma marcado en el selector. Al elegir uno, la Activity se recrea con el nuevo
    // idioma y este valor se vuelve a leer desde IdiomaApp.
    var seleccionado by remember { mutableStateOf(idiomaInicial) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.holasehir_logo),
            contentDescription = stringResource(R.string.landing_logo),
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp),
            contentScale = ContentScale.Fit
        )
        Text(
            text = stringResource(R.string.landing_bienvenida),
            modifier = Modifier.padding(10.dp),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        // Selector de idioma
        Text(
            text = stringResource(R.string.landing_elige_idioma),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        val opciones = listOf(Idioma.ES to "Español", Idioma.TR to "Türkçe")
        SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 30.dp)) {
            opciones.forEachIndexed { indice, (idioma, nombre) ->
                SegmentedButton(
                    selected = seleccionado == idioma,
                    onClick = {
                        if (seleccionado != idioma) {
                            seleccionado = idioma
                            onIdiomaSeleccionado(idioma)
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = indice, count = opciones.size)
                ) {
                    Text(nombre)
                }
            }
        }

        // El botón de registro aparece recién cuando hay un idioma elegido
        AnimatedVisibility(visible = seleccionado != null) {
            Button(
                onClick = onRegistrarse,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                contentPadding = PaddingValues(vertical = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.landing_registrarse),
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LandingScreenPreview() {
    MiAppTheme {
        LandingScreenContent(
            idiomaInicial = Idioma.ES,
            onIdiomaSeleccionado = {},
            onRegistrarse = {}
        )
    }
}
