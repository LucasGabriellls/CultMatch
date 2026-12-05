package com.edu.ifal.cultmatch.entity.criterion;

import java.util.List;

public record EligibilityEvaluation(
        boolean eligible,
        List<String> metCriteria,
        List<String> failedCriteria
) {
}
