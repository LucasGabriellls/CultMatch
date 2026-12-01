package com.edu.ifal.cultmatch.entity.criterion;

import com.edu.ifal.cultmatch.entity.Proponent;

public interface EligibilityCriterion {

    boolean evaluate(Proponent proponent);

    String getDescription();
}
