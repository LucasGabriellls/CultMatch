package com.edu.ifal.cultmatch.entity;

import com.edu.ifal.cultmatch.enums.LegalNature;
import com.edu.ifal.cultmatch.exception.BusinessRuleException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import lombok.Getter;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
public class Proponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LegalNature legalNature;

    @Column(unique = true, nullable = false)
    private String document;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String artisticArea;

    @Column(nullable = false)
    private Integer experienceYears = 0;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "proponent_cnaes", joinColumns = @JoinColumn(name = "proponent_id"))
    @Column(name = "cnae", nullable = false)
    private Set<String> cnaes = new HashSet<>();

    protected Proponent() {
    }

    private Proponent(String name, LegalNature legalNature, String document, String state,
                      String city, String artisticArea, Integer experienceYears, Set<String> cnaes) {
        applyAndValidate(name, legalNature, document, state, city, artisticArea,
                experienceYears, cnaes);
    }

    public static Proponent create(String name, LegalNature legalNature, String document,
                                   String state, String city, String artisticArea,
                                   Integer experienceYears, Set<String> cnaes) {
        return new Proponent(name, legalNature, document, state, city, artisticArea,
                experienceYears, cnaes);
    }

    public static Proponent create(String name, LegalNature legalNature, String document,
                                   String state, String city, String artisticArea,
                                   Set<String> cnaes) {
        return create(name, legalNature, document, state, city, artisticArea, 0, cnaes);
    }

    public static Proponent create(String name, LegalNature legalNature, String document,
                                   String state, String city, String artisticArea,
                                   Set<String> cnaes, Integer experienceYears) {
        return create(name, legalNature, document, state, city, artisticArea,
                experienceYears, cnaes);
    }

    public void update(String name, LegalNature legalNature, String document, String state,
                       String city, String artisticArea, Integer experienceYears, Set<String> cnaes) {
        applyAndValidate(name, legalNature, document, state, city, artisticArea,
                experienceYears, cnaes);
    }

    private void applyAndValidate(String name, LegalNature legalNature, String document,
                                  String state, String city, String artisticArea,
                                  Integer experienceYears, Set<String> cnaes) {
        validateNotBlank(name, "O nome do proponente é obrigatório.");
        validateNotBlank(state, "O estado é obrigatório.");
        validateNotBlank(city, "A cidade é obrigatória.");
        validateNotBlank(artisticArea, "A área artística é obrigatória.");

        if (legalNature == null) {
            throw new BusinessRuleException("A natureza jurídica é obrigatória.");
        }

        String normalizedState = state.trim().toUpperCase();
        if (normalizedState.length() != 2) {
            throw new BusinessRuleException("O estado deve conter exatamente 2 letras.");
        }

        String normalizedDocument = document == null ? "" : document.replaceAll("\\D", "");
        if (legalNature == LegalNature.PESSOA_FISICA) {
            if (normalizedDocument.length() != 11) {
                throw new BusinessRuleException("CPF inválido para a natureza jurídica.");
            }
        } else if (legalNature == LegalNature.MEI || legalNature == LegalNature.ASSOCIACAO) {
            if (normalizedDocument.length() != 14) {
                throw new BusinessRuleException("CNPJ inválido para a natureza jurídica.");
            }
        }

        int normalizedExperience = experienceYears == null ? 0 : experienceYears;
        if (normalizedExperience < 0) {
            throw new BusinessRuleException("O tempo de atuação não pode ser negativo.");
        }

        Set<String> normalizedCnaes = new HashSet<>();
        if (cnaes != null) {
            for (String cnae : cnaes) {
                if (cnae == null || cnae.isBlank()) {
                    continue;
                }
                String normalized = cnae.replaceAll("\\D", "");
                if (normalized.isEmpty()) {
                    throw new BusinessRuleException("Código CNAE inválido.");
                }
                normalizedCnaes.add(normalized);
            }
        }

        if (legalNature != LegalNature.PESSOA_FISICA && normalizedCnaes.isEmpty()) {
            throw new BusinessRuleException("Informe ao menos um CNAE para MEI ou Associação.");
        }

        this.name = name.trim();
        this.legalNature = legalNature;
        this.document = normalizedDocument;
        this.state = normalizedState;
        this.city = city.trim();
        this.artisticArea = artisticArea.trim();
        this.experienceYears = normalizedExperience;
        this.cnaes = normalizedCnaes;
    }

    private static void validateNotBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(message);
        }
    }

    public Set<String> getCnaes() {
        return Collections.unmodifiableSet(cnaes);
    }

    public int getYearsOfExperience() {
        return experienceYears;
    }

    public String getMainCnae() {
        return cnaes.isEmpty() ? null : cnaes.iterator().next();
    }
}
