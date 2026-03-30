package com.phuocpham.ai_visual_recipe_finder_kotlin.model

/**
 * Data class kết hợp ingredient name + quantity + unit.
 * Dùng cho kết quả JOIN query (thay vì Room @Relation).
 */
data class IngredientDetail(
    val name: String,
    val quantity: String?,
    val unit: String?
)
