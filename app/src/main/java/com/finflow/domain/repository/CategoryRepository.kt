package com.finflow.domain.repository

import com.finflow.domain.model.Category
import com.finflow.domain.model.CategoryType
import kotlinx.coroutines.flow.StateFlow

interface CategoryRepository {
    val categories: StateFlow<List<Category>>

    suspend fun addCustomCategory(
        name: String,
        type: CategoryType = CategoryType.EXPENSE
    ): Result<Category>

    fun findByNameOrDefault(name: String): Category
}
