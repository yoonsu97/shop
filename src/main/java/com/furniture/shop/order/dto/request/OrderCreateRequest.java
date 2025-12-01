package com.furniture.shop.order.dto.request;

import com.furniture.shop.global.vo.Address;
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
    @Valid
    private Address address;

    //고객 정보
    @NotBlank(message = "수령인 이름을 입력해주세요.")
    private String receiverName;

    @NotBlank(message = "전화번호를 입력해주세요.")
    private String receiverPhone;

    /* 바로주문일 때만 사용됨 */
    @NotEmpty(message = "주문 상품이 없습니다.")
    private List<OrderItemRequest> items; //principal사용자의 1:1로매핑되어있는 cartId를 가져와서 오더ID와 넣어줘야한다



    // 결제 수단
    @NotBlank(message = "결제수단을 선택해주세요.")
    private String paymentMethod;
}
