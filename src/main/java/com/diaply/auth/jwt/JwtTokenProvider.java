package com.diaply.auth.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Component
public class JwtTokenProvider {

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
    return buildToken(userId, loginId, expirationMs);
  }

  public String generateRefreshToken(String userId, String loginId) {
    return buildToken(userId, loginId, refreshExpirationMs);
  }

  private String buildToken(String userId, String loginId, long expiration) {
    Date now = new Date();
    return Jwts.builder()
        .subject(userId)
        .claim("loginId", loginId)
        .issuedAt(now)
        .expiration(new Date(now.getTime() + expiration))
        .signWith(secretKey)
        .compact();
  }

  public String getUserIdFromToken(String token) {
    return getClaims(token).getSubject();
  }

  public boolean validateToken(String token) {
    try {
      getClaims(token);
      return true;
    } catch (ExpiredJwtException e) {
      log.warn("만료된 JWT: {}", e.getMessage());
    } catch (JwtException | IllegalArgumentException e) {
      log.warn("유효하지 않은 JWT: {}", e.getMessage());
    }
    return false;
  }

  private Claims getClaims(String token) {
    return Jwts.parser()
        .verifyWith(secretKey)
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }
}
