package com.edu.ifal.cultmatch.entity.criterion;

import com.edu.ifal.cultmatch.entity.Proponent;

public class GeographicScopeCriterion implements EligibilityCriterion {

    private final String state;
    private final String city;

    public GeographicScopeCriterion(String state, String city) {
        this.state = state;
        this.city = city;
    }

    @Override
    public CriterionResult evaluate(Proponent proponent) {
        boolean matches = proponent != null
                && (state == null || state.equalsIgnoreCase(proponent.getState()))
                && (city == null || city.equalsIgnoreCase(proponent.getCity()));
        if (matches) {
            return new CriterionResult("Abrangência Geográfica", true,
                    "Localização compatível com a abrangência do edital.", null);
        }
        return new CriterionResult("Abrangência Geográfica", false,
                "Edital restrito à abrangência: " + getDescription() + ".",
                "Verifique se você possui atuação/domicílio comprovado no território exigido ou busque editais da sua esfera local.");
    }

    @Override
    public String getDescription() {
        if (state == null && city == null) {
            return "Abrangência nacional";
        }
        if (city == null) {
            return "Abrangência estadual: " + state;
        }
        return "Abrangência municipal: " + city + "/" + state;
    }
}
