package com.reday.ai.service;

import com.reday.ai.dto.AiPersona;
import com.reday.ai.dto.GrokRequest;
import com.reday.ai.guard.AiInputGuard;
import com.reday.common.exception.CustomException;
import com.reday.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AiServiceImpl implements AiService {

  private static final int MAX_RESULT_LENGTH = 100;

  private final WebClient grokClient;
  private final WebClient deepseekClient;
  private final String grokModel;
  private final String deepseekModel;
  private final boolean grokAvailable;
  private final boolean deepseekAvailable;
  private final AiInputGuard inputGuard;

  private volatile boolean grokQuotaExhausted = false;
  private volatile boolean deepseekQuotaExhausted = false;

  private static class QuotaExceededException extends RuntimeException {}

  public AiServiceImpl(
      @Value("${grok.api-key}") String grokApiKey,
      @Value("${grok.api-url}") String grokApiUrl,
      @Value("${grok.model}") String grokModel,
      @Value("${deepseek.api-key}") String deepseekApiKey,
      @Value("${deepseek.model}") String deepseekModel,
      AiInputGuard inputGuard) {

    this.grokModel = grokModel;
    this.deepseekModel = deepseekModel;
    this.grokAvailable = !"none".equals(grokApiKey);
    this.deepseekAvailable = !"none".equals(deepseekApiKey);
    this.inputGuard = inputGuard;

    this.grokClient = WebClient.builder()
        .baseUrl(grokApiUrl)
        .defaultHeader("Authorization", "Bearer " + grokApiKey)
        .defaultHeader("Content-Type", "application/json")
        .build();

    this.deepseekClient = WebClient.builder()
        .baseUrl("https://api.deepseek.com")
        .defaultHeader("Authorization", "Bearer " + deepseekApiKey)
        .defaultHeader("Content-Type", "application/json")
        .build();

    log.info("AI 서비스 초기화 - Grok: {}, DeepSeek: {}",
        grokAvailable ? "활성" : "비활성",
        deepseekAvailable ? "활성" : "비활성");
  }

  @Override
  public String generateReview(String diaryContent, AiPersona persona) {
    inputGuard.validate(diaryContent);
    String safeContent = inputGuard.sanitize(diaryContent);
    boolean preferGrok = persona.isUseGrok();

    if (preferGrok) {
      String result = tryGrok(safeContent, persona);
      if (result != null) return truncate(result);
      result = tryDeepSeek(safeContent, persona);
      if (result != null) return truncate(result);
    } else {
      String result = tryDeepSeek(safeContent, persona);
      if (result != null) return truncate(result);
      result = tryGrok(safeContent, persona);
      if (result != null) return truncate(result);
    }

    if ((!grokAvailable || grokQuotaExhausted) && (!deepseekAvailable || deepseekQuotaExhausted)) {
      log.warn("AI 요청 실패 - 모든 provider 쿼터 소진 [{}]", persona.name());
      throw new CustomException(ErrorCode.AI_QUOTA_EXCEEDED);
    }
    log.error("AI 요청 실패 - 사용 가능한 provider 없음 [{}]", persona.name());
    throw new CustomException(ErrorCode.AI_REQUEST_FAILED);
  }

  private String tryGrok(String content, AiPersona persona) {
    if (!grokAvailable || grokQuotaExhausted) return null;
    try {
      return callApi(grokClient, grokModel, content, persona);
    } catch (QuotaExceededException e) {
      grokQuotaExhausted = true;
      log.warn("Grok 쿼터 소진 - DeepSeek으로 전환");
      return null;
    } catch (Exception e) {
      log.error("Grok 호출 오류 [{}]: {}", persona.name(), e.getMessage());
      return null;
    }
  }

  private String tryDeepSeek(String content, AiPersona persona) {
    if (!deepseekAvailable || deepseekQuotaExhausted) return null;
    try {
      return callApi(deepseekClient, deepseekModel, content, persona);
    } catch (QuotaExceededException e) {
      deepseekQuotaExhausted = true;
      log.warn("DeepSeek 쿼터 소진 - Grok으로 전환");
      return null;
    } catch (Exception e) {
      log.error("DeepSeek 호출 오류 [{}]: {}", persona.name(), e.getMessage());
      return null;
    }
  }

  private String truncate(String text) {
    if (text == null) return null;
    String trimmed = text.trim();
    return trimmed.length() <= MAX_RESULT_LENGTH ? trimmed : trimmed.substring(0, MAX_RESULT_LENGTH);
  }

  private String callApi(WebClient client, String model, String content, AiPersona persona) {
    GrokRequest request = GrokRequest.builder()
        .model(model)
        .messages(List.of(
            GrokRequest.Message.builder().role("system").content(persona.getSystemPrompt()).build(),
            GrokRequest.Message.builder().role("user")
                .content("[하루 기록 시작]\n" + content + "\n[하루 기록 끝]\n위 기록을 총평해주세요.").build()
        ))
        .max_tokens(200)
        .temperature(0.7)
        .build();

    try {
      Map<?, ?> response = client.post()
          .uri("/chat/completions")
          .bodyValue(request)
          .retrieve()
          .bodyToMono(Map.class)
          .block();

      if (response != null && response.containsKey("choices")) {
        List<?> choices = (List<?>) response.get("choices");
        if (!choices.isEmpty()) {
          Map<?, ?> message = (Map<?, ?>) ((Map<?, ?>) choices.get(0)).get("message");
          return (String) message.get("content");
        }
      }
      throw new CustomException(ErrorCode.AI_REQUEST_FAILED);
    } catch (WebClientResponseException e) {
      int status = e.getStatusCode().value();
      // 429: rate limit / quota, 402: insufficient balance (DeepSeek)
      if (status == 429 || status == 402) {
        throw new QuotaExceededException();
      }
      throw e;
    }
  }
}
