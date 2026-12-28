-- Backend reliability and security convergence.
-- This migration is additive and keeps legacy Android / mini-program clients working.

-- ---------------------------------------------------------------------------
-- Mini-program snapshot optimistic concurrency
-- ---------------------------------------------------------------------------

alter table public.mini_ledger_snapshots
  add column if not exists revision bigint not null default 1;

alter table public.mini_sessions
  add column if not exists observed_snapshot_revision bigint;

alter table public.mini_ledger_snapshots
  drop constraint if exists mini_ledger_snapshots_revision_positive;

alter table public.mini_ledger_snapshots
  add constraint mini_ledger_snapshots_revision_positive
  check (revision > 0);

alter table public.mini_sessions
  drop constraint if exists mini_sessions_observed_snapshot_revision_nonnegative;

alter table public.mini_sessions
  add constraint mini_sessions_observed_snapshot_revision_nonnegative
  check (observed_snapshot_revision is null or observed_snapshot_revision >= 0);

comment on column public.mini_ledger_snapshots.revision is
  'Monotonic server revision used for optimistic concurrency control.';
comment on column public.mini_sessions.observed_snapshot_revision is
  'Last revision actually returned to this session. Legacy pushes use it as their compare-and-set value instead of overwriting unconditionally.';

create or replace function public.mini_snapshot_push(
  p_user_id uuid,
  p_payload jsonb,
  p_expected_revision bigint default null,
  p_session_id uuid default null
)
returns table (
  applied boolean,
  current_revision bigint,
  current_updated_at bigint,
  current_payload jsonb
)
language plpgsql
security definer
set search_path = pg_catalog, public
as $$
declare
  v_snapshot public.mini_ledger_snapshots%rowtype;
  v_now bigint := ((extract(epoch from clock_timestamp()) * 1000)::bigint);
begin
  if p_user_id is null then
    raise exception 'p_user_id is required' using errcode = '22023';
  end if;
  if p_payload is null or jsonb_typeof(p_payload) <> 'object' then
    raise exception 'p_payload must be a JSON object' using errcode = '22023';
  end if;
  if octet_length(p_payload::text) > 524288 then
    raise exception 'p_payload exceeds 512 KiB' using errcode = '22001';
  end if;
  if p_expected_revision is not null and p_expected_revision < 0 then
    raise exception 'p_expected_revision must be non-negative' using errcode = '22023';
  end if;

  loop
    select snapshot.*
    into v_snapshot
    from public.mini_ledger_snapshots as snapshot
    where snapshot.user_id = p_user_id
    for update;

    if found then
      if p_expected_revision is null
         or p_expected_revision <> v_snapshot.revision then
        return query
        select false, v_snapshot.revision, v_snapshot.updated_at, v_snapshot.payload;
        return;
      end if;

      update public.mini_ledger_snapshots as snapshot
      set
        payload = p_payload,
        revision = snapshot.revision + 1,
        updated_at = v_now
      where snapshot.user_id = p_user_id
      returning snapshot.* into v_snapshot;

      if p_session_id is not null then
        update public.mini_sessions
        set
          observed_snapshot_revision = v_snapshot.revision,
          last_used_at = v_now
        where id = p_session_id
          and user_id = p_user_id;
        if not found then
          raise exception 'mini session not found' using errcode = 'P0002';
        end if;
      end if;

      return query
      select true, v_snapshot.revision, v_snapshot.updated_at, v_snapshot.payload;
      return;
    end if;

    if p_expected_revision is not null and p_expected_revision <> 0 then
      return query
      select false, 0::bigint, null::bigint, null::jsonb;
      return;
    end if;

    begin
      insert into public.mini_ledger_snapshots (
        user_id,
        payload,
        revision,
        created_at,
        updated_at
      )
      values (
        p_user_id,
        p_payload,
        1,
        v_now,
        v_now
      )
      returning * into v_snapshot;

      if p_session_id is not null then
        update public.mini_sessions
        set
          observed_snapshot_revision = v_snapshot.revision,
          last_used_at = v_now
        where id = p_session_id
          and user_id = p_user_id;
        if not found then
          raise exception 'mini session not found' using errcode = 'P0002';
        end if;
      end if;

      return query
      select true, v_snapshot.revision, v_snapshot.updated_at, v_snapshot.payload;
      return;
    exception
      when unique_violation then
        -- A concurrent first write won. Re-read it under a row lock.
    end;
  end loop;
end;
$$;

revoke all on function public.mini_snapshot_push(uuid, jsonb, bigint, uuid)
  from public, anon, authenticated;
grant execute on function public.mini_snapshot_push(uuid, jsonb, bigint, uuid)
  to service_role;

-- Delete all mini-account data in one transaction after the Edge Function has
-- performed a fresh wx.login identity check.
create or replace function public.delete_mini_account_data(p_user_id uuid)
returns jsonb
language plpgsql
security invoker
set search_path = pg_catalog, public
as $$
declare
  v_feedback_deleted integer := 0;
  v_user_deleted integer := 0;
begin
  delete from public.mini_feedback
  where mini_user_id = p_user_id;
  get diagnostics v_feedback_deleted = row_count;

  delete from public.mini_users
  where id = p_user_id;
  get diagnostics v_user_deleted = row_count;

  return jsonb_build_object(
    'deleted', v_user_deleted = 1,
    'feedbackDeleted', v_feedback_deleted
  );
end;
$$;

revoke all on function public.delete_mini_account_data(uuid)
  from public, anon, authenticated;
grant execute on function public.delete_mini_account_data(uuid)
  to service_role;

create or replace function public.verify_mini_email_code(
  p_user_id uuid,
  p_email text,
  p_code_hash text
)
returns table (
  verified boolean,
  verified_at bigint
)
language plpgsql
security invoker
set search_path = pg_catalog, public
as $$
declare
  v_now bigint := ((extract(epoch from clock_timestamp()) * 1000)::bigint);
  v_verification_id uuid;
begin
  select verification.id
  into v_verification_id
  from public.mini_email_verifications as verification
  where verification.user_id = p_user_id
    and lower(verification.email) = lower(p_email)
    and verification.code_hash = p_code_hash
    and verification.consumed_at is null
    and verification.expires_at >= v_now
  order by verification.created_at desc
  limit 1
  for update;

  if v_verification_id is null then
    return query select false, null::bigint;
    return;
  end if;

  update public.mini_email_verifications
  set consumed_at = v_now
  where id = v_verification_id
    and consumed_at is null;

  if not found then
    return query select false, null::bigint;
    return;
  end if;

  update public.mini_users
  set
    email = lower(p_email),
    email_verified_at = v_now,
    updated_at = v_now
  where id = p_user_id;

  if not found then
    raise exception 'mini user not found' using errcode = 'P0002';
  end if;

  return query select true, v_now;
end;
$$;

revoke all on function public.verify_mini_email_code(uuid, text, text)
  from public, anon, authenticated;
grant execute on function public.verify_mini_email_code(uuid, text, text)
  to service_role;

-- ---------------------------------------------------------------------------
-- Atomic database-backed rate limiting
-- ---------------------------------------------------------------------------

create table if not exists public.edge_rate_limits (
  scope text not null,
  key_hash text not null,
  window_started_at bigint not null,
  request_count integer not null default 0,
  updated_at bigint not null,
  primary key (scope, key_hash),
  constraint edge_rate_limits_scope_length
    check (char_length(scope) between 1 and 80),
  constraint edge_rate_limits_key_hash_format
    check (key_hash ~ '^[0-9a-f]{64}$'),
  constraint edge_rate_limits_request_count_nonnegative
    check (request_count >= 0)
);

create index if not exists edge_rate_limits_updated_idx
  on public.edge_rate_limits(updated_at);

alter table public.edge_rate_limits enable row level security;
revoke all on table public.edge_rate_limits from public, anon, authenticated;
grant select, insert, update, delete on table public.edge_rate_limits to service_role;

comment on table public.edge_rate_limits is
  'Atomic fixed-window counters for public Edge Function actions. Keys are one-way hashes, never raw IP/email/token values.';

create or replace function public.consume_edge_rate_limit(
  p_scope text,
  p_key_hash text,
  p_max_requests integer,
  p_window_seconds integer
)
returns table (
  is_allowed boolean,
  remaining_requests integer,
  retry_after_seconds integer,
  reset_at bigint
)
language plpgsql
security invoker
set search_path = pg_catalog, public
as $$
declare
  v_now bigint := ((extract(epoch from clock_timestamp()) * 1000)::bigint);
  v_window_ms bigint;
  v_row public.edge_rate_limits%rowtype;
begin
  if p_scope is null or char_length(p_scope) not between 1 and 80 then
    raise exception 'invalid rate-limit scope' using errcode = '22023';
  end if;
  if p_key_hash is null or p_key_hash !~ '^[0-9a-f]{64}$' then
    raise exception 'invalid rate-limit key hash' using errcode = '22023';
  end if;
  if p_max_requests not between 1 and 100000 then
    raise exception 'invalid max request count' using errcode = '22023';
  end if;
  if p_window_seconds not between 1 and 604800 then
    raise exception 'invalid rate-limit window' using errcode = '22023';
  end if;

  v_window_ms := p_window_seconds::bigint * 1000;

  insert into public.edge_rate_limits as current_limit (
    scope,
    key_hash,
    window_started_at,
    request_count,
    updated_at
  )
  values (
    p_scope,
    p_key_hash,
    v_now,
    1,
    v_now
  )
  on conflict (scope, key_hash) do update
  set
    window_started_at = case
      when current_limit.window_started_at + v_window_ms <= v_now
        then v_now
      else current_limit.window_started_at
    end,
    request_count = case
      when current_limit.window_started_at + v_window_ms <= v_now
        then 1
      else least(current_limit.request_count + 1, p_max_requests + 1)
    end,
    updated_at = v_now
  returning * into v_row;

  is_allowed := v_row.request_count <= p_max_requests;
  remaining_requests := greatest(p_max_requests - v_row.request_count, 0);
  reset_at := v_row.window_started_at + v_window_ms;
  retry_after_seconds := case
    when is_allowed then 0
    else greatest(1, ceil((reset_at - v_now)::numeric / 1000)::integer)
  end;
  return next;
end;
$$;

revoke all on function public.consume_edge_rate_limit(text, text, integer, integer)
  from public, anon, authenticated;
grant execute on function public.consume_edge_rate_limit(text, text, integer, integer)
  to service_role;

-- ---------------------------------------------------------------------------
-- Audit trail, health snapshot and bounded operational cleanup
-- ---------------------------------------------------------------------------

create table if not exists public.backend_audit_events (
  id uuid primary key default gen_random_uuid(),
  event_type text not null,
  actor_type text not null default 'system',
  subject_ref text,
  outcome text not null default 'success',
  request_id text,
  metadata jsonb not null default '{}'::jsonb,
  created_at bigint not null default ((extract(epoch from clock_timestamp()) * 1000)::bigint),
  constraint backend_audit_event_type_length
    check (char_length(event_type) between 1 and 100),
  constraint backend_audit_actor_type_valid
    check (actor_type in ('mini_user', 'app_user', 'admin', 'system', 'anonymous')),
  constraint backend_audit_outcome_valid
    check (outcome in ('success', 'denied', 'failure'))
);

create index if not exists backend_audit_events_created_idx
  on public.backend_audit_events(created_at desc);
create index if not exists backend_audit_events_type_created_idx
  on public.backend_audit_events(event_type, created_at desc);

alter table public.backend_audit_events enable row level security;
revoke all on table public.backend_audit_events from public, anon, authenticated;
grant select, insert, update, delete on table public.backend_audit_events to service_role;

comment on table public.backend_audit_events is
  'Service-only operational audit events. subject_ref must be a keyed one-way hash, never a raw user id, email, IP, token, or openid.';

create or replace function public.backend_health_snapshot()
returns jsonb
language sql
stable
security invoker
set search_path = pg_catalog, public
as $$
  select jsonb_build_object(
    'checkedAt', ((extract(epoch from clock_timestamp()) * 1000)::bigint),
    'miniUsers', (select count(*) from public.mini_users),
    'miniSnapshots', (select count(*) from public.mini_ledger_snapshots),
    'miniSessions', jsonb_build_object(
      'active', (
        select count(*)
        from public.mini_sessions
        where expires_at >= ((extract(epoch from clock_timestamp()) * 1000)::bigint)
      ),
      'expired', (
        select count(*)
        from public.mini_sessions
        where expires_at < ((extract(epoch from clock_timestamp()) * 1000)::bigint)
      ),
      'revisionUnknown', (
        select count(*)
        from public.mini_sessions
        where observed_snapshot_revision is null
      )
    ),
    'pendingEmailCodes', (
      select count(*)
      from public.mini_email_verifications
      where consumed_at is null
        and expires_at >= ((extract(epoch from clock_timestamp()) * 1000)::bigint)
    ),
    'rateLimitKeys', (select count(*) from public.edge_rate_limits),
    'auditEvents24h', (
      select count(*)
      from public.backend_audit_events
      where created_at >= ((extract(epoch from clock_timestamp()) * 1000)::bigint) - 86400000
    ),
    'lastSnapshotAt', (select max(updated_at) from public.mini_ledger_snapshots),
    'lastAuditAt', (select max(created_at) from public.backend_audit_events)
  );
$$;

revoke all on function public.backend_health_snapshot()
  from public, anon, authenticated;
grant execute on function public.backend_health_snapshot()
  to service_role;

create or replace function public.cleanup_backend_operational_data()
returns jsonb
language plpgsql
security invoker
set search_path = pg_catalog, public
as $$
declare
  v_now bigint := ((extract(epoch from clock_timestamp()) * 1000)::bigint);
  v_sessions integer := 0;
  v_email_codes integer := 0;
  v_rate_limits integer := 0;
begin
  delete from public.mini_sessions
  where expires_at < v_now;
  get diagnostics v_sessions = row_count;

  delete from public.mini_email_verifications
  where created_at < v_now - 7 * 86400000
     or (consumed_at is not null and consumed_at < v_now - 86400000);
  get diagnostics v_email_codes = row_count;

  delete from public.edge_rate_limits
  where updated_at < v_now - 7 * 86400000;
  get diagnostics v_rate_limits = row_count;

  return jsonb_build_object(
    'cleanedAt', v_now,
    'sessions', v_sessions,
    'emailCodes', v_email_codes,
    'rateLimitKeys', v_rate_limits
  );
end;
$$;

revoke all on function public.cleanup_backend_operational_data()
  from public, anon, authenticated;
grant execute on function public.cleanup_backend_operational_data()
  to service_role;

-- ---------------------------------------------------------------------------
-- Tighten privileged helper boundary without breaking the Android RPC shape.
-- ---------------------------------------------------------------------------

create or replace function public.profile_account_no_available(
  candidate text,
  current_user_id uuid
)
returns boolean
language sql
stable
security definer
set search_path = pg_catalog, public
as $$
  select (select auth.uid()) is not null
    and current_user_id = (select auth.uid())
    and coalesce(btrim(candidate) ~ '^[A-Za-z]{6,8}$', false)
    and not exists (
      select 1
      from public.profiles as profile
      where profile.account_no is not null
        and lower(profile.account_no) = lower(btrim(candidate))
        and profile.id <> (select auth.uid())
    );
$$;

revoke all on function public.profile_account_no_available(text, uuid)
  from public, anon, authenticated, service_role;
grant execute on function public.profile_account_no_available(text, uuid)
  to authenticated;

-- ---------------------------------------------------------------------------
-- Independent release tracks: Android, iOS and WeChat mini program.
-- Keep mini_program and Android APK columns as legacy aliases.
-- ---------------------------------------------------------------------------

alter table public.app_versions
  drop constraint if exists app_versions_platform_check;

alter table public.app_versions
  add constraint app_versions_platform_check
  check (platform in ('android', 'ios', 'wechat_mini', 'mini_program'));

do $$
begin
  if exists (
    select 1
    from pg_catalog.pg_trigger
    where tgrelid = 'public.app_versions'::regclass
      and tgname = 'publish_app_release_message_trigger'
      and not tgisinternal
  ) then
    execute 'alter table public.app_versions disable trigger publish_app_release_message_trigger';
  end if;
end;
$$;

update public.app_versions
set platform = 'wechat_mini'
where platform = 'mini_program';

-- Preserve the existing release announcement instead of creating a duplicate
-- the first time the canonical wechat_mini row is edited.
update public.official_messages as legacy
set source_key =
  'release:wechat_mini:'
  || substring(legacy.source_key from char_length('release:mini_program:') + 1)
where legacy.source_key like 'release:mini_program:%'
  and not exists (
    select 1
    from public.official_messages as canonical
    where canonical.source_key =
      'release:wechat_mini:'
      || substring(legacy.source_key from char_length('release:mini_program:') + 1)
  );

alter table public.app_versions
  add column if not exists artifact_url text,
  add column if not exists backup_artifact_url text,
  add column if not exists artifact_sha256 text,
  add column if not exists artifact_size_bytes bigint,
  add column if not exists artifact_kind text not null default 'none',
  add column if not exists release_stage text not null default 'production';

update public.app_versions
set
  artifact_url = coalesce(artifact_url, apk_url),
  backup_artifact_url = coalesce(backup_artifact_url, backup_apk_url),
  artifact_sha256 = coalesce(artifact_sha256, sha256),
  artifact_size_bytes = coalesce(artifact_size_bytes, file_size_bytes)
where platform = 'android';

update public.app_versions
set artifact_kind = case
  when platform = 'android' then 'apk'
  when platform = 'ios' and artifact_url is not null then 'app_store'
  when platform in ('wechat_mini', 'mini_program') then 'wechat_build'
  else 'none'
end
where artifact_kind = 'none';

alter table public.app_versions
  drop constraint if exists app_versions_artifact_kind_check,
  drop constraint if exists app_versions_release_stage_check,
  drop constraint if exists app_versions_platform_artifact_kind_check;

alter table public.app_versions
  add constraint app_versions_artifact_kind_check
  check (artifact_kind in ('apk', 'app_store', 'wechat_build', 'none')),
  add constraint app_versions_release_stage_check
  check (release_stage in ('candidate', 'development', 'review', 'production', 'retired')),
  add constraint app_versions_platform_artifact_kind_check
  check (
    (platform = 'android' and artifact_kind = 'apk')
    or (platform = 'ios' and artifact_kind in ('app_store', 'none'))
    or (platform in ('wechat_mini', 'mini_program') and artifact_kind in ('wechat_build', 'none'))
  );

create or replace function public.sync_app_version_artifact_aliases()
returns trigger
language plpgsql
set search_path = pg_catalog, public
as $$
begin
  if new.platform = 'mini_program' then
    new.platform := 'wechat_mini';
  end if;

  if new.platform <> 'android' then
    return new;
  end if;

  if new.artifact_kind is null or new.artifact_kind = 'none' then
    new.artifact_kind := 'apk';
  end if;

  if tg_op = 'INSERT' then
    new.artifact_url := coalesce(new.artifact_url, new.apk_url);
    new.apk_url := coalesce(new.apk_url, new.artifact_url);
    new.backup_artifact_url := coalesce(new.backup_artifact_url, new.backup_apk_url);
    new.backup_apk_url := coalesce(new.backup_apk_url, new.backup_artifact_url);
    new.artifact_sha256 := coalesce(new.artifact_sha256, new.sha256);
    new.sha256 := coalesce(new.sha256, new.artifact_sha256);
    new.artifact_size_bytes := coalesce(new.artifact_size_bytes, new.file_size_bytes);
    new.file_size_bytes := coalesce(new.file_size_bytes, new.artifact_size_bytes);
    return new;
  end if;

  if new.artifact_url is distinct from old.artifact_url then
    new.apk_url := new.artifact_url;
  elsif new.apk_url is distinct from old.apk_url then
    new.artifact_url := new.apk_url;
  end if;

  if new.backup_artifact_url is distinct from old.backup_artifact_url then
    new.backup_apk_url := new.backup_artifact_url;
  elsif new.backup_apk_url is distinct from old.backup_apk_url then
    new.backup_artifact_url := new.backup_apk_url;
  end if;

  if new.artifact_sha256 is distinct from old.artifact_sha256 then
    new.sha256 := new.artifact_sha256;
  elsif new.sha256 is distinct from old.sha256 then
    new.artifact_sha256 := new.sha256;
  end if;

  if new.artifact_size_bytes is distinct from old.artifact_size_bytes then
    new.file_size_bytes := new.artifact_size_bytes;
  elsif new.file_size_bytes is distinct from old.file_size_bytes then
    new.artifact_size_bytes := new.file_size_bytes;
  end if;

  return new;
end;
$$;

drop trigger if exists sync_app_version_artifact_aliases_trigger
  on public.app_versions;
create trigger sync_app_version_artifact_aliases_trigger
before insert or update on public.app_versions
for each row execute function public.sync_app_version_artifact_aliases();

revoke all on function public.sync_app_version_artifact_aliases()
  from public, anon, authenticated;

alter table public.app_versions
  drop constraint if exists app_versions_artifact_size_bytes_check,
  drop constraint if exists app_versions_android_download_required,
  drop constraint if exists app_versions_android_artifact_required;

alter table public.app_versions
  add constraint app_versions_artifact_size_bytes_check
  check (artifact_size_bytes is null or artifact_size_bytes > 0),
  add constraint app_versions_android_artifact_required
  check (
    platform <> 'android'
    or (
      artifact_url is not null
      and artifact_sha256 is not null
      and artifact_size_bytes is not null
      and artifact_size_bytes > 0
      and apk_url is not null
      and sha256 is not null
      and file_size_bytes is not null
      and file_size_bytes > 0
    )
  );

drop policy if exists app_versions_public_read on public.app_versions;
create policy app_versions_public_read
on public.app_versions for select to anon, authenticated
using (active = true and release_stage = 'production');

comment on column public.app_versions.platform is
  'Canonical values: android, ios, wechat_mini. Legacy mini_program remains accepted during migration.';
comment on column public.app_versions.artifact_url is
  'Generic release artifact or store URL. Android keeps apk_url synchronized as a legacy alias.';
comment on column public.app_versions.backup_artifact_url is
  'Generic fallback artifact URL. Android keeps backup_apk_url synchronized as a legacy alias.';
comment on column public.app_versions.artifact_sha256 is
  'Optional generic artifact SHA-256. Required for Android APK releases.';
comment on column public.app_versions.artifact_size_bytes is
  'Optional generic artifact size. Required for Android APK releases.';
comment on column public.app_versions.artifact_kind is
  'Artifact channel: apk, app_store, wechat_build, or none.';
comment on column public.app_versions.release_stage is
  'Independent release lifecycle: candidate, development, review, production, or retired.';

create or replace function public.publish_app_release_message()
returns trigger
language plpgsql
set search_path = pg_catalog, public
as $$
begin
  if new.active and new.release_stage = 'production' then
    insert into public.official_messages (title, body, source_key, created_at, updated_at)
    values (
      case
        when new.platform in ('wechat_mini', 'mini_program')
          then '绒绒记账微信小程序 v' || new.version_name || ' 更新'
        when new.platform = 'ios'
          then '绒绒记账 iOS v' || new.version_name || ' 更新'
        else '绒绒记账 Android v' || new.version_name || ' 更新'
      end,
      coalesce(nullif(new.release_notes, ''), '修复问题并改进使用体验。'),
      'release:' || new.platform || ':' || new.version_code::text,
      new.published_at,
      ((extract(epoch from clock_timestamp()) * 1000)::bigint)
    )
    on conflict (source_key) where source_key is not null do update set
      title = excluded.title,
      body = excluded.body,
      updated_at = excluded.updated_at;
  end if;
  return new;
end;
$$;

drop trigger if exists publish_app_release_message_trigger
  on public.app_versions;
create trigger publish_app_release_message_trigger
after insert or update of
  platform,
  version_code,
  version_name,
  release_notes,
  active,
  release_stage,
  published_at
on public.app_versions
for each row execute function public.publish_app_release_message();

revoke all on function public.publish_app_release_message()
  from public, anon, authenticated;

-- Snapshot mutations must go through mini_snapshot_push. This also makes the
-- migration -> Edge Function cutover fail closed: an older deployed function
-- can still pull, but cannot bypass revision checks with a direct upsert.
revoke insert, update, delete on table public.mini_ledger_snapshots from service_role;
grant select on table public.mini_ledger_snapshots to service_role;

-- Explicit grants are required by the 2026 Data API exposure defaults.
grant select, insert, update, delete on table public.mini_users to service_role;
grant select, insert, update, delete on table public.mini_sessions to service_role;
grant select, insert, update, delete on table public.mini_feedback to service_role;
grant select, insert, update, delete on table public.mini_email_verifications to service_role;
grant select, insert, update, delete on table public.mini_profile_name_history to service_role;
