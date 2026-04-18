package io.shahinhasanov.inspector.ui.scanner

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class ScannerUiState(
    val lastValue: String? = null,
    val isTorchOn: Boolean = false
)

@HiltViewModel
class ScannerViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(ScannerUiState())
    val state: StateFlow<ScannerUiState> = _state.asStateFlow()

    fun onDetected(value: String) {
        if (_state.value.lastValue == value) return
        _state.value = _state.value.copy(lastValue = value)
    }

    fun toggleTorch() {
        _state.value = _state.value.copy(isTorchOn = !_state.value.isTorchOn)
    }

    fun reset() {
        _state.value = ScannerUiState()
    }
}
