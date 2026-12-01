package com.edu.ifal.cultmatch.dto.fundingCall;

import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;

import java.time.LocalDate;

public record FundingCallResponseDTO(
        Long id,
        String title,
        FundingSphere fundingSphere,
        String city,
        String artisticArea,
        LocalDate registrationDeadline,
        FundingCallStatus status,
        String officialLink
) {
}