package com.edu.ifal.cultmatch.dto.fundingCall;

import com.edu.ifal.cultmatch.enums.FundingSphere;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FundingCallRequestDTO(
        String title,
        FundingSphere fundingSphere,
        String state,
        String city,
        String artisticArea,
        LocalDate registrationDeadline,
        BigDecimal financialCeiling,
        String officialLink
) {
}
