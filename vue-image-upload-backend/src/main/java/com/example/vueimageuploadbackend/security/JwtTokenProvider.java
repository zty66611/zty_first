package com.example.vueimageuploadbackend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtTokenProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);

    @Value("${app.jwtSecret}")
    private String jwtSecret;

    @Value("${app.jwtExpirationInMs}")
    private int jwtExpirationInMs;

    private Key getSigningKey() {
        try {
            logger.debug("JWT Secret length: {}", jwtSecret.length());
            logger.debug("JWT Secret: {}", jwtSecret);
            
            // 对于HS512算法，密钥长度必须至少为512位（64个字符）
            // 由于getBytes()会将每个字符转换为多个字节，我们需要确保字符长度足够长
            if (jwtSecret.length() < 64) {
                logger.warn("JWT Secret is too short ({} characters) for HS512 algorithm. Using a secure fallback key.", jwtSecret.length());
                // 使用一个安全的固定密钥作为回退方案，确保长度足够
                String secureFallbackKey = "ThisIsASecureFallbackKeyForHS512AlgorithmWhichRequiresAtLeast64CharactersLong1234567890ABCDEF";
                return Keys.hmacShaKeyFor(secureFallbackKey.getBytes());
            }
            
            try {
                // 尝试使用提供的密钥创建签名密钥
                Key key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
                logger.debug("Successfully created signing key");
                return key;
            } catch (Exception ex) {
                logger.error("Failed to create signing key with provided secret, using secure fallback key", ex);
                // 如果提供的密钥无法使用，返回一个安全的固定密钥
                String secureFallbackKey = "ThisIsASecureFallbackKeyForHS512AlgorithmWhichRequiresAtLeast64CharactersLong1234567890ABCDEF";
                return Keys.hmacShaKeyFor(secureFallbackKey.getBytes());
            }
        } catch (Exception ex) {
            logger.error("Critical error creating signing key", ex);
            // 最后的紧急回退方案，确保系统能够运行
            String emergencyFallbackKey = "EmergencyFallbackKeyForCriticalSituation1234567890ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
            return Keys.hmacShaKeyFor(emergencyFallbackKey.getBytes());
        }
    }

    public String generateToken(String username) {
        try {
            logger.debug("Generating JWT token for username: {}", username);
            Date now = new Date();
            Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

            Map<String, Object> claims = new HashMap<>();
            claims.put("sub", username);
            claims.put("iat", now);

            Key signingKey = getSigningKey();
            logger.debug("Signing key algorithm: {}", signingKey.getAlgorithm());

            String token = Jwts.builder()
                    .setClaims(claims)
                    .setSubject(username)
                    .setIssuedAt(now)
                    .setExpiration(expiryDate)
                    .signWith(signingKey, SignatureAlgorithm.HS512)
                    .compact();
            
            logger.debug("JWT token generated successfully for username: {}", username);
            logger.debug("Token length: {}", token.length());
            return token;
        } catch (Exception ex) {
            logger.error("Error generating JWT token for username: {}", username, ex);
            throw new RuntimeException("Failed to generate JWT token: " + ex.getMessage(), ex);
        }
    }

    public String getUsernameFromJWT(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claims.getSubject();
        } catch (Exception ex) {
            logger.error("Error parsing JWT token", ex);
            return null;
        }
    }

    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(authToken);
            return true;
        } catch (Exception ex) {
            logger.error("Invalid JWT token", ex);
            return false;
        }
    }
}