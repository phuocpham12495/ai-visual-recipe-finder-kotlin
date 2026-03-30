# Hướng Dẫn Cài Đặt — AI Visual Recipe Finder (Kotlin Android)

---

## 1. Yêu cầu tiên quyết

| Thành phần | Phiên bản | Ghi chú |
|---|---|---|
| Android Studio | Ladybug 2024.2+ | IDE chính |
| JDK | 17+ | Gradle build |
| Android SDK | API 36 | compileSdk |
| Android Device/Emulator | API 26+ (Android 8.0+) | minSdk |
| Git | 2.30+ | Clone repository |
| Kết nối Internet | — | Gemini API calls |

## 2. Các bước cài đặt

### Bước 1: Clone repository

```bash
git clone <repo-url>
cd ai-visual-recipe-finder-kotlin
```

### Bước 2: Cấu hình API Key

Mở file `local.properties` (root project) và thêm:

```properties
# File: local.properties
# ⚠️ File này KHÔNG được commit vào Git

GEMINI_API_KEY=your_gemini_api_key_here
```

> **Lấy API key:** Truy cập [Google AI Studio](https://aistudio.google.com/) → Create API Key

### Bước 3: Mở dự án trong Android Studio

1. Mở Android Studio
2. File → Open → chọn thư mục `ai-visual-recipe-finder-kotlin/`
3. Đợi Gradle sync hoàn tất (lần đầu có thể mất 2-5 phút)

### Bước 4: Chạy ứng dụng

```bash
# Lệnh Gradle (terminal):
./gradlew assembleDebug

# Hoặc nhấn ▶ Run trong Android Studio
```

**Lưu ý:** Cần có emulator hoặc thiết bị Android kết nối qua USB.

## 3. Khởi động máy chủ phát triển

Ứng dụng Android không cần máy chủ riêng. Tất cả chạy trên thiết bị/emulator.

| Chế độ | Lệnh | Ghi chú |
|---|---|---|
| Debug build | `./gradlew assembleDebug` | Build APK debug |
| Install & run | `./gradlew installDebug` | Cài lên thiết bị đang kết nối |
| Release build | `./gradlew assembleRelease` | Build APK production |

## 4. Biến môi trường

| Biến | File | Mô tả | Bắt buộc |
|---|---|---|---|
| `GEMINI_API_KEY` | `local.properties` | API key Google Gemini AI | ✅ |
| `sdk.dir` | `local.properties` | Đường dẫn Android SDK (tự động) | ✅ |

### Cách hoạt động:

```
local.properties → build.gradle.kts (buildConfigField) → BuildConfig.GEMINI_API_KEY → GeminiService.kt
```

## 5. Xử lý sự cố

| Lỗi | Giải pháp |
|---|---|
| `Gradle sync failed` | File → Invalidate Caches → Restart |
| `GEMINI_API_KEY rỗng` | Kiểm tra `local.properties` có đúng key |
| `minSdk version mismatch` | Đảm bảo emulator/device API ≥ 26 |
| `KSP version mismatch` | Kiểm tra `ksp` version khớp Kotlin version |
| `Room schema error` | Clean build: `./gradlew clean assembleDebug` |
| `NoSuchMethodError: FlowRow` | Compose BOM quá cũ so với Kotlin compiler. Nâng `composeBom` trong `libs.versions.toml` lên `2026.03.00` |
| `Compose API not found` | Đảm bảo Compose BOM tương thích với Kotlin version (Kotlin 2.2.x cần BOM 2025+) |
