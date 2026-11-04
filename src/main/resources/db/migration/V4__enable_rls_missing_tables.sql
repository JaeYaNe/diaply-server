-- Supabase 보안 경고(rls_disabled_in_public) 대응.
-- 서버는 postgres(BYPASSRLS) 로 접속하므로 정책 없이 RLS 만 켜서 anon/authenticated 의 PostgREST 접근을 막는다.
-- 2026-11-04 운영 DB 에 psql 로 먼저 적용했다. ENABLE 은 재실행해도 안전하다.

ALTER TABLE public.tb_ai_call_log ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.flyway_schema_history ENABLE ROW LEVEL SECURITY;
