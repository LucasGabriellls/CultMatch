package com.edu.ifal.cultmatch.dto.auth;

import com.edu.ifal.cultmatch.dto.proponent.ProponentRequestDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(
        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(min = 6)
        String password,

        @NotNull
        @Valid
        ProponentRequestDTO proponent
) {
}
