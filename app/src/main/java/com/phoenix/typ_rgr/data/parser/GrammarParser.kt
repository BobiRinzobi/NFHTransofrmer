package com.phoenix.typ_rgr.data.parser

import com.phoenix.typ_rgr.domain.entity.Grammar
import com.phoenix.typ_rgr.domain.entity.Production


class GrammarParser {

    fun parse(
        nonTerminalsText: String,
        terminalsText: String,
        startSymbol: String,
        rulesText: String,
    ): Grammar {
        val nonTerminals = parseSymbolList(nonTerminalsText, "нетерминалов")
        val terminals = parseSymbolList(terminalsText, "терминалов")
        val symbols = (nonTerminals + terminals).distinct().sortedByDescending { it.length }
        val productions = mutableListOf<Production>()

        rulesText.lineSequence().forEachIndexed { index, rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEachIndexed

            val arrowIndex = line.indexOf("->").takeIf { it >= 0 }
                ?: line.indexOf('→').takeIf { it >= 0 }
                ?: throw IllegalArgumentException("Строка ${index + 1}: не найдено обозначение правила '->'")
            val arrowLength = if (line.startsWith("->", arrowIndex)) 2 else 1
            val left = line.substring(0, arrowIndex).trim()
            val rightText = line.substring(arrowIndex + arrowLength).trim()

            if (left.isEmpty()) throw IllegalArgumentException("Строка ${index + 1}: левая часть правила пуста")
            if (left !in nonTerminals) {
                throw IllegalArgumentException("Строка ${index + 1}: '$left' не объявлен как нетерминал")
            }
            if (rightText.isEmpty()) throw IllegalArgumentException("Строка ${index + 1}: правая часть правила пуста. Для пустой цепочки используйте ε")

            rightText.split('|').forEach { rawAlternative ->
                val alternative = rawAlternative.trim()
                if (alternative.isEmpty()) {
                    throw IllegalArgumentException("Строка ${index + 1}: обнаружена пустая альтернатива после '|'")
                }
                val tokens = if (alternative == "ε") emptyList() else tokenize(alternative, symbols, index + 1)
                productions += Production(left, tokens)
            }
        }

        if (startSymbol !in nonTerminals) {
            throw IllegalArgumentException("Начальный символ '$startSymbol' отсутствует среди нетерминалов")
        }

        return Grammar(
            nonTerminals = nonTerminals,
            terminals = terminals,
            productions = productions.distinct(),
            startSymbol = startSymbol,
        )
    }

    private fun parseSymbolList(text: String, kind: String): List<String> {
        val result = text.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        if (result.isEmpty()) throw IllegalArgumentException("Не заданы символы $kind.")
        if (result.size != result.distinct().size) throw IllegalArgumentException("В списке $kind есть повторяющиеся символы")
        if (result.any { it.any(Char::isWhitespace) }) {
            throw IllegalArgumentException("Каждый символ в списке $kind должен быть записан без пробелов")
        }
        return result
    }

    private fun tokenize(text: String, symbols: List<String>, lineNumber: Int): List<String> {
        if (text.any(Char::isWhitespace)) {
            val tokens = text.split(Regex("\\s+")).filter { it.isNotBlank() }
            tokens.forEach { token ->
                if (token !in symbols) {
                    throw IllegalArgumentException("Строка $lineNumber: символ '$token' не объявлен в алфавите")
                }
            }
            return tokens
        }

        val result = mutableListOf<String>()
        var position = 0
        while (position < text.length) {
            val match = symbols.firstOrNull { text.startsWith(it, position) }
                ?: throw IllegalArgumentException(
                    "Строка $lineNumber: невозможно распознать символ около '${text.substring(position)}'. " +
                        "Разделите символы пробелами или проверьте алфавит"
                )
            result += match
            position += match.length
        }
        return result
    }
}
