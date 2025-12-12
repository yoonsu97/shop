package com.furniture.shop.global.auth.controller;

import com.furniture.shop.global.common.exception.CustomException;
import com.furniture.shop.member.dto.request.*;
import com.furniture.shop.member.service.MemberService;
import com.furniture.shop.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class MemberAuthController {

    private final MemberService memberService;

    // 회원가입 폼
    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("signupRequest", new SignupRequestDto());
        return "member/signup";
    }

    // 회원가입 전송처리
    @PostMapping("/signup")
    public String signupSubmit(@ModelAttribute SignupRequestDto requestDto) {

        memberService.signup(requestDto);

        return "redirect:/auth/login";
    }

    // 로그인 폼
    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("loginRequest", new LoginRequestDto());
        return "member/login";
    }

    // 회원정보 수정 폼
    @GetMapping("/edit")
    public String editPage(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        model.addAttribute("member", memberService.getMemberDetail(user.getMemberId()));
        model.addAttribute("updateRequest", new UpdateMemberRequestDto());

        return "member/edit";
    }

    // 수정 처리
    @PostMapping("/edit")
    public String updateMember(@AuthenticationPrincipal CustomUserDetails user,
                               @ModelAttribute UpdateMemberRequestDto dto) {

        memberService.updateMember(user.getMemberId(), dto);
        return "redirect:/members/mypage";
    }

    // 비밀번호 수정
    @GetMapping("/password")
    public String passwordPage(Model model) {
        model.addAttribute("passwordRequest", new UpdatePasswordRequestDto());
        return "member/password";
    }

    @PostMapping("/password")
    public String updatePassword(@AuthenticationPrincipal CustomUserDetails user,
                                 @ModelAttribute UpdatePasswordRequestDto dto,
                                 Model model) {

        try {
            memberService.updatePassword(user.getMemberId(), dto);
        } catch (CustomException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "member/password";
        }
        return "redirect:/members/mypage";
    }

    // 비밀번호 찾기 폼
    @GetMapping("/find-password")
    public String findPasswordPage(Model model) {
        model.addAttribute("reset", new ResetPasswordRequestDto());
        return "member/find-password";
    }

    // 비밀번호 찾기 처리
    @PostMapping("/find-password")
    public String findPassword(@ModelAttribute ResetPasswordRequestDto dto,
                               Model model) {
        System.out.println("DTO 이메일 값 = " + dto.getEmail());
        try {
            String tempPassword = memberService.resetPassword(dto.getEmail());
            model.addAttribute("tempPassword", tempPassword);
            return "member/find-password-result";
        }catch (CustomException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("reset", new ResetPasswordRequestDto());
            return "member/find-password";
        }

    }


}


