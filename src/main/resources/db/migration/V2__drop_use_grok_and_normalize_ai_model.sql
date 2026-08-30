-- Grok(x.ai) 경로 제거에 따른 스키마 정리.
-- Flyway 도입(2026-08-30) 이전에 손으로 적용됐을 수 있어 재실행에 안전하게 쓴다.
-- 결과지 템플릿의 모델 지정을 DeepSeek 로 통일하고, 페르소나의 provider 선택 컬럼을 없앤다.

UPDATE tb_visual_template
   SET ai_model = 'deepseek-chat'
 WHERE ai_model LIKE 'grok%';

ALTER TABLE tb_ai_persona DROP COLUMN IF EXISTS use_grok;

COMMENT ON COLUMN tb_visual_template.ai_model IS 'AI 모델 (deepseek-chat/deepseek-reasoner)';
COMMENT ON COLUMN tb_diary.ai_result IS 'AI 총평';
