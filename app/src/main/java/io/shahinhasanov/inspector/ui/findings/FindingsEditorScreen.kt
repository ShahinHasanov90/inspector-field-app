package io.shahinhasanov.inspector.ui.findings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.shahinhasanov.inspector.R
import io.shahinhasanov.inspector.data.model.FindingType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindingsEditorScreen(
    viewModel: FindingsEditorViewModel = hiltViewModel(),
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onDone()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.inspection_add_finding)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FindingType.values().forEach { type ->
                    FilterChip(
                        selected = state.findingType == type,
                        onClick = { viewModel.updateType(type) },
                        label = { Text(type.name) }
                    )
                }
            }
            OutlinedTextField(
                value = state.hsCode,
                onValueChange = viewModel::updateHsCode,
                label = { Text(stringResource(R.string.findings_hs_code)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.quantity,
                onValueChange = viewModel::updateQuantity,
                label = { Text(stringResource(R.string.findings_quantity)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.notes,
                onValueChange = viewModel::updateNotes,
                label = { Text(stringResource(R.string.findings_notes)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )
            Button(
                onClick = viewModel::save,
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.findings_save))
            }
        }
    }
}
