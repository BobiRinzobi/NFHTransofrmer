package com.phoenix.typ_rgr.domain.entity

data class GrammarComparison(
    val onlyInOriginal: Set<String>,
    val onlyInNfh: Set<String>,
) {
    val isEquivalent: Boolean
        get() = onlyInOriginal.isEmpty() && onlyInNfh.isEmpty()
}
