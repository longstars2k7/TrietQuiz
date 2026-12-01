<?php
declare(strict_types=1);

session_start();
require_once __DIR__ . '/config.php';

function h(string $s): string
{
    return htmlspecialchars($s, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function formatDuration(int $seconds): string
{
    $s = max(0, $seconds);
    $h = intdiv($s, 3600);
    $m = intdiv($s % 3600, 60);
    $rem = $s % 60;
    if ($h > 0) return sprintf('%dg %dp', $h, $m);
    if ($m > 0) return sprintf('%dp %ds', $m, $rem);
    return sprintf('%ds', $rem);
}

$loginError = '';

if (isset($_GET['logout'])) {
    $_SESSION = [];
    session_destroy();
    header('Location: admin.php');
    exit;
}

if ($_SERVER['REQUEST_METHOD'] === 'POST' && isset($_POST['admin_password'])) {
    $inputPass = (string) $_POST['admin_password'];
    if (hash_equals(ADMIN_PASSWORD, $inputPass)) {
        $_SESSION['trietquiz_admin_auth'] = true;
        header('Location: admin.php');
        exit;
    } else {
        $loginError = 'Mật khẩu không chính xác!';
    }
}

$isAuthed = !empty($_SESSION['trietquiz_admin_auth']);

if ($isAuthed && $_SERVER['REQUEST_METHOD'] === 'POST' && isset($_POST['delete_code'])) {
    $delCode = trim((string) $_POST['delete_code']);
    if ($delCode !== '') {
        $pdo = getDatabaseConnection();
        $stmt = $pdo->prepare('DELETE FROM user_progress WHERE sync_code = :code');
        $stmt->execute([':code' => $delCode]);
    }
    header('Location: admin.php');
    exit;
}

if ($isAuthed && isset($_GET['export'])) {
    $expCode = trim((string) $_GET['export']);
    $pdo = getDatabaseConnection();
    $stmt = $pdo->prepare('SELECT * FROM user_progress WHERE sync_code = :code LIMIT 1');
    $stmt->execute([':code' => $expCode]);
    $row = $stmt->fetch();
    if ($row) {
        header('Content-Type: application/json; charset=utf-8');
        header('Content-Disposition: attachment; filename="trietquiz_' . preg_replace('/[^a-zA-Z0-9_-]/', '_', $expCode) . '.json"');
        echo $row['payload_json'];
        exit;
    }
}
?>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Quản trị Tiến trình — Triết Quiz v2.5.1</title>
  <style>
    :root {
      --indigo: #2E1470;
      --crimson: #9E1414;
      --lavender: #B9A6DB;
      --bg: #F7F4FC;
      --surface: #FFFFFF;
      --text: #1F1342;
      --muted: #554978;
      --emerald: #008A58;
      --border: #DDD2F2;
    }
    * { box-sizing: border-box; }
    body {
      margin: 0;
      font-family: system-ui, -apple-system, 'Segoe UI', Roboto, sans-serif;
      background: var(--bg);
      color: var(--text);
    }
    .wrap {
      max-width: 1120px;
      margin: 0 auto;
      padding: 20px 16px 40px;
    }
    .card {
      background: var(--surface);
      border: 1px solid var(--border);
      border-radius: 18px;
      padding: 18px;
      box-shadow: 0 4px 16px rgba(46, 20, 112, 0.06);
    }
    .login-box {
      max-width: 400px;
      margin: 80px auto;
      text-align: center;
    }
    .title-red { color: var(--crimson); font-weight: 800; }
    .btn {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 6px;
      padding: 10px 16px;
      border-radius: 12px;
      border: none;
      cursor: pointer;
      font-weight: 700;
      font-size: 13.5px;
      text-decoration: none;
    }
    .btn-primary { background: var(--indigo); color: #fff; }
    .btn-danger { background: #FCE8E8; color: var(--crimson); }
    .btn-outline { background: #fff; border: 1px solid var(--border); color: var(--text); }
    .input {
      width: 100%;
      padding: 11px 14px;
      border-radius: 12px;
      border: 1.5px solid var(--border);
      font-size: 14px;
      outline: none;
    }
    .input:focus { border-color: var(--indigo); }
    .kpi-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 12px;
      margin: 16px 0;
    }
    .kpi-val { font-size: 24px; font-weight: 800; color: var(--indigo); }
    .kpi-lbl { font-size: 12.5px; color: var(--muted); margin-top: 2px; }
    table {
      width: 100%;
      border-collapse: collapse;
      font-size: 13.5px;
    }
    th, td {
      padding: 11px 10px;
      text-align: left;
      border-bottom: 1px solid #EFEAF8;
      vertical-align: middle;
    }
    th {
      color: var(--muted);
      font-size: 12px;
      text-transform: uppercase;
      letter-spacing: 0.03em;
    }
    .pill {
      display: inline-block;
      padding: 3px 9px;
      border-radius: 999px;
      font-size: 12px;
      font-weight: 700;
      background: #EDE6FA;
      color: var(--indigo);
    }
    .modal-bg {
      position: fixed;
      inset: 0;
      background: rgba(17, 9, 38, 0.55);
      display: none;
      align-items: center;
      justify-content: center;
      padding: 16px;
      z-index: 50;
    }
    .modal-bg.open { display: flex; }
    .modal-panel {
      background: #fff;
      border-radius: 20px;
      max-width: 720px;
      width: 100%;
      max-height: 85vh;
      overflow-y: auto;
      padding: 20px;
    }
  </style>
</head>
<body>
<?php if (!$isAuthed): ?>
  <div class="wrap">
    <div class="card login-box">
      <div class="pill" style="margin-bottom:10px;">TRIẾT QUIZ • ADMIN</div>
      <h2 class="title-red" style="margin:4px 0 6px;">Quản trị Tiến trình Học tập</h2>
      <p style="margin:0 0 18px;font-size:13.5px;color:var(--muted);">Nhập mật khẩu quản trị để xem tiến trình người dùng</p>
      <?php if ($loginError): ?>
        <div style="background:#FCE8E8;color:var(--crimson);padding:9px 12px;border-radius:10px;font-size:13px;font-weight:600;margin-bottom:12px;">
          <?= h($loginError) ?>
        </div>
      <?php endif; ?>
      <form method="post" style="display:flex;flex-direction:column;gap:12px;">
        <input class="input" type="password" name="admin_password" placeholder="Nhập mật khẩu..." required autofocus />
        <button class="btn btn-primary" type="submit" style="width:100%;">Đăng nhập</button>
      </form>
    </div>
  </div>
<?php else: ?>
  <?php
    $pdo = getDatabaseConnection();
    $search = trim((string) ($_GET['q'] ?? ''));
    if ($search !== '') {
        $like = '%' . $search . '%';
        $stmt = $pdo->prepare('SELECT * FROM user_progress WHERE sync_code LIKE :q1 OR full_name LIKE :q2 OR faculty LIKE :q3 OR class_name LIKE :q4 ORDER BY updated_at DESC');
        $stmt->execute([':q1' => $like, ':q2' => $like, ':q3' => $like, ':q4' => $like]);
        $rows = $stmt->fetchAll();
    } else {
        $rows = $pdo->query('SELECT * FROM user_progress ORDER BY updated_at DESC')->fetchAll();
    }

    $totalUsers = count($rows);
    $totalSessionsAll = 0;
    $sumMastered = 0;
    $parsedRows = [];

    foreach ($rows as $r) {
        $payload = json_decode((string) $r['payload_json'], true) ?: [];
        $progMap = is_array($payload['progressMap'] ?? null) ? $payload['progressMap'] : [];
        $mastered = 0;
        foreach ($progMap as $p) {
            if (!empty($p['isMastered'])) $mastered++;
        }
        $sessions = is_array($payload['sessions'] ?? null) ? $payload['sessions'] : [];
        $xp = (int) ($payload['gamification']['totalXp'] ?? 0);
        $streak = (int) ($payload['gamification']['dailyStreak'] ?? 0);
        $studySec = (int) ($payload['studyTime']['totalStudySeconds'] ?? 0);
        $totalSessionsAll += count($sessions);
        $sumMastered += $mastered;

        $parsedRows[] = [
            'row' => $r,
            'mastered' => $mastered,
            'sessionsCount' => count($sessions),
            'sessions' => array_slice($sessions, 0, 15),
            'xp' => $xp,
            'streak' => $streak,
            'studySec' => $studySec,
        ];
    }
    $avgMastered = $totalUsers > 0 ? round($sumMastered / $totalUsers, 1) : 0;
  ?>
  <div class="wrap">
    <div style="display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;margin-bottom:14px;">
      <div>
        <h1 style="margin:0;font-size:24px;">Quản trị Tiến trình <span class="title-red">Triết Quiz</span></h1>
        <div style="font-size:13px;color:var(--muted);">Nguồn dữ liệu: https://longstars2k7.github.io/TrietQuiz/ • API: <code>api.php</code></div>
      </div>
      <div style="display:flex;gap:8px;">
        <a class="btn btn-outline" href="admin.php">Làm mới</a>
        <a class="btn btn-danger" href="admin.php?logout=1">Đăng xuất</a>
      </div>
    </div>

    <div class="kpi-grid">
      <div class="card">
        <div class="kpi-val"><?= $totalUsers ?></div>
        <div class="kpi-lbl">Người dùng đã lưu tiến trình</div>
      </div>
      <div class="card">
        <div class="kpi-val"><?= $totalSessionsAll ?></div>
        <div class="kpi-lbl">Tổng lượt làm bài đã ghi nhận</div>
      </div>
      <div class="card">
        <div class="kpi-val"><?= $avgMastered ?> / 300</div>
        <div class="kpi-lbl">Trung bình câu đã thuộc</div>
      </div>
    </div>

    <div class="card" style="margin-bottom:14px;">
      <form method="get" style="display:flex;gap:10px;flex-wrap:wrap;">
        <input class="input" style="flex:1;min-width:220px;" type="search" name="q" value="<?= h($search) ?>" placeholder="Tìm theo tên sinh viên, lớp, khoa hoặc mã đồng bộ..." />
        <button class="btn btn-primary" type="submit">Tìm kiếm</button>
        <?php if ($search !== ''): ?>
          <a class="btn btn-outline" href="admin.php">Xóa lọc</a>
        <?php endif; ?>
      </form>
    </div>

    <div class="card" style="overflow-x:auto;">
      <?php if (empty($parsedRows)): ?>
        <div style="text-align:center;padding:30px;color:var(--muted);">Chưa có dữ liệu tiến trình nào được đồng bộ lên server.</div>
      <?php else: ?>
        <table>
          <thead>
            <tr>
              <th>Sinh viên</th>
              <th>Khoa / Lớp</th>
              <th>Đã thuộc</th>
              <th>XP / Chuỗi</th>
              <th>Thời gian học</th>
              <th>Lượt làm</th>
              <th>Cập nhật</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            <?php foreach ($parsedRows as $idx => $item): $r = $item['row']; ?>
              <tr>
                <td>
                  <div style="font-weight:700;"><?= h($r['full_name'] ?: '(Chưa nhập tên)') ?></div>
                  <div style="font-size:11.5px;color:var(--muted);"><code><?= h($r['sync_code']) ?></code></div>
                </td>
                <td>
                  <div><?= h($r['faculty'] ?: '-') ?></div>
                  <div style="font-size:12px;color:var(--muted);"><?= h($r['class_name'] ?: '-') ?></div>
                </td>
                <td><span class="pill" style="background:#E6F9F1;color:var(--emerald);"><?= $item['mastered'] ?> / 300</span></td>
                <td>
                  <div style="font-weight:700;"><?= $item['xp'] ?> XP</div>
                  <div style="font-size:12px;color:var(--muted);"><?= $item['streak'] ?> ngày</div>
                </td>
                <td><?= formatDuration($item['studySec']) ?></td>
                <td><?= $item['sessionsCount'] ?> lượt</td>
                <td style="font-size:12px;color:var(--muted);">
                  <?= date('d/m/Y H:i', (int) floor(((int) $r['updated_at']) / 1000)) ?>
                </td>
                <td>
                  <div style="display:flex;gap:6px;flex-wrap:wrap;">
                    <button class="btn btn-outline" style="padding:6px 10px;font-size:12px;" onclick='openDetail(<?= json_encode($item, JSON_UNESCAPED_UNICODE) ?>)'>Chi tiết</button>
                    <a class="btn btn-outline" style="padding:6px 10px;font-size:12px;" href="admin.php?export=<?= urlencode($r['sync_code']) ?>">JSON</a>
                    <form method="post" onsubmit="return confirm('Xóa tiến trình của sinh viên này?');" style="margin:0;">
                      <input type="hidden" name="delete_code" value="<?= h($r['sync_code']) ?>" />
                      <button class="btn btn-danger" style="padding:6px 10px;font-size:12px;" type="submit">Xóa</button>
                    </form>
                  </div>
                </td>
              </tr>
            <?php endforeach; ?>
          </tbody>
        </table>
      <?php endif; ?>
    </div>
  </div>

  <div class="modal-bg" id="detail-modal" onclick="if(event.target===this)this.classList.remove('open')">
    <div class="modal-panel">
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">
        <h3 style="margin:0;" id="m-title">Chi tiết tiến trình</h3>
        <button class="btn btn-outline" onclick="document.getElementById('detail-modal').classList.remove('open')">Đóng</button>
      </div>
      <div id="m-body"></div>
    </div>
  </div>

  <script>
    function esc(s) {
      return String(s ?? '').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
    }
    function openDetail(item) {
      const r = item.row;
      document.getElementById('m-title').textContent = (r.full_name || r.sync_code) + ' — ' + (r.class_name || '');
      const sessions = item.sessions || [];
      let html = `<p style="margin:0 0 12px;font-size:13.5px;color:#554978;">
        <strong>Khoa:</strong> ${esc(r.faculty)} | <strong>Đã thuộc:</strong> ${item.mastered}/300 | <strong>XP:</strong> ${item.xp}
      </p>`;
      if (!sessions.length) {
        html += '<div style="color:#554978;font-size:13.5px;">Chưa có lượt làm bài nào.</div>';
      } else {
        html += '<table><thead><tr><th>Chế độ</th><th>Kết quả</th><th>Thời gian</th><th>Ngày</th></tr></thead><tbody>';
        sessions.forEach(s => {
          const pct = s.totalQuestions > 0 ? Math.round((s.correctAnswers * 100) / s.totalQuestions) : 0;
          const dt = new Date(s.completedAt).toLocaleString('vi-VN');
          html += `<tr>
            <td>${esc(s.modeName)}</td>
            <td><strong>${s.correctAnswers}/${s.totalQuestions}</strong> (${pct}%)</td>
            <td>${s.durationSeconds}s</td>
            <td style="font-size:12px;">${esc(dt)}</td>
          </tr>`;
        });
        html += '</tbody></table>';
      }
      document.getElementById('m-body').innerHTML = html;
      document.getElementById('detail-modal').classList.add('open');
    }
  </script>
<?php endif; ?>
</body>
</html>
