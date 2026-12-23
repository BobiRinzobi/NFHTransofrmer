package com.phoenix.typ_rgr.domain.service

import com.phoenix.typ_rgr.domain.entity.Grammar
import com.phoenix.typ_rgr.domain.entity.Production
import com.phoenix.typ_rgr.domain.entity.TransformationResult

class NfhTransformer {

    fun transform(grammar: Grammar): TransformationResult {
        val newNonTerminals = grammar.nonTerminals.toMutableList()
        val newProductions = mutableListOf<Production>()
        val steps = mutableListOf<String>()
        val terminalHelpers = linkedMapOf<String, String>()
        val auxiliaryHelpers = linkedMapOf<List<String>, String>()
        var auxiliaryNumber = 1

        fun createTerminalHelper(terminal: String): String {
            return terminalHelpers.getOrPut(terminal) {
                var candidate = "<$terminal>"
                var suffix = 1

                while (candidate in newNonTerminals || candidate in grammar.terminals) {
                    candidate = "<${terminal}_$suffix>"
                    suffix++
                }

                newNonTerminals += candidate
                steps += "Для терминала '$terminal' создан нетерминал $candidate -> $terminal"
                candidate
            }
        }

        fun createAuxiliary(): String {
            var candidate = "N$auxiliaryNumber"

            while (candidate in newNonTerminals || candidate in grammar.terminals) {
                auxiliaryNumber++
                candidate = "N$auxiliaryNumber"
            }

            auxiliaryNumber++
            newNonTerminals += candidate
            return candidate
        }

        fun getOrCreateSuffixHelper(suffix: List<String>): String {
            auxiliaryHelpers[suffix]?.let {
                return it
            }

            val helper = createAuxiliary()
            auxiliaryHelpers[suffix] = helper

            val right = if (suffix.size == 2) {
                suffix
            } else {
                listOf(
                    suffix.first(),
                    getOrCreateSuffixHelper(suffix.drop(1))
                )
            }

            newProductions += Production(helper, right)

            steps += "Для суффикса (${suffix.joinToString(" ")}) создано бинарное правило: " +
                    "$helper -> ${right.joinToString(" ")}"

            return helper
        }

        grammar.productions.forEach { production ->
            val right = production.right

            if (right.size <= 1) {
                newProductions += production

                steps += when {
                    production.isEpsilon ->
                        "Правило ${production.left} -> ε сохранено"

                    right.singleOrNull() in grammar.terminals ->
                        "Правило ${production.left} -> ${right.single()} уже НФХ"

                    else ->
                        "Правило ${production.left} -> ${right.joinToString(" ")} оставлено без изменения"
                }

                return@forEach
            }

            val replaced = right.map { symbol ->
                if (symbol in grammar.terminalSet) {
                    createTerminalHelper(symbol)
                } else {
                    symbol
                }
            }

            if (replaced.size == 2) {
                newProductions += Production(production.left, replaced)

                if (replaced != right) {
                    steps += "В правиле ${production.left} -> ${right.joinToString(" ")} терминалы заменены вспомогательными нетерминалами"
                }

                return@forEach
            }

            steps += "Длинное правило ${production.left} -> ${right.joinToString(" ")} разбито на бинарные правила"

            val suffixHelper = getOrCreateSuffixHelper(replaced.drop(1))

            newProductions += Production(
                production.left,
                listOf(replaced.first(), suffixHelper)
            )
        }

        terminalHelpers.forEach { (terminal, helper) ->
            newProductions += Production(helper, listOf(terminal))
        }

        val result = Grammar(
            nonTerminals = newNonTerminals.distinct(),
            terminals = grammar.terminals,
            productions = newProductions.distinct(),
            startSymbol = grammar.startSymbol,
        )

        return TransformationResult(result, steps)
    }
}