package com.phoenix.typ_rgr.domain.usecase

import com.phoenix.typ_rgr.domain.entity.Grammar
import com.phoenix.typ_rgr.domain.service.GrammarValidator

class ValidateGrammarUseCase(private val validator: GrammarValidator) {
    operator fun invoke(grammar: Grammar): List<String> = validator.validate(grammar)
}
