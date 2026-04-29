package com.example.continuetask.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import javax.crypto.SecretKey;

@Service
public class JwtService {
    private final JwtProperties jwtProperties;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    /**
     * HS256 要求密钥长度 ≥ 256 bit（32 字节）。短于 32 字节的配置会先经 SHA-256 派生，与 jjwt 0.12+ 行为一致且便于本地开发。
     */
    private SecretKey signingKey() {
        byte[] raw = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        if (raw.length < 32) {
            try {
                raw = MessageDigest.getInstance("SHA-256").digest(raw);
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
        }
        return Keys.hmacShaKeyFor(raw);
    }

    /**
     * 签发 JWT（小程序用户 role=USER，管理员 role=ADMIN）。
     */
    public String createToken(long uid, String role) {
        SecretKey key = signingKey();
        Date now = new Date();
        Date exp = new Date(now.getTime() + jwtProperties.getExpirationSeconds() * 1000L);
        var builder = Jwts.builder()
                .subject(String.valueOf(uid))
                .issuedAt(now)
                .expiration(exp)
                .claim("uid", uid)
                .claim("role", role);
        if (jwtProperties.getIssuer() != null && !jwtProperties.getIssuer().isBlank()) {
            builder.issuer(jwtProperties.getIssuer());
        }
        return builder.signWith(key).compact();
    }

    public TokenPrincipal parseToken(String token) {
        try {
            SecretKey key = signingKey();
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if (jwtProperties.getIssuer() != null && !jwtProperties.getIssuer().isBlank()) {
                String iss = claims.getIssuer();
                if (iss == null || !iss.equals(jwtProperties.getIssuer())) {
                    throw new JwtException("Invalid issuer");
                }
            }

            Date exp = claims.getExpiration();
            if (exp != null && exp.before(new Date())) {
                throw new JwtException("Token expired");
            }

            Object uid = claims.get("uid");
            Object role = claims.get("role");
            if (uid == null || role == null) {
                throw new JwtException("Missing uid/role claims");
            }

            Long userId = (uid instanceof Number) ? ((Number) uid).longValue() : Long.valueOf(uid.toString());
            String roleStr = role.toString();
            return new TokenPrincipal(userId, roleStr);
        } catch (JwtException e) {
            throw new JwtException("Invalid JWT: " + e.getMessage(), e);
        }
    }
}

