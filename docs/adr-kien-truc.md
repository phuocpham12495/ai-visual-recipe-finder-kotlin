# ADR — Bản Ghi Quyết Định Kiến Trúc

> AI Visual Recipe Finder — Kotlin Android  
> Ngày: 2026-03-29

---

## ADR-001: Chọn kiến trúc MVVM thay vì MVC

**Trạng thái:** Chấp nhận

**Bối cảnh:** Phiên bản Java Desktop sử dụng MVC imperative (View classes tự quản lý state). Cần chuyển sang Android.

**Quyết định:** Sử dụng MVVM (Model-View-ViewModel) với StateFlow.

**Lý do:**
- Android best practice chính thức (Jetpack Architecture Components)
- Compose hỗ trợ `collectAsState()` → reactive binding tự nhiên
- ViewModel survive configuration changes (rotation)
- Tách biệt business logic khỏi UI layer

**Đánh đổi:**
- Thêm boilerplate cho ViewModel classes
- Cần hiểu StateFlow/Coroutines
- Không có DI framework (giữ đơn giản, dùng AndroidViewModel)

---

## ADR-002: Chọn Room Database thay vì JDBC SQLite trực tiếp

**Trạng thái:** Chấp nhận

**Bối cảnh:** Java Desktop dùng JDBC (`java.sql.*`) trực tiếp giao tiếp SQLite.

**Quyết định:** Sử dụng Room 2.7.1 (abstraction over SQLite).

**Lý do:**
- Compile-time query verification (compile-time SQL checking)
- Tự động sinh DAO implementation
- Tích hợp Kotlin Coroutines (`suspend fun`)
- Migration support tự động
- Annotation-based (@Entity, @Dao, @Database)

**Đánh đổi:**
- Cần KSP plugin cho annotation processing
- Schema migration cần quản lý nếu thay đổi model
- Seed data phải dùng Callback thay vì inline code

**Dependencies:** room-runtime, room-ktx, room-compiler (KSP)

---

## ADR-003: Chọn OkHttp thay vì java.net.http.HttpClient

**Trạng thái:** Chấp nhận

**Bối cảnh:** Java Desktop dùng `java.net.http.HttpClient` (Java 11+).

**Quyết định:** Sử dụng OkHttp 4.12.0.

**Lý do:**
- Android standard HTTP client
- Connection pooling, timeout configuration
- Interceptor support (logging, retry)
- Stable API, rộng rãi sử dụng

**Đánh đổi:**
- External dependency (thêm ~200KB)
- Không sử dụng Retrofit (giữ đơn giản vì chỉ 2 API calls)

---

## ADR-004: Chọn Coil thay vì Glide/Picasso cho image loading

**Trạng thái:** Chấp nhận

**Quyết định:** Sử dụng Coil 2.7.0 với coil-compose.

**Lý do:**
- Kotlin-first, Coroutines-native
- Compose integration (`AsyncImage`)
- Nhẹ hơn Glide
- Hỗ trợ cả URL và local File

**Đánh đổi:**
- Ít cache configuration options so với Glide

---

## ADR-005: Chọn Navigation Compose thay vì Fragment Navigation

**Trạng thái:** Chấp nhận

**Quyết định:** Sử dụng Jetpack Navigation Compose 2.9.0.

**Lý do:**
- Compose-native, không cần Fragments
- Type-safe arguments
- Deep linking support
- Consistent back stack management

**Đánh đổi:**
- Mỗi screen tạo ViewModel mới khi navigate (có thể dùng `hiltViewModel` nếu cần shared)

---

## ADR-006: API key management qua BuildConfig

**Trạng thái:** Chấp nhận

**Quyết định:** Đọc `GEMINI_API_KEY` từ `local.properties` → inject vào `BuildConfig`.

**Lý do:**
- `local.properties` không được commit vào Git (trong .gitignore)
- BuildConfig available compile-time
- Không cần runtime file I/O (khác với Java version đọc `config.properties`)

**Đánh đổi:**
- API key nằm trong APK (decompilable) — production nên dùng backend proxy
- Rebuild cần khi thay đổi key

---

## ADR-007: Không sử dụng Dependency Injection (Hilt/Koin)

**Trạng thái:** Chấp nhận

**Quyết định:** Dùng `AndroidViewModel` + manual singleton thay vì DI framework.

**Lý do:**
- Dự án nhỏ (3 screens, 3 ViewModels)
- Giảm complexity cho người học
- AndroidViewModel cung cấp Application context
- Database singleton pattern đủ cho use case

**Đánh đổi:**
- Khó test (tight coupling)
- Không scalable cho dự án lớn

---

## ADR-008: Nâng cấp Compose BOM 2024.09.00 → 2026.03.00

**Trạng thái:** Chấp nhận

**Ngày:** 2026-03-30

**Bối cảnh:** Ứng dụng crash khi runtime với `NoSuchMethodError` cho `FlowRow`. Kotlin 2.2.10 Compose compiler sinh mã gọi `FlowRow` với tham số `FlowRowOverflow` (signature mới), nhưng Compose Foundation trong BOM `2024.09.00` chỉ có signature cũ.

**Quyết định:** Nâng cấp Compose BOM từ `2024.09.00` lên `2026.03.00` (phiên bản stable mới nhất).

**Lý do:**
- Fix lỗi `NoSuchMethodError` cho `FlowRow` API
- Compose BOM cần đồng bộ với Kotlin/Compose compiler version
- Từ Kotlin 2.0+, Compose compiler nằm trong Kotlin plugin — BOM chỉ quản lý runtime libraries
- BOM `2026.03.00` cung cấp Foundation library có đầy đủ API signature mới

**Đánh đổi:**
- Có thể có API breaking changes giữa Compose versions (khả năng thấp với stable APIs)
- Kích thước APK có thể tăng nhẹ do thư viện mới hơn
- Cần re-test toàn bộ UI sau khi nâng cấp
