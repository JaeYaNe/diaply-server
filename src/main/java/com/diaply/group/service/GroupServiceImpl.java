package com.diaply.group.service;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.common.util.IdGenerator;
import com.diaply.diary.entity.Diary;
import com.diaply.diary.repository.DiaryRepository;
import com.diaply.file.client.SupabaseStorageClient;
import com.diaply.file.entity.FileGroup;
import com.diaply.file.entity.FileInfo;
import com.diaply.file.repository.FileGroupRepository;
import com.diaply.file.repository.FileInfoRepository;
import com.diaply.group.dto.GroupMemberResponse;
import com.diaply.group.dto.GroupPreviewResponse;
import com.diaply.group.dto.GroupRequest;
import com.diaply.group.dto.GroupResponse;
import com.diaply.group.entity.Group;
import com.diaply.group.entity.GroupMember;
import com.diaply.group.entity.GroupMemberId;
import com.diaply.group.repository.GroupMemberRepository;
import com.diaply.group.repository.GroupRepository;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupServiceImpl implements GroupService {

  // 연속일수 집계 조회 범위. 이보다 긴 연속은 자르되 쿼리는 유한하게 둔다.
  private static final int STREAK_LOOKBACK_DAYS = 400;


  private static final Map<String, String> ALLOWED_TYPES = Map.of(
      "image/jpeg", "jpg",
      "image/png",  "png",
      "image/webp", "webp"
  );
  private static final int OWNER_LEVEL = 3, ADMIN_LEVEL = 2, MEMBER_LEVEL = 1;
  private static final SecureRandom JOIN_CODE_RANDOM = new SecureRandom();

  private final GroupRepository groupRepository;
  private final GroupMemberRepository groupMemberRepository;
  private final DiaryRepository diaryRepository;
  private final MemberRepository memberRepository;
  private final FileInfoRepository fileInfoRepository;
  private final FileGroupRepository fileGroupRepository;
  private final SupabaseStorageClient storageClient;

  @Override
  public GroupPreviewResponse previewByCode(String joinCode) {
    Group group = groupRepository.findByJoinCodeAndDelYn(joinCode, "N")
        .orElseThrow(() -> new CustomException(ErrorCode.INVALID_INVITE_CODE));
    long memberCount = groupMemberRepository.countByIdGroupIdAndDelYn(group.getId(), "N");
    return new GroupPreviewResponse(group.getId(), group.getGroupNm(), (int) memberCount);
  }

  @Override
  @Transactional
  public GroupResponse createGroup(String userId, GroupRequest request) {
    Group group = Group.builder()
        .id(IdGenerator.generate())
        .groupNm(request.getGroupNm())
        .groupIcon(request.getGroupIcon() != null ? request.getGroupIcon() : "🏠")
        .joinCode(generateUniqueJoinCode())
        .createdBy(userId)
        .build();
    Group saved = groupRepository.saveAndFlush(group);

    groupMemberRepository.save(GroupMember.builder()
        .id(new GroupMemberId(saved.getId(), userId))
        .role("OWNER")
        .build());

    return GroupResponse.from(saved);
  }

  @Override
  @Transactional
  public GroupResponse joinGroup(String userId, String joinCode) {
    Group group = groupRepository.findByJoinCodeAndDelYn(joinCode, "N")
        .orElseThrow(() -> new CustomException(ErrorCode.INVALID_INVITE_CODE));

    if (groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn(group.getId(), userId, "N")) {
      throw new CustomException(ErrorCode.ALREADY_GROUP_MEMBER);
    }

    groupMemberRepository.save(GroupMember.builder()
        .id(new GroupMemberId(group.getId(), userId))
        .role("MEMBER")
        .build());

    return GroupResponse.from(group);
  }

  @Override
  @Transactional
  public String regenerateJoinCode(String userId, String groupId) {
    requireRole(userId, groupId, ADMIN_LEVEL);
    Group group = findGroup(groupId);
    String newCode = generateUniqueJoinCode();
    group.regenerateJoinCode(newCode);
    return newCode;
  }

  @Override
  public List<GroupResponse> getMyGroups(String userId) {
    List<GroupMember> memberships = groupMemberRepository.findByIdUserIdAndDelYn(userId, "N");
    if (memberships.isEmpty()) return List.of();

    List<String> groupIds = memberships.stream().map(GroupMember::getGroupId).collect(Collectors.toList());
    Map<String, String> myRoleMap = memberships.stream()
        .collect(Collectors.toMap(GroupMember::getGroupId, GroupMember::getRole));

    // 배치 1: 그룹 정보
    Map<String, Group> groupMap = groupRepository.findAllById(groupIds).stream()
        .collect(Collectors.toMap(Group::getId, g -> g));

    // 배치 2: 전체 그룹의 멤버
    Map<String, List<GroupMember>> membersByGroup = groupMemberRepository
        .findByIdGroupIdInAndDelYn(groupIds, "N").stream()
        .collect(Collectors.groupingBy(GroupMember::getGroupId));

    // 배치 3: 오늘 작성된 일기 (어느 그룹에)
    Map<String, Set<String>> todayWritersByGroup = diaryRepository
        .findByGroupIdInAndRegisterDateAndDelYn(groupIds, LocalDate.now(), "N").stream()
        .collect(Collectors.groupingBy(Diary::getGroupId,
            Collectors.mapping(Diary::getUserId, Collectors.toSet())));

    // 배치 4: 그룹별 최신 일기 1건
    Map<String, Diary> latestByGroup = groupIds.isEmpty() ? Map.of() :
        diaryRepository.findLatestPerGroup(groupIds).stream()
            .collect(Collectors.toMap(Diary::getGroupId, d -> d, (a, b) -> a));

    // 배치 5: 미작성자 닉네임
    Set<String> allNonWriterIds = groupIds.stream()
        .flatMap(gId -> {
          List<GroupMember> members = membersByGroup.getOrDefault(gId, List.of());
          Set<String> writers = todayWritersByGroup.getOrDefault(gId, Set.of());
          return members.stream().map(GroupMember::getUserId).filter(id -> !writers.contains(id));
        }).collect(Collectors.toSet());
    Map<String, String> nickMap = allNonWriterIds.isEmpty() ? Map.of() :
        memberRepository.findAllById(allNonWriterIds).stream()
            .collect(Collectors.toMap(Member::getId, Member::getNickNm));

    // 배치 7: 연속 기록일수 (그룹별 작성일 집계)
    LocalDate streakFrom = LocalDate.now().minusDays(STREAK_LOOKBACK_DAYS);
    Map<String, List<LocalDate>> writeDatesByGroup = groupIds.isEmpty() ? Map.of() :
        diaryRepository.findWriteDatesPerGroupSince(groupIds, streakFrom).stream()
            .collect(Collectors.groupingBy(DiaryRepository.GroupWriteDate::getGroupId,
                Collectors.mapping(DiaryRepository.GroupWriteDate::getRegisterDate,
                    Collectors.toList())));

    // 배치 6: 그룹 이미지
    Set<String> groupFileIds = groupMap.values().stream()
        .map(Group::getFileId).filter(Objects::nonNull).collect(Collectors.toSet());
    Map<String, String> groupImageMap = groupFileIds.isEmpty() ? Map.of() :
        fileInfoRepository.findAllById(groupFileIds).stream()
            .collect(Collectors.toMap(FileInfo::getId, FileInfo::getFileNm));

    return memberships.stream()
        .map(gm -> {
          Group group = groupMap.get(gm.getGroupId());
          if (group == null) return null;
          String gId = group.getId();

          List<GroupMember> members = membersByGroup.getOrDefault(gId, List.of());
          Set<String> todayWriters = todayWritersByGroup.getOrDefault(gId, Set.of());

          List<String> nonWriterNames = members.stream()
              .map(GroupMember::getUserId)
              .filter(id -> !todayWriters.contains(id))
              .map(nickMap::get)
              .filter(Objects::nonNull)
              .collect(Collectors.toList());

          Diary latest = latestByGroup.get(gId);
          String groupImageUrl = group.getFileId() != null ? groupImageMap.get(group.getFileId()) : null;

          int streakDays = GroupStreakCalculator.calculate(
              writeDatesByGroup.getOrDefault(gId, List.of()), LocalDate.now());

          return GroupResponse.from(group, (long) members.size(), (long) todayWriters.size(),
              latest != null ? latest.getTitle() : null,
              latest != null ? latest.getContent() : null,
              nonWriterNames, groupImageUrl, myRoleMap.get(gId), streakDays);
        })
        .filter(Objects::nonNull)
        .collect(Collectors.toList());
  }

  @Override
  public GroupResponse getGroup(String userId, String groupId) {
    if (!groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn(groupId, userId, "N")) {
      throw new CustomException(ErrorCode.GROUP_ACCESS_DENIED);
    }
    return buildGroupResponse(findGroup(groupId), userId);
  }

  @Override
  public List<GroupMemberResponse> getGroupMembers(String userId, String groupId) {
    if (!groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn(groupId, userId, "N")) {
      throw new CustomException(ErrorCode.GROUP_ACCESS_DENIED);
    }

    Set<String> todayWriterIds = diaryRepository
        .findByGroupIdAndRegisterDateAndDelYn(groupId, LocalDate.now(), "N")
        .stream().map(Diary::getUserId).collect(Collectors.toSet());

    List<GroupMember> groupMembers = groupMemberRepository.findByIdGroupIdAndDelYn(groupId, "N");
    Set<String> memberIds = groupMembers.stream().map(GroupMember::getUserId).collect(Collectors.toSet());

    // 멤버 배치 로딩
    Map<String, Member> memberMap = memberRepository.findAllById(memberIds).stream()
        .collect(Collectors.toMap(Member::getId, m -> m));

    // 프로필 이미지 배치 로딩
    Set<String> fileIds = memberMap.values().stream()
        .map(Member::getFileId).filter(Objects::nonNull).collect(Collectors.toSet());
    Map<String, String> imageUrlMap = fileInfoRepository.findAllById(fileIds).stream()
        .collect(Collectors.toMap(FileInfo::getId, FileInfo::getFileNm));

    return groupMembers.stream()
        .map(gm -> {
          Member member = memberMap.get(gm.getUserId());
          if (member == null) return null;
          String imageUrl = member.getFileId() != null ? imageUrlMap.get(member.getFileId()) : null;
          return GroupMemberResponse.of(member, imageUrl, todayWriterIds.contains(member.getId()), gm.getRole());
        })
        .filter(Objects::nonNull)
        .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public GroupResponse updateGroupIcon(String userId, String groupId, String icon) {
    requireRole(userId, groupId, ADMIN_LEVEL);
    Group group = findGroup(groupId);
    group.updateIcon(icon);
    return buildGroupResponse(group, userId);
  }

  @Override
  @Transactional
  public GroupResponse updateGroupImage(String userId, String groupId, MultipartFile image) {
    requireRole(userId, groupId, ADMIN_LEVEL);
    String contentType = image.getContentType();
    if (contentType == null || !ALLOWED_TYPES.containsKey(contentType))
      throw new CustomException(ErrorCode.FILE_INVALID_TYPE);
    if (image.getSize() > 5 * 1024 * 1024L)
      throw new CustomException(ErrorCode.FILE_TOO_LARGE);

    Group group = findGroup(groupId);
    String fileId = IdGenerator.generate();
    String fileGrpId = IdGenerator.generate();
    String ext = ALLOWED_TYPES.get(contentType);
    String objectPath = "group-images/" + groupId + "/" + fileId + "." + ext;

    byte[] data;
    try { data = image.getBytes(); }
    catch (IOException e) { throw new CustomException(ErrorCode.FILE_UPLOAD_FAILED); }

    String imageUrl = storageClient.upload(objectPath, data, contentType);

    fileGroupRepository.save(FileGroup.builder().id(fileGrpId).build());
    fileInfoRepository.save(FileInfo.builder()
        .id(fileId).fileGrpId(fileGrpId).fileNm(imageUrl)
        .type(contentType).size(BigDecimal.valueOf(image.getSize())).build());

    group.updateImageFile(fileId);
    return buildGroupResponse(group, userId);
  }

  @Override
  @Transactional
  public GroupResponse updateGroupName(String userId, String groupId, String name) {
    requireRole(userId, groupId, ADMIN_LEVEL);
    Group group = findGroup(groupId);
    group.updateName(name);
    return buildGroupResponse(group, userId);
  }

  @Override
  @Transactional
  public void kickMember(String userId, String groupId, String targetUserId) {
    requireRole(userId, groupId, ADMIN_LEVEL);
    GroupMember target = groupMemberRepository
        .findByIdGroupIdAndIdUserIdAndDelYn(groupId, targetUserId, "N")
        .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_IN_GROUP));
    if ("OWNER".equals(target.getRole()))
      throw new CustomException(ErrorCode.CANNOT_KICK_OWNER);
    target.delete();
  }

  @Override
  @Transactional
  public void updateMemberRole(String userId, String groupId, String targetUserId, String role) {
    requireRole(userId, groupId, OWNER_LEVEL);
    if (!List.of("ADMIN", "MEMBER").contains(role))
      throw new CustomException(ErrorCode.GROUP_PERMISSION_DENIED);
    GroupMember target = groupMemberRepository
        .findByIdGroupIdAndIdUserIdAndDelYn(groupId, targetUserId, "N")
        .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_IN_GROUP));
    target.updateRole(role);
  }

  @Override
  @Transactional
  public void leaveGroup(String userId, String groupId) {
    GroupMember gm = findMembership(userId, groupId);
    if ("OWNER".equals(gm.getRole()))
      throw new CustomException(ErrorCode.OWNER_CANNOT_LEAVE);
    gm.delete();
  }

  @Override
  @Transactional
  public void deleteGroup(String userId, String groupId) {
    requireRole(userId, groupId, OWNER_LEVEL);
    Group group = findGroup(groupId);
    group.delete();
    groupMemberRepository.findByIdGroupIdAndDelYn(groupId, "N")
        .forEach(m -> m.delete());
  }

  // ── Private helpers ───────────────────────────────────────────

  private int roleLevel(String role) {
    return switch (role) {
      case "OWNER" -> OWNER_LEVEL;
      case "ADMIN" -> ADMIN_LEVEL;
      default      -> MEMBER_LEVEL;
    };
  }

  private GroupMember findMembership(String userId, String groupId) {
    return groupMemberRepository
        .findByIdGroupIdAndIdUserIdAndDelYn(groupId, userId, "N")
        .orElseThrow(() -> new CustomException(ErrorCode.GROUP_ACCESS_DENIED));
  }

  private void requireRole(String userId, String groupId, int minLevel) {
    GroupMember gm = findMembership(userId, groupId);
    if (roleLevel(gm.getRole()) < minLevel) {
      throw new CustomException(ErrorCode.GROUP_PERMISSION_DENIED);
    }
  }

  private GroupResponse buildGroupResponse(Group group, String requestingUserId) {
    List<GroupMember> members = groupMemberRepository.findByIdGroupIdAndDelYn(group.getId(), "N");
    long memberCount = members.size();

    Set<String> todayWriterIds = diaryRepository
        .findByGroupIdAndRegisterDateAndDelYn(group.getId(), LocalDate.now(), "N")
        .stream().map(Diary::getUserId).collect(Collectors.toSet());

    long todayDiaryCount = todayWriterIds.size();

    List<Diary> latest = diaryRepository.findByGroupIdAndDelYnOrderByRegisterDateDesc(
        group.getId(), "N", PageRequest.of(0, 1));
    String latestTitle   = latest.isEmpty() ? null : latest.get(0).getTitle();
    String latestContent = latest.isEmpty() ? null : latest.get(0).getContent();

    List<String> nonWriterIds = members.stream()
        .filter(gm -> !todayWriterIds.contains(gm.getUserId()))
        .map(GroupMember::getUserId)
        .collect(Collectors.toList());
    Map<String, String> nickMap = memberRepository.findAllById(nonWriterIds).stream()
        .collect(Collectors.toMap(Member::getId, Member::getNickNm));
    List<String> nonWriterNames = nonWriterIds.stream()
        .map(nickMap::get)
        .filter(Objects::nonNull)
        .collect(Collectors.toList());

    String groupImageUrl = group.getFileId() != null
        ? fileInfoRepository.findById(group.getFileId()).map(fi -> fi.getFileNm()).orElse(null)
        : null;

    String myRole = requestingUserId != null
        ? groupMemberRepository.findByIdGroupIdAndIdUserIdAndDelYn(group.getId(), requestingUserId, "N")
            .map(GroupMember::getRole).orElse(null)
        : null;

    LocalDate today = LocalDate.now();
    int streakDays = GroupStreakCalculator.calculate(
        diaryRepository.findWriteDatesPerGroupSince(
                List.of(group.getId()), today.minusDays(STREAK_LOOKBACK_DAYS))
            .stream().map(DiaryRepository.GroupWriteDate::getRegisterDate).toList(),
        today);

    return GroupResponse.from(group, memberCount, todayDiaryCount,
        latestTitle, latestContent, nonWriterNames, groupImageUrl, myRole, streakDays);
  }

  private String resolveProfileImageUrl(Member member) {
    if (member.getFileId() == null) return null;
    return fileInfoRepository.findById(member.getFileId())
        .map(fi -> fi.getFileNm())
        .orElse(null);
  }

  private Group findGroup(String groupId) {
    return groupRepository.findById(groupId)
        .orElseThrow(() -> new CustomException(ErrorCode.GROUP_NOT_FOUND));
  }

  private String generateUniqueJoinCode() {
    String code;
    do {
      code = String.format("%06d", JOIN_CODE_RANDOM.nextInt(1_000_000));
    } while (groupRepository.existsByJoinCode(code));
    return code;
  }
}
