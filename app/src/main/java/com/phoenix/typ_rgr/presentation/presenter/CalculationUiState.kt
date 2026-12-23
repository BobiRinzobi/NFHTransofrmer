package com.phoenix.typ_rgr.presentation.presenter

data class CalculationUiState(
    val nonTerminalsText: String = "S, A, B",
    val terminalsText: String = "a, b",
    val startSymbol: String = "S",
    val minLength: String = "1",
    val maxLength: String = "4",
    val rulesText: String = "S -> A B | a\nA -> a A | a\nB -> b B | b",
    val nfhGrammarText: String = "",
    val sourceChainsText: String = "",
    val nfhChainsText: String = "",
    val transformationStepsText: String = "",
    val diagnosticText: String = "",
    val isEquivalent: Boolean? = null,
    val isCalculating: Boolean = false,
    val error: String? = null,
    val saveMessage: String? = null,
    val hasResult: Boolean = false,
)
