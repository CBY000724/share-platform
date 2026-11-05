package com.example.project.admin.dto;

import lombok.Getter;
import java.time.LocalDateTime;

@Getter
public class AdminMemberDto {
    private final Long id;
    private final String username;
    private final String name;
    private final String email;
    private final String role;
    private final LocalDateTime joinedAt;

    public AdminMemberDto(Long id, String username, String name, String email, String role, LocalDateTime joinedAt) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.email = email;
        this.role = role;
        this.joinedAt = joinedAt;
    }
}
