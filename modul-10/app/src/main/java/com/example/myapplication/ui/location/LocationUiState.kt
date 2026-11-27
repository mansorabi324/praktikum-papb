package com.example.myapplication.ui.location

import com.example.myapplication.data.location.DeviceLocation

sealed interface LocationUiState {
    data object Idle : LocationUiState
    data object Loading : LocationUiState
    data class Success(val location: DeviceLocation) : LocationUiState
    data object PermissionDenied : LocationUiState
    data class Error(val message: String) : LocationUiState
}
