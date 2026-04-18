package io.shahinhasanov.inspector.ui.inspection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.shahinhasanov.inspector.R
import io.shahinhasanov.inspector.data.model.Finding
import io.shahinhasanov.inspector.data.model.Inspection
import io.shahinhasanov.inspector.data.model.InspectionStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspectionScreen(
    viewModel: InspectionViewModel = hiltViewModel(),
    onScan: () -> Unit,
    onAddFinding: () -> Unit,
    onBack: () -> Unit,
    scannedValue: String? = null
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val inspection = state.inspection

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(inspection?.declarationReference.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        if (inspection == null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding)) { }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HeaderCard(inspection = inspection, scannedValue = scannedValue)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onScan, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.inspection_scan_seal))
                }
                OutlinedButton(onClick = onAddFinding, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.inspection_add_finding))
                }
            }

            if (inspection.status == InspectionStatus.Pending) {
                Button(
                    onClick = viewModel::start,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.inspection_start))
                }
            }

            if (inspection.status == InspectionStatus.InProgress) {
                OutcomeButtons(onComplete = viewModel::complete)
            }

            FindingsList(findings = state.findings)
        }
    }
}

@Composable
private fun HeaderCard(inspection: Inspection, scannedValue: String?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Container: ${inspection.containerNumber}")
            Text("Zone: ${inspection.location}")
            Text("Priority: ${inspection.priority}")
            if (scannedValue != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Last scan: $scannedValue",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun OutcomeButtons(onComplete: (InspectionStatus) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { onComplete(InspectionStatus.Cleared) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.inspection_clear))
        }
        OutlinedButton(
            onClick = { onComplete(InspectionStatus.Held) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.inspection_hold))
        }
        Button(
            onClick = { onComplete(InspectionStatus.Seized) },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.inspection_seize))
        }
    }
}

@Composable
private fun FindingsList(findings: List<Finding>) {
    if (findings.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        findings.forEach { finding ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(finding.findingType.name, style = MaterialTheme.typography.labelLarge)
                    Text(finding.notes, style = MaterialTheme.typography.bodyMedium)
                    if (!finding.hsCode.isNullOrBlank()) {
                        Text("HS: ${finding.hsCode}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
