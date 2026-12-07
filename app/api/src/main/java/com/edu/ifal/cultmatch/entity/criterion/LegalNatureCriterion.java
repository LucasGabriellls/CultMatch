package com.edu.ifal.cultmatch.entity.criterion;

import com.edu.ifal.cultmatch.entity.Proponent;
import com.edu.ifal.cultmatch.enums.LegalNature;

import java.util.Set;

public class LegalNatureCriterion implements EligibilityCriterion {

    private final Set<LegalNature> acceptedLegalNatures;

    public LegalNatureCriterion(Set<LegalNature> acceptedLegalNatures) {
        if (acceptedLegalNatures == null || acceptedLegalNatures.isEmpty()) {
            throw new IllegalArgumentException("Must have at least one accepted legal entity type.");
        }
        if (acceptedLegalNatures.contains(null)) {
            throw new IllegalArgumentException("Accepted legal nature cannot contain null.");
        }
        this.acceptedLegalNatures = Set.copyOf(acceptedLegalNatures);
    }

    @Override
    public CriterionResult evaluate(Proponent proponent) {
        if (proponent == null) {
            return new CriterionResult("Natureza Jurídica", false,
                    "Edital exige: " + acceptedLegalNatures + ", mas seu perfil é nulo.",
                    "Formalize-se como MEI ou Associação cultural conforme exigido pelo edital antes da inscrição.");
        }
        if (acceptedLegalNatures.contains(proponent.getLegalNature())) {
            return new CriterionResult("Natureza Jurídica", true,
                    "Natureza jurídica compatível (" + proponent.getLegalNature() + ").", null);
        }
        return new CriterionResult("Natureza Jurídica", false,
                "Edital exige: " + acceptedLegalNatures + ", mas seu perfil é " + proponent.getLegalNature() + ".",
                "Formalize-se como MEI ou Associação cultural conforme exigido pelo edital antes da inscrição.");
    }

    @Override
    public String getDescription() {
        return "Natureza jurídica aceita: " + acceptedLegalNatures;
    }
}
