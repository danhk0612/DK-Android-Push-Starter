<?php
declare(strict_types=1);

// Private test network only. Configure DK_PUSH_TEST_DB outside the web root.
function reply(int $status, array $body): never {
    http_response_code($status);
    header('Content-Type: application/json');
    header('Cache-Control: no-store');
    echo json_encode($body, JSON_THROW_ON_ERROR);
    exit;
}

if ($_SERVER['REQUEST_METHOD'] !== 'PUT') {
    header('Allow: PUT');
    reply(405, ['error' => 'PUT required']);
}
$raw = file_get_contents('php://input', false, null, 0, 16385);
if ($raw === false || strlen($raw) > 16384) reply(413, ['error' => 'body too large']);
$r = json_decode($raw, true);
if (!is_array($r) || ($r['appId'] ?? null) !== (getenv('DK_PUSH_TEST_APP') ?: 'io.github.dkpush.starter')
    || !is_string($r['installationId'] ?? null)
    || !preg_match('/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/iD', $r['installationId'])
    || !is_string($r['fcmToken'] ?? null) || trim($r['fcmToken']) === ''
    || !is_int($r['revision'] ?? null) || $r['revision'] < 0
    || !array_key_exists('memberId', $r) || !(is_null($r['memberId']) || is_string($r['memberId']))) {
    reply(400, ['error' => 'invalid registration']);
}

try {
    $path = getenv('DK_PUSH_TEST_DB');
    if (!$path || $path[0] !== '/') reply(503, ['error' => 'configure private database path']);
    umask(0077);
    $db = new PDO('sqlite:' . $path, null, null, [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION]);
    $db->exec('PRAGMA busy_timeout=5000');
    $db->exec('CREATE TABLE IF NOT EXISTS registrations (
        app TEXT NOT NULL, installation TEXT NOT NULL, id TEXT NOT NULL UNIQUE, token TEXT NOT NULL,
        member TEXT, revision INTEGER NOT NULL, PRIMARY KEY(app,installation))');
    $db->exec('BEGIN IMMEDIATE');
    $stmt = $db->prepare('INSERT INTO registrations VALUES (?,?,?,?,?,?)
        ON CONFLICT(app,installation) DO UPDATE SET token=excluded.token, member=excluded.member,
        revision=excluded.revision WHERE excluded.revision > registrations.revision');
    $stmt->execute([$r['appId'], $r['installationId'], bin2hex(random_bytes(16)),
        $r['fcmToken'], $r['memberId'], $r['revision']]);
    $stmt = $db->prepare('SELECT id FROM registrations WHERE app=? AND installation=?');
    $stmt->execute([$r['appId'], $r['installationId']]);
    $id = $stmt->fetchColumn();
    $db->exec('COMMIT');
    reply(200, ['registrationId' => $id]);
} catch (Throwable $e) {
    reply(503, ['error' => 'registration store unavailable']);
}
