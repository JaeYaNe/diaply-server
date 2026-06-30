package com.diaply.group.repository;

import com.diaply.group.entity.GroupMember;
import com.diaply.group.entity.GroupMemberId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupMemberRepository extends JpaRepository<GroupMember, GroupMemberId> {

  List<GroupMember> findByIdUserIdAndDelYn(String userId, String delYn);
  List<GroupMember> findByIdGroupIdAndDelYn(String groupId, String delYn);
  List<GroupMember> findByIdGroupIdInAndDelYn(List<String> groupIds, String delYn);
  boolean existsByIdGroupIdAndIdUserIdAndDelYn(String groupId, String userId, String delYn);
  long countByIdGroupIdAndDelYn(String groupId, String delYn);
  Optional<GroupMember> findByIdGroupIdAndIdUserIdAndDelYn(String groupId, String userId, String delYn);
}
