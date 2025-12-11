package com.furniture.shop.visitor.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor
public class Visitor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate visitDate;

    @Column(nullable = false)
    private Long  count;

    public Visitor(LocalDate visitDate, Long  count) {
        this.visitDate = visitDate;
        this.count = count;
    }

    public void increaseCount() {
        this.count++;
    }
}
