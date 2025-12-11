package com.furniture.shop.visitor.interceptor;

import com.furniture.shop.visitor.service.VisitorService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class VisitorInterceptor implements HandlerInterceptor {

    private final VisitorService visitorService;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        System.out.println("🔥 VisitorInterceptor 실행됨! URL = " + request.getRequestURI());
        boolean visitedToday = false;
        Cookie[] cookies = request.getCookies();
        // 1) 쿠키에서 visitedToday 찾기
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                System.out.println("👉 쿠키 확인: " + cookie.getName() + "=" + cookie.getValue());
                if ("visitedToday".equals(cookie.getName())) {
                    visitedToday = true;
                    break;
                }
            }
        }
        // 2) 처음 방문이면 방문자수 +1
        if (!visitedToday) {
            System.out.println("🚀 첫 방문! 방문자수 증가 처리 실행");
            visitorService.increaseVisitorCount();

            // 방문 쿠키 생성 (24시간 유지)
            Cookie cookie = new Cookie("visitedToday", "true");
            cookie.setMaxAge(60 * 60 * 24); // 24h
            cookie.setPath("/");
            response.addCookie(cookie);

            System.out.println("🍪 visitedToday 쿠키 생성 완료");
        } else {
            System.out.println("⏳ 이미 오늘 방문한 사용자");
        }

        return true;
    }
}
