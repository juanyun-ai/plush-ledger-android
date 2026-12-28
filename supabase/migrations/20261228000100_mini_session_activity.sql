-- Apply after backend_reliability_security_v2. Existing snapshots are unchanged.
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
  -- A logout and a push serialize on the same session. Recheck identity and
  -- expiry inside the transaction, including the no-snapshot path.
  perform id from public.mini_sessions
    where id = p_session_id and user_id = p_user_id and expires_at > v_now
    for update;
  if not found then
    raise exception 'invalid mini session' using errcode = '28000';
  end if;
  if jsonb_typeof(p_payload->'transactions') is distinct from 'array'
     or jsonb_typeof(p_payload->'profile') is distinct from 'object' then
    raise exception 'invalid snapshot shape' using errcode = '22023';
  end if;
  if octet_length(p_payload::text) > 2097152 then
    raise exception 'p_payload exceeds 2 MiB' using errcode = '22001';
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

-- The dashboard needs activity timestamps only. Keep money, notes, profiles,
-- diary entries and drafts outside the result, even for service-role requests.
create or replace view public.mini_activity_projection
with (security_invoker = true) as
select s.user_id, s.created_at, s.updated_at,
       jsonb_build_object('transactions', coalesce((
         select jsonb_agg(jsonb_build_object(
           'date', left(tx->>'date', 10),
           'createdAt', case when jsonb_typeof(tx->'createdAt') = 'number' then tx->'createdAt' end,
           'updatedAt', case when jsonb_typeof(tx->'updatedAt') = 'number' then tx->'updatedAt' end))
         from jsonb_array_elements(case when jsonb_typeof(s.payload->'transactions') = 'array'
                  then s.payload->'transactions' else '[]'::jsonb end) as tx
         where tx->>'date' ~ '^[0-9]{4}-[0-9]{2}-[0-9]{2}$'
       ), '[]'::jsonb)) as payload
from public.mini_ledger_snapshots s;
revoke all on public.mini_activity_projection from public, anon, authenticated;
grant select on public.mini_activity_projection to service_role;
