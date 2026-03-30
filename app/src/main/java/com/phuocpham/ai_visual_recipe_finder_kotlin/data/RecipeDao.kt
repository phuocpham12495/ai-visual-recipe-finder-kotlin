package com.phuocpham.ai_visual_recipe_finder_kotlin.data

import androidx.room.*
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Ingredient
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.IngredientDetail
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Recipe
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.RecipeIngredient

/**
 * Room DAO — thay thế các phương thức CRUD trong DatabaseManager.java.
 * Sử dụng suspend functions cho coroutines.
 */
@Dao
interface RecipeDao {

    // ==================== Recipe queries ====================

    /** Lấy tất cả recipes (danh sách tóm tắt) — tương đương GET /api/recipes */
    @SuppressWarnings("RoomWarnings.QUERY_MISMATCH")
    @Query("SELECT id, name, description, image_url FROM recipes ORDER BY id DESC")
    suspend fun getAllRecipes(): List<Recipe>

    /** Lấy chi tiết recipe — tương đương GET /api/recipes/:id */
    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getRecipeById(id: String): Recipe?

    /** Đếm tổng số recipes */
    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun getRecipeCount(): Int

    // ==================== Ingredient queries ====================

    /** Lấy danh sách ingredients của recipe (JOIN) */
    @Query("""
        SELECT i.name, ri.quantity, ri.unit
        FROM recipe_ingredients ri
        JOIN ingredients i ON ri.ingredient_id = i.id
        WHERE ri.recipe_id = :recipeId
    """)
    suspend fun getRecipeIngredients(recipeId: String): List<IngredientDetail>

    /** Tìm ingredient theo name */
    @Query("SELECT id FROM ingredients WHERE name = :name LIMIT 1")
    suspend fun getIngredientIdByName(name: String): String?

    // ==================== Insert operations ====================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: Recipe)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIngredient(ingredient: Ingredient)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipeIngredient(recipeIngredient: RecipeIngredient)

    // ==================== Update operations ====================

    @Query("""
        UPDATE recipes SET 
            name = COALESCE(:name, name), 
            description = COALESCE(:description, description), 
            instructions = COALESCE(:instructions, instructions), 
            image_url = COALESCE(:imageUrl, image_url) 
        WHERE id = :id
    """)
    suspend fun updateRecipe(
        id: String,
        name: String?,
        description: String?,
        instructions: String?,
        imageUrl: String?
    ): Int

    // ==================== Delete operations ====================

    /** Xóa recipe — CASCADE sẽ tự xóa recipe_ingredients */
    @Query("DELETE FROM recipes WHERE id = :id")
    suspend fun deleteRecipe(id: String): Int

    @Query("DELETE FROM recipe_ingredients WHERE recipe_id = :recipeId")
    suspend fun deleteRecipeIngredients(recipeId: String)

    /** Lấy image_url để xóa file local nếu cần */
    @Query("SELECT image_url FROM recipes WHERE id = :id")
    suspend fun getRecipeImageUrl(id: String): String?
}
