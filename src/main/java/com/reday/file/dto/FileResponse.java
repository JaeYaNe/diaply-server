package com.reday.file.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FileResponse {

  private String fileGrpId;
  private String imageUrl;
}
