package com.furniture.shop.visitor.repository;

import com.furniture.shop.visitor.entity.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface VisitorRepository extends JpaRepository<Visitor, Long> {

    Optional<Visitor> findByVisitDate(LocalDate date);
}
