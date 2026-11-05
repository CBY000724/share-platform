package com.example.project.admin.dto;

import lombok.Getter;
import java.time.LocalDateTime;

@Getter
public class AdminRentalDto {
    private final Long id;
    private final String username;
    private final String memberName;
    private final Long itemId;
    private final String itemTitle;
    private final LocalDateTime rentalStartDate;
    private final LocalDateTime rentalEndDate;
    private final String status;

    public AdminRentalDto(Long id, String username, String memberName, Long itemId, String itemTitle,
                          LocalDateTime rentalStartDate, LocalDateTime rentalEndDate, String status) {
        this.id = id;
        this.username = username;
        this.memberName = memberName;
        this.itemId = itemId;
        this.itemTitle = itemTitle;
        this.rentalStartDate = rentalStartDate;
        this.rentalEndDate = rentalEndDate;
        this.status = status;
    }
}
