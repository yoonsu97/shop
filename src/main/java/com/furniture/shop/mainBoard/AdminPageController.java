package com.furniture.shop.mainBoard;

import com.furniture.shop.visitor.entity.Visitor;
import com.furniture.shop.visitor.service.VisitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;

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

        // 🔥 방문자 그래프
        model.addAttribute("visitorLabels", dashboardService.getLast7DaysLabels());
        model.addAttribute("visitorCounts",
                dashboardService.getLast7DaysVisitors()
                        .stream().map(v -> v.getCount().intValue()).toList());

        // 🔥 매출 그래프
        model.addAttribute("salesLabels", dashboardService.getLast7DaysLabels());
        model.addAttribute("salesAmounts", dashboardService.getLast7DaysSales());

        // 🔥 주문 상태 비율
        var stats = dashboardService.getOrderStatusStats();
        model.addAttribute("orderStatusLabels", stats.keySet());
        model.addAttribute("orderStatusCounts", stats.values());

        return "adminMain";
    }
}
