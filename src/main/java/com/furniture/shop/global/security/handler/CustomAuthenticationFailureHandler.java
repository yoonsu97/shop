//package com.furniture.shop.global.security.handler;
//
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.security.authentication.*;
//import org.springframework.security.core.AuthenticationException;
//import org.springframework.security.web.authentication.AuthenticationFailureHandler;
//import org.springframework.stereotype.Component;
//
//import java.io.IOException;
//
//@Component
//public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {
//
//    @Override
//    public void onAuthenticationFailure(
//            HttpServletRequest request,
//            HttpServletResponse response,
//            AuthenticationException exception
//    ) throws IOException, ServletException {
//
//        String errorCode = "badCredentials"; // 기본값
//
//        if (exception instanceof BadCredentialsException) {
//            errorCode = "badCredentials";
//        } else if (exception instanceof LockedException) {
//            errorCode = "locked";
//        } else if (exception instanceof DisabledException) {
//            errorCode = "disabled";
//        } else if (exception instanceof AccountExpiredException) {
//            errorCode = "expired";
//        } else if (exception instanceof CredentialsExpiredException) {
//            errorCode = "passwordExpired";
//        }
//
//        // 🔥 실패 코드 전달
//        response.sendRedirect("/auth/login?error=" + errorCode);
//    }
//}
