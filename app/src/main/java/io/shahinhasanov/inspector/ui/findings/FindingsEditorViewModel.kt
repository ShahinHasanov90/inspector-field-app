package io.shahinhasanov.inspector.ui.findings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.shahinhasanov.inspector.data.model.Finding
import io.shahinhasanov.inspector.data.model.FindingType
import io.shahinhasanov.inspector.data.repository.InspectionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class FindingsEditorState(
    val hsCode: String = "",
    val quantity: String = "",
    val notes: String = "",
    val findingType: FindingType = FindingType.Discrepancy,
    val photoUri: String? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)

@HiltViewModel
class FindingsEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: InspectionRepository
) : ViewModel() {

    private val inspectionId: String = requireNotNull(savedStateHandle["inspectionId"])

    private val _state = MutableStateFlow(FindingsEditorState())
    val state: StateFlow<FindingsEditorState> = _state.asStateFlow()

    fun updateHsCode(value: String) {
        _state.value = _state.value.copy(hsCode = value)
    }

    fun updateQuantity(value: String) {
        _state.value = _state.value.copy(quantity = value.filter { it.isDigit() })
    }

    fun updateNotes(value: String) {
        _state.value = _state.value.copy(notes = value)
    }

    fun updateType(type: FindingType) {
        _state.value = _state.value.copy(findingType = type)
    }

    fun updatePhotoUri(uri: String?) {
        _state.value = _state.value.copy(photoUri = uri)
    }

    fun save() {
        val current = _state.value
        if (current.isSaving) return
        _state.value = current.copy(isSaving = true)
        viewModelScope.launch {
            val finding = Finding(
                id = UUID.randomUUID().toString(),
                inspectionId = inspectionId,
                hsCode = current.hsCode.ifBlank { null },
                quantity = current.quantity.toIntOrNull(),
                photoUri = current.photoUri,
                notes = current.notes,
                findingType = current.findingType,
                createdAt = System.currentTimeMillis()
            )
            repository.saveFinding(finding)
            _state.value = current.copy(isSaving = false, isSaved = true)
        }
    }
}
