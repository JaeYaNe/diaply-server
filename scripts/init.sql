-- RE:Day 초기 DB 스키마 (PostgreSQL / Supabase)
-- Supabase SQL Editor에서 실행

-- 회원
CREATE TABLE IF NOT EXISTS tb_user (
    user_id         CHAR(20)        NOT NULL,
    id              VARCHAR(50)     NOT NULL,
    pw              VARCHAR(255),
    profile         CHAR(20),
    nick_nm         VARCHAR(50)     NOT NULL,
    service_type    CHAR(1)         NOT NULL DEFAULT 'N',
    authon          CHAR(1)         NOT NULL DEFAULT 'N',
    register_date   DATE            NOT NULL DEFAULT CURRENT_DATE,
    del_yn          CHAR(1)         NOT NULL DEFAULT 'N',
    CONSTRAINT pk_user PRIMARY KEY (user_id),
    CONSTRAINT uq_user_id UNIQUE (id),
    CONSTRAINT uq_user_nick UNIQUE (nick_nm)
);
COMMENT ON TABLE  tb_user IS '회원';
COMMENT ON COLUMN tb_user.user_id      IS '회원 PK';
COMMENT ON COLUMN tb_user.id           IS '로그인 아이디';
COMMENT ON COLUMN tb_user.pw           IS 'BCrypt 암호화 비밀번호';
COMMENT ON COLUMN tb_user.profile      IS '프로필 파일그룹ID';
COMMENT ON COLUMN tb_user.service_type IS '소셜계정타입 N=일반 G=구글 K=카카오';
COMMENT ON COLUMN tb_user.authon       IS '권한 N=일반 Y=관리자';
COMMENT ON COLUMN tb_user.del_yn       IS '탈퇴유무';

-- 그룹
CREATE TABLE IF NOT EXISTS tb_group (
    group_id        CHAR(20)        NOT NULL,
    group_nm        VARCHAR(50)     NOT NULL,
    join_code       CHAR(6)         NOT NULL,
    register_date   DATE            NOT NULL DEFAULT CURRENT_DATE,
    del_yn          CHAR(1)         NOT NULL DEFAULT 'N',
    CONSTRAINT pk_group PRIMARY KEY (group_id),
    CONSTRAINT uq_group_join_code UNIQUE (join_code)
);
COMMENT ON TABLE  tb_group IS '그룹';
COMMENT ON COLUMN tb_group.join_code IS '6자리 입장코드';
COMMENT ON COLUMN tb_group.del_yn    IS '삭제유무';

-- 그룹 멤버
CREATE TABLE IF NOT EXISTS tb_group_member (
    group_id        CHAR(20)        NOT NULL,
    user_id         CHAR(20)        NOT NULL,
    register_date   DATE            NOT NULL DEFAULT CURRENT_DATE,
    del_yn          CHAR(1)         NOT NULL DEFAULT 'N',
    CONSTRAINT pk_group_member PRIMARY KEY (group_id, user_id)
);
COMMENT ON TABLE  tb_group_member IS '그룹 멤버';
COMMENT ON COLUMN tb_group_member.del_yn IS '삭제유무';
CREATE INDEX IF NOT EXISTS idx_group_member_user ON tb_group_member (user_id);

-- 일기
CREATE TABLE IF NOT EXISTS tb_diary (
    diary_id        CHAR(20)        NOT NULL,
    user_id         CHAR(20)        NOT NULL,
    group_id        CHAR(20),
    title           VARCHAR(100),
    content         TEXT,
    ai_result       TEXT,
    file_grp_id     CHAR(20),
    register_date   DATE            NOT NULL DEFAULT CURRENT_DATE,
    update_date     DATE,
    del_yn          CHAR(1)         NOT NULL DEFAULT 'N',
    CONSTRAINT pk_diary PRIMARY KEY (diary_id)
);
COMMENT ON TABLE  tb_diary IS '일기';
COMMENT ON COLUMN tb_diary.ai_result   IS 'Grok AI 총평';
COMMENT ON COLUMN tb_diary.file_grp_id IS '첨부파일 그룹ID';
COMMENT ON COLUMN tb_diary.del_yn      IS '삭제유무';
CREATE INDEX IF NOT EXISTS idx_diary_user  ON tb_diary (user_id);
CREATE INDEX IF NOT EXISTS idx_diary_group ON tb_diary (group_id);

-- 댓글
CREATE TABLE IF NOT EXISTS tb_chat (
    chat_id         CHAR(20)        NOT NULL,
    user_id         CHAR(20)        NOT NULL,
    diary_id        CHAR(20)        NOT NULL,
    content         VARCHAR(200),
    register_date   DATE            NOT NULL DEFAULT CURRENT_DATE,
    update_date     DATE,
    del_yn          CHAR(1)         NOT NULL DEFAULT 'N',
    CONSTRAINT pk_chat PRIMARY KEY (chat_id)
);
COMMENT ON TABLE  tb_chat IS '댓글';
COMMENT ON COLUMN tb_chat.del_yn IS '삭제유무';
CREATE INDEX IF NOT EXISTS idx_chat_diary ON tb_chat (diary_id);

-- 파일그룹
CREATE TABLE IF NOT EXISTS tb_file_grp (
    file_grp_id     CHAR(20)        NOT NULL,
    register_date   DATE            NOT NULL DEFAULT CURRENT_DATE,
    del_yn          CHAR(1)         NOT NULL DEFAULT 'N',
    CONSTRAINT pk_file_grp PRIMARY KEY (file_grp_id)
);
COMMENT ON TABLE  tb_file_grp IS '파일 그룹';
COMMENT ON COLUMN tb_file_grp.del_yn IS '삭제 유무';

-- 파일
CREATE TABLE IF NOT EXISTS tb_file (
    file_id         CHAR(20)        NOT NULL,
    file_grp_id     CHAR(20)        NOT NULL,
    file_nm         VARCHAR(255)    NOT NULL,
    type            VARCHAR(20),
    size            DECIMAL(20, 0),
    register_date   DATE            NOT NULL DEFAULT CURRENT_DATE,
    del_yn          CHAR(1)         NOT NULL DEFAULT 'N',
    CONSTRAINT pk_file PRIMARY KEY (file_id)
);
COMMENT ON TABLE  tb_file IS '파일';
COMMENT ON COLUMN tb_file.type   IS 'MIME 타입';
COMMENT ON COLUMN tb_file.size   IS '파일 크기 (bytes)';
COMMENT ON COLUMN tb_file.del_yn IS '삭제유무';
CREATE INDEX IF NOT EXISTS idx_file_grp ON tb_file (file_grp_id);

-- 로그
CREATE TABLE IF NOT EXISTS tb_log (
    log_id          CHAR(20)        NOT NULL,
    CONSTRAINT pk_log PRIMARY KEY (log_id)
);
COMMENT ON TABLE tb_log IS '로그';
