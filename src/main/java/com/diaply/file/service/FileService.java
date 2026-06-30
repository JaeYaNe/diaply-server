package com.diaply.file.service;

import com.diaply.file.dto.FileResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

  FileResponse uploadDiaryImage(String userId, MultipartFile file, String existingFileGrpId);
}
