package com.edu.ifal.cultmatch.mapper;

import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallResponseDTO;
import com.edu.ifal.cultmatch.entity.FundingCall;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FundingCallMapper {
    FundingCallResponseDTO toResponseDTO(FundingCall fundingCall, boolean open);
}
