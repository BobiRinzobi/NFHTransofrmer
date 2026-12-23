package com.phoenix.typ_rgr.domain.service

import com.phoenix.typ_rgr.domain.entity.Grammar

object GrammarFormatter {

    fun format(grammar: Grammar): String {
        val grouped = grammar.productions.groupBy { it.left }
        return grammar.nonTerminals.mapNotNull { nonTerminal ->
            val productions = grouped[nonTerminal].orEmpty()
            if (productions.isEmpty()) null
            else "$nonTerminal -> " + productions.joinToString(" | ") { production ->
                if (production.isEpsilon) "ε" else production.right.joinToString(" ")
            }
        }.joinToString("\n")
    }

    fun formatChains(chains: Set<String>): String {
        return chains.sortedWith(compareBy<String> { it.length }.thenBy { it })
            .joinToString("\n") { if (it.isEmpty()) "ε" else it }
    }
}
