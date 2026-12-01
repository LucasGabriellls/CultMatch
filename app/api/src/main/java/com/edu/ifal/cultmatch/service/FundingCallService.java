package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallRequestDTO;
import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallResponseDTO;
import com.edu.ifal.cultmatch.entity.FundingCall;
import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.exception.ResourceNotFoundException;
import com.edu.ifal.cultmatch.mapper.FundingCallMapper;
import com.edu.ifal.cultmatch.repository.FundingCallRepository;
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
                today);

        FundingCall savedFundingCall = fundingCallRepository.save(fundingCall);
        return fundingCallMapper.toResponseDTO(savedFundingCall);
    }

    @Transactional(readOnly = true)
    public List<FundingCallResponseDTO> findByFilters(
            FundingSphere sphere,
            String city,
            String artisticArea) {
        LocalDate today = LocalDate.now(clock);
        List<FundingCall> fundingCall = fundingCallRepository.findByFilters(
                sphere,
                city,
                artisticArea,
                FundingCallStatus.ABERTO,
                today);

        return fundingCall.stream()
                .map(fundingCallMapper::toResponseDTO)
                .toList();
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
