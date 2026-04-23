package com.abhijeet.test_practice.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhijeet.test_practice.data.model.TrafficCamera
import com.abhijeet.test_practice.data.repository.CameraRepository
import com.abhijeet.test_practice.util.CameraSorter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UiState {
    object Loading : UiState()
    data class Success(val cameras: List<TrafficCamera>) : UiState()
    data class Error(val message: String) : UiState()
}

class CameraListViewModel(
    private val repository: CameraRepository = CameraRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadCameras()
    }

    fun loadCameras() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            repository.getCameras()
                .onSuccess { cameras ->
                    _uiState.value = UiState.Success(CameraSorter.sort(cameras))
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(
                        error.message ?: "Unable to load traffic cameras. Please try again."
                    )
                }
        }
    }
}
