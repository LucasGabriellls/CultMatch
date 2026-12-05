package com.edu.ifal.cultmatch.entity.criterion;

import com.edu.ifal.cultmatch.entity.Proponent;

public class ExperienceTimeCriterion implements EligibilityCriterion {

    private final int minimumYears;

    public ExperienceTimeCriterion(int minimumYears) {
        this.minimumYears = minimumYears;
    }

    @Override
    public boolean evaluate(Proponent proponent) {
        return proponent != null && proponent.getYearsOfExperience() >= minimumYears;
    }

    @Override
    public String getDescription() {
        return "Tempo mínimo de atuação: " + minimumYears + " ano(s)";
    }
}
