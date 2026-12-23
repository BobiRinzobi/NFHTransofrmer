package com.phoenix.typ_rgr.domain.service

import com.phoenix.typ_rgr.domain.entity.Grammar

class GrammarValidator {

    fun validate(grammar: Grammar): List<String> {
        val errors = mutableListOf<String>()
        val nonTerminals = grammar.nonTerminalSet
        val terminals = grammar.terminalSet

        if (grammar.nonTerminals.isEmpty()) errors += "Множество нетерминалов не должно быть пустым"
        if (grammar.terminals.isEmpty()) errors += "Множество терминалов не должно быть пустым"
        if (grammar.nonTerminals.size != nonTerminals.size) errors += "Множество нетерминалов содержит повторяющиеся символы"
        if (grammar.terminals.size != terminals.size) errors += "Множество терминалов содержит повторяющиеся символы"
        if (nonTerminals.intersect(terminals).isNotEmpty()) {
            errors += "Терминалы и нетерминалы должны быть непересекающимися множествами"
        }
        if (grammar.startSymbol !in nonTerminals) {
            errors += "Начальный символ '${grammar.startSymbol}' отсутствует среди нетерминалов"
        }
        if (grammar.productions.isEmpty()) errors += "Не задано ни одного правила вывода"

        grammar.productions.forEachIndexed { index, production ->
            val number = index + 1
            if (production.left !in nonTerminals) {
                errors += "Правило $number: символ слева '${production.left}' не объявлен как нетерминал"
            }
            production.right.forEach { symbol ->
                if (symbol !in nonTerminals && symbol !in terminals) {
                    errors += "Правило $number: символ '$symbol' не объявлен в алфавите грамматики"
                }
            }
            if (production.right.size == 1 && production.right.first() in nonTerminals) {
                errors += "Правило $number: цепное правило ${production.left} -> ${production.right.first()} не допускается во входной канонической грамматике"
            }
            if (production.isEpsilon && production.left != grammar.startSymbol) {
                errors += "Пустое правило допускается только для начального символа '${grammar.startSymbol}'"
            }
        }

        val hasStartEpsilon = grammar.productions.any {
            it.left == grammar.startSymbol && it.isEpsilon
        }
        if (hasStartEpsilon && grammar.productions.any { grammar.startSymbol in it.right }) {
            errors += "Если задано правило ${grammar.startSymbol} -> ε, начальный символ не должен встречаться в правых частях правил"
        }

        if (errors.isNotEmpty()) return errors

        val productive = mutableSetOf<String>()
        var changed: Boolean
        do {
            changed = false
            grammar.productions.forEach { production ->
                if (production.right.all { it in terminals || it in productive }) {
                    if (productive.add(production.left)) changed = true
                }
            }
        } while (changed)

        val unproductive = nonTerminals - productive
        if (unproductive.isNotEmpty()) {
            errors += "Бесплодные нетерминалы: ${unproductive.joinToString(", ")}"
        }

        val reachable = mutableSetOf(grammar.startSymbol)
        do {
            changed = false
            grammar.productions
                .filter { it.left in reachable }
                .flatMap { it.right }
                .filter { it in nonTerminals }
                .forEach { if (reachable.add(it)) changed = true }
        } while (changed)

        val unreachable = nonTerminals - reachable
        if (unreachable.isNotEmpty()) {
            errors += "Недостижимые нетерминалы: ${unreachable.joinToString(", ")}"
        }

        return errors
    }
}
