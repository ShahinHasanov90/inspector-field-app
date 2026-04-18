package io.shahinhasanov.inspector.ui.queue

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.shahinhasanov.inspector.R
import io.shahinhasanov.inspector.data.model.Inspection
import io.shahinhasanov.inspector.data.model.InspectionStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueScreen(
    viewModel: QueueViewModel = hiltViewModel(),
    onOpen: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.queue_title)) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            QueueFilterRow(
                active = state.filter,
                onSelect = viewModel::setFilter
            )
            if (state.items.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.queue_empty),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.items, key = { it.id }) { inspection ->
                        QueueCard(inspection = inspection, onClick = { onOpen(inspection.id) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QueueFilterRow(
    active: QueueFilter,
    onSelect: (QueueFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = active == QueueFilter.All,
            onClick = { onSelect(QueueFilter.All) },
            label = { Text(stringResource(R.string.queue_filter_all)) }
        )
        FilterChip(
            selected = active == QueueFilter.Pending,
            onClick = { onSelect(QueueFilter.Pending) },
            label = { Text(stringResource(R.string.queue_filter_pending)) }
        )
        FilterChip(
            selected = active == QueueFilter.InProgress,
            onClick = { onSelect(QueueFilter.InProgress) },
            label = { Text(stringResource(R.string.queue_filter_in_progress)) }
        )
    }
}

@Composable
private fun QueueCard(inspection: Inspection, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = inspection.declarationReference,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${inspection.containerNumber}  -  ${inspection.location}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = statusLabel(inspection.status),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun statusLabel(status: InspectionStatus): String = when (status) {
    InspectionStatus.Pending -> stringResource(R.string.status_pending)
    InspectionStatus.InProgress -> stringResource(R.string.status_in_progress)
    InspectionStatus.Cleared -> stringResource(R.string.status_cleared)
    InspectionStatus.Held -> stringResource(R.string.status_held)
    InspectionStatus.Seized -> stringResource(R.string.status_seized)
}
