package com.reday.group.service;

import com.reday.common.exception.CustomException;
import com.reday.common.exception.ErrorCode;
import com.reday.common.util.IdGenerator;
import com.reday.diary.entity.Diary;
import com.reday.diary.repository.DiaryRepository;
import com.reday.file.client.SupabaseStorageClient;
import com.reday.file.entity.FileGroup;
import com.reday.file.entity.FileInfo;
import com.reday.file.repository.FileGroupRepository;
import com.reday.file.repository.FileInfoRepository;
import com.reday.group.dto.GroupMemberResponse;
import com.reday.group.dto.GroupRequest;
import com.reday.group.dto.GroupResponse;
import com.reday.group.entity.Group;
import com.reday.group.entity.GroupMember;
import com.reday.group.entity.GroupMemberId;
import com.reday.group.repository.GroupMemberRepository;
import com.reday.group.repository.GroupRepository;
import com.reday.member.entity.Member;
import com.reday.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupServiceImpl implements GroupService {

  private static final Map<String, String> ALLOWED_TYPES = Map.of(
      "image/jpeg", "jpg",
      "image/png",  "png",
      "image/webp", "webp"
  );
  private static final int OWNER_LEVEL = 3, ADMIN_LEVEL = 2, MEMBER_LEVEL = 1;

  private final GroupRepository groupRepository;
  private final GroupMemberRepository groupMemberRepository;
  private final DiaryRepository diaryRepository;
  private final MemberRepository memberRepository;
  private final FileInfoRepository fileInfoRepository;
  private final FileGroupRepository fileGroupRepository;
  private final SupabaseStorageClient storageClient;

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
    return groupMemberRepository.findByIdUserIdAndDelYn(userId, "N").stream()
        .map(gm -> groupRepository.findById(gm.getGroupId())
            .map(g -> buildGroupResponse(g, userId))
            .orElse(null))
        .filter(g -> g != null)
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

    return groupMemberRepository.findByIdGroupIdAndDelYn(groupId, "N").stream()
        .map(gm -> memberRepository.findById(gm.getUserId()).map(member -> {
          String imageUrl = resolveProfileImageUrl(member);
          return GroupMemberResponse.of(member, imageUrl,
              todayWriterIds.contains(member.getId()), gm.getRole());
        }).orElse(null))
        .filter(r -> r != null)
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

    List<String> nonWriterNames = members.stream()
        .filter(gm -> !todayWriterIds.contains(gm.getUserId()))
        .map(gm -> memberRepository.findById(gm.getUserId())
            .map(Member::getNickNm).orElse(null))
        .filter(n -> n != null)
        .collect(Collectors.toList());

    String groupImageUrl = group.getFileId() != null
        ? fileInfoRepository.findById(group.getFileId()).map(fi -> fi.getFileNm()).orElse(null)
        : null;

    String myRole = requestingUserId != null
        ? groupMemberRepository.findByIdGroupIdAndIdUserIdAndDelYn(group.getId(), requestingUserId, "N")
            .map(GroupMember::getRole).orElse(null)
        : null;

    return GroupResponse.from(group, memberCount, todayDiaryCount,
        latestTitle, latestContent, nonWriterNames, groupImageUrl, myRole);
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
      code = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    } while (groupRepository.existsByJoinCode(code));
    return code;
  }
}
