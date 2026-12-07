package com.edu.ifal.cultmatch.entity.criterion;

public record CriterionResult(
        String criterionName,
        boolean met,
        String reason,
        String suggestion
) {
}
