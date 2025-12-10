package com.furniture.shop.mainBoard;

import com.furniture.shop.visitor.service.VisitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminPageController {

    private final AdminDashboardService dashboardService;

    @GetMapping
    public String dashboard(Model model) {

        model.addAttribute("todayVisitors", dashboardService.getTodayVisitorCount());
        model.addAttribute("todayOrderCount", dashboardService.getTodayOrderCount());
        model.addAttribute("totalMemberCount", dashboardService.getTotalMemberCount());
        model.addAttribute("pendingDelivery", dashboardService.getPendingDeliveryCount());

        return "adminMain";
    }
}
