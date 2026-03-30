package com.phuocpham.ai_visual_recipe_finder_kotlin.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.phuocpham.ai_visual_recipe_finder_kotlin.ui.screen.HomeScreen
import com.phuocpham.ai_visual_recipe_finder_kotlin.ui.screen.RecipeDetailScreen
import com.phuocpham.ai_visual_recipe_finder_kotlin.ui.screen.RecipesScreen
import com.phuocpham.ai_visual_recipe_finder_kotlin.ui.theme.*

/**
 * Navigation chính — thay thế stack-based navigation trong RecipeFinderApp.java.
 * Sử dụng Jetpack Navigation Compose.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    Scaffold(
        topBar = {
            // Header — tương đương createHeader() trong RecipeFinderApp.java
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            navController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                    ) {
                        Text(text = "👨‍🍳", fontSize = 26.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Visual Recipe Finder",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary
                        )
                    }
                },
                actions = {
                    OutlinedButton(
                        onClick = {
                            navController.navigate("recipes") {
                                launchSingleTop = true
                            }
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "📚 Recipes",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Surface
                )
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    onViewRecipe = { recipeId ->
                        navController.navigate("recipe/$recipeId")
                    }
                )
            }

            composable("recipes") {
                RecipesScreen(
                    onViewRecipe = { recipeId ->
                        navController.navigate("recipe/$recipeId")
                    }
                )
            }

            composable(
                route = "recipe/{recipeId}",
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
                RecipeDetailScreen(
                    recipeId = recipeId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
