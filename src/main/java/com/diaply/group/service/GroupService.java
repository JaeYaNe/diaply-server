package com.diaply.group.service;

import com.diaply.group.dto.GroupMemberResponse;
import com.diaply.group.dto.GroupPreviewResponse;
import com.diaply.group.dto.GroupResponse;
import com.diaply.group.dto.GroupRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface GroupService {

  GroupPreviewResponse previewByCode(String joinCode);
  GroupResponse createGroup(String userId, GroupRequest request);
  GroupResponse joinGroup(String userId, String joinCode);
  GroupResponse getGroup(String userId, String groupId);
  List<GroupResponse> getMyGroups(String userId);
  List<GroupMemberResponse> getGroupMembers(String userId, String groupId);

  String regenerateJoinCode(String userId, String groupId);

  GroupResponse updateGroupIcon(String userId, String groupId, String icon);
  GroupResponse updateGroupImage(String userId, String groupId, MultipartFile image);
  GroupResponse updateGroupName(String userId, String groupId, String name);

  void kickMember(String userId, String groupId, String targetUserId);
  void updateMemberRole(String userId, String groupId, String targetUserId, String role);
  void leaveGroup(String userId, String groupId);
  void deleteGroup(String userId, String groupId);
}
