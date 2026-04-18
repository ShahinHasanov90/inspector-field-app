package io.shahinhasanov.inspector.ui.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.shahinhasanov.inspector.data.model.Inspection
import io.shahinhasanov.inspector.data.model.InspectionStatus
import io.shahinhasanov.inspector.data.repository.InspectionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class QueueFilter { All, Pending, InProgress }

data class QueueUiState(
    val items: List<Inspection> = emptyList(),
    val filter: QueueFilter = QueueFilter.All,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class QueueViewModel @Inject constructor(
    private val repository: InspectionRepository
) : ViewModel() {

    private val filter = MutableStateFlow(QueueFilter.All)

    val state: StateFlow<QueueUiState> = combine(
        repository.observeQueue(),
        filter
    ) { items, activeFilter ->
        QueueUiState(
            items = applyFilter(items, activeFilter),
            filter = activeFilter,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QueueUiState()
    )

    fun setFilter(next: QueueFilter) {
        filter.value = next
    }

    companion object {
        fun applyFilter(items: List<Inspection>, filter: QueueFilter): List<Inspection> =
            when (filter) {
                QueueFilter.All -> items
                QueueFilter.Pending -> items.filter { it.status == InspectionStatus.Pending }
                QueueFilter.InProgress -> items.filter { it.status == InspectionStatus.InProgress }
            }
    }
}
