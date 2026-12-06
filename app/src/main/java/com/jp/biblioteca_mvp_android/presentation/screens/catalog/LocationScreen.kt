package com.jp.biblioteca_mvp_android.presentation.screens.catalog

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LocationScreen(
    onBack: () -> Unit,
    vm: LocationViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        granted = result.values.any { permissionGranted ->
            permissionGranted
        }
    }

    LaunchedEffect(Unit) {
        if (!granted) {
            launcher.launch(locationPermissions)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) {
            Text("Volver")
        }

        Text(
            text = "Sedes cercanas",
            style = MaterialTheme.typography.headlineMedium,
        )

        Text(
            text = "Usamos tu ubicaciÃ³n para calcular la distancia a la biblioteca y validar presencia en sede.",
        )

        Button(
            onClick = {
                if (granted) {
                    vm.locate()
                } else {
                    launcher.launch(locationPermissions)
                }
            },
        ) {
            Text("Obtener mi ubicaciÃ³n")
        }

        if (state.loading) {
            Text("Obteniendo ubicaciÃ³n...")
        }

        state.location?.let { location ->
            Text("Latitud: ${location.latitude}\nLongitud: ${location.longitude}")
        }

        state.error?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}


