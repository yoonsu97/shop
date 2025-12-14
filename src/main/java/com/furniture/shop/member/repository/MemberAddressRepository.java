package com.furniture.shop.member.repository;

import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.entity.MemberAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberAddressRepository extends JpaRepository<MemberAddress, Long> {

    List<MemberAddress> findByMemberOrderByIsDefaultDescCreatedAtDesc(Member member); // 기본배송지 항상 맨위 나머지 정렬 마이페이지용

    Optional<MemberAddress> findByMemberAndIsDefaultTrue(Member member); // 회원 기본 배송지 조회

    boolean existsByMemberAndIsDefaultTrue(Member member); // 기본 배송지 여부 체크

    Optional<MemberAddress> findByIdAndMember(Long id, Member member); // 소유권 검증

    @Modifying
    @Query("update MemberAddress a set a.isDefault = false where a.member = :member")
    void clearDefaultByMember(@Param("member") Member member);

    long countByMember(Member member);
    /*
    네이버, 쿠팡, 배민, 카카오
    모두 “소유권 기반 조회” 메서드를 씀.

    왜냐면
    “URL에 숫자만 바꿔서 접근해도 보안 구멍”이 생기기 때문.

    ✔ 검색만 가능
    ✔ 삭제도 가능
    ✔ 주소 수정도 가능
    ✔ 기본 배송지 변경도 가능
    → 모든게 뚫림

    백엔드는 주소 ID가 숫자라서 그냥 접근 가능.
     */
}
