package com.finflow.data.model

import com.finflow.domain.model.Category
import com.finflow.domain.model.CategoryType
import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    val id: String = "",
    val name: String = "",
    val type: String = "EXPENSE",
    val icon_name: String = "grid",
    val color_hex: String = "#F1F2F6",
    val is_custom: Boolean = false
) {
    fun toDomain() = Category(
        id = id,
        name = name,
        type = runCatching { CategoryType.valueOf(type) }.getOrDefault(CategoryType.EXPENSE),
        iconName = icon_name,
        colorHex = color_hex,
        isCustom = is_custom
    )
}
