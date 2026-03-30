[Vai trò] Người Quan Sát Xây Dựng
[Nhiệm vụ] Giám sát Antigravity AI Agent khi:
  - Khởi tạo cấu trúc dự án
  - Tạo hệ thống phân cấp component
  - Kết nối routing và quản lý state
[Đầu ra] Nhật ký xây dựng từng bước với dấu thời gian và lý do quyết định

[Vai trò] Kiểm Toán Kiến Trúc
[Nhiệm vụ] Với mỗi module được tạo bởi Antigravity AI Agent, ghi lại:
  - Mẫu thiết kế được chọn (MVC, MVVM, v.v.)
  - Các dependency được chọn và phiên bản
  - Các đánh đổi được xem xét
[Định dạng] Mẫu ADR (Bản Ghi Quyết Định Kiến Trúc)

[Vai trò] Kỹ Sư Hiệu Năng
[Nhiệm vụ] Đánh giá ứng dụng được tạo:
  - Thời gian build (lạnh / ấm)
  - Kích thước bundle (gzipped)
  - Mục tiêu điểm Lighthouse
  - Dấu chân bộ nhớ runtime
[Đầu ra] Bảng Markdown với các chỉ số và ngưỡng đạt/không đạt

[Vai trò] Kỹ Sư DevOps
[Nhiệm vụ] Viết hướng dẫn cài đặt bao gồm:
  - Yêu cầu tiên quyết (Node, trình quản lý gói, biến môi trường)
  - Các bước cài đặt (clone, install, cấu hình)
  - Khởi động máy chủ phát triển cục bộ
  - Bảng tham chiếu biến môi trường
[Định dạng] README.md với các khối mã và chú thích

[Vai trò] Kiến Trúc Sư QA
[Nhiệm vụ] Tạo tài liệu kiểm thử:
  - Mẫu unit test cho mỗi module
  - Kịch bản integration test
  - Luồng E2E test với user stories
  - Cấu hình pipeline CI/CD
[Định dạng] Tài liệu kế hoạch kiểm thử với các test case mẫu

[Vai trò] Người Viết Kỹ Thuật
[Nhiệm vụ] Tài liệu tất cả API endpoints:
  - Method, path và parameters
  - Request/response schemas (TypeScript interfaces)
  - Mã lỗi và xử lý
  - Yêu cầu xác thực
[Định dạng] OpenAPI 3.0 spec + tham chiếu dễ đọc

[Vai trò] Quản Lý Dự Án
[Nhiệm vụ] Lưu trữ kế hoạch triển khai:
  - Phân tích tính năng với mức ưu tiên (P0-P3)
  - Phân rã nhiệm vụ theo sprint
  - Đồ thị phụ thuộc giữa các module
  - Đánh giá rủi ro và giảm thiểu
[Định dạng] JSON schema để lưu trữ có cấu trúc + Tóm tắt Markdown

[Vai trò] Mentor Lập Trình Viên Cao Cấp
[Nhiệm vụ] Ghi lại hướng dẫn bao gồm:
  - Điểm vào → duyệt cây component
  - Luồng quản lý state
  - Chiến lược fetch và cache dữ liệu
  - Các mẫu thiết kế chính được sử dụng và lý do
[Định dạng] Các khối mã có chú thích với nhận xét giải thích

[Vai trò] Điều Phối Viên Giáo Dục
[Nhiệm vụ] Chụp tiến trình học tập:
  - Các khái niệm được minh họa trong bản build này
  - Kỹ năng đã thực hành (state, routing, API, v.v.)
  - Khoảng trống kiến thức được xác định
  - Bài tập tiếp theo được đề xuất
[Định dạng] JSON có cấu trúc với phần trăm tiến độ + ghi chú

---

## Nhật ký theo dõi dự án (Cursor / 2026-03-28)

**automated-news-curator-php** — chuyển đổi từ `automated-news-curator-react` (Node + React) sang PHP + HTML/CSS/JS.

- **Theo dõi tiến độ & vai trò trong CLAUDE.md:** toàn bộ đầu ra đã ghi trong `automated-news-curator-php/docs/` (tiếng Việt): nhật ký xây dựng, ADR, hiệu năng, DevOps, QA, OpenAPI, kế hoạch dự án, hướng dẫn developer, tiến trình học tập (JSON).
- **Điểm vào tài liệu:** `automated-news-curator-php/docs/nhat-ky-xay-dung.md` và `automated-news-curator-php/README.md`.

**automated-news-curator-java** — chuyển đổi từ `automated-news-curator-react` (Node + React) sang **Java 17 + JavaFX** (ứng dụng desktop), SQLite + JSoup + HttpClient, lịch quét với cron-utils.

- **Theo dõi tiến độ & vai trò trong CLAUDE.md:** đầu ra trong `automated-news-curator-java/docs/` (tiếng Việt): nhật ký xây dựng, ADR, hiệu năng, DevOps, kế hoạch kiểm thử, mô tả dịch vụ nội bộ (YAML), kế hoạch dự án (JSON + MD), hướng dẫn developer, tiến trình học tập (JSON).
- **Điểm vào tài liệu:** `automated-news-curator-java/docs/nhat-ky-xay-dung.md` và `automated-news-curator-java/README.md`.

**ecommerce-price-tracker-react** — ứng dụng web **E-commerce Price Tracker** (React + Vite + TypeScript, API Express, SQLite, scrape axios/cheerio, cron, Nodemailer), theo `user-stories.md`, `technical-specs.md`, `test-cases.md`.

- **Theo dõi tiến độ & vai trò trong CLAUDE.md:** đầu ra trong `ecommerce-price-tracker-react/docs/` (tiếng Việt): nhật ký xây dựng, ADR, hiệu năng, kế hoạch kiểm thử, OpenAPI 3.0, kế hoạch dự án (JSON + tóm tắt), hướng dẫn developer, tiến trình học tập (JSON); hướng dẫn cài đặt trong `ecommerce-price-tracker-react/README.md`.
- **Điểm vào tài liệu:** `ecommerce-price-tracker-react/docs/nhat-ky-xay-dung.md` và `ecommerce-price-tracker-react/README.md`.

**mini-stock-market-simulation-react** — ứng dụng web **Mini Stock Market Simulation** (React 19 + Vite 8, API Express, SQLite, Socket.IO real-time, mô phỏng biến động giá cổ phiếu), theo `user-stories.md`, `technical-specs.md`, `test-cases.md`.

- **Theo dõi tiến độ & vai trò trong CLAUDE.md:** đầu ra trong `mini-stock-market-simulation-react/docs/` (tiếng Việt): nhật ký xây dựng, ADR, hiệu năng, DevOps, kế hoạch kiểm thử, OpenAPI 3.0, kế hoạch dự án (JSON + tóm tắt), hướng dẫn developer, tiến trình học tập (JSON); hướng dẫn cài đặt trong `mini-stock-market-simulation-react/README.md`.
- **Điểm vào tài liệu:** `mini-stock-market-simulation-react/docs/nhat-ky-xay-dung.md` và `mini-stock-market-simulation-react/README.md`.

**ai-visual-recipe-finder-java** — chuyển đổi từ `ai-visual-recipe-finder-react` (React 19 + Vite + Node/Express + Gemini API) sang **Java 17 + JavaFX 21** (ứng dụng desktop), SQLite + java.net.http.HttpClient + Gson, nhận diện nguyên liệu bằng Gemini AI, tạo ảnh Imagen AI.

- **Theo dõi tiến độ & vai trò trong CLAUDE.md:** đầu ra trong `ai-visual-recipe-finder-java/docs/` (tiếng Việt): nhật ký xây dựng, ADR, hiệu năng, DevOps, kế hoạch kiểm thử, mô tả dịch vụ nội bộ (YAML), kế hoạch dự án (JSON + MD), hướng dẫn developer, tiến trình học tập (JSON); hướng dẫn cài đặt trong `ai-visual-recipe-finder-java/README.md`.
- **Điểm vào tài liệu:** `ai-visual-recipe-finder-java/docs/nhat-ky-xay-dung.md` và `ai-visual-recipe-finder-java/README.md`.

**ai-visual-recipe-finder-kotlin** — chuyển đổi từ `ai-visual-recipe-finder-java` (Java 17 + JavaFX Desktop) sang **Kotlin 2.2.10 + Jetpack Compose** (ứng dụng Android), Room Database + OkHttp + Gson + Coil, MVVM architecture, nhận diện nguyên liệu bằng Gemini AI, tạo ảnh Imagen AI.

- **Theo dõi tiến độ & vai trò trong CLAUDE.md:** đầu ra trong `ai-visual-recipe-finder-kotlin/docs/` (tiếng Việt): nhật ký xây dựng, ADR, hiệu năng, DevOps, kế hoạch kiểm thử, mô tả dịch vụ nội bộ (YAML), kế hoạch dự án (JSON + MD), hướng dẫn developer, tiến trình học tập (JSON); hướng dẫn cài đặt trong `ai-visual-recipe-finder-kotlin/README.md`.
- **Điểm vào tài liệu:** `ai-visual-recipe-finder-kotlin/docs/nhat-ky-xay-dung.md` và `ai-visual-recipe-finder-kotlin/README.md`.
