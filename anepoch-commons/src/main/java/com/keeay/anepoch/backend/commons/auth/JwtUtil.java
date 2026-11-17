package com.keeay.anepoch.backend.commons.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具：jjwt 0.9.1 兼容版本。
 */
public final class JwtUtil {

    /** 默认密钥（>=32 字节，HS256 最低要求） */
    private static final String DEFAULT_SECRET = "anepoch-auth-jwt-secret-key-please-change-in-prod-2026";

    /** 默认有效期 24h */
    private static final long DEFAULT_TTL_MS = 24L * 60 * 60 * 1000;

    private static byte[] keyBytes(String secret) {
        String s = StringUtils.hasText(secret) ? secret : DEFAULT_SECRET;
        return s.getBytes(StandardCharsets.UTF_8);
    }

    /** 生成 token */
    public static String issue(String userCode, Map<String, Object> extras, String secret, long ttlMs) {
        long ttl = ttlMs > 0 ? ttlMs : DEFAULT_TTL_MS;
        Map<String, Object> claims = extras == null ? new HashMap<>() : new HashMap<>(extras);
        claims.put("user_code", userCode);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ttl))
                .signWith(SignatureAlgorithm.HS256, keyBytes(secret))
                .compact();
    }

    public static String issue(String userCode, Map<String, Object> extras) {
        return issue(userCode, extras, null, 0);
    }

    /** 解析 token（签名校验 + 过期检查由 jjwt 自动抛异常） */
    public static Claims parse(String token, String secret) {
        return Jwts.parser()
                .setSigningKey(keyBytes(secret))
                .parseClaimsJws(token)
                .getBody();
    }

    public static Claims parse(String token) {
        return parse(token, null);
    }

    private JwtUtil() {}
}
