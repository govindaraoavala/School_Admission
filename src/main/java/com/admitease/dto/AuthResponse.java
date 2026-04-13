package com.admitease.dto;

import com.admitease.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class AuthResponse {
    private String token;
    @Builder.Default
    private String type = "Bearer";
    private UUID userId;
    private String name;
    private String email;
    private Role role;
    private UUID schoolId;
    private String schoolName;
}
