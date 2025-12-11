package com.furniture.shop.global.config;

import com.furniture.shop.category.entity.Category;
import com.furniture.shop.category.repository.CategoryRepository;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.entity.MemberGrade;
import com.furniture.shop.member.entity.MemberRole;
import com.furniture.shop.member.repository.MemberRepository;
import com.furniture.shop.payment.entity.PaymentMethod;
import com.furniture.shop.payment.repository.PaymentMethodRepository;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInit implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final PaymentMethodRepository paymentMethodRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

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

        // 3. 테스트용 사용자 계정 300개 생성
        /*MemberGrade[] grades = MemberGrade.values();
        for (int i = 1; i <= 300; i++) {
            String email = String.format("user%d@test.com", i);

            if (memberRepository.findByEmail(email).isEmpty()) {
                Member testUser = Member.builder()
                        .email(email)
                        .password(passwordEncoder.encode("1234"))
                        .name("테스트유저" + i)
                        .nickname("TestUser" + i)
                        .phone(String.format("010-%04d-%04d", i / 10000, i % 10000))
                        .role(MemberRole.ROLE_USER)
                        .grade(grades[i % grades.length])
                        .build();

                memberRepository.save(testUser);
            }
        }
        System.out.println(">>> 테스트 사용자 계정 300개 생성 완료");*/

        // 4. 테스트용 상품 생성 (각 소분류당 10개씩, 이미지 1~17 순환)
        // 기존 상품 모두 삭제
//        productRepository.deleteAll();
//        System.out.println(">>> 기존 상품 데이터 삭제 완료");
//
//        // 모든 대분류 조회
//        List<Category> mainCategories = categoryRepository.findAllByParentIsNull();
//
//        int productCount = 1;
//        int basePrice = 50000;
//
//        for (Category mainCategory : mainCategories) {
//            // 각 대분류의 소분류들 조회
//            List<Category> subCategories = categoryRepository.findAllByParentId(mainCategory.getId());
//
//            for (Category subCategory : subCategories) {
//                // 각 소분류당 10개 상품 생성
//                for (int i = 1; i <= 10; i++) {
//                    // 이미지는 1~17.jpg 순환
//                    int imageNum = ((productCount - 1) % 17) + 1;
//                    String imageUrl = "/images/" + imageNum + ".jpg";
//
//                    Product product = Product.builder()
//                            .name(subCategory.getName() + " " + i + "번")
//                            .description(mainCategory.getName() + " " + subCategory.getName() + " 상품 " + i + "번입니다.")
//                            .price(basePrice + (productCount * 5000))
//                            .imageUrl(imageUrl)
//                            .totalQuantity(0)
//                            .isVisible(true)
//                            .build();
//
//                    product.setCategory(subCategory);
//                    productRepository.save(product);
//                    productCount++;
//                }
//            }
//        }
//        System.out.println(">>> 테스트 상품 생성 완료 (소분류별 10개씩, 총 " + (productCount - 1) + "개)");
//        // 5. PaymentMethod 초기 데이터 생성
//        createPaymentMethod("토스페이", "TOSS");
//        createPaymentMethod("카카오페이", "KAKAO");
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