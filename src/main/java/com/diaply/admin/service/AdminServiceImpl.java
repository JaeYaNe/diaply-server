package com.diaply.admin.service;

import com.diaply.ad.service.AdConfigService;
import com.diaply.admin.dto.AdminAiStatsResponse;
import com.diaply.admin.dto.AdminCreditStatsResponse;
import com.diaply.admin.dto.AdminDashboardResponse;
import com.diaply.admin.dto.AdminTestResultDto;
import com.diaply.admin.dto.AdminUserSummary;
import com.diaply.admin.entity.AdminPromptLogEntity;
import com.diaply.admin.repository.AdminPromptLogRepository;
import com.diaply.ai.repository.AiCallLogRepository;
import com.diaply.ai.service.AiService;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.credit.repository.CreditAccountRepository;
import com.diaply.credit.repository.CreditHistoryRepository;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.member.repository.MemberRepository;
import com.diaply.report.dto.ReportAdminResponse;
import com.diaply.report.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

  private final AiService                aiService;
  private final AdminPromptLogRepository logRepository;
  private final DiaryRepository          diaryRepository;
  private final AiCallLogRepository       aiCallLogRepository;
  private final AdConfigService          adConfigService;
  private final CreditAccountRepository  creditAccountRepository;
  private final CreditHistoryRepository  creditHistoryRepository;
  private final MemberRepository         memberRepository;
  private final ReportRepository         reportRepository;

  @Override
  public Map<String, String> previewPrompt(String diaryContent, String personaId) {
    return aiService.previewPrompt(diaryContent, personaId);
  }

  @Override
  @Transactional
  public AdminTestResultDto runTest(String diaryContent, String personaId) {
    long start = System.currentTimeMillis();
    Map<String, String> meta = aiService.generateReviewWithMeta(diaryContent, personaId);
    long elapsed = System.currentTimeMillis() - start;

    AdminPromptLogEntity log = AdminPromptLogEntity.builder()
        .personaId(personaId)
        .diaryContent(diaryContent)
        .systemPrompt(meta.get("systemPrompt"))
        .userMessage(meta.get("userMessage"))
        .llmResult(meta.get("result"))
        .provider(meta.get("provider"))
        .elapsedMs(elapsed)
        .build();
    AdminPromptLogEntity saved = logRepository.save(log);

    return AdminTestResultDto.builder()
        .logId(saved.getLogId())
        .personaId(personaId)
        .diaryContent(diaryContent)
        .systemPrompt(meta.get("systemPrompt"))
        .userMessage(meta.get("userMessage"))
        .llmResult(meta.get("result"))
        .provider(meta.get("provider"))
        .elapsedMs(elapsed)
        .build();
  }

  @Override
  public Page<AdminPromptLogEntity> getLogs(Pageable pageable) {
    return logRepository.findAllByOrderByCreatedAtDesc(pageable);
  }

  @Override
  public AdminAiStatsResponse getAiStats() {
    LocalDate today          = LocalDate.now();
    LocalDateTime todayStart = today.atStartOfDay();
    LocalDateTime todayEnd   = today.plusDays(1).atStartOfDay();

    // 일기 행이 아니라 실제 호출 수를 센다. 재생성·실패·동시 요청이 여기서는 전부 잡힌다.
    long todayTotal  = aiCallLogRepository.countAllUsage(todayStart, todayEnd);
    long failedToday = aiCallLogRepository.countFailed(todayStart, todayEnd);
    Double avgMs     = aiCallLogRepository.avgElapsedMs(todayStart, todayEnd);

    String limitStr = adConfigService.getVal("AI_DAILY_LIMIT");
    long aiLimit = 10L;
    try {
      if (limitStr != null) aiLimit = Long.parseLong(limitStr);
    } catch (NumberFormatException e) {
      log.warn("AI_DAILY_LIMIT 파싱 실패, 기본값 10 사용");
    }

    List<Object[]> dailyRaw = aiCallLogRepository.countByDate(today.minusDays(6).atStartOfDay());
    List<AdminAiStatsResponse.DailyCount> last7days = dailyRaw.stream()
        .map(r -> new AdminAiStatsResponse.DailyCount(
            LocalDate.parse((String) r[0]),
            ((Number) r[1]).longValue()))
        .collect(Collectors.toList());

    List<Object[]> topRaw = aiCallLogRepository.topUsers(todayStart, todayEnd);
    List<AdminAiStatsResponse.UserCount> topUsers = topRaw.stream()
        .map(r -> new AdminAiStatsResponse.UserCount(
            (String) r[0],
            ((Number) r[1]).longValue()))
        .collect(Collectors.toList());

    return new AdminAiStatsResponse(todayTotal, aiLimit, failedToday,
        avgMs == null ? 0L : Math.round(avgMs), last7days, topUsers);
  }

  @Override
  public AdminCreditStatsResponse getCreditStats() {
    long totalBalance = creditAccountRepository.sumTotalBalance();
    long recentEarned = creditHistoryRepository.sumEarnedSince(
        LocalDateTime.now().minusDays(7));
    return new AdminCreditStatsResponse(totalBalance, recentEarned);
  }

  @Override
  public AdminDashboardResponse getDashboardStats() {
    LocalDate today   = LocalDate.now();
    LocalDate from30  = today.minusDays(29);
    LocalDate from14  = today.minusDays(13);

    long totalUsers   = memberRepository.countByDelYn("N");
    long totalDiaries = diaryRepository.countActiveDiaries();
    long diariesToday = diaryRepository.countDiariesToday(today);
    long aiUsageToday = aiCallLogRepository.countAllUsage(today.atStartOfDay(), today.plusDays(1).atStartOfDay());

    List<AdminDashboardResponse.DailyCount> userJoin = memberRepository.countJoinByDate(from30)
        .stream().map(r -> new AdminDashboardResponse.DailyCount(r[0].toString(), ((Number) r[1]).longValue()))
        .collect(Collectors.toList());

    List<AdminDashboardResponse.DailyCount> diaryTrend = diaryRepository.countDiariesByDate(from30)
        .stream().map(r -> new AdminDashboardResponse.DailyCount(r[0].toString(), ((Number) r[1]).longValue()))
        .collect(Collectors.toList());

    List<AdminDashboardResponse.DailyCount> aiTrend = aiCallLogRepository.countByDate(from14.atStartOfDay())
        .stream().map(r -> new AdminDashboardResponse.DailyCount(r[0].toString(), ((Number) r[1]).longValue()))
        .collect(Collectors.toList());

    List<AdminDashboardResponse.TypeCount> typeDist = memberRepository.countByServiceType()
        .stream().map(r -> new AdminDashboardResponse.TypeCount(r[0].toString(), ((Number) r[1]).longValue()))
        .collect(Collectors.toList());

    return new AdminDashboardResponse(totalUsers, totalDiaries, diariesToday, aiUsageToday, 0L,
        userJoin, diaryTrend, aiTrend, typeDist);
  }

  @Override
  public Page<AdminUserSummary> getUsers(Pageable pageable) {
    return memberRepository.findByDelYnOrderByRegisterDateDesc("N", pageable)
        .map(m -> new AdminUserSummary(m.getId(), m.getNickNm(), m.getLoginId(), m.getServiceType(), m.getRegisterDate()));
  }

  @Override
  public Page<AdminUserSummary> searchUsers(String keyword, Pageable pageable) {
    return memberRepository.searchByKeyword(keyword, pageable)
        .map(m -> new AdminUserSummary(m.getId(), m.getNickNm(), m.getLoginId(), m.getServiceType(), m.getRegisterDate()));
  }

  @Override
  public Page<ReportAdminResponse> getReports(String status, int page, int size) {
    return reportRepository.findByStatusOrderByRegisterDateDesc(status, PageRequest.of(page, size))
        .map(ReportAdminResponse::from);
  }

  @Override
  @Transactional
  public void resolveReport(Long reportId) {
    reportRepository.findById(reportId)
        .orElseThrow(() -> new CustomException(ErrorCode.REPORT_NOT_FOUND))
        .updateStatus("RESOLVED");
  }
}
