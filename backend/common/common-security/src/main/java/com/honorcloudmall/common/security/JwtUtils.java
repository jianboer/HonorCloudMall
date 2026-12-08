package com.honorcloudmall.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;

public final class JwtUtils {
  private JwtUtils() {}

  public static String createToken(JwtProperties props, Long userId, String username, String role) {
    Date now = new Date();
    Date exp = new Date(now.getTime() + props.getExpireSeconds() * 1000);
    return Jwts.builder()
        .subject(username)
        .claim("uid", userId)
        .claim("role", role)
        .issuedAt(now)
        .expiration(exp)
        .signWith(key(props))
        .compact();
  }

  public static Claims parse(JwtProperties props, String token) {
    return Jwts.parser()
        .verifyWith(key(props))
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  private static SecretKey key(JwtProperties props) {
    byte[] bytes = props.getSecret().getBytes(StandardCharsets.UTF_8);
    return Keys.hmacShaKeyFor(bytes);
  }
}