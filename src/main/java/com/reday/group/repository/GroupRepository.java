package com.reday.group.repository;

import com.reday.group.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GroupRepository extends JpaRepository<Group, String> {

  Optional<Group> findByJoinCodeAndDelYn(String joinCode, String delYn);
  boolean existsByJoinCode(String joinCode);
}
