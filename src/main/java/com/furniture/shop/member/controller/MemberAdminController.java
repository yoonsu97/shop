package com.furniture.shop.member.controller;

import com.furniture.shop.member.dto.response.MemberResponseDto;
import com.furniture.shop.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/members")
@RequiredArgsConstructor
public class MemberAdminController {

    private final MemberService memberService;

    @GetMapping
    public String memberList(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String role,
                             Model model,  @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<MemberResponseDto> members = memberService.getAdminMemberList(keyword, role, pageable);

        model.addAttribute("members", members);
        model.addAttribute("keyword", keyword);  // 검색 유지
        model.addAttribute("role", role);        // 필터 유지
        return "member/admin-list";
    }

    @GetMapping("/{id}")
    public String memberDetail(@PathVariable Long id, Model model) {
        model.addAttribute("member", memberService.getMemberDetail(id));
        return "member/admin-detail";
    }

    @PostMapping("/{id}/delete")
    public String deleteMember(@PathVariable Long id,
                               RedirectAttributes redirectAttributes) {

        try {
            memberService.adminDeleteMember(id);
            redirectAttributes.addFlashAttribute("success", "회원이 탈퇴 처리되었습니다.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/members";
    }

    @PostMapping("/{id}/restore")
    public String restoreMember(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {

        memberService.restoreMember(id);
        redirectAttributes.addFlashAttribute("success", "회원이 복구되었습니다.");
        return "redirect:/admin/members";
    }

}
