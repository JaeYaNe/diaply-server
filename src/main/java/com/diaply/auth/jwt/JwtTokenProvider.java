package com.diaply.auth.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Component
public class JwtTokenProvider {

  // typ 이 없으면 refresh 토큰을 Bearer 로 넣어도 모든 API 가 열린다.
  private static final String TYPE_CLAIM = "typ";
  private static final String ACCESS = "access";
  private static final String REFRESH = "refresh";

  private final SecretKey secretKey;
  private final long expirationMs;
  private final long refreshExpirationMs;

  public JwtTokenProvider(
      @Value("${jwt.secret}") String secret,
      @Value("${jwt.expiration-ms}") long expirationMs,
      @Value("${jwt.refresh-expiration-ms}") long refreshExpirationMs) {
    this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.expirationMs = expirationMs;
    this.refreshExpirationMs = refreshExpirationMs;
  }

  public String generateAccessToken(String userId, String loginId) {
    return buildToken(userId, loginId, expirationMs, ACCESS);
  }

  public String generateRefreshToken(String userId, String loginId) {
    return buildToken(userId, loginId, refreshExpirationMs, REFRESH);
  }

  private String buildToken(String userId, String loginId, long expiration, String type) {
    Date now = new Date();
    return Jwts.builder()
        .id(UUID.randomUUID().toString()) // same-second tokens would otherwise hash to the same row
        .subject(userId)
        .claim("loginId", loginId)
        .claim(TYPE_CLAIM, type)
        .issuedAt(now)
        .expiration(new Date(now.getTime() + expiration))
        .signWith(secretKey)
        .compact();
  }

  public String getUserIdFromToken(String token) {
    return getClaims(token).getSubject();
  }

  public boolean validateAccessToken(String token) {
    Claims claims = parseOrNull(token);
    return claims != null && ACCESS.equals(claims.get(TYPE_CLAIM));
  }

  // typ 이 없는 토큰은 typ 도입 전에 발급된 refresh 토큰이다(최대 30일 남아 있다).
  public boolean validateRefreshToken(String token) {
    Claims claims = parseOrNull(token);
    return claims != null && !ACCESS.equals(claims.get(TYPE_CLAIM));
  }

  private Claims parseOrNull(String token) {
    try {
      return getClaims(token);
    } catch (ExpiredJwtException e) {
      log.warn("만료된 JWT: {}", e.getMessage());
    } catch (JwtException | IllegalArgumentException e) {
      log.warn("유효하지 않은 JWT: {}", e.getMessage());
    }
    return null;
  }

  private Claims getClaims(String token) {
    return Jwts.parser()
        .verifyWith(secretKey)
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }
}
