package com.furniture.shop.member.repository;

import com.furniture.shop.member.entity.EmailPurpose;
import com.furniture.shop.member.entity.EmailStatus;
import com.furniture.shop.member.entity.EmailVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// 이메일 인증 코드 저장 / 조회 / 검증을 전담하는 Repository.
// email + purpose 조합은 UNIQUE 이므로 항상 “최근 인증 요청 1개”만 관리.
public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {

    // email + purpose 조합으로 인증 요청 조회 ->  회원가입 / 비밀번호 찾기 / 이메일 변경 등에서 사용
    Optional<EmailVerification> findByEmailAndPurpose(String email, EmailPurpose purpose);

    // 특정 상태(PENDING / VERIFIED 등)까지 조건 포함 조회
    Optional<EmailVerification> findByEmailAndPurposeAndStatus(
            String email,
            EmailPurpose purpose,
            EmailStatus status
    );
}
