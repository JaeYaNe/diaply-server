package com.reday.group.service;

import com.reday.group.dto.GroupMemberResponse;
import com.reday.group.dto.GroupRequest;
import com.reday.group.dto.GroupResponse;

import java.util.List;

public interface GroupService {

  GroupResponse createGroup(String userId, GroupRequest request);
  GroupResponse joinGroup(String userId, String joinCode);
  String regenerateJoinCode(String userId, String groupId);
  List<GroupResponse> getMyGroups(String userId);
  GroupResponse getGroup(String userId, String groupId);
  List<GroupMemberResponse> getGroupMembers(String userId, String groupId);
}
