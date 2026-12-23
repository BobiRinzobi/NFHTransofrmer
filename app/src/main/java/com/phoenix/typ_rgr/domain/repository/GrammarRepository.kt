package com.phoenix.typ_rgr.domain.repository

import com.phoenix.typ_rgr.domain.entity.Grammar

interface GrammarRepository {
    fun parse(
        nonTerminalsText: String,
        terminalsText: String,
        startSymbol: String,
        rulesText: String,
    ): Grammar
}
