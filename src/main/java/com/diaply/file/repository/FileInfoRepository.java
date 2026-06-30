package com.diaply.file.repository;

import com.diaply.file.entity.FileInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FileInfoRepository extends JpaRepository<FileInfo, String> {

  Optional<FileInfo> findFirstByFileGrpId(String fileGrpId);

  List<FileInfo> findAllByFileGrpIdOrderByRegisterDate(String fileGrpId);

  List<FileInfo> findAllByFileGrpIdIn(List<String> fileGrpIds);
}
