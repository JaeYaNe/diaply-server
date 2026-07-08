CREATE TABLE IF NOT EXISTS tb_template_result (
  result_id      VARCHAR(20)  NOT NULL,
  diary_id       VARCHAR(20)  NOT NULL REFERENCES tb_diary(diary_id) ON DELETE CASCADE,
  tmpl_key       VARCHAR(30)  NOT NULL REFERENCES tb_visual_template(tmpl_key) ON DELETE CASCADE,
  result_content TEXT         NOT NULL,
  register_date  DATE,
  del_yn         CHAR(1)      NOT NULL DEFAULT 'N',
  CONSTRAINT pk_template_result PRIMARY KEY (result_id),
  CONSTRAINT uq_template_result UNIQUE (diary_id, tmpl_key)
);

CREATE INDEX IF NOT EXISTS idx_template_result_diary ON tb_template_result(diary_id);

COMMENT ON TABLE  tb_template_result IS 'Template result cache';
COMMENT ON COLUMN tb_template_result.result_id      IS 'Result ID';
COMMENT ON COLUMN tb_template_result.diary_id       IS 'Diary ID';
COMMENT ON COLUMN tb_template_result.tmpl_key       IS 'Template key';
COMMENT ON COLUMN tb_template_result.result_content IS 'AI generated result (JSON)';
COMMENT ON COLUMN tb_template_result.register_date  IS 'Register date';
COMMENT ON COLUMN tb_template_result.del_yn         IS 'Delete flag';
