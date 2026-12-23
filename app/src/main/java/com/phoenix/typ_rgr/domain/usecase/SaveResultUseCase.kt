package com.phoenix.typ_rgr.domain.usecase

import com.phoenix.typ_rgr.domain.repository.ResultRepository

class SaveResultUseCase(private val repository: ResultRepository) {
    suspend operator fun invoke(content: String): String = repository.saveResult(content)
}
