package com.edu.ifal.cultmatch.entity.criterion;

import com.edu.ifal.cultmatch.entity.Proponent;

public interface EligibilityCriterion {

    CriterionResult evaluate(Proponent proponent);

    String getDescription();
}
