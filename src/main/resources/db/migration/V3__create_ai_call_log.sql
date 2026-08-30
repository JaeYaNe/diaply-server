-- AI 호출 로그.
-- 2026-08-30 운영 배포 때 Flyway 없이 psql 로 먼저 적용했다. 그래서 재실행에 안전하게 쓴다.
-- 기존 일일 한도는 tb_diary.ai_result_date 를 세어 "AI 결과가 붙은 일기 수"를 기준으로 삼았다.
-- 같은 일기 재생성·실패한 호출·동시 요청이 전부 한도를 빠져나가므로, 실제 호출 단위로 기록한다.

CREATE TABLE IF NOT EXISTS tb_ai_call_log (
  call_id      varchar(20)  NOT NULL,
  user_id      varchar(50)  NOT NULL,
  diary_id     varchar(20),
  call_type    varchar(20)  NOT NULL,
  tmpl_key     varchar(30),
  provider     varchar(20),
  model        varchar(30),
  status       varchar(20)  NOT NULL,
  error_code   varchar(50),
  elapsed_ms   integer,
  reg_dt       timestamp    NOT NULL,
  CONSTRAINT pk_ai_call_log PRIMARY KEY (call_id)
);

CREATE INDEX IF NOT EXISTS idx_ai_call_log_user_dt ON tb_ai_call_log (user_id, call_type, reg_dt);
CREATE INDEX IF NOT EXISTS idx_ai_call_log_dt      ON tb_ai_call_log (reg_dt);

COMMENT ON TABLE  tb_ai_call_log            IS 'AI 호출 로그';
COMMENT ON COLUMN tb_ai_call_log.call_id    IS '호출 ID';
COMMENT ON COLUMN tb_ai_call_log.user_id    IS '호출한 회원 ID';
COMMENT ON COLUMN tb_ai_call_log.diary_id   IS '대상 일기 ID';
COMMENT ON COLUMN tb_ai_call_log.call_type  IS '호출 종류 (REVIEW: 총평 / CHUNK: 결과지)';
COMMENT ON COLUMN tb_ai_call_log.tmpl_key   IS '결과지 템플릿 키';
COMMENT ON COLUMN tb_ai_call_log.provider   IS 'AI provider';
COMMENT ON COLUMN tb_ai_call_log.model      IS 'AI 모델';
COMMENT ON COLUMN tb_ai_call_log.status     IS '상태 (RESERVED: 선점 / DONE: 성공 / FAILED: 실패 / CANCELED: 한도 초과로 취소, 한도 계산에서 제외)';
COMMENT ON COLUMN tb_ai_call_log.error_code IS '실패 시 오류 코드';
COMMENT ON COLUMN tb_ai_call_log.elapsed_ms IS '소요 시간(ms)';
COMMENT ON COLUMN tb_ai_call_log.reg_dt     IS '호출 시각';
