package com.duoc.holazehir.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import com.duoc.holazehir.navigation.Screen
import com.duoc.holazehir.ui.components.AppNavigationBar
import com.duoc.holazehir.ui.theme.MiAppTheme
import com.duoc.holazehir.viewmodel.MainViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.duoc.holazehir.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import com.duoc.holazehir.model.Nivel
import com.duoc.holazehir.model.nivelesHome
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
    HomeScreenContent(
        onScreenSelected = { screen -> viewModel.navigateTo(screen) }
    )
}

@Composable
fun HomeScreenContent(
    onScreenSelected: (Screen) -> Unit,
    niveles: List<Nivel> = nivelesHome
) {
    // Margen simétrico: la tarjeta queda centrada y se asoman las vecinas
    val pagerState = rememberPagerState(pageCount = { niveles.size })
    val scope = rememberCoroutineScope()
    val nivelActual = niveles[pagerState.currentPage]

    Scaffold(
        containerColor = Color(0xFF853FAC),
        bottomBar = {
            AppNavigationBar(
                currentScreen = Screen.Home,
                onScreenSelected = onScreenSelected,
                items = listOf(Screen.Home, Screen.Profile)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(paddingValues = innerPadding)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(nivelActual.titulo),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(height = 16.dp))

            HorizontalPager(
                state = pagerState,
                // Lo que se asoma de la vecina = contentPadding - pageSpacing
                contentPadding = PaddingValues(horizontal = 40.dp),
                pageSpacing = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) { pagina ->
                val nivel = niveles[pagina]
                val esActual = pagina == pagerState.currentPage
                // Las tarjetas que no están seleccionadas se ven más pequeñas y tenues
                val escala by animateFloatAsState(if (esActual) 1f else 0.9f, label = "escala")
                val alpha by animateFloatAsState(if (esActual) 1f else 0.6f, label = "alpha")

                Image(
                    painter = painterResource(id = nivel.imagenRes),
                    contentDescription = stringResource(nivel.titulo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = escala
                            scaleY = escala
                            // Achicar desde el borde que mira a la tarjeta actual,
                            // para que ese borde siga asomándose
                            transformOrigin = when {
                                pagina > pagerState.currentPage -> TransformOrigin(0f, 0.5f)
                                pagina < pagerState.currentPage -> TransformOrigin(1f, 0.5f)
                                else -> TransformOrigin.Center
                            }
                            this.alpha = alpha
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (esActual) {
                                nivel.destino?.let(onScreenSelected)
                            } else {
                                scope.launch { pagerState.animateScrollToPage(pagina) }
                            }
                        }
                )
            }

            Spacer(modifier = Modifier.height(height = 12.dp))

            // Indicador de página (puntos)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(niveles.size) { i ->
                    Box(
                        modifier = Modifier
                            .size(if (i == pagerState.currentPage) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (i == pagerState.currentPage) Color.White
                                else Color.White.copy(alpha = 0.4f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(height = 16.dp))
            Button(
                onClick = { nivelActual.destino?.let(onScreenSelected) },
                enabled = nivelActual.destino != null,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    disabledContainerColor = Color.White.copy(alpha = 0.5f)
                ),
                contentPadding = PaddingValues(vertical = 20.dp, horizontal = 120.dp)
            ) {
                Text(
                    text = stringResource(if (nivelActual.destino != null) R.string.home_iniciar else R.string.home_proximamente),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MiAppTheme {
        HomeScreenContent(
            onScreenSelected = {}
        )
    }
}
