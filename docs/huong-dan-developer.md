# Hướng Dẫn Developer — AI Visual Recipe Finder (Kotlin Android)

---

## 1. Điểm vào → Duyệt cây Component

### Entry Point

```
MainActivity.kt
  └── AivisualrecipefinderkotlinTheme { }      // Material 3 theme
        └── AppNavigation()                     // NavHost + TopAppBar
              ├── HomeScreen()                  // route: "home"
              ├── RecipesScreen()               // route: "recipes"
              └── RecipeDetailScreen()          // route: "recipe/{recipeId}"
```

### Luồng Navigation

```kotlin
// AppNavigation.kt
NavHost(startDestination = "home") {
    composable("home")           → HomeScreen(onViewRecipe)
    composable("recipes")        → RecipesScreen(onViewRecipe)
    composable("recipe/{id}")    → RecipeDetailScreen(recipeId, onBack)
}
```

**TopAppBar** chứa:
- Logo "👨‍🍳 AI Visual Recipe Finder" — click → navigate "home"
- Button "📚 Recipes" — click → navigate "recipes"

---

## 2. Luồng quản lý State

### Kiến trúc: MVVM + StateFlow

```
[UI Layer]          [ViewModel Layer]         [Data Layer]
Composable    ←──   StateFlow              ←──  Room DAO
  collectAsState()     MutableStateFlow         suspend fun
  onClick { }    ──→   viewModelScope.launch  ──→  dao.query()
```

### HomeViewModel — State Flow

```kotlin
selectedImageUri: StateFlow<Uri?>           // Ảnh được chọn
isLoading: StateFlow<Boolean>               // Đang gọi API
identifiedIngredients: StateFlow<List<String>>  // Kết quả AI
suggestedRecipes: StateFlow<List<Recipe>>   // Công thức gợi ý  
error: StateFlow<String?>                   // Lỗi nếu có

// Luồng:
setSelectedImage(uri)  →  identifyIngredients()  →  GeminiService
                                                      ↓
                                                  _identifiedIngredients.value = result
                                                  _suggestedRecipes.value = recipes
```

### RecipesViewModel — State Flow

```kotlin
recipes: StateFlow<List<Recipe>>            // Danh sách (từ DB)
currentPage: StateFlow<Int>                 // Trang hiện tại
isFormVisible: StateFlow<Boolean>           // Form create/edit
editingId: StateFlow<String?>               // null = create, non-null = edit
formName/formDescription/...                // Form fields

// CRUD Luồng:
loadRecipes()   →  dao.getAllRecipes()  →  _recipes.value = result
submitForm()    →  dao.insertRecipe()   →  loadRecipes()
deleteRecipe()  →  dao.deleteRecipe()   →  loadRecipes()
generateImage() →  geminiService        →  _formImageUrl.value = path
```

---

## 3. Chiến lược Fetch và Cache dữ liệu

### Database (Room)

```kotlin
// Singleton pattern
AppDatabase.getInstance(context)

// Tất cả queries là suspend functions
viewModelScope.launch {
    val recipes = dao.getAllRecipes()  // Background thread via Dispatchers.IO
}
```

**Cache strategy:**
- Room tự cache connection
- ViewModel giữ state trong memory (survive rotation)
- Không cần in-memory cache riêng (data nhỏ)

### Network (OkHttp)

```kotlin
private val httpClient = OkHttpClient.Builder()
    .connectTimeout(60, TimeUnit.SECONDS)
    .readTimeout(120, TimeUnit.SECONDS)   // AI response chậm
    .build()
```

**Cache strategy:**
- OkHttp connection pool (tái sử dụng connections)
- Không HTTP cache (mỗi request AI là unique)

### Image Loading (Coil)

```kotlin
AsyncImage(
    model = imageUrl,  // URL hoặc File path
    contentDescription = "...",
    contentScale = ContentScale.Crop
)
```

**Cache strategy:**
- Coil memory cache (LRU, default 25% heap)
- Coil disk cache (default 250MB)
- Tự động decode ảnh theo kích thước ImageView

---

## 4. Mẫu thiết kế chính

### 4.1 MVVM (Model-View-ViewModel)

**Lý do:** Android architecture best practice. Compose `collectAsState()` tạo reactive binding tự nhiên.

```kotlin
// ViewModel expose state
class HomeViewModel : AndroidViewModel(app) {
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
}

// Composable collect state
@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    val isLoading by viewModel.isLoading.collectAsState()
    if (isLoading) CircularProgressIndicator()
}
```

### 4.2 Singleton (Database)

**Lý do:** Một database connection duy nhất cho toàn app.

```kotlin
companion object {
    @Volatile private var INSTANCE: AppDatabase? = null
    fun getInstance(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) { ... }
    }
}
```

### 4.3 Repository-like pattern (DAO)

**Lý do:** Room DAO đóng vai trò Repository, abstract away SQL queries.

### 4.4 Unidirectional Data Flow

```
User Action → ViewModel.function() → Update StateFlow → Compose re-renders
```

### 4.5 Callback Navigation

```kotlin
// Parent (Navigation) passes callback to Screen
HomeScreen(
    onViewRecipe = { recipeId -> navController.navigate("recipe/$recipeId") }
)
```

---

## 5. Quy ước Code

| Quy ước | Ví dụ |
|---|---|
| Package naming | `com.phuocpham.ai_visual_recipe_finder_kotlin` |
| Screen suffix | `HomeScreen`, `RecipesScreen` |
| ViewModel suffix | `HomeViewModel` |
| State prefix | `_mutableState` (private), `state` (public) |
| Composable: private | `@Composable private fun MetaBadge()` |
| Coroutine scope | `viewModelScope.launch { }` |
| DAO functions | `suspend fun getAllRecipes()` |

---

## 6. Lưu ý quan trọng: Tương thích Compose BOM

### Vấn đề FlowRow NoSuchMethodError (2026-03-30)

Khi sử dụng `FlowRow` từ `androidx.compose.foundation.layout`, Kotlin Compose compiler sinh mã với signature mới (bao gồm `FlowRowOverflow`). Nếu Compose BOM quá cũ → crash runtime.

```kotlin
// FlowRow sử dụng trong HomeScreen.kt
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRow(ingredients: List<String>) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // chips...
    }
}
```

**Quy tắc:** Compose BOM version phải tương thích với Kotlin/Compose compiler version. Với Kotlin 2.2.x, sử dụng BOM `2025+`.

### Version Matrix hiện tại

| Thành phần | Phiên bản | File cấu hình |
|---|---|---|
| Kotlin | 2.2.10 | `libs.versions.toml` |
| Compose BOM | 2026.03.00 | `libs.versions.toml` |
| KSP | 2.2.10-2.0.2 | `libs.versions.toml` |
| AGP | 9.1.0 | `libs.versions.toml` |
