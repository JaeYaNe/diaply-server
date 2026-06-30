package com.diaply.file.repository;

import com.diaply.file.entity.FileGroup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileGroupRepository extends JpaRepository<FileGroup, String> {
}
