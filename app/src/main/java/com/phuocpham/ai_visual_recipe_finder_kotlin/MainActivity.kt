package com.phuocpham.ai_visual_recipe_finder_kotlin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.phuocpham.ai_visual_recipe_finder_kotlin.ui.navigation.AppNavigation
import com.phuocpham.ai_visual_recipe_finder_kotlin.ui.theme.AivisualrecipefinderkotlinTheme

/**
 * Entry point — tương đương RecipeFinderApp.java.
 * Khởi tạo Compose theme + Navigation.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AivisualrecipefinderkotlinTheme {
                AppNavigation()
            }
        }
    }
}