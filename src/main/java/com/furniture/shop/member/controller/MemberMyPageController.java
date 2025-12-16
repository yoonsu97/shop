package com.furniture.shop.member.controller;

import com.furniture.shop.category.service.CategoryService;
import com.furniture.shop.member.dto.request.UpdatePasswordRequestDto;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.entity.MemberAddress;
import com.furniture.shop.member.service.MemberService;
import com.furniture.shop.order.entity.Orders;
import com.furniture.shop.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/mypage")
public class MemberMyPageController {

    private final MemberService memberService;
    private final OrderService orderService;
    private final CategoryService categoryService;

    @GetMapping
    public String myPage(Model model,
                         @RequestParam(value = "error", required = false) String error,
                         @RequestParam(value = "success", required = false) String success) {

        // 로그인한 사용자 정보
        Member member = memberService.getCurrentMember();
        model.addAttribute("member", member);

        // 전역 네비용 대분류
        model.addAttribute("globalMainCategories",
                categoryService.getVisibleMainCategories());

        if (error != null) model.addAttribute("error", error);
        if (success != null) model.addAttribute("success", success);

        // 다음 등급까지 남은 금액 계산 추가
        long remaining = memberService.getNextGradeRemaining(member);
        model.addAttribute("nextGradeRemaining", remaining);

        // 진행도 추가
        int progressPercent = memberService.getNextGradeProgress(member);
        model.addAttribute("progressPercent", progressPercent);

        // 비밀번호 변경용 dto
        model.addAttribute("passwordRequest", new UpdatePasswordRequestDto());

        // 주문 최근 3개
        List<Orders> recentOrders = orderService.getRecent3Orders(member.getId());
        model.addAttribute("recentOrders", recentOrders);

        // 배송지 목록
        List<MemberAddress> addresses = memberService.getMyAddresses();
        model.addAttribute("addresses", addresses);

        // 기본 배송지
        model.addAttribute("defaultAddress",
                memberService.getDefaultAddress().orElse(null));

        return "member/mypage";
    }

    // 닉네임 수정 처리
    @PostMapping("/update-nickname")
    public String updateNickname(@RequestParam String nickname,
                                 RedirectAttributes redirectAttributes) {

        try {
            memberService.updateMyNickname(nickname);
            redirectAttributes.addFlashAttribute("success", "닉네임이 변경되었습니다.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/mypage";
    }

    // 비밀번호 변경 처리
    @PostMapping("/update-password")
    public String updatePassword(
            @Valid UpdatePasswordRequestDto dto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "비밀번호 형식이 올바르지 않습니다.");
            return "redirect:/mypage";
        }

        try {
            memberService.updateMyPassword(dto);
            redirectAttributes.addFlashAttribute("success", "비밀번호가 변경되었습니다.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/mypage";
    }

    @PostMapping("/withdraw")
    public String withdraw(RedirectAttributes redirectAttributes) {

        try {
            memberService.deleteMyAccount();
            redirectAttributes.addFlashAttribute("success", "회원 탈퇴가 완료되었습니다.");
            return "redirect:/logout";   // 탈퇴 후 세션 정리
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/mypage";
        }
    }
}
