/*
package com.furniture.shop.global.auth.repository;

import com.furniture.shop.global.auth.entity.RefreshToken;
import com.furniture.shop.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    List<RefreshToken> findByMember(Member member); // 리프레시 토큰 조회

    Optional<RefreshToken> findByRefreshTokenHash(String refreshTokenHash); // 해시된 토큰 값으로 조회

    void deleteByExpiresAtBefore(LocalDateTime now); // 만료 시간 지난 토큰 삭제

    Optional<RefreshToken> findByMemberAndDeviceInfo(Member member, String deviceInfo); // 특정 기기 정보 기반 조회. 재로그인 등 세션 관리용
}
*/
