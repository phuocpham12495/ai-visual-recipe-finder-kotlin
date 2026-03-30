package com.phuocpham.ai_visual_recipe_finder_kotlin.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Ingredient
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Recipe
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.RecipeIngredient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Room Database — thay thế DatabaseManager.java (singleton + schema init + seed data).
 * Tự động tạo bảng từ Entity annotations.
 */
@Database(
    entities = [Recipe::class, Ingredient::class, RecipeIngredient::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun recipeDao(): RecipeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "recipes.db"
                )
                    .addCallback(SeedDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    /**
     * Callback để seed dữ liệu mẫu khi DB được tạo lần đầu.
     * Tương đương seedData() trong DatabaseManager.java.
     */
    private class SeedDatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    seedData(database.recipeDao())
                }
            }
        }

        private suspend fun seedData(dao: RecipeDao) {
            // Recipes
            dao.insertRecipe(
                Recipe(
                    id = "R1",
                    name = "Fried Eggs",
                    description = "Classic sunny-side up eggs",
                    instructions = "1. Heat oil in pan.\\n2. Crack eggs.\\n3. Fry until whites are set.\\n4. Sprinkle salt.",
                    imageUrl = "https://images.unsplash.com/photo-1525351484163-7529414344d8?w=800&q=80"
                )
            )
            dao.insertRecipe(
                Recipe(
                    id = "R2",
                    name = "Chicken Broccoli Stir-fry",
                    description = "Healthy and quick stir-fry",
                    instructions = "1. Cut chicken into cubes.\\n2. Stir fry chicken until brown.\\n3. Add broccoli and soy sauce.\\n4. Cook for 5 mins.",
                    imageUrl = "https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=800&q=80"
                )
            )
            dao.insertRecipe(
                Recipe(
                    id = "R3",
                    name = "Tomato Soup",
                    description = "Warm and comforting soup",
                    instructions = "1. Chop tomatoes and onion.\\n2. Sauté garlic and onion.\\n3. Add tomatoes and simmer.\\n4. Blend until smooth.",
                    imageUrl = "https://images.unsplash.com/photo-1547592180-85f173990554?w=800&q=80"
                )
            )

            // Ingredients
            val ingredients = listOf(
                Ingredient("I1", "egg"), Ingredient("I2", "oil"), Ingredient("I3", "salt"),
                Ingredient("I4", "chicken breast"), Ingredient("I5", "broccoli"),
                Ingredient("I6", "soy sauce"), Ingredient("I7", "tomato"),
                Ingredient("I8", "garlic"), Ingredient("I9", "onion"),
                Ingredient("I10", "carrot"), Ingredient("I11", "potato")
            )
            ingredients.forEach { dao.insertIngredient(it) }

            // Recipe ↔ Ingredient mapping
            val mappings = listOf(
                RecipeIngredient("R1", "I1", "2", "pcs"),
                RecipeIngredient("R1", "I2", "1", "tbsp"),
                RecipeIngredient("R1", "I3", "1", "pinch"),
                RecipeIngredient("R2", "I4", "200", "g"),
                RecipeIngredient("R2", "I5", "100", "g"),
                RecipeIngredient("R2", "I6", "2", "tbsp"),
                RecipeIngredient("R3", "I7", "3", "pcs"),
                RecipeIngredient("R3", "I8", "2", "cloves"),
                RecipeIngredient("R3", "I9", "1", "pcs")
            )
            mappings.forEach { dao.insertRecipeIngredient(it) }
        }
    }
}
