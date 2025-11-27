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
    @JoinColumn(name = "order_id", nullable = false)  //주로 주문을 보고 배송관련조회를 하지 배송에서 주문내역을 보편적으로 검색하지않으니까 단방향
    private Orders orders;

    @Embedded
    private Address address;

    @Column(nullable = false, length = 100)
    private String receiverName;

    @Column(nullable = false, length = 20)
    private String receiverPhone;

    @Column(unique = true, length = 255)
    private String trackingNumber;

    @Column(length = 100)
    private String carrier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status = DeliveryStatus.PREPARING;

    public Delivery(Orders orders, Address address, String receiverName, String receiverPhone) {
        this.orders = orders;
        this.address = address;
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
    }

    public void markAsShipped(String trackingNumber, String carrier) {    //배송중이라고 상태변경들어갈때
        this.status = DeliveryStatus.SHIPPING;
        this.trackingNumber = trackingNumber;
        this.carrier = carrier;
    }

    public void markAsDelivered() {
        this.status = DeliveryStatus.DELIVERED;  //완료
    }

//    public void setOrder(Orders orders) {                               //단방향 매핑이라 딱히 필요 x
//        this.orders = orders;
//    }
}
