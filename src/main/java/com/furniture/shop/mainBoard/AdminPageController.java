package com.furniture.shop.mainBoard;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminPageController {

    @GetMapping
    public String dashboard(Model model) {
        // 대시보드에 들어갈 간단한 통계(원하면 서비스 연결 가능)
        model.addAttribute("todayOrderCount", 0);
        model.addAttribute("totalMemberCount", 0);
        model.addAttribute("pendingDelivery", 0);

        return "adminMain";
    }
}
