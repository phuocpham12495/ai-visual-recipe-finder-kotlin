package com.phuocpham.ai_visual_recipe_finder_kotlin.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Recipe
import com.phuocpham.ai_visual_recipe_finder_kotlin.ui.components.RecipeCard
import com.phuocpham.ai_visual_recipe_finder_kotlin.ui.theme.*
import com.phuocpham.ai_visual_recipe_finder_kotlin.viewmodel.HomeViewModel

/**
 * HomeScreen — tương đương HomeView.java.
 * Upload ảnh → AI nhận diện nguyên liệu → gợi ý công thức.
 */
@Composable
fun HomeScreen(
    onViewRecipe: (String) -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val selectedImageUri by viewModel.selectedImageUri.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val identifiedIngredients by viewModel.identifiedIngredients.collectAsState()
    val suggestedRecipes by viewModel.suggestedRecipes.collectAsState()
    val error by viewModel.error.collectAsState()

    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setSelectedImage(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ========== Header Section ==========
        Text(
            text = "What's in your fridge?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Upload a photo of your ingredients and we'll suggest recipes for you.",
            fontSize = 15.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ========== Upload Card ==========
        Card(
            modifier = Modifier.widthIn(max = 560.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Upload zone
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (selectedImageUri != null) 280.dp else 240.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(2.dp, Border, RoundedCornerShape(12.dp))
                        .background(SurfaceVariant)
                        .clickable { galleryLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Selected image",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "📷", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap to select image",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Supports JPG, PNG, WEBP (max 5MB)",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Identify button
                Button(
                    onClick = { viewModel.identifyIngredients() },
                    enabled = selectedImageUri != null && !isLoading,
                    modifier = Modifier
                        .widthIn(max = 300.dp)
                        .height(44.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        disabledContainerColor = Primary.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = "🔍  Identify Ingredients",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }

        // ========== Loading ==========
        if (isLoading) {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(32.dp),
                    color = Primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Identifying ingredients and searching recipes...",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }

        // ========== Error ==========
        error?.let { errorMsg ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.widthIn(max = 600.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = WarningBg)
            ) {
                Text(
                    text = "⚠ Error: $errorMsg",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = ErrorText
                )
            }
        }

        // ========== Identified Ingredients ==========
        if (identifiedIngredients.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            IdentifiedIngredientsSection(identifiedIngredients)
        }

        // ========== Suggested Recipes ==========
        if (suggestedRecipes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            RecipeSuggestionsSection(suggestedRecipes, onViewRecipe)
        }
    }
}

// ==================== Identified Ingredients Section ====================

@Composable
private fun IdentifiedIngredientsSection(ingredients: List<String>) {
    Card(
        modifier = Modifier.widthIn(max = 600.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "✅  Identified Ingredients",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Flow layout using LazyRow or wrapping
            FlowRow(ingredients)
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun FlowRow(ingredients: List<String>) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ingredients.forEach { ing ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = AccentGreenBg
            ) {
                Text(
                    text = "✓ $ing",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = AccentGreenText
                )
            }
        }
    }
}

// ==================== Recipe Suggestions Section ====================

@Composable
private fun RecipeSuggestionsSection(
    recipes: List<Recipe>,
    onViewRecipe: (String) -> Unit
) {
    Column(modifier = Modifier.widthIn(max = 800.dp)) {
        Text(
            text = "🍽  Suggested Recipes",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Based on the ingredients we found, here's what you can make:",
            fontSize = 14.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(recipes) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    onClick = { onViewRecipe(recipe.id) }
                )
            }
        }
    }
}
