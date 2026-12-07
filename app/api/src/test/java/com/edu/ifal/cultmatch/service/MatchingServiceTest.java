package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.matching.EligibilityMatchResponseDTO;
import com.edu.ifal.cultmatch.entity.FundingCall;
import com.edu.ifal.cultmatch.entity.Proponent;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.enums.LegalNature;
import com.edu.ifal.cultmatch.exception.ResourceNotFoundException;
import com.edu.ifal.cultmatch.repository.FundingCallRepository;
import com.edu.ifal.cultmatch.repository.ProponentRepository;
import org.springframework.data.jpa.domain.Specification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchingServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2025, 12, 1);

    @Mock
    private ProponentRepository proponentRepository;

    @Mock
    private FundingCallRepository fundingCallRepository;

    private MatchingService matchingService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2025-12-01T12:00:00Z"), ZoneId.of("America/Maceio"));
        matchingService = new MatchingService(proponentRepository, fundingCallRepository, clock);
    }

    @Test
    void shouldApproveFullyCompatibleProponent() {
        Proponent proponent = Proponent.create("Maria", LegalNature.PESSOA_FISICA, "123.456.789-01",
                "AL", "Maceió", "Música", 5, Set.of("9001-9/01"));
        FundingCall call = municipalCall(LocalDate.of(2025, 12, 31), 3,
                Set.of(LegalNature.PESSOA_FISICA), Set.of("9001-9/01"));
        call.setId(10L);

        EligibilityMatchResponseDTO result = evaluateSingleCallAfterSetup(proponent, call);

        assertThat(result.eligible()).isTrue();
        assertThat(result.failedCriteria()).isEmpty();
        assertThat(result.metCriteria()).hasSize(4);
        assertThat(result.suggestions()).isEmpty();
    }

    @Test
    void shouldReturnNatureAndExperienceFailures() {
        Proponent proponent = Proponent.create("João", LegalNature.PESSOA_FISICA, "12345678901",
                "AL", "Maceió", "Música", 1, Set.of("9001-9/01"));
        FundingCall call = municipalCall(LocalDate.of(2025, 12, 31), 3,
                Set.of(LegalNature.MEI), Set.of("9001-9/01"));

        EligibilityMatchResponseDTO result = evaluateSingleCallAfterSetup(proponent, call);

        assertThat(result.eligible()).isFalse();
        assertThat(result.failedCriteria()).containsExactlyInAnyOrder(
                "Edital exige: [MEI], mas seu perfil é PESSOA_FISICA.",
                "Edital exige no mínimo 3 ano(s) de atuação (seu perfil possui 1).");
        assertThat(result.metCriteria()).containsExactlyInAnyOrder(
                "Localização compatível com a abrangência do edital.",
                "CNAE compatível com o edital.");
        assertThat(result.suggestions()).containsExactlyInAnyOrder(
                "Formalize-se como MEI ou Associação cultural conforme exigido pelo edital antes da inscrição.",
                "Reúna portfólio, clipping, declarações ou contratos anteriores que comprovem pelo menos 3 ano(s) de atuação cultural.");
    }

    @Test
    void federalCallWithoutCnaeRestrictionShouldApprovePessoaFisicaAnywhere() {
        Proponent proponent = Proponent.create("Ana", LegalNature.PESSOA_FISICA, "98765432100",
                "SP", "São Paulo", "Dança", 0, Set.of());
        FundingCall call = FundingCall.create(
                "Edital Federal", FundingSphere.FEDERAL, null, null, "Dança",
                LocalDate.of(2025, 12, 31), new BigDecimal("100000"), "https://exemplo.gov.br",
                Set.of(LegalNature.PESSOA_FISICA), 0, Set.of(), TODAY);

        EligibilityMatchResponseDTO result = evaluateSingleCallAfterSetup(proponent, call);

        assertThat(result.eligible()).isTrue();
        assertThat(result.failedCriteria()).isEmpty();
        assertThat(result.metCriteria()).contains("Localização compatível com a abrangência do edital.");
        assertThat(result.suggestions()).isEmpty();
    }

    @Test
    void shouldSortEligibleCallsBeforeIneligibleAndByDeadline() {
        Proponent proponent = Proponent.create("Ana", LegalNature.PESSOA_FISICA, "98765432100",
                "AL", "Maceió", "Música", 5, Set.of("9001-9/01"));
        FundingCall eligibleLater = municipalCall(LocalDate.of(2025, 12, 30), 2,
                Set.of(LegalNature.PESSOA_FISICA), Set.of("9001-9/01"));
        eligibleLater.setId(1L);
        FundingCall eligibleSooner = municipalCall(LocalDate.of(2025, 12, 10), 2,
                Set.of(LegalNature.PESSOA_FISICA), Set.of("9001-9/01"));
        eligibleSooner.setId(2L);
        FundingCall ineligible = municipalCall(LocalDate.of(2025, 12, 5), 2,
                Set.of(LegalNature.MEI), Set.of("9001-9/01"));
        ineligible.setId(3L);

        when(proponentRepository.findById(1L)).thenReturn(Optional.of(proponent));
        when(fundingCallRepository.findAll(any(Specification.class)))
                .thenReturn(List.of(eligibleLater, ineligible, eligibleSooner));

        List<EligibilityMatchResponseDTO> matches = matchingService.findMatchesForProponent(1L);

        assertThat(matches).extracting(EligibilityMatchResponseDTO::fundingCallId)
                .containsExactly(2L, 1L, 3L);
    }

    @Test
    void shouldRejectMissingProponent() {
        when(proponentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchingService.evaluateSingleCall(99L, 10L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Proponente não encontrado com id: 99");
    }

    @Test
    void shouldRejectMissingFundingCall() {
        Proponent proponent = Proponent.create("Ana", LegalNature.PESSOA_FISICA, "98765432100",
                "AL", "Maceió", "Música", 0, Set.of());
        when(proponentRepository.findById(1L)).thenReturn(Optional.of(proponent));
        when(fundingCallRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchingService.evaluateSingleCall(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Edital não encontrado com id: 99");
    }

    private EligibilityMatchResponseDTO evaluateSingleCallAfterSetup(Proponent proponent, FundingCall call) {
        when(proponentRepository.findById(1L)).thenReturn(Optional.of(proponent));
        when(fundingCallRepository.findById(call.getId() == null ? 10L : call.getId()))
                .thenReturn(Optional.of(call));
        if (call.getId() == null) {
            call.setId(10L);
        }
        return matchingService.evaluateSingleCall(1L, call.getId());
    }

    private FundingCall municipalCall(LocalDate deadline, int minimumExperience,
                                      Set<LegalNature> acceptedNatures, Set<String> cnaes) {
        return FundingCall.create(
                "Edital Municipal", FundingSphere.MUNICIPAL, "AL", "Maceió", "Música",
                deadline, new BigDecimal("50000"), "https://exemplo.gov.br/edital",
                acceptedNatures, minimumExperience, cnaes, TODAY);
    }
}
