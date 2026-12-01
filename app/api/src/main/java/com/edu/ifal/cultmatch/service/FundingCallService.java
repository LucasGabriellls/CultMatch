package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.fundingCall.FundingCallRequestDTO;
import com.edu.ifal.cultmatch.dto.fundingCall.FundingCallResponseDTO;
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
        FundingCall publicNotice = fundingCallMapper.toEntity(request);

        publicNotice.setStatus(FundingCallStatus.OPEN);

        FundingCall savedPublicNotice = fundingCallRepository.save(publicNotice);
        return fundingCallMapper.toResponseDTO(savedPublicNotice);
    }

    public List<FundingCallResponseDTO> findByFilters(
            FundingSphere fundingSphere,
            String city,
            String artisticArea) {
        List<FundingCall> publicNotices = fundingCallRepository.findByFilters(
                fundingSphere,
                city,
                artisticArea,
                FundingCallStatus.OPEN);

        return publicNotices.stream()
                .map(fundingCallMapper::toResponseDTO)
                .toList();
    }

    public void closePublicNotice(Long id) {
        FundingCall publicNotice = fundingCallRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Public notice not found: " + id));

        publicNotice.setStatus(FundingCallStatus.CLOSED);
        fundingCallRepository.save(publicNotice);
    }
}
