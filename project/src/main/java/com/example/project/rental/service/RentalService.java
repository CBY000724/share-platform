package com.example.project.rental.service;

import com.example.project.rental.dto.RentalRequestDto;
import com.example.project.rental.repository.RentalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class RentalService {

    @Autowired
    private RentalRepository rentalRepository;

    public void saveRentalRequest(RentalRequestDto request) {
    }

    public ArrayList<RentalRequestDto> getAllRentalIds() {
        rentalRepository.findAll();
    }
}
