package com.phoenix.typ_rgr.data.repository

import android.content.Context
import com.phoenix.typ_rgr.domain.repository.ResultRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ResultRepositoryImpl(
    private val context: Context,
) : ResultRepository {

    override suspend fun saveResult(content: String): String = withContext(Dispatchers.IO) {
        val file = File(context.filesDir, "grammar_result.txt")
        file.writeText(content, Charsets.UTF_8)
        file.absolutePath
    }
}
