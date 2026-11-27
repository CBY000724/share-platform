package com.example.project.payment.repository;

import com.example.project.payment.entity.RentalPayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalPaymentRepository extends JpaRepository<RentalPayment, Long> {
    boolean existsByRentalIdAndPaymentKeyIsNotNull(Long rentalId);
}
