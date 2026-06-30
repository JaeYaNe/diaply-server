package com.diaply.group.repository;

import com.diaply.group.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GroupRepository extends JpaRepository<Group, String> {

  Optional<Group> findByJoinCodeAndDelYn(String joinCode, String delYn);
  boolean existsByJoinCode(String joinCode);
}
