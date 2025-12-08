package com.furniture.shop.member.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class UpdatePasswordRequestDto {

    @NotBlank
    private String currentPassword; // 기존 비밀번호

    @NotBlank
    private String newPassword; // 새 비밀번호
}
