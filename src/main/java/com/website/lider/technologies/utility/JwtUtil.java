package com.website.lider.technologies.utility;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
  private final SecretKey signingKey;
  private final long expiration;

  public JwtUtil(
      @Value("${jwt.secret}") String secret, @Value("${jwt.expiration}") long expiration) {
    this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    if (expiration <= 0) throw new IllegalArgumentException("JWT expiration must be positive.");
    this.expiration = expiration;
  }

  public String generateToken(String email, String role, Long userId) {
    return issue(email, role, userId, false, expiration);
  }

  public String generateControlToken(String email, Long userId) {
    return issue(email, "ADMIN", userId, true, 1_800_000L);
  }

  private String issue(String email, String role, Long userId, boolean verified, long lifetime) {
    Instant now = Instant.now();
    return Jwts.builder()
        .subject(email)
        .claim("role", role)
        .claim("userId", userId)
        .claim("mfa", verified)
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusMillis(lifetime)))
        .signWith(signingKey, Jwts.SIG.HS256)
        .compact();
  }

  private Claims claims(String token) {
    return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
  }

  public boolean hasControlVerification(String token) {
    try {
      return Boolean.TRUE.equals(claims(token).get("mfa", Boolean.class));
    } catch (JwtException | IllegalArgumentException ex) {
      return false;
    }
  }

  public String extractEmail(String token) {
    return claims(token).getSubject();
  }

  public String extractRole(String token) {
    return claims(token).get("role", String.class);
  }

  public boolean validateToken(String token) {
    try {
      claims(token);
      return true;
    } catch (JwtException | IllegalArgumentException ex) {
      return false;
    }
  }
}
