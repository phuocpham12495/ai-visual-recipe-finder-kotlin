package com.phuocpham.ai_visual_recipe_finder_kotlin.service

import android.content.Context
import android.net.Uri
import android.util.Base64
import com.google.gson.*
import com.phuocpham.ai_visual_recipe_finder_kotlin.data.AppDatabase
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Ingredient
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.Recipe
import com.phuocpham.ai_visual_recipe_finder_kotlin.model.RecipeIngredient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Dịch vụ gọi Gemini AI API — chuyển từ GeminiService.java.
 * Sử dụng OkHttp + Kotlin Coroutines thay vì java.net.http.HttpClient.
 */
class GeminiService(private val apiKey: String) {

    companion object {
        private const val GEMINI_API_BASE = "https://generativelanguage.googleapis.com/v1beta"
        private const val GEMINI_MODEL = "gemini-2.5-flash"
        private const val IMAGEN_MODEL = "imagen-4.0-fast-generate-001"
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    // ==================== Identify Ingredients from Image ====================

    /**
     * Gửi ảnh tới Gemini để nhận diện nguyên liệu + gợi ý công thức.
     * Tương đương: identifyIngredients(File) trong GeminiService.java.
     */
    suspend fun identifyIngredients(imageUri: Uri, context: Context): AiResult =
        withContext(Dispatchers.IO) {
            // Đọc ảnh từ ContentResolver và chuyển sang base64
            val inputStream = context.contentResolver.openInputStream(imageUri)
                ?: throw RuntimeException("Cannot open image URI")
            val imageBytes = inputStream.readBytes()
            inputStream.close()

            val base64Data = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
            val mimeType = getMimeType(context, imageUri)

            // Tạo prompt (giống hệt Java version)
            val prompt = """
                You are a chef AI. Identify raw food ingredients in this image.
                If no food found, return exactly: {"identifiedIngredients": [], "suggestedRecipes": []}
                Otherwise, suggest 2 concise recipes.
                Return ONLY valid JSON (no markdown).
                {
                  "identifiedIngredients": ["ingredient1"],
                  "suggestedRecipes": [
                    {
                      "name": "Recipe Name",
                      "description": "Short description.",
                      "match_count": 1,
                      "ingredients": [
                        {"name": "ingredient1", "quantity": "1", "unit": "pcs"}
                      ],
                      "instructions": ["Step 1"]
                    }
                  ]
                }
                IMPORTANT: Keep instructions incredibly brief (max 2 steps). Limit output size.
            """.trimIndent()

            // Build request body
            val requestBody = JsonObject().apply {
                val contents = JsonArray().apply {
                    add(JsonObject().apply {
                        addProperty("role", "user")
                        add("parts", JsonArray().apply {
                            // Text part
                            add(JsonObject().apply { addProperty("text", prompt) })
                            // Image part
                            add(JsonObject().apply {
                                add("inlineData", JsonObject().apply {
                                    addProperty("mimeType", mimeType)
                                    addProperty("data", base64Data)
                                })
                            })
                        })
                    })
                }
                add("contents", contents)

                add("generationConfig", JsonObject().apply {
                    addProperty("responseMimeType", "application/json")
                    addProperty("maxOutputTokens", 8192)
                })
            }

            // Gửi request
            val url = "$GEMINI_API_BASE/models/$GEMINI_MODEL:generateContent?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = httpClient.newCall(request).execute()

            if (!response.isSuccessful) {
                throw RuntimeException("Gemini API error: ${response.code} - ${response.body?.string()}")
            }

            val responseBody = response.body?.string() ?: throw RuntimeException("Empty response")

            // Parse response
            val responseJson = JsonParser.parseString(responseBody).asJsonObject
            val textResponse = responseJson
                .getAsJsonArray("candidates")[0].asJsonObject
                .getAsJsonObject("content")
                .getAsJsonArray("parts")[0].asJsonObject
                .get("text").asString.trim()

            val aiData: JsonObject = try {
                JsonParser.parseString(textResponse).asJsonObject
            } catch (e: Exception) {
                JsonObject().apply {
                    add("identifiedIngredients", JsonArray())
                    add("suggestedRecipes", JsonArray())
                }
            }

            // Extract ingredients
            val identifiedIngredients = mutableListOf<String>()
            aiData.getAsJsonArray("identifiedIngredients")?.forEach { el ->
                identifiedIngredients.add(el.asString)
            }

            // Extract & save recipes to DB
            val savedRecipes = mutableListOf<Recipe>()
            val recipesArray = aiData.getAsJsonArray("suggestedRecipes")
            val db = AppDatabase.getInstance(context).recipeDao()

            recipesArray?.forEach { el ->
                val r = el.asJsonObject
                if (!r.has("name") || r.get("name").asString.isEmpty()) return@forEach

                val recipeId = "AI_${System.currentTimeMillis()}_${(Math.random() * 1000).toInt()}"
                val name = r.get("name").asString
                val description = if (r.has("description")) r.get("description").asString else ""

                // Instructions
                val instructionsText = StringBuilder()
                if (r.has("instructions") && r.get("instructions").isJsonArray) {
                    val instrArr = r.getAsJsonArray("instructions")
                    for (i in 0 until instrArr.size()) {
                        if (i > 0) instructionsText.append("\\n")
                        instructionsText.append(instrArr[i].asString)
                    }
                }

                // Generate image
                var imageUrl = "https://placehold.co/800x600?text=Recipe"
                try {
                    val generatedPath = generateRecipeImage(name, context)
                    if (generatedPath != null) {
                        imageUrl = generatedPath
                    }
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }

                // Save recipe to DB
                db.insertRecipe(
                    Recipe(recipeId, name, description, instructionsText.toString(), imageUrl)
                )

                // Save ingredients
                if (r.has("ingredients") && r.get("ingredients").isJsonArray) {
                    r.getAsJsonArray("ingredients").forEach { ingEl ->
                        val ing = ingEl.asJsonObject
                        if (!ing.has("name")) return@forEach
                        val ingName = ing.get("name").asString.lowercase()

                        // Insert or get ingredient
                        var ingId = db.getIngredientIdByName(ingName)
                        if (ingId == null) {
                            ingId = "ING_${(Math.random() * 1000000).toInt()}"
                            db.insertIngredient(Ingredient(ingId, ingName))
                        }

                        val qty = if (ing.has("quantity")) ing.get("quantity").asString else ""
                        val unit = if (ing.has("unit")) ing.get("unit").asString else ""
                        db.insertRecipeIngredient(RecipeIngredient(recipeId, ingId, qty, unit))
                    }
                }

                val matchCount = if (r.has("match_count")) r.get("match_count").asInt else identifiedIngredients.size
                savedRecipes.add(
                    Recipe(recipeId, name, description, instructionsText.toString(), imageUrl, emptyList(), matchCount)
                )
            }

            AiResult(identifiedIngredients, savedRecipes)
        }

    // ==================== Generate Recipe Image ====================

    /**
     * Tạo ảnh AI cho recipe — tương đương generateRecipeImage() trong GeminiService.java.
     * @return đường dẫn file local hoặc null
     */
    suspend fun generateRecipeImage(recipeName: String, context: Context): String? =
        withContext(Dispatchers.IO) {
            val prompt = "Delicious food photography of a dish called: $recipeName. " +
                    "High quality, appetizing, studio lighting, hyperrealistic."

            val requestBody = JsonObject().apply {
                addProperty("model", "models/$IMAGEN_MODEL")
                add("instances", JsonArray().apply {
                    add(JsonObject().apply {
                        addProperty("prompt", prompt)
                    })
                })
                add("parameters", JsonObject().apply {
                    addProperty("sampleCount", 1)
                })
            }

            val url = "$GEMINI_API_BASE/models/$IMAGEN_MODEL:predict?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = httpClient.newCall(request).execute()

            if (!response.isSuccessful) {
                println("Imagen API error: ${response.code} - ${response.body?.string()}")
                return@withContext null
            }

            val responseBody = response.body?.string() ?: return@withContext null
            val responseJson = JsonParser.parseString(responseBody).asJsonObject
            val predictions = responseJson.getAsJsonArray("predictions")

            if (predictions != null && predictions.size() > 0) {
                val base64Image = predictions[0].asJsonObject.get("bytesBase64Encoded").asString
                val imgBytes = Base64.decode(base64Image, Base64.DEFAULT)

                // Lưu file ảnh vào internal storage
                val uploadsDir = File(context.filesDir, "uploads")
                if (!uploadsDir.exists()) uploadsDir.mkdirs()

                val fileName = "recipe_${System.currentTimeMillis()}_${(Math.random() * 1000).toInt()}.jpg"
                val outputFile = File(uploadsDir, fileName)
                outputFile.writeBytes(imgBytes)

                return@withContext outputFile.absolutePath
            }

            null
        }

    // ==================== Helpers ====================

    private fun getMimeType(context: Context, uri: Uri): String {
        val type = context.contentResolver.getType(uri)
        return type ?: "image/jpeg"
    }
}
