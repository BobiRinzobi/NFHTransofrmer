package com.phoenix.typ_rgr.domain.usecase

import com.phoenix.typ_rgr.domain.entity.GrammarComparison

class CompareChainsUseCase {
    operator fun invoke(original: Set<String>, nfh: Set<String>): GrammarComparison = GrammarComparison(
        onlyInOriginal = original - nfh,
        onlyInNfh = nfh - original,
    )
}
