package com.phoenix.typ_rgr

import com.phoenix.typ_rgr.data.parser.GrammarParser
import com.phoenix.typ_rgr.domain.entity.ChainRange
import com.phoenix.typ_rgr.domain.entity.Grammar
import com.phoenix.typ_rgr.domain.entity.Production
import com.phoenix.typ_rgr.domain.service.ChainGenerator
import com.phoenix.typ_rgr.domain.service.NfhTransformer
import com.phoenix.typ_rgr.domain.service.GrammarValidator
import com.phoenix.typ_rgr.domain.usecase.CompareChainsUseCase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    private val parser = GrammarParser()

    @Test
    fun parser_correctly_parses_grammar() {
        val grammar = parser.parse(
            nonTerminalsText = "S, A, B",
            terminalsText = "a, b",
            startSymbol = "S",
            rulesText = """
                S -> AB | a
                A -> aA | a
                B -> bB | b
            """.trimIndent()
        )

        assertEquals(listOf("S", "A", "B"), grammar.nonTerminals)
        assertEquals(listOf("a", "b"), grammar.terminals)
        assertEquals(6, grammar.productions.size)
        assertEquals(listOf("A", "B"), grammar.productions.first().right)
    }

    @Test
    fun parser_throws_exception_for_unknown_symbol() {
        assertThrows(IllegalArgumentException::class.java) {
            parser.parse(
                nonTerminalsText = "S, A",
                terminalsText = "a",
                startSymbol = "S",
                rulesText = """
                    S -> Ac
                    A -> a
                """.trimIndent()
            )
        }
    }

    @Test
    fun parser_correctly_parses_epsilon() {
        val grammar = parser.parse(
            nonTerminalsText = "S",
            terminalsText = "a",
            startSymbol = "S",
            rulesText = "S -> ε | a"
        )

        assertEquals(2, grammar.productions.size)
        assertTrue(grammar.productions.first().isEpsilon)
    }

    private val validator = GrammarValidator()

    @Test
    fun validator_accepts_correct_grammar() {
        val grammar = Grammar(
            nonTerminals = listOf("S", "A", "B"),
            terminals = listOf("a", "b"),
            productions = listOf(
                Production("S", listOf("A", "B")),
                Production("S", listOf("a")),
                Production("A", listOf("a")),
                Production("B", listOf("b"))
            ),
            startSymbol = "S"
        )

        val errors = validator.validate(grammar)

        assertTrue(errors.isEmpty())
    }

    @Test
    fun validator_detects_chain_rule() {
        val grammar = Grammar(
            nonTerminals = listOf("S", "A"),
            terminals = listOf("a"),
            productions = listOf(
                Production("S", listOf("A")),
                Production("A", listOf("a"))
            ),
            startSymbol = "S"
        )

        val errors = validator.validate(grammar)

        assertTrue(
            errors.any { it.contains("цепное правило") }
        )
    }

    @Test
    fun validator_detects_unproductive_symbols() {
        val grammar = Grammar(
            nonTerminals = listOf("S", "B", "C"),
            terminals = listOf("a"),
            productions = listOf(
                Production("S", listOf("a")),
                Production("S", listOf("a", "B")),
                Production("B", listOf("B", "C")),
                Production("C", listOf("B", "B"))
            ),
            startSymbol = "S"
        )

        val errors = validator.validate(grammar)

        assertTrue(
            errors.any { it.contains("Бесплодные нетерминалы") }
        )
    }

    @Test
    fun validator_detects_unreachable_symbols() {
        val grammar = Grammar(
            nonTerminals = listOf("S", "A"),
            terminals = listOf("a", "b"),
            productions = listOf(
                Production("S", listOf("a")),
                Production("A", listOf("b"))
            ),
            startSymbol = "S"
        )

        val errors = validator.validate(grammar)

        assertTrue(
            errors.any { it.contains("Недостижимые нетерминалы") }
        )
    }



    private val transformer = NfhTransformer()

    @Test
    fun transformer_converts_rules_to_nfh() {
        val grammar = Grammar(
            nonTerminals = listOf("S", "A", "B"),
            terminals = listOf("a", "b"),
            productions = listOf(
                Production("S", listOf("a", "A", "B", "b")),
                Production("A", listOf("a")),
                Production("B", listOf("b"))
            ),
            startSymbol = "S"
        )

        val result = transformer.transform(grammar)
        val transformed = result.grammar

        val isNfh = transformed.productions.all { production ->

            when {
                production.isEpsilon ->
                    production.left == transformed.startSymbol &&
                            transformed.productions.none {
                                transformed.startSymbol in it.right
                            }

                production.right.size == 1 ->
                    production.right.single() in transformed.terminalSet

                production.right.size == 2 ->
                    production.right.all {
                        it in transformed.nonTerminalSet
                    }

                else -> false
            }
        }

        assertTrue(isNfh)
    }

    @Test
    fun transformer_creates_helpers_for_terminals() {
        val grammar = Grammar(
            nonTerminals = listOf("S", "A"),
            terminals = listOf("a", "b"),
            productions = listOf(
                Production("S", listOf("a", "A")),
                Production("A", listOf("b"))
            ),
            startSymbol = "S"
        )

        val result = transformer.transform(grammar)

        assertTrue(
            result.grammar.nonTerminals.size >
                    grammar.nonTerminals.size
        )

        assertTrue(
            result.grammar.productions.any {
                it.left != "A" && it.right == listOf("a")
            }
        )
    }

    @Test
    fun transformer_generates_transformation_steps() {
        val grammar = Grammar(
            nonTerminals = listOf("S", "A", "B"),
            terminals = listOf("a", "b"),
            productions = listOf(
                Production("S", listOf("a", "A", "B")),
                Production("A", listOf("a")),
                Production("B", listOf("b"))
            ),
            startSymbol = "S"
        )

        val result = transformer.transform(grammar)

        assertFalse(result.steps.isEmpty())
    }

    @Test
    fun transformer_preserves_generated_chains() {
        val grammar = Grammar(
            nonTerminals = listOf("S", "A", "B"),
            terminals = listOf("a", "b"),
            productions = listOf(
                Production("S", listOf("a", "A", "B", "b")),
                Production("A", listOf("a")),
                Production("B", listOf("b"))
            ),
            startSymbol = "S"
        )

        val transformed = transformer.transform(grammar).grammar
        val generator = ChainGenerator()

        val range = ChainRange(0, 5)

        val originalChains = generator.generate(grammar, range)
        val cnfChains = generator.generate(transformed, range)

        assertEquals(originalChains, cnfChains)
    }


    private val generator = ChainGenerator()

    @Test
    fun generator_creates_all_chains_in_range() {
        val grammar = Grammar(
            nonTerminals = listOf("S", "A", "B"),
            terminals = listOf("a", "b"),
            productions = listOf(
                Production("S", listOf("A", "B")),
                Production("S", listOf("a")),
                Production("A", listOf("a", "A")),
                Production("A", listOf("a")),
                Production("B", listOf("b", "B")),
                Production("B", listOf("b"))
            ),
            startSymbol = "S"
        )

        val chains = generator.generate(
            grammar,
            ChainRange(1, 4)
        )

        assertEquals(
            setOf(
                "a",
                "ab",
                "aab",
                "abb",
                "aaab",
                "aabb",
                "abbb"
            ),
            chains
        )
    }

    @Test
    fun generator_correctly_handles_epsilon() {
        val grammar = Grammar(
            nonTerminals = listOf("S"),
            terminals = listOf("a"),
            productions = listOf(
                Production("S", emptyList())
            ),
            startSymbol = "S"
        )

        val chains = generator.generate(
            grammar,
            ChainRange(0, 0)
        )

        assertEquals(setOf(""), chains)
    }

    @Test
    fun generator_rejects_invalid_range() {
        val grammar = Grammar(
            nonTerminals = listOf("S"),
            terminals = listOf("a"),
            productions = listOf(
                Production("S", listOf("a"))
            ),
            startSymbol = "S"
        )

        assertThrows(IllegalArgumentException::class.java) {
            generator.generate(
                grammar,
                ChainRange(5, 2)
            )
        }
    }


    private val compareChains = CompareChainsUseCase()

    @Test
    fun comparison_returns_true_for_equal_sets() {
        val original = setOf("a", "aa", "ab", "b")
        val cnf = setOf("a", "aa", "ab", "b")

        val result = compareChains(original, cnf)

        assertTrue(result.isEquivalent)
        assertTrue(result.onlyInOriginal.isEmpty())
        assertTrue(result.onlyInNfh.isEmpty())
    }

    @Test
    fun comparison_detects_different_chains() {
        val original = setOf("a", "aa", "ab")
        val cnf = setOf("a", "aa", "bb")

        val result = compareChains(original, cnf)

        assertFalse(result.isEquivalent)

        assertEquals(setOf("ab"), result.onlyInOriginal)
        assertEquals(setOf("bb"), result.onlyInNfh)
    }

    @Test
    fun comparison_correctly_handles_empty_sets() {
        val result = compareChains(
            emptySet(),
            emptySet()
        )

        assertTrue(result.isEquivalent)
    }
}