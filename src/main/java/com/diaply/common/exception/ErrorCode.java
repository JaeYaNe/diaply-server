package com.diaply.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

  // 공통
  INVALID_INPUT(HttpStatus.BAD_REQUEST, "COMMON_001", "잘못된 입력값입니다."),
  INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_002", "서버 오류가 발생했습니다."),
  RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMON_003", "존재하지 않는 리소스입니다."),

  // 회원
  MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "MEMBER_001", "존재하지 않는 회원입니다."),
  EMAIL_DUPLICATE(HttpStatus.CONFLICT, "MEMBER_002", "이미 사용 중인 이메일입니다."),
  NICKNAME_DUPLICATE(HttpStatus.CONFLICT, "MEMBER_003", "이미 사용 중인 닉네임입니다."),
  INVALID_PASSWORD(HttpStatus.UNAUTHORIZED, "MEMBER_004", "비밀번호가 일치하지 않습니다."),
  INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "MEMBER_005", "아이디 또는 비밀번호가 올바르지 않습니다."),

  // 인증
  INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH_001", "유효하지 않은 토큰입니다."),
  EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH_002", "만료된 토큰입니다."),
  UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "AUTH_003", "인증이 필요합니다."),
  REFRESH_TOKEN_NOT_FOUND(HttpStatus.UNAUTHORIZED, "AUTH_004", "로그인이 필요합니다."),
  REFRESH_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "AUTH_005", "로그인이 만료되었습니다. 다시 로그인해주세요."),
  LOGIN_ATTEMPTS_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "AUTH_006", "로그인 시도가 너무 많습니다. 잠시 후 다시 시도해주세요."),

  // 그룹
  GROUP_NOT_FOUND(HttpStatus.NOT_FOUND, "GROUP_001", "존재하지 않는 그룹입니다."),
  INVALID_INVITE_CODE(HttpStatus.BAD_REQUEST, "GROUP_002", "유효하지 않은 초대 코드입니다."),
  ALREADY_GROUP_MEMBER(HttpStatus.CONFLICT, "GROUP_003", "이미 그룹에 참가된 회원입니다."),
  GROUP_ACCESS_DENIED(HttpStatus.FORBIDDEN, "GROUP_004", "그룹 접근 권한이 없습니다."),
  GROUP_PERMISSION_DENIED(HttpStatus.FORBIDDEN, "GROUP_005", "해당 작업을 수행할 권한이 없습니다."),
  OWNER_CANNOT_LEAVE(HttpStatus.BAD_REQUEST, "GROUP_006", "그룹장은 탈퇴할 수 없습니다. ADMIN을 임명한 후 탈퇴해주세요."),
  CANNOT_KICK_OWNER(HttpStatus.BAD_REQUEST, "GROUP_007", "그룹장은 추방할 수 없습니다."),
  MEMBER_NOT_IN_GROUP(HttpStatus.NOT_FOUND, "GROUP_008", "그룹에 속하지 않은 멤버입니다."),

  // 일기
  DIARY_NOT_FOUND(HttpStatus.NOT_FOUND, "DIARY_001", "존재하지 않는 일기입니다."),
  DIARY_ACCESS_DENIED(HttpStatus.FORBIDDEN, "DIARY_002", "일기 접근 권한이 없습니다."),
  GROUP_DIARY_ALREADY_EXISTS(HttpStatus.CONFLICT, "DIARY_003", "해당 그룹에 오늘 이미 일기를 작성했습니다."),

  // 댓글
  COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMENT_001", "존재하지 않는 댓글입니다."),
  COMMENT_ACCESS_DENIED(HttpStatus.FORBIDDEN, "COMMENT_002", "댓글 접근 권한이 없습니다."),

  // AI
  AI_REQUEST_FAILED(HttpStatus.SERVICE_UNAVAILABLE, "AI_001", "AI 요청 처리 중 오류가 발생했습니다."),
  AI_QUOTA_EXCEEDED(HttpStatus.SERVICE_UNAVAILABLE, "AI_002", "AI 서비스 사용량이 초과되었습니다. 잠시 후 다시 시도해주세요."),
  AI_DAILY_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "AI_003", "AI 총평은 하루 10회까지 사용할 수 있습니다."),
  AI_PROMPT_INJECTION(HttpStatus.BAD_REQUEST, "AI_004", "일기 내용에 허용되지 않는 표현이 포함되어 있습니다."),
  AI_PERSONA_NOT_FOUND(HttpStatus.NOT_FOUND, "AI_005", "존재하지 않는 AI 페르소나입니다."),
  AI_DIARY_EXPIRED(HttpStatus.BAD_REQUEST, "AI_006", "작성 후 7일이 지난 일기는 AI 총평을 생성할 수 없습니다."),
  AI_CHUNK_DAILY_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "AI_007", "결과지 생성 한도를 초과했습니다. 내일 다시 시도해주세요."),

  // 알림
  NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "NOTI_001", "존재하지 않는 알림입니다."),
  NOTIFICATION_ACCESS_DENIED(HttpStatus.FORBIDDEN, "NOTI_002", "알림 접근 권한이 없습니다."),
  POKE_ALREADY_SENT(HttpStatus.TOO_MANY_REQUESTS, "NOTI_003", "오늘은 이미 이 그룹을 콕 찔렀어요. 내일 다시 찔러주세요."),

  // 파일
  FILE_INVALID_TYPE(HttpStatus.BAD_REQUEST, "FILE_001", "허용되지 않는 이미지 형식입니다. (jpeg/png/webp)"),
  FILE_TOO_LARGE(HttpStatus.BAD_REQUEST, "FILE_002", "파일 크기는 5MB를 초과할 수 없습니다."),
  FILE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_003", "파일 업로드 중 오류가 발생했습니다."),
  FILE_GROUP_ACCESS_DENIED(HttpStatus.FORBIDDEN, "FILE_004", "다른 사람의 사진 묶음에는 추가할 수 없습니다."),

  // 신고
  REPORT_DUPLICATE(HttpStatus.CONFLICT, "REPORT_001", "이미 신고한 대상입니다."),
  REPORT_NOT_FOUND(HttpStatus.NOT_FOUND, "REPORT_002", "신고 정보를 찾을 수 없습니다."),
  INVALID_REASON_CODE(HttpStatus.BAD_REQUEST, "REPORT_003", "유효하지 않은 신고 사유입니다.");

  private final HttpStatus status;
  private final String code;
  private final String message;
}
