package com.edu.ifal.cultmatch.dto.auth;

import com.edu.ifal.cultmatch.enums.UserRole;

import java.util.UUID;

public record AuthResponseDTO(
        String token,
        UUID userId,
        String email,
        UserRole role,
        Long proponentId
) {
}
