package com.phoenix.typ_rgr.domain.usecase

import com.phoenix.typ_rgr.domain.entity.ChainRange
import com.phoenix.typ_rgr.domain.entity.Grammar
import com.phoenix.typ_rgr.domain.service.ChainGenerator

class GenerateChainsUseCase(private val generator: ChainGenerator) {
    operator fun invoke(grammar: Grammar, range: ChainRange): Set<String> = generator.generate(grammar, range)
}
