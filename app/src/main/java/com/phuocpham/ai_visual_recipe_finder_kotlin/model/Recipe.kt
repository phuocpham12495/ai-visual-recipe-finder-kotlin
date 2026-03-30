package com.phuocpham.ai_visual_recipe_finder_kotlin.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

/**
 * Model công thức nấu ăn — tương ứng bảng "recipes" trong SQLite.
 * Chuyển từ Recipe.java (JavaFX) sang Room Entity (Android).
 */
@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey
    val id: String,

    val name: String,

    val description: String? = null,

    val instructions: String? = null,

    @ColumnInfo(name = "image_url")
    val imageUrl: String? = null,

    @Ignore
    val ingredients: List<RecipeIngredient> = emptyList(),

    @Ignore
    val matchCount: Int = 0
) {
    // Room requires a constructor without @Ignore fields
    constructor(
        id: String,
        name: String,
        description: String?,
        instructions: String?,
        imageUrl: String?
    ) : this(id, name, description, instructions, imageUrl, emptyList(), 0)

    /**
     * Trả về instructions dạng List<String> (tách theo "\\n").
     */
    fun getInstructionSteps(): List<String> {
        if (instructions.isNullOrEmpty()) return emptyList()
        return instructions.split("\\n")
    }
}
