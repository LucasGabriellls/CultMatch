package com.edu.ifal.cultmatch.entity.criterion;

import java.util.List;

public record EligibilityEvaluation(
        boolean eligible,
        List<CriterionResult> results
) {
    public List<String> metCriteria() {
        return results.stream()
                .filter(CriterionResult::met)
                .map(CriterionResult::reason)
                .toList();
    }

    public List<String> failedCriteria() {
        return results.stream()
                .filter(result -> !result.met())
                .map(CriterionResult::reason)
                .toList();
    }

    public List<String> suggestions() {
        return results.stream()
                .filter(result -> !result.met())
                .map(CriterionResult::suggestion)
                .filter(suggestion -> suggestion != null)
                .toList();
    }
}
