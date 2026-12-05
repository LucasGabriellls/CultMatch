package com.edu.ifal.cultmatch.entity.criterion;

import com.edu.ifal.cultmatch.entity.Proponent;

import java.util.Set;

public class CnaeCriterion implements EligibilityCriterion {

    private final Set<String> allowedCnaes;

    public CnaeCriterion(Set<String> allowedCnaes) {
        this.allowedCnaes = allowedCnaes == null ? null : Set.copyOf(allowedCnaes);
    }

    @Override
    public CriterionResult evaluate(Proponent proponent) {
        if (allowedCnaes == null || allowedCnaes.isEmpty()) {
            return new CriterionResult("CNAE Cultural", true,
                    "Edital sem restrição de CNAE.", null);
        }
        if (proponent != null && allowedCnaes.stream().anyMatch(proponent.getCnaes()::contains)) {
            return new CriterionResult("CNAE Cultural", true,
                    "CNAE compatível com o edital.", null);
        }
        return new CriterionResult("CNAE Cultural", false,
                "Nenhum dos seus CNAEs está entre os permitidos: " + allowedCnaes + ".",
                "Atualize seu cadastro CNPJ/MEI incluindo um dos CNAEs culturais exigidos (" + allowedCnaes + ") no Portal do Empreendedor ou Receita Federal.");
    }

    @Override
    public String getDescription() {
        return "CNAEs permitidos: " + allowedCnaes;
    }
}
