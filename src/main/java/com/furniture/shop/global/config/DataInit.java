package com.furniture.shop.global.config;

import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.entity.MemberGrade;
import com.furniture.shop.member.entity.MemberRole;
import com.furniture.shop.member.repository.MemberRepository;
import com.furniture.shop.payment.entity.PaymentMethod;
import com.furniture.shop.payment.repository.PaymentMethodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInit implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final PaymentMethodRepository paymentMethodRepository;

    @Override
    public void run(String... args) throws Exception {

        // 1. 관리자 계정 생성
        if (memberRepository.findByEmail("admin@test.com").isEmpty()) {
            Member admin = Member.builder()
                    .email("admin@test.com")
                    .password(passwordEncoder.encode("1234"))
                    .name("관리자")
                    .nickname("AdminUser")
                    .phone("010-0000-0000")
                    .role(MemberRole.ROLE_ADMIN)
                    .grade(MemberGrade.VIP)
                    .build();

            memberRepository.save(admin);
            System.out.println(">>> 관리자계정 생성 완료: admin@test.com /  1234");
        }

        // 2. 일반 사용자 계정 생성
        if (memberRepository.findByEmail("user@test.com").isEmpty()) {
            Member user = Member.builder()
                    .email("user@test.com")
                    .password(passwordEncoder.encode("1234"))
                    .name("일반유저")
                    .nickname("GeneralUser")
                    .phone("010-1111-1111")
                    .role(MemberRole.ROLE_USER)
                    .grade(MemberGrade.BRONZE)
                    .build();

            memberRepository.save(user);
            System.out.println(">>> 일반 사용자 계정 생성 완료: user@test.com / 1234");
        }
        //PaymentMethod 초기 데이터 생성
        createPaymentMethod("토스페이", "TOSS");
        createPaymentMethod("카카오페이", "KAKAO");
    }
    private void createPaymentMethod(String name, String code) {
        if (!paymentMethodRepository.existsByCode(code)) {
            paymentMethodRepository.save(
                    PaymentMethod.builder()
                            .name(name)
                            .code(code)
                            .active(true)
                            .build()
            );
            System.out.println(">>> PaymentMethod 생성 완료: " + name + " (" + code + ")");
        }
    }
}

