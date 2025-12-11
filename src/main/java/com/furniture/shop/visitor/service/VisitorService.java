package com.furniture.shop.visitor.service;

import com.furniture.shop.visitor.repository.VisitorRepository;
import com.furniture.shop.visitor.entity.Visitor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class VisitorService {

    private final VisitorRepository visitorRepository;

    @Transactional
    public void addVisit() {
        LocalDate today = LocalDate.now();

        Visitor visitor = visitorRepository.findByVisitDate(today)
                .orElseGet(() -> new Visitor(today, 0L));

        visitor.increaseCount();
        visitorRepository.save(visitor);
    }

//    public int getTodayVisitorCount() {
//        return visitorRepository.findByVisitDate(LocalDate.now())
//                .map(Visitor::getCount)
//                .orElse(0);
//    }
    // 총 방문자 수 누적
    @Transactional
    public void increaseVisitorCount() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        // 오늘 날짜 row 찾기
        Visitor visitor = visitorRepository.findByVisitDate(today)
                .orElseGet(() -> visitorRepository.save(
                        new Visitor(today, 0L)
                ));
        // 카운트 증가
        visitor.increaseCount();
        visitorRepository.save(visitor);
    }
}
