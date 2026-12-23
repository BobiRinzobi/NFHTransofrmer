package com.phoenix.typ_rgr.domain.repository

interface ResultRepository {
    suspend fun saveResult(content: String): String
}
