package com.edu.ifal.cultmatch.dto.proponent;

import com.edu.ifal.cultmatch.enums.LegalNature;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.Set;

public record ProponentRequestDTO(
        @NotBlank
        String name,

        @NotNull
        LegalNature legalNature,

        @NotBlank
        String document,

        @NotBlank
        String state,

        @NotBlank
        String city,

        @NotBlank
        String artisticArea,

        @PositiveOrZero
        Integer experienceYears,

        Set<String> cnaes
) {
}
