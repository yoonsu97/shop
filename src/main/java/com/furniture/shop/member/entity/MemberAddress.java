package com.furniture.shop.member.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.global.vo.Address;
import jakarta.persistence.*;
import lombok.*;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA만 알아서 하도록 안전장치. 개발자에게는 닫아두는 기본생성자를 만들기 위함.
@AllArgsConstructor
@Builder
@Entity
@Table(name = "member_addresses") // 도메인 구조 헷갈려서 멤버적음
public class MemberAddress extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) // 주소 여러개 → 회원 1명
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false, length = 100)
    private String recipient; // 수령인

    @Embedded
    private Address address; // zipcode , address1 , address2

    @Column(nullable = false)
    @Builder.Default
    private boolean isDefault = false; // 기본 배송지 여부 체크

    // 기본 배송지 설정/해제
    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }

    // 주소 수정
    public void update(String recipient, Address address) {
        this.recipient = recipient;
        this.address = address;
    }
}
