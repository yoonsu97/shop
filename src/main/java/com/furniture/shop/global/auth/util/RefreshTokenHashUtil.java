//package com.furniture.shop.global.auth.util;
//
//import java.security.MessageDigest;
//import java.security.NoSuchAlgorithmException;
//
//public class RefreshTokenHashUtil {
//    public static String sha256(String token) {
//        try {
//            MessageDigest digest = MessageDigest.getInstance("SHA-256");
//            byte[] hashedBytes = digest.digest(token.getBytes());
//
//            // byte → hex 문자열 변환
//            StringBuilder sb = new StringBuilder();
//            for (byte b : hashedBytes) {
//                sb.append(String.format("%02x", b));
//            }
//
//            return sb.toString();
//
//        } catch (NoSuchAlgorithmException e) {
//            throw new RuntimeException("SHA-256 hashing failed", e);
//        }
//    }
//}
