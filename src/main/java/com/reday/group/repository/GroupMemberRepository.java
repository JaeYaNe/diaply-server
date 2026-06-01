package com.reday.group.repository;

import com.reday.group.entity.GroupMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupMemberRepository extends JpaRepository<GroupMember, String> {

  List<GroupMember> findByUserIdAndDelYn(String userId, String delYn);
  List<GroupMember> findByGroupIdAndDelYn(String groupId, String delYn);
  Optional<GroupMember> findByGroupIdAndUserId(String groupId, String userId);
  boolean existsByGroupIdAndUserIdAndDelYn(String groupId, String userId, String delYn);
}
