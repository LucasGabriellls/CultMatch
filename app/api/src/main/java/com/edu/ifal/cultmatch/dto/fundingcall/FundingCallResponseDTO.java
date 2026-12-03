package com.edu.ifal.cultmatch.dto.fundingcall;

import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.enums.LegalNature;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record FundingCallResponseDTO(
        Long id,
        String title,
        FundingSphere sphere,
        String state,
        String city,
        String artisticArea,
        LocalDate registrationDeadline,
        BigDecimal financialCeiling,
        String officialLink,
        FundingCallStatus status,
        boolean open,
        Set<LegalNature> acceptedLegalNatures,
        int minimumExperienceYears,
        Set<String> allowedCnaes
) {
}