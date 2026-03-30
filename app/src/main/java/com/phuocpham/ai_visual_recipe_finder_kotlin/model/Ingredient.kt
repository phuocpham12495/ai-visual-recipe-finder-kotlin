package com.phuocpham.ai_visual_recipe_finder_kotlin.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Model nguyên liệu — tương ứng bảng "ingredients" trong SQLite.
 * Chuyển từ Ingredient.java.
 */
@Entity(tableName = "ingredients")
data class Ingredient(
    @PrimaryKey
    val id: String,

    val name: String
)
