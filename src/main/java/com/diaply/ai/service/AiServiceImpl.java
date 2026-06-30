package com.diaply.ai.service;

import com.diaply.ai.dto.GrokRequest;
import com.diaply.ai.entity.AiPersonaEntity;
import com.diaply.ai.entity.AiPromptTemplateEntity;
import com.diaply.ai.guard.AiInputGuard;
import com.diaply.ai.repository.AiPromptTemplateRepository;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AiServiceImpl implements AiService {

  private static final int MAX_RESULT_LENGTH = 500;

  private final WebClient grokClient;
  private final WebClient deepseekClient;
  private final String grokModel;
  private final String deepseekModel;
  private final boolean grokAvailable;
  private final boolean deepseekAvailable;
  private final AiInputGuard inputGuard;
  private final AiPersonaService aiPersonaService;
  private final AiPromptTemplateRepository templateRepository;

  private volatile boolean grokQuotaExhausted     = false;
  private volatile boolean deepseekQuotaExhausted = false;

  private static class QuotaExceededException extends RuntimeException {}

  public AiServiceImpl(
      @Value("${grok.api-key}")    String grokApiKey,
      @Value("${grok.api-url}")    String grokApiUrl,
      @Value("${grok.model}")      String grokModel,
      @Value("${deepseek.api-key}") String deepseekApiKey,
      @Value("${deepseek.model}")  String deepseekModel,
      AiInputGuard inputGuard,
      AiPersonaService aiPersonaService,
      AiPromptTemplateRepository templateRepository) {

    this.grokModel           = grokModel;
    this.deepseekModel       = deepseekModel;
    this.grokAvailable       = !"none".equals(grokApiKey);
    this.deepseekAvailable   = !"none".equals(deepseekApiKey);
    this.inputGuard          = inputGuard;
    this.aiPersonaService    = aiPersonaService;
    this.templateRepository  = templateRepository;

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
  public String generateReview(String diaryContent, String personaId) {
    inputGuard.validate(diaryContent);
    String safeContent = inputGuard.sanitize(diaryContent);

    AiPersonaEntity persona = aiPersonaService.findPersonaById(personaId);
    String systemPrompt     = aiPersonaService.buildSystemPrompt(personaId);
    String userMessage      = buildUserMessage(safeContent);

    boolean preferGrok = persona.isUseGrok();

    if (preferGrok) {
      String result = tryGrok(safeContent, systemPrompt, userMessage, personaId);
      if (result != null) return truncate(result);
      result = tryDeepSeek(safeContent, systemPrompt, userMessage, personaId);
      if (result != null) return truncate(result);
    } else {
      String result = tryDeepSeek(safeContent, systemPrompt, userMessage, personaId);
      if (result != null) return truncate(result);
      result = tryGrok(safeContent, systemPrompt, userMessage, personaId);
      if (result != null) return truncate(result);
    }

    if ((!grokAvailable || grokQuotaExhausted) && (!deepseekAvailable || deepseekQuotaExhausted)) {
      log.warn("AI 요청 실패 - 모든 provider 쿼터 소진 [{}]", personaId);
      throw new CustomException(ErrorCode.AI_QUOTA_EXCEEDED);
    }
    log.error("AI 요청 실패 - 사용 가능한 provider 없음 [{}]", personaId);
    throw new CustomException(ErrorCode.AI_REQUEST_FAILED);
  }

  @Override
  public Map<String, String> previewPrompt(String diaryContent, String personaId) {
    String safeContent  = inputGuard.sanitize(diaryContent);
    String systemPrompt = aiPersonaService.buildSystemPrompt(personaId);
    String userMessage  = buildUserMessage(safeContent);
    return Map.of("systemPrompt", systemPrompt, "userMessage", userMessage, "safeContent", safeContent);
  }

  @Override
  public Map<String, String> generateReviewWithMeta(String diaryContent, String personaId) {
    inputGuard.validate(diaryContent);
    String safeContent  = inputGuard.sanitize(diaryContent);
    AiPersonaEntity persona = aiPersonaService.findPersonaById(personaId);
    String systemPrompt = aiPersonaService.buildSystemPrompt(personaId);
    String userMessage  = buildUserMessage(safeContent);
    boolean preferGrok  = persona.isUseGrok();

    if (preferGrok) {
      String result = tryGrok(safeContent, systemPrompt, userMessage, personaId);
      if (result != null) return Map.of("result", truncate(result), "provider", "grok",
          "systemPrompt", systemPrompt, "userMessage", userMessage);
      result = tryDeepSeek(safeContent, systemPrompt, userMessage, personaId);
      if (result != null) return Map.of("result", truncate(result), "provider", "deepseek",
          "systemPrompt", systemPrompt, "userMessage", userMessage);
    } else {
      String result = tryDeepSeek(safeContent, systemPrompt, userMessage, personaId);
      if (result != null) return Map.of("result", truncate(result), "provider", "deepseek",
          "systemPrompt", systemPrompt, "userMessage", userMessage);
      result = tryGrok(safeContent, systemPrompt, userMessage, personaId);
      if (result != null) return Map.of("result", truncate(result), "provider", "grok",
          "systemPrompt", systemPrompt, "userMessage", userMessage);
    }
    throw new CustomException(ErrorCode.AI_REQUEST_FAILED);
  }

  private String buildUserMessage(String content) {
    Map<String, String> templates = templateRepository.findByUseYnOrderByTemplateId("Y")
        .stream().collect(Collectors.toMap(AiPromptTemplateEntity::getTemplateId, AiPromptTemplateEntity::getContent));
    String wrapper = templates.getOrDefault("USER_WRAPPER",
        "[하루 기록 시작]\n{content}\n[하루 기록 끝]\n위 기록을 총평해주세요.");
    return wrapper.replace("{content}", content);
  }

  private String tryGrok(String content, String systemPrompt, String userMessage, String personaId) {
    if (!grokAvailable || grokQuotaExhausted) return null;
    try {
      return callApi(grokClient, grokModel, systemPrompt, userMessage);
    } catch (QuotaExceededException e) {
      grokQuotaExhausted = true;
      log.warn("Grok 쿼터 소진 - DeepSeek으로 전환");
      return null;
    } catch (Exception e) {
      log.error("Grok 호출 오류 [{}]: {}", personaId, e.getMessage());
      return null;
    }
  }

  private String tryDeepSeek(String content, String systemPrompt, String userMessage, String personaId) {
    if (!deepseekAvailable || deepseekQuotaExhausted) return null;
    try {
      return callApi(deepseekClient, deepseekModel, systemPrompt, userMessage);
    } catch (QuotaExceededException e) {
      deepseekQuotaExhausted = true;
      log.warn("DeepSeek 쿼터 소진 - Grok으로 전환");
      return null;
    } catch (Exception e) {
      log.error("DeepSeek 호출 오류 [{}]: {}", personaId, e.getMessage());
      return null;
    }
  }

  private String truncate(String text) {
    if (text == null) return null;
    String trimmed = text.trim();
    return trimmed.length() <= MAX_RESULT_LENGTH ? trimmed : trimmed.substring(0, MAX_RESULT_LENGTH);
  }

  private String callApi(WebClient client, String model, String systemPrompt, String userMessage) {
    GrokRequest request = GrokRequest.builder()
        .model(model)
        .messages(List.of(
            GrokRequest.Message.builder().role("system").content(systemPrompt).build(),
            GrokRequest.Message.builder().role("user").content(userMessage).build()
        ))
        .max_tokens(500)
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
      if (status == 429 || status == 402) {
        throw new QuotaExceededException();
      }
      throw e;
    }
  }
}
