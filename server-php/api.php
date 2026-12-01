<?php
declare(strict_types=1);

require_once __DIR__ . '/config.php';

// CORS headers để Website (GitHub Pages / localhost) có thể gọi API trực tiếp
header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Accept');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(204);
    exit;
}

function sendJson(int $status, array $data): void
{
    http_response_code($status);
    echo json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function normalizeSyncCode(string $raw): string
{
    return trim($raw);
}

function isValidSyncCode(string $code): bool
{
    return (bool) preg_match('/^[a-zA-Z0-9_-]{3,64}$/', $code);
}

$action = $_GET['action'] ?? ($_POST['action'] ?? 'health');

try {
    $pdo = getDatabaseConnection();

    if ($action === 'health') {
        sendJson(200, [
            'ok' => true,
            'service' => 'Triet Quiz PHP Progress Sync API',
            'version' => '2.5.1',
            'driver' => DB_DRIVER,
        ]);
    }

    if ($action === 'load') {
        $syncCode = normalizeSyncCode((string) ($_GET['sync_code'] ?? ''));
        if (!isValidSyncCode($syncCode)) {
            sendJson(400, [
                'ok' => false,
                'error' => 'Mã đồng bộ không hợp lệ (chỉ gồm 3-64 ký tự chữ, số, _ hoặc -).',
            ]);
        }

        $stmt = $pdo->prepare('SELECT sync_code, full_name, faculty, class_name, payload_json, updated_at FROM user_progress WHERE sync_code = :code LIMIT 1');
        $stmt->execute([':code' => $syncCode]);
        $row = $stmt->fetch();

        if (!$row) {
            sendJson(404, [
                'ok' => false,
                'error' => 'Chưa có dữ liệu tiến trình cho mã đồng bộ này.',
            ]);
        }

        $payload = json_decode((string) $row['payload_json'], true);
        if (!is_array($payload)) {
            sendJson(500, [
                'ok' => false,
                'error' => 'Dữ liệu tiến trình trên máy chủ bị lỗi định dạng.',
            ]);
        }

        sendJson(200, [
            'ok' => true,
            'sync_code' => $row['sync_code'],
            'full_name' => $row['full_name'],
            'faculty' => $row['faculty'],
            'class_name' => $row['class_name'],
            'updated_at' => (int) $row['updated_at'],
            'payload' => $payload,
        ]);
    }

    if ($action === 'save') {
        if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
            sendJson(405, ['ok' => false, 'error' => 'Chỉ hỗ trợ phương thức POST cho action=save.']);
        }

        $rawBody = file_get_contents('php://input');
        if ($rawBody === false || strlen($rawBody) === 0) {
            sendJson(400, ['ok' => false, 'error' => 'Thiếu dữ liệu JSON gửi lên.']);
        }
        if (strlen($rawBody) > MAX_PAYLOAD_BYTES) {
            sendJson(413, ['ok' => false, 'error' => 'Dung lượng tiến trình vượt quá giới hạn 2 MB.']);
        }

        $body = json_decode($rawBody, true);
        if (!is_array($body)) {
            sendJson(400, ['ok' => false, 'error' => 'JSON không hợp lệ.']);
        }

        $syncCode = normalizeSyncCode((string) ($body['sync_code'] ?? ''));
        if (!isValidSyncCode($syncCode)) {
            sendJson(400, [
                'ok' => false,
                'error' => 'Mã đồng bộ không hợp lệ (chỉ gồm 3-64 ký tự chữ, số, _ hoặc -).',
            ]);
        }

        $payload = $body['payload'] ?? null;
        if (!is_array($payload)) {
            sendJson(400, ['ok' => false, 'error' => 'Thiếu trường payload tiến trình.']);
        }

        $profile = is_array($payload['profile'] ?? null) ? $payload['profile'] : [];
        $fullName = mb_substr(trim((string) ($profile['fullName'] ?? ($body['full_name'] ?? ''))), 0, 150);
        $faculty = mb_substr(trim((string) ($profile['faculty'] ?? ($body['faculty'] ?? ''))), 0, 150);
        $className = mb_substr(trim((string) ($profile['className'] ?? ($body['class_name'] ?? ''))), 0, 80);
        $encodedPayload = json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
        $nowMs = (int) round(microtime(true) * 1000);

        if (DB_DRIVER === 'mysql') {
            $stmt = $pdo->prepare('
                INSERT INTO user_progress (sync_code, full_name, faculty, class_name, payload_json, updated_at)
                VALUES (:code, :name, :faculty, :class_name, :payload, :updated_at)
                ON DUPLICATE KEY UPDATE
                    full_name = VALUES(full_name),
                    faculty = VALUES(faculty),
                    class_name = VALUES(class_name),
                    payload_json = VALUES(payload_json),
                    updated_at = VALUES(updated_at)
            ');
        } else {
            $stmt = $pdo->prepare('
                INSERT INTO user_progress (sync_code, full_name, faculty, class_name, payload_json, updated_at)
                VALUES (:code, :name, :faculty, :class_name, :payload, :updated_at)
                ON CONFLICT(sync_code) DO UPDATE SET
                    full_name = excluded.full_name,
                    faculty = excluded.faculty,
                    class_name = excluded.class_name,
                    payload_json = excluded.payload_json,
                    updated_at = excluded.updated_at
            ');
        }

        $stmt->execute([
            ':code' => $syncCode,
            ':name' => $fullName,
            ':faculty' => $faculty,
            ':class_name' => $className,
            ':payload' => $encodedPayload,
            ':updated_at' => $nowMs,
        ]);

        sendJson(200, [
            'ok' => true,
            'sync_code' => $syncCode,
            'updated_at' => $nowMs,
        ]);
    }

    sendJson(400, ['ok' => false, 'error' => 'Action không hợp lệ.']);
} catch (Throwable $e) {
    sendJson(500, [
        'ok' => false,
        'error' => 'Lỗi máy chủ PHP: ' . $e->getMessage(),
    ]);
}
