package com.phuocpham.ai_visual_recipe_finder_kotlin.service

import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Recipe

/**
 * Kết quả trả về từ AI identify ingredients.
 * Tương đương Map<String, Object> trong GeminiService.java.
 */
data class AiResult(
    val identifiedIngredients: List<String> = emptyList(),
    val suggestedRecipes: List<Recipe> = emptyList()
)
