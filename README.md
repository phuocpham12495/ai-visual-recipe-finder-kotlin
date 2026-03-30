# AI Visual Recipe Finder — Kotlin Android

Ứng dụng Android **tìm công thức nấu ăn bằng AI** từ ảnh nguyên liệu.  
Chuyển đổi từ phiên bản Java Desktop (JavaFX) sang **Kotlin + Jetpack Compose**.

## Yêu cầu hệ thống

| Thành phần | Phiên bản |
|---|---|
| Android Studio | Ladybug+ (2024.2+) |
| JDK | 17+ |
| Android SDK | API 36 (min API 26) |
| Kotlin | 2.2.10 |
| Kết nối Internet | Cần thiết (gọi Gemini API) |

## Cài đặt

```bash
# 1. Clone repository
git clone <repo-url>
cd ai-visual-recipe-finder-kotlin

# 2. Cấu hình API Key
# Thêm vào file local.properties (file này KHÔNG được commit):
GEMINI_API_KEY=your_gemini_api_key_here

# 3. Mở bằng Android Studio → Sync Gradle

# 4. Chạy ứng dụng trên emulator hoặc thiết bị thật
```

## Tính năng chính

| # | Tính năng | Mô tả |
|---|---|---|
| 1 | 📷 Chọn ảnh nguyên liệu | Chọn ảnh từ Gallery (JPG, PNG, WEBP) |
| 2 | 🤖 AI nhận diện nguyên liệu | Gemini AI phân tích ảnh → liệt kê nguyên liệu |
| 3 | 🍽 Gợi ý công thức | AI đề xuất 2 công thức dựa trên nguyên liệu tìm thấy |
| 4 | ✨ Tạo ảnh AI | Imagen AI tạo ảnh minh họa cho công thức |
| 5 | 📚 Quản lý công thức (CRUD) | Thêm / sửa / xóa / xem chi tiết công thức |
| 6 | 📄 Phân trang | Hiển thị 5 công thức mỗi trang |
| 7 | 💾 Room Database (SQLite) | Lưu trữ cục bộ, tự động seed dữ liệu mẫu |

## Cấu trúc dự án

```
ai-visual-recipe-finder-kotlin/
├── app/src/main/
│   ├── AndroidManifest.xml
│   └── java/com/phuocpham/ai_visual_recipe_finder_kotlin/
│       ├── MainActivity.kt              # Entry point
│       ├── data/
│       │   ├── AppDatabase.kt           # Room Database (DatabaseManager.java)
│       │   └── RecipeDao.kt             # Room DAO
│       ├── model/
│       │   ├── Recipe.kt                # Entity recipes
│       │   ├── Ingredient.kt            # Entity ingredients
│       │   ├── RecipeIngredient.kt       # Entity junction table
│       │   └── IngredientDetail.kt       # JOIN result model
│       ├── service/
│       │   ├── GeminiService.kt         # Gemini AI API
│       │   └── AiResult.kt             # AI response model
│       ├── viewmodel/
│       │   ├── HomeViewModel.kt         # Home state management
│       │   ├── RecipesViewModel.kt      # CRUD + pagination
│       │   └── RecipeDetailViewModel.kt # Detail loading
│       └── ui/
│           ├── theme/                   # Material 3 theme
│           ├── navigation/
│           │   └── AppNavigation.kt     # Jetpack Navigation
│           ├── screen/
│           │   ├── HomeScreen.kt        # (HomeView.java)
│           │   ├── RecipesScreen.kt     # (RecipesView.java)
│           │   └── RecipeDetailScreen.kt # (RecipeDetailView.java)
│           └── components/
│               └── RecipeCard.kt        # Reusable card
├── docs/                                # Tài liệu tiếng Việt
├── README.md
└── ... (gradle files)
```

## Biến môi trường

| Biến | Mô tả | Bắt buộc |
|---|---|---|
| `GEMINI_API_KEY` | API key Google Gemini | ✅ |

Cấu hình trong `local.properties` → inject vào `BuildConfig.GEMINI_API_KEY`.

## Công nghệ sử dụng

- **Kotlin 2.2.10** — ngôn ngữ chính
- **Jetpack Compose + Material 3** — giao diện declarative
- **Room 2.7.1** — cơ sở dữ liệu SQLite
- **Jetpack Navigation Compose** — điều hướng
- **OkHttp 4.12.0** — gọi REST API
- **Gson 2.11.0** — xử lý JSON
- **Coil 2.7.0** — tải ảnh bất đồng bộ
- **Kotlin Coroutines** — xử lý bất đồng bộ
- **Gemini AI** — nhận diện nguyên liệu
- **Imagen AI** — tạo ảnh công thức

## Ánh xạ từ Java Desktop

| Java (JavaFX) | Kotlin (Compose) |
|---|---|
| JavaFX Controls | Jetpack Compose + Material 3 |
| JDBC SQLite | Room Database |
| java.net.http.HttpClient | OkHttp + Coroutines |
| JavaFX Task + Thread | Kotlin Coroutines + ViewModel |
| Stack-based navigation | Navigation Compose |
| config.properties | local.properties → BuildConfig |
