-- Isolated database only. Use synthetic users. No configuration or secrets required.
begin;
do $$
declare
  u uuid := gen_random_uuid();
  a uuid := gen_random_uuid();
  b uuid := gen_random_uuid();
  data jsonb := '{"transactions":[{"date":"2026-11-30","amountMinor":2800,"note":"secret_note"}],"profile":{"diary":"secret_diary"}}';
  result record;
  projection text;
begin
  insert into public.mini_users(id,appid,openid) values(u,'regression',u::text);
  insert into public.mini_sessions(id,user_id,token_hash,expires_at)
    values(a,u,a::text,4102444800000),(b,u,b::text,4102444800000);
  select * into result from public.mini_snapshot_push(u,data,0,a);
  assert result.applied and result.current_revision=1;
  select * into result from public.mini_snapshot_push(u,data,0,b);
  assert not result.applied and result.current_revision=1;
  select * into result from public.mini_snapshot_push(u,data,null,b);
  assert not result.applied;
  select payload::text into projection from public.mini_activity_projection where user_id=u;
  assert projection like '%2026-11-30%' and projection not like '%secret%' and projection not like '%amount%';
  assert not has_table_privilege('anon','public.mini_activity_projection','SELECT');
  assert not has_function_privilege('authenticated','public.mini_snapshot_push(uuid,jsonb,bigint,uuid)','EXECUTE');
  update public.mini_sessions set expires_at=0 where id=b;
  begin
    perform public.mini_snapshot_push(u,data,1,b);
    raise exception 'expired session accepted';
  exception when sqlstate '28000' then null;
  end;
  delete from public.mini_sessions where id=a;
  begin
    perform public.mini_snapshot_push(u,data,1,a);
    raise exception 'revoked session accepted';
  exception when sqlstate '28000' then null;
  end;
  assert (select revision=1 from public.mini_ledger_snapshots where user_id=u);
end;
$$;
rollback;
