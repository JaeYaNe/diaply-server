package com.diaply.diary.repository;

import com.diaply.diary.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, String> {

  Optional<Tag> findByTagNm(String tagNm);
}
