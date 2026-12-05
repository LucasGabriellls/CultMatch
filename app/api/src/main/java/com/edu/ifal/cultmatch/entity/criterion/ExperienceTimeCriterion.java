package com.edu.ifal.cultmatch.entity.criterion;

import com.edu.ifal.cultmatch.entity.Proponent;

public class ExperienceTimeCriterion implements EligibilityCriterion {

    private final int minimumYears;

    public ExperienceTimeCriterion(int minimumYears) {
        this.minimumYears = minimumYears;
    }

    @Override
    public CriterionResult evaluate(Proponent proponent) {
        if (proponent != null && proponent.getYearsOfExperience() >= minimumYears) {
            return new CriterionResult("Tempo de Atuação", true,
                    "Tempo mínimo de " + minimumYears + " ano(s) atendido.", null);
        }
        int experience = proponent == null ? 0 : proponent.getYearsOfExperience();
        return new CriterionResult("Tempo de Atuação", false,
                "Edital exige no mínimo " + minimumYears + " ano(s) de atuação (seu perfil possui " + experience + ").",
                "Reúna portfólio, clipping, declarações ou contratos anteriores que comprovem pelo menos " + minimumYears + " ano(s) de atuação cultural.");
    }

    @Override
    public String getDescription() {
        return "Tempo mínimo de atuação: " + minimumYears + " ano(s)";
    }
}
