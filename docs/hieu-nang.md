# Đánh Giá Hiệu Năng — AI Visual Recipe Finder (Kotlin Android)

> Ngày đánh giá: 2026-03-30 (cập nhật sau nâng cấp Compose BOM 2026.03.00)

---

## 1. Thời gian Build

| Loại build | Thời gian ước tính | Ngưỡng | Đạt/Không |
|---|---|---|---|
| Clean build (`assembleDebug`) | ~45-60s | < 120s | ✅ |
| Incremental build | ~5-10s | < 15s | ✅ |
| KSP annotation processing | ~8-12s | < 20s | ✅ |

## 2. Kích thước APK

| Thành phần | Kích thước ước tính |
|---|---|
| Base APK (debug) | ~8-12 MB |
| Compose runtime | ~2 MB |
| Room + SQLite | ~1.5 MB |
| OkHttp | ~0.8 MB |
| Coil | ~0.5 MB |
| Gson | ~0.3 MB |
| App code | ~0.5 MB |

| Metric | Giá trị | Ngưỡng | Đạt/Không |
|---|---|---|---|
| Debug APK | ~12 MB | < 20 MB | ✅ |
| Release APK (minified) | ~6-8 MB | < 15 MB | ✅ |

## 3. Hiệu năng Runtime

| Metric | Mục tiêu | Ghi chú |
|---|---|---|
| Cold start | < 1.5s | Compose init + Room open |
| Warm start | < 0.5s | Activity re-creation |
| Frame rate (UI scroll) | 60 fps | Compose lazy composition |
| Memory footprint | < 80 MB | Baseline + loaded images |
| DB query (get all) | < 50ms | Room with coroutines |
| AI API call | 5-15s | Network dependent |

## 4. So sánh với phiên bản Java Desktop

| Metric | Java Desktop | Kotlin Android |
|---|---|---|
| Startup time | ~3-5s (JVM + JavaFX) | ~1-1.5s |
| Memory | ~150-200 MB (JVM) | ~50-80 MB |
| APK/JAR size | ~30 MB (fat JAR) | ~8-12 MB |
| UI rendering | JavaFX scene graph | Compose (Skia) |
| Background work | Thread + Task | Coroutines (structured) |

## 5. Các điểm tối ưu

- **Coil caching:** Tự động cache ảnh trong memory + disk
- **Room compiled queries:** SQL được verify tại compile-time
- **StateFlow:** Chỉ re-compose khi state thực sự thay đổi
- **LazyRow:** Chỉ compose recipe cards visible trên màn hình
- **OkHttp connection pool:** Tái sử dụng HTTP connections

## 6. Lưu ý tương thích phiên bản

| Thành phần | Phiên bản | Ghi chú |
|---|---|---|
| Compose BOM | 2026.03.00 | Nâng từ 2024.09.00 để fix FlowRow NoSuchMethodError |
| Kotlin | 2.2.10 | Compose compiler tích hợp trong Kotlin plugin |
| KSP | 2.2.10-2.0.2 | Phải khớp major version với Kotlin |
| AGP | 9.1.0 | Android Gradle Plugin |
