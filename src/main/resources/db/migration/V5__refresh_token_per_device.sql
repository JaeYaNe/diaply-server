-- refresh 토큰을 기기(로그인)마다 1행으로 둔다.
-- 회원당 1행(PK user_id)이면 앱 로그인이 웹 토큰을 덮어쓰고, 웹이 refresh 할 때 재사용 공격으로 오판해 양쪽 다 로그아웃된다.
-- 기존 행은 token_hash 가 이미 유일하므로 그대로 둔다. RLS 는 V1 에서 이미 켜져 있다.

ALTER TABLE public.tb_refresh_token DROP CONSTRAINT pk_refresh_token;
ALTER TABLE public.tb_refresh_token ADD CONSTRAINT pk_refresh_token PRIMARY KEY (token_hash);
CREATE INDEX idx_refresh_token_user ON public.tb_refresh_token (user_id);

COMMENT ON TABLE public.tb_refresh_token IS 'Refresh Token 저장소 (기기별 1행)';
COMMENT ON COLUMN public.tb_refresh_token.token_hash IS 'SHA-256 해시 (64자 hex, PK)';
