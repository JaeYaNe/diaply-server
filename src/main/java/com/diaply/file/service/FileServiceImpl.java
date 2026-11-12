package com.diaply.file.service;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.common.util.IdGenerator;
import com.diaply.file.client.SupabaseStorageClient;
import com.diaply.file.dto.FileResponse;
import com.diaply.file.entity.FileGroup;
import com.diaply.file.entity.FileInfo;
import com.diaply.file.repository.FileGroupRepository;
import com.diaply.file.repository.FileInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

  private static final long MAX_SIZE_BYTES = 5 * 1024 * 1024L;
  private static final Map<String, String> ALLOWED_TYPES = Map.of(
      "image/jpeg", "jpg",
      "image/png",  "png",
      "image/webp", "webp"
  );

  private final FileGroupRepository fileGroupRepository;
  private final FileInfoRepository  fileInfoRepository;
  private final SupabaseStorageClient storageClient;

  @Override
  @Transactional
  public FileResponse uploadDiaryImage(String userId, MultipartFile file, String existingFileGrpId) {
    String contentType = file.getContentType();
    if (contentType == null || !ALLOWED_TYPES.containsKey(contentType)) {
      throw new CustomException(ErrorCode.FILE_INVALID_TYPE);
    }
    if (file.getSize() > MAX_SIZE_BYTES) {
      throw new CustomException(ErrorCode.FILE_TOO_LARGE);
    }

    boolean appending = existingFileGrpId != null && !existingFileGrpId.isBlank();
    if (appending) requireOwnFileGroup(userId, existingFileGrpId);

    String fileId    = IdGenerator.generate();
    String fileGrpId = appending ? existingFileGrpId : IdGenerator.generate();
    String ext       = ALLOWED_TYPES.get(contentType);
    String objectPath = "diary-images/" + userId + "/" + fileId + "." + ext;

    byte[] data;
    try {
      data = file.getBytes();
    } catch (IOException e) {
      throw new CustomException(ErrorCode.FILE_UPLOAD_FAILED);
    }

    String imageUrl = storageClient.upload(objectPath, data, contentType);

    if (!appending) {
      fileGroupRepository.save(FileGroup.builder().id(fileGrpId).build());
    }
    fileInfoRepository.save(FileInfo.builder()
        .id(fileId)
        .fileGrpId(fileGrpId)
        .fileNm(imageUrl)
        .type(contentType)
        .size(BigDecimal.valueOf(file.getSize()))
        .build());

    return FileResponse.builder()
        .fileGrpId(fileGrpId)
        .imageUrl(imageUrl)
        .build();
  }

  // 피드 응답에 fileGrpId 가 보이므로 남의 일기 사진 묶음에 끼워 넣을 수 있었다.
  // 일기 사진 경로에는 올린 사람의 userId 가 들어 있다(diary-images/{userId}/...).
  private void requireOwnFileGroup(String userId, String fileGrpId) {
    String ownPrefix = "/diary-images/" + userId + "/";
    List<FileInfo> files = fileInfoRepository.findAllByFileGrpIdOrderByRegisterDate(fileGrpId);
    if (files.isEmpty() || !files.stream().allMatch(f -> f.getFileNm().contains(ownPrefix))) {
      throw new CustomException(ErrorCode.FILE_GROUP_ACCESS_DENIED);
    }
  }
}
