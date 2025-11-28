package com.furniture.shop.order.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OrderCreateRequest {  //주문 요청받는 주문페이지

    //배송지
    @NotBlank(message = "우편번호를 입력해주세요.")
    private String zipcode;

    @NotBlank(message = "기본 주소를 입력해주세요.")
    private String address1;

    private String address2;

    //고객 정보
    @NotBlank(message = "수령인 이름을 입력해주세요.")
    private String receiverName;

    @NotBlank(message = "전화번호를 입력해주세요.")
    private String receiverPhone;

    // 주문 상품
    @NotEmpty(message = "주문 상품이 없습니다.")
    private List<@Valid OrderItemRequest> items;

    // 결제 수단
    @NotBlank(message = "결제수단을 선택해주세요.")
    private String paymentMethod;

    // ⭐ 쿠폰코드
    //private String couponCode;  // 이건 코드입력방식 우리 프로젝트는 소유한 쿠폰을 사용하는 방식

    private Long couponIssueId;
}
