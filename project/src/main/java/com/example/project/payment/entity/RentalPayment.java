package com.example.project.payment.entity;

import com.example.project.rental.entity.RentalEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RentalPayment {
    public static final int MIN_CARD_AMOUNT = 100;

    @Id
    @Column(name = "rental_id")
    private Long rentalId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rental_id")
    private RentalEntity rental;

    @Column(nullable = false, unique = true, length = 64)
    private String orderId;

    @Column(nullable = false)
    private int amount;

    @Column(length = 200)
    private String paymentKey;

    private LocalDateTime paidAt;

    public RentalPayment(RentalEntity rental, int amount) {
        this.rental = rental;
        this.amount = amount;
        this.orderId = UUID.randomUUID().toString();
    }

    public void authorize(String paymentKey) {
        this.paymentKey = paymentKey;
    }

    public void retryWithNewOrder() {
        this.paymentKey = null;
        this.orderId = UUID.randomUUID().toString();
    }

    public void complete() {
        this.paidAt = LocalDateTime.now();
        rental.updateRentalStatus("대여중");
    }
}
