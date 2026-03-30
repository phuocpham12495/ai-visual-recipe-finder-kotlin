# Kế Hoạch Dự Án — AI Visual Recipe Finder (Kotlin Android)

---

## Tổng quan

Chuyển đổi ứng dụng desktop JavaFX sang Android native sử dụng Kotlin + Jetpack Compose. Giữ nguyên toàn bộ tính năng gốc.

## Phân rã Sprint

### Sprint 1 — Cấu trúc cơ bản + Data Layer (P0) ✅

- Cấu hình Gradle (Room, Navigation, OkHttp, Coil, Coroutines, KSP)
- Room Entities + DAO + Database singleton
- Seed data (3 recipes, 11 ingredients, 9 mappings)
- AndroidManifest permissions

### Sprint 2 — Service + ViewModel Layer (P0) ✅

- GeminiService (OkHttp + Coroutines)
- 3 ViewModels (Home, Recipes, RecipeDetail)
- StateFlow cho reactive state management

### Sprint 3 — UI Layer (P0) ✅

- Material 3 theme (palette giống Java)
- 3 Compose screens (Home, Recipes, RecipeDetail)
- RecipeCard shared component
- Navigation Compose
- MainActivity setup

### Sprint 4 — Tài liệu (P1) ✅

- README.md
- 10 tài liệu docs/ tiếng Việt
- CLAUDE.md update

### Sprint 5 — Hotfix: Compose BOM upgrade (P0) ✅

- Phân tích lỗi `FlowRow NoSuchMethodError` tại runtime
- Nâng cấp Compose BOM `2024.09.00` → `2026.03.00` trong `libs.versions.toml`
- Cập nhật 10 tài liệu docs/ phản ánh thay đổi

## Đồ thị phụ thuộc

```
Gradle Config
    ↓
Entities (Recipe, Ingredient, RecipeIngredient)
    ↓
DAO (RecipeDao)
    ↓
Database (AppDatabase)
    ↓
Service (GeminiService) ── Theme (Color, Type)
    ↓                          ↓
ViewModels ─────────────→ Screens
    ↓                          ↓
Navigation (AppNavigation) ← RecipeCard
    ↓
MainActivity
```

## Thống kê

| Metric | Giá trị |
|---|---|
| Tổng file Kotlin | 20 |
| Tổng file docs | 10 |
| Dependencies thêm | 9 (Room ×3, Navigation, OkHttp, Gson, Coil, Coroutines, Material Icons) |
| Entities | 3 (recipes, ingredients, recipe_ingredients) |
| Screens | 3 (Home, Recipes, RecipeDetail) |
| ViewModels | 3 |
