package com.diaply.member.service;

import com.diaply.member.dto.MemberResponse;
import org.springframework.web.multipart.MultipartFile;

public interface MemberService {

  MemberResponse getMyProfile(String userId);
  MemberResponse updateNickname(String userId, String nickNm);
  MemberResponse updatePassword(String userId, String currentPw, String newPw);
  MemberResponse updateProfileImage(String userId, MultipartFile image);
  MemberResponse updateProfileIcon(String userId, String profileIcon);
  void withdraw(String userId);
}
