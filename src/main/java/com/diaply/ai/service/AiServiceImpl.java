package com.diaply.ai.service;

import com.diaply.ai.dto.ChatRequest;
import com.diaply.ai.guard.AiInputGuard;
import com.diaply.ai.entity.AiPromptTemplateEntity;
import com.diaply.ai.repository.AiPromptTemplateRepository;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.template.entity.VisualTemplateEntity;
import com.diaply.template.repository.VisualTemplateRepository;
import lombok.extern.slf4j.Slf4j;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AiServiceImpl implements AiService {

  private static final int MAX_RESULT_LENGTH = 500;
  private static final String PROVIDER = "deepseek";

  // 429는 순간 레이트리밋, 402는 잔액 소진이다. 같은 차단으로 취급하면 스파이크 한 번에 기능이 죽는다.
  private static final long RATE_LIMIT_BLOCK_MS = Duration.ofMinutes(10).toMillis();
  private static final long BILLING_BLOCK_MS    = Duration.ofHours(6).toMillis();

  private final WebClient deepseekClient;
  private final String deepseekModel;
  private final boolean deepseekAvailable;
  private final AiInputGuard inputGuard;
  private final AiPersonaService aiPersonaService;
  private final AiPromptTemplateRepository templateRepository;
  private final VisualTemplateRepository visualTemplateRepository;

  private volatile long quotaBlockedUntil = 0L;

  private static class QuotaExceededException extends RuntimeException {
    private final long blockMs;
    QuotaExceededException(long blockMs) { this.blockMs = blockMs; }
  }

  private static WebClient buildClient(String baseUrl, String apiKey) {
    HttpClient httpClient = HttpClient.create()
        .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
        .responseTimeout(Duration.ofSeconds(30))
        .doOnConnected(conn -> conn
            .addHandlerLast(new ReadTimeoutHandler(30, TimeUnit.SECONDS))
            .addHandlerLast(new WriteTimeoutHandler(5, TimeUnit.SECONDS)));
    return WebClient.builder()
        .baseUrl(baseUrl)
        .clientConnector(new ReactorClientHttpConnector(httpClient))
        .defaultHeader("Authorization", "Bearer " + apiKey)
        .defaultHeader("Content-Type", "application/json")
        .build();
  }

  public AiServiceImpl(
      @Value("${deepseek.api-key}") String deepseekApiKey,
      @Value("${deepseek.model}")  String deepseekModel,
      AiInputGuard inputGuard,
      AiPersonaService aiPersonaService,
      AiPromptTemplateRepository templateRepository,
      VisualTemplateRepository visualTemplateRepository) {

    this.deepseekModel              = deepseekModel;
    this.deepseekAvailable          = !"none".equals(deepseekApiKey);
    this.inputGuard                 = inputGuard;
    this.aiPersonaService           = aiPersonaService;
    this.templateRepository         = templateRepository;
    this.visualTemplateRepository   = visualTemplateRepository;

    this.deepseekClient = buildClient("https://api.deepseek.com", deepseekApiKey);

    log.info("AI 서비스 초기화 - DeepSeek: {}", deepseekAvailable ? "활성" : "비활성");
  }

  @Override
  public String generateReview(String diaryContent, String personaId) {
    inputGuard.validate(diaryContent);
    String safeContent = inputGuard.sanitize(diaryContent);

    String systemPrompt = aiPersonaService.buildSystemPrompt(personaId);
    String userMessage  = buildUserMessage(safeContent);

    return truncate(callWithQuotaGuard(deepseekModel, systemPrompt, userMessage, personaId));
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
    String systemPrompt = aiPersonaService.buildSystemPrompt(personaId);
    String userMessage  = buildUserMessage(safeContent);

    String result = callWithQuotaGuard(deepseekModel, systemPrompt, userMessage, personaId);
    return Map.of("result", truncate(result), "provider", PROVIDER,
        "systemPrompt", systemPrompt, "userMessage", userMessage);
  }

  @Override
  public String activeModel() {
    return deepseekModel;
  }

  @Override
  public String generateTemplateChunk(String diaryContent, String tmplKey) {
    VisualTemplateEntity tmpl = visualTemplateRepository.findById(tmplKey)
        .orElseThrow(() -> new CustomException(ErrorCode.AI_REQUEST_FAILED));

    // 총평 경로와 같은 방어선을 태운다. 여기는 인젝션 필터도 길이 제한도 없었다.
    inputGuard.validateInjection(diaryContent);
    String safeContent = inputGuard.sanitizeAndClamp(diaryContent);

    String userMsg = tmpl.getAiPrompt().replace("{content}", safeContent);
    String sysMsg  = "JSON만 반환하세요. 마크다운 코드블록 없이. 다른 텍스트 없이.";

    try {
      return callChunkApi(tmpl.getAiModel(), sysMsg, userMsg);
    } catch (CustomException e) {
      throw e;
    } catch (Exception e) {
      log.error("템플릿 청킹 실패 [{}]: {}", tmplKey, e.getMessage());
      throw new CustomException(ErrorCode.AI_REQUEST_FAILED);
    }
  }

  private String callChunkApi(String model, String systemPrompt, String userMessage) {
    ChatRequest request = ChatRequest.builder()
        .model(model)
        .messages(List.of(
            ChatRequest.Message.builder().role("system").content(systemPrompt).build(),
            ChatRequest.Message.builder().role("user").content(userMessage).build()
        ))
        .max_tokens(800)
        .temperature(0.2)
        .build();

    Map<?, ?> response = deepseekClient.post()
        .uri("/chat/completions")
        .bodyValue(request)
        .retrieve()
        .bodyToMono(Map.class)
        .block();

    if (response != null && response.containsKey("choices")) {
      List<?> choices = (List<?>) response.get("choices");
      if (!choices.isEmpty()) {
        Map<?, ?> message = (Map<?, ?>) ((Map<?, ?>) choices.get(0)).get("message");
        String raw = (String) message.get("content");
        // 마크다운 코드블록 제거
        if (raw != null) {
          raw = raw.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
        }
        return raw;
      }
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

  /**
   * 폴백 대상이 없는 단일 provider 구성이므로, 차단 상태를 먼저 확인하고 호출한다.
   */
  private String callWithQuotaGuard(String model, String systemPrompt, String userMessage, String personaId) {
    if (!deepseekAvailable) {
      log.error("AI 요청 실패 - 사용 가능한 provider 없음 [{}]", personaId);
      throw new CustomException(ErrorCode.AI_REQUEST_FAILED);
    }
    if (System.currentTimeMillis() < quotaBlockedUntil) {
      log.warn("AI 요청 차단 - 쿼터 차단 유지 중 [{}]", personaId);
      throw new CustomException(ErrorCode.AI_QUOTA_EXCEEDED);
    }

    try {
      return callApi(model, systemPrompt, userMessage);
    } catch (QuotaExceededException e) {
      quotaBlockedUntil = System.currentTimeMillis() + e.blockMs;
      log.warn("DeepSeek 쿼터 소진 - {}분간 호출 차단", e.blockMs / 60000);
      throw new CustomException(ErrorCode.AI_QUOTA_EXCEEDED);
    } catch (CustomException e) {
      throw e;
    } catch (Exception e) {
      log.error("DeepSeek 호출 오류 [{}]: {}", personaId, e.getMessage());
      throw new CustomException(ErrorCode.AI_REQUEST_FAILED);
    }
  }

  private String truncate(String text) {
    if (text == null) return null;
    String trimmed = text.trim();
    return trimmed.length() <= MAX_RESULT_LENGTH ? trimmed : trimmed.substring(0, MAX_RESULT_LENGTH);
  }

  private String callApi(String model, String systemPrompt, String userMessage) {
    ChatRequest request = ChatRequest.builder()
        .model(model)
        .messages(List.of(
            ChatRequest.Message.builder().role("system").content(systemPrompt).build(),
            ChatRequest.Message.builder().role("user").content(userMessage).build()
        ))
        .max_tokens(500)
        .temperature(0.7)
        .build();

    try {
      Map<?, ?> response = deepseekClient.post()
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
      if (status == 429) throw new QuotaExceededException(RATE_LIMIT_BLOCK_MS);
      if (status == 402) throw new QuotaExceededException(BILLING_BLOCK_MS);
      throw e;
    }
  }
}
