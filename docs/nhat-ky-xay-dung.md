# Nhật Ký Xây Dựng — AI Visual Recipe Finder (Kotlin Android)

> Chuyển đổi từ `ai-visual-recipe-finder-java` (Java 17 + JavaFX Desktop) sang **Kotlin + Jetpack Compose** (Android).

---

## 2026-03-29T21:38 — Khởi tạo dự án

### Bước 1: Phân tích dự án nguồn (Java Desktop)

| Thành phần | File | Dòng code |
|---|---|---|
| Entry point | `RecipeFinderApp.java` | 194 |
| Database | `DatabaseManager.java` | 343 |
| Models | `Recipe.java`, `Ingredient.java`, `RecipeIngredient.java` | 123 |
| AI Service | `GeminiService.java` | 270 |
| Home View | `HomeView.java` | 413 |
| Recipes View | `RecipesView.java` | 500 |
| Detail View | `RecipeDetailView.java` | 272 |
| **Tổng** | **9 file** | **~2115 dòng** |

**Lý do quyết định:** Scaffold Android đã được tạo sẵn từ Android Studio (AGP 9.1.0, Kotlin 2.2.10, Compose BOM 2024.09.00 → nâng lên 2026.03.00). Dùng cấu trúc có sẵn và bổ sung code.

### Bước 2: Thiết kế kiến trúc MVVM

**Lý do chọn MVVM thay vì MVC (Java):** Android best practice, Compose hỗ trợ tốt StateFlow, tách biệt UI ↔ logic rõ ràng hơn.

| Layer | Package | Files |
|---|---|---|
| Model | `model/` | Recipe.kt, Ingredient.kt, RecipeIngredient.kt, IngredientDetail.kt |
| Data | `data/` | AppDatabase.kt, RecipeDao.kt |
| Service | `service/` | GeminiService.kt, AiResult.kt |
| ViewModel | `viewmodel/` | HomeViewModel.kt, RecipesViewModel.kt, RecipeDetailViewModel.kt |
| UI | `ui/screen/` | HomeScreen.kt, RecipesScreen.kt, RecipeDetailScreen.kt |
| Navigation | `ui/navigation/` | AppNavigation.kt |
| Components | `ui/components/` | RecipeCard.kt |
| Theme | `ui/theme/` | Color.kt, Theme.kt, Type.kt |

### Bước 3: Cấu hình Gradle

- Thêm vào `libs.versions.toml`: Room 2.7.1, Navigation Compose 2.9.0, OkHttp 4.12.0, Gson 2.11.0, Coil 2.7.0, Coroutines 1.10.1, KSP 2.2.10-2.0.2
- `app/build.gradle.kts`: KSP plugin, BuildConfig cho API key, minSdk nâng lên 26
- **Lý do:** minSdk 26 cho phép sử dụng Java 8 Time API và giảm thiểu compat issues

### Bước 4: Tạo Data Layer

- 4 Entity classes (Room annotations)
- 1 DAO với suspend functions
- 1 Database singleton với seed callback
- **Lý do dùng Room:** Abstraction layer cho SQLite, type-safe queries, Coroutines integration tự nhiên

### Bước 5: Chuyển đổi GeminiService

- OkHttp thay java.net.http.HttpClient
- Suspend functions thay synchronous calls
- ContentResolver để đọc ảnh từ URI (thay vì File trực tiếp)
- Internal storage để lưu ảnh generated
- **Lý do:** Android không cho phép truy cập file trực tiếp từ gallery, cần ContentResolver

### Bước 6: Tạo ViewModels

- 3 ViewModel classes quản lý state bằng StateFlow
- Coroutines trong viewModelScope
- **Lý do dùng StateFlow:** Compose collect tự nhiên, lifecycle-aware, thread-safe

### Bước 7: Xây dựng UI Compose

- 3 screens tương đương 3 views Java
- Material 3 components
- Coil AsyncImage cho image loading
- Navigation Compose thay stack-based
- ActivityResultContracts cho gallery picker
- **Lý do dùng Compose:** Declarative UI, less boilerplate, modern Android standard

### Bước 8: Tài liệu

- 10 file docs/ theo CLAUDE.md roles
- README.md với hướng dẫn cài đặt
- Tất cả bằng tiếng Việt

---

## 2026-03-30T23:02 — Hotfix: Nâng cấp Compose BOM

### Sự cố

**Lỗi runtime:** `java.lang.NoSuchMethodError: No static method FlowRow(...)` tại `HomeScreen.kt:238`.

**Nguyên nhân gốc:** Kotlin 2.2.10 Compose compiler sinh mã gọi `FlowRow` với signature mới (bao gồm tham số `FlowRowOverflow`), nhưng Compose BOM `2024.09.00` cung cấp phiên bản `compose-foundation` cũ không có signature đó → crash khi runtime.

### Hành động

| Bước | Thay đổi | File |
|---|---|---|
| 1 | Cập nhật `composeBom` từ `2024.09.00` → `2026.03.00` | `gradle/libs.versions.toml` |

### Bài học

- **Compose BOM phải tương thích với Kotlin/Compose compiler version.** Kotlin 2.2.x đi kèm Compose compiler mới, sinh mã cho API signature mới hơn.
- Risk R2 trong kế hoạch dự án đã được thực hiện (BOM cũ thiếu APIs mới) — severity nâng từ `low` → `medium`.
- KSP version cũng đã cập nhật: `2.2.10-1.0.31` → `2.2.10-2.0.2`.
