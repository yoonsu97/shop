package com.furniture.shop.mainBoard;

import com.furniture.shop.member.repository.MemberRepository;
import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.repository.OrderRepository;
import com.furniture.shop.visitor.repository.VisitorRepository;
import com.furniture.shop.visitor.entity.Visitor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final OrderRepository orderRepository;
    private final MemberRepository memberRepository;
    private final VisitorRepository visitorRepository;


    // 오늘 주문 수
    public int getTodayOrderCount() {
        LocalDate today = LocalDate.now();

        LocalDateTime start = today.atStartOfDay();         // 2025-12-10 00:00:00
        LocalDateTime end = today.atTime(LocalTime.MAX);    // 2025-12-10 23:59:59.999999

        return orderRepository.countByOrderDateBetween(start, end);
    }

    // 총 회원 수
    public long getTotalMemberCount() {
        return memberRepository.count();
    }

    public int getTodayVisitorCount() {
        return visitorRepository.findByVisitDate(LocalDate.now())
                .map(Visitor::getCount)
                .orElse(0L).intValue();
    }

//    /* 🔥 최근 7일 방문자 */
//    public List<Visitor> getLast7DaysVisitors() {
//        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
//        return visitorRepository.findByVisitDateBetween(today.minusDays(6), today);
//    }
    /* 🔥 최근 7일 방문자 수 (정확히 날짜순으로 배열 생성) */
    public List<Integer> getLast7DaysVisitorCounts() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        List<Integer> counts = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);

            int count = visitorRepository.findByVisitDate(date)
                    .map(Visitor::getCount)
                    .orElse(0L)
                    .intValue();

            counts.add(count);
        }

        return counts;
    }
    /* 🔥 최근 7일 매출 리스트 (일별 매출) */
    public List<Integer> getLast7DaysSales() {
        LocalDate today = LocalDate.now();
        List<Integer> salesList = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            Integer daily = orderRepository.getSalesBetween(
                    d.atStartOfDay(),
                    d.atTime(LocalTime.MAX)
            );
            salesList.add(daily);
        }

        return salesList;
    }

    /* 🔥 주문 상태별 비율 */
    public Map<String, Long> getOrderStatusStats() {
        Map<String, Long> map = new LinkedHashMap<>();

        for (Object[] row : orderRepository.countGroupByStatus()) {
            OrderStatus status = (OrderStatus) row[0];
            Long count = (Long) row[1];
            map.put(status.name(), count);
        }

        return map;
    }

    /* 날짜 라벨 */
    public List<String> getLast7DaysLabels() {
        List<String> labels = new ArrayList<>();
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            labels.add(date.format(DateTimeFormatter.ofPattern("MM-dd"))); // 🔥 월-일 형식
        }
        return labels;
    }
}
