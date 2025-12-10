package com.furniture.shop.visitor.service;

import com.furniture.shop.visitor.repository.VisitorRepository;
import com.furniture.shop.visitor.entity.Visitor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class VisitorService {

    private final VisitorRepository visitorRepository;

    @Transactional
    public void addVisit() {
        LocalDate today = LocalDate.now();

        Visitor visitor = visitorRepository.findByVisitDate(today)
                .orElseGet(() -> new Visitor(today, 0));

        visitor.increase();
        visitorRepository.save(visitor);
    }

    public int getTodayVisitorCount() {
        return visitorRepository.findByVisitDate(LocalDate.now())
                .map(Visitor::getCount)
                .orElse(0);
    }
}
