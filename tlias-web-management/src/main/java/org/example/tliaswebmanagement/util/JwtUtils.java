package org.example.tliaswebmanagement.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * JWT 令牌工具类：生成令牌、解析令牌
 */
public class JwtUtils {

    /**
     * 签名密钥（HS256 要求密钥长度不低于 256 位，即 32 字节）
     */
    private static final String SECRET_KEY = "tlias-web-management-jwt-secret-key-2026";

    /**
     * 令牌有效期：12 小时（毫秒）
     */
    private static final long EXPIRE_TIME = 12 * 60 * 60 * 1000L;

    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    private JwtUtils() {
    }

    /**
     * 生成 JWT 令牌
     *
     * @param claims 自定义载荷数据，如 id、username
     * @return 签名后的 JWT 字符串
     */
    public static String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims == null ? Map.of() : claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRE_TIME))
                .signWith(KEY, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 解析 JWT 令牌
     *
     * @param token JWT 字符串
     * @return 令牌中的载荷数据（Claims）
     * @throws io.jsonwebtoken.ExpiredJwtException 令牌已过期
     * @throws io.jsonwebtoken.JwtException        令牌非法或签名校验失败
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
