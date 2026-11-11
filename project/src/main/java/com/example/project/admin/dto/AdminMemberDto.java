package com.example.project.admin.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.time.LocalDateTime;

@Getter
@RequiredArgsConstructor
public class AdminMemberDto {
    private final Long id;
    private final String username;
    private final String name;
    private final String email;
    private final String role;
    private final LocalDateTime joinedAt;
    private final boolean suspended;
    private final boolean permanentlySuspended;
    private final LocalDateTime suspendedUntil;
    private final String suspensionReason;

}
