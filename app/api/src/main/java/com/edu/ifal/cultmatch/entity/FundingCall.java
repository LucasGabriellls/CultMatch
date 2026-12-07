package com.edu.ifal.cultmatch.entity;

import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.enums.LegalNature;
import com.edu.ifal.cultmatch.exception.BusinessRuleException;
import com.edu.ifal.cultmatch.entity.criterion.CnaeCriterion;
import com.edu.ifal.cultmatch.entity.criterion.CriterionResult;
import com.edu.ifal.cultmatch.entity.criterion.EligibilityCriterion;
import com.edu.ifal.cultmatch.entity.criterion.EligibilityEvaluation;
import com.edu.ifal.cultmatch.entity.criterion.ExperienceTimeCriterion;
import com.edu.ifal.cultmatch.entity.criterion.GeographicScopeCriterion;
import com.edu.ifal.cultmatch.entity.criterion.LegalNatureCriterion;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
public class FundingCall {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter
    private Long id;

    private String title;

    @Enumerated(EnumType.STRING)
    private FundingSphere sphere;

    private String state;
    private String city;
    private String artisticArea;
    private LocalDate registrationDeadline;
    private BigDecimal financialCeiling;
    private String officialLink;

    @Enumerated(EnumType.STRING)
    private FundingCallStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "funding_call_accepted_legal_natures", joinColumns = @JoinColumn(name = "funding_call_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "legal_nature", nullable = false)
    private Set<LegalNature> acceptedLegalNatures = new HashSet<>();

    @Column(nullable = false)
    private Integer minimumExperienceYears = 0;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "funding_call_allowed_cnaes", joinColumns = @JoinColumn(name = "funding_call_id"))
    @Column(name = "cnae", nullable = false)
    private Set<String> allowedCnaes = new HashSet<>();

    protected FundingCall() {
    }

    private FundingCall(String title, FundingSphere sphere, String state, String city,
                        String artisticArea, LocalDate registrationDeadline,
                        BigDecimal financialCeiling, String officialLink,
                        Set<LegalNature> acceptedLegalNatures, Integer minimumExperienceYears,
                        Set<String> allowedCnaes, LocalDate today) {
        applyAndValidate(title, sphere, state, city, artisticArea, registrationDeadline,
                financialCeiling, officialLink, acceptedLegalNatures, minimumExperienceYears,
                allowedCnaes, today);
    }

    public static FundingCall create(String title, FundingSphere sphere, String state, String city,
                                     String artisticArea, LocalDate registrationDeadline,
                                     BigDecimal financialCeiling, String officialLink, LocalDate today) {
        return create(title, sphere, state, city, artisticArea, registrationDeadline,
                financialCeiling, officialLink, Set.of(LegalNature.PESSOA_FISICA), 0, Set.of(), today);
    }

    public static FundingCall create(String title, FundingSphere sphere, String state, String city,
                                     String artisticArea, LocalDate registrationDeadline,
                                     BigDecimal financialCeiling, String officialLink,
                                     Set<LegalNature> acceptedLegalNatures,
                                     Integer minimumExperienceYears, Set<String> allowedCnaes,
                                     LocalDate today) {
        return new FundingCall(title, sphere, state, city, artisticArea, registrationDeadline,
                financialCeiling, officialLink, acceptedLegalNatures, minimumExperienceYears,
                allowedCnaes, today);
    }

    private void applyAndValidate(String title, FundingSphere sphere, String state, String city,
                                  String artisticArea, LocalDate registrationDeadline,
                                  BigDecimal financialCeiling, String officialLink,
                                  Set<LegalNature> acceptedLegalNatures,
                                  Integer minimumExperienceYears, Set<String> allowedCnaes,
                                  LocalDate today) {
        validateNotBlank(title, "O título do edital é obrigatório.");
        validateNotBlank(artisticArea, "A área artística é obrigatória.");
        validateNotBlank(officialLink, "O link oficial é obrigatório.");

        validateNotNull(sphere, "A esfera do edital é obrigatória.");
        validateNotNull(registrationDeadline, "O prazo de inscrição é obrigatório.");
        validateTodayNotNull(today, "A data atual é obrigatória.");
        validateNotNull(financialCeiling, "O teto financeiro é obrigatório.");

        if (registrationDeadline.isBefore(today)) {
            throw new BusinessRuleException("O prazo de inscrição não pode ser anterior à data atual.");
        }
        if (financialCeiling.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("O teto financeiro deve ser maior que zero.");
        }

        if (acceptedLegalNatures == null || acceptedLegalNatures.isEmpty()) {
            throw new BusinessRuleException("Informe ao menos uma natureza jurídica aceita.");
        }
        for (LegalNature legalNature : acceptedLegalNatures) {
            if (legalNature == null) {
                throw new BusinessRuleException("Informe ao menos uma natureza jurídica aceita.");
            }
        }

        int experienceYears = minimumExperienceYears == null ? 0 : minimumExperienceYears;
        if (experienceYears < 0) {
            throw new BusinessRuleException("O tempo mínimo de atuação não pode ser negativo.");
        }

        Set<String> normalizedCnaes = new HashSet<>();
        if (allowedCnaes != null) {
            for (String cnae : allowedCnaes) {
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

        switch (sphere) {
            case MUNICIPAL -> {
                validateNotBlank(state, "O estado é obrigatório para editais municipais.");
                validateNotBlank(city, "A cidade é obrigatória para editais municipais.");
            }
            case ESTADUAL -> {
                validateNotBlank(state, "O estado é obrigatório para editais estaduais.");
                city = null;
            }
            case FEDERAL -> {
                state = null;
                city = null;
            }
            default -> throw new IllegalStateException("Esfera não suportada: " + sphere);
        }

        this.title = title.trim();
        this.sphere = sphere;
        this.state = state;
        this.city = city;
        this.artisticArea = artisticArea.trim();
        this.registrationDeadline = registrationDeadline;
        this.financialCeiling = financialCeiling;
        this.officialLink = officialLink.trim();
        this.acceptedLegalNatures = new HashSet<>(acceptedLegalNatures);
        this.minimumExperienceYears = experienceYears;
        this.allowedCnaes = normalizedCnaes;
        this.status = FundingCallStatus.ABERTO;
    }

    public void update(String title, FundingSphere sphere, String state, String city,
                       String artisticArea, LocalDate registrationDeadline,
                       BigDecimal financialCeiling, String officialLink, LocalDate today) {
        update(title, sphere, state, city, artisticArea, registrationDeadline,
                financialCeiling, officialLink, Set.of(LegalNature.PESSOA_FISICA), 0, Set.of(), today);
    }

    public void update(String title, FundingSphere sphere, String state, String city,
                       String artisticArea, LocalDate registrationDeadline,
                       BigDecimal financialCeiling, String officialLink,
                       Set<LegalNature> acceptedLegalNatures,
                       Integer minimumExperienceYears, Set<String> allowedCnaes,
                       LocalDate today) {
        if (this.status == FundingCallStatus.ENCERRADO) {
            throw new BusinessRuleException("Não é possível editar um edital já encerrado.");
        }
        applyAndValidate(title, sphere, state, city, artisticArea, registrationDeadline,
                financialCeiling, officialLink, acceptedLegalNatures, minimumExperienceYears,
                allowedCnaes, today);
    }

    private static void validateNotBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(message);
        }
    }

    private static void validateNotNull(Object value, String message) {
        if (value == null) {
            throw new BusinessRuleException(message);
        }
    }

    private static void validateTodayNotNull(LocalDate today, String message) {
        if (today == null) {
            throw new IllegalArgumentException(message);
        }
    }

    public Set<LegalNature> getAcceptedLegalNatures() {
        return Collections.unmodifiableSet(acceptedLegalNatures);
    }

    public Set<String> getAllowedCnaes() {
        return Collections.unmodifiableSet(allowedCnaes);
    }

    public List<EligibilityCriterion> buildEligibilityCriteria() {
        return List.of(
                new LegalNatureCriterion(this.acceptedLegalNatures),
                new ExperienceTimeCriterion(this.minimumExperienceYears),
                new GeographicScopeCriterion(this.state, this.city),
                new CnaeCriterion(this.allowedCnaes)
        );
    }

    public EligibilityEvaluation evaluateEligibility(Proponent proponent, LocalDate today) {
        if (proponent == null) {
            throw new IllegalArgumentException("O proponente é obrigatório.");
        }
        if (!isOpen(today)) {
            return new EligibilityEvaluation(false, List.of(new CriterionResult(
                    "Vigência do Edital",
                    false,
                    "Edital encerrado ou com prazo expirado.",
                    "Aguarde a abertura de novo ciclo ou busque editais vigentes.")));
        }

        List<CriterionResult> results = new ArrayList<>();
        for (EligibilityCriterion criterion : buildEligibilityCriteria()) {
            results.add(criterion.evaluate(proponent));
        }

        boolean eligible = results.stream().allMatch(CriterionResult::met);
        return new EligibilityEvaluation(eligible, List.copyOf(results));
    }

    public void close() {
        if (this.status == FundingCallStatus.ENCERRADO) {
            return;
        }
        this.status = FundingCallStatus.ENCERRADO;
    }

    public boolean isOpen(LocalDate today) {
        validateTodayNotNull(today, "A data atual é obrigatória.");
        return status == FundingCallStatus.ABERTO && !registrationDeadline.isBefore(today);
    }
}
