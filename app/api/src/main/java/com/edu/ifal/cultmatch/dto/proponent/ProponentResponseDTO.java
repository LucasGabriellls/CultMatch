package com.edu.ifal.cultmatch.dto.proponent;

import com.edu.ifal.cultmatch.enums.LegalNature;

import java.util.Set;

public record ProponentResponseDTO(
        Long id,
        String name,
        LegalNature legalNature,
        String document,
        String state,
        String city,
        String artisticArea,
        Integer experienceYears,
        Set<String> cnaes
) {
}
