package com.reday.auth.service;

import com.reday.auth.dto.LoginRequest;
import com.reday.auth.dto.SignupRequest;
import com.reday.auth.dto.TokenResponse;
import com.reday.auth.jwt.JwtTokenProvider;
import com.reday.common.exception.CustomException;
import com.reday.common.exception.ErrorCode;
import com.reday.common.util.IdGenerator;
import com.reday.member.entity.Member;
import com.reday.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

  private final MemberRepository memberRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenProvider jwtTokenProvider;

  @Override
  @Transactional
  public TokenResponse signup(SignupRequest request) {
    if (memberRepository.existsByLoginId(request.getLoginId())) {
      throw new CustomException(ErrorCode.EMAIL_DUPLICATE);
    }
    if (memberRepository.existsByNickNm(request.getNickname())) {
      throw new CustomException(ErrorCode.NICKNAME_DUPLICATE);
    }

    Member member = Member.builder()
        .id(IdGenerator.generate())
        .loginId(request.getLoginId())
        .pw(passwordEncoder.encode(request.getPassword()))
        .nickNm(request.getNickname())
        .build();

    memberRepository.save(member);
    return buildTokenResponse(member);
  }

  @Override
  public TokenResponse login(LoginRequest request) {
    Member member = memberRepository.findByLoginIdAndDelYn(request.getLoginId(), "N")
        .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

    if (!passwordEncoder.matches(request.getPassword(), member.getPw())) {
      throw new CustomException(ErrorCode.INVALID_PASSWORD);
    }

    return buildTokenResponse(member);
  }

  @Override
  public TokenResponse refresh(String refreshToken) {
    if (!jwtTokenProvider.validateToken(refreshToken)) {
      throw new CustomException(ErrorCode.INVALID_TOKEN);
    }
    String userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
    Member member = memberRepository.findById(userId)
        .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

    return buildTokenResponse(member);
  }

  private TokenResponse buildTokenResponse(Member member) {
    return TokenResponse.builder()
        .accessToken(jwtTokenProvider.generateAccessToken(member.getId(), member.getLoginId()))
        .refreshToken(jwtTokenProvider.generateRefreshToken(member.getId(), member.getLoginId()))
        .userId(member.getId())
        .nickNm(member.getNickNm())
        .build();
  }
}
