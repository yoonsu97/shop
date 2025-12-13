package com.furniture.shop.member.repository;

import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.entity.MemberRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // Optional<Member> findByUsername(String username); // 로그인 ID로 회원 조회

    Optional<Member> findByEmail(String email); // 로그인 + 인증 전용 (이메일 기반)

    // boolean existsByUsername(String username); // 회원가입시 ID 중복 검사용
    boolean existsByEmail(String email); // 이메일 중복 검사용

    boolean existsByPhone(String phone); // 전화번호 중복 검사용

    boolean existsByNickname(String nickname); // 닉네임 중복 검사용

    // Optional<Member> findByEmail(String username); // 이메일로 회원조회, 비번찾기 이메일인증시.

    @Query("""
            SELECT m
            FROM Member m
            WHERE 
                (:keyword IS NULL OR :keyword = '' 
                    OR LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(m.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(m.nickname) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            AND 
                (:role IS NULL OR m.role = :role)
            """)
    Page<Member> searchMember(
            @Param("keyword") String keyword,
            @Param("role") MemberRole role,
            Pageable pageable
    );


}

//    keyword == null → 전체조회	            / 검색 입력 X
//    keyword == "" → 전체조회	            / 검색바 비움
//    LOWER(m.name) LIKE LOWER('%keyword%')	/ 대소문자 구분 없이 검색
//    role == null → 전체조회	            / role 필터 없음
//    role != null → USER or ADMIN 필터	    / 선택한 권한만 필터링