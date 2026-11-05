package com.example.project.rental.repository;

import com.example.project.rental.entity.RentalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RentalRepository extends JpaRepository<RentalEntity,Long> {

    List<RentalEntity> findByMemberIdAndRentalStatus(Long memberId, String rentalStatus);

    List<RentalEntity> findByMemberIdAndRentalStatusIn(Long memberId, List<String> rentalStatus);
}
