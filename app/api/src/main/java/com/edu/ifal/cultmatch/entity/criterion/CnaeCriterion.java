package com.edu.ifal.cultmatch.entity.criterion;

import com.edu.ifal.cultmatch.entity.Proponent;

import java.util.List;

public class CnaeCriterion implements EligibilityCriterion {

    private final List<String> allowedCnaes;

    public CnaeCriterion(List<String> allowedCnaes) {
        this.allowedCnaes = allowedCnaes;
    }

    @Override
    public boolean evaluate(Proponent proponent) {
        if (proponent == null) {
            return false;
        }

        if (allowedCnaes == null || allowedCnaes.isEmpty()) {
            return true;
        }

        return allowedCnaes.stream().anyMatch(proponent.getCnaes()::contains);
    }

    @Override
    public String getDescription() {
        return "Allowed CNAEs: " + allowedCnaes;
    }
}
