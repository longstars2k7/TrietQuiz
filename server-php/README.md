# Triết Quiz — Server PHP Lưu Tiến Trình & Trang Quản trị (v2.5.1)

Thư mục `server-php/` triển khai tại **`https://atusss.id.vn/triet2/`** để tự động lưu tiến trình của người dùng từ website **`https://longstars2k7.github.io/TrietQuiz/`** và xem thống kê qua trang quản trị.

## 1. Cấu trúc tệp
- `api.php` — REST API nhận dữ liệu tiến trình tự động từ web (`POST ?action=save`, `GET ?action=load`, `GET ?action=health`).
- `admin.php` — Trang quản trị xem danh sách sinh viên, XP, số câu đã thuộc, thời gian học, lịch sử từng lượt làm, xuất JSON và xóa dữ liệu.
- `config.php` — Cấu hình database (mặc định SQLite `storage/trietquiz.sqlite`, không cần tạo DB thủ công) và mật khẩu quản trị (`vudatz`).
- `schema.sql` — Schema dùng khi chuyển sang MySQL/MariaDB.
- `.htaccess` — Chặn truy cập trực tiếp vào `config.php`, `schema.sql` và thư mục `storage/`.

## 2. Triển khai lên `https://atusss.id.vn/triet2/`
1. Upload toàn bộ các file trong `server-php/` vào thư mục `/triet2/` trên hosting `atusss.id.vn`.
2. Đảm bảo PHP >= 7.4 (khuyến nghị 8.x) và thư mục `storage/` có quyền ghi (`0755` hoặc `0775`).
3. Truy cập trang quản trị tại: **`https://atusss.id.vn/triet2/admin.php`**
   - Mật khẩu mặc định: **`vudatz`** (có thể đổi trong `config.php` hoặc biến môi trường `TRIETQUIZ_ADMIN_PASSWORD`).
