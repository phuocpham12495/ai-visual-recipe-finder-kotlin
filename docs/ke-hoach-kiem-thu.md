# Kế Hoạch Kiểm Thử — AI Visual Recipe Finder (Kotlin Android)

---

## 1. Chiến lược tổng quan

| Cấp độ | Công cụ | Phạm vi |
|---|---|---|
| Unit Test | JUnit 4, Kotlin Coroutines Test | ViewModel, DAO, Service |
| Integration Test | AndroidX Test, Room in-memory | Database + DAO |
| UI Test | Compose Testing, Espresso | Compose screens |
| E2E Test | Manual | Luồng hoàn chỉnh |

---

## 2. Unit Test — Mẫu cho mỗi module

### 2.1 ViewModel Tests

```kotlin
// HomeViewModelTest.kt
@Test
fun `setSelectedImage should update selectedImageUri`() {
    val uri = Uri.parse("content://test/image.jpg")
    viewModel.setSelectedImage(uri)
    assertEquals(uri, viewModel.selectedImageUri.value)
}

@Test
fun `identifyIngredients without image should not trigger loading`() {
    viewModel.identifyIngredients()
    assertFalse(viewModel.isLoading.value)
}
```

```kotlin
// RecipesViewModelTest.kt
@Test
fun `getTotalPages should return correct count`() {
    // Given 12 recipes, 5 per page → 3 pages
    assertEquals(3, viewModel.getTotalPages())
}

@Test
fun `deleteRecipe should remove from list`() = runTest {
    viewModel.deleteRecipe("R1")
    assertFalse(viewModel.recipes.value.any { it.id == "R1" })
}
```

### 2.2 DAO Tests

```kotlin
// RecipeDaoTest.kt
@Test
fun `insertRecipe and getRecipeById should match`() = runTest {
    val recipe = Recipe("T1", "Test", "desc", "step1", null)
    dao.insertRecipe(recipe)
    val result = dao.getRecipeById("T1")
    assertEquals("Test", result?.name)
}

@Test
fun `deleteRecipe should remove from database`() = runTest {
    dao.insertRecipe(Recipe("T1", "Test", null, null, null))
    dao.deleteRecipe("T1")
    assertNull(dao.getRecipeById("T1"))
}
```

### 2.3 GeminiService Tests

```kotlin
// GeminiServiceTest.kt
@Test
fun `getMimeType should return correct type`() {
    // Test internal helper (nếu public)
    assertEquals("image/png", getMimeType("test.png"))
    assertEquals("image/jpeg", getMimeType("test.jpg"))
}
```

---

## 3. Integration Test — Database

```kotlin
@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: RecipeDao

    @Before
    fun createDb() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        dao = db.recipeDao()
    }

    @After
    fun closeDb() = db.close()

    @Test
    fun insertAndGetRecipeIngredients() = runTest {
        dao.insertRecipe(Recipe("R1", "Test", null, null, null))
        dao.insertIngredient(Ingredient("I1", "egg"))
        dao.insertRecipeIngredient(RecipeIngredient("R1", "I1", "2", "pcs"))
        
        val result = dao.getRecipeIngredients("R1")
        assertEquals(1, result.size)
        assertEquals("egg", result[0].name)
    }
}
```

---

## 4. UI Test — Compose

```kotlin
@get:Rule
val composeTestRule = createComposeRule()

@Test
fun homeScreen_displaysUploadZone() {
    composeTestRule.setContent {
        HomeScreen(onViewRecipe = {})
    }
    composeTestRule.onNodeWithText("What's in your fridge?").assertIsDisplayed()
    composeTestRule.onNodeWithText("Tap to select image").assertIsDisplayed()
}

@Test
fun recipesScreen_displaysAddButton() {
    composeTestRule.setContent {
        RecipesScreen(onViewRecipe = {})
    }
    composeTestRule.onNodeWithText("Add Recipe").assertIsDisplayed()
}
```

---

## 5. E2E Test — User Stories

### US-01: Upload ảnh và nhận diện nguyên liệu

| Bước | Hành động | Kết quả mong đợi |
|---|---|---|
| 1 | Mở ứng dụng | Hiển thị HomeScreen |
| 2 | Nhấn vùng upload | Mở Gallery picker |
| 3 | Chọn ảnh nguyên liệu | Hiển thị preview ảnh |
| 4 | Nhấn "Identify Ingredients" | Hiển thị loading |
| 5 | Đợi AI trả lời | Hiển thị danh sách nguyên liệu + công thức gợi ý |
| 6 | Nhấn vào recipe card | Chuyển sang RecipeDetailScreen |

### US-02: Quản lý công thức (CRUD)

| Bước | Hành động | Kết quả mong đợi |
|---|---|---|
| 1 | Nhấn "📚 Recipes" | Chuyển sang RecipesScreen |
| 2 | Nhấn "Add Recipe" | Hiển thị form tạo mới |
| 3 | Điền thông tin + Submit | Recipe mới xuất hiện trong list |
| 4 | Nhấn Edit (✏) | Hiển thị form edit với dữ liệu cũ |
| 5 | Sửa + Submit | Recipe được cập nhật |
| 6 | Nhấn Delete (🗑) | Dialog xác nhận → xóa khỏi list |
| 7 | Nhấn View | Chuyển sang RecipeDetailScreen |

### US-03: Tạo ảnh AI

| Bước | Hành động | Kết quả mong đợi |
|---|---|---|
| 1 | Trong form, nhấn "✨ AI Image" | Button hiển thị "Generating..." |
| 2 | Đợi AI trả ảnh | Image URL field được điền đường dẫn local |

---

## 6. CI/CD Pipeline (Cấu hình tham khảo)

```yaml
# .github/workflows/android.yml
name: Android CI
on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: 17
          distribution: temurin
      - name: Gradle Build
        run: ./gradlew assembleDebug
      - name: Unit Tests
        run: ./gradlew testDebugUnitTest
```

---

## 7. Regression Test — FlowRow Crash (2026-03-30)

### Bối cảnh

`FlowRow` từ `androidx.compose.foundation.layout` gây `NoSuchMethodError` khi Compose BOM không tương thích với Kotlin compiler.

### Test kiểm tra

| ID | Mô tả | Kết quả mong đợi |
|---|---|---|
| RT-01 | Mở HomeScreen → upload ảnh → Identify → hiển thị Ingredients FlowRow | Không crash, chips hiển thị đúng |
| RT-02 | Xoay màn hình khi FlowRow đang hiển thị | Không crash, state giữ nguyên |
| RT-03 | Kiểm tra Compose BOM version trong build output | BOM = 2026.03.00 |

### Quy tắc phòng tránh

- Khi nâng Kotlin version → **luôn kiểm tra** Compose BOM có tương thích
- Khi dùng Compose API mới (FlowRow, FlowColumn, etc.) → kiểm tra version support
