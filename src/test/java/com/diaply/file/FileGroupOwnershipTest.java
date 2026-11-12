package com.diaply.file;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.file.client.SupabaseStorageClient;
import com.diaply.file.entity.FileInfo;
import com.diaply.file.repository.FileInfoRepository;
import com.diaply.file.service.FileServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

/** 피드에 보이는 fileGrpId 로 남의 일기 사진 묶음에 내 사진을 끼워 넣으면 안 된다. */
@ExtendWith(MockitoExtension.class)
class FileGroupOwnershipTest {

  @Mock FileInfoRepository fileInfoRepository;
  @Mock SupabaseStorageClient storageClient;

  @InjectMocks FileServiceImpl fileService;

  @Test
  void 남의_사진_묶음에는_추가할_수_없다() {
    given(fileInfoRepository.findAllByFileGrpIdOrderByRegisterDate("grp-1")).willReturn(List.of(
        FileInfo.builder().id("f1").fileGrpId("grp-1")
            .fileNm("https://x.supabase.co/storage/v1/object/public/diaply-diary/diary-images/owner/f1.jpg")
            .build()));
    MockMultipartFile img = new MockMultipartFile("file", "a.jpg", "image/jpeg", new byte[]{1});

    assertThatThrownBy(() -> fileService.uploadDiaryImage("attacker", img, "grp-1"))
        .isInstanceOf(CustomException.class)
        .extracting("code").isEqualTo(ErrorCode.FILE_GROUP_ACCESS_DENIED.getCode());
    verifyNoInteractions(storageClient);
  }
}
