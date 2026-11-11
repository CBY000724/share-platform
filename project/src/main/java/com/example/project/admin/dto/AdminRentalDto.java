package com.example.project.admin.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.time.LocalDateTime;

@Getter
@RequiredArgsConstructor
public class AdminRentalDto {
    private final Long id;
    private final String username;
    private final String memberName;
    private final Long itemId;
    private final String itemTitle;
    private final LocalDateTime rentalStartDate;
    private final LocalDateTime rentalEndDate;
    private final String status;

}
