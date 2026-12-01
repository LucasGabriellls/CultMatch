package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallRequestDTO;
import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallResponseDTO;
import com.edu.ifal.cultmatch.entity.FundingCall;
import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.mapper.FundingCallMapper;
import com.edu.ifal.cultmatch.repository.FundingCallRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FundingCallService {

    private final FundingCallRepository fundingCallRepository;
    private final FundingCallMapper fundingCallMapper;

    public FundingCallService(FundingCallRepository fundingCallRepository, FundingCallMapper fundingCallMapper) {
        this.fundingCallRepository = fundingCallRepository;
        this.fundingCallMapper = fundingCallMapper;
    }

    public FundingCallResponseDTO create(FundingCallRequestDTO request) {
        FundingCall fundingCall = fundingCallMapper.toEntity(request);

        fundingCall.setStatus(FundingCallStatus.ABERTO);

        FundingCall savedFundingCall = fundingCallRepository.save(fundingCall);
        return fundingCallMapper.toResponseDTO(savedFundingCall);
    }

    public List<FundingCallResponseDTO> findByFilters(
            FundingSphere FundingSphere,
            String city,
            String artisticArea) {
        List<FundingCall> fundingCall = fundingCallRepository.findByFilters(
                FundingSphere,
                city,
                artisticArea,
                FundingCallStatus.ABERTO);

        return fundingCall.stream()
                .map(fundingCallMapper::toResponseDTO)
                .toList();
    }

    public void closeFundingCall(Long id) {
        FundingCall fundingCall = fundingCallRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Public notice not found: " + id));

        fundingCall.setStatus(FundingCallStatus.ENCERRADO);
        fundingCallRepository.save(fundingCall);
    }
}
