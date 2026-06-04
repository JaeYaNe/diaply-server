package com.reday.file.service;

import com.reday.file.dto.FileResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

  FileResponse uploadDiaryImage(String userId, MultipartFile file, String existingFileGrpId);
}
