package com.jp.biblioteca_mvp_android.presentation.screens.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.domain.model.GeoPoint
import com.jp.biblioteca_mvp_android.domain.provider.LocationProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LocationUiState(
    val location: GeoPoint? = null,
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class LocationViewModel @Inject constructor(
    private val locationProvider: LocationProvider,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState

    fun locate() {
        _uiState.value = LocationUiState(loading = true)
        viewModelScope.launch {
            val location = locationProvider.currentLocation()
            _uiState.value = if (location == null) {
                LocationUiState(
                    error = "No se pudo obtener la ubicación. Verifica permisos y GPS.",
                )
            } else {
                LocationUiState(location = location)
            }
        }
    }
}
