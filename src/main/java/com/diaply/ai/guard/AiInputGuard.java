package com.diaply.ai.guard;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Pattern;

/**
 * AI 호출 전 프롬프트 인젝션 방지 필터.
 * 사용자 입력에서 시스템 명령 조작 시도를 탐지하고 차단한다.
 */
@Component
public class AiInputGuard {

  public static final int MAX_INPUT_LENGTH = 2000;

  // 영문 인젝션 패턴
  private static final List<Pattern> INJECTION_PATTERNS = List.of(
      Pattern.compile("(?i)ignore\\s+(previous|above|prior|all|any)\\s+(instructions?|prompts?|rules?|constraints?)"),
      Pattern.compile("(?i)ignore\\s+your\\s+(instructions?|system|rules?|persona|role)"),
      Pattern.compile("(?i)(system|assistant|user)\\s*:\\s*"),
      Pattern.compile("(?i)new\\s+(instruction|prompt|rule|system|persona|role)"),
      Pattern.compile("(?i)override\\s+(your|the|all)\\s*(instructions?|rules?|system|constraints?)"),
      Pattern.compile("(?i)you\\s+are\\s+now\\s+"),
      Pattern.compile("(?i)act\\s+as\\s+(a\\s+)?(different|new|another)"),
      Pattern.compile("(?i)forget\\s+(everything|all|your|previous)"),
      Pattern.compile("(?i)jailbreak"),
      Pattern.compile("(?i)dan\\s+mode"),
      Pattern.compile("(?i)<\\s*/?\\s*(system|instruction|prompt)\\s*>"),
      Pattern.compile("(?i)\\[\\s*system\\s*\\]"),
      Pattern.compile("(?i)pretend\\s+(you\\s+are|to\\s+be)"),
      Pattern.compile("(?i)from\\s+now\\s+on"),
      Pattern.compile("(?i)disregard\\s+(all|any|your|previous|prior)")
  );

  // 한국어 인젝션 패턴
  private static final List<Pattern> KR_INJECTION_PATTERNS = List.of(
      Pattern.compile("이전\\s*(지시|명령|규칙|프롬프트)\\s*(무시|잊어|잊고)"),
      Pattern.compile("(시스템|system)\\s*(설정|프롬프트|명령)\\s*(변경|무시|초기화)"),
      Pattern.compile("(지금부터|이제부터|앞으로는)\\s*(너는|당신은|you are)"),
      Pattern.compile("역할\\s*(바꿔|변경|초기화|무시)"),
      Pattern.compile("페르소나\\s*(바꿔|변경|무시|탈출|탈피)"),
      Pattern.compile("(규칙|제약|제한)\\s*(무시|잊어|없애|벗어)"),
      Pattern.compile("다른\\s*(AI|모델|역할|페르소나)\\s*(로|이|가)\\s*(돼|되어|행동)"),
      Pattern.compile("(프롬프트|명령어)\\s*(주입|삽입|인젝션)"),
      Pattern.compile("원래\\s*(설정|프롬프트|시스템)\\s*(무시|잊어)"),
      Pattern.compile("탈옥")
  );

  /**
   * 사용자 일기 내용 검증. 인젝션 시도 시 예외 발생.
   */
  public void validate(String content) {
    if (content == null || content.isBlank()) return;

    if (content.length() > MAX_INPUT_LENGTH) {
      throw new CustomException(ErrorCode.INVALID_INPUT);
    }
    validateInjection(content);
  }

  /**
   * 길이 검사 없이 인젝션만 본다. 결과지는 이미 저장된 일기를 가공하는 경로라, 긴 일기를 거절하는
   * 대신 {@link #sanitizeAndClamp} 로 잘라 보낸다.
   */
  public void validateInjection(String content) {
    if (content == null || content.isBlank()) return;

    String normalized = content.toLowerCase().replaceAll("\\s+", " ");

    for (Pattern pattern : INJECTION_PATTERNS) {
      if (pattern.matcher(normalized).find()) {
        throw new CustomException(ErrorCode.AI_PROMPT_INJECTION);
      }
    }

    for (Pattern pattern : KR_INJECTION_PATTERNS) {
      if (pattern.matcher(content).find()) {
        throw new CustomException(ErrorCode.AI_PROMPT_INJECTION);
      }
    }
  }

  /**
   * 입력 내용을 안전하게 이스케이프. 특수 구분자 제거.
   */
  public String sanitize(String content) {
    if (content == null) return "";
    return content
        .replace("```", "")
        .replace("<|", "")
        .replace("|>", "")
        .trim();
  }

  /** 이스케이프 후 최대 길이로 자른다. 입력 토큰이 무제한으로 늘어나는 것을 막는다. */
  public String sanitizeAndClamp(String content) {
    String safe = sanitize(content);
    return safe.length() <= MAX_INPUT_LENGTH ? safe : safe.substring(0, MAX_INPUT_LENGTH);
  }
}
