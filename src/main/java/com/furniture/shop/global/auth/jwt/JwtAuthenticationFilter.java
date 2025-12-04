//package com.furniture.shop.global.auth.jwt;
//
//import com.furniture.shop.member.entity.Member;
//import com.furniture.shop.member.repository.MemberRepository;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
//import org.springframework.stereotype.Component;
//import org.springframework.util.StringUtils;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//import java.util.List;
//
//@Component
//@RequiredArgsConstructor
//public class JwtAuthenticationFilter extends OncePerRequestFilter {
//
//    private final JwtProvider jwtProvider;
//    private final MemberRepository memberRepository;
//
//    @Override
//    protected void doFilterInternal(
//            HttpServletRequest request,
//            HttpServletResponse response,
//            FilterChain filterChain) throws ServletException, IOException {
//
//        try {
//
//            String token = resolveToken(request);
//
//            if (token != null && jwtProvider.validateToken(token)) {
//
//                String email = jwtProvider.getEmail(token);
//
//                Member member = memberRepository.findByEmail(email).orElse(null);
//
//                if (member != null && SecurityContextHolder.getContext().getAuthentication() == null) {
//
//                    UsernamePasswordAuthenticationToken auth =
//                            new UsernamePasswordAuthenticationToken(
//                                    member, null, member.getRole().getAuthorities()
//                            );
//
//                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//
//                    SecurityContextHolder.getContext().setAuthentication(auth);
//                    System.out.println("✅ JWT 인증 성공: " + email + " / role=" + member.getRole().name());
//                }
//            }
//
//        } catch (Exception e) {
//            System.out.println("❌ JWT 필터 오류: " + e.getMessage());
//            // JWT 오류는 인증 실패로 처리하고 요청은 계속 진행시킴
//        }
//
//        filterChain.doFilter(request, response);
//    }
//
//    // Authorization 헤더에서 Bearer 토큰 추출
//    private String resolveToken(HttpServletRequest request) {
//        String bearer = request.getHeader("Authorization");
//
//        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
//            return bearer.substring(7);
//        }
//        return null;
//    }
//}
