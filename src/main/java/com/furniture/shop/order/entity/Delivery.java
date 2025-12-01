package com.furniture.shop.order.entity;

import com.furniture.shop.global.common.entity.BaseTimeEntity;
import com.furniture.shop.global.vo.Address;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Delivery extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Orders order;

    @Column(unique = true, length = 255)
    private String trackingNumber;

    @Column(length = 100)
    private String carrier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status = DeliveryStatus.PREPARING;

    public Delivery(Orders order) {
        this.order = order;

        order.setDelivery(this);
    }



    public void markAsShipped(String trackingNumber, String carrier) {
        this.status = DeliveryStatus.SHIPPING;
        this.trackingNumber = trackingNumber;
        this.carrier = carrier;
    }

    public void markAsDelivered() {
        this.status = DeliveryStatus.DELIVERED;
    }
//    public void setOrder(Orders orders) {                               //단방향 매핑이라 딱히 필요 x
//        this.orders = orders;
//    }
}
