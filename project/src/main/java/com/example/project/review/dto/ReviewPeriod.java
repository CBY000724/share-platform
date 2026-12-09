package com.example.project.review.dto;

import java.time.LocalDateTime;

public enum ReviewPeriod {
    ALL,
    DAYS_30,
    MONTHS_6;

    public LocalDateTime cutoff(LocalDateTime now) {
        return switch (this) {
            case ALL -> null;
            case DAYS_30 -> now.minusDays(30);
            case MONTHS_6 -> now.minusMonths(6);
        };
    }
}
