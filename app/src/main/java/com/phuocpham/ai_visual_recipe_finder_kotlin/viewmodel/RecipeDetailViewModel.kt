package com.phuocpham.ai_visual_recipe_finder_kotlin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.phuocpham.ai_visual_recipe_finder_kotlin.data.AppDatabase
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.IngredientDetail
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Recipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel cho RecipeDetailScreen — load recipe chi tiết với ingredients.
 * Tương đương logic trong RecipeDetailView.java.
 */
class RecipeDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).recipeDao()

    private val _recipe = MutableStateFlow<Recipe?>(null)
    val recipe: StateFlow<Recipe?> = _recipe.asStateFlow()

    private val _ingredients = MutableStateFlow<List<IngredientDetail>>(emptyList())
    val ingredients: StateFlow<List<IngredientDetail>> = _ingredients.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadRecipe(recipeId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _recipe.value = dao.getRecipeById(recipeId)
            _ingredients.value = dao.getRecipeIngredients(recipeId)
            _isLoading.value = false
        }
    }
}
