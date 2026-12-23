package com.phoenix.typ_rgr.domain.entity

data class Grammar(
    val nonTerminals: List<String>,
    val terminals: List<String>,
    val productions: List<Production>,
    val startSymbol: String,
) {
    val nonTerminalSet: Set<String>
        get() = nonTerminals.toSet()

    val terminalSet: Set<String>
        get() = terminals.toSet()
}
