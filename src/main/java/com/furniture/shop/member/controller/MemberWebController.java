package com.furniture.shop.member.controller;

import com.furniture.shop.global.common.exception.CustomException;
import com.furniture.shop.member.dto.request.LoginRequestDto;
import com.furniture.shop.member.dto.request.SignupRequestDto;
import com.furniture.shop.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/members")
@RequiredArgsConstructor
public class MemberWebController {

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

        return "redirect:/members/login";
    }

    // 로그인 폼
    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("loginRequest", new LoginRequestDto());
        return  "member/login";
    }

//    @PostMapping("/login")
//    public String loginSubmit(@ModelAttribute LoginRequestDto requestDto, Model model) {
//        try {
//            memberService.login(requestDto);
//        } catch (CustomException e) {
//            model.addAttribute("errorMessage", e.getMessage());
//            return "member/login"; // 다시 로그인 화면으로 이동
//        }
//        return "redirect:/";
//    }
}


