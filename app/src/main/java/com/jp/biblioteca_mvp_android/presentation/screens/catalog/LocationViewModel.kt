package com.jp.biblioteca_mvp_android.presentation.screens.catalog

import android.location.Location
import androidx.lifecycle.ViewModel
import com.jp.biblioteca_mvp_android.data.hardware.LocationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class LocationUiState(
    val location: Location? = null,
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class LocationViewModel @Inject constructor(
    private val locationManager: LocationManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState

    fun locate() {
        _uiState.value = LocationUiState(loading = true)
        locationManager.currentLocation { location ->
            _uiState.value = if (location == null) {
                LocationUiState(error = "No se pudo obtener la ubicación. Verifica permisos y GPS.")
            } else {
                LocationUiState(location = location)
            }
        }
    }
}
