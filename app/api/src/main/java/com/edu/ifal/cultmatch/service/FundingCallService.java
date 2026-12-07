package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallRequestDTO;
import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallResponseDTO;
import com.edu.ifal.cultmatch.entity.FundingCall;
import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.exception.ResourceNotFoundException;
import com.edu.ifal.cultmatch.mapper.FundingCallMapper;
import com.edu.ifal.cultmatch.repository.FundingCallRepository;
import com.edu.ifal.cultmatch.repository.FundingCallSpecifications;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class FundingCallService {

    private final FundingCallRepository fundingCallRepository;
    private final FundingCallMapper fundingCallMapper;
    private final Clock clock;

    public FundingCallService(FundingCallRepository fundingCallRepository,
                              FundingCallMapper fundingCallMapper,
                              Clock clock) {
        this.fundingCallRepository = fundingCallRepository;
        this.fundingCallMapper = fundingCallMapper;
        this.clock = clock;
    }

    @Transactional
    public FundingCallResponseDTO create(FundingCallRequestDTO request) {
        LocalDate today = LocalDate.now(clock);
        FundingCall fundingCall = FundingCall.create(
                request.title(),
                request.sphere(),
                request.state(),
                request.city(),
                request.artisticArea(),
                request.registrationDeadline(),
                request.financialCeiling(),
                request.officialLink(),
                request.acceptedLegalNatures(),
                request.minimumExperienceYears(),
                request.allowedCnaes(),
                today);

        FundingCall savedFundingCall = fundingCallRepository.save(fundingCall);
        return fundingCallMapper.toResponseDTO(savedFundingCall, savedFundingCall.isOpen(today));
    }

    @Transactional(readOnly = true)
    public List<FundingCallResponseDTO> findByFilters(
            FundingSphere sphere,
            String city,
            String artisticArea) {
        LocalDate today = LocalDate.now(clock);
        List<FundingCall> fundingCall = fundingCallRepository.findAll(
                FundingCallSpecifications.withActiveFilters(
                        sphere,
                        city,
                        artisticArea,
                        FundingCallStatus.ABERTO,
                        today));

        return fundingCall.stream()
                .map(call -> fundingCallMapper.toResponseDTO(call, call.isOpen(today)))
                .toList();
    }

    @Transactional(readOnly = true)
    public FundingCallResponseDTO findById(Long id) {
        FundingCall fundingCall = fundingCallRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Edital não encontrado com id: " + id));

        boolean open = fundingCall.isOpen(LocalDate.now(clock));
        return fundingCallMapper.toResponseDTO(fundingCall, open);
    }

    @Transactional
    public FundingCallResponseDTO update(Long id, FundingCallRequestDTO request) {
        FundingCall fundingCall = fundingCallRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Edital não encontrado com id: " + id));

        LocalDate today = LocalDate.now(clock);
        fundingCall.update(
                request.title(),
                request.sphere(),
                request.state(),
                request.city(),
                request.artisticArea(),
                request.registrationDeadline(),
                request.financialCeiling(),
                request.officialLink(),
                request.acceptedLegalNatures(),
                request.minimumExperienceYears(),
                request.allowedCnaes(),
                today);

        FundingCall savedFundingCall = fundingCallRepository.save(fundingCall);
        return fundingCallMapper.toResponseDTO(savedFundingCall, savedFundingCall.isOpen(today));
    }

    @Transactional
    public void closeFundingCall(Long id) {
        FundingCall fundingCall = fundingCallRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Edital não encontrado com id: " + id));

        if (fundingCall.getStatus() == FundingCallStatus.ENCERRADO) {
            return;
        }

        fundingCall.close();
        fundingCallRepository.save(fundingCall);
    }
}
