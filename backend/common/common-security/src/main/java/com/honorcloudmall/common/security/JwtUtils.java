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
    String secret = props.getSecret();
    if (secret == null || secret.isBlank()) {
      throw new IllegalStateException(
          "JWT 密钥未配置：请通过环境变量 HONOR_JWT_SECRET 注入，禁止硬编码默认值");
    }
    byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
    if (bytes.length < 32) {
      throw new IllegalStateException(
          "JWT 密钥长度不足：HS256 要求至少 32 字节，当前 " + bytes.length + " 字节");
    }
    return Keys.hmacShaKeyFor(bytes);
  }
}
