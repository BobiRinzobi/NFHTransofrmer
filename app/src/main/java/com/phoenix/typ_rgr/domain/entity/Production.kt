package com.phoenix.typ_rgr.domain.entity

data class Production(
    val left: String,
    val right: List<String>,
) {
    val isEpsilon: Boolean
        get() = right.isEmpty()
}
