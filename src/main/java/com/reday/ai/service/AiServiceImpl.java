package com.reday.ai.service;

import com.reday.ai.dto.AiPersona;
import com.reday.ai.dto.GrokRequest;
import com.reday.common.exception.CustomException;
import com.reday.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AiServiceImpl implements AiService {

  private final WebClient grokClient;
  private final WebClient deepseekClient;
  private final String grokModel;
  private final String deepseekModel;

  public AiServiceImpl(
      @Value("${grok.api-key}") String grokApiKey,
      @Value("${grok.api-url}") String grokApiUrl,
      @Value("${grok.model}") String grokModel,
      @Value("${deepseek.api-key}") String deepseekApiKey,
      @Value("${deepseek.model}") String deepseekModel) {

    this.grokModel = grokModel;
    this.deepseekModel = deepseekModel;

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
  }

  @Override
  public String generateReview(String diaryContent, AiPersona persona) {
    try {
      return persona.isUseGrok()
          ? callApi(grokClient, grokModel, diaryContent, persona)
          : callApi(deepseekClient, deepseekModel, diaryContent, persona);
    } catch (CustomException e) {
      throw e;
    } catch (Exception e) {
      log.error("AI 요청 실패 [{}]", persona.name(), e);
      throw new CustomException(ErrorCode.AI_REQUEST_FAILED);
    }
  }

  private String callApi(WebClient client, String model, String content, AiPersona persona) {
    GrokRequest request = GrokRequest.builder()
        .model(model)
        .messages(List.of(
            GrokRequest.Message.builder().role("system").content(persona.getSystemPrompt()).build(),
            GrokRequest.Message.builder().role("user")
                .content("다음 하루 기록을 총평해주세요:\n\n" + content).build()
        ))
        .build();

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
  }
}
