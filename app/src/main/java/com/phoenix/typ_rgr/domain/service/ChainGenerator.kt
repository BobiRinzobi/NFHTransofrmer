package com.phoenix.typ_rgr.domain.service

import com.phoenix.typ_rgr.domain.entity.ChainRange
import com.phoenix.typ_rgr.domain.entity.Grammar
import java.util.ArrayDeque

class ChainGenerator(
    private val maxProcessedForms: Int = 200_000,
) {

    fun generate(grammar: Grammar, range: ChainRange): Set<String> {
        require(range.minLength >= 0) { "Минимальная длина не может быть отрицательной" }
        require(range.maxLength >= range.minLength) { "Максимальная длина должна быть не меньше минимальной" }
        require(range.maxLength <= 12) { "максимальная длина ограничена 12 символами" }

        val minLengths = calculateMinimalLengths(grammar)
        val queue = ArrayDeque<List<String>>()
        val visited = mutableSetOf<List<String>>()
        val result = linkedSetOf<String>()

        queue.add(listOf(grammar.startSymbol))
        visited.add(listOf(grammar.startSymbol))

        var processed = 0
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            processed++
            if (processed > maxProcessedForms) {
                throw IllegalStateException(
                    "Слишком много промежуточных цепочек. Уменьшите максимальную длину или упростите грамматику"
                )
            }

            val nonTerminalIndex = current.indexOfFirst { it in grammar.nonTerminalSet }
            if (nonTerminalIndex == -1) {
                if (current.size in range.minLength..range.maxLength) {
                    result += current.joinToString(separator = "")
                }
                continue
            }

            val nonTerminal = current[nonTerminalIndex]
            val matchingProductions = grammar.productions.filter { it.left == nonTerminal }
            for (production in matchingProductions) {
                val next = buildList {
                    addAll(current.subList(0, nonTerminalIndex))
                    addAll(production.right)
                    addAll(current.subList(nonTerminalIndex + 1, current.size))
                }

                if (minimalPossibleLength(next, grammar, minLengths) > range.maxLength) continue
                if (visited.add(next)) queue.addLast(next)
            }
        }

        return result
    }

    private fun calculateMinimalLengths(grammar: Grammar): Map<String, Int> {
        val infinity = Int.MAX_VALUE / 4
        val result = grammar.nonTerminals.associateWith { infinity }.toMutableMap()
        var changed: Boolean
        do {
            changed = false
            grammar.productions.forEach { production ->
                var length = 0
                var possible = true
                production.right.forEach { symbol ->
                    if (symbol in grammar.terminalSet) {
                        length++
                    } else {
                        val childLength = result[symbol] ?: infinity
                        if (childLength == infinity) possible = false else length += childLength
                    }
                }
                if (possible && length < (result[production.left] ?: infinity)) {
                    result[production.left] = length
                    changed = true
                }
            }
        } while (changed)
        return result
    }

    private fun minimalPossibleLength(
        symbols: List<String>,
        grammar: Grammar,
        minLengths: Map<String, Int>,
    ): Int {
        val infinity = Int.MAX_VALUE / 4
        var result = 0
        symbols.forEach { symbol ->
            if (symbol in grammar.terminalSet) result++
            else result += minLengths[symbol] ?: infinity
            if (result >= infinity) return infinity
        }
        return result
    }
}
