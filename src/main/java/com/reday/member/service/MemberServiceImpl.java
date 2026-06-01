package com.reday.member.service;

import com.reday.common.exception.CustomException;
import com.reday.common.exception.ErrorCode;
import com.reday.member.dto.MemberResponse;
import com.reday.member.entity.Member;
import com.reday.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {

  private final MemberRepository memberRepository;
  private final PasswordEncoder passwordEncoder;

  @Override
  public MemberResponse getMyProfile(String userId) {
    return MemberResponse.from(findMember(userId));
  }

  @Override
  @Transactional
  public MemberResponse updateNickname(String userId, String nickNm) {
    if (memberRepository.existsByNickNm(nickNm)) {
      throw new CustomException(ErrorCode.NICKNAME_DUPLICATE);
    }
    Member member = findMember(userId);
    member.updateNickname(nickNm);
    return MemberResponse.from(member);
  }

  @Override
  @Transactional
  public MemberResponse updatePassword(String userId, String currentPw, String newPw) {
    Member member = findMember(userId);
    if (!passwordEncoder.matches(currentPw, member.getPw())) {
      throw new CustomException(ErrorCode.INVALID_PASSWORD);
    }
    member.updatePw(passwordEncoder.encode(newPw));
    return MemberResponse.from(member);
  }

  @Override
  @Transactional
  public MemberResponse updateProfileImage(String userId, MultipartFile image) {
    // TODO: S3 업로드 후 TB_FILE_GRP / TB_FILE 저장 연동
    Member member = findMember(userId);
    return MemberResponse.from(member);
  }

  private Member findMember(String userId) {
    return memberRepository.findById(userId)
        .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));
  }
}
