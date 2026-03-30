package com.phuocpham.ai_visual_recipe_finder_kotlin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.IngredientDetail
import com.phuocpham.ai_visual_recipe_finder_kotlin.ui.theme.*
import com.phuocpham.ai_visual_recipe_finder_kotlin.viewmodel.RecipeDetailViewModel
import java.io.File
import java.util.Locale

/**
 * RecipeDetailScreen — tương đương RecipeDetailView.java.
 * Hiển thị ảnh hero, meta badges, ingredients, instructions (numbered steps).
 */
@Composable
fun RecipeDetailScreen(
    recipeId: String,
    onBack: () -> Unit,
    viewModel: RecipeDetailViewModel = viewModel()
) {
    val recipe by viewModel.recipe.collectAsState()
    val ingredients by viewModel.ingredients.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(recipeId) {
        viewModel.loadRecipe(recipeId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
    ) {
        // ========== Back button ==========
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Back", fontSize = 14.sp)
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary)
            }
        } else if (recipe == null) {
            // Not found
            Card(
                modifier = Modifier.padding(horizontal = 24.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = WarningBg)
            ) {
                Text(
                    text = "⚠ Recipe not found.",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 14.sp,
                    color = ErrorText
                )
            }
        } else {
            val r = recipe!!

            // ========== Card ==========
            Card(
                modifier = Modifier
                    .widthIn(max = 900.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column {
                    // Hero image
                    val imageModel = r.imageUrl?.let { url ->
                        if (url.startsWith("http")) url else File(url)
                    }
                    AsyncImage(
                        model = imageModel,
                        contentDescription = r.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                        contentScale = ContentScale.Crop
                    )

                    // Content
                    Column(
                        modifier = Modifier.padding(24.dp, 24.dp, 24.dp, 32.dp)
                    ) {
                        // Title
                        Text(
                            text = r.name,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary
                        )

                        // Description
                        if (!r.description.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = r.description,
                                fontSize = 16.sp,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Meta badges
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            MetaBadge("⏱", "30 mins")
                            MetaBadge("👥", "2 servings")
                            MetaBadge("👨‍🍳", "Easy")
                        }

                        HorizontalDivider(color = Border)
                        Spacer(modifier = Modifier.height(20.dp))

                        // Grid: Ingredients + Instructions
                        // On mobile, stack vertically
                        // Ingredients
                        IngredientsSection(ingredients)

                        Spacer(modifier = Modifier.height(24.dp))

                        // Instructions
                        InstructionsSection(r.getInstructionSteps())
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun MetaBadge(icon: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = icon, fontSize = 18.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, fontSize = 14.sp, color = TextSecondary)
    }
}

// ==================== Ingredients Section ====================

@Composable
private fun IngredientsSection(ingredients: List<IngredientDetail>) {
    Column {
        Text(
            text = "Ingredients",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (ingredients.isEmpty()) {
            Text(
                text = "No ingredients listed.",
                fontSize = 14.sp,
                color = TextSecondary
            )
        } else {
            ingredients.forEach { ri ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ri.name.replaceFirstChar { it.titlecase(Locale.getDefault()) },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    val qtyText = ri.quantity ?: ""
                    val unitText = if (ri.unit != null && ri.unit != "pcs") " ${ri.unit}" else ""
                    Text(
                        text = "$qtyText$unitText",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
                HorizontalDivider(color = Border.copy(alpha = 0.5f))
            }
        }
    }
}

// ==================== Instructions Section ====================

@Composable
private fun InstructionsSection(steps: List<String>) {
    Column {
        Text(
            text = "Instructions",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(12.dp))

        var stepNum = 0
        steps.forEach { step ->
            val cleanStep = step.replace(Regex("^\\d+\\.\\s*"), "").trim()
            if (cleanStep.isEmpty()) return@forEach
            stepNum++

            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Step number circle
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    color = Primary.copy(alpha = 0.1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stepNum.toString(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = cleanStep,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
