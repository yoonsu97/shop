package com.furniture.shop.member.controller;

import com.furniture.shop.member.dto.request.LoginRequestDto;
import com.furniture.shop.member.dto.request.SignupRequestDto;
import com.furniture.shop.member.dto.response.LoginResponseDto;
import com.furniture.shop.member.dto.response.SignupResponseDto;
import com.furniture.shop.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;


    /**
     * 회원가입 API
     * - email 로그인 방식
     * - 비밀번호 암호화
     * - SoftDelete 미적용 (빈 계정)
     */
    @PostMapping("/signup")
    public ResponseEntity<SignupResponseDto> signup(@RequestBody SignupRequestDto requestDto) {
        SignupResponseDto response = memberService.signup(requestDto);
        return ResponseEntity.ok(response);
    }

    // 로그인 폼
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto requestDto) {
        LoginResponseDto response = memberService.login(requestDto);
        return ResponseEntity.ok(response);
    }
}
