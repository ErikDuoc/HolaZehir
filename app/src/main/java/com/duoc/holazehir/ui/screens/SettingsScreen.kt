package com.duoc.holazehir.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.duoc.holazehir.R
import com.duoc.holazehir.navigation.Screen
import com.duoc.holazehir.viewmodel.MainViewModel

@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.settings_titulo))
        Spacer(modifier = Modifier.height(height = 24.dp))

        Button(onClick = { viewModel.navigateTo(Screen.Home) }) {
            Text(text = stringResource(R.string.settings_volver_inicio))
        }

        Spacer(modifier = Modifier.height(height = 16.dp))

        Button(onClick = { viewModel.navigateTo(Screen.Profile) }) {
            Text(text = stringResource(R.string.settings_ir_perfil))
        }
    }
}