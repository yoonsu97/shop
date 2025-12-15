package com.furniture.shop.member.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AddressRequestDto {

    private String recipient;
    private String zipcode;
    private String address1;
    private String address2;
    private String phone;

    private boolean setAsDefault; // 기본배송지로 설정
}
