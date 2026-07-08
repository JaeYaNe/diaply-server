package com.diaply.file.client;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Component
public class SupabaseStorageClient {

  private final WebClient webClient;

  @Value("${supabase.project-url}")
  private String projectUrl;

  @Value("${supabase.service-role-key}")
  private String serviceRoleKey;

  @Value("${supabase.storage.bucket:diaply-diary}")
  private String bucket;

  public SupabaseStorageClient(WebClient.Builder builder) {
    this.webClient = builder.build();
  }

  /**
   * Supabase Storage에 파일 업로드 후 public URL 반환.
   * 버킷은 public 설정 필요.
   */
  public String upload(String objectPath, byte[] data, String contentType) {
    String uploadUrl = projectUrl + "/storage/v1/object/" + bucket + "/" + objectPath;
    try {
      webClient.post()
          .uri(uploadUrl)
          .header("Authorization", "Bearer " + serviceRoleKey)
          .contentType(MediaType.parseMediaType(contentType))
          .bodyValue(data)
          .retrieve()
          .bodyToMono(String.class)
          .block();
    } catch (Exception e) {
      log.error("Supabase Storage 업로드 실패: {}", e.getMessage());
      throw new CustomException(ErrorCode.FILE_UPLOAD_FAILED);
    }
    return projectUrl + "/storage/v1/object/public/" + bucket + "/" + objectPath;
  }
}
