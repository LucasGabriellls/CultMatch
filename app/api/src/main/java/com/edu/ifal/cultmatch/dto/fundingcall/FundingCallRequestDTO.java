package com.edu.ifal.cultmatch.dto.fundingcall;

import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.enums.LegalNature;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.NotEmpty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record FundingCallRequestDTO(
        @NotBlank(message = "O título do edital é obrigatório.")
        String title,

        @NotNull(message = "A esfera do edital é obrigatória.")
        FundingSphere sphere,

        String state,
        String city,

        @NotBlank(message = "A área artística é obrigatória.")
        String artisticArea,

        @NotNull(message = "O prazo de inscrição é obrigatório.")
        LocalDate registrationDeadline,

        @NotNull(message = "O teto financeiro é obrigatório.")
        @Positive(message = "O teto financeiro deve ser maior que zero.")
        BigDecimal financialCeiling,

        @NotBlank(message = "O link oficial é obrigatório.")
        @Pattern(regexp = "^https?://.+", message = "O link oficial deve iniciar com http:// ou https://")
        String officialLink,

        @NotEmpty(message = "Informe ao menos uma natureza jurídica aceita.")
        Set<LegalNature> acceptedLegalNatures,

        @PositiveOrZero(message = "O tempo mínimo de atuação não pode ser negativo.")
        Integer minimumExperienceYears,

        Set<String> allowedCnaes
) {
}
