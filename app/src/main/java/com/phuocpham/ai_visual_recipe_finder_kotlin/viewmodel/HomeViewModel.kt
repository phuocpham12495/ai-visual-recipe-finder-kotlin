package com.phuocpham.ai_visual_recipe_finder_kotlin.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.phuocpham.ai_visual_recipe_finder_kotlin.BuildConfig
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Recipe
import com.phuocpham.ai_visual_recipe_finder_kotlin.service.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel cho HomeScreen — quản lý state upload ảnh + AI identify.
 * Tương đương logic trong HomeView.java.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val geminiService = GeminiService(BuildConfig.GEMINI_API_KEY)

    // State
    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _identifiedIngredients = MutableStateFlow<List<String>>(emptyList())
    val identifiedIngredients: StateFlow<List<String>> = _identifiedIngredients.asStateFlow()

    private val _suggestedRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val suggestedRecipes: StateFlow<List<Recipe>> = _suggestedRecipes.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun setSelectedImage(uri: Uri) {
        _selectedImageUri.value = uri
        // Clear previous results
        _identifiedIngredients.value = emptyList()
        _suggestedRecipes.value = emptyList()
        _error.value = null
    }

    fun identifyIngredients() {
        val uri = _selectedImageUri.value ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = geminiService.identifyIngredients(uri, getApplication())

                if (result.identifiedIngredients.isEmpty()) {
                    _error.value = "No clear ingredients found, please try another image."
                } else {
                    _identifiedIngredients.value = result.identifiedIngredients
                    _suggestedRecipes.value = result.suggestedRecipes
                }
            } catch (e: Exception) {
                _error.value = "An error occurred: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
