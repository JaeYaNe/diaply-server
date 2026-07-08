package com.diaply.report.service;

import com.diaply.comment.entity.Comment;
import com.diaply.comment.repository.CommentRepository;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.report.dto.ReportRequest;
import com.diaply.report.entity.ReportEntity;
import com.diaply.report.repository.ReportRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

  private static final Set<String> VALID_REASON_CODES = Set.of("SPAM", "ABUSE", "OBSCENE", "PRIVACY", "ETC");

  private final ReportRepository reportRepository;
  private final DiaryRepository diaryRepository;
  private final CommentRepository commentRepository;
  private final ObjectMapper objectMapper;

  @Override
  @Transactional
  public void create(String reporterId, ReportRequest request) {
    if (!VALID_REASON_CODES.contains(request.reasonCd())) {
      throw new CustomException(ErrorCode.INVALID_REASON_CODE);
    }
    if (reportRepository.existsByReporterIdAndTargetTypeAndTargetId(
        reporterId, request.targetType(), request.targetId())) {
      throw new CustomException(ErrorCode.REPORT_DUPLICATE);
    }
    TargetInfo target = captureTarget(request.targetType(), request.targetId());
    reportRepository.save(ReportEntity.builder()
      .reporterId(reporterId)
      .targetType(request.targetType())
      .targetId(request.targetId())
      .reasonCd(request.reasonCd())
      .content(request.content())
      .targetOwnerId(target.ownerId())
      .targetSnapshot(target.snapshot())
      .build());
  }

  private TargetInfo captureTarget(String targetType, String targetId) {
    if ("DIARY".equals(targetType)) {
      Diary diary = diaryRepository.findById(targetId)
        .filter(d -> "N".equals(d.getDelYn()))
        .orElseThrow(() -> new CustomException(ErrorCode.DIARY_NOT_FOUND));
      Map<String, Object> snapshot = new LinkedHashMap<>();
      snapshot.put("title", diary.getTitle());
      snapshot.put("content", diary.getContent());
      snapshot.put("emoji", diary.getEmoji());
      snapshot.put("groupId", diary.getGroupId());
      snapshot.put("registerDate", String.valueOf(diary.getRegisterDate()));
      snapshot.put("updateDate", diary.getUpdateDate() != null ? diary.getUpdateDate().toString() : null);
      return new TargetInfo(diary.getUserId(), toJson(snapshot));
    }
    if ("COMMENT".equals(targetType)) {
      Comment comment = commentRepository.findById(targetId)
        .filter(c -> "N".equals(c.getDelYn()))
        .orElseThrow(() -> new CustomException(ErrorCode.COMMENT_NOT_FOUND));
      Map<String, Object> snapshot = new LinkedHashMap<>();
      snapshot.put("content", comment.getContent());
      snapshot.put("diaryId", comment.getDiaryId());
      snapshot.put("registerDate", String.valueOf(comment.getRegisterDate()));
      return new TargetInfo(comment.getUserId(), toJson(snapshot));
    }
    throw new CustomException(ErrorCode.RESOURCE_NOT_FOUND);
  }

  private String toJson(Map<String, Object> data) {
    try {
      return objectMapper.writeValueAsString(data);
    } catch (JsonProcessingException e) {
      log.warn("[Report] 스냅샷 직렬화 실패", e);
      return null;
    }
  }

  private record TargetInfo(String ownerId, String snapshot) {}
}
