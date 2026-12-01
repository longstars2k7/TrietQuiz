# Triết Quiz — Server PHP Lưu Tiến Trình (v2.5.1)

Thư mục `server-php/` cung cấp REST API bằng PHP thuần (PDO SQLite mặc định hoặc MySQL) để đồng bộ toàn bộ tiến trình ôn tập của người dùng từ website **Triết Quiz**.

## 1. Yêu cầu
- PHP **7.4+** hoặc **8.x** có bật extension `pdo_sqlite` (mặc định có sẵn) hoặc `pdo_mysql`.

## 2. Chạy nhanh trên máy (Laragon / XAMPP / PHP Built-in Server)
```bash
cd server-php
php -S 0.0.0.0:8080
```
URL API sẽ là: `http://localhost:8080/api.php`

## 3. Deploy lên Hosting PHP (cPanel, Hostinger, VPS, Nginx/Apache)
1. Upload toàn bộ thư mục `server-php/` lên hosting (ví dụ vào `public_html/trietquiz-api/`).
2. Đảm bảo thư mục `server-php/storage/` có quyền ghi (chạy mặc định bằng SQLite, không cần tạo database thủ công).
3. Nếu muốn dùng **MySQL/MariaDB**, mở `config.php`, đổi `DB_DRIVER` thành `'mysql'` và điền thông tin host/db/user/password (hoặc cấu hình biến môi trường `TRIETQUIZ_DB_DRIVER`, `TRIETQUIZ_MYSQL_HOST`, `TRIETQUIZ_MYSQL_DB`, `TRIETQUIZ_MYSQL_USER`, `TRIETQUIZ_MYSQL_PASS`).
4. Mở tab **Cài đặt** trên website Triết Quiz → mục **Đồng bộ tiến trình (Server PHP)** → nhập URL `https://domain-cua-ban/trietquiz-api/api.php` và **Mã đồng bộ** để lưu/khôi phục tiến trình mọi lúc.

## 4. Các Endpoint
- `GET /api.php?action=health` — Kiểm tra trạng thái server.
- `POST /api.php?action=save` — Body JSON `{ "sync_code": "...", "payload": { ... } }` để lưu tiến trình.
- `GET /api.php?action=load&sync_code=...` — Tải tiến trình đã lưu theo mã đồng bộ.
