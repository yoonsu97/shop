package com.furniture.shop.member.dto.response;

import com.furniture.shop.global.vo.Address;
import com.furniture.shop.member.entity.MemberAddress;
import lombok.Getter;

@Getter
public class MemberAddressResponseDto {
    private Long id;
    private String recipient;
    private Address address; // zipcode, address1, address2
    private boolean isDefault;

    public MemberAddressResponseDto(MemberAddress ma) {
        this.id = ma.getId();
        this.recipient = ma.getRecipient();
        this.address = ma.getAddress();
        this.isDefault = ma.isDefault();
    }
}
