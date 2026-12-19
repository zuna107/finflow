package com.finflow.data.repository

import com.finflow.data.remote.FirestoreDataSource
import com.finflow.domain.model.Category
import com.finflow.domain.model.CategoryType
import com.finflow.domain.repository.CategoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class CategoryRepositoryImpl(
    private val firestoreDataSource: FirestoreDataSource
) : CategoryRepository {

    override val categories: StateFlow<List<Category>> = firestoreDataSource.categories

    override suspend fun addCustomCategory(
        name: String,
        type: CategoryType
    ): Result<Category> = withContext(Dispatchers.IO) {
        runCatching {
            require(name.trim().isNotEmpty()) { "Nama kategori tidak boleh kosong" }
            firestoreDataSource.addCustomCategory(name, type)
        }
    }

    override fun findByNameOrDefault(name: String): Category {
        val current = firestoreDataSource.categories.value
        return current.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
            ?: current.firstOrNull { it.id == "others" }
            ?: Category("others", "Others", CategoryType.EXPENSE, "grid", "#E2E8F0")
    }
}
