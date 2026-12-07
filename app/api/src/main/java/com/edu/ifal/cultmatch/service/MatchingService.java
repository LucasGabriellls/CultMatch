package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.matching.EligibilityMatchResponseDTO;
import com.edu.ifal.cultmatch.entity.FundingCall;
import com.edu.ifal.cultmatch.entity.Proponent;
import com.edu.ifal.cultmatch.entity.criterion.EligibilityEvaluation;
import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.exception.ResourceNotFoundException;
import com.edu.ifal.cultmatch.repository.FundingCallRepository;
import com.edu.ifal.cultmatch.repository.ProponentRepository;
import com.edu.ifal.cultmatch.repository.FundingCallSpecifications;
import com.edu.ifal.cultmatch.security.SecurityOwnership;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class MatchingService {

    private final ProponentRepository proponentRepository;
    private final FundingCallRepository fundingCallRepository;
    private final Clock clock;

    public MatchingService(ProponentRepository proponentRepository,
                           FundingCallRepository fundingCallRepository,
                           Clock clock) {
        this.proponentRepository = proponentRepository;
        this.fundingCallRepository = fundingCallRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<EligibilityMatchResponseDTO> findMatchesForProponent(Long proponentId) {
        SecurityOwnership.requireProponent(proponentId);
        Proponent proponent = proponentRepository.findById(proponentId)
                .orElseThrow(() -> new ResourceNotFoundException("Proponente não encontrado com id: " + proponentId));

        LocalDate today = LocalDate.now(clock);
        List<FundingCall> calls = fundingCallRepository.findAll(
                FundingCallSpecifications.withActiveFilters(
                        null, null, null, FundingCallStatus.ABERTO, today));

        return calls.stream()
                .map(call -> toResponse(call, call.evaluateEligibility(proponent, today)))
                .sorted(Comparator
                        .comparing(EligibilityMatchResponseDTO::eligible,
                                Comparator.reverseOrder())
                        .thenComparing(EligibilityMatchResponseDTO::registrationDeadline,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Transactional(readOnly = true)
    public EligibilityMatchResponseDTO evaluateSingleCall(Long proponentId, Long fundingCallId) {
        SecurityOwnership.requireProponent(proponentId);
        Proponent proponent = proponentRepository.findById(proponentId)
                .orElseThrow(() -> new ResourceNotFoundException("Proponente não encontrado com id: " + proponentId));
        FundingCall call = fundingCallRepository.findById(fundingCallId)
                .orElseThrow(() -> new ResourceNotFoundException("Edital não encontrado com id: " + fundingCallId));

        EligibilityEvaluation evaluation = call.evaluateEligibility(proponent, LocalDate.now(clock));
        return toResponse(call, evaluation);
    }

    private EligibilityMatchResponseDTO toResponse(FundingCall call,
                                                    EligibilityEvaluation evaluation) {
        return new EligibilityMatchResponseDTO(
                call.getId(),
                call.getTitle(),
                call.getSphere(),
                call.getState(),
                call.getCity(),
                call.getArtisticArea(),
                call.getRegistrationDeadline(),
                call.getFinancialCeiling(),
                call.getOfficialLink(),
                evaluation.eligible(),
                evaluation.metCriteria(),
                evaluation.failedCriteria(),
                evaluation.suggestions(),
                evaluation.results()
        );
    }
}
