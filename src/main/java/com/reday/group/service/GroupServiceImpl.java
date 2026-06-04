package com.reday.group.service;

import com.reday.common.exception.CustomException;
import com.reday.common.exception.ErrorCode;
import com.reday.common.util.IdGenerator;
import com.reday.diary.entity.Diary;
import com.reday.diary.repository.DiaryRepository;
import com.reday.group.dto.GroupRequest;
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
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupServiceImpl implements GroupService {

  private final GroupRepository groupRepository;
  private final GroupMemberRepository groupMemberRepository;
  private final DiaryRepository diaryRepository;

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

  private GroupResponse buildGroupResponse(Group group) {
    long memberCount = groupMemberRepository.countByIdGroupIdAndDelYn(group.getId(), "N");
    long todayCount = diaryRepository.countTodayWritersByGroupId(group.getId(), LocalDate.now());
    List<Diary> latest = diaryRepository.findByGroupIdAndDelYnOrderByRegisterDateDesc(
        group.getId(), "N", PageRequest.of(0, 1));
    String latestTitle = latest.isEmpty() ? null : latest.get(0).getTitle();
    String latestContent = latest.isEmpty() ? null : latest.get(0).getContent();
    return GroupResponse.from(group, memberCount, todayCount, latestTitle, latestContent);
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
