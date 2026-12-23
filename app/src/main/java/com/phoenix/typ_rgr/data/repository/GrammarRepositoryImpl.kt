package com.phoenix.typ_rgr.data.repository

import com.phoenix.typ_rgr.data.parser.GrammarParser
import com.phoenix.typ_rgr.domain.entity.Grammar
import com.phoenix.typ_rgr.domain.repository.GrammarRepository


class GrammarRepositoryImpl(
    private val parser: GrammarParser,
) : GrammarRepository {

    override fun parse(
        nonTerminalsText: String,
        terminalsText: String,
        startSymbol: String,
        rulesText: String,
    ): Grammar = parser.parse(nonTerminalsText, terminalsText, startSymbol, rulesText)
}
