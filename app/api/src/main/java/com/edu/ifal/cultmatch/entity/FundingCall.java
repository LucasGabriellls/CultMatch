package com.edu.ifal.cultmatch.entity;

import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.exception.BusinessRuleException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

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

    protected FundingCall() {
    }

    private FundingCall(String title, FundingSphere sphere, String state, String city,
                       String artisticArea, LocalDate registrationDeadline,
                       BigDecimal financialCeiling, String officialLink, LocalDate today) {
        applyAndValidate(title, sphere, state, city, artisticArea, registrationDeadline,
                financialCeiling, officialLink, today);
    }

    public static FundingCall create(String title, FundingSphere sphere, String state, String city,
                                     String artisticArea, LocalDate registrationDeadline,
                                     BigDecimal financialCeiling, String officialLink, LocalDate today) {
        return new FundingCall(title, sphere, state, city, artisticArea, registrationDeadline,
                financialCeiling, officialLink, today);
    }

    private void applyAndValidate(String title, FundingSphere sphere, String state, String city,
                                  String artisticArea, LocalDate registrationDeadline,
                                  BigDecimal financialCeiling, String officialLink, LocalDate today) {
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
        this.status = FundingCallStatus.ABERTO;
    }

    public void update(String title, FundingSphere sphere, String state, String city,
                       String artisticArea, LocalDate registrationDeadline,
                       BigDecimal financialCeiling, String officialLink, LocalDate today) {
        if (this.status == FundingCallStatus.ENCERRADO) {
            throw new BusinessRuleException("Não é possível editar um edital já encerrado.");
        }
        applyAndValidate(title, sphere, state, city, artisticArea, registrationDeadline,
                financialCeiling, officialLink, today);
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
