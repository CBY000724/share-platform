package com.example.project.rental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "rental")
public class RentalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long itemId; // 대여한 상품 ID

    @Column(nullable = false)
    private Long memberId; // 대여한 회원 ID

    @Column(nullable = false)
    private LocalDateTime rentalDate; // 대여 일시

    private LocalDateTime returnDate; // 반납 일시

    @Column(nullable = false, length = 20)
    private String status; // 대여 상태 (예: RENTED, RETURNED)

    // 기본 생성자 (JPA 필수)
    public RentalEntity() {
    }

    // 생성자
    public RentalEntity(Long itemId, Long memberId, LocalDateTime rentalDate, String status) {
        this.itemId = itemId;
        this.memberId = memberId;
        this.rentalDate = rentalDate;
        this.status = status;
    }

    // Getter & Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public LocalDateTime getRentalDate() {
        return rentalDate;
    }

    public void setRentalDate(LocalDateTime rentalDate) {
        this.rentalDate = rentalDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}