package com.edu.ifal.cultmatch.entity.criterion;

import com.edu.ifal.cultmatch.entity.Proponent;

import java.util.Set;

public class CnaeCriterion implements EligibilityCriterion {

    private final Set<String> allowedCnaes;

    public CnaeCriterion(Set<String> allowedCnaes) {
        this.allowedCnaes = allowedCnaes == null ? null : Set.copyOf(allowedCnaes);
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
        return "CNAEs permitidos: " + allowedCnaes;
    }
}
