package com.furniture.shop.payment.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "method_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;  // 예: "토스페이", "카카오페이", "카드"

    @Column(nullable = false, unique = true, length = 30)
    private String code;  // PG API 에 넣는 코드 (예: TOSS, KAKAO, CARD)

    @Column(nullable = false)
    private boolean active; // true = 사용 가능

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }
}
