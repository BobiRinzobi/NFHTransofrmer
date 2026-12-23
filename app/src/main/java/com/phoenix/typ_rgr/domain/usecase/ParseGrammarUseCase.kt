package com.phoenix.typ_rgr.domain.usecase

import com.phoenix.typ_rgr.domain.entity.Grammar
import com.phoenix.typ_rgr.domain.repository.GrammarRepository

class ParseGrammarUseCase(private val repository: GrammarRepository) {
    operator fun invoke(nonTerminals: String, terminals: String, start: String, rules: String): Grammar =
        repository.parse(nonTerminals, terminals, start, rules)
}
