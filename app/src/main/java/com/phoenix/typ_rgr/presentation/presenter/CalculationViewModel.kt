package com.phoenix.typ_rgr.presentation.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phoenix.typ_rgr.domain.entity.ChainRange
import com.phoenix.typ_rgr.domain.service.GrammarFormatter
import com.phoenix.typ_rgr.domain.usecase.CompareChainsUseCase
import com.phoenix.typ_rgr.domain.usecase.ConvertToNFHUseCase
import com.phoenix.typ_rgr.domain.usecase.GenerateChainsUseCase
import com.phoenix.typ_rgr.domain.usecase.ParseGrammarUseCase
import com.phoenix.typ_rgr.domain.usecase.SaveResultUseCase
import com.phoenix.typ_rgr.domain.usecase.ValidateGrammarUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CalculationViewModel(
    private val parseGrammar: ParseGrammarUseCase,
    private val validateGrammar: ValidateGrammarUseCase,
    private val convertToNfh: ConvertToNFHUseCase,
    private val generateChains: GenerateChainsUseCase,
    private val compareChains: CompareChainsUseCase,
    private val saveResult: SaveResultUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CalculationUiState())
    val state: StateFlow<CalculationUiState> = _state.asStateFlow()

    fun updateNonTerminals(value: String) = updateInput { copy(nonTerminalsText = value) }
    fun updateTerminals(value: String) = updateInput { copy(terminalsText = value) }
    fun updateStartSymbol(value: String) = updateInput { copy(startSymbol = value) }
    fun updateMinLength(value: String) = updateInput { copy(minLength = value) }
    fun updateMaxLength(value: String) = updateInput { copy(maxLength = value) }
    fun updateRules(value: String) = updateInput { copy(rulesText = value) }

    fun updateSourceChains(value: String) {
        _state.update { it.copy(sourceChainsText = value, diagnosticText = "", isEquivalent = null, error = null) }
    }

    fun updateNfhChains(value: String) {
        _state.update { it.copy(nfhChainsText = value, diagnosticText = "", isEquivalent = null, error = null) }
    }

    private fun updateInput(block: CalculationUiState.() -> CalculationUiState) {
        _state.update {
            it.block().copy(
                nfhGrammarText = "",
                sourceChainsText = "",
                nfhChainsText = "",
                transformationStepsText = "",
                diagnosticText = "",
                isEquivalent = null,
                hasResult = false,
                error = null,
                saveMessage = null,
            )
        }
    }

    fun applyExample() {
        _state.value = CalculationUiState()
    }

    fun calculate() {
        val input = _state.value
        val min = input.minLength.toIntOrNull()
        val max = input.maxLength.toIntOrNull()
        if (min == null || max == null) {
            _state.update { it.copy(error = "Введите целые значения минимальной и максимальной длины") }
            return
        }
        if (min < 0 || max < min || max > 12) {
            _state.update { it.copy(error = "Диапазон должен удовлетворять условию: 0 <= минимум <= максимум <= 12") }
            return
        }

        _state.update { it.copy(isCalculating = true, error = null, saveMessage = null, diagnosticText = "", isEquivalent = null) }
        viewModelScope.launch {
            try {
                val output = withContext(Dispatchers.Default) {
                    val grammar = parseGrammar(
                        input.nonTerminalsText,
                        input.terminalsText,
                        input.startSymbol.trim(),
                        input.rulesText,
                    )
                    val errors = validateGrammar(grammar)
                    if (errors.isNotEmpty()) {
                        throw IllegalArgumentException("Входная грамматика не является канонической:\n" + errors.joinToString("\n") { " $it" })
                    }

                    val transformation = convertToNfh(grammar)
                    val range = ChainRange(min, max)
                    val originalChains = generateChains(grammar, range)
                    val nfhChains = generateChains(transformation.grammar, range)
                    val comparison = compareChains(originalChains, nfhChains)
                    CalculationOutput(
                        nfhText = GrammarFormatter.format(transformation.grammar),
                        originalChainsText = GrammarFormatter.formatChains(originalChains),
                        nfhChainsText = GrammarFormatter.formatChains(nfhChains),
                        stepsText = transformation.steps.joinToString("\n"),
                        comparisonText = formatComparison(comparison, min, max),
                        isEquivalent = comparison.isEquivalent,
                    )
                }
                _state.update {
                    it.copy(
                        isCalculating = false,
                        nfhGrammarText = output.nfhText,
                        sourceChainsText = output.originalChainsText,
                        nfhChainsText = output.nfhChainsText,
                        transformationStepsText = output.stepsText,
                        diagnosticText = output.comparisonText,
                        isEquivalent = output.isEquivalent,
                        hasResult = true,
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.update { it.copy(isCalculating = false, error = exception.message ?: "Не удалось выполнить расчёт", hasResult = false) }
            }
        }
    }

    fun compareEditedChains() {
        val current = _state.value
        if (!current.hasResult) {
            _state.update { it.copy(error = "Сначала выполните расчёт грамматики") }
            return
        }
        val min = current.minLength.toIntOrNull() ?: 0
        val max = current.maxLength.toIntOrNull() ?: 12
        val terminals = current.terminalsText
            .split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .sortedByDescending { it.length }

        val original = parseChains(current.sourceChainsText)
        val nfh = parseChains(current.nfhChainsText)
        val invalidChain = (original + nfh).firstOrNull { chain ->
            val length = getTerminalLength(chain, terminals)
            length == null || length !in min..max
        }
        if (invalidChain != null) {
            _state.update {
                it.copy(
                    error = "Цепочка '${if (invalidChain.isEmpty()) "ε" else invalidChain}' содержит недопустимый символ или имеет длину вне диапазона $min..$max",
                    diagnosticText = "",
                    isEquivalent = null,
                )
            }
            return
        }

        val comparison = compareChains(original, nfh)
        _state.update {
            it.copy(
                diagnosticText = formatComparison(comparison, current.minLength.toIntOrNull() ?: 0, current.maxLength.toIntOrNull() ?: 0),
                isEquivalent = comparison.isEquivalent,
                error = null,
            )
        }
    }

    fun saveResults() {
        val current = _state.value
        if (!current.hasResult) {
            _state.update { it.copy(error = "Нет результатов для сохранения. Сначала выполните расчёт") }
            return
        }
        val report = buildString {
            appendLine("Исходная грамматика:")
            appendLine(current.rulesText)
            appendLine()
            appendLine("Грамматика в НФХ:")
            appendLine(current.nfhGrammarText)
            appendLine()
            appendLine("Цепочки исходной грамматики:")
            appendLine(current.sourceChainsText)
            appendLine()
            appendLine("Цепочки НФХ:")
            appendLine(current.nfhChainsText)
            appendLine()
            appendLine("Диагностика:")
            appendLine(current.diagnosticText)
            appendLine()
            appendLine("Этапы преобразования:")
            appendLine(current.transformationStepsText)
        }

        viewModelScope.launch {
            try {
                val path = saveResult(report)
                _state.update { it.copy(saveMessage = "Результат сохранён во внутренний файл приложения:\n$path", error = null) }
            } catch (exception: Exception) {
                _state.update { it.copy(error = "Не удалось сохранить файл: ${exception.message}") }
            }
        }
    }

    private fun parseChains(text: String): Set<String> = text.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { if (it == "ε") "" else it }
        .toSet()

    private fun getTerminalLength(chain: String, terminals: List<String>): Int? {
        if (chain.isEmpty()) return 0
        if (terminals.isEmpty()) return null

        var position = 0
        var length = 0
        while (position < chain.length) {
            val terminal = terminals.firstOrNull { chain.startsWith(it, position) } ?: return null
            position += terminal.length
            length++
        }
        return length
    }

    private fun formatComparison(
        comparison: com.phoenix.typ_rgr.domain.entity.GrammarComparison,
        min: Int,
        max: Int,
    ): String = if (comparison.isEquivalent) {
        "Множества цепочек полностью совпадают"
    } else {
        buildString {
            appendLine("Найдены различия на участке длин $min..$max")
            appendLine()
            appendLine("Есть только в исходной грамматике:")
            appendLine(comparison.onlyInOriginal.sorted().joinToString(", ") { if (it.isEmpty()) "ε" else it }.ifBlank { "-" })
            appendLine()
            appendLine("Есть только в НФХ:")
            append(comparison.onlyInNfh.sorted().joinToString(", ") { if (it.isEmpty()) "ε" else it }.ifBlank { "-" })
        }
    }

    private data class CalculationOutput(
        val nfhText: String,
        val originalChainsText: String,
        val nfhChainsText: String,
        val stepsText: String,
        val comparisonText: String,
        val isEquivalent: Boolean,
    )
}
