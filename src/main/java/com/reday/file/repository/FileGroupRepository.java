package com.reday.file.repository;

import com.reday.file.entity.FileGroup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileGroupRepository extends JpaRepository<FileGroup, String> {
}
