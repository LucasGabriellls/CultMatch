package com.edu.ifal.cultmatch.mapper;

import com.edu.ifal.cultmatch.dto.fundingCall.FundingCallRequestDTO;
import com.edu.ifal.cultmatch.dto.fundingCall.FundingCallResponseDTO;
import com.edu.ifal.cultmatch.entity.FundingCall;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FundingCallMapper {
    FundingCall toEntity(FundingCallRequestDTO fundingCallRequestDTO);
    FundingCallResponseDTO toResponseDTO(FundingCall fundingCall);
}
