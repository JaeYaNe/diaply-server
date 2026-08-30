package com.diaply.template;

import com.diaply.ad.service.AdConfigService;
import com.diaply.ai.service.AiCallLogService;
import com.diaply.ai.service.AiService;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.template.entity.TemplateResultEntity;
import com.diaply.template.repository.TemplateResultRepository;
import com.diaply.template.service.TemplateResultServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * 결과지(chunk) 경로에도 일일 한도가 걸린다.
 *
 * <p>이 경로에는 한도가 아예 없었다. 일기를 수정하면 캐시가 evict 되므로 수정을 반복하는 것만으로
 * 무제한 호출이 가능했다. 한도는 캐시가 비어 실제 호출이 나가는 지점에서만 소모한다.
 */
@ExtendWith(MockitoExtension.class)
class TemplateChunkLimitTest {

  @Mock TemplateResultRepository templateResultRepository;
  @Mock AiService aiService;
  @Mock AiCallLogService aiCallLogService;
  @Mock AdConfigService adConfigService;

  @InjectMocks TemplateResultServiceImpl service;

  @Test
  void 캐시에_있으면_한도를_소모하지_않는다() {
    given(templateResultRepository.findByDiaryIdAndTmplKey("diary-1", "TMPL"))
        .willReturn(Optional.of(TemplateResultEntity.builder()
            .resultId("r-1").diaryId("diary-1").tmplKey("TMPL").resultContent("{\"a\":1}").build()));

    String result = service.getOrGenerate("user-1", "본문", "diary-1", "TMPL");

    assertThat(result).isEqualTo("{\"a\":1}");
    verifyNoInteractions(aiCallLogService);
    verifyNoInteractions(aiService);
  }

  @Test
  void 한도를_넘으면_호출하지_않고_선점을_되돌린다() {
    given(templateResultRepository.findByDiaryIdAndTmplKey("diary-1", "TMPL")).willReturn(Optional.empty());
    given(adConfigService.getVal("AI_CHUNK_DAILY_LIMIT")).willReturn("30");
    given(aiCallLogService.reserve("user-1", "diary-1", AiCallLogService.CALL_TYPE_CHUNK, "TMPL"))
        .willReturn("call-31");
    given(aiCallLogService.countTodayUsage("user-1", AiCallLogService.CALL_TYPE_CHUNK)).willReturn(31L);

    assertThatThrownBy(() -> service.getOrGenerate("user-1", "본문", "diary-1", "TMPL"))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.AI_CHUNK_DAILY_LIMIT_EXCEEDED.getCode());

    verify(aiCallLogService).cancel("call-31");
    verify(aiService, never()).generateTemplateChunk(anyString(), anyString());
  }

  @Test
  void 실패한_호출도_로그에_남는다() {
    given(templateResultRepository.findByDiaryIdAndTmplKey("diary-1", "TMPL")).willReturn(Optional.empty());
    given(adConfigService.getVal("AI_CHUNK_DAILY_LIMIT")).willReturn("30");
    given(aiCallLogService.reserve(anyString(), anyString(), anyString(), anyString())).willReturn("call-1");
    given(aiCallLogService.countTodayUsage(anyString(), anyString())).willReturn(1L);
    given(aiService.generateTemplateChunk("본문", "TMPL"))
        .willThrow(new CustomException(ErrorCode.AI_REQUEST_FAILED));

    assertThatThrownBy(() -> service.getOrGenerate("user-1", "본문", "diary-1", "TMPL"))
        .isInstanceOf(CustomException.class);

    // 실패해도 토큰은 나갔다 — 한도에서 빼지 않는다
    verify(aiCallLogService).markFailed(eqCall(), eqCode(), org.mockito.ArgumentMatchers.anyLong());
    verify(aiCallLogService, never()).cancel(anyString());
  }

  private static String eqCall() {
    return org.mockito.ArgumentMatchers.eq("call-1");
  }

  private static String eqCode() {
    return org.mockito.ArgumentMatchers.eq(ErrorCode.AI_REQUEST_FAILED.getCode());
  }
}
