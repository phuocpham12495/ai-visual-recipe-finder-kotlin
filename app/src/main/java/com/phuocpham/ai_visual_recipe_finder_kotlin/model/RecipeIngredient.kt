package com.phuocpham.ai_visual_recipe_finder_kotlin.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Ignore
import androidx.room.Index

/**
 * Model liên kết recipe ↔ ingredient — tương ứng bảng "recipe_ingredients".
 * Chuyển từ RecipeIngredient.java.
 */
@Entity(
    tableName = "recipe_ingredients",
    primaryKeys = ["recipe_id", "ingredient_id"],
    indices = [Index(value = ["ingredient_id"])],
    foreignKeys = [
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["id"],
            childColumns = ["recipe_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Ingredient::class,
            parentColumns = ["id"],
            childColumns = ["ingredient_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RecipeIngredient(
    @ColumnInfo(name = "recipe_id")
    val recipeId: String,

    @ColumnInfo(name = "ingredient_id")
    val ingredientId: String,

    val quantity: String? = null,

    val unit: String? = null,

    @Ignore
    val name: String? = null
) {
    // Room constructor without @Ignore fields
    constructor(
        recipeId: String,
        ingredientId: String,
        quantity: String?,
        unit: String?
    ) : this(recipeId, ingredientId, quantity, unit, null)
}
