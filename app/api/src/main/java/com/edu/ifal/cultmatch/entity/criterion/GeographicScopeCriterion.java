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
    public boolean evaluate(Proponent proponent) {
        if (proponent == null) {
            return false;
        }

        boolean stateMatches = (state == null || state.equalsIgnoreCase(proponent.getState()));
        boolean cityMatches = (city == null || city.equalsIgnoreCase(proponent.getCity()));

        return stateMatches && cityMatches;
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
