package com.phoenix.typ_rgr.domain.entity

data class TransformationResult(
    val grammar: Grammar,
    val steps: List<String>,
)
