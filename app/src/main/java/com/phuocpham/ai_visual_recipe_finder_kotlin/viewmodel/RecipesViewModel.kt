package com.phuocpham.ai_visual_recipe_finder_kotlin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.phuocpham.ai_visual_recipe_finder_kotlin.BuildConfig
import com.phuocpham.ai_visual_recipe_finder_kotlin.data.AppDatabase
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Recipe
import com.phuocpham.ai_visual_recipe_finder_kotlin.service.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * ViewModel cho RecipesScreen — quản lý CRUD + phân trang.
 * Tương đương logic trong RecipesView.java.
 */
class RecipesViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).recipeDao()
    private val geminiService = GeminiService(BuildConfig.GEMINI_API_KEY)

    // Recipe list
    private val _recipes = MutableStateFlow<List<Recipe>>(emptyList())
    val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    // Pagination
    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()
    val recipesPerPage = 5

    // Form state
    private val _isFormVisible = MutableStateFlow(false)
    val isFormVisible: StateFlow<Boolean> = _isFormVisible.asStateFlow()

    private val _editingId = MutableStateFlow<String?>(null)
    val editingId: StateFlow<String?> = _editingId.asStateFlow()

    // Form fields
    private val _formName = MutableStateFlow("")
    val formName: StateFlow<String> = _formName.asStateFlow()

    private val _formDescription = MutableStateFlow("")
    val formDescription: StateFlow<String> = _formDescription.asStateFlow()

    private val _formImageUrl = MutableStateFlow("")
    val formImageUrl: StateFlow<String> = _formImageUrl.asStateFlow()

    private val _formInstructions = MutableStateFlow("")
    val formInstructions: StateFlow<String> = _formInstructions.asStateFlow()

    // Image generation
    private val _isGeneratingImage = MutableStateFlow(false)
    val isGeneratingImage: StateFlow<Boolean> = _isGeneratingImage.asStateFlow()

    // Error / message
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        loadRecipes()
    }

    fun loadRecipes() {
        viewModelScope.launch {
            _recipes.value = dao.getAllRecipes()
        }
    }

    // ==================== Pagination ====================

    fun getTotalPages(): Int {
        val total = _recipes.value.size
        return if (total == 0) 1 else ((total - 1) / recipesPerPage) + 1
    }

    fun getPagedRecipes(): List<Recipe> {
        val all = _recipes.value
        val fromIndex = (_currentPage.value - 1) * recipesPerPage
        val toIndex = minOf(fromIndex + recipesPerPage, all.size)
        return if (fromIndex < all.size) all.subList(fromIndex, toIndex) else emptyList()
    }

    fun nextPage() {
        if (_currentPage.value < getTotalPages()) {
            _currentPage.value++
        }
    }

    fun previousPage() {
        if (_currentPage.value > 1) {
            _currentPage.value--
        }
    }

    // ==================== Form ====================

    fun showCreateForm() {
        _editingId.value = null
        _formName.value = ""
        _formDescription.value = ""
        _formImageUrl.value = ""
        _formInstructions.value = ""
        _isFormVisible.value = true
    }

    fun showEditForm(recipe: Recipe) {
        _editingId.value = recipe.id
        _formName.value = recipe.name
        _formDescription.value = recipe.description ?: ""
        _formImageUrl.value = recipe.imageUrl ?: ""
        _formInstructions.value = ""
        _isFormVisible.value = true
    }

    fun hideForm() {
        _isFormVisible.value = false
    }

    fun updateFormName(value: String) { _formName.value = value }
    fun updateFormDescription(value: String) { _formDescription.value = value }
    fun updateFormImageUrl(value: String) { _formImageUrl.value = value }
    fun updateFormInstructions(value: String) { _formInstructions.value = value }

    fun submitForm() {
        val name = _formName.value.trim()
        if (name.isEmpty()) {
            _message.value = "Name is required!"
            return
        }

        viewModelScope.launch {
            val desc = _formDescription.value.trim()
            val imgUrl = _formImageUrl.value.trim().ifEmpty { null }
            val instr = _formInstructions.value.trim().replace("\n", "\\n")
            val editId = _editingId.value

            if (editId != null) {
                dao.updateRecipe(editId, name, desc, instr, imgUrl)
            } else {
                val id = "REC_${System.currentTimeMillis()}_${(Math.random() * 1000).toInt()}"
                dao.insertRecipe(
                    Recipe(id, name, desc, instr, imgUrl ?: "https://placehold.co/800x600?text=Recipe")
                )
            }

            _isFormVisible.value = false
            loadRecipes()
        }
    }

    // ==================== Delete ====================

    fun deleteRecipe(id: String) {
        viewModelScope.launch {
            // Delete local image if exists
            val imageUrl = dao.getRecipeImageUrl(id)
            if (imageUrl != null && imageUrl.contains("uploads")) {
                try {
                    val file = File(imageUrl)
                    if (file.exists()) file.delete()
                } catch (_: Exception) {}
            }

            dao.deleteRecipeIngredients(id)
            dao.deleteRecipe(id)
            loadRecipes()
        }
    }

    // ==================== Generate AI Image ====================

    fun generateImage() {
        val name = _formName.value.trim()
        if (name.isEmpty()) {
            _message.value = "Please enter a Recipe Name first!"
            return
        }

        viewModelScope.launch {
            _isGeneratingImage.value = true
            try {
                val path = geminiService.generateRecipeImage(name, getApplication())
                if (path != null) {
                    _formImageUrl.value = path
                } else {
                    _message.value = "Failed to generate image."
                }
            } catch (e: Exception) {
                _message.value = "Failed to generate image: ${e.message}"
            } finally {
                _isGeneratingImage.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
