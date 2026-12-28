#!/usr/bin/env bash
set -euo pipefail
umask 077

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BACKUP_DIR="$ROOT_DIR/backups/supabase"
STAMP="$(date +%Y%m%d-%H%M%S)"
ENCRYPTED_ARCHIVE="$BACKUP_DIR/plush-ledger-supabase-$STAMP.tar.gz.enc"
CHECKSUM_FILE="$ENCRYPTED_ARCHIVE.sha256"
WORK_ROOT="$(mktemp -d "${TMPDIR:-/tmp}/rongrong-supabase-backup.XXXXXX")"
WORK_DIR="$WORK_ROOT/$STAMP"
PLAIN_ARCHIVE="$WORK_ROOT/plush-ledger-supabase-$STAMP.tar.gz"
MODE="sql-dump"
BACKUP_PASSPHRASE=""

mkdir -p "$BACKUP_DIR" "$WORK_DIR"
chmod 700 "$BACKUP_DIR" "$WORK_ROOT" "$WORK_DIR"
cd "$ROOT_DIR"

cleanup() {
  BACKUP_PASSPHRASE=""
  rm -rf "$WORK_ROOT"
}
trap cleanup EXIT INT TERM

require_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "缺少必需命令：$1" >&2
    exit 1
  fi
}

file_mode() {
  if stat -f "%Lp" "$1" >/dev/null 2>&1; then
    stat -f "%Lp" "$1"
  else
    stat -c "%a" "$1"
  fi
}

load_backup_passphrase() {
  local passphrase_file="${RONGRONG_BACKUP_PASSPHRASE_FILE:-}"
  local passphrase=""
  local mode=""

  if [[ -n "$passphrase_file" ]]; then
    if [[ ! -f "$passphrase_file" ]]; then
      echo "备份口令文件不存在：$passphrase_file" >&2
      exit 1
    fi
    mode="$(file_mode "$passphrase_file")"
    if [[ "${mode: -2}" != "00" ]]; then
      echo "备份口令文件权限必须禁止组/其他用户访问（建议 chmod 600）：$passphrase_file" >&2
      exit 1
    fi
    passphrase="$(<"$passphrase_file")"
  elif command -v security >/dev/null 2>&1; then
    passphrase="$(security find-generic-password \
      -s "online.xiaoxing.rongrong.supabase-backup" \
      -w 2>/dev/null || true)"
  fi

  if [[ -z "$passphrase" && -n "${RONGRONG_BACKUP_PASSPHRASE:-}" ]]; then
    passphrase="$RONGRONG_BACKUP_PASSPHRASE"
  fi
  if (( ${#passphrase} < 20 )); then
    echo "未找到至少 20 字符的备份口令，已拒绝生成明文备份。" >&2
    echo "请设置 RONGRONG_BACKUP_PASSPHRASE_FILE（chmod 600），或写入 macOS 钥匙串服务 online.xiaoxing.rongrong.supabase-backup。" >&2
    exit 1
  fi
  BACKUP_PASSPHRASE="$passphrase"
}

query_json() {
  local sql="$1"
  local output="$2"
  local temp="$output.tmp"
  local attempt

  for attempt in 1 2 3 4 5 6 7 8; do
    rm -f "$temp"
    if npx --offline supabase db query --linked "$sql" --output json > "$temp"; then
      mv "$temp" "$output"
      return 0
    fi
    # Supabase CLI may return a telemetry shutdown error after writing valid JSON.
    if [[ -s "$temp" ]] && jq -e '.rows | type == "array"' "$temp" >/dev/null 2>&1; then
      mv "$temp" "$output"
      return 0
    fi
    sleep $((attempt * 2))
  done

  rm -f "$temp"
  return 1
}

retry_command() {
  local attempt
  for attempt in 1 2 3 4 5 6 7 8; do
    if "$@"; then
      return 0
    fi
    sleep $((attempt * 2))
  done
  return 1
}

write_manifest() {
  local files_json
  files_json="$(
    cd "$WORK_DIR"
    find . -type f ! -name MANIFEST.json | LC_ALL=C sort | while IFS= read -r file; do
      jq -n \
        --arg path "${file#./}" \
        --arg sha256 "$(shasum -a 256 "$file" | awk '{print $1}')" \
        --argjson bytes "$(wc -c < "$file" | tr -d ' ')" \
        '{path: $path, sha256: $sha256, bytes: $bytes}'
    done | jq -s '.'
  )"

  jq -n \
    --arg project "plush-ledger" \
    --arg projectRef "tjcijqvweivqgqfpoehf" \
    --arg createdAt "$(date -u +"%Y-%m-%dT%H:%M:%SZ")" \
    --arg mode "$MODE" \
    --arg encryption "AES-256-CBC + PBKDF2-HMAC-SHA256 (600000 iterations)" \
    --argjson files "$files_json" \
    '{
      schemaVersion: 2,
      project: $project,
      projectRef: $projectRef,
      createdAt: $createdAt,
      mode: $mode,
      encryption: $encryption,
      files: $files,
      limitations: [
        "Project secrets are not included.",
        "Storage object metadata is included; binary objects require a separate export.",
        "JSON snapshot mode is a readable emergency copy, not a one-command database restore."
      ]
    }' > "$WORK_DIR/MANIFEST.json"
}

require_command jq
require_command npx
require_command openssl
require_command shasum
require_command tar
load_backup_passphrase

if docker info >/dev/null 2>&1; then
  echo "开始导出 Supabase schema..."
  retry_command npx --offline supabase db dump --linked --schema public,auth,storage --file "$WORK_DIR/schema.sql"

  echo "开始导出 Supabase data..."
  retry_command npx --offline supabase db dump --linked --data-only --use-copy --file "$WORK_DIR/data.sql"
else
  MODE="json-snapshot"
  echo "Docker Desktop 未运行，切换为 Supabase Management API JSON 快照。"
  query_json "select public.admin_ops_stats() as stats;" "$WORK_DIR/admin_ops_stats.json"
  query_json "select public.backend_health_snapshot() as health;" "$WORK_DIR/backend_health.json"

  FAILED_TABLES=()

  dump_table() {
    local schema="$1"
    local table="$2"
    local output="$WORK_DIR/${schema}_${table}.json"
    local sql="select coalesce(jsonb_agg(to_jsonb(t)), '[]'::jsonb) as rows from ${schema}.${table} t;"
    if query_json "$sql" "$output"; then
      echo "已导出 ${schema}.${table}"
    else
      FAILED_TABLES+=("${schema}.${table}")
    fi
  }

  for table in \
    profiles \
    transactions \
    categories \
    budgets \
    app_versions \
    app_config \
    feedback \
    official_messages \
    diary_entries \
    app_activity_events \
    mini_users \
    mini_sessions \
    mini_ledger_snapshots \
    mini_feedback \
    mini_email_verifications \
    mini_profile_name_history \
    backend_audit_events
  do
    dump_table public "$table"
  done

  dump_table auth users
  dump_table auth identities
  dump_table storage buckets
  dump_table storage objects

  if (( ${#FAILED_TABLES[@]} > 0 )); then
    echo "备份失败，未导出：${FAILED_TABLES[*]}" >&2
    exit 1
  fi
fi

cp "$ROOT_DIR/supabase/BACKUP_RESTORE.md" "$WORK_DIR/RESTORE.md"
write_manifest

tar -czf "$PLAIN_ARCHIVE" -C "$WORK_ROOT" "$STAMP"
tar -tzf "$PLAIN_ARCHIVE" >/dev/null

printf '%s' "$BACKUP_PASSPHRASE" | openssl enc \
  -aes-256-cbc \
  -salt \
  -pbkdf2 \
  -iter 600000 \
  -md sha256 \
  -in "$PLAIN_ARCHIVE" \
  -out "$ENCRYPTED_ARCHIVE" \
  -pass stdin

# Prove that the passphrase decrypts to a readable tarball before declaring
# success. Plaintext is streamed and never written into the backup directory.
printf '%s' "$BACKUP_PASSPHRASE" | openssl enc \
  -d \
  -aes-256-cbc \
  -pbkdf2 \
  -iter 600000 \
  -md sha256 \
  -in "$ENCRYPTED_ARCHIVE" \
  -pass stdin \
  | tar -tzf - >/dev/null

shasum -a 256 "$ENCRYPTED_ARCHIVE" > "$CHECKSUM_FILE"
chmod 600 "$ENCRYPTED_ARCHIVE" "$CHECKSUM_FILE"

echo "加密备份完成：$ENCRYPTED_ARCHIVE"
echo "完整性校验：$CHECKSUM_FILE"
echo "恢复说明：$ROOT_DIR/supabase/BACKUP_RESTORE.md"
