package com.phoenix.typ_rgr.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phoenix.typ_rgr.presentation.presenter.CalculationViewModel
import com.phoenix.typ_rgr.presentation.presenter.CalculationUiState
import org.koin.androidx.compose.koinViewModel

@Composable
fun CalculationScreen(
    contentPadding: PaddingValues,
    viewModel: CalculationViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        InputGrammarCard(state, viewModel)

        if (state.isCalculating) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        state.error?.let { ErrorCard(it) }

        if (state.hasResult) {
            ResultsCard(state, viewModel)
        }
    }
}

@Composable
private fun InputGrammarCard(state: CalculationUiState, viewModel: CalculationViewModel) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Исходная КС-грамматика", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            OutlinedTextField(
                value = state.nonTerminalsText,
                onValueChange = viewModel::updateNonTerminals,
                label = { Text("Нетерминалы") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = state.terminalsText,
                onValueChange = viewModel::updateTerminals,
                label = { Text("Терминалы") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.startSymbol,
                    onValueChange = viewModel::updateStartSymbol,
                    label = { Text("Начальный символ") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = state.minLength,
                    onValueChange = viewModel::updateMinLength,
                    label = { Text("От") },
                    modifier = Modifier.weight(0.7f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(
                    value = state.maxLength,
                    onValueChange = viewModel::updateMaxLength,
                    label = { Text("До") },
                    modifier = Modifier.weight(0.7f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }

            OutlinedTextField(
                value = state.rulesText,
                onValueChange = viewModel::updateRules,
                label = { Text("Правила вывода") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5,
                maxLines = 9,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = viewModel::calculate,
                    modifier = Modifier.weight(1f),
                    enabled = !state.isCalculating,
                ) {
                    androidx.compose.material3.Icon(Icons.Default.Calculate, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Выполнить расчёт")
                }
                OutlinedButton(onClick = viewModel::applyExample) {
                    Text("Пример")
                }
            }
        }
    }
}

@Composable
private fun ResultsCard(
    state: CalculationUiState,
    viewModel: CalculationViewModel
) {
    var showSolutionDialog by rememberSaveable {
        mutableStateOf(false)
    }


    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Результаты преобразования и проверка", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            OutlinedTextField(
                value = state.nfhGrammarText,
                onValueChange = {},
                readOnly = true,
                label = { Text("Грамматика в нормальной форме Хомского") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 8,
            )

            Text("Цепочки исходной КС-грамматики", style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(
                value = state.sourceChainsText,
                onValueChange = viewModel::updateSourceChains,
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 8,
                placeholder = { Text("") },
            )

            Text("Цепочки в нормальной форме Хомского", style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(
                value = state.nfhChainsText,
                onValueChange = viewModel::updateNfhChains,
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 8,
                placeholder = { Text("") },
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = viewModel::compareEditedChains,
                    modifier = Modifier.weight(1f),
                ) {
                    androidx.compose.material3.Icon(Icons.Default.CompareArrows, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Проверить")
                }
                OutlinedButton(onClick = viewModel::saveResults) {
                    androidx.compose.material3.Icon(Icons.Default.FileDownload, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Сохранить")
                }
            }

            if (state.diagnosticText.isNotBlank()) {
                val color = when (state.isEquivalent) {
                    true -> MaterialTheme.colorScheme.tertiaryContainer
                    false -> MaterialTheme.colorScheme.errorContainer
                    null -> MaterialTheme.colorScheme.surfaceVariant
                }
                Card(colors = CardDefaults.cardColors(containerColor = color)) {
                    Text(
                        text = state.diagnosticText,
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            state.saveMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }

            if (state.transformationStepsText.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        showSolutionDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Решение")
                }
            }
        }
    }
    if (showSolutionDialog) {
        AlertDialog(
            onDismissRequest = {
                showSolutionDialog = false
            },
            title = {
                Text("Решение: этапы преобразования")
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = state.transformationStepsText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSolutionDialog = false
                    }
                ) {
                    Text("Закрыть")
                }
            }
        )
    }
}

@Composable
private fun ErrorCard(message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Text(
            text = message,
            modifier = Modifier.padding(14.dp),
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}
