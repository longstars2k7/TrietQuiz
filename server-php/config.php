<?php
declare(strict_types=1);

/**
 * Cấu hình Server PHP lưu tiến trình học tập Triết Quiz v2.5.1
 * Mặc định sử dụng SQLite (không cần cấu hình MySQL, chạy ngay trên mọi host PHP 7.4+/8.x).
 * Nếu muốn dùng MySQL/MariaDB, đổi DB_DRIVER thành 'mysql' và điền thông tin bên dưới.
 */

define('DB_DRIVER', getenv('TRIETQUIZ_DB_DRIVER') ?: 'sqlite'); // 'sqlite' hoặc 'mysql'
define('SQLITE_PATH', __DIR__ . '/storage/trietquiz.sqlite');

// Cấu hình MySQL (chỉ dùng khi DB_DRIVER === 'mysql')
define('MYSQL_HOST', getenv('TRIETQUIZ_MYSQL_HOST') ?: '127.0.0.1');
define('MYSQL_PORT', getenv('TRIETQUIZ_MYSQL_PORT') ?: '3306');
define('MYSQL_DB', getenv('TRIETQUIZ_MYSQL_DB') ?: 'trietquiz');
define('MYSQL_USER', getenv('TRIETQUIZ_MYSQL_USER') ?: 'root');
define('MYSQL_PASS', getenv('TRIETQUIZ_MYSQL_PASS') ?: '');

// Giới hạn dung lượng JSON tối đa (2 MB)
define('MAX_PAYLOAD_BYTES', 2 * 1024 * 1024);

function getDatabaseConnection(): PDO
{
    if (DB_DRIVER === 'mysql') {
        $dsn = sprintf(
            'mysql:host=%s;port=%s;dbname=%s;charset=utf8mb4',
            MYSQL_HOST,
            MYSQL_PORT,
            MYSQL_DB
        );
        $pdo = new PDO($dsn, MYSQL_USER, MYSQL_PASS, [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES => false,
        ]);
        $pdo->exec("
            CREATE TABLE IF NOT EXISTS user_progress (
                sync_code VARCHAR(64) PRIMARY KEY,
                full_name VARCHAR(150) NOT NULL DEFAULT '',
                faculty VARCHAR(150) NOT NULL DEFAULT '',
                class_name VARCHAR(80) NOT NULL DEFAULT '',
                payload_json LONGTEXT NOT NULL,
                updated_at BIGINT NOT NULL
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
        ");
        return $pdo;
    }

    $storageDir = dirname(SQLITE_PATH);
    if (!is_dir($storageDir)) {
        mkdir($storageDir, 0755, true);
    }

    $pdo = new PDO('sqlite:' . SQLITE_PATH, null, null, [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES => false,
    ]);
    $pdo->exec('PRAGMA journal_mode = WAL;');
    $pdo->exec("
        CREATE TABLE IF NOT EXISTS user_progress (
            sync_code TEXT PRIMARY KEY,
            full_name TEXT NOT NULL DEFAULT '',
            faculty TEXT NOT NULL DEFAULT '',
            class_name TEXT NOT NULL DEFAULT '',
            payload_json TEXT NOT NULL,
            updated_at INTEGER NOT NULL
        );
    ");
    return $pdo;
}
