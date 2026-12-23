package com.phoenix.typ_rgr.domain.usecase

import com.phoenix.typ_rgr.domain.entity.Grammar
import com.phoenix.typ_rgr.domain.entity.TransformationResult
import com.phoenix.typ_rgr.domain.service.NfhTransformer

class ConvertToNFHUseCase(private val transformer: NfhTransformer) {
    operator fun invoke(grammar: Grammar): TransformationResult = transformer.transform(grammar)
}
