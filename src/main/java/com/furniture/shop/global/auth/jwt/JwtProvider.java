//package com.furniture.shop.global.auth.jwt;
//
//import io.jsonwebtoken.*;
//import io.jsonwebtoken.security.Keys;
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import java.security.Key;
//import java.util.Date;
//
//@Component
//@RequiredArgsConstructor
//public class JwtProvider {
//
//    @Value("${jwt.secret-key}")
//    private String secretKey;
//
//    @Value("${jwt.access-expiration}")
//    private long accessTokenExpiration;
//
//    @Value("${jwt.refresh-expiration}")
//    private long refreshTokenExpiration;
//
//    private Key getSigningKey() {
//        return Keys.hmacShaKeyFor(secretKey.getBytes());
//    }
//
//    // 📌 Access Token 생성
//    public String createAccessToken(String email, String role) {
//        Date now = new Date();
//        Date expiry = new Date(now.getTime() + accessTokenExpiration);
//
//        return Jwts.builder()
//                .setSubject(email)
//                .claim("role", role)
//                .setIssuedAt(now)
//                .setExpiration(expiry)
//                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
//                .compact();
//    }
//
//    // 📌 Refresh Token 생성
//    public String createRefreshToken(String email) {
//        Date now = new Date();
//        Date expiry = new Date(now.getTime() + refreshTokenExpiration);
//
//        return Jwts.builder()
//                .setSubject(email)
//                .setIssuedAt(now)
//                .setExpiration(expiry)
//                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
//                .compact();
//    }
//
//    // 📌 토큰에서 이메일 가져오기
//    public String getEmail(String token) {
//        return parseToken(token).getBody().getSubject();
//    }
//
//    // 📌 토큰 유효성 검증
//    public boolean validateToken(String token) {
//        try {
//            parseToken(token);
//            return true;
//        } catch (ExpiredJwtException e) {
//            return false;
//        } catch (JwtException | IllegalArgumentException e) {
//            return false;
//        }
//    }
//
//    private Jws<Claims> parseToken(String token) {
//        return Jwts.parserBuilder()
//                .setSigningKey(getSigningKey())
//                .build()
//                .parseClaimsJws(token);
//    }
//}
