package com.diaply.file.client;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Slf4j
@Component
public class S3StorageClient {

  private final S3Client s3Client;
  private final String bucket;
  private final String region;

  public S3StorageClient(
      @Value("${aws.access-key}") String accessKey,
      @Value("${aws.secret-key}") String secretKey,
      @Value("${aws.s3.media-bucket}") String bucket,
      @Value("${aws.s3.region}") String region) {
    this.bucket = bucket;
    this.region = region;
    this.s3Client = S3Client.builder()
        .region(Region.of(region))
        .credentialsProvider(StaticCredentialsProvider.create(
            AwsBasicCredentials.create(accessKey, secretKey)))
        .build();
  }

  public String upload(String objectPath, byte[] data, String contentType) {
    try {
      s3Client.putObject(
          PutObjectRequest.builder()
              .bucket(bucket)
              .key(objectPath)
              .contentType(contentType)
              .build(),
          RequestBody.fromBytes(data));
    } catch (Exception e) {
      log.error("S3 업로드 실패: {}", e.getMessage());
      throw new CustomException(ErrorCode.FILE_UPLOAD_FAILED);
    }
    return "https://" + bucket + ".s3." + region + ".amazonaws.com/" + objectPath;
  }
}
