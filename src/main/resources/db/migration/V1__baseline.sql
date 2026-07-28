-- Flyway baseline: 2026-07-28 시점 Supabase public 스키마 전체 스냅샷.
-- 이 시점 이전 변경 이력은 Documents/plans/*.sql (참고용, 리플레이 안 함) 참조.

--
-- PostgreSQL database dump
--

\restrict 3hu3jQxS6AWQIjdv1g1hVFThoMVIshenKArBgmjhb4eFZIDLutzv2ZgKggvWojk

-- Dumped from database version 17.6
-- Dumped by pg_dump version 18.3 (Homebrew)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: public; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA public;


--
-- Name: SCHEMA public; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON SCHEMA public IS 'standard public schema';


SET default_table_access_method = heap;

--
-- Name: tb_ad_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_ad_config (
    config_key character varying(50) NOT NULL,
    config_val character varying(200) DEFAULT 'Y'::character varying NOT NULL,
    config_nm character varying(100) NOT NULL,
    upd_dt timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE tb_ad_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_ad_config IS '광고 설정';


--
-- Name: COLUMN tb_ad_config.config_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ad_config.config_key IS '광고설정키';


--
-- Name: COLUMN tb_ad_config.config_val; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ad_config.config_val IS '설정값 (Y/N)';


--
-- Name: COLUMN tb_ad_config.config_nm; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ad_config.config_nm IS '설정명';


--
-- Name: COLUMN tb_ad_config.upd_dt; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ad_config.upd_dt IS '수정일시';


--
-- Name: tb_ai_persona; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_ai_persona (
    persona_id character varying(20) NOT NULL,
    persona_nm character varying(50) NOT NULL,
    emoji character varying(10),
    use_grok character(1) DEFAULT 'N'::bpchar NOT NULL,
    persona_desc text NOT NULL,
    display_order integer DEFAULT 0 NOT NULL,
    use_yn character(1) DEFAULT 'Y'::bpchar NOT NULL
);


--
-- Name: TABLE tb_ai_persona; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_ai_persona IS 'AI 페르소나 관리';


--
-- Name: COLUMN tb_ai_persona.persona_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_persona.persona_id IS '페르소나 ID';


--
-- Name: COLUMN tb_ai_persona.persona_nm; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_persona.persona_nm IS '페르소나 명칭';


--
-- Name: COLUMN tb_ai_persona.emoji; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_persona.emoji IS '대표 이모지';


--
-- Name: COLUMN tb_ai_persona.use_grok; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_persona.use_grok IS 'Grok API 우선 사용 여부 (Y/N)';


--
-- Name: COLUMN tb_ai_persona.persona_desc; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_persona.persona_desc IS '페르소나 설명 (AI 프롬프트에 삽입)';


--
-- Name: COLUMN tb_ai_persona.display_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_persona.display_order IS '표시 순서';


--
-- Name: COLUMN tb_ai_persona.use_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_persona.use_yn IS '사용 여부 (Y/N)';


--
-- Name: tb_ai_prompt_template; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_ai_prompt_template (
    template_id character varying(30) NOT NULL,
    template_type character varying(30) NOT NULL,
    template_nm character varying(100) NOT NULL,
    content text NOT NULL,
    use_yn character(1) DEFAULT 'Y'::bpchar NOT NULL
);


--
-- Name: TABLE tb_ai_prompt_template; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_ai_prompt_template IS 'AI 프롬프트 템플릿 관리';


--
-- Name: COLUMN tb_ai_prompt_template.template_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_prompt_template.template_id IS '템플릿 ID';


--
-- Name: COLUMN tb_ai_prompt_template.template_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_prompt_template.template_type IS '템플릿 유형 (INJECTION_GUARD/ROLE_LOCK/OUTPUT_RULE/USER_WRAPPER)';


--
-- Name: COLUMN tb_ai_prompt_template.template_nm; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_prompt_template.template_nm IS '템플릿 명칭';


--
-- Name: COLUMN tb_ai_prompt_template.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_prompt_template.content IS '프롬프트 내용';


--
-- Name: COLUMN tb_ai_prompt_template.use_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_ai_prompt_template.use_yn IS '사용 여부 (Y/N)';


--
-- Name: tb_answer; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_answer (
    answer_id character(20) NOT NULL,
    inquiry_id character(20) NOT NULL,
    user_id character(20) NOT NULL,
    title character varying(100) NOT NULL,
    content text,
    register_date date DEFAULT CURRENT_DATE NOT NULL,
    update_date date,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL
);


--
-- Name: TABLE tb_answer; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_answer IS '답변';


--
-- Name: COLUMN tb_answer.answer_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_answer.answer_id IS '답변ID';


--
-- Name: COLUMN tb_answer.inquiry_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_answer.inquiry_id IS '문의ID';


--
-- Name: COLUMN tb_answer.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_answer.user_id IS '답변 회원ID(관리자)';


--
-- Name: COLUMN tb_answer.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_answer.title IS '제목';


--
-- Name: COLUMN tb_answer.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_answer.content IS '내용';


--
-- Name: COLUMN tb_answer.register_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_answer.register_date IS '등록일';


--
-- Name: COLUMN tb_answer.update_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_answer.update_date IS '수정일';


--
-- Name: COLUMN tb_answer.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_answer.del_yn IS '삭제유무';


--
-- Name: tb_chat; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_chat (
    chat_id character(20) NOT NULL,
    user_id character(20) NOT NULL,
    diary_id character(20) NOT NULL,
    content character varying(200),
    register_date timestamp without time zone DEFAULT now() NOT NULL,
    update_date timestamp without time zone,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL
);


--
-- Name: TABLE tb_chat; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_chat IS '댓글';


--
-- Name: COLUMN tb_chat.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_chat.del_yn IS '삭제유무';


--
-- Name: tb_credit_account; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_credit_account (
    user_id character varying(36) NOT NULL,
    balance bigint DEFAULT 0 NOT NULL,
    total_earned bigint DEFAULT 0 NOT NULL,
    streak_days integer DEFAULT 0 NOT NULL,
    last_earn_dt date,
    upd_dt timestamp with time zone DEFAULT now()
);


--
-- Name: TABLE tb_credit_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_credit_account IS '사용자 크레딧 계좌';


--
-- Name: COLUMN tb_credit_account.balance; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_credit_account.balance IS '현재 잔액';


--
-- Name: COLUMN tb_credit_account.streak_days; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_credit_account.streak_days IS '현재 연속 작성일 수';


--
-- Name: tb_credit_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_credit_history (
    id bigint NOT NULL,
    user_id character varying(36) NOT NULL,
    amount bigint NOT NULL,
    reason character varying(50) NOT NULL,
    ref_id character varying(36),
    created_at timestamp with time zone DEFAULT now()
);


--
-- Name: TABLE tb_credit_history; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_credit_history IS '크레딧 적립·소모 이력';


--
-- Name: COLUMN tb_credit_history.reason; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_credit_history.reason IS 'DAILY_WRITE/STREAK_3/STREAK_7/STREAK_30/GROUP_STREAK/SIGNUP_BONUS/SPEND_AI';


--
-- Name: tb_credit_history_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.tb_credit_history_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: tb_credit_history_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.tb_credit_history_id_seq OWNED BY public.tb_credit_history.id;


--
-- Name: tb_diary; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_diary (
    diary_id character(20) NOT NULL,
    user_id character(20) NOT NULL,
    group_id character(20),
    title character varying(100),
    content text,
    ai_result text,
    file_grp_id character(20),
    register_date date DEFAULT CURRENT_DATE NOT NULL,
    update_date date,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL,
    emoji character varying(10),
    ai_result_date date,
    ai_persona_id character varying(50),
    ai_status character varying(10)
);


--
-- Name: TABLE tb_diary; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_diary IS '일기';


--
-- Name: COLUMN tb_diary.ai_result; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_diary.ai_result IS 'Grok AI 총평';


--
-- Name: COLUMN tb_diary.file_grp_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_diary.file_grp_id IS '첨부파일 그룹ID';


--
-- Name: COLUMN tb_diary.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_diary.del_yn IS '삭제유무';


--
-- Name: COLUMN tb_diary.emoji; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_diary.emoji IS '이모지 정보';


--
-- Name: COLUMN tb_diary.ai_persona_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_diary.ai_persona_id IS 'AI 총평 페르소나 ID';


--
-- Name: COLUMN tb_diary.ai_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_diary.ai_status IS 'AI 총평 상태 (PENDING/DONE/FAILED)';


--
-- Name: tb_diary_reaction; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_diary_reaction (
    diary_id character varying(20) NOT NULL,
    user_id character(20) NOT NULL,
    emoji character varying(10) NOT NULL,
    created_at timestamp with time zone DEFAULT now()
);


--
-- Name: TABLE tb_diary_reaction; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_diary_reaction IS '일기 이모지 반응';


--
-- Name: COLUMN tb_diary_reaction.diary_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_diary_reaction.diary_id IS '일기 ID';


--
-- Name: COLUMN tb_diary_reaction.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_diary_reaction.user_id IS '사용자 ID';


--
-- Name: COLUMN tb_diary_reaction.emoji; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_diary_reaction.emoji IS '이모지 문자';


--
-- Name: COLUMN tb_diary_reaction.created_at; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_diary_reaction.created_at IS '반응 등록일시';


--
-- Name: tb_diary_tag; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_diary_tag (
    diary_id character(20) NOT NULL,
    tag_id character(20) NOT NULL,
    register_date date DEFAULT CURRENT_DATE NOT NULL
);


--
-- Name: TABLE tb_diary_tag; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_diary_tag IS '일기-태그 관계';


--
-- Name: tb_fcm_token; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_fcm_token (
    token_id character varying(20) NOT NULL,
    user_id character varying(20) NOT NULL,
    token text NOT NULL,
    platform character varying(10) DEFAULT 'WEB'::character varying NOT NULL,
    register_date date DEFAULT CURRENT_DATE NOT NULL
);


--
-- Name: TABLE tb_fcm_token; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_fcm_token IS 'FCM 토큰';


--
-- Name: COLUMN tb_fcm_token.token_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_fcm_token.token_id IS '토큰 ID';


--
-- Name: COLUMN tb_fcm_token.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_fcm_token.user_id IS '회원 ID';


--
-- Name: COLUMN tb_fcm_token.token; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_fcm_token.token IS 'FCM 디바이스 토큰';


--
-- Name: COLUMN tb_fcm_token.platform; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_fcm_token.platform IS '플랫폼(WEB/ANDROID/IOS)';


--
-- Name: COLUMN tb_fcm_token.register_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_fcm_token.register_date IS '등록일';


--
-- Name: tb_file; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_file (
    file_id character(20) NOT NULL,
    file_grp_id character(20) NOT NULL,
    file_nm character varying(255) NOT NULL,
    type character varying(20),
    size numeric(20,0),
    register_date date DEFAULT CURRENT_DATE NOT NULL,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL,
    update_date date
);


--
-- Name: TABLE tb_file; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_file IS '파일';


--
-- Name: COLUMN tb_file.type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_file.type IS 'MIME 타입';


--
-- Name: COLUMN tb_file.size; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_file.size IS '파일 크기 (bytes)';


--
-- Name: COLUMN tb_file.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_file.del_yn IS '삭제유무';


--
-- Name: COLUMN tb_file.update_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_file.update_date IS '수정일';


--
-- Name: tb_file_grp; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_file_grp (
    file_grp_id character(20) NOT NULL,
    register_date date DEFAULT CURRENT_DATE NOT NULL,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL
);


--
-- Name: TABLE tb_file_grp; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_file_grp IS '파일 그룹';


--
-- Name: COLUMN tb_file_grp.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_file_grp.del_yn IS '삭제 유무';


--
-- Name: tb_group; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_group (
    group_id character(20) NOT NULL,
    group_nm character varying(50) NOT NULL,
    join_code character(6) NOT NULL,
    register_date date DEFAULT CURRENT_DATE NOT NULL,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL,
    update_date date,
    file_id character(20),
    group_icon character varying(10),
    created_by character(20)
);


--
-- Name: TABLE tb_group; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_group IS '그룹';


--
-- Name: COLUMN tb_group.join_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_group.join_code IS '6자리 입장코드';


--
-- Name: COLUMN tb_group.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_group.del_yn IS '삭제유무';


--
-- Name: COLUMN tb_group.update_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_group.update_date IS '수정일';


--
-- Name: COLUMN tb_group.file_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_group.file_id IS '그룹 대표 이미지 파일ID';


--
-- Name: COLUMN tb_group.group_icon; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_group.group_icon IS '그룹 이모지 아이콘';


--
-- Name: COLUMN tb_group.created_by; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_group.created_by IS '그룹 생성자 사용자ID';


--
-- Name: tb_group_member; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_group_member (
    group_id character(20) NOT NULL,
    user_id character(20) NOT NULL,
    register_date date DEFAULT CURRENT_DATE NOT NULL,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL,
    role character varying(10) DEFAULT 'MEMBER'::character varying NOT NULL
);


--
-- Name: TABLE tb_group_member; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_group_member IS '그룹 멤버';


--
-- Name: COLUMN tb_group_member.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_group_member.del_yn IS '삭제유무';


--
-- Name: COLUMN tb_group_member.role; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_group_member.role IS '그룹 역할 (OWNER/ADMIN/MEMBER)';


--
-- Name: tb_inquiry; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_inquiry (
    inquiry_id character(20) NOT NULL,
    user_id character(20) NOT NULL,
    title character varying(100) NOT NULL,
    content text,
    status character(1) DEFAULT 'W'::bpchar NOT NULL,
    answer_at character(1) DEFAULT 'N'::bpchar NOT NULL,
    register_date date DEFAULT CURRENT_DATE NOT NULL,
    update_date date,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL
);


--
-- Name: TABLE tb_inquiry; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_inquiry IS '문의';


--
-- Name: COLUMN tb_inquiry.inquiry_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_inquiry.inquiry_id IS '문의ID';


--
-- Name: COLUMN tb_inquiry.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_inquiry.user_id IS '회원ID';


--
-- Name: COLUMN tb_inquiry.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_inquiry.title IS '제목';


--
-- Name: COLUMN tb_inquiry.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_inquiry.content IS '내용';


--
-- Name: COLUMN tb_inquiry.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_inquiry.status IS '문의상태 (W:대기, P:처리중, C:완료)';


--
-- Name: COLUMN tb_inquiry.answer_at; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_inquiry.answer_at IS '답변상태 (Y:완료, N:미완료)';


--
-- Name: COLUMN tb_inquiry.register_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_inquiry.register_date IS '등록일';


--
-- Name: COLUMN tb_inquiry.update_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_inquiry.update_date IS '수정일';


--
-- Name: COLUMN tb_inquiry.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_inquiry.del_yn IS '삭제유무';


--
-- Name: tb_log; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_log (
    log_id character(20) NOT NULL,
    title character varying(100),
    content text,
    register_date date DEFAULT CURRENT_DATE NOT NULL,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL
);


--
-- Name: TABLE tb_log; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_log IS '로그';


--
-- Name: COLUMN tb_log.log_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_log.log_id IS '로그ID';


--
-- Name: COLUMN tb_log.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_log.title IS '제목';


--
-- Name: COLUMN tb_log.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_log.content IS '내용';


--
-- Name: COLUMN tb_log.register_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_log.register_date IS '등록일';


--
-- Name: COLUMN tb_log.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_log.del_yn IS '삭제유무';


--
-- Name: tb_notice; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_notice (
    notice_id character(20) NOT NULL,
    user_id character(20) NOT NULL,
    group_id character(20),
    diary_id character(20),
    type_id character(20) NOT NULL,
    content character varying(255),
    read_yn character(1) DEFAULT 'N'::bpchar NOT NULL,
    register_date timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE tb_notice; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_notice IS '알림';


--
-- Name: COLUMN tb_notice.notice_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice.notice_id IS '알림ID';


--
-- Name: COLUMN tb_notice.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice.user_id IS '수신 회원ID';


--
-- Name: COLUMN tb_notice.group_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice.group_id IS '관련 그룹ID';


--
-- Name: COLUMN tb_notice.diary_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice.diary_id IS '관련 일기ID';


--
-- Name: COLUMN tb_notice.type_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice.type_id IS '알림타입ID';


--
-- Name: COLUMN tb_notice.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice.content IS '알림 내용';


--
-- Name: COLUMN tb_notice.read_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice.read_yn IS '읽음여부';


--
-- Name: COLUMN tb_notice.register_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice.register_date IS '등록일시';


--
-- Name: tb_notice_setting; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_notice_setting (
    user_id character varying(20) NOT NULL,
    all_enabled boolean DEFAULT true NOT NULL,
    disabled_types character varying(200) DEFAULT ''::character varying NOT NULL,
    remind_time time without time zone DEFAULT '22:00:00'::time without time zone NOT NULL
);


--
-- Name: TABLE tb_notice_setting; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_notice_setting IS '알림 설정';


--
-- Name: COLUMN tb_notice_setting.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice_setting.user_id IS '사용자ID';


--
-- Name: COLUMN tb_notice_setting.all_enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice_setting.all_enabled IS '전체 알림 ON/OFF';


--
-- Name: COLUMN tb_notice_setting.disabled_types; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice_setting.disabled_types IS '비활성 알림 타입 목록 (쉼표 구분)';


--
-- Name: COLUMN tb_notice_setting.remind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice_setting.remind_time IS '리마인드 발송 시각 (10분 단위)';


--
-- Name: tb_notice_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_notice_type (
    type_id character(20) NOT NULL,
    title character varying(100) NOT NULL,
    content text,
    register_date date DEFAULT CURRENT_DATE NOT NULL,
    update_date date,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL
);


--
-- Name: TABLE tb_notice_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_notice_type IS '알림 템플릿';


--
-- Name: COLUMN tb_notice_type.type_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice_type.type_id IS '알림타입ID';


--
-- Name: COLUMN tb_notice_type.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice_type.title IS '제목';


--
-- Name: COLUMN tb_notice_type.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice_type.content IS '내용';


--
-- Name: COLUMN tb_notice_type.register_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice_type.register_date IS '등록일';


--
-- Name: COLUMN tb_notice_type.update_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice_type.update_date IS '수정일';


--
-- Name: COLUMN tb_notice_type.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_notice_type.del_yn IS '삭제유무';


--
-- Name: tb_refresh_token; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_refresh_token (
    user_id character(20) NOT NULL,
    token_hash character varying(64) NOT NULL,
    expires_at timestamp without time zone NOT NULL
);


--
-- Name: TABLE tb_refresh_token; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_refresh_token IS 'Refresh Token 저장소';


--
-- Name: COLUMN tb_refresh_token.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_refresh_token.user_id IS '회원ID';


--
-- Name: COLUMN tb_refresh_token.token_hash; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_refresh_token.token_hash IS 'SHA-256 해시 (64자 hex)';


--
-- Name: COLUMN tb_refresh_token.expires_at; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_refresh_token.expires_at IS '만료일시';


--
-- Name: tb_report; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_report (
    report_id bigint NOT NULL,
    reporter_id character varying(30) NOT NULL,
    target_type character varying(10) NOT NULL,
    target_id character varying(30) NOT NULL,
    reason_cd character varying(20) NOT NULL,
    content text,
    status character varying(10) DEFAULT 'PENDING'::character varying NOT NULL,
    register_date timestamp with time zone DEFAULT now() NOT NULL,
    update_date timestamp with time zone,
    target_owner_id character varying(30),
    target_snapshot text
);


--
-- Name: TABLE tb_report; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_report IS '신고';


--
-- Name: COLUMN tb_report.report_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_report.report_id IS '신고 ID';


--
-- Name: COLUMN tb_report.reporter_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_report.reporter_id IS '신고자 사용자 ID';


--
-- Name: COLUMN tb_report.target_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_report.target_type IS '신고 대상 타입 (DIARY/COMMENT)';


--
-- Name: COLUMN tb_report.target_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_report.target_id IS '신고 대상 ID';


--
-- Name: COLUMN tb_report.reason_cd; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_report.reason_cd IS '신고 사유 코드 (SPAM/ABUSE/OBSCENE/PRIVACY/ETC)';


--
-- Name: COLUMN tb_report.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_report.content IS '신고 상세 내용';


--
-- Name: COLUMN tb_report.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_report.status IS '처리 상태 (PENDING/RESOLVED)';


--
-- Name: COLUMN tb_report.register_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_report.register_date IS '등록일시';


--
-- Name: COLUMN tb_report.update_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_report.update_date IS '처리일시';


--
-- Name: COLUMN tb_report.target_owner_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_report.target_owner_id IS '신고 대상 작성자 사용자 ID (신고 시점)';


--
-- Name: COLUMN tb_report.target_snapshot; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_report.target_snapshot IS '신고 시점 대상 스냅샷 (JSON: 제목/내용/작성일 등)';


--
-- Name: tb_report_report_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.tb_report_report_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: tb_report_report_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.tb_report_report_id_seq OWNED BY public.tb_report.report_id;


--
-- Name: tb_tag; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_tag (
    tag_id character(20) NOT NULL,
    tag_nm character varying(50) NOT NULL
);


--
-- Name: TABLE tb_tag; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_tag IS '태그';


--
-- Name: COLUMN tb_tag.tag_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_tag.tag_id IS '태그 PK';


--
-- Name: COLUMN tb_tag.tag_nm; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_tag.tag_nm IS '태그명 (# 기호 제외)';


--
-- Name: tb_template_result; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_template_result (
    result_id character varying(20) NOT NULL,
    diary_id character varying(20) NOT NULL,
    tmpl_key character varying(30) NOT NULL,
    result_content text NOT NULL,
    register_date date,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL
);


--
-- Name: TABLE tb_template_result; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_template_result IS 'Template result cache';


--
-- Name: COLUMN tb_template_result.result_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_template_result.result_id IS 'Result ID';


--
-- Name: COLUMN tb_template_result.diary_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_template_result.diary_id IS 'Diary ID';


--
-- Name: COLUMN tb_template_result.tmpl_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_template_result.tmpl_key IS 'Template key';


--
-- Name: COLUMN tb_template_result.result_content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_template_result.result_content IS 'AI generated result (JSON)';


--
-- Name: COLUMN tb_template_result.register_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_template_result.register_date IS 'Register date';


--
-- Name: COLUMN tb_template_result.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_template_result.del_yn IS 'Delete flag';


--
-- Name: tb_test_ai_prompt_log; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_test_ai_prompt_log (
    log_id bigint NOT NULL,
    persona_id character varying(20),
    diary_content text,
    system_prompt text,
    user_message text,
    llm_result text,
    provider character varying(20),
    elapsed_ms bigint,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: TABLE tb_test_ai_prompt_log; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_test_ai_prompt_log IS 'AI 프롬프트 테스트 실행 로그';


--
-- Name: COLUMN tb_test_ai_prompt_log.log_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_test_ai_prompt_log.log_id IS '로그 ID';


--
-- Name: COLUMN tb_test_ai_prompt_log.persona_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_test_ai_prompt_log.persona_id IS '페르소나 ID';


--
-- Name: COLUMN tb_test_ai_prompt_log.diary_content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_test_ai_prompt_log.diary_content IS '원본 일기 내용';


--
-- Name: COLUMN tb_test_ai_prompt_log.system_prompt; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_test_ai_prompt_log.system_prompt IS '시스템 프롬프트 전문';


--
-- Name: COLUMN tb_test_ai_prompt_log.user_message; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_test_ai_prompt_log.user_message IS '유저 메시지 전문';


--
-- Name: COLUMN tb_test_ai_prompt_log.llm_result; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_test_ai_prompt_log.llm_result IS 'LLM 응답 결과';


--
-- Name: COLUMN tb_test_ai_prompt_log.provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_test_ai_prompt_log.provider IS 'LLM 제공자';


--
-- Name: COLUMN tb_test_ai_prompt_log.elapsed_ms; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_test_ai_prompt_log.elapsed_ms IS '응답 소요 시간(ms)';


--
-- Name: COLUMN tb_test_ai_prompt_log.created_at; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_test_ai_prompt_log.created_at IS '생성일시';


--
-- Name: tb_test_ai_prompt_log_log_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.tb_test_ai_prompt_log_log_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: tb_test_ai_prompt_log_log_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.tb_test_ai_prompt_log_log_id_seq OWNED BY public.tb_test_ai_prompt_log.log_id;


--
-- Name: tb_user; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_user (
    user_id character(20) NOT NULL,
    id character varying(50) NOT NULL,
    pw character varying(255),
    file_id character(20),
    nick_nm character varying(50) NOT NULL,
    service_type character(1) DEFAULT 'N'::bpchar NOT NULL,
    authon character(1) DEFAULT 'U'::bpchar NOT NULL,
    register_date date DEFAULT CURRENT_DATE NOT NULL,
    del_yn character(1) DEFAULT 'N'::bpchar NOT NULL,
    profile_icon character varying(10),
    update_date date,
    email character varying(100),
    social_profile_url character varying(500)
);


--
-- Name: TABLE tb_user; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_user IS '회원';


--
-- Name: COLUMN tb_user.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_user.user_id IS '회원 PK';


--
-- Name: COLUMN tb_user.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_user.id IS '로그인 아이디';


--
-- Name: COLUMN tb_user.pw; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_user.pw IS 'BCrypt 암호화 비밀번호';


--
-- Name: COLUMN tb_user.file_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_user.file_id IS '프로필 파일ID';


--
-- Name: COLUMN tb_user.service_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_user.service_type IS '소셜계정타입 N=일반 G=구글 K=카카오';


--
-- Name: COLUMN tb_user.authon; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_user.authon IS '권한 N=일반 Y=관리자';


--
-- Name: COLUMN tb_user.del_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_user.del_yn IS '탈퇴유무';


--
-- Name: COLUMN tb_user.profile_icon; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_user.profile_icon IS '프로필 아이콘';


--
-- Name: COLUMN tb_user.update_date; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_user.update_date IS '수정일';


--
-- Name: COLUMN tb_user.email; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_user.email IS '이메일 (구글 계정 이메일)';


--
-- Name: COLUMN tb_user.social_profile_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_user.social_profile_url IS '소셜 프로필 이미지 URL (카카오/구글 제공)';


--
-- Name: tb_visual_template; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tb_visual_template (
    tmpl_key character varying(30) NOT NULL,
    tmpl_nm character varying(100) NOT NULL,
    icon character varying(10) DEFAULT '📝'::character varying NOT NULL,
    ai_prompt text NOT NULL,
    ai_model character varying(30) DEFAULT 'deepseek-chat'::character varying NOT NULL,
    use_yn character(1) DEFAULT 'Y'::bpchar NOT NULL,
    sort_ord integer DEFAULT 99 NOT NULL
);


--
-- Name: TABLE tb_visual_template; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.tb_visual_template IS '결과 템플릿 설정';


--
-- Name: COLUMN tb_visual_template.tmpl_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_visual_template.tmpl_key IS '템플릿 키 (receipt/report/police/...)';


--
-- Name: COLUMN tb_visual_template.tmpl_nm; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_visual_template.tmpl_nm IS '템플릿 명';


--
-- Name: COLUMN tb_visual_template.icon; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_visual_template.icon IS '아이콘 이모지';


--
-- Name: COLUMN tb_visual_template.ai_prompt; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_visual_template.ai_prompt IS 'AI 청킹 프롬프트 ({content} 자리에 일기 내용 삽입)';


--
-- Name: COLUMN tb_visual_template.ai_model; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_visual_template.ai_model IS 'AI 모델 (deepseek-chat/grok-3)';


--
-- Name: COLUMN tb_visual_template.use_yn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_visual_template.use_yn IS '사용 여부';


--
-- Name: COLUMN tb_visual_template.sort_ord; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.tb_visual_template.sort_ord IS '정렬 순서';


--
-- Name: tb_credit_history id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_credit_history ALTER COLUMN id SET DEFAULT nextval('public.tb_credit_history_id_seq'::regclass);


--
-- Name: tb_report report_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_report ALTER COLUMN report_id SET DEFAULT nextval('public.tb_report_report_id_seq'::regclass);


--
-- Name: tb_test_ai_prompt_log log_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_test_ai_prompt_log ALTER COLUMN log_id SET DEFAULT nextval('public.tb_test_ai_prompt_log_log_id_seq'::regclass);


--
-- Name: tb_ad_config pk_ad_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_ad_config
    ADD CONSTRAINT pk_ad_config PRIMARY KEY (config_key);


--
-- Name: tb_answer pk_answer; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_answer
    ADD CONSTRAINT pk_answer PRIMARY KEY (answer_id);


--
-- Name: tb_chat pk_chat; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_chat
    ADD CONSTRAINT pk_chat PRIMARY KEY (chat_id);


--
-- Name: tb_diary pk_diary; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_diary
    ADD CONSTRAINT pk_diary PRIMARY KEY (diary_id);


--
-- Name: tb_diary_tag pk_diary_tag; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_diary_tag
    ADD CONSTRAINT pk_diary_tag PRIMARY KEY (diary_id, tag_id);


--
-- Name: tb_fcm_token pk_fcm_token; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_fcm_token
    ADD CONSTRAINT pk_fcm_token PRIMARY KEY (token_id);


--
-- Name: tb_file pk_file; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_file
    ADD CONSTRAINT pk_file PRIMARY KEY (file_id);


--
-- Name: tb_file_grp pk_file_grp; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_file_grp
    ADD CONSTRAINT pk_file_grp PRIMARY KEY (file_grp_id);


--
-- Name: tb_group pk_group; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_group
    ADD CONSTRAINT pk_group PRIMARY KEY (group_id);


--
-- Name: tb_group_member pk_group_member; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_group_member
    ADD CONSTRAINT pk_group_member PRIMARY KEY (group_id, user_id);


--
-- Name: tb_inquiry pk_inquiry; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_inquiry
    ADD CONSTRAINT pk_inquiry PRIMARY KEY (inquiry_id);


--
-- Name: tb_log pk_log; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_log
    ADD CONSTRAINT pk_log PRIMARY KEY (log_id);


--
-- Name: tb_notice pk_notice; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_notice
    ADD CONSTRAINT pk_notice PRIMARY KEY (notice_id);


--
-- Name: tb_notice_setting pk_notice_setting; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_notice_setting
    ADD CONSTRAINT pk_notice_setting PRIMARY KEY (user_id);


--
-- Name: tb_notice_type pk_notice_type; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_notice_type
    ADD CONSTRAINT pk_notice_type PRIMARY KEY (type_id);


--
-- Name: tb_refresh_token pk_refresh_token; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_refresh_token
    ADD CONSTRAINT pk_refresh_token PRIMARY KEY (user_id);


--
-- Name: tb_tag pk_tag; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_tag
    ADD CONSTRAINT pk_tag PRIMARY KEY (tag_id);


--
-- Name: tb_template_result pk_template_result; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_template_result
    ADD CONSTRAINT pk_template_result PRIMARY KEY (result_id);


--
-- Name: tb_user pk_user; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_user
    ADD CONSTRAINT pk_user PRIMARY KEY (user_id);


--
-- Name: tb_visual_template pk_visual_template; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_visual_template
    ADD CONSTRAINT pk_visual_template PRIMARY KEY (tmpl_key);


--
-- Name: tb_ai_persona tb_ai_persona_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_ai_persona
    ADD CONSTRAINT tb_ai_persona_pkey PRIMARY KEY (persona_id);


--
-- Name: tb_ai_prompt_template tb_ai_prompt_template_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_ai_prompt_template
    ADD CONSTRAINT tb_ai_prompt_template_pkey PRIMARY KEY (template_id);


--
-- Name: tb_credit_account tb_credit_account_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_credit_account
    ADD CONSTRAINT tb_credit_account_pkey PRIMARY KEY (user_id);


--
-- Name: tb_credit_history tb_credit_history_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_credit_history
    ADD CONSTRAINT tb_credit_history_pkey PRIMARY KEY (id);


--
-- Name: tb_diary_reaction tb_diary_reaction_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_diary_reaction
    ADD CONSTRAINT tb_diary_reaction_pkey PRIMARY KEY (diary_id, user_id);


--
-- Name: tb_report tb_report_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_report
    ADD CONSTRAINT tb_report_pkey PRIMARY KEY (report_id);


--
-- Name: tb_test_ai_prompt_log tb_test_ai_prompt_log_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_test_ai_prompt_log
    ADD CONSTRAINT tb_test_ai_prompt_log_pkey PRIMARY KEY (log_id);


--
-- Name: tb_fcm_token uq_fcm_token_token; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_fcm_token
    ADD CONSTRAINT uq_fcm_token_token UNIQUE (token);


--
-- Name: tb_group uq_group_join_code; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_group
    ADD CONSTRAINT uq_group_join_code UNIQUE (join_code);


--
-- Name: tb_tag uq_tag_nm; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_tag
    ADD CONSTRAINT uq_tag_nm UNIQUE (tag_nm);


--
-- Name: tb_template_result uq_template_result; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_template_result
    ADD CONSTRAINT uq_template_result UNIQUE (diary_id, tmpl_key);


--
-- Name: tb_user uq_user_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_user
    ADD CONSTRAINT uq_user_id UNIQUE (id);


--
-- Name: tb_user uq_user_nick; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_user
    ADD CONSTRAINT uq_user_nick UNIQUE (nick_nm);


--
-- Name: idx_chat_diary; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_chat_diary ON public.tb_chat USING btree (diary_id);


--
-- Name: idx_credit_history_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_credit_history_user ON public.tb_credit_history USING btree (user_id, created_at DESC);


--
-- Name: idx_diary_group; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_diary_group ON public.tb_diary USING btree (group_id);


--
-- Name: idx_diary_tag_tag; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_diary_tag_tag ON public.tb_diary_tag USING btree (tag_id);


--
-- Name: idx_diary_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_diary_user ON public.tb_diary USING btree (user_id);


--
-- Name: idx_fcm_token_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_fcm_token_user ON public.tb_fcm_token USING btree (user_id);


--
-- Name: idx_file_grp; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_file_grp ON public.tb_file USING btree (file_grp_id);


--
-- Name: idx_group_member_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_group_member_user ON public.tb_group_member USING btree (user_id);


--
-- Name: idx_report_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_report_status ON public.tb_report USING btree (status, register_date DESC);


--
-- Name: idx_template_result_diary; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_template_result_diary ON public.tb_template_result USING btree (diary_id);


--
-- Name: uq_report_once; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uq_report_once ON public.tb_report USING btree (reporter_id, target_type, target_id);


--
-- Name: tb_answer fk_answer_inquiry; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_answer
    ADD CONSTRAINT fk_answer_inquiry FOREIGN KEY (inquiry_id) REFERENCES public.tb_inquiry(inquiry_id);


--
-- Name: tb_answer fk_answer_user; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_answer
    ADD CONSTRAINT fk_answer_user FOREIGN KEY (user_id) REFERENCES public.tb_user(user_id);


--
-- Name: tb_diary_tag fk_diary_tag_diary; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_diary_tag
    ADD CONSTRAINT fk_diary_tag_diary FOREIGN KEY (diary_id) REFERENCES public.tb_diary(diary_id);


--
-- Name: tb_diary_tag fk_diary_tag_tag; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_diary_tag
    ADD CONSTRAINT fk_diary_tag_tag FOREIGN KEY (tag_id) REFERENCES public.tb_tag(tag_id);


--
-- Name: tb_inquiry fk_inquiry_user; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_inquiry
    ADD CONSTRAINT fk_inquiry_user FOREIGN KEY (user_id) REFERENCES public.tb_user(user_id);


--
-- Name: tb_notice fk_notice_diary; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_notice
    ADD CONSTRAINT fk_notice_diary FOREIGN KEY (diary_id) REFERENCES public.tb_diary(diary_id);


--
-- Name: tb_notice fk_notice_type; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_notice
    ADD CONSTRAINT fk_notice_type FOREIGN KEY (type_id) REFERENCES public.tb_notice_type(type_id);


--
-- Name: tb_notice fk_notice_user; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_notice
    ADD CONSTRAINT fk_notice_user FOREIGN KEY (user_id) REFERENCES public.tb_user(user_id);


--
-- Name: tb_refresh_token fk_refresh_token_user; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_refresh_token
    ADD CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES public.tb_user(user_id);


--
-- Name: tb_credit_account tb_credit_account_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_credit_account
    ADD CONSTRAINT tb_credit_account_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.tb_user(user_id) ON DELETE CASCADE;


--
-- Name: tb_credit_history tb_credit_history_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_credit_history
    ADD CONSTRAINT tb_credit_history_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.tb_user(user_id) ON DELETE CASCADE;


--
-- Name: tb_diary_reaction tb_diary_reaction_diary_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_diary_reaction
    ADD CONSTRAINT tb_diary_reaction_diary_id_fkey FOREIGN KEY (diary_id) REFERENCES public.tb_diary(diary_id) ON DELETE CASCADE;


--
-- Name: tb_diary_reaction tb_diary_reaction_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_diary_reaction
    ADD CONSTRAINT tb_diary_reaction_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.tb_user(user_id) ON DELETE CASCADE;


--
-- Name: tb_template_result tb_template_result_diary_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_template_result
    ADD CONSTRAINT tb_template_result_diary_id_fkey FOREIGN KEY (diary_id) REFERENCES public.tb_diary(diary_id) ON DELETE CASCADE;


--
-- Name: tb_template_result tb_template_result_tmpl_key_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tb_template_result
    ADD CONSTRAINT tb_template_result_tmpl_key_fkey FOREIGN KEY (tmpl_key) REFERENCES public.tb_visual_template(tmpl_key) ON DELETE CASCADE;


--
-- Name: tb_ad_config; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_ad_config ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_ai_persona; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_ai_persona ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_ai_prompt_template; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_ai_prompt_template ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_answer; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_answer ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_chat; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_chat ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_credit_account; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_credit_account ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_credit_history; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_credit_history ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_diary; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_diary ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_diary_reaction; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_diary_reaction ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_diary_tag; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_diary_tag ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_fcm_token; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_fcm_token ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_file; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_file ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_file_grp; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_file_grp ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_group; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_group ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_group_member; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_group_member ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_inquiry; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_inquiry ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_log; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_log ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_notice; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_notice ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_notice_setting; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_notice_setting ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_notice_type; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_notice_type ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_refresh_token; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_refresh_token ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_report; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_report ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_tag; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_tag ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_template_result; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_template_result ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_test_ai_prompt_log; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_test_ai_prompt_log ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_user; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_user ENABLE ROW LEVEL SECURITY;

--
-- Name: tb_visual_template; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tb_visual_template ENABLE ROW LEVEL SECURITY;

--
-- PostgreSQL database dump complete
--

\unrestrict 3hu3jQxS6AWQIjdv1g1hVFThoMVIshenKArBgmjhb4eFZIDLutzv2ZgKggvWojk

