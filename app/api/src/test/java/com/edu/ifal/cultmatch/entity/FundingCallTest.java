package com.edu.ifal.cultmatch.entity;

import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FundingCallTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 1, 15);

    @Test
    void validCallStartsOpen() {
        assertThat(createValid(FundingSphere.FEDERAL, null, null, TODAY).getStatus())
                .isEqualTo(FundingCallStatus.ABERTO);
    }

    @Test
    void deadlineTodayIsOpenAndPastDeadlineFails() {
        FundingCall call = createValid(FundingSphere.FEDERAL, null, null, TODAY);
        assertThat(call.isOpen(TODAY)).isTrue();
        assertThatThrownBy(() -> createValid(FundingSphere.FEDERAL, null, null, TODAY.minusDays(1)))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("prazo");
    }

    @Test
    void zeroAndNegativeFinancialCeilingFail() {
        assertThatThrownBy(() -> create(FundingSphere.FEDERAL, null, null, TODAY, BigDecimal.ZERO))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> create(FundingSphere.FEDERAL, null, null, TODAY, new BigDecimal("-1")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void municipalRequiresStateAndCity() {
        assertThatThrownBy(() -> create(FundingSphere.MUNICIPAL, "AL", null, TODAY, new BigDecimal("100")))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> create(FundingSphere.MUNICIPAL, null, "Maceió", TODAY, new BigDecimal("100")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void estadualRequiresStateAndNormalizesCity() {
        assertThatThrownBy(() -> create(FundingSphere.ESTADUAL, null, "Maceió", TODAY, new BigDecimal("100")))
                .isInstanceOf(BusinessRuleException.class);
        FundingCall call = create(FundingSphere.ESTADUAL, "AL", "Maceió", TODAY, new BigDecimal("100"));
        assertThat(call.getState()).isEqualTo("AL");
        assertThat(call.getCity()).isNull();
    }

    @Test
    void federalNormalizesStateAndCityToNull() {
        FundingCall call = create(FundingSphere.FEDERAL, "AL", "Maceió", TODAY, new BigDecimal("100"));
        assertThat(call.getState()).isNull();
        assertThat(call.getCity()).isNull();
    }

    @Test
    void closeChangesStatusAndPreventsOpen() {
        FundingCall call = createValid(FundingSphere.FEDERAL, null, null, TODAY);
        call.close();
        assertThat(call.getStatus()).isEqualTo(FundingCallStatus.ENCERRADO);
        assertThat(call.isOpen(TODAY)).isFalse();
    }

    private FundingCall createValid(FundingSphere sphere, String state, String city, LocalDate deadline) {
        return create(sphere, state, city, deadline, new BigDecimal("100"));
    }

    private FundingCall create(FundingSphere sphere, String state, String city,
                               LocalDate deadline, BigDecimal ceiling) {
        return FundingCall.create("Edital", sphere, state, city, "Artes Visuais",
                deadline, ceiling, "https://exemplo.gov.br/edital", TODAY);
    }
}
