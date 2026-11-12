package com.diaply.diary.service;

import com.diaply.ad.service.AdConfigService;
import com.diaply.ai.service.AiCallLogService;
import com.diaply.common.dto.PageResponse;
import com.diaply.credit.service.CreditService;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.common.util.IdGenerator;
import com.diaply.diary.dto.AiUsageResponse;
import com.diaply.diary.dto.DiaryRequest;
import com.diaply.diary.dto.DiaryResponse;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.entity.DiaryTag;
import com.diaply.diary.entity.DiaryTagId;
import com.diaply.diary.entity.Tag;
import com.diaply.diary.mapper.DiaryMapper;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.diary.repository.DiaryTagRepository;
import com.diaply.diary.repository.TagRepository;
import com.diaply.comment.repository.CommentRepository;
import com.diaply.comment.repository.CommentRepository.DiaryCommentCount;
import com.diaply.diary.repository.DiaryTagRepository.DiaryTagRecord;
import com.diaply.file.entity.FileInfo;
import com.diaply.file.repository.FileInfoRepository;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import com.diaply.member.service.ProfileImageResolver;
import com.diaply.notification.service.NotificationService;
import com.diaply.template.service.TemplateResultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;



@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiaryServiceImpl implements DiaryService {

  private final DiaryRepository diaryRepository;
  private final DiaryMapper diaryMapper;
  private final GroupMemberRepository groupMemberRepository;
  private final TagRepository tagRepository;
  private final DiaryTagRepository diaryTagRepository;
  private final FileInfoRepository fileInfoRepository;
  private final MemberRepository memberRepository;
  private final CommentRepository commentRepository;
  private final NotificationService notificationService;
  private final TemplateResultService templateResultService;
  private final AdConfigService adConfigService;
  private final CreditService creditService;
  private final DiaryAiAsyncService diaryAiAsyncService;
  private final AiCallLogService aiCallLogService;

  @Override
  @Transactional
  public DiaryResponse createDiary(String userId, DiaryRequest request) {
    if (request.getGroupId() != null) {
      requireGroupMember(userId, request.getGroupId());
      if (diaryRepository.existsByUserIdAndGroupIdAndRegisterDateAndDelYn(
          userId, request.getGroupId(), LocalDate.now(), "N")) {
        throw new CustomException(ErrorCode.GROUP_DIARY_ALREADY_EXISTS);
      }
    }
    Diary diary = Diary.builder()
        .id(IdGenerator.generate())
        .userId(userId)
        .groupId(request.getGroupId())
        .title(request.getTitle())
        .content(request.getContent())
        .emoji(request.getEmoji())
        .fileGrpId(request.getFileGrpId())
        .build();
    Diary saved = diaryRepository.saveAndFlush(diary);
    List<String> tags = syncTags(saved.getId(), request.getTags());

    if (saved.getGroupId() != null) {
      try {
        notificationService.notifyDiary(userId, saved.getGroupId(), saved.getId());
      } catch (Exception e) {
        log.warn("일기 작성 알림 실패 (일기는 저장됨): {}", e.getMessage());
      }
    }

    try {
      creditService.earnOnWrite(userId, saved.getId());
    } catch (Exception e) {
      log.warn("크레딧 적립 실패 - userId={}", userId, e);
    }

    return DiaryResponse.from(saved, tags, loadImageUrls(saved.getFileGrpId()));
  }

  @Override
  public DiaryResponse getDiary(String userId, String diaryId) {
    Diary diary = findDiaryWithAccess(userId, diaryId);
    return toResponse(diary);
  }

  @Override
  public String getReadableContent(String userId, String diaryId) {
    return findDiaryWithAccess(userId, diaryId).getContent();
  }

  @Override
  public Diary getReadableDiary(String userId, String diaryId) {
    return findDiaryWithAccess(userId, diaryId);
  }

  @Override
  public List<DiaryResponse> getMyDiaries(String userId) {
    return diaryRepository.findByUserIdAndDelYnOrderByRegisterDateDesc(userId, "N").stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  @Override
  public PageResponse<DiaryResponse> getGroupFeed(String userId, String groupId, int page, int size) {
    requireGroupMember(userId, groupId);
    int offset = page * size;
    List<Diary> diaries = diaryMapper.findGroupFeed(groupId, size, offset);
    if (diaries.isEmpty()) return PageResponse.of(Collections.emptyList(), page, size);

    List<String> diaryIds = diaries.stream().map(Diary::getId).collect(Collectors.toList());

    // 멤버 배치 로딩
    Set<String> userIds = diaries.stream().map(Diary::getUserId).collect(Collectors.toSet());
    Map<String, Member> memberMap = memberRepository.findAllById(userIds).stream()
        .collect(Collectors.toMap(Member::getId, m -> m));

    // 프로필 이미지 배치 로딩
    Set<String> fileIds = memberMap.values().stream()
        .map(Member::getFileId).filter(Objects::nonNull).collect(Collectors.toSet());
    Map<String, String> profileImageMap = fileInfoRepository.findAllById(fileIds).stream()
        .collect(Collectors.toMap(FileInfo::getId, FileInfo::getFileNm));

    // 댓글 수 배치 로딩
    Map<String, Long> commentCountMap = commentRepository.countGroupedByDiaryIds(diaryIds).stream()
        .collect(Collectors.toMap(DiaryCommentCount::getDiaryId, DiaryCommentCount::getCnt));

    // 태그 배치 로딩
    Map<String, List<String>> tagMap = diaryTagRepository.findTagsByDiaryIds(diaryIds).stream()
        .collect(Collectors.groupingBy(
            DiaryTagRecord::getDiaryId,
            Collectors.mapping(DiaryTagRecord::getTagNm, Collectors.toList())));

    // 첨부 이미지 배치 로딩
    List<String> fileGrpIds = diaries.stream().map(Diary::getFileGrpId)
        .filter(Objects::nonNull).distinct().collect(Collectors.toList());
    Map<String, List<String>> imageUrlMap = fileGrpIds.isEmpty() ? Collections.emptyMap() :
        fileInfoRepository.findAllByFileGrpIdIn(fileGrpIds).stream()
            .collect(Collectors.groupingBy(
                FileInfo::getFileGrpId,
                Collectors.mapping(FileInfo::getFileNm, Collectors.toList())));

    List<DiaryResponse> responses = diaries.stream().map(diary -> {
      Member member = memberMap.get(diary.getUserId());
      String nickNm          = member != null ? member.getNickNm() : null;
      String profileIcon     = member != null ? member.getProfileIcon() : null;
      String profileImageUrl = ProfileImageResolver.resolve(member, profileImageMap);
      long commentCount = commentCountMap.getOrDefault(diary.getId(), 0L);
      List<String> tags = tagMap.getOrDefault(diary.getId(), Collections.emptyList());
      List<String> imageUrls = diary.getFileGrpId() != null
          ? imageUrlMap.getOrDefault(diary.getFileGrpId(), Collections.emptyList())
          : Collections.emptyList();
      return DiaryResponse.from(diary, tags, imageUrls, nickNm, profileIcon, profileImageUrl, commentCount);
    }).collect(Collectors.toList());
    return PageResponse.of(responses, page, size);
  }

  @Override
  public List<DiaryResponse> getCalendar(String userId, int year, int month) {
    LocalDate from = LocalDate.of(year, month, 1);
    LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
    return diaryRepository
        .findByUserIdAndRegisterDateBetweenAndDelYnOrderByRegisterDateDesc(userId, from, to, "N")
        .stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  @Override
  public List<DiaryResponse> getGroupCalendar(String userId, String groupId, int year, int month) {
    requireGroupMember(userId, groupId);
    LocalDate from = LocalDate.of(year, month, 1);
    LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
    return diaryRepository
        .findByGroupIdAndRegisterDateBetweenAndDelYnOrderByRegisterDateAsc(groupId, from, to, "N")
        .stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  @Override
  public boolean hasTodayGroupDiary(String userId, String groupId) {
    return diaryRepository.existsByUserIdAndGroupIdAndRegisterDateAndDelYn(
        userId, groupId, LocalDate.now(), "N");
  }

  @Override
  @Transactional
  public DiaryResponse updateDiary(String userId, String diaryId, DiaryRequest request) {
    Diary diary = findOwnDiary(userId, diaryId);
    String newGroupId = request.getGroupId();
    if (!Objects.equals(newGroupId, diary.getGroupId())) {
      if (newGroupId != null) requireGroupMember(userId, newGroupId);
      // 그룹별 1일 1피드 정책: 일기 작성일 기준으로 대상 그룹에 이미 일기가 있으면 이동 불가
      if (newGroupId != null && diaryRepository.existsByUserIdAndGroupIdAndRegisterDateAndDelYn(
          userId, newGroupId, diary.getRegisterDate(), "N")) {
        throw new CustomException(ErrorCode.GROUP_DIARY_ALREADY_EXISTS);
      }
      diary.updateGroupId(newGroupId);
    }
    diary.update(request.getTitle(), request.getContent(), request.getEmoji(), request.getFileGrpId());
    syncTags(diaryId, request.getTags());
    templateResultService.evictByDiaryId(diaryId);
    return toResponse(diary);
  }

  @Override
  @Transactional
  public void deleteDiary(String userId, String diaryId) {
    findOwnDiary(userId, diaryId).delete();
  }

  private int getAiDailyLimit() {
    try {
      String val = adConfigService.getVal("AI_DAILY_LIMIT");
      if (val != null) return Integer.parseInt(val);
    } catch (NumberFormatException e) {
      log.warn("AI_DAILY_LIMIT 파싱 실패, 기본값 10 사용");
    }
    return 10;
  }

  @Override
  @Transactional
  public DiaryResponse generateAiResult(String userId, String diaryId, String personaId) {
    Diary diary = findDiaryWithAccess(userId, diaryId);
    if (ChronoUnit.DAYS.between(diary.getRegisterDate(), LocalDate.now()) > 7) {
      throw new CustomException(ErrorCode.AI_DIARY_EXPIRED);
    }

    // 자리를 먼저 잡고 세어야 동시 요청이 서로의 선점을 본다. 세고 나서 잡으면 그 사이가 그대로 구멍이다.
    String callId = aiCallLogService.reserve(userId, diaryId, AiCallLogService.CALL_TYPE_REVIEW, null);
    if (aiCallLogService.countTodayUsage(userId, AiCallLogService.CALL_TYPE_REVIEW) > getAiDailyLimit()) {
      aiCallLogService.cancel(callId);
      throw new CustomException(ErrorCode.AI_DAILY_LIMIT_EXCEEDED);
    }

    diary.updateAiStatus("PENDING");
    diaryRepository.save(diary);
    diaryAiAsyncService.generateAsync(diaryId, userId, personaId, diary.getContent(), callId);
    return toResponse(diary);
  }

  @Override
  public AiUsageResponse getAiUsage(String userId) {
    int limit = getAiDailyLimit();
    long used = aiCallLogService.countTodayUsage(userId, AiCallLogService.CALL_TYPE_REVIEW);
    return new AiUsageResponse(used, limit, Math.max(0, limit - used));
  }

  private DiaryResponse toResponse(Diary diary) {
    Member member = memberRepository.findById(diary.getUserId()).orElse(null);
    String nickNm          = member != null ? member.getNickNm() : null;
    String profileIcon     = member != null ? member.getProfileIcon() : null;
    String profileImageUrl = loadProfileImageUrl(member);
    long commentCount = commentRepository.countByDiaryIdAndDelYn(diary.getId(), "N");
    return DiaryResponse.from(
        diary, loadTagNames(diary.getId()), loadImageUrls(diary.getFileGrpId()),
        nickNm, profileIcon, profileImageUrl, commentCount);
  }

  private String loadProfileImageUrl(Member member) {
    if (member == null || member.getFileId() == null) {
      return ProfileImageResolver.resolve(member, Collections.emptyMap());
    }
    Map<String, String> uploaded = fileInfoRepository.findById(member.getFileId())
        .map(f -> Map.of(member.getFileId(), f.getFileNm()))
        .orElse(Collections.emptyMap());
    return ProfileImageResolver.resolve(member, uploaded);
  }

  /**
   * 수정·삭제용 조회. 열람과 달리 작성자 본인만 허용한다.
   *
   * <p>findDiaryWithAccess 는 그룹 멤버에게도 통과를 주므로 변경 작업에 쓰면 안 된다.
   */
  private Diary findOwnDiary(String userId, String diaryId) {
    Diary diary = diaryRepository.findById(diaryId)
        .orElseThrow(() -> new CustomException(ErrorCode.DIARY_NOT_FOUND));
    if ("Y".equals(diary.getDelYn())) throw new CustomException(ErrorCode.DIARY_NOT_FOUND);
    if (!diary.getUserId().equals(userId)) {
      throw new CustomException(ErrorCode.DIARY_ACCESS_DENIED);
    }
    return diary;
  }

  // 강퇴된 멤버나 groupId 만 아는 사람이 그 그룹에 글을 올리지 못하게 한다.
  private void requireGroupMember(String userId, String groupId) {
    if (!groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn(groupId, userId, "N")) {
      throw new CustomException(ErrorCode.GROUP_ACCESS_DENIED);
    }
  }

  private Diary findDiaryWithAccess(String userId, String diaryId) {
    Diary diary = diaryRepository.findById(diaryId)
        .orElseThrow(() -> new CustomException(ErrorCode.DIARY_NOT_FOUND));
    if ("Y".equals(diary.getDelYn())) throw new CustomException(ErrorCode.DIARY_NOT_FOUND);
    if (!diary.getUserId().equals(userId)) {
      if (diary.getGroupId() == null ||
          !groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn(diary.getGroupId(), userId, "N")) {
        throw new CustomException(ErrorCode.DIARY_ACCESS_DENIED);
      }
    }
    return diary;
  }

  private List<String> loadTagNames(String diaryId) {
    return diaryTagRepository.findTagNamesByDiaryId(diaryId);
  }

  private List<String> loadImageUrls(String fileGrpId) {
    if (fileGrpId == null) return Collections.emptyList();
    return fileInfoRepository.findAllByFileGrpIdOrderByRegisterDate(fileGrpId)
        .stream().map(f -> f.getFileNm()).collect(Collectors.toList());
  }

  private List<String> syncTags(String diaryId, List<String> tagNames) {
    diaryTagRepository.deleteByIdDiaryId(diaryId);
    if (tagNames == null || tagNames.isEmpty()) return Collections.emptyList();

    List<String> saved = new ArrayList<>();
    for (String raw : tagNames) {
      String name = raw.trim().replaceFirst("^#", "").toLowerCase();
      if (name.isEmpty()) continue;

      Tag tag = tagRepository.findByTagNm(name)
          .orElseGet(() -> tagRepository.save(
              Tag.builder().id(IdGenerator.generate()).tagNm(name).build()));

      diaryTagRepository.save(
          DiaryTag.builder().id(new DiaryTagId(diaryId, tag.getId())).build());
      saved.add(name);
    }
    return saved;
  }
}
