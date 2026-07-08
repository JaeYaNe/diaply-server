package com.diaply.report;

import com.diaply.comment.entity.Comment;
import com.diaply.comment.repository.CommentRepository;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.report.dto.ReportRequest;
import com.diaply.report.entity.ReportEntity;
import com.diaply.report.repository.ReportRepository;
import com.diaply.report.service.ReportServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

  @Mock
  ReportRepository reportRepository;

  @Mock
  DiaryRepository diaryRepository;

  @Mock
  CommentRepository commentRepository;

  @Spy
  ObjectMapper objectMapper = new ObjectMapper();

  @InjectMocks
  ReportServiceImpl reportService;

  private Diary diary(String userId) {
    return Diary.builder()
      .id("diary-123")
      .userId(userId)
      .title("오늘의 일기")
      .content("본문 내용")
      .emoji("😊")
      .build();
  }

  @Test
  void 정상_신고_접수_스냅샷_기록() {
    ReportRequest request = new ReportRequest("DIARY", "diary-123", "SPAM", "내용");
    given(reportRepository.existsByReporterIdAndTargetTypeAndTargetId(any(), any(), any())).willReturn(false);
    given(diaryRepository.findById("diary-123")).willReturn(Optional.of(diary("writer1")));

    reportService.create("user1", request);

    ArgumentCaptor<ReportEntity> captor = ArgumentCaptor.forClass(ReportEntity.class);
    verify(reportRepository).save(captor.capture());
    ReportEntity saved = captor.getValue();
    assertThat(saved.getReporterId()).isEqualTo("user1");
    assertThat(saved.getTargetOwnerId()).isEqualTo("writer1");
    assertThat(saved.getTargetSnapshot()).contains("오늘의 일기").contains("본문 내용");
  }

  @Test
  void 댓글_신고_스냅샷_기록() {
    ReportRequest request = new ReportRequest("COMMENT", "chat-1", "ABUSE", null);
    given(reportRepository.existsByReporterIdAndTargetTypeAndTargetId(any(), any(), any())).willReturn(false);
    given(commentRepository.findById("chat-1")).willReturn(Optional.of(
      Comment.builder().id("chat-1").userId("writer2").diaryId("diary-123").content("악성 댓글").build()));

    reportService.create("user1", request);

    ArgumentCaptor<ReportEntity> captor = ArgumentCaptor.forClass(ReportEntity.class);
    verify(reportRepository).save(captor.capture());
    assertThat(captor.getValue().getTargetOwnerId()).isEqualTo("writer2");
    assertThat(captor.getValue().getTargetSnapshot()).contains("악성 댓글");
  }

  @Test
  void 없는_대상_신고_예외() {
    ReportRequest request = new ReportRequest("DIARY", "diary-404", "SPAM", null);
    given(reportRepository.existsByReporterIdAndTargetTypeAndTargetId(any(), any(), any())).willReturn(false);
    given(diaryRepository.findById("diary-404")).willReturn(Optional.empty());

    assertThatThrownBy(() -> reportService.create("user1", request))
      .isInstanceOf(CustomException.class)
      .satisfies(ex -> assertThat(((CustomException) ex).getCode()).isEqualTo(ErrorCode.DIARY_NOT_FOUND.getCode()));
  }

  @Test
  void 중복_신고_예외() {
    ReportRequest request = new ReportRequest("DIARY", "diary-123", "SPAM", null);
    given(reportRepository.existsByReporterIdAndTargetTypeAndTargetId("user1", "DIARY", "diary-123")).willReturn(true);

    assertThatThrownBy(() -> reportService.create("user1", request))
      .isInstanceOf(CustomException.class)
      .satisfies(ex -> assertThat(((CustomException) ex).getCode()).isEqualTo(ErrorCode.REPORT_DUPLICATE.getCode()));
  }

  @Test
  void 잘못된_사유코드_예외() {
    ReportRequest request = new ReportRequest("DIARY", "diary-123", "INVALID_CODE", null);

    assertThatThrownBy(() -> reportService.create("user1", request))
      .isInstanceOf(CustomException.class)
      .satisfies(ex -> assertThat(((CustomException) ex).getCode()).isEqualTo(ErrorCode.INVALID_REASON_CODE.getCode()));
  }
}
