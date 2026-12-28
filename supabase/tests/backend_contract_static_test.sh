#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
MIGRATION="$ROOT_DIR/supabase/migrations/20260723165351_backend_reliability_security_v2.sql"
MINI_FUNCTION="$ROOT_DIR/supabase/functions/wechat-mini-ledger/index.ts"

assert_contains() {
  local file="$1"
  local pattern="$2"
  local label="$3"
  if ! grep -Eq "$pattern" "$file"; then
    echo "FAIL: $label" >&2
    exit 1
  fi
}

assert_contains "$MIGRATION" "create or replace function public\\.mini_snapshot_push" "missing atomic snapshot RPC"
assert_contains "$MIGRATION" "observed_snapshot_revision" "legacy sync must use a session-observed revision"
assert_contains "$MIGRATION" "revoke insert, update, delete on table public\\.mini_ledger_snapshots from service_role" "direct snapshot writes must fail closed"
assert_contains "$MIGRATION" "create or replace function public\\.consume_edge_rate_limit" "missing atomic rate-limit RPC"
assert_contains "$MIGRATION" "create or replace function public\\.delete_mini_account_data" "missing account deletion RPC"
assert_contains "$MIGRATION" "create or replace function public\\.verify_mini_email_code" "missing atomic email verification RPC"
assert_contains "$MIGRATION" "alter table public\\.edge_rate_limits enable row level security" "rate-limit table must have RLS"
assert_contains "$MIGRATION" "alter table public\\.backend_audit_events enable row level security" "audit table must have RLS"
assert_contains "$MIGRATION" "grant execute on function public\\.mini_snapshot_push.*" "snapshot RPC needs an explicit grant"
if grep -Eq "enable trigger publish_app_release_message_trigger" "$MIGRATION"; then
  echo "FAIL: legacy release trigger must stay disabled throughout app_versions backfill" >&2
  exit 1
fi
assert_contains "$MINI_FUNCTION" 'error: "SYNC_CONFLICT"' "409 sync conflict contract missing"
assert_contains "$MINI_FUNCTION" "p_session_id: session\\.id" "snapshot CAS must atomically advance the session revision"
assert_contains "$MINI_FUNCTION" 'action === "logout"' "server-side logout action missing"
assert_contains "$MINI_FUNCTION" 'action === "account\.delete"' "fresh-login deletion action missing"
assert_contains "$MINI_FUNCTION" '"Retry-After"' "rate-limit response must include Retry-After"

if grep -rEn --include='*.ts' 'jsr:@supabase/supabase-js@2"|jsr:@supabase/functions-js/edge-runtime' "$ROOT_DIR/supabase/functions"; then
  echo "FAIL: an unpinned Supabase JSR import remains" >&2
  exit 1
fi

for config in "$ROOT_DIR"/supabase/functions/*/deno.json; do
  if ! jq -e '
    .imports
    | to_entries
    | length > 0
      and all(.[]; .value | test("jsr:@supabase/.+@2\\.110\\.8"))
  ' "$config" >/dev/null; then
    echo "FAIL: Supabase dependency is not exactly pinned in $config" >&2
    exit 1
  fi
done

bash -n "$ROOT_DIR/scripts/supabase_monthly_backup.sh"
echo "backend contract static checks passed"

SESSION_MIGRATION="$ROOT_DIR/supabase/migrations/20261228000100_mini_session_activity.sql"
assert_contains "$SESSION_MIGRATION" "expires_at > v_now" "session expiry must be enforced inside CAS"
assert_contains "$SESSION_MIGRATION" "security_invoker = true" "dashboard view must use caller permissions"
assert_contains "$ROOT_DIR/supabase/functions/admin-console/index.ts" 'select\(admin, "mini_activity_projection"' "dashboard must not load full mini ledgers"
