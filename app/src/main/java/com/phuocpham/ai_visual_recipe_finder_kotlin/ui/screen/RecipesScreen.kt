package com.phuocpham.ai_visual_recipe_finder_kotlin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Recipe
import com.phuocpham.ai_visual_recipe_finder_kotlin.ui.theme.*
import com.phuocpham.ai_visual_recipe_finder_kotlin.viewmodel.RecipesViewModel
import java.io.File

/**
 * RecipesScreen — tương đương RecipesView.java.
 * Danh sách recipe + CRUD + phân trang + form create/edit + AI image generation.
 */
@Composable
fun RecipesScreen(
    onViewRecipe: (String) -> Unit,
    viewModel: RecipesViewModel = viewModel()
) {
    val recipes by viewModel.recipes.collectAsState()
    val currentPage by viewModel.currentPage.collectAsState()
    val isFormVisible by viewModel.isFormVisible.collectAsState()
    val editingId by viewModel.editingId.collectAsState()
    val formName by viewModel.formName.collectAsState()
    val formDescription by viewModel.formDescription.collectAsState()
    val formImageUrl by viewModel.formImageUrl.collectAsState()
    val formInstructions by viewModel.formInstructions.collectAsState()
    val isGeneratingImage by viewModel.isGeneratingImage.collectAsState()
    val message by viewModel.message.collectAsState()

    // Delete confirmation
    var showDeleteDialog by remember { mutableStateOf<String?>(null) }

    // Refresh on composition
    LaunchedEffect(Unit) {
        viewModel.loadRecipes()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ========== Header ==========
        Row(
            modifier = Modifier
                .widthIn(max = 800.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recipe Manager",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = { viewModel.showCreateForm() },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Add Recipe",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }

        // ========== Form ==========
        if (isFormVisible) {
            Spacer(modifier = Modifier.height(16.dp))
            RecipeForm(
                title = if (editingId != null) "Edit Recipe" else "Create New Recipe",
                name = formName,
                description = formDescription,
                imageUrl = formImageUrl,
                instructions = formInstructions,
                isGenerating = isGeneratingImage,
                isEditing = editingId != null,
                onNameChange = viewModel::updateFormName,
                onDescriptionChange = viewModel::updateFormDescription,
                onImageUrlChange = viewModel::updateFormImageUrl,
                onInstructionsChange = viewModel::updateFormInstructions,
                onGenerateImage = viewModel::generateImage,
                onSubmit = viewModel::submitForm,
                onClose = viewModel::hideForm
            )
        }

        // ========== Message ==========
        message?.let { msg ->
            Spacer(modifier = Modifier.height(12.dp))
            Snackbar(
                modifier = Modifier.widthIn(max = 800.dp),
                action = {
                    TextButton(onClick = { viewModel.clearMessage() }) {
                        Text("Dismiss")
                    }
                }
            ) {
                Text(msg)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ========== Recipe List ==========
        if (recipes.isEmpty()) {
            Text(
                text = "No recipes found in the database.",
                fontSize = 16.sp,
                color = TextSecondary,
                modifier = Modifier.padding(40.dp)
            )
        } else {
            val pagedRecipes = viewModel.getPagedRecipes()
            val totalPages = viewModel.getTotalPages()

            pagedRecipes.forEach { recipe ->
                RecipeRow(
                    recipe = recipe,
                    onView = { onViewRecipe(recipe.id) },
                    onEdit = { viewModel.showEditForm(recipe) },
                    onDelete = { showDeleteDialog = recipe.id }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Pagination
            if (recipes.size > viewModel.recipesPerPage) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.widthIn(max = 800.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.previousPage() },
                        enabled = currentPage > 1,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Previous", fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Page $currentPage of $totalPages",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.width(16.dp))

                    OutlinedButton(
                        onClick = { viewModel.nextPage() },
                        enabled = currentPage < totalPages,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Next", fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }

    // ========== Delete Confirmation Dialog ==========
    showDeleteDialog?.let { recipeId ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete Recipe") },
            text = { Text("Are you sure you want to delete this recipe?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteRecipe(recipeId)
                        showDeleteDialog = null
                    }
                ) {
                    Text("Delete", color = ErrorText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ==================== Recipe Row ====================

@Composable
private fun RecipeRow(
    recipe: Recipe,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.widthIn(max = 800.dp).fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp, 12.dp, 16.dp, 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail
            val imageModel = recipe.imageUrl?.let { url ->
                if (url.startsWith("http")) url else File(url)
            }
            AsyncImage(
                model = imageModel,
                contentDescription = recipe.name,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recipe.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = recipe.description?.ifEmpty { "No description available." } ?: "No description available.",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Actions
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onView,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("View", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                FilledTonalButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = EditButtonBg,
                        contentColor = EditButtonText
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                }

                FilledTonalButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = DeleteButtonBg,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// ==================== Recipe Form ====================

@Composable
private fun RecipeForm(
    title: String,
    name: String,
    description: String,
    imageUrl: String,
    instructions: String,
    isGenerating: Boolean,
    isEditing: Boolean,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onImageUrlChange: (String) -> Unit,
    onInstructionsChange: (String) -> Unit,
    onGenerateImage: () -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit
) {
    Card(
        modifier = Modifier.widthIn(max = 800.dp).fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            // Title bar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Name
            Text("Recipe Name", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                placeholder = { Text("e.g. Delicious Pasta") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            Text("Description", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                placeholder = { Text("Short description...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Image URL + Generate
            Text("Image URL", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = onImageUrlChange,
                    placeholder = { Text("https://... or local path") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onGenerateImage,
                    enabled = !isGenerating,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isGenerating) "Generating..." else "✨ AI Image",
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Instructions
            Text("Instructions (one step per line)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = instructions,
                onValueChange = onInstructionsChange,
                placeholder = { Text("Step 1...\nStep 2...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                shape = RoundedCornerShape(8.dp),
                minLines = 4
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Submit
            Button(
                onClick = onSubmit,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text(
                    text = if (isEditing) "Update Recipe" else "Create Recipe",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
