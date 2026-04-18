package io.shahinhasanov.inspector.ui.inspection

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.shahinhasanov.inspector.data.model.Finding
import io.shahinhasanov.inspector.data.model.Inspection
import io.shahinhasanov.inspector.data.model.InspectionStatus
import io.shahinhasanov.inspector.data.repository.InspectionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InspectionUiState(
    val inspection: Inspection? = null,
    val findings: List<Finding> = emptyList(),
    val scannedValue: String? = null
)

@HiltViewModel
class InspectionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: InspectionRepository
) : ViewModel() {

    private val inspectionId: String = requireNotNull(savedStateHandle["id"])

    val state: StateFlow<InspectionUiState> = combine(
        repository.observeInspection(inspectionId),
        repository.observeFindings(inspectionId)
    ) { inspection, findings ->
        InspectionUiState(inspection = inspection, findings = findings)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InspectionUiState()
    )

    fun start() {
        viewModelScope.launch { repository.start(inspectionId) }
    }

    fun complete(outcome: InspectionStatus) {
        viewModelScope.launch { repository.complete(inspectionId, outcome) }
    }
}
