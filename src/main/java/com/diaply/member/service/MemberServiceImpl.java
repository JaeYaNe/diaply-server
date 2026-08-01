package com.diaply.member.service;

import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import com.diaply.common.util.IdGenerator;
import com.diaply.file.client.SupabaseStorageClient;
import com.diaply.file.entity.FileGroup;
import com.diaply.file.entity.FileInfo;
import com.diaply.file.repository.FileGroupRepository;
import com.diaply.file.repository.FileInfoRepository;
import com.diaply.member.dto.MemberResponse;
import com.diaply.member.entity.Member;
import com.diaply.member.repository.MemberRepository;
import com.diaply.group.repository.GroupMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {

  private static final Map<String, String> ALLOWED_TYPES = Map.of(
      "image/jpeg", "jpg",
      "image/png",  "png",
      "image/webp", "webp"
  );

  private final MemberRepository memberRepository;
  private final PasswordEncoder passwordEncoder;
  private final FileInfoRepository fileInfoRepository;
  private final FileGroupRepository fileGroupRepository;
  private final SupabaseStorageClient storageClient;
  private final GroupMemberRepository groupMemberRepository;

  @Override
  public MemberResponse getMyProfile(String userId) {
    Member member = findMember(userId);
    return MemberResponse.of(member, resolveProfileImageUrl(member));
  }

  @Override
  @Transactional
  public MemberResponse updateNickname(String userId, String nickNm) {
    if (memberRepository.existsByNickNm(nickNm)) {
      throw new CustomException(ErrorCode.NICKNAME_DUPLICATE);
    }
    Member member = findMember(userId);
    member.updateNickname(nickNm);
    return MemberResponse.of(member, resolveProfileImageUrl(member));
  }

  @Override
  @Transactional
  public MemberResponse updatePassword(String userId, String currentPw, String newPw) {
    Member member = findMember(userId);
    if (!passwordEncoder.matches(currentPw, member.getPw())) {
      throw new CustomException(ErrorCode.INVALID_PASSWORD);
    }
    member.updatePw(passwordEncoder.encode(newPw));
    return MemberResponse.of(member, resolveProfileImageUrl(member));
  }

  @Override
  @Transactional
  public MemberResponse updateProfileImage(String userId, MultipartFile image) {
    String contentType = image.getContentType();
    if (contentType == null || !ALLOWED_TYPES.containsKey(contentType)) {
      throw new CustomException(ErrorCode.FILE_INVALID_TYPE);
    }
    if (image.getSize() > 5 * 1024 * 1024L) {
      throw new CustomException(ErrorCode.FILE_TOO_LARGE);
    }

    Member member = findMember(userId);

    String fileId = IdGenerator.generate();
    String fileGrpId = IdGenerator.generate();
    String ext = ALLOWED_TYPES.get(contentType);
    String objectPath = "profile-images/" + userId + "/" + fileId + "." + ext;

    byte[] data;
    try {
      data = image.getBytes();
    } catch (IOException e) {
      throw new CustomException(ErrorCode.FILE_UPLOAD_FAILED);
    }

    String imageUrl = storageClient.upload(objectPath, data, contentType);

    fileGroupRepository.save(FileGroup.builder().id(fileGrpId).build());
    fileInfoRepository.save(FileInfo.builder()
        .id(fileId)
        .fileGrpId(fileGrpId)
        .fileNm(imageUrl)
        .type(contentType)
        .size(BigDecimal.valueOf(image.getSize()))
        .build());

    // 사진을 올리면 이모지는 해제한다 — 프로필은 둘 중 하나만 노출된다.
    member.updateProfile(fileId, null);
    return MemberResponse.of(member, imageUrl);
  }

  @Override
  @Transactional
  public MemberResponse updateProfileIcon(String userId, String profileIcon) {
    Member member = findMember(userId);
    // 프로필은 사진과 이모지 중 하나만 노출된다(사진 우선). 이모지를 고르면
    // 사진 참조를 끊어야 실제로 이모지가 보인다. 업로드된 파일 자체는 남는다.
    member.updateProfile(null, profileIcon);
    return MemberResponse.of(member, resolveProfileImageUrl(member));
  }

  @Override
  @Transactional
  public void withdraw(String userId) {
    Member member = findMember(userId);
    groupMemberRepository.findByIdUserIdAndDelYn(userId, "N")
        .forEach(gm -> gm.delete());
    member.anonymize();
  }

  /**
   * 프로필 노출 우선순위: 업로드 사진 > 직접 고른 이모지 > 소셜 프로필 사진.
   * 이모지를 고른 회원에게 소셜 사진 URL을 내려주면 클라이언트가 사진을 우선 그려
   * 이모지가 영영 보이지 않는다.
   */
  private String resolveProfileImageUrl(Member member) {
    if (member == null || member.getFileId() == null) {
      return ProfileImageResolver.resolve(member, java.util.Collections.emptyMap());
    }
    java.util.Map<String, String> uploaded = fileInfoRepository.findById(member.getFileId())
        .map(f -> java.util.Map.of(member.getFileId(), f.getFileNm()))
        .orElse(java.util.Collections.emptyMap());
    return ProfileImageResolver.resolve(member, uploaded);
  }


  private Member findMember(String userId) {
    return memberRepository.findById(userId)
        .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));
  }
}
