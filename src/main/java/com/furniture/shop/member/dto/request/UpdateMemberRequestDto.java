package com.furniture.shop.member.dto.request;

import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateMemberRequestDto {

    // 회원정보 수정용
    private String nickname;

//    @Email
//    private String email;

    private String phone;
}
