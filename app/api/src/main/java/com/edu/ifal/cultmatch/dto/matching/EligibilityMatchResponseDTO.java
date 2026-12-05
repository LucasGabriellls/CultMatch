package com.edu.ifal.cultmatch.dto.matching;

import com.edu.ifal.cultmatch.entity.criterion.CriterionResult;
import com.edu.ifal.cultmatch.enums.FundingSphere;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record EligibilityMatchResponseDTO(
        Long fundingCallId,
        String title,
        FundingSphere sphere,
        String state,
        String city,
        String artisticArea,
        LocalDate registrationDeadline,
        BigDecimal financialCeiling,
        String officialLink,
        boolean eligible,
        List<String> metCriteria,
        List<String> failedCriteria,
        List<String> suggestions,
        List<CriterionResult> criteriaResults
) {
}
