package com.reday.group.service;

import com.reday.common.exception.CustomException;
import com.reday.common.exception.ErrorCode;
import com.reday.common.util.IdGenerator;
import com.reday.diary.entity.Diary;
import com.reday.diary.repository.DiaryRepository;
import com.reday.file.repository.FileInfoRepository;
import com.reday.group.dto.GroupMemberResponse;
import com.reday.group.dto.GroupRequest;
import com.reday.member.entity.Member;
import com.reday.member.repository.MemberRepository;
import com.reday.group.dto.GroupResponse;
import com.reday.group.entity.Group;
import com.reday.group.entity.GroupMember;
import com.reday.group.repository.GroupMemberRepository;
import com.reday.group.repository.GroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupServiceImpl implements GroupService {

  private final GroupRepository groupRepository;
  private final GroupMemberRepository groupMemberRepository;
  private final DiaryRepository diaryRepository;
  private final MemberRepository memberRepository;
  private final FileInfoRepository fileInfoRepository;

  @Override
  @Transactional
  public GroupResponse createGroup(String userId, GroupRequest request) {
    Group group = Group.builder()
        .id(IdGenerator.generate())
        .groupNm(request.getGroupNm())
        .joinCode(generateUniqueJoinCode())
        .build();

    Group saved = groupRepository.saveAndFlush(group);

    groupMemberRepository.save(GroupMember.builder()
        .id(new com.reday.group.entity.GroupMemberId(saved.getId(), userId))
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
        .id(new com.reday.group.entity.GroupMemberId(group.getId(), userId))
        .build());

    return GroupResponse.from(group);
  }

  @Override
  @Transactional
  public String regenerateJoinCode(String userId, String groupId) {
    // 그룹멤버 여부만 확인 (별도 owner 개념 없음)
    if (!groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn(groupId, userId, "N")) {
      throw new CustomException(ErrorCode.GROUP_ACCESS_DENIED);
    }
    Group group = findGroup(groupId);
    String newCode = generateUniqueJoinCode();
    group.regenerateJoinCode(newCode);
    return newCode;
  }

  @Override
  public List<GroupResponse> getMyGroups(String userId) {
    return groupMemberRepository.findByIdUserIdAndDelYn(userId, "N").stream()
        .map(gm -> groupRepository.findById(gm.getGroupId())
            .map(this::buildGroupResponse)
            .orElse(null))
        .filter(g -> g != null)
        .collect(Collectors.toList());
  }

  @Override
  public GroupResponse getGroup(String userId, String groupId) {
    if (!groupMemberRepository.existsByIdGroupIdAndIdUserIdAndDelYn(groupId, userId, "N")) {
      throw new CustomException(ErrorCode.GROUP_ACCESS_DENIED);
    }
    return buildGroupResponse(findGroup(groupId));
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
          return GroupMemberResponse.of(member, imageUrl, todayWriterIds.contains(member.getId()));
        }).orElse(null))
        .filter(r -> r != null)
        .collect(Collectors.toList());
  }

  private String resolveProfileImageUrl(Member member) {
    if (member.getFileId() == null) return null;
    return fileInfoRepository.findById(member.getFileId())
        .map(f -> f.getFileNm())
        .orElse(null);
  }

  private GroupResponse buildGroupResponse(Group group) {
    List<GroupMember> members = groupMemberRepository.findByIdGroupIdAndDelYn(group.getId(), "N");
    long memberCount = members.size();

    Set<String> todayWriterIds = diaryRepository
        .findByGroupIdAndRegisterDateAndDelYn(group.getId(), LocalDate.now(), "N")
        .stream().map(Diary::getUserId).collect(Collectors.toSet());

    long todayCount = todayWriterIds.size();

    List<String> nonWriterNames = members.stream()
        .filter(gm -> !todayWriterIds.contains(gm.getUserId()))
        .map(gm -> memberRepository.findById(gm.getUserId())
            .map(m -> m.getNickNm()).orElse(null))
        .filter(name -> name != null)
        .collect(Collectors.toList());

    List<Diary> latest = diaryRepository.findByGroupIdAndDelYnOrderByRegisterDateDesc(
        group.getId(), "N", PageRequest.of(0, 1));
    String latestTitle = latest.isEmpty() ? null : latest.get(0).getTitle();
    String latestContent = latest.isEmpty() ? null : latest.get(0).getContent();

    return GroupResponse.from(group, memberCount, todayCount, latestTitle, latestContent, nonWriterNames);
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
