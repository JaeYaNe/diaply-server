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

    member.updateProfile(fileId, member.getProfileIcon());
    return MemberResponse.of(member, imageUrl);
  }

  @Override
  @Transactional
  public MemberResponse updateProfileIcon(String userId, String profileIcon) {
    Member member = findMember(userId);
    member.updateProfile(member.getFileId(), profileIcon);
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

  private String resolveProfileImageUrl(Member member) {
    if (member.getFileId() != null) {
      return fileInfoRepository.findById(member.getFileId())
          .map(FileInfo::getFileNm)
          .orElse(null);
    }
    return member.getSocialProfileUrl();
  }

  private Member findMember(String userId) {
    return memberRepository.findById(userId)
        .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));
  }
}
