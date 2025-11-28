package com.furniture.shop.member.repository;

import com.furniture.shop.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // Optional<Member> findByUsername(String username); // 로그인 ID로 회원 조회

    Optional<Member> findByEmail(String email); // 로그인 + 인증 전용 (이메일 기반)

    // boolean existsByUsername(String username); // 회원가입시 ID 중복 검사용
    boolean existsByEmail(String email); // 이메일 중복 검사용
    boolean existsByPhone(String phone); // 전화번호 중복 검사용
    boolean existsByNickname(String nickname); // 닉네임 중복 검사용

    // Optional<Member> findByEmail(String username); // 이메일로 회원조회, 비번찾기 이메일인증시.
}
